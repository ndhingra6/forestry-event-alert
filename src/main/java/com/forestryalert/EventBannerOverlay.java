package com.forestryalert;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/**
 * A small panel listing the Forestry events currently near the player.
 * The title blinks while the screen flash is running.
 */
@Singleton
class EventBannerOverlay extends OverlayPanel
{
	private static final Color NEW_COLOR = new Color(255, 215, 0);

	private final ForestryAlertPlugin plugin;
	private final ForestryAlertConfig config;

	@Inject
	EventBannerOverlay(ForestryAlertPlugin plugin, ForestryAlertConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_CENTER);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		if (!config.showBanner())
		{
			return null;
		}

		List<ForestryEvent> active = new ArrayList<>();
		for (ForestryEvent fe : plugin.getActiveEvents().keySet())
		{
			if (fe.isEnabled(config))
			{
				active.add(fe);
			}
		}

		Map<ForestryEvent, Long> recent = plugin.getRecentAlerts();
		long now = System.currentTimeMillis();
		long newWindow = Math.max(5, config.flashDuration()) * 1000L;

		// The "::forestryalert" test alert has no real event in the scene; show it while it's new.
		Long testAlert = recent.get(ForestryEvent.RISING_ROOTS);
		if (active.isEmpty() && testAlert != null && now - testAlert < newWindow)
		{
			active.add(ForestryEvent.RISING_ROOTS);
		}

		if (active.isEmpty())
		{
			return null;
		}

		boolean blinkOn = (now / 400) % 2 == 0;
		boolean anyNew = false;
		for (ForestryEvent fe : active)
		{
			Long t = recent.get(fe);
			anyNew |= t != null && now - t < newWindow;
		}

		Color highlight = config.highlightColor();
		Color titleColor = anyNew && blinkOn ? NEW_COLOR : new Color(highlight.getRed(), highlight.getGreen(), highlight.getBlue());
		panelComponent.getChildren().add(TitleComponent.builder()
			.text(active.size() == 1 ? "Forestry event!" : "Forestry events!")
			.color(titleColor)
			.build());

		for (ForestryEvent fe : active)
		{
			Long t = recent.get(fe);
			boolean isNew = t != null && now - t < newWindow;
			panelComponent.getChildren().add(LineComponent.builder()
				.left(fe.getDisplayName())
				.right(isNew ? "NEW" : "")
				.rightColor(NEW_COLOR)
				.build());
		}

		return super.render(g);
	}
}
