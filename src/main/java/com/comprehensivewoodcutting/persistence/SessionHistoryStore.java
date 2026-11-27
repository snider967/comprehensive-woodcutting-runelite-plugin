package com.comprehensivewoodcutting.persistence;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.util.Filepath;

/**
 * Saves finished sessions to one JSON-lines file per account in the plugin's data folder.
 * Appending a line per session keeps writes cheap and means a damaged line only loses that one session.
 * <p>
 * Every method does disk I/O, so call them off the client thread.
 */
@Slf4j
public class SessionHistoryStore
{
	private final Filepath directory;
	private final Gson gson;

	public SessionHistoryStore(Filepath directory, Gson gson)
	{
		this.directory = directory;
		this.gson = gson;
	}

	public synchronized void append(long accountHash, SessionRecord record) throws IOException
	{
		directory.createDirectories();
		try (BufferedWriter writer = file(accountHash).openBufferedWriter(
			StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND))
		{
			writer.write(gson.toJson(record));
			writer.newLine();
		}
	}

	/**
	 * @return every saved session for the account, oldest first
	 */
	public synchronized List<SessionRecord> load(long accountHash) throws IOException
	{
		List<SessionRecord> records = new ArrayList<>();
		Filepath file = file(accountHash);
		if (!file.exists())
		{
			return records;
		}

		try (BufferedReader reader = file.openBufferedReader())
		{
			String line;
			int lineNumber = 0;
			while ((line = reader.readLine()) != null)
			{
				lineNumber++;
				if (line.trim().isEmpty())
				{
					continue;
				}
				try
				{
					SessionRecord record = gson.fromJson(line, SessionRecord.class);
					if (record != null)
					{
						records.add(record);
					}
				}
				catch (JsonParseException e)
				{
					log.warn("Skipping unreadable history line {} in {}", lineNumber, file.getFileName());
				}
			}
		}
		return records;
	}

	private Filepath file(long accountHash)
	{
		return directory.joinSegment("history-" + accountHash + ".jsonl");
	}
}
