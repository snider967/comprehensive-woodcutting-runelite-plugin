package com.comprehensivewoodcutting.data;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

/**
 * Tree types, keyed by the log item each one gives and by the in-game names of the trees.
 * Trees in the scene are recognised by name (see {@link #fromTreeName}), so no object ID list is needed.
 */
@Getter
public enum TreeType
{
	NORMAL("Tree", 1, ItemID.LOGS, "Tree", "Dead tree", "Evergreen tree", "Evergreen", "Jungle tree"),
	ACHEY("Achey", 1, ItemID.ACHEY_TREE_LOGS, "Achey tree"),
	OAK("Oak", 15, ItemID.OAK_LOGS, "Oak tree", "Oak"),
	WILLOW("Willow", 30, ItemID.WILLOW_LOGS, "Willow tree", "Willow"),
	TEAK("Teak", 35, ItemID.TEAK_LOGS, "Teak tree", "Teak"),
	JUNIPER("Juniper", 42, ItemID.JUNIPER_LOGS, "Juniper tree"),
	JATOBA("Jatoba", 40, ItemID.JATOBA_LOGS, "Jatoba tree"),
	MAPLE("Maple", 45, ItemID.MAPLE_LOGS, "Maple tree"),
	MAHOGANY("Mahogany", 50, ItemID.MAHOGANY_LOGS, "Mahogany tree", "Mahogany"),
	ARCTIC_PINE("Arctic pine", 54, ItemID.ARCTIC_PINE_LOG, "Arctic pine"),
	CAMPHOR("Camphor", 66, ItemID.CAMPHOR_LOGS, "Camphor tree"),
	YEW("Yew", 60, ItemID.YEW_LOGS, "Yew tree", "Yew"),
	BLISTERWOOD("Blisterwood", 62, ItemID.BLISTERWOOD_LOGS, "Blisterwood tree"),
	IRONWOOD("Ironwood", 80, ItemID.IRONWOOD_LOGS, "Ironwood tree"),
	MAGIC("Magic", 75, ItemID.MAGIC_LOGS, "Magic tree"),
	ROSEWOOD("Rosewood", 92, ItemID.ROSEWOOD_LOGS, "Rosewood tree"),
	REDWOOD("Redwood", 90, ItemID.REDWOOD_LOGS, "Redwood tree", "Redwood");

	private static final Map<Integer, TreeType> BY_LOG_ID = new HashMap<>();
	private static final Map<String, TreeType> BY_NAME = new HashMap<>();

	static
	{
		for (TreeType type : values())
		{
			BY_LOG_ID.put(type.logItemId, type);
			for (String name : type.treeNames)
			{
				BY_NAME.put(name.toLowerCase(Locale.ROOT), type);
			}
		}
	}

	private final String displayName;
	/**
	 * Woodcutting level needed to chop it (OSRS Wiki).
	 */
	private final int level;
	private final int logItemId;
	private final String[] treeNames;

	TreeType(String displayName, int level, int logItemId, String... treeNames)
	{
		this.displayName = displayName;
		this.level = level;
		this.logItemId = logItemId;
		this.treeNames = treeNames;
	}

	@Override
	public String toString()
	{
		return displayName;
	}

	/**
	 * @return the tree type that gives this log, or null if the item is not a tracked log
	 */
	public static TreeType fromLogItemId(int itemId)
	{
		return BY_LOG_ID.get(itemId);
	}

	/**
	 * @param name a tree's in-game name with color tags already removed, e.g. "Magic tree"
	 * @return the matching tree type, or null if it's not a known tree (Forestry roots, for example)
	 */
	public static TreeType fromTreeName(String name)
	{
		return name == null ? null : BY_NAME.get(name.trim().toLowerCase(Locale.ROOT));
	}
}
