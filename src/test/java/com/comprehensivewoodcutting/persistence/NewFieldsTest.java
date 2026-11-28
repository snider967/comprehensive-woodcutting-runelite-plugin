package com.comprehensivewoodcutting.persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import com.comprehensivewoodcutting.PriceMode;
import com.comprehensivewoodcutting.data.NestType;
import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.goals.Goal;
import com.comprehensivewoodcutting.goals.GoalEvaluator;
import com.comprehensivewoodcutting.goals.GoalScope;
import com.comprehensivewoodcutting.goals.GoalType;
import com.comprehensivewoodcutting.tracking.ChopStateTracker;
import com.comprehensivewoodcutting.tracking.SessionTracker;
import com.comprehensivewoodcutting.tracking.Totals;
import com.comprehensivewoodcutting.tracking.WoodcuttingSession;
import com.google.gson.Gson;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

/**
 * Active time, Forestry event counts and nest types, plus reading history lines saved before they existed.
 */
public class NewFieldsTest
{
	private static final Instant T0 = Instant.parse("2026-01-01T12:00:00Z");

	@Test
	public void oldHistoryLinesStillLoad()
	{
		String oldLine = "{\"startMillis\":0,\"endMillis\":3600000,\"xp\":100,\"nests\":1,\"geValue\":5,\"haValue\":6,"
			+ "\"logs\":{\"OAK\":3}}";
		SessionRecord record = new Gson().fromJson(oldLine, SessionRecord.class);

		assertEquals(0, record.getActiveMillis());
		assertEquals(3_600_000, record.effectiveActiveMillis());
		assertEquals(0, record.getForestryEvents());
		assertTrue(record.nestsByType().isEmpty());
		assertEquals(3, record.totalLogs());
	}

	@Test
	public void sessionRoundTripsNewFields()
	{
		SessionTracker tracker = new SessionTracker(Clock.fixed(T0, ZoneOffset.UTC));
		tracker.recordActive(600);
		tracker.recordForestryEvent();
		assertNull("active time and events don't start a session", tracker.getCurrent());

		tracker.recordLogs(TreeType.YEW, 1, 0, 0);
		tracker.recordActive(1200);
		tracker.recordForestryEvent();
		tracker.recordNest();
		tracker.recordNestType(NestType.CLUE);
		WoodcuttingSession session = tracker.endSession();

		Gson gson = new Gson();
		SessionRecord record = gson.fromJson(gson.toJson(SessionRecord.of(session)), SessionRecord.class);
		assertEquals(1200, record.getActiveMillis());
		assertEquals(1, record.getForestryEvents());
		assertEquals(1, (int) record.nestsByType().get(NestType.CLUE));

		Totals totals = Totals.of(record).plus(Totals.of(record));
		assertEquals(2400, totals.getActiveMillis());
		assertEquals(2, totals.getForestryEvents());
		assertEquals(2, (int) totals.getNestTypes().get(NestType.CLUE));
	}

	@Test
	public void csvIncludesNewColumns()
	{
		String csv = CsvExporter.toCsv(List.of(new SessionRecord(0, 600_000, 0, 0, 0, 0, new java.util.HashMap<>())),
			ZoneOffset.UTC);
		assertTrue(csv.split("\n")[0].contains(",active_minutes,forestry_events,seeds_nests"));
		// No active time recorded, so it falls back to the 10 minute duration
		assertTrue(csv.split("\n")[1].contains(",10,0,0,0,0,0,0"));
	}

	@Test
	public void forestryAndActiveTimeGoals()
	{
		SessionRecord record = new SessionRecord(0, 7_200_000, 0, 0, 0, 0, new java.util.HashMap<>(),
			1_800_000, 3, new java.util.HashMap<>());
		Totals session = Totals.of(record);

		Goal events = Goal.create(GoalType.FORESTRY_EVENTS, GoalScope.SESSION, null, 6, 0);
		assertEquals(50, GoalEvaluator.evaluate(events, 0, session, session, Duration.ofMinutes(30), PriceMode.GRAND_EXCHANGE).getPercent());

		// 30 active minutes out of 60, even though the session lasted two hours
		Goal minutes = Goal.create(GoalType.TIME, GoalScope.SESSION, null, 60, 0);
		assertEquals(30, GoalEvaluator.evaluate(minutes, 0, session, session, Duration.ofMinutes(30), PriceMode.GRAND_EXCHANGE).getRemaining());
	}

	@Test
	public void nestItemsAreClassified()
	{
		assertEquals(NestType.CLUE, NestType.forItem(ItemID.WC_CLUE_NEST_ELITE));
		assertEquals(NestType.RING, NestType.forItem(ItemID.BIRD_NEST_RING));
		assertEquals(NestType.SEEDS, NestType.forItem(ItemID.BIRD_NEST_SEEDS_JAN2019));
		assertNull(NestType.forItem(ItemID.LOGS));
	}

	@Test
	public void choppedWithinLooksBackFurtherThanGrace()
	{
		ChopStateTracker chop = new ChopStateTracker();
		chop.onTick(100, true);
		chop.onTick(108, false);
		assertTrue(!chop.isChopping());
		assertTrue(chop.choppedWithin(10));
		chop.onTick(111, false);
		assertTrue(!chop.choppedWithin(10));
	}
}
