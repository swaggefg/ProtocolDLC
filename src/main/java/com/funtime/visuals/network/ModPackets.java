package com.funtime.visuals.network;

import com.funtime.visuals.FuntimeVisualsMod;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public class ModPackets {

    // Packet IDs
    public static final Identifier SYNC_COSMETIC = FuntimeVisualsMod.id("sync_cosmetic");
    public static final Identifier UPDATE_COSMETIC = FuntimeVisualsMod.id("update_cosmetic");
    public static final Identifier UPDATE_PARTICLE = FuntimeVisualsMod.id("update_particle");
    public static final Identifier REQUEST_SYNC = FuntimeVisualsMod.id("request_sync");

    public static void registerServerPackets() {
        FuntimeVisualsMod.LOGGER.info("Registering server packets...");

        // Register payload types
        PayloadTypeRegistry.playS2C().register(SyncCosmeticPacket.ID, SyncCosmeticPacket.CODEC);
        PayloadTypeRegistry.playC2S().register(UpdateCosmeticPacket.ID, UpdateCosmeticPacket.CODEC);
        PayloadTypeRegistry.playC2S().register(UpdateParticlePacket.ID, UpdateParticlePacket.CODEC);

        // Handle client requests
        ServerPlayNetworking.registerGlobalReceiver(UpdateCosmeticPacket.ID, (payload, context) -> {
            context.server().execute(() -> {
                com.funtime.visuals.cosmetic.CosmeticManager.setCosmetic(
                        context.player(),
                        payload.type(),
                        payload.cosmeticId()
                );
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(UpdateParticlePacket.ID, (payload, context) -> {
            context.server().execute(() -> {
                com.funtime.visuals.cosmetic.CosmeticManager.setParticle(
                        context.player(),
                        payload.particleId()
                );
            });
        });
    }

    public static void registerClientPackets() {
        FuntimeVisualsMod.LOGGER.info("Registering client packets...");

        // Handle server sync
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(SyncCosmeticPacket.ID, (payload, context) -> {
            context.client().execute(() -> {
                com.funtime.visuals.cosmetic.PlayerCosmeticData data = new com.funtime.visuals.cosmetic.PlayerCosmeticData();
                data.fromNbt(payload.data());
                com.funtime.visuals.cosmetic.PlayerCosmeticData.updateClientData(payload.playerId(), data);
            });
        });
    }
}
