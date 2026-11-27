package com.comprehensivewoodcutting.tracking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import com.comprehensivewoodcutting.data.TreeType;
import java.util.Map;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class InventoryLogDiffTest
{
	private static final int AXE = ItemID.RUNE_AXE;

	@Test
	public void firstSnapshotReportsNothing()
	{
		InventoryLogDiff diff = new InventoryLogDiff();
		assertTrue(diff.update(new int[]{AXE, ItemID.OAK_LOGS}, new int[]{1, 1}).isEmpty());
	}

	@Test
	public void reportsGainedLogsByType()
	{
		InventoryLogDiff diff = new InventoryLogDiff();
		diff.update(new int[]{AXE, ItemID.OAK_LOGS, -1, -1}, new int[]{1, 1, 0, 0});

		Map<TreeType, Integer> gained = diff.update(
			new int[]{AXE, ItemID.OAK_LOGS, ItemID.OAK_LOGS, ItemID.YEW_LOGS},
			new int[]{1, 1, 1, 1});

		assertEquals(2, gained.size());
		assertEquals(1, (int) gained.get(TreeType.OAK));
		assertEquals(1, (int) gained.get(TreeType.YEW));
	}

	@Test
	public void ignoresLosingLogs()
	{
		InventoryLogDiff diff = new InventoryLogDiff();
		diff.update(new int[]{ItemID.OAK_LOGS, ItemID.OAK_LOGS}, new int[]{1, 1});
		assertTrue(diff.update(new int[]{-1, -1}, new int[]{0, 0}).isEmpty());
	}

	@Test
	public void resetStartsFresh()
	{
		InventoryLogDiff diff = new InventoryLogDiff();
		diff.update(new int[]{-1}, new int[]{0});
		diff.reset();
		assertTrue(diff.update(new int[]{ItemID.OAK_LOGS}, new int[]{1}).isEmpty());
	}
}
