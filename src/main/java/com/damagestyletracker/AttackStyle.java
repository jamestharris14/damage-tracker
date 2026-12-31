package com.damagestyletracker;

import java.awt.Color;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AttackStyle
{
	MELEE("Melee", "MELEE", new Color(225, 75, 65)),
	RANGED("Ranged", "RANGE", new Color(85, 195, 85)),
	MAGIC("Magic", "MAGIC", new Color(75, 150, 240)),
	TYPELESS("Other / Typeless", "OTHER", new Color(175, 130, 215));

	private final String displayName;
	private final String shortName;
	private final Color color;

	public boolean isCombatStyle()
	{
		return this == MELEE || this == RANGED || this == MAGIC;
	}
}
