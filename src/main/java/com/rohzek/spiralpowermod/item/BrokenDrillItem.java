package com.rohzek.spiralpowermod.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

// What you get back when a Spiral Drill breaks.
public class BrokenDrillItem extends Item
{
	public BrokenDrillItem(Properties properties)
	{
		// only allow a stack of one.
		super(properties.stacksTo(1));
	}

	@Override
	public boolean isFoil(ItemStack stack)
	{
		// displays glow effect
		return true;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag)
	{
		tooltip.add(Component.empty());
		tooltip.add(Component.translatable("item.spiralpowermod.broken_drill.lore1").withStyle(ChatFormatting.GOLD));
		tooltip.add(Component.translatable("item.spiralpowermod.broken_drill.lore2").withStyle(ChatFormatting.GOLD));
	}
}
