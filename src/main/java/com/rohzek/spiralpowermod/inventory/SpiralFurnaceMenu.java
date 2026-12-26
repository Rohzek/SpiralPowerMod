package com.rohzek.spiralpowermod.inventory;

import com.rohzek.spiralpowermod.block.ModBlocks;
import com.rohzek.spiralpowermod.block.entity.SpiralFurnaceBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

// Slot layout matches the original ContainerSpiralFurnace / furnace.png:
// input (54, 35), fuel (8, 61), output (116, 35), player inventory below.
public class SpiralFurnaceMenu extends AbstractContainerMenu
{
	private final Container container;
	private final ContainerData data;
	private final ContainerLevelAccess access;

	public SpiralFurnaceMenu(int containerId, Inventory playerInventory, FriendlyByteBuf buf)
	{
		this(containerId, playerInventory, getBlockEntity(playerInventory, buf.readBlockPos()),
				new SimpleContainerData(4));
	}

	public SpiralFurnaceMenu(int containerId, Inventory playerInventory, Container container, ContainerData data)
	{
		super(ModBlocks.SPIRAL_FURNACE_MENU.get(), containerId);
		checkContainerSize(container, 3);
		checkContainerDataCount(data, 4);
		this.container = container;
		this.data = data;
		this.access = container instanceof SpiralFurnaceBlockEntity furnace
				? ContainerLevelAccess.create(furnace.getLevel(), furnace.getBlockPos())
				: ContainerLevelAccess.NULL;

		this.addSlot(new Slot(container, SpiralFurnaceBlockEntity.SLOT_INPUT, 54, 35));
		this.addSlot(new Slot(container, SpiralFurnaceBlockEntity.SLOT_FUEL, 8, 61)
		{
			@Override
			public boolean mayPlace(ItemStack stack)
			{
				return SpiralFurnaceBlockEntity.isItemFuel(stack);
			}
		});
		this.addSlot(new Slot(container, SpiralFurnaceBlockEntity.SLOT_OUTPUT, 116, 35)
		{
			@Override
			public boolean mayPlace(ItemStack stack)
			{
				return false;
			}
		});

		for (int row = 0; row < 3; row++)
		{
			for (int col = 0; col < 9; col++)
			{
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}
		for (int col = 0; col < 9; col++)
		{
			this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
		}

		this.addDataSlots(data);
	}

	private static Container getBlockEntity(Inventory playerInventory, BlockPos pos)
	{
		if (playerInventory.player.level().getBlockEntity(pos) instanceof SpiralFurnaceBlockEntity furnace)
		{
			return furnace;
		}
		return new SimpleContainer(3);
	}

	public boolean isBurning()
	{
		return data.get(0) > 0;
	}

	// Flame height in pixels, original scale was 15.
	public int getBurnTimeRemainingScaled(int scale)
	{
		int burnDuration = data.get(1);
		if (burnDuration == 0)
		{
			burnDuration = SpiralFurnaceBlockEntity.COOK_TIME;
		}
		return data.get(0) * scale / burnDuration;
	}

	// Progress arrow width in pixels, original scale was 18.
	public int getCookProgressScaled(int scale)
	{
		int cookTime = data.get(3);
		return cookTime != 0 ? data.get(2) * scale / cookTime : 0;
	}

	@Override
	public boolean stillValid(Player player)
	{
		return stillValid(access, player, ModBlocks.SPIRAL_FURNACE.get());
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index)
	{
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem())
		{
			ItemStack stack = slot.getItem();
			result = stack.copy();
			if (index == SpiralFurnaceBlockEntity.SLOT_OUTPUT)
			{
				if (!this.moveItemStackTo(stack, 3, 39, true))
				{
					return ItemStack.EMPTY;
				}
				slot.onQuickCraft(stack, result);
			}
			else if (index != SpiralFurnaceBlockEntity.SLOT_INPUT && index != SpiralFurnaceBlockEntity.SLOT_FUEL)
			{
				if (SpiralFurnaceBlockEntity.isItemFuel(stack))
				{
					if (!this.moveItemStackTo(stack, SpiralFurnaceBlockEntity.SLOT_FUEL,
							SpiralFurnaceBlockEntity.SLOT_FUEL + 1, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (!this.moveItemStackTo(stack, SpiralFurnaceBlockEntity.SLOT_INPUT,
						SpiralFurnaceBlockEntity.SLOT_INPUT + 1, false))
				{
					if (index < 30)
					{
						if (!this.moveItemStackTo(stack, 30, 39, false))
						{
							return ItemStack.EMPTY;
						}
					}
					else if (!this.moveItemStackTo(stack, 3, 30, false))
					{
						return ItemStack.EMPTY;
					}
				}
			}
			else if (!this.moveItemStackTo(stack, 3, 39, false))
			{
				return ItemStack.EMPTY;
			}

			if (stack.isEmpty())
			{
				slot.setByPlayer(ItemStack.EMPTY);
			}
			else
			{
				slot.setChanged();
			}

			if (stack.getCount() == result.getCount())
			{
				return ItemStack.EMPTY;
			}

			slot.onTake(player, stack);
		}
		return result;
	}
}
