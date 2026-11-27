package com.comprehensivewoodcutting.data;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

/**
 * Tree types, keyed by the log item each one gives and by the in-game names of the trees.
 * Object IDs, levels and respawn ranges get added in Phase 4 for overlays and timers.
 */
@Getter
public enum TreeType
{
	NORMAL("Tree", ItemID.LOGS, "Tree", "Dead tree", "Evergreen tree", "Evergreen", "Jungle tree"),
	ACHEY("Achey", ItemID.ACHEY_TREE_LOGS, "Achey tree"),
	OAK("Oak", ItemID.OAK_LOGS, "Oak tree", "Oak"),
	WILLOW("Willow", ItemID.WILLOW_LOGS, "Willow tree", "Willow"),
	TEAK("Teak", ItemID.TEAK_LOGS, "Teak tree", "Teak"),
	JUNIPER("Juniper", ItemID.JUNIPER_LOGS, "Juniper tree"),
	JATOBA("Jatoba", ItemID.JATOBA_LOGS, "Jatoba tree"),
	MAPLE("Maple", ItemID.MAPLE_LOGS, "Maple tree"),
	MAHOGANY("Mahogany", ItemID.MAHOGANY_LOGS, "Mahogany tree", "Mahogany"),
	ARCTIC_PINE("Arctic pine", ItemID.ARCTIC_PINE_LOG, "Arctic pine"),
	CAMPHOR("Camphor", ItemID.CAMPHOR_LOGS, "Camphor tree"),
	YEW("Yew", ItemID.YEW_LOGS, "Yew tree", "Yew"),
	BLISTERWOOD("Blisterwood", ItemID.BLISTERWOOD_LOGS, "Blisterwood tree"),
	IRONWOOD("Ironwood", ItemID.IRONWOOD_LOGS, "Ironwood tree"),
	MAGIC("Magic", ItemID.MAGIC_LOGS, "Magic tree"),
	ROSEWOOD("Rosewood", ItemID.ROSEWOOD_LOGS, "Rosewood tree"),
	REDWOOD("Redwood", ItemID.REDWOOD_LOGS, "Redwood tree", "Redwood");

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
	private final int logItemId;
	private final String[] treeNames;

	TreeType(String displayName, int logItemId, String... treeNames)
	{
		this.displayName = displayName;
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
