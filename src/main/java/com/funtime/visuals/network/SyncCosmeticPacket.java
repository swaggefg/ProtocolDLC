package com.funtime.visuals.network;

import com.funtime.visuals.FuntimeVisualsMod;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record SyncCosmeticPacket(UUID playerId, NbtCompound data) implements CustomPayload {
    public static final CustomPayload.Id<SyncCosmeticPacket> ID = new CustomPayload.Id<>(FuntimeVisualsMod.id("sync_cosmetic"));

    public static final PacketCodec<RegistryByteBuf, SyncCosmeticPacket> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC,
            SyncCosmeticPacket::playerId,
            net.minecraft.network.codec.PacketCodecs.NBT_COMPOUND,
            SyncCosmeticPacket::data,
            SyncCosmeticPacket::new
    );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
