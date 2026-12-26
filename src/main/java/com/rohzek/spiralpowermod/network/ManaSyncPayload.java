package com.rohzek.spiralpowermod.network;

import com.rohzek.spiralpowermod.lib.RefStrings;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// Replaces SyncPlayerPropsPacket / PlayerPropsManaPacket from the old packet pipeline.
public record ManaSyncPayload(int currentMana, int maxMana) implements CustomPacketPayload
{
	public static final Type<ManaSyncPayload> TYPE = new Type<>(RefStrings.rl("mana_sync"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ManaSyncPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, ManaSyncPayload::currentMana,
			ByteBufCodecs.VAR_INT, ManaSyncPayload::maxMana,
			ManaSyncPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
