package com.funtime.visuals.cosmetic;

import com.funtime.visuals.FuntimeVisualsMod;
import com.funtime.visuals.network.SyncCosmeticPacket;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CosmeticManager {
    private static final Random RANDOM = new Random();
    private static final ConcurrentHashMap<UUID, Integer> TICK_COUNTERS = new ConcurrentHashMap<>();

    public static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            tickPlayer(player);
        }
    }

    private static void tickPlayer(ServerPlayerEntity player) {
        PlayerCosmeticData data = PlayerCosmeticData.get(player);
        if (data == null || !data.shouldShowParticles()) return;

        UUID playerId = player.getUuid();
        int tickCount = TICK_COUNTERS.compute(playerId, (k, v) -> v == null ? 0 : v + 1);

        // Spawn aura particles
        String particleId = data.getActiveParticle();
        if (!particleId.isEmpty() && tickCount % 5 == 0) {
            spawnAuraParticles(player, particleId);
        }

        // Spawn trail particles when moving
        if (player.isSprinting() || player.isSwimming() || player.isFallFlying()) {
            spawnTrailParticles(player);
        }

        // Wing flapping sound effect
        if (data.hasCosmetic(CosmeticType.WINGS) && player.isFallFlying() && tickCount % 20 == 0) {
            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    com.funtime.visuals.registry.ModSounds.WINGS_FLAP,
                    net.minecraft.sound.SoundCategory.PLAYERS, 0.3f, 1.0f);
        }
    }

    private static void spawnAuraParticles(ServerPlayerEntity player, String particleId) {
        if (!(player.getWorld() instanceof ServerWorld world)) return;

        Vec3d pos = player.getPos();
        double x = pos.x;
        double y = pos.y + 1.0;
        double z = pos.z;

        var particleType = com.funtime.visuals.registry.ModParticles.getParticle(particleId + "_aura");
        if (particleType == null) return;

        // Spawn particles in a circle around the player
        for (int i = 0; i < 3; i++) {
            double angle = RANDOM.nextDouble() * Math.PI * 2;
            double radius = 0.5 + RANDOM.nextDouble() * 0.3;
            double px = x + Math.cos(angle) * radius;
            double pz = z + Math.sin(angle) * radius;
            double py = y + RANDOM.nextDouble() * 1.5;

            world.spawnParticles(
                    (ParticleEffect) particleType,
                    px, py, pz,
                    1,
                    0, 0, 0,
                    0.01
            );
        }
    }

    private static void spawnTrailParticles(ServerPlayerEntity player) {
        if (!(player.getWorld() instanceof ServerWorld world)) return;

        Vec3d pos = player.getPos();
        PlayerCosmeticData data = PlayerCosmeticData.get(player);

        var particleType = com.funtime.visuals.registry.ModParticles.COLOR_TRAIL;
        if (particleType != null) {
            world.spawnParticles(
                    particleType,
                    pos.x, pos.y + 0.1, pos.z,
                    1,
                    0.1, 0, 0.1,
                    0.01
            );
        }
    }

    public static void syncToAll(ServerPlayerEntity player) {
        PlayerCosmeticData data = PlayerCosmeticData.get(player);
        if (data != null) {
            SyncCosmeticPacket packet = new SyncCosmeticPacket(player.getUuid(), data.toNbt());

            // Send to all players including self
            for (ServerPlayerEntity target : player.getServer().getPlayerManager().getPlayerList()) {
                ServerPlayNetworking.send(target, packet);
            }
        }
    }

    public static void syncToPlayer(ServerPlayerEntity target, ServerPlayerEntity source) {
        PlayerCosmeticData data = PlayerCosmeticData.get(source);
        if (data != null) {
            SyncCosmeticPacket packet = new SyncCosmeticPacket(source.getUuid(), data.toNbt());
            ServerPlayNetworking.send(target, packet);
        }
    }

    public static void onPlayerJoin(ServerPlayerEntity player) {
        // Sync all existing players' cosmetics to the new player
        for (ServerPlayerEntity existingPlayer : player.getServer().getPlayerManager().getPlayerList()) {
            if (existingPlayer != player) {
                syncToPlayer(player, existingPlayer);
            }
        }

        // Sync new player's cosmetics to everyone
        syncToAll(player);
    }

    public static void setCosmetic(PlayerEntity player, CosmeticType type, String cosmeticId) {
        PlayerCosmeticData data = PlayerCosmeticData.get(player);
        if (data != null) {
            data.setCosmetic(type, cosmeticId);
            if (player instanceof ServerPlayerEntity serverPlayer) {
                syncToAll(serverPlayer);
            }
        }
    }

    public static void clearCosmetic(PlayerEntity player, CosmeticType type) {
        PlayerCosmeticData data = PlayerCosmeticData.get(player);
        if (data != null) {
            data.clearCosmetic(type);
            if (player instanceof ServerPlayerEntity serverPlayer) {
                syncToAll(serverPlayer);
            }
        }
    }

    public static void clearAllCosmetics(PlayerEntity player) {
        PlayerCosmeticData data = PlayerCosmeticData.get(player);
        if (data != null) {
            data.clearAllCosmetics();
            if (player instanceof ServerPlayerEntity serverPlayer) {
                syncToAll(serverPlayer);
            }
        }
    }

    public static void setParticle(PlayerEntity player, String particleId) {
        PlayerCosmeticData data = PlayerCosmeticData.get(player);
        if (data != null) {
            data.setActiveParticle(particleId);
            if (player instanceof ServerPlayerEntity serverPlayer) {
                syncToAll(serverPlayer);
            }
        }
    }
}
