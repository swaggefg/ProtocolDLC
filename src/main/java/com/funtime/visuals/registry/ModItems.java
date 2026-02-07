package com.funtime.visuals.registry;

import com.funtime.visuals.FuntimeVisualsMod;
import com.funtime.visuals.cosmetic.CosmeticItem;
import com.funtime.visuals.cosmetic.CosmeticType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.HashMap;
import java.util.Map;

public class ModItems {
    public static final Map<String, CosmeticItem> COSMETIC_ITEMS = new HashMap<>();

    // Hats
    public static final CosmeticItem TOP_HAT = registerCosmetic("top_hat", CosmeticType.HAT, Rarity.UNCOMMON);
    public static final CosmeticItem COWBOY_HAT = registerCosmetic("cowboy_hat", CosmeticType.HAT, Rarity.COMMON);
    public static final CosmeticItem CROWN = registerCosmetic("crown", CosmeticType.HAT, Rarity.RARE);
    public static final CosmeticItem WIZARD_HAT = registerCosmetic("wizard_hat", CosmeticType.HAT, Rarity.UNCOMMON);
    public static final CosmeticItem CAT_EARS = registerCosmetic("cat_ears", CosmeticType.HAT, Rarity.COMMON);
    public static final CosmeticItem DEVIL_HORNS = registerCosmetic("devil_horns", CosmeticType.HAT, Rarity.UNCOMMON);
    public static final CosmeticItem HALO_HAT = registerCosmetic("halo_hat", CosmeticType.HAT, Rarity.RARE);
    public static final CosmeticItem BEANIE = registerCosmetic("beanie", CosmeticType.HAT, Rarity.COMMON);
    public static final CosmeticItem SOMBRERO = registerCosmetic("sombrero", CosmeticType.HAT, Rarity.UNCOMMON);
    public static final CosmeticItem BERET = registerCosmetic("beret", CosmeticType.HAT, Rarity.COMMON);

    // Wings
    public static final CosmeticItem ANGEL_WINGS = registerCosmetic("angel_wings", CosmeticType.WINGS, Rarity.RARE);
    public static final CosmeticItem DEVIL_WINGS = registerCosmetic("devil_wings", CosmeticType.WINGS, Rarity.RARE);
    public static final CosmeticItem BUTTERFLY_WINGS = registerCosmetic("butterfly_wings", CosmeticType.WINGS, Rarity.UNCOMMON);
    public static final CosmeticItem DRAGON_WINGS = registerCosmetic("dragon_wings", CosmeticType.WINGS, Rarity.EPIC);
    public static final CosmeticItem PIXIE_WINGS = registerCosmetic("pixie_wings", CosmeticType.WINGS, Rarity.UNCOMMON);
    public static final CosmeticItem MECHANICAL_WINGS = registerCosmetic("mechanical_wings", CosmeticType.WINGS, Rarity.RARE);

    // Capes
    public static final CosmeticItem RED_CAPE = registerCosmetic("red_cape", CosmeticType.CAPE, Rarity.COMMON);
    public static final CosmeticItem HERO_CAPE = registerCosmetic("hero_cape", CosmeticType.CAPE, Rarity.UNCOMMON);
    public static final CosmeticItem ROYAL_CAPE = registerCosmetic("royal_cape", CosmeticType.CAPE, Rarity.RARE);
    public static final CosmeticItem MYSTIC_CAPE = registerCosmetic("mystic_cape", CosmeticType.CAPE, Rarity.UNCOMMON);

    // Particles (as items for selection)
    public static final CosmeticItem FLAME_AURA = registerCosmetic("flame_aura", CosmeticType.PARTICLE, Rarity.UNCOMMON);
    public static final CosmeticItem HEARTS_AURA = registerCosmetic("hearts_aura", CosmeticType.PARTICLE, Rarity.COMMON);
    public static final CosmeticItem NOTE_AURA = registerCosmetic("note_aura", CosmeticType.PARTICLE, Rarity.COMMON);
    public static final CosmeticItem MAGIC_AURA = registerCosmetic("magic_aura", CosmeticType.PARTICLE, Rarity.RARE);
    public static final CosmeticItem SNOW_AURA = registerCosmetic("snow_aura", CosmeticType.PARTICLE, Rarity.COMMON);
    public static final CosmeticItem ENDER_AURA = registerCosmetic("ender_aura", CosmeticType.PARTICLE, Rarity.RARE);

    // Block items
    public static final Item COSMETIC_STATION = registerBlockItem("cosmetic_station", com.funtime.visuals.block.CosmeticStationBlock.INSTANCE);
    public static final Item DISPLAY_CASE = registerBlockItem("display_case", com.funtime.visuals.block.DisplayCaseBlock.INSTANCE);

    public static void register() {
        FuntimeVisualsMod.LOGGER.info("Registering {} cosmetic items", COSMETIC_ITEMS.size());
    }

    private static CosmeticItem registerCosmetic(String id, CosmeticType type, Rarity rarity) {
        Identifier identifier = FuntimeVisualsMod.id(id);
        CosmeticItem item = new CosmeticItem(type, new Item.Settings().rarity(rarity).maxCount(1));
        Registry.register(Registries.ITEM, identifier, item);
        COSMETIC_ITEMS.put(id, item);
        return item;
    }

    private static Item registerBlockItem(String id, net.minecraft.block.Block block) {
        Identifier identifier = FuntimeVisualsMod.id(id);
        Item item = new Item(new Item.Settings());
        return Registry.register(Registries.ITEM, identifier, item);
    }

    public static CosmeticItem getCosmetic(String id) {
        return COSMETIC_ITEMS.get(id);
    }

    public static String getCosmeticId(CosmeticItem item) {
        for (Map.Entry<String, CosmeticItem> entry : COSMETIC_ITEMS.entrySet()) {
            if (entry.getValue() == item) {
                return entry.getKey();
            }
        }
        return null;
    }
}
