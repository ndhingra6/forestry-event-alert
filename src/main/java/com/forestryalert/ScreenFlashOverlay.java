package com.forestryalert;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Stroke;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Tints or borders the whole game screen for a few seconds after an event appears.
 */
@Singleton
class ScreenFlashOverlay extends Overlay
{
	private static final int BORDER_WIDTH = 14;
	private static final double PULSE_PERIOD_MS = 600.0;

	private final Client client;
	private final ForestryAlertConfig config;

	private volatile long flashStart;
	private volatile long flashEnd;
	private volatile Color flashColor;

	@Inject
	ScreenFlashOverlay(Client client, ForestryAlertConfig config)
	{
		this.client = client;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(PRIORITY_HIGHEST);
		setMovable(false);
		setResettable(false);
	}

	void start()
	{
		start(config.flashColor());
	}

	void start(Color color)
	{
		flashColor = color;
		long now = System.currentTimeMillis();
		flashStart = now;
		flashEnd = now + config.flashDuration() * 1000L;
	}

	void stop()
	{
		flashEnd = 0;
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		long now = System.currentTimeMillis();
		FlashStyle style = config.flashStyle();
		if (style == FlashStyle.NONE || now >= flashEnd)
		{
			return null;
		}

		Color base = flashColor != null ? flashColor : config.flashColor();
		double strength = 1.0;
		if (style == FlashStyle.PULSE || style == FlashStyle.BORDER)
		{
			double phase = ((now - flashStart) % PULSE_PERIOD_MS) / PULSE_PERIOD_MS;
			strength = 0.5 + 0.5 * Math.cos(phase * 2 * Math.PI);
		}
		// Fade out over the last 500ms so the flash doesn't end abruptly.
		long remaining = flashEnd - now;
		if (remaining < 500)
		{
			strength *= remaining / 500.0;
		}

		int alpha = (int) Math.round(base.getAlpha() * strength);
		Color color = new Color(base.getRed(), base.getGreen(), base.getBlue(), Math.max(0, Math.min(255, alpha)));
		int w = client.getCanvasWidth();
		int h = client.getCanvasHeight();

		g.setColor(color);
		if (style == FlashStyle.BORDER)
		{
			Stroke old = g.getStroke();
			g.setStroke(new BasicStroke(BORDER_WIDTH));
			// A border reads better fully opaque-ish, so boost its alpha.
			g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, alpha * 2)));
			g.drawRect(BORDER_WIDTH / 2, BORDER_WIDTH / 2, w - BORDER_WIDTH, h - BORDER_WIDTH);
			g.setStroke(old);
		}
		else
		{
			g.fillRect(0, 0, w, h);
		}
		return null;
	}
}
