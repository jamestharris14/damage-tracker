package com.damagestyletracker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;

public class DamageSession
{
	@Getter
	public static class Snapshot
	{
		private final EnumMap<AttackStyle, StyleStats> styleStats;
		private final List<NpcDamageBreakdown> npcBreakdowns;
		private final int totalDamage;
		private final int combatStyleDamage;
		private final int totalHits;
		private final int combatStyleHits;
		private final int totalBlockedHits;
		private final long sessionStartMillis;
		private final boolean paused;

		public Snapshot(
			EnumMap<AttackStyle, StyleStats> styleStats,
			List<NpcDamageBreakdown> npcBreakdowns,
			long sessionStartMillis,
			boolean paused)
		{
			this.styleStats = styleStats;
			this.npcBreakdowns = npcBreakdowns;
			this.sessionStartMillis = sessionStartMillis;
			this.paused = paused;

			int dmg = 0;
			int combatDmg = 0;
			int hits = 0;
			int combatHits = 0;
			int blocks = 0;

			for (Map.Entry<AttackStyle, StyleStats> entry : styleStats.entrySet())
			{
				StyleStats s = entry.getValue();
				dmg += s.getTotalDamage();
				hits += s.getTotalHits();
				blocks += s.getBlockedHits();
				if (entry.getKey().isCombatStyle())
				{
					combatDmg += s.getTotalDamage();
					combatHits += s.getTotalHits();
				}
			}

			this.totalDamage = dmg;
			this.combatStyleDamage = combatDmg;
			this.totalHits = hits;
			this.combatStyleHits = combatHits;
			this.totalBlockedHits = blocks;
		}

		public double getDamagePercentage(AttackStyle style, boolean includeTypeless)
		{
			if (!includeTypeless && !style.isCombatStyle())
			{
				return 0.0;
			}
			int denominator = includeTypeless ? totalDamage : combatStyleDamage;
			if (denominator <= 0)
			{
				return 0.0;
			}
			return (styleStats.get(style).getTotalDamage() * 100.0) / denominator;
		}

		public double getAttackRollPercentage(AttackStyle style, boolean includeTypeless)
		{
			if (!includeTypeless && !style.isCombatStyle())
			{
				return 0.0;
			}
			int denominator = includeTypeless ? totalHits : combatStyleHits;
			if (denominator <= 0)
			{
				return 0.0;
			}
			return (styleStats.get(style).getTotalHits() * 100.0) / denominator;
		}

		public double getPercentage(AttackStyle style, PercentageMode mode, boolean includeTypeless)
		{
			if (mode == PercentageMode.ATTACKS_ROLLED)
			{
				return getAttackRollPercentage(style, includeTypeless);
			}
			return getDamagePercentage(style, includeTypeless);
		}

		public StyleStats getStats(AttackStyle style)
		{
			return styleStats.get(style);
		}
	}

	private final EnumMap<AttackStyle, StyleStats> styleStats = new EnumMap<>(AttackStyle.class);
	private final Map<String, NpcDamageBreakdown> npcBreakdowns = new LinkedHashMap<>();
	private long sessionStartMillis = System.currentTimeMillis();
	private long lastHitMillis = 0L;
	private boolean paused = false;

	public DamageSession()
	{
		for (AttackStyle style : AttackStyle.values())
		{
			styleStats.put(style, new StyleStats());
		}
	}

	public synchronized boolean isPaused()
	{
		return paused;
	}

	public synchronized void setPaused(boolean paused)
	{
		this.paused = paused;
	}

	public synchronized boolean togglePaused()
	{
		this.paused = !this.paused;
		return this.paused;
	}

	public synchronized void recordHit(AttackStyle style, String sourceName, int damage, boolean blocked)
	{
		if (paused)
		{
			return;
		}

		AttackStyle resolvedStyle = style != null ? style : AttackStyle.TYPELESS;
		String resolvedSource = (sourceName == null || sourceName.trim().isEmpty()) ? "Unknown" : sourceName.trim();

		if (lastHitMillis == 0L)
		{
			sessionStartMillis = System.currentTimeMillis();
		}
		lastHitMillis = System.currentTimeMillis();

		styleStats.get(resolvedStyle).recordHit(damage, blocked);
		npcBreakdowns
			.computeIfAbsent(resolvedSource, NpcDamageBreakdown::new)
			.recordHit(resolvedStyle, damage, blocked);
	}

	/**
	 * Removes a specific monster from the session and recomputes overall totals from remaining monsters.
	 */
	public synchronized boolean removeNpc(String npcName)
	{
		if (npcName == null || npcBreakdowns.remove(npcName) == null)
		{
			return false;
		}
		recomputeTotalsFromNpcs();
		return true;
	}

	/**
	 * Removes all monsters except the specified monster and recomputes overall totals.
	 */
	public synchronized boolean keepOnlyNpc(String npcName)
	{
		if (npcName == null || !npcBreakdowns.containsKey(npcName))
		{
			return false;
		}
		Iterator<String> it = npcBreakdowns.keySet().iterator();
		boolean changed = false;
		while (it.hasNext())
		{
			if (!it.next().equals(npcName))
			{
				it.remove();
				changed = true;
			}
		}
		if (changed)
		{
			recomputeTotalsFromNpcs();
		}
		return changed;
	}

	private void recomputeTotalsFromNpcs()
	{
		for (StyleStats stats : styleStats.values())
		{
			stats.reset();
		}
		for (NpcDamageBreakdown npc : npcBreakdowns.values())
		{
			for (AttackStyle style : AttackStyle.values())
			{
				styleStats.get(style).mergeFrom(npc.getStyleStats().get(style));
			}
		}
		if (npcBreakdowns.isEmpty())
		{
			lastHitMillis = 0L;
		}
	}

	public synchronized void reset()
	{
		for (StyleStats stats : styleStats.values())
		{
			stats.reset();
		}
		npcBreakdowns.clear();
		sessionStartMillis = System.currentTimeMillis();
		lastHitMillis = 0L;
	}

	public synchronized long getLastHitMillis()
	{
		return lastHitMillis;
	}

	public synchronized Snapshot snapshot()
	{
		EnumMap<AttackStyle, StyleStats> statsCopy = new EnumMap<>(AttackStyle.class);
		for (Map.Entry<AttackStyle, StyleStats> entry : styleStats.entrySet())
		{
			statsCopy.put(entry.getKey(), new StyleStats(entry.getValue()));
		}

		List<NpcDamageBreakdown> npcsCopy = new ArrayList<>(npcBreakdowns.size());
		for (NpcDamageBreakdown breakdown : npcBreakdowns.values())
		{
			npcsCopy.add(new NpcDamageBreakdown(breakdown));
		}
		npcsCopy.sort(Comparator
			.comparingInt(NpcDamageBreakdown::getTotalDamage)
			.thenComparingInt(NpcDamageBreakdown::getTotalHits)
			.reversed());

		return new Snapshot(statsCopy, npcsCopy, sessionStartMillis, paused);
	}
}
