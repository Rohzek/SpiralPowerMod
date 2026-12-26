package com.rohzek.spiralpowermod.armor;

import java.util.EnumMap;
import java.util.List;

import com.rohzek.spiralpowermod.item.ModItems;
import com.rohzek.spiralpowermod.lib.RefStrings;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredRegister;

// Original SPArmors materials:
//   spiralPowerArmorMat = durability factor 40, armor {3, 8, 6, 3}, enchantability 10 (Kamina + Simon)
//   diggerArmorMat      = durability factor 20, armor {3, 8, 6, 3}, enchantability 10 (Digger)
// Durability factor is applied per item in ModItems. Kamina and Simon get
// separate materials only so they can wear different layer textures; their
// stats are identical, like the original shared material.
// The original had no repair material; spiral sets repair with Spiral Power
// Condensed Chunks and Digger with leather. Flagged in the PR.
public class ModArmorMaterials
{
	public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
			DeferredRegister.create(BuiltInRegistries.ARMOR_MATERIAL, RefStrings.MODID);

	public static final int SPIRAL_DURABILITY_FACTOR = 40;
	public static final int DIGGER_DURABILITY_FACTOR = 20;

	private static EnumMap<ArmorItem.Type, Integer> defense()
	{
		return Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
			map.put(ArmorItem.Type.HELMET, 3);
			map.put(ArmorItem.Type.CHESTPLATE, 8);
			map.put(ArmorItem.Type.LEGGINGS, 6);
			map.put(ArmorItem.Type.BOOTS, 3);
			map.put(ArmorItem.Type.BODY, 8);
		});
	}

	public static final Holder<ArmorMaterial> KAMINA = ARMOR_MATERIALS.register("kamina", () -> new ArmorMaterial(
			defense(), 10, SoundEvents.ARMOR_EQUIP_GENERIC,
			() -> Ingredient.of(ModItems.SPIRAL_POWER_CHUNK.get()),
			List.of(new ArmorMaterial.Layer(RefStrings.rl("kamina"))), 0.0F, 0.0F));

	public static final Holder<ArmorMaterial> SIMON = ARMOR_MATERIALS.register("simon", () -> new ArmorMaterial(
			defense(), 10, SoundEvents.ARMOR_EQUIP_GENERIC,
			() -> Ingredient.of(ModItems.SPIRAL_POWER_CHUNK.get()),
			List.of(new ArmorMaterial.Layer(RefStrings.rl("simon"))), 0.0F, 0.0F));

	public static final Holder<ArmorMaterial> DIGGER = ARMOR_MATERIALS.register("digger", () -> new ArmorMaterial(
			defense(), 10, SoundEvents.ARMOR_EQUIP_GENERIC,
			() -> Ingredient.of(Items.LEATHER),
			List.of(new ArmorMaterial.Layer(RefStrings.rl("digger"))), 0.0F, 0.0F));
}
