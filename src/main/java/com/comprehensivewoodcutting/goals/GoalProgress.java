package com.comprehensivewoodcutting.goals;

import java.time.Duration;
import lombok.Value;

@Value
public class GoalProgress
{
	Goal goal;
	/**
	 * Progress toward the target, 0 to 100.
	 */
	int percent;
	/**
	 * How much is left, in the goal's own unit (XP, logs, minutes, GP, nests).
	 */
	long remaining;
	/**
	 * Estimated time to finish at the current session's rate, or null if there's no rate yet.
	 */
	Duration eta;

	public boolean isComplete()
	{
		return remaining <= 0;
	}
}
