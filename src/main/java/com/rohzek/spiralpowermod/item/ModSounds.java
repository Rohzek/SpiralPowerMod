package com.rohzek.spiralpowermod.item;

import com.rohzek.spiralpowermod.lib.RefStrings;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModSounds
{
	public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
			DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, RefStrings.MODID);

	public static final Supplier<SoundEvent> RIFLE_FIRE_NORMAL = SOUND_EVENTS.register("rifle_fire_normal",
			() -> SoundEvent.createVariableRangeEvent(RefStrings.rl("rifle_fire_normal")));

	public static final Supplier<SoundEvent> RIFLE_FIRE_ARROW = SOUND_EVENTS.register("rifle_fire_arrow",
			() -> SoundEvent.createVariableRangeEvent(RefStrings.rl("rifle_fire_arrow")));
}
