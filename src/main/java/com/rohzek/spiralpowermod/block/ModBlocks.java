package com.rohzek.spiralpowermod.block;

import com.rohzek.spiralpowermod.block.entity.SpiralFurnaceBlockEntity;
import com.rohzek.spiralpowermod.inventory.SpiralFurnaceMenu;
import com.rohzek.spiralpowermod.lib.RefStrings;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

// Original SPBlocks registered spiralPowerBlock, spiralFurnace and
// spiralFurnaceActive. spiralSmelter / spiralSmelterActive were declared but
// never initialized or registered, so there is no smelter in the port either.
public class ModBlocks
{
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RefStrings.MODID);
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
			DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, RefStrings.MODID);
	public static final DeferredRegister<MenuType<?>> MENU_TYPES =
			DeferredRegister.create(BuiltInRegistries.MENU, RefStrings.MODID);

	public static final Supplier<Block> SPIRAL_POWER_BLOCK = BLOCKS.registerBlock("spiral_power_block",
			SpiralPowerBlock::new, SpiralPowerBlock.createProperties());
	public static final Supplier<Block> SPIRAL_FURNACE = BLOCKS.registerBlock("spiral_furnace",
			SpiralFurnaceBlock::new, SpiralFurnaceBlock.createProperties());

	public static final Supplier<BlockEntityType<SpiralFurnaceBlockEntity>> SPIRAL_FURNACE_BE =
			BLOCK_ENTITY_TYPES.register("spiral_furnace",
					() -> BlockEntityType.Builder.of(SpiralFurnaceBlockEntity::new, SPIRAL_FURNACE.get()).build(null));

	public static final Supplier<MenuType<SpiralFurnaceMenu>> SPIRAL_FURNACE_MENU =
			MENU_TYPES.register("spiral_furnace", () -> IMenuTypeExtension.create(SpiralFurnaceMenu::new));
}
