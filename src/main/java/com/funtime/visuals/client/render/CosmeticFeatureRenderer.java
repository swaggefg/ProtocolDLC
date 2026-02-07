package com.funtime.visuals.client.render;

import com.funtime.visuals.FuntimeVisualsClient;
import com.funtime.visuals.cosmetic.CosmeticType;
import com.funtime.visuals.cosmetic.PlayerCosmeticData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

import java.util.HashMap;
import java.util.Map;

public class CosmeticFeatureRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private final Map<CosmeticType, CosmeticModel> models = new HashMap<>();
    private final EntityModelLoader modelLoader;

    public CosmeticFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context, EntityModelLoader modelLoader) {
        super(context);
        this.modelLoader = modelLoader;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        PlayerCosmeticData data = PlayerCosmeticData.getClientData(player.getUuid());
        if (data == null) return;

        for (CosmeticType type : CosmeticType.values()) {
            String cosmeticId = data.getCosmetic(type);
            if (!cosmeticId.isEmpty()) {
                renderCosmetic(matrices, vertexConsumers, light, player, tickDelta, type, cosmeticId);
            }
        }

        // Render particles
        if (data.shouldShowParticles() && !data.getActiveParticle().isEmpty()) {
            // Particles are handled server-side
        }
    }

    private void renderCosmetic(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, AbstractClientPlayerEntity player, float tickDelta, CosmeticType type, String cosmeticId) {
        matrices.push();

        CosmeticModel model = getOrCreateModel(type);
        if (model == null) {
            matrices.pop();
            return;
        }

        // Position the model based on the player's body
        BipedEntityModel<AbstractClientPlayerEntity> playerModel = getContextModel();

        switch (type) {
            case HAT -> {
                playerModel.head.rotate(matrices);
                matrices.translate(0, -1.5, 0);
                matrices.scale(1.05f, 1.05f, 1.05f);
            }
            case WINGS -> {
                playerModel.body.rotate(matrices);
                matrices.translate(0, 0.5, 0.2);
                // Animate wings when flying
                float wingAngle = player.isFallFlying() ? 
                        (MathHelper.sin(player.age * 0.5f) * 0.5f) : 0.1f;
                model.setAngles(wingAngle);
            }
            case CAPE -> {
                playerModel.body.rotate(matrices);
                matrices.translate(0, 0.5, 0.15);
                // Cape physics
                float capeAngle = MathHelper.clamp(0.1f + player.forwardSpeed * 0.2f, 0, 0.5f);
                model.setAngles(capeAngle);
            }
        }

        Identifier texture = getTexture(cosmeticId, type);
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture));

        model.render(matrices, vertexConsumer, light, OverlayTexture.DEFAULT_UV);

        matrices.pop();
    }

    private CosmeticModel getOrCreateModel(CosmeticType type) {
        if (!models.containsKey(type)) {
            EntityModelLayer layer = switch (type) {
                case HAT -> FuntimeVisualsClient.COSMETIC_HAT_LAYER;
                case WINGS -> FuntimeVisualsClient.COSMETIC_WINGS_LAYER;
                case CAPE -> FuntimeVisualsClient.COSMETIC_CAPE_LAYER;
                default -> null;
            };

            if (layer != null) {
                ModelPart root = modelLoader.getModelPart(layer);
                models.put(type, new CosmeticModel(root, type));
            }
        }
        return models.get(type);
    }

    private Identifier getTexture(String cosmeticId, CosmeticType type) {
        return Identifier.of("funtime-visuals", "textures/cosmetic/" + type.asString() + "/" + cosmeticId + ".png");
    }
}
