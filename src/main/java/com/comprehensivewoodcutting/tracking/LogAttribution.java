package com.comprehensivewoodcutting.tracking;

import com.comprehensivewoodcutting.data.TreeType;
import java.util.EnumMap;
import java.util.Map;

/**
 * Decides how many logs were cut each tick.
 * <p>
 * Logs that land in the inventory are counted by type directly. Some logs never reach the inventory:
 * an open log basket stores them, and the infernal axe burns some. Those still give a Woodcutting XP drop,
 * so on a tick with an XP drop but no new inventory logs, one log of the tree being chopped is counted.
 */
public class LogAttribution
{
	private final Map<TreeType, Integer> inventoryGains = new EnumMap<>(TreeType.class);
	private boolean xpDrop;

	public void onInventoryGain(TreeType type, int count)
	{
		inventoryGains.merge(type, count, Integer::sum);
	}

	public void onXpDrop()
	{
		xpDrop = true;
	}

	/**
	 * Call once per game tick, then start collecting the next tick.
	 *
	 * @param chopping    whether the player is chopping
	 * @param currentTree the tree the player last clicked "Chop down" on, or null if unknown
	 * @return logs to add to the session for this tick
	 */
	public Map<TreeType, Integer> settle(boolean chopping, TreeType currentTree)
	{
		Map<TreeType, Integer> result = new EnumMap<>(TreeType.class);
		if (chopping)
		{
			result.putAll(inventoryGains);
			if (inventoryGains.isEmpty() && xpDrop && currentTree != null)
			{
				result.put(currentTree, 1);
			}
		}
		inventoryGains.clear();
		xpDrop = false;
		return result;
	}
}
