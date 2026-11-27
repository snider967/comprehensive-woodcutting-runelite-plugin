package com.comprehensivewoodcutting.tracking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import com.comprehensivewoodcutting.data.TreeType;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.Test;

public class SessionTrackerTest
{
	private static final Instant T0 = Instant.parse("2026-01-01T12:00:00Z");

	@Test
	public void sessionStartsOnFirstActivity()
	{
		SessionTracker tracker = new SessionTracker(Clock.fixed(T0, ZoneOffset.UTC));
		assertNull(tracker.getCurrent());

		tracker.recordLogs(TreeType.OAK, 1, 0, 0);
		assertEquals(T0, tracker.getCurrent().getStart());
	}

	@Test
	public void totalsAccumulate()
	{
		SessionTracker tracker = new SessionTracker(Clock.fixed(T0, ZoneOffset.UTC));
		tracker.recordLogs(TreeType.OAK, 1, 0, 0);
		tracker.recordLogs(TreeType.OAK, 2, 0, 0);
		tracker.recordLogs(TreeType.YEW, 1, 0, 0);
		tracker.recordXp(37);
		tracker.recordXp(175);
		tracker.recordNest();

		WoodcuttingSession session = tracker.getCurrent();
		assertEquals(3, (int) session.getLogs().get(TreeType.OAK));
		assertEquals(4, session.getTotalLogs());
		assertEquals(212, session.getXpGained());
		assertEquals(1, session.getNests());
	}

	@Test
	public void ignoresEmptyRecords()
	{
		SessionTracker tracker = new SessionTracker(Clock.fixed(T0, ZoneOffset.UTC));
		tracker.recordXp(0);
		tracker.recordLogs(TreeType.OAK, 0, 0, 0);
		tracker.recordLogs(null, 3, 0, 0);
		assertNull(tracker.getCurrent());
	}

	@Test
	public void endSessionReturnsFinishedSessionAndClears()
	{
		MutableClock clock = new MutableClock(T0);
		SessionTracker tracker = new SessionTracker(clock);
		tracker.recordXp(100);

		clock.now = T0.plus(Duration.ofMinutes(15));
		WoodcuttingSession finished = tracker.endSession();

		assertTrue(finished.isEnded());
		assertEquals(Duration.ofMinutes(15), finished.getElapsed(T0.plus(Duration.ofHours(5))));
		assertNull(tracker.getCurrent());
		assertNull(tracker.endSession());
	}

	private static class MutableClock extends Clock
	{
		Instant now;

		MutableClock(Instant now)
		{
			this.now = now;
		}

		@Override
		public ZoneOffset getZone()
		{
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(java.time.ZoneId zone)
		{
			return this;
		}

		@Override
		public Instant instant()
		{
			return now;
		}
	}
}
