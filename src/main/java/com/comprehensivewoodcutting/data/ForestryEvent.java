package com.comprehensivewoodcutting.data;

import com.google.common.collect.ImmutableSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import lombok.Getter;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/**
 * Every Forestry event, how to spot it, and what to do. Durations and instructions are from the OSRS Wiki.
 */
@Getter
public enum ForestryEvent
{
	RISING_ROOTS("Rising Roots", 93,
		"Chop the roots around the tree. The glowing anima-infused root moves around and is worth much more, so chop it first.",
		ImmutableSet.of(),
		ImmutableSet.of(ObjectID.GATHERING_EVENT_RISING_ROOTS, ObjectID.GATHERING_EVENT_RISING_ROOTS_SPECIAL)),

	STRUGGLING_SAPLING("Struggling Sapling", 240,
		"Collect from three resource piles to make mulch, in the right order, then feed it to the sapling. The game tells you when an ingredient is right.",
		ImmutableSet.of(NpcID.GATHERING_EVENT_SAPLING_NPC_HPBAR_1X1, NpcID.GATHERING_EVENT_SAPLING_NPC_HPBAR_2X2),
		ImmutableSet.of(
			ObjectID.GATHERING_EVENT_SAPLING_1X1, ObjectID.GATHERING_EVENT_SAPLING_WITHERING_1X1,
			ObjectID.GATHERING_EVENT_SAPLING_2X2, ObjectID.GATHERING_EVENT_SAPLING_WITHERING_2X2,
			ObjectID.GATHERING_EVENT_SAPLING_3X3, ObjectID.GATHERING_EVENT_SAPLING_WITHERING_3X3,
			ObjectID.GATHERING_EVENT_SAPLING_4X4, ObjectID.GATHERING_EVENT_SAPLING_WITHERING_4X4,
			ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_1, ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_2,
			ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_3, ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_4A,
			ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_4B, ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_4C,
			ObjectID.GATHERING_EVENT_SAPLING_INGREDIENT_5)),

	FRIENDLY_ENT("Friendly Ent", 120,
		"Prune each entling the way it asks (top, back or sides). The hint above each entling shows which option to pick. Wrong picks stun you.",
		ImmutableSet.of(NpcID.GATHERING_EVENT_ENTLINGS_NPC_01, NpcID.GATHERING_EVENT_ENTLINGS_NPC_01_PRUNED),
		ImmutableSet.of()),

	FLOWERING_TREE("Flowering Tree", 180,
		"Find two bushes of the same colour and carry pollen back and forth between them until both are pollinated. Matching bushes share a highlight colour.",
		ImmutableSet.of(
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL01, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL02,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL03, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL04,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL05, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL06,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL07, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL08,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL01, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL02,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL03, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL04,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL05, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL06,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL07, NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL08,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BEES),
		ImmutableSet.of()),

	LEPRECHAUN("Woodcutting Leprechaun", 72,
		"Stand under the ends of the rainbow to build up Leprechaun's luck, which boosts your next chops. The leprechaun will also bank your logs.",
		ImmutableSet.of(NpcID.GATHERING_EVENT_WOODCUTTING_LEPRECHAUN),
		ImmutableSet.of(ObjectID.GATHERING_EVENT_WOODCUTTING_LEPRECHAUN_RAINBOW)),

	BEEHIVE("Beehive", 150,
		"Use logs on the unfinished beehives to build them. Each finished hive gives bark and XP.",
		ImmutableSet.of(NpcID.GATHERING_EVENT_BEES_BEEKEEPER, NpcID.GATHERING_EVENT_BEES_BEEBOX_1,
			NpcID.GATHERING_EVENT_BEES_BEEBOX_2, NpcID.GATHERING_EVENT_BEES_BEEBOX_3, NpcID.GATHERING_EVENT_BEES_BEEBOX_4),
		ImmutableSet.of()),

	POACHERS("Poachers", 110,
		"Disarm the fox traps the poachers lay before the fox runs into them. Missing more than two fails the event.",
		ImmutableSet.of(NpcID.GATHERING_EVENT_POACHERS_TRAP,
			NpcID.GATHERING_EVENT_POACHERS_POACHER01_OUTDOORS, NpcID.GATHERING_EVENT_POACHERS_POACHER02_OUTDOORS,
			NpcID.GATHERING_EVENT_POACHERS_POACHER03_OUTDOORS, NpcID.GATHERING_EVENT_POACHERS_POACHER01_INDOORS,
			NpcID.GATHERING_EVENT_POACHERS_POACHER02_INDOORS, NpcID.GATHERING_EVENT_POACHERS_POACHER03_INDOORS,
			NpcID.GATHERING_EVENT_POACHERS_FOX_OUTDOORS, NpcID.GATHERING_EVENT_POACHERS_FOX_INDOORS),
		ImmutableSet.of()),

	ENCHANTMENT_RITUAL("Enchantment Ritual", 120,
		"Stand on the ritual circle whose colour and shape no other circle shares, within 15 seconds. The correct circle is highlighted.",
		ImmutableSet.of(NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_DRYAD,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_A_1, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_A_2,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_A_3, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_A_4,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_B_1, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_B_2,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_B_3, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_B_4,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_C_1, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_C_2,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_C_3, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_C_4,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_D_1, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_D_2,
			NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_D_3, NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_D_4),
		ImmutableSet.of()),

	PHEASANT_CONTROL("Pheasant Control", 96,
		"Take an egg from an empty pheasant nest and bring it to the Freaky Forester before a pheasant catches you. You can carry one egg at a time.",
		ImmutableSet.of(NpcID.GATHERING_EVENT_PHEASANT_FORESTER, NpcID.GATHERING_EVENT_PHEASANT),
		ImmutableSet.of(ObjectID.GATHERING_EVENT_PHEASANT_NEST01, ObjectID.GATHERING_EVENT_PHEASANT_NEST02));

	private static final Map<Integer, ForestryEvent> BY_NPC = new HashMap<>();
	private static final Map<Integer, ForestryEvent> BY_OBJECT = new HashMap<>();

	static
	{
		for (ForestryEvent event : values())
		{
			event.npcIds.forEach(id -> BY_NPC.put(id, event));
			event.objectIds.forEach(id -> BY_OBJECT.put(id, event));
		}
	}

	private final String displayName;
	/**
	 * Roughly how long the event lasts, in seconds.
	 */
	private final int durationSeconds;
	private final String instructions;
	private final Set<Integer> npcIds;
	private final Set<Integer> objectIds;

	ForestryEvent(String displayName, int durationSeconds, String instructions, Set<Integer> npcIds, Set<Integer> objectIds)
	{
		this.displayName = displayName;
		this.durationSeconds = durationSeconds;
		this.instructions = instructions;
		this.npcIds = npcIds;
		this.objectIds = objectIds;
	}

	public static ForestryEvent forNpc(int npcId)
	{
		return BY_NPC.get(npcId);
	}

	public static ForestryEvent forObject(int objectId)
	{
		return BY_OBJECT.get(objectId);
	}
}
