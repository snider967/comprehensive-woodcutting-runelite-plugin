package com.comprehensivewoodcutting.tracking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import java.time.Duration;
import org.junit.Test;

public class RatesTest
{
	@Test
	public void perHourScalesToAnHour()
	{
		assertEquals(6000, Rates.perHour(1000, Duration.ofMinutes(10)));
		assertEquals(120, Rates.perHour(60, Duration.ofMinutes(30)));
	}

	@Test
	public void perHourIsZeroForTinyElapsedOrNoGain()
	{
		assertEquals(0, Rates.perHour(500, Duration.ofSeconds(5)));
		assertEquals(0, Rates.perHour(0, Duration.ofHours(1)));
	}

	@Test
	public void timeToGain()
	{
		assertEquals(Duration.ofMinutes(30), Rates.timeToGain(5000, 10000));
		assertEquals(Duration.ZERO, Rates.timeToGain(0, 10000));
		assertNull(Rates.timeToGain(5000, 0));
	}

	@Test
	public void format()
	{
		assertEquals("1:02:03", Rates.format(Duration.ofSeconds(3723)));
		assertEquals("0:00:09", Rates.format(Duration.ofSeconds(9)));
		assertEquals("--", Rates.format(null));
	}
}
