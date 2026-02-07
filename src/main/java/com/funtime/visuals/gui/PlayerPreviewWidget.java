package com.funtime.visuals.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class PlayerPreviewWidget extends ClickableWidget {
    private static final Identifier BACKGROUND_TEXTURE = Identifier.of("funtime-visuals", "textures/gui/preview_background.png");

    private final PlayerEntity player;
    private float rotation = 0f;

    public PlayerPreviewWidget(int x, int y, int width, int height, PlayerEntity player) {
        super(x, y, width, height, Text.empty());
        this.player = player;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        // Draw background
        context.fill(getX(), getY(), getX() + width, getY() + height, 0xFF1a1a2e);
        context.drawBorder(getX(), getY(), width, height, 0xFF9333ea);

        // Draw player preview
        if (player != null && MinecraftClient.getInstance().player != null) {
            drawPlayerPreview(context, mouseX, mouseY);
        }

        // Draw label
        context.drawCenteredTextWithShadow(
                MinecraftClient.getInstance().textRenderer,
                Text.translatable("gui.funtime-visuals.preview"),
                getX() + width / 2,
                getY() + 5,
                0xFFFFFF
        );
    }

    private void drawPlayerPreview(DrawContext context, int mouseX, int mouseY) {
        int centerX = getX() + width / 2;
        int centerY = getY() + height / 2 + 20;

        float scale = 40.0f;

        // Calculate rotation based on mouse position or auto-rotate
        if (isHovered()) {
            rotation = ((mouseX - getX()) / (float) width) * 360f - 180f;
        } else {
            rotation += 0.5f;
        }

        // Render player entity
        context.getMatrices().push();
        context.getMatrices().translate(centerX, centerY, 100.0);
        context.getMatrices().scale(scale, scale, scale);
        context.getMatrices().multiply(RotationAxis.POSITIVE_X.rotationDegrees(180f));
        context.getMatrices().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation));

        EntityRenderDispatcher dispatcher = MinecraftClient.getInstance().getEntityRenderDispatcher();
        boolean renderShadows = dispatcher.shouldRenderShadows();
        dispatcher.setRenderShadows(false);

        // Render the player entity
        dispatcher.render(
                player,
                0, 0, 0,
                0,
                1.0f,
                context.getMatrices(),
                context.getVertexConsumers(),
                0xF000F0
        );

        dispatcher.setRenderShadows(renderShadows);

        context.getMatrices().pop();
        context.draw();
    }

    public void refresh() {
        // Trigger re-render when cosmetics change
    }

    @Override
    protected void appendClickableNarrations(net.minecraft.client.gui.screen.narration.NarrationMessageBuilder builder) {
    }
}
