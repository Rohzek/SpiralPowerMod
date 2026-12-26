package com.rohzek.spiralpowermod.lib;

import net.minecraft.resources.ResourceLocation;

// Defines common things such as MODID that are used literally ALL the time in one easy to reference and change if needed place.
public class RefStrings
{
	public static final String MODID = "spiralpowermod";

	public static final String NAME = "Spiral Power Mod";

	// 0.1.10 was the last 1.7.10-era release. 0.2.0 is the NeoForge 1.21.1 port.
	public static final String VERSION = "0.2.0";

	public static ResourceLocation rl(String path)
	{
		return ResourceLocation.fromNamespaceAndPath(MODID, path);
	}
}
