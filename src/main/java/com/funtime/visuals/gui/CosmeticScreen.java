package com.funtime.visuals.gui;

import com.funtime.visuals.FuntimeVisualsMod;
import com.funtime.visuals.cosmetic.CosmeticType;
import com.funtime.visuals.registry.ModSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public class CosmeticScreen extends HandledScreen<CosmeticMenu> {
    private static final Identifier TEXTURE = FuntimeVisualsMod.id("textures/gui/cosmetic_screen.png");
    private static final int BACKGROUND_WIDTH = 176;
    private static final int BACKGROUND_HEIGHT = 186;

    private final Map<CosmeticType, ButtonWidget> tabButtons = new HashMap<>();
    private ButtonWidget resetButton;
    private PlayerPreviewWidget previewWidget;

    private int backgroundX;
    private int backgroundY;

    public CosmeticScreen(CosmeticMenu handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = BACKGROUND_WIDTH;
        this.backgroundHeight = BACKGROUND_HEIGHT;
        this.playerInventoryTitleY = 92;
    }

    @Override
    protected void init() {
        super.init();

        this.backgroundX = (this.width - this.backgroundWidth) / 2;
        this.backgroundY = (this.height - this.backgroundHeight) / 2;

        // Create tab buttons
        int tabX = this.backgroundX + 8;
        int tabY = this.backgroundY - 24;
        int tabWidth = 38;

        CosmeticType[] tabs = CosmeticType.values();
        for (int i = 0; i < tabs.length; i++) {
            CosmeticType tab = tabs[i];
            Text tabText = Text.translatable("gui.funtime-visuals.tab." + tab.asString());

            ButtonWidget tabButton = ButtonWidget.builder(tabText, button -> switchTab(tab))
                    .position(tabX + i * (tabWidth + 2), tabY)
                    .size(tabWidth, 20)
                    .build();

            this.tabButtons.put(tab, tabButton);
            this.addDrawableChild(tabButton);
        }

        // Reset button
        this.resetButton = ButtonWidget.builder(
                Text.translatable("gui.funtime-visuals.reset"),
                button -> resetAllCosmetics()
        ).position(this.backgroundX + 120, this.backgroundY + 88)
         .size(48, 12)
         .build();

        this.addDrawableChild(this.resetButton);

        // Player preview widget (on the right side)
        this.previewWidget = new PlayerPreviewWidget(
                this.backgroundX + this.backgroundWidth + 10,
                this.backgroundY + 20,
                80, 100,
                this.client.player
        );
        this.addDrawableChild(this.previewWidget);

        updateTabButtons();
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.drawTexture(RenderLayer::getGuiTextured, TEXTURE, this.backgroundX, this.backgroundY, 0, 0, this.backgroundWidth, this.backgroundHeight, 256, 256);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);

        // Draw title
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.backgroundY + 6, 0xFFFFFF);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        // Don't draw default title, we do it custom above
    }

    private void switchTab(CosmeticType tab) {
        if (tab != handler.getCurrentTab()) {
            if (client != null && client.player != null) {
                client.player.playSoundToClient(ModSounds.GUI_CLICK.value(), SoundCategory.MASTER, 0.5f, 1.0f);
            }
            // Close current and open new with selected tab
            // In a real implementation, we'd switch tabs within the same screen
            // For now, we'll just update the UI
        }
    }

    private void resetAllCosmetics() {
        handler.resetAllCosmetics();
        if (client != null && client.player != null) {
            client.player.playSoundToClient(ModSounds.COSMETIC_UNEQUIP.value(), SoundCategory.MASTER, 0.5f, 1.0f);
        }
        previewWidget.refresh();
    }

    private void updateTabButtons() {
        CosmeticType currentTab = handler.getCurrentTab();
        for (Map.Entry<CosmeticType, ButtonWidget> entry : tabButtons.entrySet()) {
            entry.getValue().active = entry.getKey() != currentTab;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Handle cosmetic item clicks
        for (int i = 0; i < 36; i++) {
            int slotX = backgroundX + 8 + (i % 9) * 18;
            int slotY = backgroundY + 18 + (i / 9) * 18;

            if (mouseX >= slotX && mouseX < slotX + 18 &&
                mouseY >= slotY && mouseY < slotY + 18) {

                var stack = handler.getSlot(i).getStack();
                if (!stack.isEmpty()) {
                    String cosmeticId = com.funtime.visuals.registry.ModItems.getCosmeticId(
                            (com.funtime.visuals.cosmetic.CosmeticItem) stack.getItem()
                    );
                    if (cosmeticId != null) {
                        handler.selectCosmetic(cosmeticId);
                        if (client != null && client.player != null) {
                            client.player.playSoundToClient(ModSounds.COSMETIC_EQUIP.value(), SoundCategory.MASTER, 0.5f, 1.0f);
                        }
                        previewWidget.refresh();
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }
}
