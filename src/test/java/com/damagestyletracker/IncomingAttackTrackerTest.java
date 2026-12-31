package com.damagestyletracker;

import java.awt.image.BufferedImage;
import net.runelite.api.Client;
import net.runelite.api.Hitsplat;
import net.runelite.api.HitsplatID;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Prayer;
import net.runelite.api.Projectile;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.util.ImageUtil;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class IncomingAttackTrackerTest
{
	private Client client;
	private Player localPlayer;
	private DamageStyleTrackerConfig config;
	private DamageSession session;
	private IncomingAttackTracker tracker;
	private int currentTick;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		localPlayer = mock(Player.class);
		when(client.getLocalPlayer()).thenReturn(localPlayer);
		when(localPlayer.getWorldLocation()).thenReturn(new WorldPoint(2870, 5360, 2));
		when(localPlayer.getWorldArea()).thenReturn(new WorldArea(2870, 5360, 1, 1, 2));

		currentTick = 100;
		when(client.getTickCount()).thenAnswer(inv -> currentTick);

		config = new DamageStyleTrackerConfig()
		{
		};
		session = new DamageSession();
		tracker = new IncomingAttackTracker(client, config, session);
	}

	@Test
	public void testStaticSidebarIconResourceLoads()
	{
		BufferedImage icon = ImageUtil.loadImageResource(DamageStyleTrackerPlugin.class, "icon.png");
		assertNotNull("Static icon.png resource must load cleanly", icon);
		assertEquals(16, icon.getWidth());
		assertEquals(16, icon.getHeight());
	}

	@Test
	public void testHesporiMagicVsDoubleRangedProjectiles()
	{
		NPC hespori = mockNpc(5, "Hespori", new WorldArea(1246, 10086, 3, 3, 0));

		// Tick 100: Hespori casts single Magic vine projectile (1640), lands tick 101
		when(hespori.getAnimation()).thenReturn(AnimationID.HESPORI_ATTACK_RANGED);
		AnimationChanged anim1 = new AnimationChanged();
		anim1.setActor(hespori);
		tracker.onAnimationChanged(anim1);

		Projectile magicVine = mockProjectile(SpotanimID.HESPORI_MAGIC_PROJ, hespori, localPlayer, 30);
		tracker.onProjectileMoved(projectileMoved(magicVine));
		tracker.onGameTick();

		currentTick = 101;
		tracker.onHitsplatApplied(hitsplat(HitsplatID.DAMAGE_ME, 12));
		tracker.onGameTick();

		// Tick 102: Hespori fires double Ranged vine darts (1639 x2), landing tick 103
		currentTick = 102;
		Projectile dart1 = mockProjectile(SpotanimID.HESPORI_RANGE_PROJ, hespori, localPlayer, 30);
		Projectile dart2 = mockProjectile(SpotanimID.HESPORI_RANGE_PROJ, hespori, localPlayer, 35);
		tracker.onProjectileMoved(projectileMoved(dart1));
		tracker.onProjectileMoved(projectileMoved(dart2));
		tracker.onGameTick();

		currentTick = 103;
		tracker.onHitsplatApplied(hitsplat(HitsplatID.DAMAGE_ME, 6));
		tracker.onHitsplatApplied(hitsplat(HitsplatID.BLOCK_ME, 0));
		tracker.onGameTick();

		DamageSession.Snapshot snap = session.snapshot();
		assertEquals(12, snap.getStats(AttackStyle.MAGIC).getTotalDamage());
		assertEquals(1, snap.getStats(AttackStyle.MAGIC).getDamagingHits());
		assertEquals(6, snap.getStats(AttackStyle.RANGED).getTotalDamage());
		assertEquals(1, snap.getStats(AttackStyle.RANGED).getDamagingHits());
		assertEquals(1, snap.getStats(AttackStyle.RANGED).getBlockedHits());

		// Damage %: Magic 12/18 = 66.67%, Ranged 6/18 = 33.33%
		assertEquals(66.67, snap.getPercentage(AttackStyle.MAGIC, PercentageMode.DAMAGE_TAKEN, false), 0.05);
		assertEquals(33.33, snap.getPercentage(AttackStyle.RANGED, PercentageMode.DAMAGE_TAKEN, false), 0.05);

		// Attacks Rolled %: Magic 1/3 = 33.33%, Ranged 2/3 = 66.67%
		assertEquals(33.33, snap.getPercentage(AttackStyle.MAGIC, PercentageMode.ATTACKS_ROLLED, false), 0.05);
		assertEquals(66.67, snap.getPercentage(AttackStyle.RANGED, PercentageMode.ATTACKS_ROLLED, false), 0.05);
	}

	@Test
	public void testBandosGwdEncounterAndAttackRollPercentages()
	{
		NPC graardor = mockNpc(1, "General Graardor", new WorldArea(2871, 5360, 3, 3, 2));
		NPC steelwill = mockNpc(2, "Sergeant Steelwill", new WorldArea(2866, 5362, 1, 1, 2));
		NPC grimspike = mockNpc(3, "Sergeant Grimspike", new WorldArea(2874, 5363, 1, 1, 2));

		Projectile steelwillProj = mockProjectile(SpotanimID.GODWARS_GOBLIN2_SONIC_ATTK_PROJ, steelwill, localPlayer, 60);
		tracker.onProjectileMoved(projectileMoved(steelwillProj));

		Projectile grimspikeProj = mockProjectile(SpotanimID.GODWARS_GOBLIN3_HANDAXE_PROJ, grimspike, localPlayer, 30);
		tracker.onProjectileMoved(projectileMoved(grimspikeProj));

		when(client.isPrayerActive(Prayer.PROTECT_FROM_MELEE)).thenReturn(true);
		tracker.onHitsplatApplied(hitsplat(HitsplatID.BLOCK_ME, 0));

		when(graardor.getAnimation()).thenReturn(AnimationID.GODWARS_BANDOS_ATTACK);
		AnimationChanged graardorMelee = new AnimationChanged();
		graardorMelee.setActor(graardor);
		tracker.onAnimationChanged(graardorMelee);

		tracker.onGameTick();

		currentTick = 101;
		tracker.onHitsplatApplied(hitsplat(HitsplatID.DAMAGE_ME, 15));
		Projectile graardorRanged = mockProjectile(SpotanimID.GODWARS_BANDOS_PROJ, graardor, localPlayer, 60);
		tracker.onProjectileMoved(projectileMoved(graardorRanged));
		tracker.onGameTick();

		currentTick = 102;
		tracker.onHitsplatApplied(hitsplat(HitsplatID.DAMAGE_ME, 10));
		tracker.onGameTick();

		currentTick = 103;
		tracker.onHitsplatApplied(hitsplat(HitsplatID.DAMAGE_ME, 25));
		tracker.onGameTick();

		DamageSession.Snapshot snap = session.snapshot();
		assertEquals(50, snap.getTotalDamage());
		assertEquals(1, snap.getTotalBlockedHits());
		assertEquals(0, snap.getStats(AttackStyle.MELEE).getTotalDamage());
		assertEquals(1, snap.getStats(AttackStyle.MELEE).getBlockedHits());
		assertEquals(40, snap.getStats(AttackStyle.RANGED).getTotalDamage());
		assertEquals(10, snap.getStats(AttackStyle.MAGIC).getTotalDamage());

		// Attack Rolls: 1 Melee + 2 Ranged + 1 Magic = 4 total rolls -> Melee 25%, Ranged 50%, Magic 25%
		assertEquals(25.0, snap.getPercentage(AttackStyle.MELEE, PercentageMode.ATTACKS_ROLLED, false), 0.01);
		assertEquals(50.0, snap.getPercentage(AttackStyle.RANGED, PercentageMode.ATTACKS_ROLLED, false), 0.01);
		assertEquals(25.0, snap.getPercentage(AttackStyle.MAGIC, PercentageMode.ATTACKS_ROLLED, false), 0.01);
	}

	@Test
	public void testPauseResumeAndMonsterRemovalRecomputesTotals()
	{
		session.recordHit(AttackStyle.MELEE, "Goblin", 5, false);
		session.recordHit(AttackStyle.MAGIC, "Spiritual mage", 0, true);
		session.recordHit(AttackStyle.RANGED, "General Graardor", 28, false);
		session.recordHit(AttackStyle.MELEE, "General Graardor", 0, true);

		// Pausing ignores incoming hits
		session.setPaused(true);
		session.recordHit(AttackStyle.MAGIC, "Sergeant Steelwill", 16, false);
		assertEquals(33, session.snapshot().getTotalDamage());

		session.setPaused(false);
		session.recordHit(AttackStyle.MAGIC, "Sergeant Steelwill", 12, false);
		assertEquals(45, session.snapshot().getTotalDamage());

		// Remove killcount Goblin -> subtracts 5 Melee damage from session totals
		assertTrue(session.removeNpc("Goblin"));
		DamageSession.Snapshot afterRemove = session.snapshot();
		assertEquals(40, afterRemove.getTotalDamage());
		assertEquals(0, afterRemove.getStats(AttackStyle.MELEE).getTotalDamage());
		assertEquals(1, afterRemove.getStats(AttackStyle.MELEE).getBlockedHits());

		// Keep Only General Graardor -> isolates Graardor's 28 Ranged dmg + 1 Melee block
		assertTrue(session.keepOnlyNpc("General Graardor"));
		DamageSession.Snapshot isolated = session.snapshot();
		assertEquals(28, isolated.getTotalDamage());
		assertEquals(1, isolated.getNpcBreakdowns().size());
		assertEquals("General Graardor", isolated.getNpcBreakdowns().get(0).getNpcName());
	}

	@Test
	public void testEndgameBossesLeviathanHunllefZulrahAndJad()
	{
		NPC leviathan = mockNpc(40, "The Leviathan", new WorldArea(2875, 5365, 3, 3, 2));
		NPC hunllef = mockNpc(41, "Corrupted Hunllef", new WorldArea(2875, 5365, 3, 3, 2));
		NPC jad = mockNpc(42, "TzTok-Jad", new WorldArea(2875, 5365, 3, 3, 2));

		tracker.onProjectileMoved(projectileMoved(
			mockProjectile(SpotanimID.VFX_LEVIATHAN_01_PROJECTILE_MELEE_01, leviathan, localPlayer, 30)));
		tracker.onProjectileMoved(projectileMoved(
			mockProjectile(SpotanimID.CRYSTAL_HUNLLEF_MAGIC_TRAVEL_HM, hunllef, localPlayer, 60)));
		tracker.onGameTick();

		currentTick = 101;
		tracker.onHitsplatApplied(hitsplat(HitsplatID.DAMAGE_ME, 20)); // Leviathan Melee orb
		// Jad Ranged stomp (no projectile, 2-tick delay -> lands tick 103)
		when(jad.getAnimation()).thenReturn(AnimationID.LORDMAGMUS_SMASH);
		AnimationChanged jadRanged = new AnimationChanged();
		jadRanged.setActor(jad);
		tracker.onAnimationChanged(jadRanged);
		tracker.onGameTick();

		currentTick = 102;
		tracker.onHitsplatApplied(hitsplat(HitsplatID.DAMAGE_ME, 14)); // Hunllef Magic
		tracker.onGameTick();

		currentTick = 103;
		tracker.onHitsplatApplied(hitsplat(HitsplatID.BLOCK_ME, 0)); // Jad Ranged blocked
		tracker.onGameTick();

		DamageSession.Snapshot snap = session.snapshot();
		assertEquals(20, snap.getStats(AttackStyle.MELEE).getTotalDamage());
		assertEquals(14, snap.getStats(AttackStyle.MAGIC).getTotalDamage());
		assertEquals(1, snap.getStats(AttackStyle.RANGED).getBlockedHits());

		assertEquals("1.5k", DamageStyleTrackerOverlay.formatNumber(1480, true));
		assertEquals("1,480", DamageStyleTrackerOverlay.formatNumber(1480, false));
	}

	private NPC mockNpc(int index, String name, WorldArea area)
	{
		NPC npc = mock(NPC.class);
		when(npc.getIndex()).thenReturn(index);
		when(npc.getName()).thenReturn(name);
		when(npc.getInteracting()).thenReturn(localPlayer);
		when(npc.getWorldArea()).thenReturn(area);
		when(npc.getWorldLocation()).thenReturn(area.toWorldPoint());
		return npc;
	}

	private Projectile mockProjectile(int id, NPC source, Player target, int remainingCycles)
	{
		Projectile p = mock(Projectile.class);
		when(p.getId()).thenReturn(id);
		when(p.getSourceActor()).thenReturn(source);
		when(p.getTargetActor()).thenReturn(target);
		when(p.getRemainingCycles()).thenReturn(remainingCycles);
		return p;
	}

	private ProjectileMoved projectileMoved(Projectile p)
	{
		ProjectileMoved pm = new ProjectileMoved();
		pm.setProjectile(p);
		pm.setZ(2);
		return pm;
	}

	private HitsplatApplied hitsplat(int type, int amount)
	{
		Hitsplat h = mock(Hitsplat.class);
		when(h.getHitsplatType()).thenReturn(type);
		when(h.getAmount()).thenReturn(amount);
		HitsplatApplied ev = new HitsplatApplied();
		ev.setActor(localPlayer);
		ev.setHitsplat(h);
		return ev;
	}
}
