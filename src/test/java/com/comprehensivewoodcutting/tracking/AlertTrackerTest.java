package com.comprehensivewoodcutting.tracking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.comprehensivewoodcutting.goals.Goal;
import com.comprehensivewoodcutting.goals.GoalProgress;
import com.comprehensivewoodcutting.goals.GoalScope;
import com.comprehensivewoodcutting.goals.GoalType;
import java.util.List;
import org.junit.Test;

public class AlertTrackerTest
{
	private static GoalProgress progress(Goal goal, long remaining)
	{
		return new GoalProgress(goal, remaining <= 0 ? 100 : 50, remaining, null);
	}

	@Test
	public void stoppedChoppingFiresOnceAfterDelay()
	{
		AlertTracker alerts = new AlertTracker();
		assertFalse(alerts.stoppedChopping(false, 2));
		assertFalse(alerts.stoppedChopping(true, 2));
		assertFalse(alerts.stoppedChopping(false, 2));
		assertTrue(alerts.stoppedChopping(false, 2));
		assertFalse(alerts.stoppedChopping(false, 2));
	}

	@Test
	public void walkingToNextTreeDoesNotAlert()
	{
		AlertTracker alerts = new AlertTracker();
		alerts.stoppedChopping(true, 3);
		assertFalse(alerts.stoppedChopping(false, 3));
		assertFalse(alerts.stoppedChopping(false, 3));
		assertFalse(alerts.stoppedChopping(true, 3));
		assertFalse(alerts.stoppedChopping(false, 3));
	}

	@Test
	public void zeroDelayAlertsImmediately()
	{
		AlertTracker alerts = new AlertTracker();
		alerts.stoppedChopping(true, 0);
		assertTrue(alerts.stoppedChopping(false, 0));
	}

	@Test
	public void inventoryFullFiresOnceUntilItEmpties()
	{
		AlertTracker alerts = new AlertTracker();
		assertTrue(alerts.inventoryFilled(true, true));
		assertFalse(alerts.inventoryFilled(true, true));
		assertFalse(alerts.inventoryFilled(false, false));
		assertTrue(alerts.inventoryFilled(true, true));
	}

	@Test
	public void inventoryFullIgnoredWhenNotChopping()
	{
		AlertTracker alerts = new AlertTracker();
		assertFalse(alerts.inventoryFilled(true, false));
	}

	@Test
	public void levelUpNeedsABaseline()
	{
		AlertTracker alerts = new AlertTracker();
		assertFalse(alerts.leveledUp(70));
		assertFalse(alerts.leveledUp(70));
		assertTrue(alerts.leveledUp(71));
	}

	@Test
	public void goalsAlreadyCompleteOnLoadDontAlert()
	{
		AlertTracker alerts = new AlertTracker();
		Goal done = Goal.create(GoalType.NESTS, GoalScope.SESSION, null, 1, 0);
		Goal pending = Goal.create(GoalType.LOGS, GoalScope.SESSION, null, 10, 0);

		assertTrue(alerts.newlyCompleted(List.of(progress(done, 0), progress(pending, 5))).isEmpty());

		List<GoalProgress> fresh = alerts.newlyCompleted(List.of(progress(done, 0), progress(pending, 0)));
		assertEquals(1, fresh.size());
		assertEquals(pending.getId(), fresh.get(0).getGoal().getId());

		assertTrue(alerts.newlyCompleted(List.of(progress(done, 0), progress(pending, 0))).isEmpty());
	}
}
