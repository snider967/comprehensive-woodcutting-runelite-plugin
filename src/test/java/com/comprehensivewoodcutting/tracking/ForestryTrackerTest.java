package com.comprehensivewoodcutting.tracking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.comprehensivewoodcutting.data.ForestryEvent;
import org.junit.Test;

public class ForestryTrackerTest
{
	@Test
	public void eventStartsOnFirstEntityAndEndsOnLast()
	{
		ForestryTracker tracker = new ForestryTracker();
		Object root1 = new Object();
		Object root2 = new Object();

		assertTrue(tracker.add(root1, ForestryEvent.RISING_ROOTS, 1000));
		assertFalse(tracker.add(root2, ForestryEvent.RISING_ROOTS, 2000));
		assertEquals(1000L, (long) tracker.getActiveEvents().get(ForestryEvent.RISING_ROOTS));

		tracker.remove(root1);
		assertTrue(tracker.activeEventSet().contains(ForestryEvent.RISING_ROOTS));
		tracker.remove(root2);
		assertTrue(tracker.getActiveEvents().isEmpty());
	}

	@Test
	public void sceneReloadDoesNotRestartEvent()
	{
		ForestryTracker tracker = new ForestryTracker();
		tracker.add(new Object(), ForestryEvent.POACHERS, 1000);
		tracker.sceneReloading(5000);

		assertFalse(tracker.add(new Object(), ForestryEvent.POACHERS, 6000));
		assertEquals(1000L, (long) tracker.getActiveEvents().get(ForestryEvent.POACHERS));
	}

	@Test
	public void eventAfterReloadGraceIsNew()
	{
		ForestryTracker tracker = new ForestryTracker();
		tracker.add(new Object(), ForestryEvent.POACHERS, 1000);
		tracker.sceneReloading(5000);

		assertTrue(tracker.add(new Object(), ForestryEvent.POACHERS, 5000 + ForestryTracker.RELOAD_GRACE_MILLIS + 1));
	}

	@Test
	public void entlingHintsClearWhenEntlingLeaves()
	{
		ForestryTracker tracker = new ForestryTracker();
		Object entling = new Object();
		tracker.add(entling, ForestryEvent.FRIENDLY_ENT, 0);
		tracker.setEntlingHint(entling, "Prune-top");
		assertEquals("Prune-top", tracker.getEntlingHints().get(entling));

		tracker.remove(entling);
		assertTrue(tracker.getEntlingHints().isEmpty());
	}
}
