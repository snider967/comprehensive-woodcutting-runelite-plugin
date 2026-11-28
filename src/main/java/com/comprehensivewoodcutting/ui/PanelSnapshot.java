package com.comprehensivewoodcutting.ui;

import com.comprehensivewoodcutting.PriceMode;
import com.comprehensivewoodcutting.goals.GoalProgress;
import com.comprehensivewoodcutting.tracking.Totals;
import java.time.Duration;
import java.util.List;
import lombok.Builder;
import lombok.Value;

/**
 * Everything the panel shows, built on the client thread and handed to Swing. Immutable, so the
 * panel never reads game state directly.
 */
@Value
@Builder
public class PanelSnapshot
{
	boolean loggedIn;
	boolean sessionRunning;
	Duration elapsed;
	/**
	 * Time spent chopping or in Forestry events this session.
	 */
	Duration active;
	/**
	 * The time rates are worked out over: active or total, per the rate basis setting.
	 */
	Duration rateTime;
	Totals session;
	Totals lifetime;
	long xpPerHour;
	long logsPerHour;
	long gpPerHour;
	PriceMode priceMode;
	/**
	 * Next Woodcutting level, or 0 if already maxed.
	 */
	int nextLevel;
	Duration nextLevelEta;
	List<GoalProgress> goals;
}
