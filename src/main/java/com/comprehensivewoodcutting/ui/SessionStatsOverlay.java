package com.comprehensivewoodcutting.ui;

import com.comprehensivewoodcutting.ComprehensiveWoodcuttingConfig;
import com.comprehensivewoodcutting.ComprehensiveWoodcuttingPlugin;
import com.comprehensivewoodcutting.PriceMode;
import com.comprehensivewoodcutting.goals.GoalProgress;
import com.comprehensivewoodcutting.tracking.Rates;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.ProgressBarComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;
import net.runelite.client.util.QuantityFormatter;

/**
 * Optional in-game box with the key session numbers and the first unfinished goal,
 * for players who don't keep the sidebar open.
 */
public class SessionStatsOverlay extends OverlayPanel
{
	private static final Color GOAL_FILL = new Color(46, 160, 67);

	private final ComprehensiveWoodcuttingPlugin plugin;
	private final ComprehensiveWoodcuttingConfig config;

	@Inject
	SessionStatsOverlay(ComprehensiveWoodcuttingPlugin plugin, ComprehensiveWoodcuttingConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
		panelComponent.setPreferredSize(new Dimension(170, 0));
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		PanelSnapshot s = plugin.getLatestSnapshot();
		if (!config.showStatsOverlay() || s == null || !s.isSessionRunning())
		{
			return null;
		}

		panelComponent.getChildren().add(TitleComponent.builder().text("Woodcutting").color(Color.GREEN).build());
		panelComponent.getChildren().add(line("Active", Rates.format(s.getActive())));
		panelComponent.getChildren().add(line("XP/hr", QuantityFormatter.formatNumber(s.getXpPerHour())));
		panelComponent.getChildren().add(line("Logs/hr", QuantityFormatter.formatNumber(s.getLogsPerHour())));
		if (s.getPriceMode() != PriceMode.HIDDEN)
		{
			panelComponent.getChildren().add(line("GP/hr", QuantityFormatter.formatNumber(s.getGpPerHour())));
		}
		if (s.getNextLevel() > 0)
		{
			panelComponent.getChildren().add(line("Lvl " + s.getNextLevel(), Rates.format(s.getNextLevelEta())));
		}

		for (GoalProgress goal : s.getGoals())
		{
			if (!goal.isComplete())
			{
				panelComponent.getChildren().add(LineComponent.builder().left(goal.getGoal().describe()).build());
				ProgressBarComponent bar = new ProgressBarComponent();
				bar.setMaximum(100);
				bar.setValue(goal.getPercent());
				bar.setForegroundColor(GOAL_FILL);
				panelComponent.getChildren().add(bar);
				break;
			}
		}
		return super.render(graphics);
	}

	private static LineComponent line(String left, String right)
	{
		return LineComponent.builder().left(left).right(right).build();
	}
}
