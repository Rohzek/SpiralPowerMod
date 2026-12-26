package com.rohzek.spiralpowermod.creativetabs;

import com.rohzek.spiralpowermod.item.ModItems;
import com.rohzek.spiralpowermod.lib.RefStrings;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

// The original four tabs, with the original names and icons:
// items (Core Drill), blocks (Condensed Block), tools (Kamina's Nodachi),
// armor (Kamina's Glasses). Iron Nugget was in vanilla misc originally; it
// lives in the items tab now so everything is findable in one place.
public class ModCreativeTabs
{
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
			DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, RefStrings.MODID);

	public static final Supplier<CreativeModeTab> ITEMS_TAB = CREATIVE_MODE_TABS.register("items", () ->
			CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.spiralpowermod.items"))
					.icon(() -> new ItemStack(ModItems.CORE_DRILL.get()))
					.displayItems((params, output) -> {
						output.accept(ModItems.CORE_DRILL.get());
						output.accept(ModItems.BROKEN_DRILL.get());
						output.accept(ModItems.SPIRAL_DROPLET.get());
						output.accept(ModItems.SPIRAL_POWER_CHUNK.get());
						output.accept(ModItems.IRON_NUGGET.get());
						output.accept(ModItems.YOKO_BULLET.get());
						output.accept(ModItems.SPENT_CASING.get());
						output.accept(ModItems.BULLET_TIP.get());
						output.accept(ModItems.BULLET_PRIMER.get());
						output.accept(ModItems.BOX_OF_SHELLS.get());
						output.accept(ModItems.BOX_OF_TIPS.get());
						output.accept(ModItems.BOX_OF_PRIMERS.get());
						output.accept(ModItems.BOX_OF_EMPTY.get());
					})
					.build());

	public static final Supplier<CreativeModeTab> BLOCKS_TAB = CREATIVE_MODE_TABS.register("blocks", () ->
			CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.spiralpowermod.blocks"))
					.icon(() -> new ItemStack(ModItems.SPIRAL_POWER_BLOCK.get()))
					.displayItems((params, output) -> {
						output.accept(ModItems.SPIRAL_POWER_BLOCK.get());
						output.accept(ModItems.SPIRAL_FURNACE.get());
					})
					.build());

	public static final Supplier<CreativeModeTab> TOOLS_TAB = CREATIVE_MODE_TABS.register("tools", () ->
			CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.spiralpowermod.tools"))
					.icon(() -> new ItemStack(ModItems.KAM_KATANA.get()))
					.displayItems((params, output) -> {
						output.accept(ModItems.SPIRAL_DRILL.get());
						output.accept(ModItems.KAM_KATANA.get());
						output.accept(ModItems.SIMON_KATANA.get());
						output.accept(ModItems.VIRAL_CLEAVER.get());
						output.accept(ModItems.YOKO_RIFLE.get());
					})
					.build());

	public static final Supplier<CreativeModeTab> ARMOR_TAB = CREATIVE_MODE_TABS.register("armor", () ->
			CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.spiralpowermod.armor"))
					.icon(() -> new ItemStack(ModItems.KAM_GLASSES.get()))
					.displayItems((params, output) -> {
						output.accept(ModItems.KAM_GLASSES.get());
						output.accept(ModItems.KAM_CHEST.get());
						output.accept(ModItems.KAM_LEGS.get());
						output.accept(ModItems.KAM_BOOTS.get());
						output.accept(ModItems.DIGGER_GOGGLES.get());
						output.accept(ModItems.DIGGER_CHEST.get());
						output.accept(ModItems.DIGGER_LEGS.get());
						output.accept(ModItems.DIGGER_BOOTS.get());
						output.accept(ModItems.SIMON_GLASSES.get());
						output.accept(ModItems.SIMON_CHEST.get());
						output.accept(ModItems.SIMON_LEGS.get());
						output.accept(ModItems.SIMON_BOOTS.get());
					})
					.build());
}
