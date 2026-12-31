package com.damagestyletracker;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

public class DamageStyleTrackerPanel extends PluginPanel
{
	private static final Color PAUSED_AMBER = new Color(245, 185, 65);

	private final DamageStyleTrackerConfig config;
	private final DamageSession session;
	private final Runnable onResetCallback;
	private final Runnable onTogglePauseCallback;
	private final Consumer<String> onRemoveNpcCallback;
	private final Consumer<String> onKeepOnlyNpcCallback;

	private final JButton pauseBtn = new JButton("Pause");
	private final JLabel metricSubtitleLabel = new JLabel("Showing: % of Damage Taken");
	private final JLabel totalDamageValueLabel = new JLabel("0");
	private final JLabel totalBlockedValueLabel = new JLabel("0 / 0 (0%)");

	private final JPanel stylesContainer = new JPanel();
	private final EnumMap<AttackStyle, StyleCardView> styleCards = new EnumMap<>(AttackStyle.class);

	private final JPanel npcHeaderRow = new JPanel(new BorderLayout());
	private final JPanel npcContainer = new JPanel();
	private final JLabel emptyNpcLabel = new JLabel("Take hits in combat to populate breakdown.");
	private final Map<String, NpcCardView> npcCards = new LinkedHashMap<>();
	private List<String> currentNpcOrder = new ArrayList<>();

	public DamageStyleTrackerPanel(
		DamageStyleTrackerConfig config,
		DamageSession session,
		Runnable onResetCallback,
		Runnable onTogglePauseCallback,
		Consumer<String> onRemoveNpcCallback,
		Consumer<String> onKeepOnlyNpcCallback)
	{
		super(false);
		this.config = config;
		this.session = session;
		this.onResetCallback = onResetCallback;
		this.onTogglePauseCallback = onTogglePauseCallback;
		this.onRemoveNpcCallback = onRemoveNpcCallback;
		this.onKeepOnlyNpcCallback = onKeepOnlyNpcCallback;

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel mainContent = new JPanel();
		mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
		mainContent.setBackground(ColorScheme.DARK_GRAY_COLOR);
		mainContent.setBorder(new EmptyBorder(10, 10, 10, 10));

		mainContent.add(buildHeaderPanel());
		mainContent.add(Box.createRigidArea(new Dimension(0, 4)));

		metricSubtitleLabel.setFont(FontManager.getRunescapeSmallFont());
		metricSubtitleLabel.setForeground(Color.GRAY);
		metricSubtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		mainContent.add(metricSubtitleLabel);
		mainContent.add(Box.createRigidArea(new Dimension(0, 6)));

		mainContent.add(buildSummaryCard());
		mainContent.add(Box.createRigidArea(new Dimension(0, 10)));

		stylesContainer.setLayout(new BoxLayout(stylesContainer, BoxLayout.Y_AXIS));
		stylesContainer.setBackground(ColorScheme.DARK_GRAY_COLOR);
		stylesContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

		for (AttackStyle style : AttackStyle.values())
		{
			StyleCardView cardView = new StyleCardView(style);
			styleCards.put(style, cardView);
			stylesContainer.add(cardView.root);
			stylesContainer.add(cardView.spacer);
		}
		mainContent.add(stylesContainer);

		mainContent.add(Box.createRigidArea(new Dimension(0, 8)));

		npcHeaderRow.setBackground(ColorScheme.DARK_GRAY_COLOR);
		npcHeaderRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel npcHeaderLabel = new JLabel("Per-Monster Breakdown");
		npcHeaderLabel.setFont(FontManager.getRunescapeBoldFont());
		npcHeaderLabel.setForeground(Color.WHITE);
		JLabel hintLabel = new JLabel("(Right-click)");
		hintLabel.setFont(FontManager.getRunescapeSmallFont());
		hintLabel.setForeground(Color.GRAY);
		npcHeaderRow.add(npcHeaderLabel, BorderLayout.WEST);
		npcHeaderRow.add(hintLabel, BorderLayout.EAST);
		mainContent.add(npcHeaderRow);
		mainContent.add(Box.createRigidArea(new Dimension(0, 6)));

		npcContainer.setLayout(new BoxLayout(npcContainer, BoxLayout.Y_AXIS));
		npcContainer.setBackground(ColorScheme.DARK_GRAY_COLOR);
		npcContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

		emptyNpcLabel.setFont(FontManager.getRunescapeSmallFont());
		emptyNpcLabel.setForeground(Color.GRAY);
		emptyNpcLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		npcContainer.add(emptyNpcLabel);
		mainContent.add(npcContainer);

		JPanel northWrapper = new JPanel(new BorderLayout());
		northWrapper.setBackground(ColorScheme.DARK_GRAY_COLOR);
		northWrapper.add(mainContent, BorderLayout.NORTH);

		JScrollPane scrollPane = new JScrollPane(northWrapper);
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setBorder(null);
		scrollPane.setBackground(ColorScheme.DARK_GRAY_COLOR);
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);

