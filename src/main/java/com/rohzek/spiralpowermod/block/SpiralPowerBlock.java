package com.rohzek.spiralpowermod.block;

import com.rohzek.spiralpowermod.item.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

// Condensed Block of Spiral Power. Original SpiralBlock: hardness 10,
// resistance 20, light level 0.3, harvest level 4, drops 4-8 Raw Spiral Power
// (loot table), and only a Spiral Drill can mine it at all.
public class SpiralPowerBlock extends Block
{
	public SpiralPowerBlock(Properties properties)
	{
		super(properties);
	}

	public static BlockBehaviour.Properties createProperties()
	{
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_GREEN)
				.strength(10.0F, 20.0F)
				.lightLevel(state -> 4)
				.sound(SoundType.STONE)
				.requiresCorrectToolForDrops();
	}

	// This makes it so that only a Spiral Drill can break this block.
	@Override
	public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
	{
		if (player.getMainHandItem().is(ModItems.SPIRAL_DRILL.get()))
		{
			return super.getDestroyProgress(state, player, level, pos);
		}
		return 0.0F;
	}
}
