package com.rohzek.spiralpowermod.client;

import com.rohzek.spiralpowermod.block.ModBlocks;
import com.rohzek.spiralpowermod.entity.ModEntities;
import com.rohzek.spiralpowermod.item.ModItems;
import com.rohzek.spiralpowermod.item.YokoRifleItem;
import com.rohzek.spiralpowermod.lib.RefStrings;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

// Everything the old ClientProxy registered, plus menu screen and rifle mode
// model property. The bullet renders as its item sprite (ThrownItemRenderer);
// the original custom Techne model + bulletProjectile.png are kept in the
// repo assets but not used by the renderer.
public class ClientSetup
{
	public static void register(IEventBus modEventBus)
	{
		modEventBus.addListener(ClientSetup::onClientSetup);
		modEventBus.addListener(ClientSetup::onRegisterRenderers);
		modEventBus.addListener(ClientSetup::onRegisterMenuScreens);
		modEventBus.addListener(ClientSetup::onRegisterGuiLayers);
	}

	private static void onClientSetup(FMLClientSetupEvent event)
	{
		event.enqueueWork(() -> ItemProperties.register(ModItems.YOKO_RIFLE.get(), RefStrings.rl("mode"),
				(stack, level, entity, seed) -> YokoRifleItem.getMode(stack)));
	}

	private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event)
	{
		event.registerEntityRenderer(ModEntities.BULLET.get(), ThrownItemRenderer::new);
	}

	private static void onRegisterMenuScreens(RegisterMenuScreensEvent event)
	{
		event.register(ModBlocks.SPIRAL_FURNACE_MENU.get(), SpiralFurnaceScreen::new);
	}

	private static void onRegisterGuiLayers(RegisterGuiLayersEvent event)
	{
		event.registerAboveAll(RefStrings.rl("mana_bar"), ManaBarOverlay.INSTANCE);
	}
}
