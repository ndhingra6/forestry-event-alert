package com.forestryalert;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

/**
 * Highlights the NPCs and objects of every active (and enabled) Forestry event.
 */
@Singleton
class EventHighlightOverlay extends Overlay
{
	private static final int OUTLINE_WIDTH = 3;
	private static final int OUTLINE_FEATHER = 2;
	private static final int LABEL_HEIGHT = 160;

	private final Client client;
	private final ForestryAlertPlugin plugin;
	private final ForestryAlertConfig config;
	private final ModelOutlineRenderer outlineRenderer;

	@Inject
	EventHighlightOverlay(Client client, ForestryAlertPlugin plugin, ForestryAlertConfig config, ModelOutlineRenderer outlineRenderer)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.outlineRenderer = outlineRenderer;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		HighlightStyle style = config.highlightStyle();
		boolean labels = config.showLabels();
		if (style == HighlightStyle.NONE && !labels)
		{
			return null;
		}

		Color color = config.highlightColor();
		Color fill = new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(color.getAlpha(), 50));

		for (Map.Entry<ForestryEvent, Set<Object>> entry : plugin.getActiveEvents().entrySet())
		{
			ForestryEvent fe = entry.getKey();
			if (!fe.isEnabled(config))
			{
				continue;
			}

			// Copy so a spawn/despawn mid-render can't break iteration.
			List<Object> anchors = new ArrayList<>(entry.getValue());
			boolean labelled = false;
			for (Object anchor : anchors)
			{
				if (anchor instanceof NPC)
				{
					renderNpc(g, (NPC) anchor, style, color, fill);
				}
				else if (anchor instanceof GameObject)
				{
					renderObject(g, (GameObject) anchor, style, color, fill);
				}

				// One label per event keeps busy events (bushes, ritual circles) readable.
				if (labels && !labelled)
				{
					labelled = renderLabel(g, anchor, fe.getDisplayName(), color);
				}
			}
		}
		return null;
	}

	private void renderNpc(Graphics2D g, NPC npc, HighlightStyle style, Color color, Color fill)
	{
		switch (style)
		{
			case OUTLINE:
				outlineRenderer.drawOutline(npc, OUTLINE_WIDTH, color, OUTLINE_FEATHER);
				break;
			case HULL:
				renderShape(g, npc.getConvexHull(), color, fill);
				break;
			case TILE:
				renderShape(g, npc.getCanvasTilePoly(), color, fill);
				break;
			default:
				break;
		}
	}

	private void renderObject(Graphics2D g, GameObject obj, HighlightStyle style, Color color, Color fill)
	{
		switch (style)
		{
			case OUTLINE:
				outlineRenderer.drawOutline(obj, OUTLINE_WIDTH, color, OUTLINE_FEATHER);
				break;
			case HULL:
				renderShape(g, obj.getConvexHull(), color, fill);
				break;
			case TILE:
				renderShape(g, obj.getCanvasTilePoly(), color, fill);
				break;
			default:
				break;
		}
	}

	private static void renderShape(Graphics2D g, Shape shape, Color color, Color fill)
	{
		if (shape == null)
		{
			return;
		}
		if (shape instanceof Polygon)
		{
			OverlayUtil.renderPolygon(g, shape, color, fill, new BasicStroke(2));
			return;
		}
		g.setColor(fill);
		g.fill(shape);
		g.setColor(color);
		g.setStroke(new BasicStroke(2));
		g.draw(shape);
	}

	private boolean renderLabel(Graphics2D g, Object anchor, String text, Color color)
	{
		Point point = null;
		if (anchor instanceof NPC)
		{
			NPC npc = (NPC) anchor;
			point = npc.getCanvasTextLocation(g, text, npc.getLogicalHeight() + 40);
		}
		else if (anchor instanceof GameObject)
		{
			LocalPoint lp = ((GameObject) anchor).getLocalLocation();
			if (lp != null)
			{
				point = Perspective.getCanvasTextLocation(client, g, lp, text, LABEL_HEIGHT);
			}
		}
		if (point == null)
		{
			return false;
		}
		Color opaque = new Color(color.getRed(), color.getGreen(), color.getBlue());
		OverlayUtil.renderTextLocation(g, point, text, opaque);
		return true;
	}
}
