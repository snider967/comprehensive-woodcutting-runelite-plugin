package com.comprehensivewoodcutting.persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import com.comprehensivewoodcutting.data.TreeType;
import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.runelite.client.util.Filepath;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class PersistenceTest
{
	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	private static SessionRecord record(long start, int oak, int yew)
	{
		Map<String, Integer> logs = new LinkedHashMap<>();
		logs.put(TreeType.OAK.name(), oak);
		logs.put(TreeType.YEW.name(), yew);
		return new SessionRecord(start, start + 3_600_000, 12_345, 2, 5_000, 6_000, logs);
	}

	@Test
	public void historyRoundTripsAndSkipsBadLines() throws Exception
	{
		Path dir = folder.getRoot().toPath();
		SessionHistoryStore store = new SessionHistoryStore(Filepath.Unchecked.getRooted(dir), new Gson());

		store.append(42, record(1_000, 10, 5));
		Files.write(dir.resolve("history-42.jsonl"), "not json\n".getBytes(), java.nio.file.StandardOpenOption.APPEND);
		store.append(42, record(2_000_000_000L, 0, 7));

		List<SessionRecord> loaded = store.load(42);
		assertEquals(2, loaded.size());
		assertEquals(15, loaded.get(0).totalLogs());
		assertEquals(7, (int) loaded.get(1).logsByType().get(TreeType.YEW));
		assertTrue(store.load(99).isEmpty());
	}

	@Test
	public void unknownTreeNamesAreIgnored()
	{
		SessionRecord record = record(0, 1, 1);
		record.getLogs().put("SOME_FUTURE_TREE", 9);
		assertEquals(2, record.totalLogs());
	}

	@Test
	public void csvHasHeaderAndOneRowPerSession()
	{
		String csv = CsvExporter.toCsv(List.of(record(0, 10, 5)), ZoneOffset.UTC);
		String[] lines = csv.split("\n");
		assertEquals(2, lines.length);
		assertTrue(lines[0].startsWith("start,end,duration_minutes,xp,total_logs,nests,ge_value,high_alch_value,normal_logs"));
		assertTrue(lines[1].startsWith("1970-01-01 00:00:00,1970-01-01 01:00:00,60,12345,15,2,5000,6000"));
	}
}
