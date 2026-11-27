package com.comprehensivewoodcutting.tracking;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class ChopStateTrackerTest
{
	@Test
	public void notChoppingBeforeAnyAnimation()
	{
		ChopStateTracker tracker = new ChopStateTracker();
		tracker.onTick(100, false);
		assertFalse(tracker.isChopping());
	}

	@Test
	public void staysChoppingThroughShortGaps()
	{
		ChopStateTracker tracker = new ChopStateTracker();
		tracker.onTick(100, true);
		for (int t = 101; t <= 100 + ChopStateTracker.GRACE_TICKS; t++)
		{
			tracker.onTick(t, false);
			assertTrue("tick " + t, tracker.isChopping());
		}
		tracker.onTick(101 + ChopStateTracker.GRACE_TICKS, false);
		assertFalse(tracker.isChopping());
	}

	@Test
	public void resetClearsState()
	{
		ChopStateTracker tracker = new ChopStateTracker();
		tracker.onTick(100, true);
		tracker.reset();
		assertFalse(tracker.isChopping());
	}
}
