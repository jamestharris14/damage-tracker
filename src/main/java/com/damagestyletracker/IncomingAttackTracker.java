package com.damagestyletracker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.Hitsplat;
import net.runelite.api.HitsplatID;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Prayer;
import net.runelite.api.Projectile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ProjectileMoved;

@Singleton
public class IncomingAttackTracker
{
	@Getter
	static class PendingAttack
	{
		private AttackStyle style;
		private String sourceName;
		private final int sourceNpcIndex;
		private final int spawnTick;
		private int expectedLandTick;
		private int confidence;
		private boolean fromProjectile;
		private final boolean expectsProjectile;

		PendingAttack(
			AttackStyle style,
			String sourceName,
			int sourceNpcIndex,
			int spawnTick,
			int expectedLandTick,
			int confidence,
			boolean fromProjectile,
			boolean expectsProjectile)
		{
			this.style = style;
			this.sourceName = sourceName;
			this.sourceNpcIndex = sourceNpcIndex;
			this.spawnTick = spawnTick;
			this.expectedLandTick = expectedLandTick;
			this.confidence = confidence;
			this.fromProjectile = fromProjectile;
			this.expectsProjectile = expectsProjectile;
		}
	}

	@Getter
	private static class BufferedHitsplat
	{
		private final int damage;
		private final boolean blocked;
		private final int tick;

		BufferedHitsplat(int damage, boolean blocked, int tick)
		{
			this.damage = damage;
			this.blocked = blocked;
			this.tick = tick;
		}
	}

	private static final int AOE_PROJECTILE_MAX_DISTANCE_TILES = 3;
	private static final int AOE_BOSS_MAX_DISTANCE_TILES = 24;
	private static final int STALE_ATTACK_TICK_AGE = 4;

	private final Client client;
	private final DamageStyleTrackerConfig config;
	private final DamageSession session;

	private final List<PendingAttack> pendingAttacks = new ArrayList<>();
	private final List<BufferedHitsplat> bufferedHitsplats = new ArrayList<>();
	private final Set<Projectile> seenProjectiles = Collections.newSetFromMap(new WeakHashMap<>());

	@Inject
	public IncomingAttackTracker(Client client, DamageStyleTrackerConfig config, DamageSession session)
	{
		this.client = client;
		this.config = config;
		this.session = session;
	}

	public void clearPending()
	{
		pendingAttacks.clear();
		bufferedHitsplats.clear();
		seenProjectiles.clear();
	}

	public void onProjectileMoved(ProjectileMoved event)
	{
		if (session.isPaused())
		{
			return;
		}

		Projectile projectile = event.getProjectile();
		if (projectile == null || !seenProjectiles.add(projectile))
		{
			return;
		}

		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null)
		{
			return;
		}

		Actor targetActor = projectile.getTargetActor();

		boolean directlyTargetsLocal = (targetActor == localPlayer);
		if (targetActor != null && !directlyTargetsLocal)
		{
			// Projectile explicitly targets a different entity
			return;
		}

		int projectileId = projectile.getId();
		BossAttackDatabase.ProjectileProfile profile = BossAttackDatabase.lookupProjectile(projectileId);

		Actor sourceActor = projectile.getSourceActor();
		NPC sourceNpc = (sourceActor instanceof NPC) ? (NPC) sourceActor : null;
		int sourceNpcIndex = sourceNpc != null ? sourceNpc.getIndex() : -1;
		String sourceName = sourceNpc != null ? stripTags(sourceNpc.getName()) : null;

		if (!directlyTargetsLocal)
		{
			// Ground-targeted / AoE projectile: verify it is landing near the local player
			if (profile == null && sourceNpc == null)
			{
				return;
			}
			WorldPoint targetWp = projectile.getTargetPoint();
			if (targetWp == null && event.getPosition() != null)
			{
				LocalPoint lp = event.getPosition();
				targetWp = WorldPoint.fromLocalInstance(client, lp);
			}
			WorldPoint playerWp = localPlayer.getWorldLocation();
			if (targetWp != null && playerWp != null
				&& targetWp.distanceTo2D(playerWp) > AOE_PROJECTILE_MAX_DISTANCE_TILES)
			{
				return;
			}
		}

