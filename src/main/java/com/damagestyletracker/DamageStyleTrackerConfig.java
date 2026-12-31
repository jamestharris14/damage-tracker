package com.damagestyletracker;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(DamageStyleTrackerConfig.GROUP)
public interface DamageStyleTrackerConfig extends Config
{
	String GROUP = "damagestyletracker";

	@ConfigSection(
		name = "In-Game Overlay",
		description = "Settings for the draggable in-game damage breakdown overlay",
		position = 0
	)
	String overlaySection = "overlaySection";

	@ConfigSection(
		name = "Side Panel",
		description = "Settings for the RuneLite sidebar panel",
		position = 1
	)
	String panelSection = "panelSection";

	@ConfigSection(
		name = "Tracking Rules",
		description = "Configure how incoming damage, blocked hits, and percentages are calculated",
		position = 2
	)
	String trackingSection = "trackingSection";

	@ConfigItem(
		keyName = "showOverlay",
		name = "Show In-Game Overlay",
		description = "Toggle the in-game overlay showing incoming damage percentages by attack style",
		section = overlaySection,
		position = 0
	)
	default boolean showOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "overlayDisplayMode",
		name = "Overlay Format",
		description = "Choose what stats are shown on each style row in the overlay",
		section = overlaySection,
		position = 1
	)
	default OverlayDisplayMode overlayDisplayMode()
	{
		return OverlayDisplayMode.FULL_WITH_BLOCKS;
	}

	@ConfigItem(
		keyName = "compactOverlayNumbers",
		name = "Compact Large Numbers",
		description = "Abbreviate 1,000+ values as 1.4k in the overlay to keep long trips compact",
		section = overlaySection,
		position = 2
	)
	default boolean compactOverlayNumbers()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showBlockedSummaryInOverlay",
		name = "Show Total Blocked Row",
		description = "Show total blocked/0-damage hits summary row in the overlay",
		section = overlaySection,
		position = 3
	)
	default boolean showBlockedSummaryInOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showTypelessInOverlay",
		name = "Show Other / Typeless Row",
		description = "Show the Other / Typeless row in the overlay when typeless damage has been taken",
		section = overlaySection,
		position = 4
	)
	default boolean showTypelessInOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideOverlayWhenEmpty",
		name = "Hide Overlay When Empty",
		description = "Hide the in-game overlay until at least one hit has been recorded",
		section = overlaySection,
		position = 5
	)
	default boolean hideOverlayWhenEmpty()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showSidePanel",
		name = "Show Sidebar Panel",
		description = "Display the Damage Style Tracker tab in the RuneLite side panel",
		section = panelSection,
		position = 0
	)
	default boolean showSidePanel()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showNpcBreakdown",
		name = "Show Per-Monster Breakdown",
		description = "Show per-monster damage and blocked-hit breakdown cards in the side panel",
		section = panelSection,
		position = 1
	)
	default boolean showNpcBreakdown()
	{
		return true;
	}

	@ConfigItem(
		keyName = "percentageMode",
		name = "Primary Percentage Metric",
		description = "Calculate style % by actual HP damage taken or by total attacks rolled (hits + blocked 0s)",
		section = trackingSection,
		position = 0
	)
	default PercentageMode percentageMode()
	{
		return PercentageMode.DAMAGE_TAKEN;
	}

	@ConfigItem(
		keyName = "includeTypelessInPercentages",
		name = "Include Typeless in % Split",
		description = "If disabled, style % is calculated across Melee/Ranged/Magic only. If enabled, Other/Typeless is included in the 100% total.",
		section = trackingSection,
		position = 1
	)
	default boolean includeTypelessInPercentages()
	{
		return false;
	}

	@ConfigItem(
		keyName = "trackStatusDamage",
		name = "Track Poison / Venom / Burn",
		description = "Record poison, venom, disease, bleed, and burn damage under Other / Typeless",
		section = trackingSection,
		position = 2
	)
	default boolean trackStatusDamage()
	{
		return true;
	}

	@Range(min = 0, max = 120)
	@ConfigItem(
		keyName = "autoResetMinutes",
		name = "Auto-Reset Timeout (min)",
		description = "Automatically reset the session when taking a hit after X minutes out of combat (0 = never auto-reset)",
		section = trackingSection,
		position = 3
	)
	default int autoResetMinutes()
	{
		return 0;
	}
}
