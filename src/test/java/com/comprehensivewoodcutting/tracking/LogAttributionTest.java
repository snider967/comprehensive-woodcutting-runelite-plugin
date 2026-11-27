package com.comprehensivewoodcutting.tracking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import com.comprehensivewoodcutting.data.TreeType;
import java.util.Map;
import org.junit.Test;

public class LogAttributionTest
{
	@Test
	public void inventoryLogsCountByType()
	{
		LogAttribution attribution = new LogAttribution();
		attribution.onInventoryGain(TreeType.OAK, 1);
		attribution.onXpDrop();

		Map<TreeType, Integer> logs = attribution.settle(true, TreeType.OAK);
		assertEquals(1, logs.size());
		assertEquals(1, (int) logs.get(TreeType.OAK));
	}

	@Test
	public void xpDropWithoutInventoryLogCountsCurrentTree()
	{
		// Log basket or infernal axe: the log never reaches the inventory
		LogAttribution attribution = new LogAttribution();
		attribution.onXpDrop();

		Map<TreeType, Integer> logs = attribution.settle(true, TreeType.MAGIC);
		assertEquals(1, (int) logs.get(TreeType.MAGIC));
	}

	@Test
	public void xpDropOnUnknownTreeCountsNothing()
	{
		// Forestry Rising Roots and other non-tree targets give XP but no logs
		LogAttribution attribution = new LogAttribution();
		attribution.onXpDrop();
		assertTrue(attribution.settle(true, null).isEmpty());
	}

	@Test
	public void nothingCountsWhenNotChopping()
	{
		LogAttribution attribution = new LogAttribution();
		attribution.onInventoryGain(TreeType.YEW, 5);
		attribution.onXpDrop();
		assertTrue(attribution.settle(false, TreeType.YEW).isEmpty());
	}

	@Test
	public void eachTickStartsFresh()
	{
		LogAttribution attribution = new LogAttribution();
		attribution.onXpDrop();
		attribution.settle(true, TreeType.MAGIC);
		assertTrue(attribution.settle(true, TreeType.MAGIC).isEmpty());
	}

	@Test
	public void treeNamesMatchIgnoringCase()
	{
		assertEquals(TreeType.MAGIC, TreeType.fromTreeName("Magic tree"));
		assertEquals(TreeType.NORMAL, TreeType.fromTreeName("tree"));
		assertEquals(null, TreeType.fromTreeName("Rising roots"));
	}
}
