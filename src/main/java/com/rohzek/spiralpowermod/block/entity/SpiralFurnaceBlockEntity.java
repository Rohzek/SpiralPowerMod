package com.rohzek.spiralpowermod.block.entity;

import com.rohzek.spiralpowermod.block.ModBlocks;
import com.rohzek.spiralpowermod.block.SpiralFurnaceBlock;
import com.rohzek.spiralpowermod.inventory.SpiralFurnaceMenu;
import com.rohzek.spiralpowermod.item.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.Optional;

// Port of TileEntitySpiralFurnace: 3 slots (input, fuel, output), 200 tick
// cook time, custom fuel values (Spiral Power Chunk 150, Condensed Block 300,
// otherwise vanilla fuel values). The original recipe list only had two
// recipes and vanilla smelting did not work in it; the port uses the vanilla
// smelting recipe type, so the two original recipes (as JSON) plus every
// vanilla smelting recipe work. Flagged in the PR.
public class SpiralFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer
{
	public static final int SLOT_INPUT = 0;
	public static final int SLOT_FUEL = 1;
	public static final int SLOT_OUTPUT = 2;
	public static final int COOK_TIME = 200;

	private static final int[] SLOTS_TOP = new int[]{SLOT_INPUT};
	private static final int[] SLOTS_BOTTOM = new int[]{SLOT_OUTPUT, SLOT_FUEL};
	private static final int[] SLOTS_SIDES = new int[]{SLOT_FUEL};

	private NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);

	private int burnTime;
	private int burnDuration;
	private int cookProgress;

	protected final ContainerData dataAccess = new ContainerData()
	{
		@Override
		public int get(int index)
		{
			return switch (index)
			{
				case 0 -> burnTime;
				case 1 -> burnDuration;
				case 2 -> cookProgress;
				case 3 -> COOK_TIME;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value)
		{
			switch (index)
			{
				case 0 -> burnTime = value;
				case 1 -> burnDuration = value;
				case 2 -> cookProgress = value;
				default -> { }
			}
		}

		@Override
		public int getCount()
		{
			return 4;
		}
	};

	public SpiralFurnaceBlockEntity(BlockPos pos, BlockState state)
	{
		super(ModBlocks.SPIRAL_FURNACE_BE.get(), pos, state);
	}

	@Override
	protected Component getDefaultName()
	{
		return Component.translatable("container.spiralpowermod.spiral_furnace");
	}

	@Override
	protected NonNullList<ItemStack> getItems()
	{
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items)
	{
		this.items = items;
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory)
	{
		return new SpiralFurnaceMenu(containerId, inventory, this, this.dataAccess);
	}

	@Override
	public int getContainerSize()
	{
		return items.size();
	}

	// Here you can choose what to burn and how long! Maybe where custom fuel goes for "machinery"?
	public static int getItemBurnTime(ItemStack stack)
	{
		if (stack.isEmpty())
		{
			return 0;
		}
		// Temp fuels... Later we don't want fuel at all.
		if (stack.is(ModBlocks.SPIRAL_POWER_BLOCK.get().asItem()))
		{
			return 300;
		}
		if (stack.is(ModItems.SPIRAL_POWER_CHUNK.get()))
		{
			return 150;
		}
		return stack.getBurnTime(RecipeType.SMELTING);
	}

	public static boolean isItemFuel(ItemStack stack)
	{
		return getItemBurnTime(stack) > 0;
	}

	private Optional<RecipeHolder<SmeltingRecipe>> getRecipe(Level level)
	{
		if (items.get(SLOT_INPUT).isEmpty())
		{
			return Optional.empty();
		}
		return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING,
				new SingleRecipeInput(items.get(SLOT_INPUT)), level);
	}

	private boolean canSmelt(Level level, @Nullable RecipeHolder<SmeltingRecipe> recipe)
	{
		if (recipe == null || items.get(SLOT_INPUT).isEmpty())
		{
			return false;
		}
		ItemStack result = recipe.value().getResultItem(level.registryAccess());
		if (result.isEmpty())
		{
			return false;
		}
		ItemStack output = items.get(SLOT_OUTPUT);
		if (output.isEmpty())
		{
			return true;
		}
		if (!ItemStack.isSameItemSameComponents(output, result))
		{
			return false;
		}
		return output.getCount() + result.getCount() <= output.getMaxStackSize();
	}

	private void smelt(Level level, RecipeHolder<SmeltingRecipe> recipe)
	{
		ItemStack result = recipe.value().assemble(
				new SingleRecipeInput(items.get(SLOT_INPUT)), level.registryAccess());
		ItemStack output = items.get(SLOT_OUTPUT);
		if (output.isEmpty())
		{
			items.set(SLOT_OUTPUT, result.copy());
		}
		else
		{
			output.grow(result.getCount());
		}
		items.get(SLOT_INPUT).shrink(1);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, SpiralFurnaceBlockEntity furnace)
	{
		boolean wasBurning = furnace.burnTime > 0;
		boolean changed = false;

		if (furnace.burnTime > 0)
		{
			furnace.burnTime--;
		}

		Optional<RecipeHolder<SmeltingRecipe>> recipe = furnace.getRecipe(level);
		boolean canSmelt = furnace.canSmelt(level, recipe.orElse(null));

		if (furnace.burnTime == 0 && canSmelt)
		{
			ItemStack fuel = furnace.items.get(SLOT_FUEL);
			furnace.burnDuration = furnace.burnTime = getItemBurnTime(fuel);
			if (furnace.burnTime > 0)
			{
				changed = true;
				if (!fuel.isEmpty())
				{
					ItemStack remainder = fuel.getCraftingRemainingItem();
					fuel.shrink(1);
					if (fuel.isEmpty())
					{
						furnace.items.set(SLOT_FUEL, remainder);
					}
				}
			}
		}

		if (furnace.burnTime > 0 && canSmelt)
		{
			furnace.cookProgress++;
			if (furnace.cookProgress >= COOK_TIME)
			{
				furnace.cookProgress = 0;
				furnace.smelt(level, recipe.get());
				changed = true;
			}
		}
		else
		{
			furnace.cookProgress = 0;
		}

		if (wasBurning != furnace.burnTime > 0)
		{
			changed = true;
			level.setBlock(pos, state.setValue(SpiralFurnaceBlock.LIT, furnace.burnTime > 0), 3);
		}

		if (changed)
		{
			furnace.setChanged();
		}
	}

	@Override
	public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
	{
		super.loadAdditional(tag, registries);
		this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(tag, this.items, registries);
		this.burnTime = tag.getInt("burn_time");
		this.burnDuration = tag.getInt("burn_duration");
		this.cookProgress = tag.getInt("cook_progress");
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
	{
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, this.items, registries);
		tag.putInt("burn_time", burnTime);
		tag.putInt("burn_duration", burnDuration);
		tag.putInt("cook_progress", cookProgress);
	}

	@Override
	public int[] getSlotsForFace(Direction side)
	{
		return side == Direction.DOWN ? SLOTS_BOTTOM : side == Direction.UP ? SLOTS_TOP : SLOTS_SIDES;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction side)
	{
		return canPlaceItem(index, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction side)
	{
		return side != Direction.DOWN || index != SLOT_FUEL || stack.is(net.minecraft.world.item.Items.BUCKET);
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack)
	{
		if (index == SLOT_OUTPUT)
		{
			return false;
		}
		if (index == SLOT_FUEL)
		{
			return isItemFuel(stack);
		}
		return true;
	}
}
