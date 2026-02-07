package com.funtime.visuals.cosmetic;

import com.funtime.visuals.FuntimeVisualsMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerCosmeticData extends PersistentState {
    private static final String KEY = "funtime_visuals_player_data";

    private final Map<CosmeticType, String> equippedCosmetics = new HashMap<>();
    private String activeParticle = "";
    private boolean showParticles = true;

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound cosmeticsNbt = new NbtCompound();
        for (Map.Entry<CosmeticType, String> entry : equippedCosmetics.entrySet()) {
            cosmeticsNbt.putString(entry.getKey().asString(), entry.getValue());
        }
        nbt.put("cosmetics", cosmeticsNbt);
        nbt.putString("active_particle", activeParticle);
        nbt.putBoolean("show_particles", showParticles);
        return nbt;
    }

    public static PlayerCosmeticData createFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        PlayerCosmeticData data = new PlayerCosmeticData();

        NbtCompound cosmeticsNbt = nbt.getCompound("cosmetics");
        for (CosmeticType type : CosmeticType.values()) {
            String cosmeticId = cosmeticsNbt.getString(type.asString());
            if (!cosmeticId.isEmpty()) {
                data.equippedCosmetics.put(type, cosmeticId);
            }
        }

        data.activeParticle = nbt.getString("active_particle");
        data.showParticles = nbt.getBoolean("show_particles");

        return data;
    }

    public void setCosmetic(CosmeticType type, String cosmeticId) {
        if (cosmeticId == null || cosmeticId.isEmpty()) {
            equippedCosmetics.remove(type);
        } else {
            equippedCosmetics.put(type, cosmeticId);
        }
        markDirty();
    }

    public String getCosmetic(CosmeticType type) {
        return equippedCosmetics.getOrDefault(type, "");
    }

    public boolean hasCosmetic(CosmeticType type) {
        return equippedCosmetics.containsKey(type);
    }

    public void clearCosmetic(CosmeticType type) {
        equippedCosmetics.remove(type);
        markDirty();
    }

    public void clearAllCosmetics() {
        equippedCosmetics.clear();
        markDirty();
    }

    public Map<CosmeticType, String> getAllCosmetics() {
        return new HashMap<>(equippedCosmetics);
    }

    public void setActiveParticle(String particleId) {
        this.activeParticle = particleId != null ? particleId : "";
        markDirty();
    }

    public String getActiveParticle() {
        return activeParticle;
    }

    public void setShowParticles(boolean show) {
        this.showParticles = show;
        markDirty();
    }

    public boolean shouldShowParticles() {
        return showParticles;
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        NbtCompound cosmeticsNbt = new NbtCompound();
        for (Map.Entry<CosmeticType, String> entry : equippedCosmetics.entrySet()) {
            cosmeticsNbt.putString(entry.getKey().asString(), entry.getValue());
        }
        nbt.put("cosmetics", cosmeticsNbt);
        nbt.putString("active_particle", activeParticle);
        nbt.putBoolean("show_particles", showParticles);
        return nbt;
    }

    public void fromNbt(NbtCompound nbt) {
        equippedCosmetics.clear();
        NbtCompound cosmeticsNbt = nbt.getCompound("cosmetics");
        for (CosmeticType type : CosmeticType.values()) {
            String cosmeticId = cosmeticsNbt.getString(type.asString());
            if (!cosmeticId.isEmpty()) {
                equippedCosmetics.put(type, cosmeticId);
            }
        }
        activeParticle = nbt.getString("active_particle");
        showParticles = nbt.getBoolean("show_particles");
    }

    private static final Type<PlayerCosmeticData> TYPE = new Type<>(
            PlayerCosmeticData::new,
            PlayerCosmeticData::createFromNbt,
            null
    );

    public static PlayerCosmeticData getServerState(MinecraftServer server) {
        PersistentStateManager manager = server.getWorld(World.OVERWORLD).getPersistentStateManager();
        PlayerCosmeticData state = manager.getOrCreate(TYPE, KEY);
        state.markDirty();
        return state;
    }

    private static final Map<UUID, PlayerCosmeticData> CLIENT_CACHE = new HashMap<>();

    public static PlayerCosmeticData get(PlayerEntity player) {
        if (player.getWorld().isClient) {
            return CLIENT_CACHE.computeIfAbsent(player.getUuid(), uuid -> new PlayerCosmeticData());
        }

        return getServerState(player.getServer());
    }

    public static void updateClientData(UUID playerId, PlayerCosmeticData data) {
        CLIENT_CACHE.put(playerId, data);
    }

    public static PlayerCosmeticData getClientData(UUID playerId) {
        return CLIENT_CACHE.get(playerId);
    }
}
