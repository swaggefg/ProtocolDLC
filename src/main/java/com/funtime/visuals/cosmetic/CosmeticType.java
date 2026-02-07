package com.funtime.visuals.cosmetic;

import net.minecraft.util.StringIdentifiable;

public enum CosmeticType implements StringIdentifiable {
    HAT("hat", 0),
    WINGS("wings", 1),
    CAPE("cape", 2),
    PARTICLE("particle", 3);

    private final String name;
    private final int slotIndex;

    CosmeticType(String name, int slotIndex) {
        this.name = name;
        this.slotIndex = slotIndex;
    }

    @Override
    public String asString() {
        return name;
    }

    public int getSlotIndex() {
        return slotIndex;
    }

    public static CosmeticType byName(String name) {
        for (CosmeticType type : values()) {
            if (type.name.equals(name)) {
                return type;
            }
        }
        return null;
    }

    public static CosmeticType bySlotIndex(int index) {
        for (CosmeticType type : values()) {
            if (type.slotIndex == index) {
                return type;
            }
        }
        return null;
    }
}
