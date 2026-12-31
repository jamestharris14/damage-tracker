package com.damagestyletracker;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PercentageMode
{
	DAMAGE_TAKEN("% of Damage Taken"),
	ATTACKS_ROLLED("% of Attacks Rolled");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}
}
