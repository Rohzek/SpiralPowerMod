package com.rohzek.spiralpowermod.player;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

// This class handles our non standard player stuff added by the mod. Mana, Coredrills.. etc.
// Port of SPExtendedPlayerStats. Original numbers: start at 50/50 mana, no regen anywhere.
// Death kept max mana + coreDrillFound and reset current mana to the constructor
// default of 50; dimension change kept everything. That is handled in the clone
// event handler, since the attachment itself is copyOnDeath.
public class ManaData
{
	public static final int STARTING_MANA = 50;

	public static final Codec<ManaData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.fieldOf("current_mana").forGetter(data -> data.currentMana),
			Codec.INT.fieldOf("max_mana").forGetter(data -> data.maxMana),
			Codec.BOOL.fieldOf("core_drill_found").forGetter(data -> data.coreDrillFound)
	).apply(instance, ManaData::new));

	// Has coredrill been found? Track that.
	private boolean coreDrillFound;
	// Current mana to be used for anything involving mana, including GUI bar.
	private int currentMana;
	// Same but for max mana.
	private int maxMana;

	public ManaData()
	{
		this(STARTING_MANA, STARTING_MANA, false);
	}

	public ManaData(int currentMana, int maxMana, boolean coreDrillFound)
	{
		this.currentMana = currentMana;
		this.maxMana = maxMana;
		this.coreDrillFound = coreDrillFound;
	}

	public boolean getCoreDrillFound()
	{
		return coreDrillFound;
	}

	public void setCoreDrillFound(boolean found)
	{
		coreDrillFound = found;
	}

	// Consume int amount of mana.
	public boolean consumeMana(int amount)
	{
		boolean sufficient = amount <= currentMana;
		currentMana -= Math.min(amount, currentMana);
		manaCheck();
		return sufficient;
	}

	// refills current mana to max mana
	public void replenishMana()
	{
		this.currentMana = this.maxMana;
		manaCheck();
	}

	public int getMaxMana()
	{
		manaCheck();
		return maxMana;
	}

	// Setter to change maximum mana.. used for leveling up mana amounts later,
	public void setMaxMana(int amount)
	{
		this.maxMana = Math.max(amount, 0);
		manaCheck();
	}

	public int getCurrentMana()
	{
		manaCheck();
		return currentMana;
	}

	public void setCurrentMana(int amount)
	{
		currentMana = Math.max(amount, 0);
		manaCheck();
	}

	// Setter for adding mana amount.. adds this amount to the existing mana amount
	public void addCurrentMana(int amount)
	{
		currentMana += amount;
		manaCheck();
	}

	private void manaCheck()
	{
		if (currentMana > maxMana)
		{
			currentMana = maxMana;
		}
		if (currentMana < 0)
		{
			currentMana = 0;
		}
	}
}
