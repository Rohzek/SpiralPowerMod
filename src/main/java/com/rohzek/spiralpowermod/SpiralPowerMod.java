package com.rohzek.spiralpowermod;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.rohzek.spiralpowermod.armor.ModArmorMaterials;
import com.rohzek.spiralpowermod.block.ModBlocks;
import com.rohzek.spiralpowermod.client.ClientMana;
import com.rohzek.spiralpowermod.client.ClientSetup;
import com.rohzek.spiralpowermod.creativetabs.ModCreativeTabs;
import com.rohzek.spiralpowermod.entity.ModEntities;
import com.rohzek.spiralpowermod.handlers.ModEventHandlers;
import com.rohzek.spiralpowermod.item.ModItems;
import com.rohzek.spiralpowermod.item.ModSounds;
import com.rohzek.spiralpowermod.lib.RefStrings;
import com.rohzek.spiralpowermod.network.ManaSyncPayload;
import com.rohzek.spiralpowermod.player.ModAttachments;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

// Spiral Power Mod, ported from the original 2015 Forge (1.7.10 era) mod to
// NeoForge 1.21.1. See README.md for what was kept, dropped, and changed.
@Mod(RefStrings.MODID)
public class SpiralPowerMod
{
	public static final Logger LOGGER = LogUtils.getLogger();

	public SpiralPowerMod(IEventBus modEventBus, ModContainer modContainer)
	{
		ModBlocks.BLOCKS.register(modEventBus);
		ModBlocks.BLOCK_ENTITY_TYPES.register(modEventBus);
		ModBlocks.MENU_TYPES.register(modEventBus);
		ModArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
		ModItems.ITEMS.register(modEventBus);
		ModItems.DATA_COMPONENTS.register(modEventBus);
		ModEntities.ENTITY_TYPES.register(modEventBus);
		ModSounds.SOUND_EVENTS.register(modEventBus);
		ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
		ModAttachments.ATTACHMENT_TYPES.register(modEventBus);

		modEventBus.addListener(this::registerPayloads);
		modEventBus.addListener(this::registerCapabilities);

		NeoForge.EVENT_BUS.register(new ModEventHandlers());

		if (FMLEnvironment.dist == Dist.CLIENT)
		{
			ClientSetup.register(modEventBus);
		}
	}

	private void registerPayloads(RegisterPayloadHandlersEvent event)
	{
		PayloadRegistrar registrar = event.registrar("1");
		registrar.playToClient(ManaSyncPayload.TYPE, ManaSyncPayload.STREAM_CODEC,
				(payload, context) -> ClientMana.set(payload.currentMana(), payload.maxMana()));
	}

	private void registerCapabilities(RegisterCapabilitiesEvent event)
	{
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlocks.SPIRAL_FURNACE_BE.get(),
				(furnace, side) -> new SidedInvWrapper(furnace, side));
	}
}
