package com.damagestyletracker;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OverlayDisplayMode
{
	PERCENT_AND_DAMAGE("% and Damage"),
	PERCENT_ONLY("% Only"),
	DAMAGE_ONLY("Damage Only"),
	FULL_WITH_BLOCKS("% + Damage + Blocks");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}
}
