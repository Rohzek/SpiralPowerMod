package com.rohzek.spiralpowermod.client;

// Client-side copy of the player's mana, updated by ManaSyncPayload.
// Plain statics with no client-only imports so the payload handler can be
// registered from common code.
public class ClientMana
{
	private static int currentMana;
	private static int maxMana;

	public static void set(int current, int max)
	{
		currentMana = current;
		maxMana = max;
	}

	public static int getCurrentMana()
	{
		return currentMana;
	}

	public static int getMaxMana()
	{
		return maxMana;
	}
}
