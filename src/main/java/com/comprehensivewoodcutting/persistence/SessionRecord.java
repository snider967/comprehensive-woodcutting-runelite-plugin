package com.comprehensivewoodcutting.persistence;

import com.comprehensivewoodcutting.data.NestType;
import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.tracking.WoodcuttingSession;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One finished session as saved to the history file. Plain fields only so the JSON stays stable;
 * maps are keyed by enum name so removing or renaming an entry can't break old files.
 * Fields added later (active time, Forestry events, nest types) read as 0 or empty from older lines.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionRecord
{
	private long startMillis;
	private long endMillis;
	private long xp;
	private int nests;
	private long geValue;
	private long haValue;
	private Map<String, Integer> logs = new LinkedHashMap<>();
	private long activeMillis;
	private int forestryEvents;
	private Map<String, Integer> nestTypes = new LinkedHashMap<>();

	/**
	 * Constructor for the original set of fields, kept for tests and older callers.
	 */
	public SessionRecord(long startMillis, long endMillis, long xp, int nests, long geValue, long haValue,
		Map<String, Integer> logs)
	{
		this(startMillis, endMillis, xp, nests, geValue, haValue, logs, 0, 0, new LinkedHashMap<>());
	}

	public static SessionRecord of(WoodcuttingSession session)
	{
		Map<String, Integer> logs = new LinkedHashMap<>();
		session.getLogs().forEach((type, count) -> logs.put(type.name(), count));
		Map<String, Integer> nestTypes = new LinkedHashMap<>();
		session.getNestTypes().forEach((type, count) -> nestTypes.put(type.name(), count));
		long end = session.getEnd() != null ? session.getEnd().toEpochMilli() : session.getStart().toEpochMilli();
		return new SessionRecord(session.getStart().toEpochMilli(), end, session.getXpGained(), session.getNests(),
			session.getGeValue(), session.getHaValue(), logs, session.getActiveMillis(), session.getForestryEvents(),
			nestTypes);
	}

	/**
	 * @return wall-clock length of the session
	 */
	public long durationMillis()
	{
		return Math.max(0, endMillis - startMillis);
	}

	/**
	 * @return active time, or the full duration for sessions saved before active time was tracked
	 */
	public long effectiveActiveMillis()
	{
		return activeMillis > 0 ? activeMillis : durationMillis();
	}

	/**
	 * @return logs by tree type, skipping names this version doesn't know
	 */
	public Map<TreeType, Integer> logsByType()
	{
		return toEnumMap(logs, TreeType.class, TreeType::valueOf);
	}

	public Map<NestType, Integer> nestsByType()
	{
		return toEnumMap(nestTypes, NestType.class, NestType::valueOf);
	}

	public int totalLogs()
	{
		int total = 0;
		for (int count : logsByType().values())
		{
			total += count;
		}
		return total;
	}

	private static <E extends Enum<E>> Map<E, Integer> toEnumMap(Map<String, Integer> source, Class<E> type,
		Function<String, E> parse)
	{
		Map<E, Integer> result = new EnumMap<>(type);
		if (source != null)
		{
			source.forEach((name, count) ->
			{
				try
				{
					result.put(parse.apply(name), count);
				}
				catch (IllegalArgumentException ignored)
				{
					// An entry from another version of the plugin
				}
			});
		}
		return result;
	}
}
