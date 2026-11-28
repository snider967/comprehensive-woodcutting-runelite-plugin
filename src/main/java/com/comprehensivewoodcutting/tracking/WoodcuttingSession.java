package com.comprehensivewoodcutting.tracking;

import com.comprehensivewoodcutting.data.NestType;
import com.comprehensivewoodcutting.data.TreeType;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import lombok.Getter;

/**
 * Totals for one woodcutting session. Plain data with no RuneLite dependencies, so it can be unit tested
 * and saved to history later.
 */
@Getter
public class WoodcuttingSession
{
	private final Instant start;
	private Instant end;
	private long xpGained;
	private int nests;
	private long geValue;
	private long haValue;
	/**
	 * Time spent chopping or taking part in Forestry events, as opposed to wall-clock time.
	 */
	private long activeMillis;
	private int forestryEvents;
	private final Map<TreeType, Integer> logs = new EnumMap<>(TreeType.class);
	private final Map<NestType, Integer> nestTypes = new EnumMap<>(NestType.class);

	public WoodcuttingSession(Instant start)
	{
		this.start = start;
	}

	void addXp(long xp)
	{
		xpGained += xp;
	}

	void addLogs(TreeType type, int count, long geEach, long haEach)
	{
		logs.merge(type, count, Integer::sum);
		geValue += geEach * count;
		haValue += haEach * count;
	}

	void addNest()
	{
		nests++;
	}

	void addNestType(NestType type)
	{
		nestTypes.merge(type, 1, Integer::sum);
	}

	void addActive(long millis)
	{
		activeMillis += millis;
	}

	void addForestryEvent()
	{
		forestryEvents++;
	}

	void end(Instant when)
	{
		end = when;
	}

	public boolean isEnded()
	{
		return end != null;
	}

	public Map<TreeType, Integer> getLogs()
	{
		return Collections.unmodifiableMap(logs);
	}

	public Map<NestType, Integer> getNestTypes()
	{
		return Collections.unmodifiableMap(nestTypes);
	}

	public int getTotalLogs()
	{
		int total = 0;
		for (int count : logs.values())
		{
			total += count;
		}
		return total;
	}

	/**
	 * @param now used when the session is still running
	 */
	public Duration getElapsed(Instant now)
	{
		return Duration.between(start, end != null ? end : now);
	}
}
