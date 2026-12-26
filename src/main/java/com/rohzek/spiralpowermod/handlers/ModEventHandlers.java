package com.rohzek.spiralpowermod.handlers;

import java.util.Random;

import com.rohzek.spiralpowermod.item.ModItems;
import com.rohzek.spiralpowermod.player.ManaData;
import com.rohzek.spiralpowermod.player.ModAttachments;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerDestroyItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

// Ports of CoreDrillHandler, FallEvent, RespawningEvent,
// ExtendedPlayerStatsHandler (sync on join) and SpiralDrillBreakHandler.
public class ModEventHandlers
{
	private final Random random = new Random();

	// Core Drill: breaking stone has a chance to drop your one soulbound Core
	// Drill, once per player, ever. The original rolled 1-500 and dropped on
	// {13, 169, 221, 343, 404} (5/500 = 1%), but with DEBUG hardcoded true it
	// dropped on any roll above 1 (499/500), i.e. basically the first stone.
	// The port uses the intended 1%. Flagged in the PR.
	@SubscribeEvent
	public void onBlockBreak(BlockEvent.BreakEvent event)
	{
		Player player = event.getPlayer();
		if (player.level().isClientSide || player.isCreative())
		{
			return;
		}
		if (!event.getState().is(Blocks.STONE))
		{
			return;
		}
		ManaData props = ModAttachments.get(player);
		if (props.getCoreDrillFound())
		{
			return;
		}
		int check = random.nextInt(500) + 1;
		if (check == 13 || check == 169 || check == 221 || check == 343 || check == 404)
		{
			// Sorry we're heartless. Coredrills are "soulbound" so generating one blocks generation..
			// Hope it doesn't fall in lava or someone else steals it...
			props.setCoreDrillFound(true);
			ItemStack coreDrill = new ItemStack(ModItems.CORE_DRILL.get());
			if (!player.getInventory().add(coreDrill))
			{
				player.drop(coreDrill, false);
			}
			if (player instanceof ServerPlayer serverPlayer)
			{
				ModAttachments.sync(serverPlayer);
			}
		}
	}

	// FallEvent: mana pads fall damage. If the damage is more than 3 and the
	// player has mana, mana absorbs everything past the first 3, so most
	// falls end at half a heart... wait, 3 damage is a heart and a half.
	// The original hooked LivingHurtEvent without checking the damage source,
	// so it absorbed ALL damage types over 3, not just falls. The port checks
	// for fall damage like the class name and comments intended. Flagged.
	@SubscribeEvent
	public void onLivingDamage(LivingDamageEvent.Pre event)
	{
		if (!(event.getEntity() instanceof ServerPlayer player))
		{
			return;
		}
		if (!event.getSource().is(DamageTypeTags.IS_FALL))
		{
			return;
		}
		ManaData props = ModAttachments.get(player);
		float amount = event.getNewDamage();
		if (amount > 3.0F && props.getCurrentMana() > 0)
		{
			float reduceBy = Math.min(props.getCurrentMana(), amount - 3.0F);
			event.setNewDamage(amount - reduceBy);
			props.consumeMana((int) reduceBy);
			ModAttachments.sync(player);
		}
	}

	// RespawningEvent: when you die only keep max mana and the coredrill flag,
	// current mana resets to the starting 50. Dimension change keeps all.
	// The attachment is copyOnDeath, so only the death reset needs doing here.
	@SubscribeEvent
	public void onPlayerClone(PlayerEvent.Clone event)
	{
		if (event.isWasDeath())
		{
			ManaData props = ModAttachments.get(event.getEntity());
			props.setCurrentMana(Math.min(ManaData.STARTING_MANA, props.getMaxMana()));
		}
	}

	@SubscribeEvent
	public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event)
	{
		if (event.getEntity() instanceof ServerPlayer player)
		{
			ModAttachments.sync(player);
		}
	}

	@SubscribeEvent
	public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event)
	{
		if (event.getEntity() instanceof ServerPlayer player)
		{
			ModAttachments.sync(player);
		}
	}

	@SubscribeEvent
	public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event)
	{
		if (event.getEntity() instanceof ServerPlayer player)
		{
			ModAttachments.sync(player);
		}
	}

	// When the Spiral Drill breaks, return a Broken Spiral Drill.
	@SubscribeEvent
	public void onItemDestroy(PlayerDestroyItemEvent event)
	{
		if (event.getOriginal().is(ModItems.SPIRAL_DRILL.get()))
		{
			ItemStack broken = new ItemStack(ModItems.BROKEN_DRILL.get());
			if (!event.getEntity().getInventory().add(broken))
			{
				event.getEntity().drop(broken, false);
			}
		}
	}
}
