package com.comprehensivewoodcutting.tracking;

import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.persistence.SessionRecord;
import java.time.Instant;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import lombok.Getter;

/**
 * Summed totals over one or more sessions. Used for the lifetime summary and for goals.
 */
@Getter
public class Totals
{
	private long xp;
	private int nests;
	private long geValue;
	private long haValue;
	private long millis;
	private int sessions;
	private final Map<TreeType, Integer> logs = new EnumMap<>(TreeType.class);

	public static Totals of(WoodcuttingSession session, Instant now)
	{
		Totals totals = new Totals();
		if (session != null)
		{
			totals.xp = session.getXpGained();
			totals.nests = session.getNests();
			totals.geValue = session.getGeValue();
			totals.haValue = session.getHaValue();
			totals.millis = session.getElapsed(now).toMillis();
			totals.sessions = 1;
			totals.logs.putAll(session.getLogs());
		}
		return totals;
	}

	public static Totals of(SessionRecord record)
	{
		Totals totals = new Totals();
		totals.xp = record.getXp();
		totals.nests = record.getNests();
		totals.geValue = record.getGeValue();
		totals.haValue = record.getHaValue();
		totals.millis = Math.max(0, record.getEndMillis() - record.getStartMillis());
		totals.sessions = 1;
		totals.logs.putAll(record.logsByType());
		return totals;
	}

	public Totals plus(Totals other)
	{
		Totals sum = new Totals();
		sum.xp = xp + other.xp;
		sum.nests = nests + other.nests;
		sum.geValue = geValue + other.geValue;
		sum.haValue = haValue + other.haValue;
		sum.millis = millis + other.millis;
		sum.sessions = sessions + other.sessions;
		sum.logs.putAll(logs);
		other.logs.forEach((type, count) -> sum.logs.merge(type, count, Integer::sum));
		return sum;
	}

	public Map<TreeType, Integer> getLogs()
	{
		return Collections.unmodifiableMap(logs);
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

	public int getLogs(TreeType type)
	{
		return logs.getOrDefault(type, 0);
	}
}
