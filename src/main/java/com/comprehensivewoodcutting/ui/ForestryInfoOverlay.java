package com.comprehensivewoodcutting.ui;

import com.comprehensivewoodcutting.ComprehensiveWoodcuttingConfig;
import com.comprehensivewoodcutting.data.ForestryEvent;
import com.comprehensivewoodcutting.tracking.ForestryTracker;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/**
 * A box naming the active Forestry event, roughly how long it has left, and what to do.
 */
public class ForestryInfoOverlay extends OverlayPanel
{
	private final ComprehensiveWoodcuttingConfig config;
	private final ForestryTracker forestry;

	@Inject
	ForestryInfoOverlay(ComprehensiveWoodcuttingConfig config, ForestryTracker forestry)
	{
		this.config = config;
		this.forestry = forestry;
		setPosition(OverlayPosition.TOP_LEFT);
		panelComponent.setPreferredSize(new Dimension(210, 0));
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Map<ForestryEvent, Long> active = forestry.getActiveEvents();
		if (!config.forestryInfoBox() || active.isEmpty())
		{
			return null;
		}

		long now = System.currentTimeMillis();
		for (Map.Entry<ForestryEvent, Long> entry : active.entrySet())
		{
			ForestryEvent event = entry.getKey();
			long left = Math.max(0, event.getDurationSeconds() * 1000L - (now - entry.getValue())) / 1000;
			panelComponent.getChildren().add(TitleComponent.builder()
				.text(event.getDisplayName())
				.color(new Color(0, 200, 255))
				.build());
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Time left (approx.)")
				.right(String.format("%d:%02d", left / 60, left % 60))
				.build());
			panelComponent.getChildren().add(LineComponent.builder()
				.left(event.getInstructions())
				.build());
		}
		return super.render(graphics);
	}
}
