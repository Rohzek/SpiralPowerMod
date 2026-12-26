package com.rohzek.spiralpowermod.client;

import com.rohzek.spiralpowermod.lib.RefStrings;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;

// Port of GuiManaBar: bar at top-left (2, 2), 56x9 frame, fill up to 49 wide
// and 3 tall at +3/+3, "current/max" text underneath in the original color.
public class ManaBarOverlay implements LayeredDraw.Layer
{
	public static final ManaBarOverlay INSTANCE = new ManaBarOverlay();

	private static final ResourceLocation TEXTURE = RefStrings.rl("textures/gui/mana_bar.png");
	// Original text color 8453920, with alpha added for modern rendering.
	private static final int TEXT_COLOR = 0xFF000000 | 8453920;

	@Override
	public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker)
	{
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || minecraft.player.isSpectator() || minecraft.options.hideGui)
		{
			return;
		}

		int maxMana = ClientMana.getMaxMana();
		// If max mana is 0 we don't need to draw a bar yet.
		if (maxMana == 0)
		{
			return;
		}
		int currentMana = ClientMana.getCurrentMana();

		int xPos = 2;
		int yPos = 2;

		guiGraphics.blit(TEXTURE, xPos, yPos, 0, 0, 56, 9, 256, 256);

		int manaBarWidth = (int) (((float) currentMana / maxMana) * 49);
		if (manaBarWidth > 0)
		{
			guiGraphics.blit(TEXTURE, xPos + 3, yPos + 3, 0, 9, manaBarWidth, 3, 256, 256);
		}

		String s = "   " + currentMana + "/" + maxMana;
		guiGraphics.drawString(minecraft.font, s, xPos, yPos + 10, TEXT_COLOR, true);
	}
}