		AttackStyle style;
		int confidence;
		if (profile != null)
		{
			style = profile.getStyle();
			confidence = 3;
			if (sourceName == null || sourceName.isEmpty())
			{
				sourceName = profile.getDefaultSourceName() != null
					? profile.getDefaultSourceName()
					: findNearbyNpcNameFallback();
			}
		}
		else if (sourceNpc != null)
		{
			style = BossAttackDatabase.inferFallbackStyle(sourceName, false, true);
			confidence = 2;
		}
		else if (directlyTargetsLocal)
		{
			style = AttackStyle.RANGED;
			confidence = 1;
			sourceName = findNearbyNpcNameFallback();
		}
		else
		{
			return;
		}

		if (sourceName == null || sourceName.isEmpty())
		{
			sourceName = "Unknown Projectile";
		}

		int currentTick = client.getTickCount();
		int remainingCycles = Math.max(0, projectile.getRemainingCycles());
		int tickDelay = Math.max(0, Math.round(remainingCycles / 30.0f));
		int expectedLandTick = currentTick + tickDelay;

		// Upgrade an animation entry spawned on the same tick by the same NPC so we don't double-count
		for (PendingAttack existing : pendingAttacks)
		{
			if (!existing.isFromProjectile()
				&& existing.getSpawnTick() == currentTick
				&& matchesSameSource(existing, sourceNpcIndex, sourceName))
			{
				existing.style = style;
				existing.sourceName = sourceName;
				existing.expectedLandTick = expectedLandTick;
				existing.confidence = Math.max(existing.confidence, confidence);
				existing.fromProjectile = true;
				return;
			}
		}

