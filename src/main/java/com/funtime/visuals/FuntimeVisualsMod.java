package com.funtime.visuals;

import com.funtime.visuals.block.CosmeticStationBlock;
import com.funtime.visuals.block.DisplayCaseBlock;
import com.funtime.visuals.command.CosmeticCommand;
import com.funtime.visuals.command.ParticleCommand;
import com.funtime.visuals.cosmetic.CosmeticManager;
import com.funtime.visuals.network.ModPackets;
import com.funtime.visuals.registry.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FuntimeVisualsMod implements ModInitializer {
    public static final String MOD_ID = "funtime-visuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static BlockEntityType<?> COSMETIC_STATION_BLOCK_ENTITY;
    public static BlockEntityType<?> DISPLAY_CASE_BLOCK_ENTITY;

    private static MinecraftServer server;

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing FuntimeVisuals mod...");

        registerBlocks();
        registerBlockEntities();
        registerItems();
        registerParticles();
        registerSounds();
        registerMenus();

        ModPackets.registerServerPackets();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            CosmeticCommand.register(dispatcher);
            ParticleCommand.register(dispatcher);
        });

        ServerLifecycleEvents.SERVER_STARTED.register(minecraftServer -> {
            server = minecraftServer;
            LOGGER.info("FuntimeVisuals server started!");
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(minecraftServer -> {
            server = null;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            CosmeticManager.tick(server);
        });

        LOGGER.info("FuntimeVisuals initialized successfully!");
    }

    private void registerBlocks() {
        Registry.register(Registries.BLOCK, Identifier.of(MOD_ID, "cosmetic_station"), CosmeticStationBlock.INSTANCE);
        Registry.register(Registries.BLOCK, Identifier.of(MOD_ID, "display_case"), DisplayCaseBlock.INSTANCE);
    }

    private void registerBlockEntities() {
        COSMETIC_STATION_BLOCK_ENTITY = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                Identifier.of(MOD_ID, "cosmetic_station"),
                FabricBlockEntityTypeBuilder.create(CosmeticStationBlock.Entity::new, CosmeticStationBlock.INSTANCE).build()
        );

        DISPLAY_CASE_BLOCK_ENTITY = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                Identifier.of(MOD_ID, "display_case"),
                FabricBlockEntityTypeBuilder.create(DisplayCaseBlock.Entity::new, DisplayCaseBlock.INSTANCE).build()
        );
    }

    private void registerItems() {
        ModItems.register();
    }

    private void registerParticles() {
        ModParticles.register();
    }

    private void registerSounds() {
        ModSounds.register();
    }

    private void registerMenus() {
        ModMenus.register();
    }

    public static MinecraftServer getServer() {
        return server;
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
