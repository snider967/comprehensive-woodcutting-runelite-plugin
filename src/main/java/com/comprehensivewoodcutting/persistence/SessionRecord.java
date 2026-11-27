package com.comprehensivewoodcutting.persistence;

import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.tracking.WoodcuttingSession;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One finished session as saved to the history file. Plain fields only so the JSON stays stable;
 * logs are keyed by {@link TreeType} name so removing or renaming a tree type can't break old files.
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

	public static SessionRecord of(WoodcuttingSession session)
	{
		Map<String, Integer> logs = new LinkedHashMap<>();
		session.getLogs().forEach((type, count) -> logs.put(type.name(), count));
		long end = session.getEnd() != null ? session.getEnd().toEpochMilli() : session.getStart().toEpochMilli();
		return new SessionRecord(session.getStart().toEpochMilli(), end, session.getXpGained(), session.getNests(),
			session.getGeValue(), session.getHaValue(), logs);
	}

	/**
	 * @return logs by tree type, skipping names this version doesn't know
	 */
	public Map<TreeType, Integer> logsByType()
	{
		Map<TreeType, Integer> result = new EnumMap<>(TreeType.class);
		if (logs != null)
		{
			logs.forEach((name, count) ->
			{
				try
				{
					result.put(TreeType.valueOf(name), count);
				}
				catch (IllegalArgumentException ignored)
				{
					// A tree type from another version of the plugin
				}
			});
		}
		return result;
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
}
