package com.funtime.visuals.network;

import com.funtime.visuals.FuntimeVisualsMod;
import com.funtime.visuals.cosmetic.CosmeticType;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record UpdateCosmeticPacket(CosmeticType type, String cosmeticId) implements CustomPayload {
    public static final CustomPayload.Id<UpdateCosmeticPacket> ID = new CustomPayload.Id<>(FuntimeVisualsMod.id("update_cosmetic"));

    public static final PacketCodec<RegistryByteBuf, UpdateCosmeticPacket> CODEC = PacketCodec.tuple(
            net.minecraft.network.codec.PacketCodecs.STRING.xmap(
                    CosmeticType::byName,
                    CosmeticType::asString
            ),
            UpdateCosmeticPacket::type,
            net.minecraft.network.codec.PacketCodecs.STRING,
            UpdateCosmeticPacket::cosmeticId,
            UpdateCosmeticPacket::new
    );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
