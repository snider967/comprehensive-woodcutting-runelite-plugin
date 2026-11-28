package com.comprehensivewoodcutting.data;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

/**
 * Kinds of bird's nest that can drop while woodcutting.
 */
@Getter
public enum NestType
{
	SEEDS("seed", ItemID.BIRD_NEST_SEEDS, ItemID.BIRD_NEST_CHEAPSEEDS, ItemID.BIRD_NEST_DECENTSEEDS,
		ItemID.BIRD_NEST_SEEDS_JAN2019, ItemID.BIRD_NEST_DECENTSEEDS_JAN2019),
	RING("ring", ItemID.BIRD_NEST_RING),
	EGG("egg", ItemID.BIRD_NEST_EGG_RED, ItemID.BIRD_NEST_EGG_GREEN, ItemID.BIRD_NEST_EGG_BLUE),
	CLUE("clue", ItemID.WC_CLUE_NEST_BEGINNER, ItemID.WC_CLUE_NEST_EASY, ItemID.WC_CLUE_NEST_MEDIUM,
		ItemID.WC_CLUE_NEST_HARD, ItemID.WC_CLUE_NEST_ELITE),
	EMPTY("empty", ItemID.BIRD_NEST_EMPTY);

	private static final Map<Integer, NestType> BY_ITEM = new HashMap<>();

	static
	{
		for (NestType type : values())
		{
			for (int id : type.itemIds)
			{
				BY_ITEM.put(id, type);
			}
		}
	}

	private final String label;
	private final int[] itemIds;

	NestType(String label, int... itemIds)
	{
		this.label = label;
		this.itemIds = itemIds;
	}

	/**
	 * @return the nest type for a ground item, or null if it isn't a nest
	 */
	public static NestType forItem(int itemId)
	{
		return BY_ITEM.get(itemId);
	}
}
