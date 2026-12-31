package com.damagestyletracker;

import java.util.EnumMap;
import java.util.Map;
import lombok.Getter;

@Getter
public class NpcDamageBreakdown
{
	private final String npcName;
	private final EnumMap<AttackStyle, StyleStats> styleStats = new EnumMap<>(AttackStyle.class);

	public NpcDamageBreakdown(String npcName)
	{
		this.npcName = npcName;
		for (AttackStyle style : AttackStyle.values())
		{
			styleStats.put(style, new StyleStats());
		}
	}

	public NpcDamageBreakdown(NpcDamageBreakdown other)
	{
		this.npcName = other.npcName;
		for (Map.Entry<AttackStyle, StyleStats> entry : other.styleStats.entrySet())
		{
			this.styleStats.put(entry.getKey(), new StyleStats(entry.getValue()));
		}
	}

	public void recordHit(AttackStyle style, int damage, boolean blocked)
	{
		styleStats.get(style).recordHit(damage, blocked);
	}

	public int getTotalDamage()
	{
		int sum = 0;
		for (StyleStats stats : styleStats.values())
		{
			sum += stats.getTotalDamage();
		}
		return sum;
	}

	public int getTotalBlockedHits()
	{
		int sum = 0;
		for (StyleStats stats : styleStats.values())
		{
			sum += stats.getBlockedHits();
		}
		return sum;
	}

	public int getTotalHits()
	{
		int sum = 0;
		for (StyleStats stats : styleStats.values())
		{
			sum += stats.getTotalHits();
		}
		return sum;
	}
}
