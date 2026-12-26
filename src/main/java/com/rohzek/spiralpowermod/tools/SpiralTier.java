package com.rohzek.spiralpowermod.tools;

import java.util.function.Supplier;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

// Tool materials from the original SPTools:
//   spiralPowerMat = harvest level 4, 3000 uses, efficiency 10, damage 4.5, enchantability 10
//   spiralDrillMat = harvest level 4, 5004 uses, efficiency 10, damage 4.5, enchantability 10
// The drill material was 1 use while RefStrings.DEBUG was true (and DEBUG was
// hardcoded true), so the shipped drill broke after a single use and returned
// a Broken Spiral Drill. The port uses the intended 5004.
// Harvest level 4 has no modern equivalent; the incorrect-blocks tag is empty,
// so these tools get drops from everything, like level 4 did.
public class SpiralTier implements Tier
{
	private final int uses;
	private final float speed;
	private final float attackDamageBonus;
	private final int enchantmentValue;
	private final TagKey<Block> incorrectBlocksForDrops;
	private final Supplier<Ingredient> repairIngredient;

	public SpiralTier(int uses, float speed, float attackDamageBonus, int enchantmentValue,
			TagKey<Block> incorrectBlocksForDrops, Supplier<Ingredient> repairIngredient)
	{
		this.uses = uses;
		this.speed = speed;
		this.attackDamageBonus = attackDamageBonus;
		this.enchantmentValue = enchantmentValue;
		this.incorrectBlocksForDrops = incorrectBlocksForDrops;
		this.repairIngredient = repairIngredient;
	}

	@Override
	public int getUses()
	{
		return uses;
	}

	@Override
	public float getSpeed()
	{
		return speed;
	}

	@Override
	public float getAttackDamageBonus()
	{
		return attackDamageBonus;
	}

	@Override
	public TagKey<Block> getIncorrectBlocksForDrops()
	{
		return incorrectBlocksForDrops;
	}

	@Override
	public int getEnchantmentValue()
	{
		return enchantmentValue;
	}

	@Override
	public Ingredient getRepairIngredient()
	{
		return repairIngredient.get();
	}
}
