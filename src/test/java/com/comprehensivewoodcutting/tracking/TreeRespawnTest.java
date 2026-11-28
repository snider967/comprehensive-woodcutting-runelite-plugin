package com.comprehensivewoodcutting.tracking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

public class TreeRespawnTest
{
	private final TreeRespawn respawn = new TreeRespawn(new WorldPoint(3200, 3200, 0), 2, 2, 10_000, 60_000);

	@Test
	public void countsDown()
	{
		assertEquals(60_000, respawn.remainingMillis(10_000));
		assertEquals(0.5, respawn.progress(40_000), 0.0001);
		assertFalse(respawn.isSoon(40_000));
		assertTrue(respawn.isSoon(61_000));
		assertTrue(respawn.isExpired(70_000));
	}

	@Test
	public void coversFootprintWithMargin()
	{
		assertTrue(respawn.covers(new WorldPoint(3201, 3201, 0), 0));
		assertFalse(respawn.covers(new WorldPoint(3202, 3200, 0), 0));
		assertTrue(respawn.covers(new WorldPoint(3202, 3200, 0), 1));
		assertFalse(respawn.covers(new WorldPoint(3201, 3201, 1), 1));
	}

	@Test
	public void trackerReplacesTimerAtSameSpotAndExpires()
	{
		TreeTracker tracker = new TreeTracker();
		tracker.addRespawn(respawn);
		tracker.addRespawn(new TreeRespawn(new WorldPoint(3200, 3200, 0), 2, 2, 20_000, 60_000));
		assertEquals(1, tracker.getRespawns().size());

		tracker.expire(100_000);
		assertTrue(tracker.getRespawns().isEmpty());
	}
}
