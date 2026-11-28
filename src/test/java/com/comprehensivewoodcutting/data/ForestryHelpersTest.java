package com.comprehensivewoodcutting.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import java.util.List;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import org.junit.Test;

public class ForestryHelpersTest
{
	@Test
	public void ritualAnswerIsTheCircleSharingNothing()
	{
		// A_1, A_2, B_1, B_2 pair up; C_3 has a unique letter and number
		List<Integer> circles = List.of(
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_A_1, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_A_2,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_B_1, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_B_2,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_C_3);
		assertEquals(NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_C_3, ForestryHelpers.ritualAnswer(circles));
	}

	@Test
	public void ritualWithNoUniqueCircleGivesNoAnswer()
	{
		List<Integer> circles = List.of(
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_A_1, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_A_2,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_B_1, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_B_2);
		assertEquals(-1, ForestryHelpers.ritualAnswer(circles));
	}

	@Test
	public void bushColoursPairUp()
	{
		assertEquals(0, ForestryHelpers.bushColour(NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL01));
		assertEquals(7, ForestryHelpers.bushColour(NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL08));
		assertEquals(-1, ForestryHelpers.bushColour(NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL01));
	}

	@Test
	public void entlingRequestsMapToPruneOptions()
	{
		assertEquals("Prune-back", ForestryHelpers.entlingPrune("Breezy at the back!"));
		assertEquals("Prune-top + sides", ForestryHelpers.entlingPrune("A leafy mullet!"));
		assertEquals("Prune-back + sides", ForestryHelpers.entlingPrune("Short back and sides!"));
		assertEquals("Prune-top", ForestryHelpers.entlingPrune("Short on top!"));
		assertNull(ForestryHelpers.entlingPrune("Thank you!"));
	}

	@Test
	public void eventsAreFoundByNpcAndObject()
	{
		assertSame(ForestryEvent.POACHERS, ForestryEvent.forNpc(NpcID.GATHERING_EVENT_POACHERS_TRAP));
		assertSame(ForestryEvent.RISING_ROOTS, ForestryEvent.forObject(ObjectID.GATHERING_EVENT_RISING_ROOTS_SPECIAL));
		assertSame(ForestryEvent.PHEASANT_CONTROL, ForestryEvent.forObject(ObjectID.GATHERING_EVENT_PHEASANT_NEST02));
		assertNull(ForestryEvent.forNpc(1));
	}

	@Test
	public void stumpsAreRecognised()
	{
		assertEquals(true, StumpIds.isStump(ObjectID.MAGIC_TREE_STUMP_NEW));
		assertEquals(false, StumpIds.isStump(1));
	}
}
