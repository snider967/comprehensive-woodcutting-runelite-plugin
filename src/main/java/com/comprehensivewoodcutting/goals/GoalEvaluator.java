package com.comprehensivewoodcutting.goals;

import com.comprehensivewoodcutting.PriceMode;
import com.comprehensivewoodcutting.tracking.Rates;
import com.comprehensivewoodcutting.tracking.Totals;
import java.time.Duration;
import net.runelite.api.Experience;

/**
 * Works out progress and ETA for goals. Pure logic, no RuneLite client access.
 */
public final class GoalEvaluator
{
	private GoalEvaluator()
	{
	}

	/**
	 * @param skillXp        the player's current Woodcutting XP
	 * @param session        totals for the running session (empty if none)
	 * @param overall        totals across all saved sessions plus the running one
	 * @param sessionElapsed the running session's time used for rates (active or total, per the rate basis setting)
	 */
	public static GoalProgress evaluate(Goal goal, long skillXp, Totals session, Totals overall,
		Duration sessionElapsed, PriceMode priceMode)
	{
		long current;
		long start;
		long target;
		long ratePerHour;

		if (goal.getType() == GoalType.LEVEL || goal.getType() == GoalType.TOTAL_XP)
		{
			target = goal.getType() == GoalType.LEVEL
				? Experience.getXpForLevel(clampLevel(goal.getTarget()))
				: goal.getTarget();
			current = skillXp;
			start = Math.min(goal.getBaseline(), target);
			ratePerHour = Rates.perHour(session.getXp(), sessionElapsed);
		}
		else
		{
			long sessionValue = metric(goal, session, priceMode);
			current = goal.getScope() == GoalScope.SESSION
				? sessionValue
				: metric(goal, overall, priceMode) - goal.getBaseline();
			start = 0;
			target = goal.getTarget();
			// Time goals progress at one hour per hour while chopping
			ratePerHour = goal.getType() == GoalType.TIME
				? (session.getSessions() > 0 ? 60 : 0)
				: Rates.perHour(sessionValue, sessionElapsed);
		}

		long remaining = Math.max(0, target - current);
		long span = target - start;
		int percent = span <= 0 ? 100 : (int) Math.max(0, Math.min(100, (current - start) * 100 / span));
		Duration eta = Rates.timeToGain(remaining, ratePerHour);
		return new GoalProgress(goal, percent, remaining, eta);
	}

	/**
	 * The value a goal measures, taken from a set of totals. Used for progress and to set the baseline
	 * of across-sessions goals when they're created.
	 */
	public static long metric(Goal goal, Totals totals, PriceMode priceMode)
	{
		switch (goal.getType())
		{
			case XP_GAINED:
				return totals.getXp();
			case LOGS:
				return totals.getTotalLogs();
			case LOGS_OF_TYPE:
				return goal.getTree() == null ? 0 : totals.getLogs(goal.getTree());
			case TIME:
				return totals.getActiveMillis() / 60_000;
			case GP:
				return priceMode == PriceMode.HIGH_ALCH ? totals.getHaValue() : totals.getGeValue();
			case NESTS:
				return totals.getNests();
			case FORESTRY_EVENTS:
				return totals.getForestryEvents();
			default:
				return 0;
		}
	}

	private static int clampLevel(long level)
	{
		return (int) Math.max(1, Math.min(Experience.MAX_VIRT_LEVEL, level));
	}
}
