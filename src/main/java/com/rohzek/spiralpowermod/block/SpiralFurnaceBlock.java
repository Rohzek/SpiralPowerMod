package com.rohzek.spiralpowermod.block;

import com.mojang.serialization.MapCodec;
import com.rohzek.spiralpowermod.block.entity.SpiralFurnaceBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

// Spiral Furnace. Original: two blocks (spiralFurnace + spiralFurnaceActive,
// the active one glowing at light level 1.0) swapped back and forth while
// burning. The port is one block with a lit blockstate property, like the
// vanilla furnace. Hardness 5, resistance 17.5, as before.
public class SpiralFurnaceBlock extends BaseEntityBlock
{
	public static final MapCodec<SpiralFurnaceBlock> CODEC = simpleCodec(SpiralFurnaceBlock::new);
	public static final BooleanProperty LIT = BlockStateProperties.LIT;

	public SpiralFurnaceBlock(Properties properties)
	{
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
				.setValue(LIT, false));
	}

	public static BlockBehaviour.Properties properties()
	{
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.STONE)
				.strength(5.0F, 17.5F)
				.lightLevel(state -> state.getValue(LIT) ? 15 : 0)
				.sound(SoundType.STONE)
				.requiresCorrectToolForDrops();
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec()
	{
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
	{
		builder.add(HorizontalDirectionalBlock.FACING, LIT);
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context)
	{
		return this.defaultBlockState()
				.setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
	{
		if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)
				&& level.getBlockEntity(pos) instanceof SpiralFurnaceBlockEntity furnace)
		{
			furnace.setCustomName(stack.getHoverName());
		}
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit)
	{
		if (!level.isClientSide && player instanceof ServerPlayer serverPlayer
				&& level.getBlockEntity(pos) instanceof SpiralFurnaceBlockEntity furnace)
		{
			serverPlayer.openMenu(furnace, buf -> buf.writeBlockPos(pos));
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	public RenderShape getRenderShape(BlockState state)
	{
		return RenderShape.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
	{
		return new SpiralFurnaceBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
	{
		return level.isClientSide ? null
				: createTickerHelper(type, ModBlocks.SPIRAL_FURNACE_BE.get(), SpiralFurnaceBlockEntity::serverTick);
	}

	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston)
	{
		if (!state.is(newState.getBlock()))
		{
			if (level.getBlockEntity(pos) instanceof SpiralFurnaceBlockEntity furnace)
			{
				net.minecraft.world.Containers.dropContents(level, pos, furnace);
			}
			super.onRemove(state, level, pos, newState, movedByPiston);
		}
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state)
	{
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos)
	{
		return net.minecraft.world.inventory.AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
	}
}
