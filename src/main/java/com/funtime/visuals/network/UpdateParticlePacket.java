package com.funtime.visuals.network;

import com.funtime.visuals.FuntimeVisualsMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record UpdateParticlePacket(String particleId) implements CustomPayload {
    public static final CustomPayload.Id<UpdateParticlePacket> ID = new CustomPayload.Id<>(FuntimeVisualsMod.id("update_particle"));

    public static final PacketCodec<RegistryByteBuf, UpdateParticlePacket> CODEC = PacketCodec.tuple(
            net.minecraft.network.codec.PacketCodecs.STRING,
            UpdateParticlePacket::particleId,
            UpdateParticlePacket::new
    );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