		add(scrollPane, BorderLayout.CENTER);

		refresh();
	}

	private JPanel buildHeaderPanel()
	{
		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);
		header.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel title = new JLabel("Damage Tracker");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);

		JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
		btnPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);

		pauseBtn.setFont(FontManager.getRunescapeSmallFont());
		pauseBtn.setFocusable(false);
		pauseBtn.setMargin(new java.awt.Insets(2, 6, 2, 6));
		pauseBtn.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		pauseBtn.setForeground(Color.LIGHT_GRAY);
		pauseBtn.setToolTipText("Pause or resume recording incoming hits");
		pauseBtn.addActionListener(e ->
		{
			if (onTogglePauseCallback != null)
			{
				onTogglePauseCallback.run();
			}
		});

		JButton resetBtn = new JButton("Reset");
		resetBtn.setFont(FontManager.getRunescapeSmallFont());
		resetBtn.setFocusable(false);
		resetBtn.setMargin(new java.awt.Insets(2, 6, 2, 6));
		resetBtn.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		resetBtn.setForeground(Color.LIGHT_GRAY);
		resetBtn.setToolTipText("Reset all recorded incoming damage and blocked hit statistics");
		resetBtn.addActionListener(e ->
		{
			if (onResetCallback != null)
			{
				onResetCallback.run();
			}
		});

		btnPanel.add(pauseBtn);
		btnPanel.add(resetBtn);

		header.add(title, BorderLayout.WEST);
		header.add(btnPanel, BorderLayout.EAST);
		return header;
	}

	private JPanel buildSummaryCard()
	{
		JPanel card = new JPanel(new GridLayout(2, 2, 4, 4));
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		card.setBorder(new EmptyBorder(8, 8, 8, 8));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel dmgTitle = new JLabel("Total Damage:");
		dmgTitle.setFont(FontManager.getRunescapeSmallFont());
		dmgTitle.setForeground(Color.LIGHT_GRAY);

		totalDamageValueLabel.setFont(FontManager.getRunescapeBoldFont());
		totalDamageValueLabel.setForeground(Color.YELLOW);
		totalDamageValueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

		JLabel blkTitle = new JLabel("Blocked (0s):");
		blkTitle.setFont(FontManager.getRunescapeSmallFont());
		blkTitle.setForeground(Color.LIGHT_GRAY);

		totalBlockedValueLabel.setFont(FontManager.getRunescapeSmallFont());
		totalBlockedValueLabel.setForeground(new Color(180, 210, 230));
		totalBlockedValueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

		card.add(dmgTitle);
		card.add(totalDamageValueLabel);
		card.add(blkTitle);
		card.add(totalBlockedValueLabel);
		return card;
	}

	public void refresh()
	{
		DamageSession.Snapshot snapshot = session.snapshot();
		boolean includeTypelessPct = config.includeTypelessInPercentages();
		PercentageMode pctMode = config.percentageMode();

		// Update Pause state & subtitle in place
		if (snapshot.isPaused())
		{
			pauseBtn.setText("Resume");
			pauseBtn.setForeground(PAUSED_AMBER);
			metricSubtitleLabel.setText("PAUSED • " + pctMode.getLabel());
			metricSubtitleLabel.setForeground(PAUSED_AMBER);
		}
		else
		{
			pauseBtn.setText("Pause");
			pauseBtn.setForeground(Color.LIGHT_GRAY);
			metricSubtitleLabel.setText("Metric: " + pctMode.getLabel());
			metricSubtitleLabel.setForeground(Color.GRAY);
		}

		// Update summary totals in place
		totalDamageValueLabel.setText(String.format("%,d", snapshot.getTotalDamage()));
		int totalHits = snapshot.getTotalHits();
		int totalBlocks = snapshot.getTotalBlockedHits();
		double overallBlockPct = totalHits == 0 ? 0.0 : (totalBlocks * 100.0) / totalHits;
		totalBlockedValueLabel.setText(String.format("%,d / %,d (%.0f%%)", totalBlocks, totalHits, overallBlockPct));

		// Update style cards in place without reallocating Swing components
		for (AttackStyle style : AttackStyle.values())
		{
			StyleCardView view = styleCards.get(style);
			StyleStats stats = snapshot.getStats(style);
			boolean visible = !(style == AttackStyle.TYPELESS && stats.getTotalHits() == 0 && !includeTypelessPct);
			view.setVisible(visible);
			if (visible)
			{
				double primaryPct = snapshot.getPercentage(style, pctMode, includeTypelessPct);
				double dmgPct = snapshot.getDamagePercentage(style, includeTypelessPct);
				double rollPct = snapshot.getAttackRollPercentage(style, includeTypelessPct);
				boolean showPctBar = style.isCombatStyle() || includeTypelessPct;
				view.update(stats, primaryPct, dmgPct, rollPct, pctMode, showPctBar);
			}
		}

		// Update Per-Monster Breakdown cards in place (preserving scroll bar position)
		boolean showNpc = config.showNpcBreakdown();
		npcHeaderRow.setVisible(showNpc);
		npcContainer.setVisible(showNpc);

		if (showNpc)
		{
			updateNpcCardsInPlace(snapshot.getNpcBreakdowns(), pctMode);
		}

		revalidate();
		repaint();
	}

	private void updateNpcCardsInPlace(List<NpcDamageBreakdown> breakdowns, PercentageMode pctMode)
	{
		if (breakdowns.isEmpty())
		{
			if (!npcCards.isEmpty())
			{
				npcCards.clear();
				currentNpcOrder.clear();
				npcContainer.removeAll();
				npcContainer.add(emptyNpcLabel);
			}
			emptyNpcLabel.setVisible(true);
			return;
		}

		emptyNpcLabel.setVisible(false);

		Set<String> incomingNames = new HashSet<>(breakdowns.size());
		List<String> newOrder = new ArrayList<>(breakdowns.size());
		for (NpcDamageBreakdown npc : breakdowns)
		{
			incomingNames.add(npc.getNpcName());
			newOrder.add(npc.getNpcName());

			NpcCardView card = npcCards.get(npc.getNpcName());
			if (card == null)
			{
				card = new NpcCardView(npc.getNpcName());
				npcCards.put(npc.getNpcName(), card);
			}
			card.update(npc, pctMode);
		}

		npcCards.keySet().removeIf(name -> !incomingNames.contains(name));

		if (!newOrder.equals(currentNpcOrder))
		{
			currentNpcOrder = newOrder;
			npcContainer.removeAll();
			for (String name : newOrder)
			{
				NpcCardView card = npcCards.get(name);
				npcContainer.add(card.root);
				npcContainer.add(card.spacer);
			}
		}
	}

	private static class StyleCardView
	{
		final JPanel root = new JPanel();
		final Component spacer = Box.createRigidArea(new Dimension(0, 6));
		final JLabel rightHeaderLabel = new JLabel();
		final JProgressBar bar = new JProgressBar(0, 1000);
		final Component barSpacer = Box.createRigidArea(new Dimension(0, 4));
		final JLabel hitsLabel = new JLabel();
		final JLabel secondaryMetaLabel = new JLabel();

		StyleCardView(AttackStyle style)
		{
			root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
			root.setBackground(ColorScheme.DARKER_GRAY_COLOR);
			root.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 3, 0, 0, style.getColor()),
				new EmptyBorder(6, 8, 6, 8)
			));
			root.setAlignmentX(Component.LEFT_ALIGNMENT);

			JPanel topRow = new JPanel(new BorderLayout());
			topRow.setBackground(ColorScheme.DARKER_GRAY_COLOR);

			JLabel nameLabel = new JLabel(style.getDisplayName());
			nameLabel.setFont(FontManager.getRunescapeBoldFont());
			nameLabel.setForeground(style.getColor());

			rightHeaderLabel.setFont(FontManager.getRunescapeSmallFont());
			rightHeaderLabel.setForeground(Color.WHITE);

			topRow.add(nameLabel, BorderLayout.WEST);
			topRow.add(rightHeaderLabel, BorderLayout.EAST);
			root.add(topRow);

			root.add(barSpacer);
			bar.setForeground(style.getColor());
			bar.setBackground(ColorScheme.DARK_GRAY_COLOR);
			bar.setBorderPainted(false);
			bar.setPreferredSize(new Dimension(0, 6));
			bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
			root.add(bar);

			root.add(Box.createRigidArea(new Dimension(0, 4)));
			JPanel metaRow = new JPanel(new BorderLayout());
			metaRow.setBackground(ColorScheme.DARKER_GRAY_COLOR);

			hitsLabel.setFont(FontManager.getRunescapeSmallFont());
			hitsLabel.setForeground(Color.LIGHT_GRAY);

			secondaryMetaLabel.setFont(FontManager.getRunescapeSmallFont());
			secondaryMetaLabel.setForeground(Color.GRAY);

			metaRow.add(hitsLabel, BorderLayout.WEST);
			metaRow.add(secondaryMetaLabel, BorderLayout.EAST);
			root.add(metaRow);
		}

		void setVisible(boolean visible)
		{
			root.setVisible(visible);
			spacer.setVisible(visible);
		}

		void update(
			StyleStats stats,
			double primaryPct,
			double dmgPct,
			double rollPct,
			PercentageMode mode,
			boolean showPctBar)
		{
			String headerText = showPctBar
				? String.format("%.1f%% (%,d dmg)", primaryPct, stats.getTotalDamage())
				: String.format("%,d dmg", stats.getTotalDamage());
			rightHeaderLabel.setText(headerText);

			barSpacer.setVisible(showPctBar);
			bar.setVisible(showPctBar);
			if (showPctBar)
			{
				bar.setValue((int) Math.round(primaryPct * 10.0));
			}

			hitsLabel.setText(String.format("Hits: %d | Blk: %d (%.0f%%)",
				stats.getDamagingHits(),
				stats.getBlockedHits(),
				stats.getBlockPercentage()));

			if (showPctBar)
			{
				String altMetric = (mode == PercentageMode.ATTACKS_ROLLED)
					? String.format("Dmg: %.0f%% | Max: %d", dmgPct, stats.getMaxHit())
					: String.format("Roll: %.0f%% | Max: %d", rollPct, stats.getMaxHit());
				secondaryMetaLabel.setText(altMetric);
			}
			else
			{
				secondaryMetaLabel.setText(String.format("Max: %d", stats.getMaxHit()));
			}
		}
	}

	private class NpcCardView
	{
		final JPanel root = new JPanel();
		final Component spacer = Box.createRigidArea(new Dimension(0, 6));
		final JLabel totalLabel = new JLabel();
		final EnumMap<AttackStyle, JPanel> styleRowPanels = new EnumMap<>(AttackStyle.class);
		final EnumMap<AttackStyle, JLabel> styleDetailLabels = new EnumMap<>(AttackStyle.class);

		NpcCardView(String npcName)
		{
			root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
			root.setBackground(ColorScheme.DARKER_GRAY_COLOR);
			root.setBorder(new EmptyBorder(6, 8, 6, 8));
			root.setAlignmentX(Component.LEFT_ALIGNMENT);

			JPopupMenu popup = new JPopupMenu();
			JMenuItem removeItem = new JMenuItem("Remove \"" + npcName + "\"");
			removeItem.addActionListener(e ->
			{
				if (onRemoveNpcCallback != null)
				{
					onRemoveNpcCallback.accept(npcName);
				}
			});
			JMenuItem keepOnlyItem = new JMenuItem("Keep Only \"" + npcName + "\"");
			keepOnlyItem.addActionListener(e ->
			{
				if (onKeepOnlyNpcCallback != null)
				{
					onKeepOnlyNpcCallback.accept(npcName);
				}
			});
			popup.add(removeItem);
			popup.add(keepOnlyItem);
			root.setComponentPopupMenu(popup);
			root.setToolTipText("Right-click to remove or isolate this monster");

			JPanel header = new JPanel(new BorderLayout());
			header.setBackground(ColorScheme.DARKER_GRAY_COLOR);
			header.setInheritsPopupMenu(true);

			JLabel nameLabel = new JLabel(npcName);
			nameLabel.setFont(FontManager.getRunescapeBoldFont().deriveFont(Font.BOLD));
			nameLabel.setForeground(Color.WHITE);
			nameLabel.setInheritsPopupMenu(true);

			totalLabel.setFont(FontManager.getRunescapeSmallFont());
			totalLabel.setForeground(Color.YELLOW);
			totalLabel.setInheritsPopupMenu(true);

			header.add(nameLabel, BorderLayout.WEST);
			header.add(totalLabel, BorderLayout.EAST);
			root.add(header);

			for (AttackStyle style : AttackStyle.values())
			{
				JPanel rowWrapper = new JPanel();
				rowWrapper.setLayout(new BoxLayout(rowWrapper, BoxLayout.Y_AXIS));
				rowWrapper.setBackground(ColorScheme.DARKER_GRAY_COLOR);
				rowWrapper.setInheritsPopupMenu(true);

				rowWrapper.add(Box.createRigidArea(new Dimension(0, 2)));
				JPanel row = new JPanel(new BorderLayout());
				row.setBackground(ColorScheme.DARKER_GRAY_COLOR);
				row.setInheritsPopupMenu(true);

				JLabel styleLabel = new JLabel("• " + style.getShortName());
				styleLabel.setFont(FontManager.getRunescapeSmallFont());
				styleLabel.setForeground(style.getColor());
				styleLabel.setInheritsPopupMenu(true);

				JLabel detailLabel = new JLabel();
				detailLabel.setFont(FontManager.getRunescapeSmallFont());
				detailLabel.setForeground(Color.LIGHT_GRAY);
				detailLabel.setInheritsPopupMenu(true);

				row.add(styleLabel, BorderLayout.WEST);
				row.add(detailLabel, BorderLayout.EAST);
				rowWrapper.add(row);

				styleRowPanels.put(style, rowWrapper);
				styleDetailLabels.put(style, detailLabel);
				root.add(rowWrapper);
			}
		}

		void update(NpcDamageBreakdown npc, PercentageMode mode)
		{
			int npcTotalDmg = npc.getTotalDamage();
			int npcTotalHits = npc.getTotalHits();
			totalLabel.setText(String.format("%,d dmg | %d blk", npcTotalDmg, npc.getTotalBlockedHits()));

			for (AttackStyle style : AttackStyle.values())
			{
				StyleStats stats = npc.getStyleStats().get(style);
				JPanel rowPanel = styleRowPanels.get(style);
				if (stats.getTotalHits() == 0)
				{
					rowPanel.setVisible(false);
					continue;
				}

				rowPanel.setVisible(true);
				double stylePct;
				if (mode == PercentageMode.ATTACKS_ROLLED)
				{
					stylePct = npcTotalHits > 0 ? (stats.getTotalHits() * 100.0) / npcTotalHits : 0.0;
				}
				else
				{
					stylePct = npcTotalDmg > 0 ? (stats.getTotalDamage() * 100.0) / npcTotalDmg : 0.0;
				}

				styleDetailLabels.get(style).setText(String.format("%.0f%% (%,d dmg, %d hit, %d blk)",
					stylePct,
					stats.getTotalDamage(),
					stats.getDamagingHits(),
					stats.getBlockedHits()));
			}
		}
	}
}
