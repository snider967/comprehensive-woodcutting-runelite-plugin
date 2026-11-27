package com.comprehensivewoodcutting.goals;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import com.comprehensivewoodcutting.PriceMode;
import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.persistence.SessionRecord;
import com.comprehensivewoodcutting.tracking.Totals;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.Experience;
import org.junit.Test;

public class GoalEvaluatorTest
{
	private static final Duration HALF_HOUR = Duration.ofMinutes(30);

	private static Totals totals(long xp, int yewLogs, int nests, long ge, long ha, long minutes)
	{
		Map<String, Integer> logs = new HashMap<>();
		logs.put(TreeType.YEW.name(), yewLogs);
		return Totals.of(new SessionRecord(0, minutes * 60_000, xp, nests, ge, ha, logs));
	}

	@Test
	public void levelGoalUsesSkillXpFromBaseline()
	{
		int start = Experience.getXpForLevel(60);
		int end = Experience.getXpForLevel(61);
		Goal goal = Goal.create(GoalType.LEVEL, null, null, 61, start);
		long halfway = start + (end - start) / 2;

		GoalProgress progress = GoalEvaluator.evaluate(goal, halfway, totals(10_000, 0, 0, 0, 0, 30),
			new Totals(), HALF_HOUR, PriceMode.GRAND_EXCHANGE);

		assertEquals(50, progress.getPercent());
		assertEquals(end - halfway, progress.getRemaining());
		// 10,000 XP in 30 minutes = 20,000/hr
		assertEquals(Duration.ofMillis(Math.round((end - halfway) * 3_600_000d / 20_000)), progress.getEta());
	}

	@Test
	public void sessionLogGoalCountsOnlySession()
	{
		Goal goal = Goal.create(GoalType.LOGS_OF_TYPE, GoalScope.SESSION, TreeType.YEW, 100, 0);
		Totals session = totals(0, 25, 0, 0, 0, 30);
		Totals overall = totals(0, 500, 0, 0, 0, 600);

		GoalProgress progress = GoalEvaluator.evaluate(goal, 0, session, overall, HALF_HOUR, PriceMode.GRAND_EXCHANGE);
		assertEquals(25, progress.getPercent());
		assertEquals(75, progress.getRemaining());
		// 25 logs per 30 min = 50/hr, so 75 more takes 1.5 hours
		assertEquals(Duration.ofMinutes(90), progress.getEta());
	}

	@Test
	public void acrossSessionsGoalCountsFromBaseline()
	{
		Goal goal = Goal.create(GoalType.NESTS, GoalScope.ACROSS_SESSIONS, null, 10, 40);
		Totals overall = totals(0, 0, 44, 0, 0, 0);

		GoalProgress progress = GoalEvaluator.evaluate(goal, 0, new Totals(), overall, Duration.ZERO, PriceMode.GRAND_EXCHANGE);
		assertEquals(40, progress.getPercent());
		assertEquals(6, progress.getRemaining());
		assertNull(progress.getEta());
	}

	@Test
	public void gpGoalFollowsPriceMode()
	{
		Goal goal = Goal.create(GoalType.GP, GoalScope.SESSION, null, 1000, 0);
		Totals session = totals(0, 0, 0, 500, 1000, 30);

		assertEquals(50, GoalEvaluator.evaluate(goal, 0, session, session, HALF_HOUR, PriceMode.GRAND_EXCHANGE).getPercent());
		assertTrue(GoalEvaluator.evaluate(goal, 0, session, session, HALF_HOUR, PriceMode.HIGH_ALCH).isComplete());
	}

	@Test
	public void timeGoalEtaIsRemainingMinutes()
	{
		Goal goal = Goal.create(GoalType.TIME, GoalScope.SESSION, null, 90, 0);
		Totals session = totals(0, 0, 0, 0, 0, 30);

		GoalProgress progress = GoalEvaluator.evaluate(goal, 0, session, session, HALF_HOUR, PriceMode.GRAND_EXCHANGE);
		assertEquals(60, progress.getRemaining());
		assertEquals(Duration.ofHours(1), progress.getEta());
	}

	@Test
	public void completedGoalStaysAt100()
	{
		Goal goal = Goal.create(GoalType.XP_GAINED, GoalScope.SESSION, null, 1000, 0);
		Totals session = totals(5000, 0, 0, 0, 0, 30);

		GoalProgress progress = GoalEvaluator.evaluate(goal, 0, session, session, HALF_HOUR, PriceMode.GRAND_EXCHANGE);
		assertEquals(100, progress.getPercent());
		assertTrue(progress.isComplete());
		assertEquals(Duration.ZERO, progress.getEta());
	}
}
