package com.comprehensivewoodcutting.ui;

import com.comprehensivewoodcutting.ComprehensiveWoodcuttingConfig;
import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.tracking.TreeTracker;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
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

/**
 * Dots on the minimap for highlighted trees.
 */
public class TreeMinimapOverlay extends Overlay
{
	private final Client client;
	private final ComprehensiveWoodcuttingConfig config;
	private final TreeTracker trees;
	private final TreeOverlay treeOverlay;

	@Inject
	TreeMinimapOverlay(Client client, ComprehensiveWoodcuttingConfig config, TreeTracker trees, TreeOverlay treeOverlay)
	{
		this.client = client;
		this.config = config;
		this.trees = trees;
		this.treeOverlay = treeOverlay;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.minimapDots() || config.treeHighlightMode() == TreeHighlightMode.OFF)
		{
			return null;
		}
		int level = client.getBoostedSkillLevel(Skill.WOODCUTTING);
		for (Map.Entry<GameObject, TreeType> entry : trees.getTrees().entrySet())
		{
			Color color = treeOverlay.colorFor(entry.getValue(), level);
			LocalPoint lp = entry.getKey().getLocalLocation();
			if (color == null || lp == null)
			{
				continue;
			}
			Point dot = Perspective.localToMinimap(client, lp);
			if (dot != null)
			{
				OverlayUtil.renderMinimapLocation(graphics, dot, color);
			}
		}
		return null;
	}
}
