package com.comprehensivewoodcutting.ui;

import com.comprehensivewoodcutting.ComprehensiveWoodcuttingConfig;
import com.comprehensivewoodcutting.data.ForestryEvent;
import com.comprehensivewoodcutting.data.ForestryHelpers;
import com.comprehensivewoodcutting.tracking.ForestryTracker;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.GameObject;
import net.runelite.api.NPC;
import net.runelite.api.Point;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

/**
 * Highlights the parts of a Forestry event that matter, and shows entling pruning hints.
 */
public class ForestryOverlay extends Overlay
{
	private static final BasicStroke STROKE = new BasicStroke(2f);
	private static final Color ANSWER = new Color(46, 204, 64, 230);
	private static final Color SPECIAL = new Color(255, 215, 0, 230);
	private static final Color DANGER = new Color(255, 140, 0, 220);
	private static final Color[] BUSH_COLOURS = {
		new Color(231, 76, 60), new Color(52, 152, 219), new Color(241, 196, 15), new Color(155, 89, 182),
		new Color(46, 204, 113), new Color(230, 126, 34), new Color(236, 240, 241), new Color(255, 105, 180),
	};

	private final ComprehensiveWoodcuttingConfig config;
	private final ForestryTracker forestry;
	private final ModelOutlineRenderer outlines;

	@Inject
	ForestryOverlay(ComprehensiveWoodcuttingConfig config, ForestryTracker forestry, ModelOutlineRenderer outlines)
	{
		this.config = config;
		this.forestry = forestry;
		this.outlines = outlines;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Map<Object, ForestryEvent> entities = forestry.getEntities();
		if (entities.isEmpty())
		{
			return null;
		}

		if (config.forestryHighlights())
		{
			int ritualAnswer = ritualAnswer(entities);
			for (Map.Entry<Object, ForestryEvent> entry : entities.entrySet())
			{
				Object entity = entry.getKey();
				if (entity instanceof NPC)
				{
					NPC npc = (NPC) entity;
					Color color = npcColor(npc.getId(), ritualAnswer);
					Shape hull = color == null ? null : npc.getConvexHull();
					if (hull != null)
					{
						OverlayUtil.renderPolygon(graphics, hull, color, TreeOverlay.fill(color), STROKE);
					}
				}
				else if (entity instanceof GameObject)
				{
					GameObject object = (GameObject) entity;
					Color color = objectColor(object.getId());
					if (color != null)
					{
						outlines.drawOutline(object, 2, color, 2);
					}
				}
			}
		}

		if (config.forestryEntHints())
		{
			for (Map.Entry<Object, String> hint : forestry.getEntlingHints().entrySet())
			{
				if (hint.getKey() instanceof NPC)
				{
					NPC npc = (NPC) hint.getKey();
					Point at = npc.getCanvasTextLocation(graphics, hint.getValue(), npc.getLogicalHeight() + 60);
					if (at != null)
					{
						OverlayUtil.renderTextLocation(graphics, at, hint.getValue(), SPECIAL);
					}
				}
			}
		}
		return null;
	}

	private static int ritualAnswer(Map<Object, ForestryEvent> entities)
	{
		List<Integer> circles = new ArrayList<>();
		for (Map.Entry<Object, ForestryEvent> entry : entities.entrySet())
		{
			if (entry.getValue() == ForestryEvent.ENCHANTMENT_RITUAL && entry.getKey() instanceof NPC)
			{
				int id = ((NPC) entry.getKey()).getId();
				if (ForestryHelpers.isRitualCircle(id))
				{
					circles.add(id);
				}
			}
		}
		return circles.isEmpty() ? -1 : ForestryHelpers.ritualAnswer(circles);
	}

	private Color npcColor(int id, int ritualAnswer)
	{
		if (ForestryHelpers.isRitualCircle(id))
		{
			return id == ritualAnswer ? ANSWER : null;
		}
		int bush = ForestryHelpers.bushColour(id);
		if (bush >= 0)
		{
			return BUSH_COLOURS[bush];
		}
		switch (id)
		{
			case NpcID.GATHERING_EVENT_ENTLINGS_NPC_01:
			case NpcID.GATHERING_EVENT_POACHERS_TRAP:
			case NpcID.GATHERING_EVENT_BEES_BEEBOX_1:
			case NpcID.GATHERING_EVENT_BEES_BEEBOX_2:
			case NpcID.GATHERING_EVENT_BEES_BEEBOX_3:
			case NpcID.GATHERING_EVENT_BEES_BEEBOX_4:
			case NpcID.GATHERING_EVENT_PHEASANT_FORESTER:
				return config.forestryColor();
			case NpcID.GATHERING_EVENT_POACHERS_FOX_OUTDOORS:
			case NpcID.GATHERING_EVENT_POACHERS_FOX_INDOORS:
			case NpcID.GATHERING_EVENT_PHEASANT:
				return DANGER;
			default:
				return null;
		}
	}

	private Color objectColor(int id)
	{
		switch (id)
		{
			case ObjectID.GATHERING_EVENT_RISING_ROOTS_SPECIAL:
				return SPECIAL;
			case ObjectID.GATHERING_EVENT_RISING_ROOTS:
			case ObjectID.GATHERING_EVENT_WOODCUTTING_LEPRECHAUN_RAINBOW:
			case ObjectID.GATHERING_EVENT_PHEASANT_NEST01:
			case ObjectID.GATHERING_EVENT_PHEASANT_NEST02:
			case ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_1:
			case ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_2:
			case ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_3:
			case ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_4A:
			case ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_4B:
			case ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_4C:
			case ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_5:
				return config.forestryColor();
			default:
				return null;
		}
	}
}
