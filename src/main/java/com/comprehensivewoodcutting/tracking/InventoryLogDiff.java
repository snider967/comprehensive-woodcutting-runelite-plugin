package com.comprehensivewoodcutting.tracking;

import com.comprehensivewoodcutting.data.TreeType;
import java.util.EnumMap;
import java.util.Map;

/**
 * Remembers how many of each log the inventory held, and reports increases when it changes.
 */
public class InventoryLogDiff
{
	private Map<TreeType, Integer> previous;

	/**
	 * @param itemIds    item ID in each inventory slot (empty slots may be -1)
	 * @param quantities quantity in each slot, same order as itemIds
	 * @return how many of each log type were added since the last call; empty on the first call
	 */
	public Map<TreeType, Integer> update(int[] itemIds, int[] quantities)
	{
		Map<TreeType, Integer> counts = new EnumMap<>(TreeType.class);
		for (int i = 0; i < itemIds.length; i++)
		{
			TreeType type = TreeType.fromLogItemId(itemIds[i]);
			if (type != null)
			{
				counts.merge(type, quantities[i], Integer::sum);
			}
		}

		Map<TreeType, Integer> gained = new EnumMap<>(TreeType.class);
		if (previous != null)
		{
			for (Map.Entry<TreeType, Integer> entry : counts.entrySet())
			{
				int delta = entry.getValue() - previous.getOrDefault(entry.getKey(), 0);
				if (delta > 0)
				{
					gained.put(entry.getKey(), delta);
				}
			}
		}
		previous = counts;
		return gained;
	}

	public void reset()
	{
		previous = null;
	}
}
