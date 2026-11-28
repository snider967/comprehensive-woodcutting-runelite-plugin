package com.comprehensivewoodcutting.persistence;

import com.comprehensivewoodcutting.data.NestType;
import com.comprehensivewoodcutting.data.TreeType;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Turns session history into CSV, one row per session and one column per tree type.
 */
public final class CsvExporter
{
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private CsvExporter()
	{
	}

	public static String toCsv(List<SessionRecord> records, ZoneId zone)
	{
		StringBuilder sb = new StringBuilder();
		sb.append("start,end,duration_minutes,xp,total_logs,nests,ge_value,high_alch_value");
		for (TreeType type : TreeType.values())
		{
			sb.append(',').append(type.name().toLowerCase()).append("_logs");
		}
		sb.append(",active_minutes,forestry_events");
		for (NestType type : NestType.values())
		{
			sb.append(',').append(type.name().toLowerCase()).append("_nests");
		}
		sb.append('\n');

		for (SessionRecord record : records)
		{
			Map<TreeType, Integer> logs = record.logsByType();
			sb.append(format(record.getStartMillis(), zone)).append(',')
				.append(format(record.getEndMillis(), zone)).append(',')
				.append(Math.max(0, record.getEndMillis() - record.getStartMillis()) / 60_000).append(',')
				.append(record.getXp()).append(',')
				.append(record.totalLogs()).append(',')
				.append(record.getNests()).append(',')
				.append(record.getGeValue()).append(',')
				.append(record.getHaValue());
			for (TreeType type : TreeType.values())
			{
				sb.append(',').append(logs.getOrDefault(type, 0));
			}
			sb.append(',').append(record.effectiveActiveMillis() / 60_000)
				.append(',').append(record.getForestryEvents());
			Map<NestType, Integer> nests = record.nestsByType();
			for (NestType type : NestType.values())
			{
				sb.append(',').append(nests.getOrDefault(type, 0));
			}
			sb.append('\n');
		}
		return sb.toString();
	}

	private static String format(long millis, ZoneId zone)
	{
		return TIME.format(Instant.ofEpochMilli(millis).atZone(zone));
	}
}
