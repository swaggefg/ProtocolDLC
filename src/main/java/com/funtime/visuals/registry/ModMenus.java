package com.funtime.visuals.registry;

import com.funtime.visuals.FuntimeVisualsMod;
import com.funtime.visuals.gui.CosmeticMenu;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ModMenus {
    public static ScreenHandlerType<CosmeticMenu> COSMETIC_MENU;

    public static void register() {
        FuntimeVisualsMod.LOGGER.info("Registering menus...");

        COSMETIC_MENU = Registry.register(
                Registries.SCREEN_HANDLER,
                FuntimeVisualsMod.id("cosmetic_menu"),
                new ExtendedScreenHandlerType<>(CosmeticMenu::new, CosmeticMenu.CosmeticData.PACKET_CODEC)
        );
    }
}
