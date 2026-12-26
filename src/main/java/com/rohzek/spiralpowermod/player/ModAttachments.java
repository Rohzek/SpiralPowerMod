package com.rohzek.spiralpowermod.player;

import com.rohzek.spiralpowermod.lib.RefStrings;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.rohzek.spiralpowermod.network.ManaSyncPayload;

import java.util.function.Supplier;

public class ModAttachments
{
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
			DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, RefStrings.MODID);

	public static final Supplier<AttachmentType<ManaData>> MANA = ATTACHMENT_TYPES.register("mana",
			() -> AttachmentType.builder(ManaData::new)
					.serialize(ManaData.CODEC)
					.copyOnDeath()
					.build());

	public static ManaData get(Player player)
	{
		return player.getData(MANA.get());
	}

	// send packets from server to clients to display GUI bar with.
	public static void sync(ServerPlayer player)
	{
		ManaData data = get(player);
		PacketDistributor.sendToPlayer(player, new ManaSyncPayload(data.getCurrentMana(), data.getMaxMana()));
	}
}
