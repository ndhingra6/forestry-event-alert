package com.forestryalert;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/**
 * The Forestry events and the NPCs / game objects whose presence marks each one.
 * IDs come from RuneLite's generated gameval tables (the same ones the core Woodcutting plugin uses).
 */
@Getter
@RequiredArgsConstructor
public enum ForestryEvent
{
	RISING_ROOTS("Rising Roots",
		ImmutableSet.of(),
		ImmutableSet.of(
			ObjectID.GATHERING_EVENT_RISING_ROOTS,
			ObjectID.GATHERING_EVENT_RISING_ROOTS_SPECIAL),
		ForestryAlertConfig::alertRisingRoots),

	STRUGGLING_SAPLING("Struggling Sapling",
		ImmutableSet.of(),
		ImmutableSet.of(
			ObjectID.GATHERING_EVENT_SAPLING_1X1,
			ObjectID.GATHERING_EVENT_SAPLING_WITHERING_1X1,
			ObjectID.GATHERING_EVENT_SAPLING_2X2,
			ObjectID.GATHERING_EVENT_SAPLING_WITHERING_2X2,
			ObjectID.GATHERING_EVENT_SAPLING_3X3,
			ObjectID.GATHERING_EVENT_SAPLING_WITHERING_3X3,
			ObjectID.GATHERING_EVENT_SAPLING_4X4,
			ObjectID.GATHERING_EVENT_SAPLING_WITHERING_4X4),
		ForestryAlertConfig::alertStrugglingSapling),

	FLOWERING_BUSH("Flowering Bush",
		ImmutableSet.of(
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL01,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL02,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL03,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL04,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL05,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL06,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL07,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_COL08,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL01,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL02,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL03,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL04,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL05,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL06,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL07,
			NpcID.GATHERING_EVENT_FLOWERING_TREE_BUSH_FRUITED_COL08),
		ImmutableSet.of(),
		ForestryAlertConfig::alertFloweringBush),

	PHEASANT_CONTROL("Pheasant Control",
		ImmutableSet.of(NpcID.GATHERING_EVENT_PHEASANT_FORESTER),
		ImmutableSet.of(),
		ForestryAlertConfig::alertPheasantControl),

	BEE_HIVE("Bee Hive",
		ImmutableSet.of(
			NpcID.GATHERING_EVENT_BEES_BEEKEEPER,
			NpcID.GATHERING_EVENT_BEES_BEEBOX_1,
			NpcID.GATHERING_EVENT_BEES_BEEBOX_2,
			NpcID.GATHERING_EVENT_BEES_BEEBOX_3,
			NpcID.GATHERING_EVENT_BEES_BEEBOX_4),
		ImmutableSet.of(),
		ForestryAlertConfig::alertBeeHive),

	FRIENDLY_ENT("Friendly Ent",
		ImmutableSet.of(
			NpcID.GATHERING_EVENT_ENTLINGS_NPC_01,
			NpcID.GATHERING_EVENT_ENTLINGS_NPC_01_PRUNED),
		ImmutableSet.of(),
		ForestryAlertConfig::alertFriendlyEnt),

	POACHERS("Poachers",
		ImmutableSet.of(
			NpcID.GATHERING_EVENT_POACHERS_FOX_OUTDOORS,
			NpcID.GATHERING_EVENT_POACHERS_FOX_INDOORS),
		ImmutableSet.of(),
		ForestryAlertConfig::alertPoachers),

	ENCHANTMENT_RITUAL("Enchantment Ritual",
		ImmutableSet.of(NpcID.GATHERING_EVENT_ENCHANTED_RITUAL_DRYAD),
		ImmutableSet.of(),
		ForestryAlertConfig::alertEnchantmentRitual),

	LEPRECHAUN("Woodcutting Leprechaun",
		ImmutableSet.of(NpcID.GATHERING_EVENT_WOODCUTTING_LEPRECHAUN),
		ImmutableSet.of(),
		ForestryAlertConfig::alertLeprechaun);

	private final String displayName;
	private final Set<Integer> npcIds;
	private final Set<Integer> objectIds;
	private final Predicate<ForestryAlertConfig> enabled;

	private static final Map<Integer, ForestryEvent> BY_NPC;
	private static final Map<Integer, ForestryEvent> BY_OBJECT;

	static
	{
		ImmutableMap.Builder<Integer, ForestryEvent> npcs = ImmutableMap.builder();
		ImmutableMap.Builder<Integer, ForestryEvent> objects = ImmutableMap.builder();
		for (ForestryEvent e : values())
		{
			e.npcIds.forEach(id -> npcs.put(id, e));
			e.objectIds.forEach(id -> objects.put(id, e));
		}
		BY_NPC = npcs.build();
		BY_OBJECT = objects.build();
	}

	@Nullable
	public static ForestryEvent forNpc(int npcId)
	{
		return BY_NPC.get(npcId);
	}

	@Nullable
	public static ForestryEvent forObject(int objectId)
	{
		return BY_OBJECT.get(objectId);
	}

	public boolean isEnabled(ForestryAlertConfig config)
	{
		return enabled.test(config);
	}
}
