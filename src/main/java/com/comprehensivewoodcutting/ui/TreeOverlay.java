package com.comprehensivewoodcutting.ui;

import com.comprehensivewoodcutting.ComprehensiveWoodcuttingConfig;
import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.tracking.TreeRespawn;
import com.comprehensivewoodcutting.tracking.TreeTracker;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.Skill;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.components.ProgressPieComponent;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

/**
 * Draws tree highlights and stump respawn timers in the game world.
 */
public class TreeOverlay extends Overlay
{
	private static final BasicStroke STROKE = new BasicStroke(1.5f);

	private final Client client;
	private final ComprehensiveWoodcuttingConfig config;
	private final TreeTracker trees;
	private final ModelOutlineRenderer outlines;

	@Inject
	TreeOverlay(Client client, ComprehensiveWoodcuttingConfig config, TreeTracker trees, ModelOutlineRenderer outlines)
	{
		this.client = client;
		this.config = config;
		this.trees = trees;
		this.outlines = outlines;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (config.treeHighlightMode() != TreeHighlightMode.OFF)
		{
			renderTrees(graphics);
		}
		if (config.showRespawnTimers())
		{
			renderRespawns(graphics);
		}
		return null;
	}

	private void renderTrees(Graphics2D graphics)
	{
		int level = client.getBoostedSkillLevel(Skill.WOODCUTTING);
		for (Map.Entry<GameObject, TreeType> entry : trees.getTrees().entrySet())
		{
			Color color = colorFor(entry.getValue(), level);
			if (color == null)
			{
				continue;
			}

			GameObject object = entry.getKey();
			switch (config.highlightStyle())
			{
				case OUTLINE:
					outlines.drawOutline(object, config.outlineWidth(), color, 2);
					break;
				case HULL:
					Shape hull = object.getConvexHull();
					if (hull != null)
					{
						OverlayUtil.renderPolygon(graphics, hull, color, fill(color), STROKE);
					}
					break;
				case TILE:
					Polygon tile = tilePoly(object);
					if (tile != null)
					{
						OverlayUtil.renderPolygon(graphics, tile, color, fill(color), STROKE);
					}
					break;
			}
		}
	}

	/**
	 * @return the highlight colour for a tree, or null if it shouldn't be highlighted
	 */
	Color colorFor(TreeType type, int level)
	{
		if (type == TreeType.NORMAL && !config.highlightNormalTrees())
		{
			return null;
		}
		boolean cuttable = level >= type.getLevel();
		if (!cuttable && config.treeHighlightMode() != TreeHighlightMode.ALL)
		{
			return null;
		}
		return cuttable ? config.cuttableColor() : config.tooLowColor();
	}

	private void renderRespawns(Graphics2D graphics)
	{
		long now = System.currentTimeMillis();
		TimerStyle style = config.timerStyle();
		for (TreeRespawn respawn : trees.getRespawns())
		{
			LocalPoint lp = centre(respawn);
			if (lp == null)
			{
				continue;
			}
			Color color = respawn.isSoon(now) ? config.timerSoonColor() : config.timerColor();

			if (style != TimerStyle.TEXT)
			{
				Point pie = Perspective.localToCanvas(client, lp, client.getTopLevelWorldView().getPlane());
				if (pie != null)
				{
					ProgressPieComponent component = new ProgressPieComponent();
					component.setPosition(pie);
					component.setProgress(1 - respawn.progress(now));
					component.setBorderColor(color);
					component.setFill(fill(color));
					component.setDiameter(20);
					component.render(graphics);
				}
			}
			if (style != TimerStyle.PIE)
			{
				String text = String.valueOf((respawn.remainingMillis(now) + 999) / 1000);
				Point at = Perspective.getCanvasTextLocation(client, graphics, lp, text, style == TimerStyle.BOTH ? 60 : 0);
				if (at != null)
				{
					OverlayUtil.renderTextLocation(graphics, at, text, color);
				}
			}
		}
	}

	private LocalPoint centre(TreeRespawn respawn)
	{
		LocalPoint sw = LocalPoint.fromWorld(client, respawn.getLocation());
		if (sw == null)
		{
			return null;
		}
		int half = Perspective.LOCAL_TILE_SIZE / 2;
		return new LocalPoint(sw.getX() + (respawn.getSizeX() - 1) * half,
			sw.getY() + (respawn.getSizeY() - 1) * half, sw.getWorldView());
	}

	private Polygon tilePoly(GameObject object)
	{
		LocalPoint lp = object.getLocalLocation();
		if (lp == null)
		{
			return null;
		}
		return Perspective.getCanvasTileAreaPoly(client, lp, Math.max(object.sizeX(), object.sizeY()));
	}

	static Color fill(Color color)
	{
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(color.getAlpha(), 50));
	}
}
