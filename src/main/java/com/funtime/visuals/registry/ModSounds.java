package com.funtime.visuals.registry;

import com.funtime.visuals.FuntimeVisualsMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
    public static final SoundEvent COSMETIC_EQUIP = register("cosmetic_equip");
    public static final SoundEvent COSMETIC_UNEQUIP = register("cosmetic_unequip");
    public static final SoundEvent GUI_OPEN = register("gui_open");
    public static final SoundEvent GUI_CLICK = register("gui_click");
    public static final SoundEvent PARTICLE_APPLY = register("particle_apply");
    public static final SoundEvent LEVEL_UP_CELEBRATION = register("level_up_celebration");
    public static final SoundEvent WINGS_FLAP = register("wings_flap");

    public static void register() {
        FuntimeVisualsMod.LOGGER.info("Registering sounds...");
    }

    private static SoundEvent register(String id) {
        Identifier identifier = FuntimeVisualsMod.id(id);
        SoundEvent soundEvent = SoundEvent.of(identifier);
        return Registry.register(Registries.SOUND_EVENT, identifier, soundEvent);
    }

    public static SoundEvent getSound(String id) {
        return Registries.SOUND_EVENT.get(FuntimeVisualsMod.id(id));
    }
}
