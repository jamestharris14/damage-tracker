package com.damagestyletracker;

import com.google.inject.Binder;
import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.GameState;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.OverlayMenuClicked;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "Damage Style Tracker",
	description = "Tracks incoming damage and blocked hits sorted by attack style (Melee, Ranged, Magic, Typeless)",
	tags = {"damage", "combat", "tracker", "style", "defence", "tank", "boss", "gwd", "raids", "toa", "cox"}
)
public class DamageStyleTrackerPlugin extends Plugin
{
	@Inject
	private DamageStyleTrackerConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private DamageSession session;

	@Inject
	private IncomingAttackTracker attackTracker;

	@Inject
	private DamageStyleTrackerOverlay overlay;

	private DamageStyleTrackerPanel panel;
	private NavigationButton navButton;
	private boolean navButtonAdded;

	@Override
	public void configure(Binder binder)
	{
		binder.bind(DamageSession.class).asEagerSingleton();
	}

	@Provides
	DamageStyleTrackerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(DamageStyleTrackerConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);

		panel = new DamageStyleTrackerPanel(
			config,
			session,
			this::resetSession,
			this::togglePause,
			this::removeNpc,
			this::keepOnlyNpc
		);

		BufferedImage icon = ImageUtil.loadImageResource(DamageStyleTrackerPlugin.class, "icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Damage Style Tracker")
			.icon(icon)
			.priority(6)
			.panel(panel)
			.build();

		updateSidePanelVisibility();
		refreshPanelAsync();
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		removeSidePanel();
		attackTracker.clearPending();
		panel = null;
		navButton = null;
	}

	public void resetSession()
	{
		session.reset();
		attackTracker.clearPending();
		refreshPanelAsync();
	}

	public void togglePause()
	{
		boolean nowPaused = session.togglePaused();
		if (nowPaused)
		{
			attackTracker.clearPending();
		}
		refreshPanelAsync();
	}

	public void removeNpc(String npcName)
	{
		if (session.removeNpc(npcName))
		{
			refreshPanelAsync();
		}
	}

	public void keepOnlyNpc(String npcName)
	{
		if (session.keepOnlyNpc(npcName))
		{
			refreshPanelAsync();
		}
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		attackTracker.onProjectileMoved(event);
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		attackTracker.onAnimationChanged(event);
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (attackTracker.onHitsplatApplied(event))
		{
			refreshPanelAsync();
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (attackTracker.onGameTick())
		{
			refreshPanelAsync();
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			attackTracker.clearPending();
		}
	}

	@Subscribe
	public void onOverlayMenuClicked(OverlayMenuClicked event)
	{
		if (event.getOverlay() != overlay)
		{
			return;
		}
		String option = event.getEntry().getOption();
		if (DamageStyleTrackerOverlay.RESET_MENU_OPTION.equals(option))
		{
			resetSession();
		}
		else if (DamageStyleTrackerOverlay.PAUSE_MENU_OPTION.equals(option))
		{
			togglePause();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!DamageStyleTrackerConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}

		if ("showSidePanel".equals(event.getKey()))
		{
			SwingUtilities.invokeLater(this::updateSidePanelVisibility);
		}

		refreshPanelAsync();
	}

	private void updateSidePanelVisibility()
	{
		if (navButton == null)
		{
			return;
		}

		if (config.showSidePanel() && !navButtonAdded)
		{
			clientToolbar.addNavigation(navButton);
			navButtonAdded = true;
		}
		else if (!config.showSidePanel() && navButtonAdded)
		{
			clientToolbar.removeNavigation(navButton);
			navButtonAdded = false;
		}
	}

	private void removeSidePanel()
	{
		if (navButton != null && navButtonAdded)
		{
			clientToolbar.removeNavigation(navButton);
			navButtonAdded = false;
		}
	}

	private void refreshPanelAsync()
	{
		DamageStyleTrackerPanel currentPanel = this.panel;
		if (currentPanel != null)
		{
			SwingUtilities.invokeLater(currentPanel::refresh);
		}
	}
}
