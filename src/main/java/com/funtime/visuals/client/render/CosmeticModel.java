package com.funtime.visuals.client.render;

import com.funtime.visuals.cosmetic.CosmeticType;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;

public class CosmeticModel extends EntityModel<net.minecraft.entity.Entity> {
    private final ModelPart root;
    private final CosmeticType type;
    private ModelPart leftPart;
    private ModelPart rightPart;
    private ModelPart mainPart;

    public CosmeticModel(ModelPart root, CosmeticType type) {
        this.root = root;
        this.type = type;

        switch (type) {
            case HAT -> this.mainPart = root.getChild("hat");
            case WINGS -> {
                this.leftPart = root.getChild("left_wing");
                this.rightPart = root.getChild("right_wing");
            }
            case CAPE -> this.mainPart = root.getChild("cape");
        }
    }

    @Override
    public void setAngles(net.minecraft.entity.Entity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        // Base angles set in renderer
    }

    public void setAngles(float angle) {
        if (type == CosmeticType.WINGS && leftPart != null && rightPart != null) {
            leftPart.yaw = angle;
            rightPart.yaw = -angle;
        }
        if (type == CosmeticType.CAPE && mainPart != null) {
            mainPart.pitch = angle;
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
        root.render(matrices, vertices, light, overlay);
    }
}
