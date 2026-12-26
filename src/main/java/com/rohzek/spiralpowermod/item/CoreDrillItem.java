package com.rohzek.spiralpowermod.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

// Class for most important part of the entire mod.
public class CoreDrillItem extends Item
{
	public CoreDrillItem(Properties properties)
	{
		// only allow a stack of one... just a formality.. player should never have more than one anyway.
		super(properties.stacksTo(1));
	}

	@Override
	public boolean isFoil(ItemStack stack)
	{
		// displays glow effect
		return true;
	}

	// When used in a crafting recipe, return the coredrill back
	@Override
	public boolean hasCraftingRemainingItem()
	{
		return true;
	}

	@Override
	public ItemStack getCraftingRemainingItem(ItemStack stack)
	{
		return new ItemStack(this);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag)
	{
		// "flavor text" or "lore text" whatever you want to call it.
		tooltip.add(Component.empty());
		tooltip.add(Component.translatable("item.spiralpowermod.core_drill.lore1").withStyle(ChatFormatting.GOLD));
		tooltip.add(Component.translatable("item.spiralpowermod.core_drill.lore2").withStyle(ChatFormatting.GOLD));
		tooltip.add(Component.translatable("item.spiralpowermod.core_drill.lore3").withStyle(ChatFormatting.GOLD));
		tooltip.add(Component.translatable("item.spiralpowermod.core_drill.lore4").withStyle(ChatFormatting.GOLD));
		tooltip.add(Component.empty());
		tooltip.add(Component.translatable("item.spiralpowermod.core_drill.warning1").withStyle(ChatFormatting.RED));
		tooltip.add(Component.translatable("item.spiralpowermod.core_drill.warning2").withStyle(ChatFormatting.RED));
		tooltip.add(Component.translatable("item.spiralpowermod.core_drill.warning3").withStyle(ChatFormatting.RED));
	}
}
