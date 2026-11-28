package com.comprehensivewoodcutting.data;

import com.google.common.collect.ImmutableList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.runelite.api.gameval.NpcID;

/**
 * Event-specific solving logic, kept free of client code so it can be unit tested.
 */
public final class ForestryHelpers
{
	private static final int RITUAL_FIRST = NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_A_1;
	private static final int RITUAL_LAST = NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_D_4;

	/**
	 * Unfruited flowering bushes, in colour order. Bushes with the same index are a matching pair.
	 */
	private static final List<Integer> BUSHES = ImmutableList.of(
		NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL01, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL02,
		NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL03, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL04,
		NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL05, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL06,
		NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL07, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL08);

	private ForestryHelpers()
	{
	}

	public static boolean isRitualCircle(int npcId)
	{
		return npcId >= RITUAL_FIRST && npcId <= RITUAL_LAST;
	}

	/**
	 * Ritual circle NPCs are named A_1 to D_4: one part is the shape and the other the colour.
	 * The answer is the circle whose letter and number no other circle shares.
	 *
	 * @param circleIds the NPC IDs of the circles currently shown
	 * @return the correct circle's NPC ID, or -1 if there isn't exactly one
	 */
	public static int ritualAnswer(Collection<Integer> circleIds)
	{
		Map<Integer, Integer> letters = new HashMap<>();
		Map<Integer, Integer> numbers = new HashMap<>();
		for (int id : circleIds)
		{
			if (isRitualCircle(id))
			{
				letters.merge(letter(id), 1, Integer::sum);
				numbers.merge(number(id), 1, Integer::sum);
			}
		}

		int answer = -1;
		for (int id : circleIds)
		{
			if (isRitualCircle(id) && letters.get(letter(id)) == 1 && numbers.get(number(id)) == 1)
			{
				if (answer != -1 && answer != id)
				{
					return -1;
				}
				answer = id;
			}
		}
		return answer;
	}

	private static int letter(int id)
	{
		return (id - RITUAL_FIRST) / 4;
	}

	private static int number(int id)
	{
		return (id - RITUAL_FIRST) % 4;
	}

	/**
	 * @return the bush's colour index (0-7), or -1 if it isn't an unfruited flowering bush
	 */
	public static int bushColour(int npcId)
	{
		return BUSHES.indexOf(npcId);
	}

	/**
	 * Translates what an entling says into the pruning option it wants (OSRS Wiki).
	 *
	 * @return the option to use, or null if the text isn't a pruning request
	 */
	public static String entlingPrune(String overheadText)
	{
		if (overheadText == null)
		{
			return null;
		}
		String text = overheadText.toLowerCase(Locale.ROOT);
		if (text.contains("breezy at the back"))
		{
			return "Prune-back";
		}
		if (text.contains("leafy mullet"))
		{
			return "Prune-top + sides";
		}
		if (text.contains("short back and sides"))
		{
			return "Prune-back + sides";
		}
		if (text.contains("short on top"))
		{
			return "Prune-top";
		}
		return null;
	}
}
