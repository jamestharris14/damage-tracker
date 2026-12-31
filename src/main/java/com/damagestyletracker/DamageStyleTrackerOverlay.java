package com.damagestyletracker;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.MenuAction;
import net.runelite.client.ui.overlay.OverlayMenuEntry;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

public class DamageStyleTrackerOverlay extends OverlayPanel
{
	public static final String RESET_MENU_OPTION = "Reset";
	public static final String PAUSE_MENU_OPTION = "Pause / Resume";
	public static final String OVERLAY_TARGET_NAME = "Damage Style Tracker";

	private static final int MIN_OVERLAY_WIDTH = 195;
	private static final int COLUMN_GAP_PX = 22;
	private static final int BORDER_PADDING_PX = 16;

	private final DamageStyleTrackerConfig config;
	private final DamageSession session;

	@Inject
	public DamageStyleTrackerOverlay(DamageStyleTrackerPlugin plugin, DamageStyleTrackerConfig config, DamageSession session)
	{
		super(plugin);
		this.config = config;
		this.session = session;

		setPosition(OverlayPosition.TOP_LEFT);
		getMenuEntries().add(new OverlayMenuEntry(MenuAction.RUNELITE_OVERLAY_CONFIG, "Configure", OVERLAY_TARGET_NAME));
		getMenuEntries().add(new OverlayMenuEntry(MenuAction.RUNELITE_OVERLAY, PAUSE_MENU_OPTION, OVERLAY_TARGET_NAME));
		getMenuEntries().add(new OverlayMenuEntry(MenuAction.RUNELITE_OVERLAY, RESET_MENU_OPTION, OVERLAY_TARGET_NAME));
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showOverlay())
		{
			return null;
		}

		DamageSession.Snapshot snapshot = session.snapshot();
		if (config.hideOverlayWhenEmpty() && snapshot.getTotalHits() == 0)
		{
			return null;
		}

		PercentageMode pctMode = config.percentageMode();
		String baseTitle = pctMode == PercentageMode.ATTACKS_ROLLED ? "Attacks Rolled" : "Damage Taken";
		String titleText = snapshot.isPaused() ? baseTitle + " [PAUSED]" : baseTitle;
		Color titleColor = snapshot.isPaused() ? new Color(255, 195, 70) : Color.WHITE;

		panelComponent.getChildren().add(TitleComponent.builder()
			.text(titleText)
			.color(titleColor)
			.build());

		FontMetrics fm = graphics.getFontMetrics();
		int maxWidth = Math.max(MIN_OVERLAY_WIDTH, fm.stringWidth(titleText) + BORDER_PADDING_PX);

		boolean includeTypelessPct = config.includeTypelessInPercentages();
		OverlayDisplayMode mode = config.overlayDisplayMode();
		boolean compact = config.compactOverlayNumbers();

		for (AttackStyle style : AttackStyle.values())
		{
			StyleStats stats = snapshot.getStats(style);
			if (style == AttackStyle.TYPELESS)
			{
				if (!config.showTypelessInOverlay())
				{
					continue;
				}
				if (stats.getTotalHits() == 0 && !includeTypelessPct)
				{
					continue;
				}
			}

			String leftText = style == AttackStyle.TYPELESS ? "Other" : style.getDisplayName();
			double pct = snapshot.getPercentage(style, pctMode, includeTypelessPct);
			String rightText = formatStyleValue(style, stats, pct, mode, includeTypelessPct, compact);

			maxWidth = Math.max(maxWidth, measureRowWidth(fm, leftText, rightText));

			panelComponent.getChildren().add(LineComponent.builder()
				.left(leftText)
				.leftColor(style.getColor())
				.right(rightText)
				.rightColor(Color.WHITE)
				.build());
		}

		String totalDmgLeft = "Total Dmg";
		String totalDmgRight = formatNumber(snapshot.getTotalDamage(), compact);
		maxWidth = Math.max(maxWidth, measureRowWidth(fm, totalDmgLeft, totalDmgRight));

		panelComponent.getChildren().add(LineComponent.builder()
			.left(totalDmgLeft)
			.leftColor(Color.LIGHT_GRAY)
			.right(totalDmgRight)
			.rightColor(Color.YELLOW)
			.build());

		if (config.showBlockedSummaryInOverlay())
		{
			String blkLeft = "Blocked (0s)";
			String blkRight = formatNumber(snapshot.getTotalBlockedHits(), compact)
				+ " / " + formatNumber(snapshot.getTotalHits(), compact);
			maxWidth = Math.max(maxWidth, measureRowWidth(fm, blkLeft, blkRight));

			panelComponent.getChildren().add(LineComponent.builder()
				.left(blkLeft)
				.leftColor(Color.LIGHT_GRAY)
				.right(blkRight)
				.rightColor(new Color(180, 210, 230))
				.build());
		}

		panelComponent.setPreferredSize(new Dimension(maxWidth, 0));
		return super.render(graphics);
	}

	private static int measureRowWidth(FontMetrics fm, String left, String right)
	{
		return fm.stringWidth(left) + COLUMN_GAP_PX + fm.stringWidth(right) + BORDER_PADDING_PX;
	}

	static String formatStyleValue(
		AttackStyle style,
		StyleStats stats,
		double pct,
		OverlayDisplayMode mode,
		boolean includeTypelessPct,
		boolean compact)
	{
		boolean hasPct = style.isCombatStyle() || includeTypelessPct;
		String dmgStr = formatNumber(stats.getTotalDamage(), compact);
		String blkStr = formatNumber(stats.getBlockedHits(), compact);

		switch (mode)
		{
			case PERCENT_ONLY:
				return hasPct ? String.format("%.1f%%", pct) : dmgStr;

			case DAMAGE_ONLY:
				return dmgStr;

			case PERCENT_AND_DAMAGE:
				return hasPct
					? String.format("%.0f%% (%s)", pct, dmgStr)
					: dmgStr;

			case FULL_WITH_BLOCKS:
			default:
				return hasPct
					? String.format("%.0f%% (%s | %s blk)", pct, dmgStr, blkStr)
					: String.format("%s (%s blk)", dmgStr, blkStr);
		}
	}

	static String formatNumber(int value, boolean compact)
	{
		if (!compact || value < 1_000)
		{
			return String.format("%,d", value);
		}
		if (value < 1_000_000)
		{
			return String.format("%.1fk", value / 1_000.0);
		}
		return String.format("%.2fM", value / 1_000_000.0);
	}
}
