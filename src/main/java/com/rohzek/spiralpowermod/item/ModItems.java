package com.rohzek.spiralpowermod.item;

import com.mojang.serialization.Codec;
import com.rohzek.spiralpowermod.armor.ModArmorMaterials;
import com.rohzek.spiralpowermod.block.ModBlocks;
import com.rohzek.spiralpowermod.lib.RefStrings;
import com.rohzek.spiralpowermod.tools.SpiralTier;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

// All items, tools and armor. Registry ids are snake_case versions of the
// original unlocalized names (coreDrill -> core_drill, and so on).
public class ModItems
{
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RefStrings.MODID);

	public static final DeferredRegister.DataComponents DATA_COMPONENTS =
			DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, RefStrings.MODID);

	// Yoko's Rifle fire mode (0 safe, 1 bullet, 2 spiral, 3 arrow). Was NBT "changeNum".
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> RIFLE_MODE =
			DATA_COMPONENTS.registerComponentType("rifle_mode", builder -> builder
					.persistent(Codec.intRange(0, 3))
					.networkSynchronized(ByteBufCodecs.VAR_INT));

	// Omni-tool mineable set: pickaxe + shovel + axe, like the original getToolClasses.
	public static final TagKey<Block> MINEABLE_SPIRAL_DRILL =
			BlockTags.create(RefStrings.rl("mineable/spiral_drill"));
	public static final TagKey<Block> INCORRECT_FOR_SPIRAL_TOOL =
			BlockTags.create(RefStrings.rl("incorrect_for_spiral_tool"));

	// Repair ingredients are new (the original materials had none):
	// spiral gear repairs with Raw Spiral Power. Flagged in the PR.
	public static final Tier SPIRAL_TIER = new SpiralTier(3000, 10.0F, 4.5F, 10,
			INCORRECT_FOR_SPIRAL_TOOL, () -> Ingredient.of(ModItems.SPIRAL_DROPLET.get()));
	public static final Tier SPIRAL_DRILL_TIER = new SpiralTier(5004, 10.0F, 4.5F, 10,
			INCORRECT_FOR_SPIRAL_TOOL, () -> Ingredient.of(ModItems.SPIRAL_DROPLET.get()));

	// Items
	public static final Supplier<Item> CORE_DRILL = ITEMS.registerItem("core_drill", CoreDrillItem::new);
	public static final Supplier<Item> BROKEN_DRILL = ITEMS.registerItem("broken_drill", BrokenDrillItem::new);
	public static final Supplier<Item> SPIRAL_DROPLET = ITEMS.registerItem("spiral_droplet", SpiralDropletItem::new);
	public static final Supplier<Item> SPIRAL_POWER_CHUNK = ITEMS.registerSimpleItem("spiral_power_chunk");

	// Vanilla has its own iron nugget now, but this one is kept for faithfulness.
	// Recipes accept the c:nuggets/iron tag so either nugget works.
	public static final Supplier<Item> IRON_NUGGET = ITEMS.registerSimpleItem("iron_nugget");

	public static final Supplier<Item> YOKO_BULLET = ITEMS.registerSimpleItem("yoko_bullet");
	public static final Supplier<Item> SPENT_CASING = ITEMS.registerSimpleItem("spent_casing");
	public static final Supplier<Item> BULLET_TIP = ITEMS.registerSimpleItem("bullet_tip");
	public static final Supplier<Item> BULLET_PRIMER = ITEMS.registerSimpleItem("bullet_primer");
	public static final Supplier<Item> BOX_OF_SHELLS = ITEMS.registerSimpleItem("box_of_shells");
	public static final Supplier<Item> BOX_OF_TIPS = ITEMS.registerSimpleItem("box_of_tips");
	public static final Supplier<Item> BOX_OF_PRIMERS = ITEMS.registerSimpleItem("box_of_primers");
	public static final Supplier<Item> BOX_OF_EMPTY = ITEMS.registerSimpleItem("box_of_empty");

	// Tools. Attack values keep the original totals: swords did 4 + 4.5 = 8.5,
	// the drill (a pickaxe) did 2 + 4.5 = 6.5. Attack speed is the modern
	// sword/pickaxe speed; the original had no attack cooldown.
	public static final Supplier<Item> SPIRAL_DRILL = ITEMS.registerItem("spiral_drill",
			properties -> new DiggerItem(SPIRAL_DRILL_TIER, MINEABLE_SPIRAL_DRILL,
					properties.attributes(DiggerItem.createAttributes(SPIRAL_DRILL_TIER, 2.0F, -2.8F))));
	public static final Supplier<Item> KAM_KATANA = ITEMS.registerItem("kam_katana",
			properties -> new SwordItem(SPIRAL_TIER,
					properties.attributes(SwordItem.createAttributes(SPIRAL_TIER, 4.0F, -2.4F))));
	public static final Supplier<Item> SIMON_KATANA = ITEMS.registerItem("simon_katana",
			properties -> new SwordItem(SPIRAL_TIER,
					properties.attributes(SwordItem.createAttributes(SPIRAL_TIER, 4.0F, -2.4F))));
	public static final Supplier<Item> VIRAL_CLEAVER = ITEMS.registerItem("viral_cleaver",
			properties -> new SwordItem(SPIRAL_TIER,
					properties.attributes(SwordItem.createAttributes(SPIRAL_TIER, 4.0F, -2.4F))));
	public static final Supplier<Item> YOKO_RIFLE = ITEMS.registerItem("yoko_rifle", YokoRifleItem::new);

	// Armor
	public static final Supplier<Item> KAM_GLASSES = armor("kam_glasses", ModArmorMaterials.KAMINA,
			ArmorItem.Type.HELMET, ModArmorMaterials.SPIRAL_DURABILITY_FACTOR);
	public static final Supplier<Item> KAM_CHEST = armor("kam_chest", ModArmorMaterials.KAMINA,
			ArmorItem.Type.CHESTPLATE, ModArmorMaterials.SPIRAL_DURABILITY_FACTOR);
	public static final Supplier<Item> KAM_LEGS = armor("kam_legs", ModArmorMaterials.KAMINA,
			ArmorItem.Type.LEGGINGS, ModArmorMaterials.SPIRAL_DURABILITY_FACTOR);
	public static final Supplier<Item> KAM_BOOTS = armor("kam_boots", ModArmorMaterials.KAMINA,
			ArmorItem.Type.BOOTS, ModArmorMaterials.SPIRAL_DURABILITY_FACTOR);

	public static final Supplier<Item> DIGGER_GOGGLES = armor("digger_goggles", ModArmorMaterials.DIGGER,
			ArmorItem.Type.HELMET, ModArmorMaterials.DIGGER_DURABILITY_FACTOR);
	public static final Supplier<Item> DIGGER_CHEST = armor("digger_chest", ModArmorMaterials.DIGGER,
			ArmorItem.Type.CHESTPLATE, ModArmorMaterials.DIGGER_DURABILITY_FACTOR);
	public static final Supplier<Item> DIGGER_LEGS = armor("digger_legs", ModArmorMaterials.DIGGER,
			ArmorItem.Type.LEGGINGS, ModArmorMaterials.DIGGER_DURABILITY_FACTOR);
	public static final Supplier<Item> DIGGER_BOOTS = armor("digger_boots", ModArmorMaterials.DIGGER,
			ArmorItem.Type.BOOTS, ModArmorMaterials.DIGGER_DURABILITY_FACTOR);

	public static final Supplier<Item> SIMON_GLASSES = armor("simon_glasses", ModArmorMaterials.SIMON,
			ArmorItem.Type.HELMET, ModArmorMaterials.SPIRAL_DURABILITY_FACTOR);
	public static final Supplier<Item> SIMON_CHEST = armor("simon_chest", ModArmorMaterials.SIMON,
			ArmorItem.Type.CHESTPLATE, ModArmorMaterials.SPIRAL_DURABILITY_FACTOR);
	public static final Supplier<Item> SIMON_LEGS = armor("simon_legs", ModArmorMaterials.SIMON,
			ArmorItem.Type.LEGGINGS, ModArmorMaterials.SPIRAL_DURABILITY_FACTOR);
	public static final Supplier<Item> SIMON_BOOTS = armor("simon_boots", ModArmorMaterials.SIMON,
			ArmorItem.Type.BOOTS, ModArmorMaterials.SPIRAL_DURABILITY_FACTOR);

	// Block items
	public static final Supplier<? extends Item> SPIRAL_POWER_BLOCK = ITEMS.registerSimpleBlockItem("spiral_power_block", ModBlocks.SPIRAL_POWER_BLOCK);
	public static final Supplier<? extends Item> SPIRAL_FURNACE = ITEMS.registerSimpleBlockItem("spiral_furnace", ModBlocks.SPIRAL_FURNACE);

	private static Supplier<Item> armor(String name, net.minecraft.core.Holder<net.minecraft.world.item.ArmorMaterial> material,
			ArmorItem.Type type, int durabilityFactor)
	{
		return ITEMS.registerItem(name, properties -> new ArmorItem(material, type,
				properties.durability(type.getDurability(durabilityFactor))));
	}
}
