package com.rohzek.spiralpowermod.client;

import com.rohzek.spiralpowermod.inventory.SpiralFurnaceMenu;
import com.rohzek.spiralpowermod.lib.RefStrings;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

// Handles the GUI for our Furnace. Texture is the original furnace.png
// downscaled from 2048x2048 to the 256x256 sheet the original UVs assumed.
public class SpiralFurnaceScreen extends AbstractContainerScreen<SpiralFurnaceMenu>
{
	private static final ResourceLocation TEXTURE = RefStrings.rl("textures/gui/container/spiral_furnace.png");

	public SpiralFurnaceScreen(SpiralFurnaceMenu menu, Inventory inventory, Component title)
	{
		super(menu, inventory, title);
		this.imageWidth = 176;
		this.imageHeight = 166;
		// Original drew the inventory label at x=118.
		this.inventoryLabelX = 118;
		this.inventoryLabelY = this.imageHeight - 96 + 2;
	}

	@Override
	protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY)
	{
		int x = this.leftPos;
		int y = this.topPos;
		guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

		// If we're actively cooking something we want to animate the flame and progress
		if (this.menu.isBurning())
		{
			int flame = this.menu.getBurnTimeRemainingScaled(15);
			guiGraphics.blit(TEXTURE, x + 8, y + 58 - flame, 176, 14 - flame, 14, flame + 1, 256, 256);
		}

		// Spiral progress indicator between input and output. The original
		// drew this 60 pixels tall from a sprite that is only ~18 tall; the
		// port clips the sprite by progress width instead.
		int progress = this.menu.getCookProgressScaled(18);
		if (progress > 0)
		{
			guiGraphics.blit(TEXTURE, x + 82, y + 34, 190, 0, progress + 1, 18, 256, 256);
		}
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick)
	{
		super.render(guiGraphics, mouseX, mouseY, partialTick);
		this.renderTooltip(guiGraphics, mouseX, mouseY);
	}
}
