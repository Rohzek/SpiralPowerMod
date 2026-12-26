package com.rohzek.spiralpowermod.item;

import java.util.List;

import com.rohzek.spiralpowermod.player.ManaData;
import com.rohzek.spiralpowermod.player.ModAttachments;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class SpiralDropletItem extends Item
{
	// mana to give back when consumed.
	private static final int MANA_TO_RETURN = 5;

	public SpiralDropletItem(Properties properties)
	{
		super(properties);
	}

	// When player right clicks with item
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
	{
		ItemStack stack = player.getItemInHand(hand);
		ManaData props = ModAttachments.get(player);

		// If mana isn't full
		if (props.getCurrentMana() < props.getMaxMana())
		{
			if (!level.isClientSide && player instanceof ServerPlayer serverPlayer)
			{
				// add mana
				props.addCurrentMana(MANA_TO_RETURN);

				// syncs manas upon gain
				ModAttachments.sync(serverPlayer);

				// consume an item from stack
				if (!player.getAbilities().instabuild)
				{
					stack.shrink(1);
				}
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
		}
		return InteractionResultHolder.pass(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag)
	{
		tooltip.add(Component.empty());
		tooltip.add(Component.translatable("item.spiralpowermod.spiral_droplet.lore").withStyle(ChatFormatting.GOLD));
	}
}
