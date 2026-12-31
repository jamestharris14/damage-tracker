package com.damagestyletracker;

import lombok.Getter;

@Getter
public class StyleStats
{
	private int totalDamage;
	private int damagingHits;
	private int blockedHits;
	private int maxHit;

	public StyleStats()
	{
	}

	public StyleStats(StyleStats other)
	{
		this.totalDamage = other.totalDamage;
		this.damagingHits = other.damagingHits;
		this.blockedHits = other.blockedHits;
		this.maxHit = other.maxHit;
	}

	public void recordHit(int damage, boolean blocked)
	{
		if (blocked || damage <= 0)
		{
			blockedHits++;
		}
		else
		{
			totalDamage += damage;
			damagingHits++;
			if (damage > maxHit)
			{
				maxHit = damage;
			}
		}
	}

	public int getTotalHits()
	{
		return damagingHits + blockedHits;
	}

	public double getAverageHit()
	{
		int totalHits = getTotalHits();
		return totalHits == 0 ? 0.0 : (double) totalDamage / totalHits;
	}

	public double getBlockPercentage()
	{
		int totalHits = getTotalHits();
		return totalHits == 0 ? 0.0 : (blockedHits * 100.0) / totalHits;
	}

	public void mergeFrom(StyleStats other)
	{
		if (other == null)
		{
			return;
		}
		this.totalDamage += other.totalDamage;
		this.damagingHits += other.damagingHits;
		this.blockedHits += other.blockedHits;
		if (other.maxHit > this.maxHit)
		{
			this.maxHit = other.maxHit;
		}
	}

	public void reset()
	{
		totalDamage = 0;
		damagingHits = 0;
		blockedHits = 0;
		maxHit = 0;
	}
}