		pendingAttacks.add(new PendingAttack(
			style,
			sourceName,
			sourceNpcIndex,
			currentTick,
			expectedLandTick,
			confidence,
			true,
			false
		));
	}

	public void onAnimationChanged(AnimationChanged event)
	{
		if (session.isPaused())
		{
			return;
		}

		Actor actor = event.getActor();
		if (!(actor instanceof NPC))
		{
			return;
		}

		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null)
		{
			return;
		}

		NPC npc = (NPC) actor;
		int animId = npc.getAnimation();
		if (animId == -1 || npc.isDead() || BossAttackDatabase.isIgnoredNonAttackAnimation(animId))
		{
			return;
		}

		String npcName = stripTags(npc.getName());
		int npcIndex = npc.getIndex();
		int currentTick = client.getTickCount();

		BossAttackDatabase.AnimationProfile animProfile = BossAttackDatabase.lookupAnimation(animId);
		boolean directlyTargetingPlayer = (npc.getInteracting() == localPlayer);

		if (animProfile != null)
		{
			if (!directlyTargetingPlayer && !animProfile.isMultiTargetOrAoe() && !BossAttackDatabase.isAoeBoss(npcName))
			{
				return;
			}
			if (!directlyTargetingPlayer && !isWithinDistance(npc, localPlayer, AOE_BOSS_MAX_DISTANCE_TILES))
			{
				return;
			}

			// If projectile already registered for this NPC on this tick, keep the projectile entry
			if (hasPendingFromSourceOnTick(npcIndex, npcName, currentTick))
			{
				return;
			}

			pendingAttacks.add(new PendingAttack(
				animProfile.getStyle(),
				npcName.isEmpty() ? "Boss" : npcName,
				npcIndex,
				currentTick,
				currentTick + animProfile.getTickDelay(),
				3,
				false,
				animProfile.isExpectsProjectile()
			));
			return;
		}

		// Unknown animation: only track if NPC is actively targeting the local player
		if (!directlyTargetingPlayer)
		{
			return;
		}

		if (hasPendingFromSourceOnTick(npcIndex, npcName, currentTick))
		{
			return;
		}

		AttackStyle singleStyle = BossAttackDatabase.lookupSingleStyleNpc(npcName);
		if (singleStyle != null)
		{
			int delay = (singleStyle == AttackStyle.MELEE) ? 0 : 1;
			pendingAttacks.add(new PendingAttack(
				singleStyle,
				npcName,
				npcIndex,
				currentTick,
				currentTick + delay,
				2,
				false,
				singleStyle != AttackStyle.MELEE
			));
			return;
		}

		boolean inMelee = isInMeleeDistance(npc, localPlayer);
		AttackStyle fallbackStyle = BossAttackDatabase.inferFallbackStyle(npcName, inMelee, false);
		int delay = (fallbackStyle == AttackStyle.MELEE && inMelee) ? 0 : 1;
		pendingAttacks.add(new PendingAttack(
			fallbackStyle,
			npcName.isEmpty() ? "Unknown NPC" : npcName,
			npcIndex,
			currentTick,
			currentTick + delay,
			1,
			false,
			fallbackStyle != AttackStyle.MELEE
		));
	}

	/**
	 * Buffers incoming player hitsplats during the packet burst or handles immediate status damage.
	 * Returns true if the session changed immediately (status damage).
	 */
	public boolean onHitsplatApplied(HitsplatApplied event)
	{
		if (session.isPaused())
		{
			return false;
		}

		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null || event.getActor() != localPlayer)
		{
			return false;
		}

		Hitsplat hitsplat = event.getHitsplat();
		if (hitsplat == null)
		{
			return false;
		}

		int type = hitsplat.getHitsplatType();
		int amount = hitsplat.getAmount();

		if (isIgnoredHitsplatType(type))
		{
			return false;
		}

		if (isStatusHitsplatType(type))
		{
			if (!config.trackStatusDamage() || amount <= 0)
			{
				return false;
			}
			checkAutoReset();
			session.recordHit(AttackStyle.TYPELESS, describeStatusSource(type), amount, false);
			return true;
		}

		boolean blocked = (type == HitsplatID.BLOCK_ME || type == HitsplatID.BLOCK_OTHER || amount <= 0);
		bufferedHitsplats.add(new BufferedHitsplat(blocked ? 0 : amount, blocked, client.getTickCount()));
		return false;
	}

	/**
	 * Resolves all buffered hitsplats at the end of the server tick after both PlayerUpdate
	 * and NPCUpdate (animations/projectiles) for the current tick have been processed.
	 * Returns true if one or more hits were recorded into the session.
	 */
	public boolean onGameTick()
	{
		int currentTick = client.getTickCount();
		boolean updated = false;

		if (!bufferedHitsplats.isEmpty())
		{
			checkAutoReset();
			AttackStyle prayedStyle = getActiveProtectionStyle();

			// Resolve blocked (0) hitsplats first when a protection prayer is active so prayed attacks pair cleanly
			if (prayedStyle != null && bufferedHitsplats.size() > 1)
			{
				bufferedHitsplats.sort((a, b) -> Boolean.compare(b.isBlocked(), a.isBlocked()));
			}

			for (BufferedHitsplat hit : bufferedHitsplats)
			{
				PendingAttack matched = popBestMatchingAttack(hit.getTick(), hit.isBlocked(), prayedStyle);
				if (matched != null)
				{
					session.recordHit(matched.getStyle(), matched.getSourceName(), hit.getDamage(), hit.isBlocked());
				}
				else
				{
					FallbackAttribution fallback = inferFromInteractingNpcs();
					session.recordHit(fallback.style, fallback.sourceName, hit.getDamage(), hit.isBlocked());
				}
				updated = true;
			}

			bufferedHitsplats.clear();
		}

		pruneStalePendingAttacks(currentTick);
		return updated;
	}

	private PendingAttack popBestMatchingAttack(int hitTick, boolean isBlockedHit, AttackStyle prayedStyle)
	{
		int bestIdx = -1;
		int bestScore = Integer.MIN_VALUE;

		for (int i = 0; i < pendingAttacks.size(); i++)
		{
			PendingAttack candidate = pendingAttacks.get(i);
			if (candidate.getSpawnTick() > hitTick)
			{
				continue;
			}

			// Avoid matching a multi-tick ranged/magic windup animation on the exact tick it started
			// before its projectile has had time to travel.
			if (candidate.getSpawnTick() == hitTick
				&& candidate.getExpectedLandTick() >= hitTick + 2)
			{
				continue;
			}

			int tickDiff = Math.abs(candidate.getExpectedLandTick() - hitTick);
			if (tickDiff > 2)
			{
				continue;
			}

			int score = 100 - (tickDiff * 30) + (candidate.getConfidence() * 8);
			if (candidate.isFromProjectile())
			{
				score += 5;
			}

			if (prayedStyle != null)
			{
				if (isBlockedHit && candidate.getStyle() == prayedStyle)
				{
					score += 15;
				}
				else if (!isBlockedHit && candidate.getStyle() != prayedStyle)
				{
					score += 10;
				}
			}

			if (score > bestScore)
			{
				bestScore = score;
				bestIdx = i;
			}
		}

		if (bestIdx >= 0)
		{
			return pendingAttacks.remove(bestIdx);
		}
		return null;
	}

	private void pruneStalePendingAttacks(int currentTick)
	{
		Iterator<PendingAttack> it = pendingAttacks.iterator();
		while (it.hasNext())
		{
			PendingAttack attack = it.next();
			if (currentTick - attack.getExpectedLandTick() > STALE_ATTACK_TICK_AGE
				&& currentTick - attack.getSpawnTick() > STALE_ATTACK_TICK_AGE + 4)
			{
				it.remove();
			}
		}
	}

	private static class FallbackAttribution
	{
		final AttackStyle style;
		final String sourceName;

		FallbackAttribution(AttackStyle style, String sourceName)
		{
			this.style = style;
			this.sourceName = sourceName;
		}
	}

	private FallbackAttribution inferFromInteractingNpcs()
	{
		Player localPlayer = client.getLocalPlayer();
		WorldView worldView = client.getTopLevelWorldView();
		if (localPlayer == null || worldView == null)
		{
			return new FallbackAttribution(AttackStyle.TYPELESS, "Environment / Typeless");
		}

		NPC bestNpc = null;
		int bestDist = Integer.MAX_VALUE;

		for (NPC npc : worldView.npcs())
		{
			if (npc == null || npc.isDead() || npc.getInteracting() != localPlayer)
			{
				continue;
			}
			int dist = distanceBetween(npc, localPlayer);
			if (dist < bestDist)
			{
				bestDist = dist;
				bestNpc = npc;
			}
		}

		if (bestNpc != null)
		{
			String name = stripTags(bestNpc.getName());
			boolean inMelee = isInMeleeDistance(bestNpc, localPlayer);
			AttackStyle style = BossAttackDatabase.inferFallbackStyle(name, inMelee, false);
			return new FallbackAttribution(style, name.isEmpty() ? "Unknown NPC" : name);
		}

		return new FallbackAttribution(AttackStyle.TYPELESS, "Environment / Typeless");
	}

	private String findNearbyNpcNameFallback()
	{
		Player localPlayer = client.getLocalPlayer();
		WorldView worldView = client.getTopLevelWorldView();
		if (localPlayer == null || worldView == null)
		{
			return "Unknown";
		}

		for (NPC npc : worldView.npcs())
		{
			if (npc != null && !npc.isDead() && npc.getInteracting() == localPlayer)
			{
				String name = stripTags(npc.getName());
				if (!name.isEmpty())
				{
					return name;
				}
			}
		}
		return "Unknown";
	}

	private AttackStyle getActiveProtectionStyle()
	{
		if (client.isPrayerActive(Prayer.PROTECT_FROM_MELEE))
		{
			return AttackStyle.MELEE;
		}
		if (client.isPrayerActive(Prayer.PROTECT_FROM_MISSILES))
		{
			return AttackStyle.RANGED;
		}
		if (client.isPrayerActive(Prayer.PROTECT_FROM_MAGIC))
		{
			return AttackStyle.MAGIC;
		}
		return null;
	}

	private void checkAutoReset()
	{
		int timeoutMin = config.autoResetMinutes();
		if (timeoutMin <= 0)
		{
			return;
		}
		long lastHit = session.getLastHitMillis();
		if (lastHit > 0L && (System.currentTimeMillis() - lastHit) >= timeoutMin * 60_000L)
		{
			session.reset();
		}
	}

	private boolean hasPendingFromSourceOnTick(int npcIndex, String npcName, int tick)
	{
		for (PendingAttack attack : pendingAttacks)
		{
			if (attack.getSpawnTick() == tick && matchesSameSource(attack, npcIndex, npcName))
			{
				return true;
			}
		}
		return false;
	}

	private static boolean matchesSameSource(PendingAttack attack, int npcIndex, String npcName)
	{
		if (npcIndex != -1 && attack.getSourceNpcIndex() != -1)
		{
			return attack.getSourceNpcIndex() == npcIndex;
		}
		return npcName != null
			&& !npcName.isEmpty()
			&& npcName.equalsIgnoreCase(attack.getSourceName());
	}

	private static boolean isInMeleeDistance(NPC npc, Player player)
	{
		WorldArea npcArea = npc.getWorldArea();
		WorldArea playerArea = player.getWorldArea();
		if (npcArea != null && playerArea != null)
		{
			return npcArea.isInMeleeDistance(playerArea);
		}
		return distanceBetween(npc, player) <= 1;
	}

	private static boolean isWithinDistance(NPC npc, Player player, int maxTiles)
	{
		return distanceBetween(npc, player) <= maxTiles;
	}

	private static int distanceBetween(NPC npc, Player player)
	{
		WorldArea npcArea = npc.getWorldArea();
		WorldArea playerArea = player.getWorldArea();
		if (npcArea != null && playerArea != null)
		{
			return npcArea.distanceTo2D(playerArea);
		}
		WorldPoint npcWp = npc.getWorldLocation();
		WorldPoint playerWp = player.getWorldLocation();
		if (npcWp != null && playerWp != null)
		{
			return npcWp.distanceTo2D(playerWp);
		}
		return Integer.MAX_VALUE;
	}

	private static boolean isIgnoredHitsplatType(int type)
	{
		return type == HitsplatID.HEAL
			|| type == HitsplatID.PRAYER_DRAIN
			|| type == HitsplatID.SANITY_DRAIN
			|| type == HitsplatID.SANITY_RESTORE
			|| type == HitsplatID.CORRUPTION
			|| type == HitsplatID.CYAN_UP
			|| type == HitsplatID.CYAN_DOWN
			|| type == HitsplatID.DISEASE_BLOCKED;
	}

	private static boolean isStatusHitsplatType(int type)
	{
		return type == HitsplatID.POISON
			|| type == HitsplatID.VENOM
			|| type == HitsplatID.DISEASE
			|| type == HitsplatID.BLEED
			|| type == HitsplatID.BURN
			|| type == HitsplatID.DOOM;
	}

	private static String describeStatusSource(int type)
	{
		switch (type)
		{
			case HitsplatID.POISON:
				return "Poison";
			case HitsplatID.VENOM:
				return "Venom";
			case HitsplatID.DISEASE:
				return "Disease";
			case HitsplatID.BLEED:
				return "Bleed";
			case HitsplatID.BURN:
				return "Burn";
			case HitsplatID.DOOM:
				return "Doom";
			default:
				return "Status Effect";
		}
	}

	private static String stripTags(String text)
	{
		if (text == null)
		{
			return "";
		}
		return text.replaceAll("<[^>]+>", "").trim();
	}
}
