package com.comprehensivewoodcutting.tracking;

import com.comprehensivewoodcutting.data.NestType;
import com.comprehensivewoodcutting.data.TreeType;
import java.time.Clock;
import java.time.Instant;

/**
 * Owns the current session. A session starts with the first log, XP drop or nest after login,
 * and ends on logout or a manual reset. World hops do not end it.
 */
public class SessionTracker
{
	private final Clock clock;
	private WoodcuttingSession current;

	public SessionTracker(Clock clock)
	{
		this.clock = clock;
	}

	/**
	 * @return the running session, or null if nothing has happened yet since login or reset
	 */
	public WoodcuttingSession getCurrent()
	{
		return current;
	}

	public Instant now()
	{
		return clock.instant();
	}

	public void recordXp(long xp)
	{
		if (xp > 0)
		{
			session().addXp(xp);
		}
	}

	/**
	 * @param geEach Grand Exchange price of one log
	 * @param haEach high alch value of one log
	 */
	public void recordLogs(TreeType type, int count, long geEach, long haEach)
	{
		if (type != null && count > 0)
		{
			session().addLogs(type, count, geEach, haEach);
		}
	}

	public void recordNest()
	{
		session().addNest();
	}

	public void recordNestType(NestType type)
	{
		if (type != null)
		{
			session().addNestType(type);
		}
	}

	/**
	 * Adds active time to the running session. Doesn't start a session on its own.
	 */
	public void recordActive(long millis)
	{
		if (current != null && millis > 0)
		{
			current.addActive(millis);
		}
	}

	/**
	 * Counts a Forestry event toward the running session. Doesn't start a session on its own.
	 */
	public void recordForestryEvent()
	{
		if (current != null)
		{
			current.addForestryEvent();
		}
	}

	/**
	 * Ends the running session (on logout or manual reset).
	 *
	 * @return the finished session, ready to be saved to history, or null if there was none
	 */
	public WoodcuttingSession endSession()
	{
		WoodcuttingSession finished = current;
		if (finished != null)
		{
			finished.end(clock.instant());
		}
		current = null;
		return finished;
	}

	private WoodcuttingSession session()
	{
		if (current == null)
		{
			current = new WoodcuttingSession(clock.instant());
		}
		return current;
	}
}
