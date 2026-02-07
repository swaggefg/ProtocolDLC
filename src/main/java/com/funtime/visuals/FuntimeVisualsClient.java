package com.funtime.visuals;

import com.funtime.visuals.client.render.CosmeticFeatureRenderer;
import com.funtime.visuals.gui.CosmeticScreen;
import com.funtime.visuals.network.ModPackets;
import com.funtime.visuals.particle.ModParticleFactories;
import com.funtime.visuals.registry.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FuntimeVisualsClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger(FuntimeVisualsMod.MOD_ID + "-client");

    public static KeyBinding OPEN_COSMETIC_GUI_KEY;

    public static final EntityModelLayer COSMETIC_HAT_LAYER = new EntityModelLayer(FuntimeVisualsMod.id("cosmetic_hat"), "main");
    public static final EntityModelLayer COSMETIC_WINGS_LAYER = new EntityModelLayer(FuntimeVisualsMod.id("cosmetic_wings"), "main");
    public static final EntityModelLayer COSMETIC_CAPE_LAYER = new EntityModelLayer(FuntimeVisualsMod.id("cosmetic_cape"), "main");

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing FuntimeVisuals client...");

        registerKeybindings();
        registerScreens();
        registerRenderLayers();
        registerParticleFactories();

        ModPackets.registerClientPackets();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            LOGGER.info("Client joined server, requesting cosmetic data...");
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (OPEN_COSMETIC_GUI_KEY.wasPressed() && client.player != null) {
                client.player.networkHandler.sendCommand("cosmetic open");
            }
        });

        LOGGER.info("FuntimeVisuals client initialized successfully!");
    }

    private void registerKeybindings() {
        OPEN_COSMETIC_GUI_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.funtime-visuals.open_cosmetics",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.funtime-visuals.general"
        ));
    }

    private void registerScreens() {
        HandledScreens.register(ModMenus.COSMETIC_MENU, CosmeticScreen::new);
    }

    private void registerRenderLayers() {
        // Register model layers
        EntityModelLayerRegistry.registerModelLayer(COSMETIC_HAT_LAYER, () -> getHatTexturedModelData());
        EntityModelLayerRegistry.registerModelLayer(COSMETIC_WINGS_LAYER, () -> getWingsTexturedModelData());
        EntityModelLayerRegistry.registerModelLayer(COSMETIC_CAPE_LAYER, () -> getCapeTexturedModelData());

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new CosmeticFeatureRenderer(playerRenderer, context.getModelLoader()));
            }
        });

        BlockRenderLayerMap.INSTANCE.putBlock(com.funtime.visuals.block.DisplayCaseBlock.INSTANCE, RenderLayer.getCutout());
    }

    private static net.minecraft.client.model.TexturedModelData getHatTexturedModelData() {
        net.minecraft.client.model.ModelData modelData = new net.minecraft.client.model.ModelData();
        net.minecraft.client.model.ModelPartData modelPartData = modelData.getRoot();
        
        // Simple hat model
        modelPartData.addChild("hat", net.minecraft.client.model.ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f), 
                net.minecraft.client.model.ModelTransform.NONE);
        
        return net.minecraft.client.model.TexturedModelData.of(modelData, 64, 32);
    }

    private static net.minecraft.client.model.TexturedModelData getWingsTexturedModelData() {
        net.minecraft.client.model.ModelData modelData = new net.minecraft.client.model.ModelData();
        net.minecraft.client.model.ModelPartData modelPartData = modelData.getRoot();
        
        // Left wing
        modelPartData.addChild("left_wing", net.minecraft.client.model.ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(0.0f, -8.0f, 0.0f, 10.0f, 16.0f, 1.0f), 
                net.minecraft.client.model.ModelTransform.NONE);
        
        // Right wing
        modelPartData.addChild("right_wing", net.minecraft.client.model.ModelPartBuilder.create()
                .uv(22, 0)
                .cuboid(-10.0f, -8.0f, 0.0f, 10.0f, 16.0f, 1.0f), 
                net.minecraft.client.model.ModelTransform.NONE);
        
        return net.minecraft.client.model.TexturedModelData.of(modelData, 64, 32);
    }

    private static net.minecraft.client.model.TexturedModelData getCapeTexturedModelData() {
        net.minecraft.client.model.ModelData modelData = new net.minecraft.client.model.ModelData();
        net.minecraft.client.model.ModelPartData modelPartData = modelData.getRoot();
        
        // Cape model
        modelPartData.addChild("cape", net.minecraft.client.model.ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-5.0f, 0.0f, -1.0f, 10.0f, 16.0f, 1.0f), 
                net.minecraft.client.model.ModelTransform.NONE);
        
        return net.minecraft.client.model.TexturedModelData.of(modelData, 64, 32);
    }

    private void registerParticleFactories() {
        ModParticleFactories.register();
    }
}
