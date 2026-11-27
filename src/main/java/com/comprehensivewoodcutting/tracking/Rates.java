package com.comprehensivewoodcutting.tracking;

import java.time.Duration;

/**
 * Rate and ETA math, kept separate so it can be unit tested.
 */
public final class Rates
{
	private static final double MILLIS_PER_HOUR = 3_600_000d;

	/**
	 * Below this much elapsed time, rates swing too wildly to be useful, so they read as 0.
	 */
	static final Duration MIN_ELAPSED = Duration.ofSeconds(10);

	private Rates()
	{
	}

	public static long perHour(long amount, Duration elapsed)
	{
		if (elapsed.compareTo(MIN_ELAPSED) < 0 || amount <= 0)
		{
			return 0;
		}
		return Math.round(amount * MILLIS_PER_HOUR / elapsed.toMillis());
	}

	/**
	 * @return how long it takes to gain {@code remaining} at {@code perHour}, or null if it never will
	 */
	public static Duration timeToGain(long remaining, long perHour)
	{
		if (remaining <= 0)
		{
			return Duration.ZERO;
		}
		if (perHour <= 0)
		{
			return null;
		}
		return Duration.ofMillis(Math.round(remaining * MILLIS_PER_HOUR / perHour));
	}

	/**
	 * Formats a duration as h:mm:ss, or "--" for null.
	 */
	public static String format(Duration duration)
	{
		if (duration == null)
		{
			return "--";
		}
		long seconds = duration.getSeconds();
		return String.format("%d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60);
	}
}
