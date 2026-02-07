package com.funtime.visuals.registry;

import com.funtime.visuals.FuntimeVisualsMod;
import com.funtime.visuals.block.CosmeticStationBlock;
import com.funtime.visuals.block.DisplayCaseBlock;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {

    public static void register() {
        FuntimeVisualsMod.LOGGER.info("Registering blocks...");
    }

    public static Block getCosmeticStation() {
        return CosmeticStationBlock.INSTANCE;
    }

    public static Block getDisplayCase() {
        return DisplayCaseBlock.INSTANCE;
    }
}
