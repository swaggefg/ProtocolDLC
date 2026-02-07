package com.funtime.visuals.registry;

import com.funtime.visuals.FuntimeVisualsMod;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.particle.ParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModParticles {
    // Aura particles
    public static final DefaultParticleType FLAME_AURA = registerSimple("flame_aura");
    public static final DefaultParticleType HEARTS_AURA = registerSimple("hearts_aura");
    public static final DefaultParticleType NOTE_AURA = registerSimple("note_aura");
    public static final DefaultParticleType MAGIC_AURA = registerSimple("magic_aura");
    public static final DefaultParticleType SNOW_AURA = registerSimple("snow_aura");
    public static final DefaultParticleType ENDER_AURA = registerSimple("ender_aura");

    // Trail particles
    public static final DefaultParticleType COLOR_TRAIL = registerSimple("color_trail");
    public static final DefaultParticleType SPARKLE_TRAIL = registerSimple("sparkle_trail");

    // Halo particles
    public static final DefaultParticleType GOLDEN_HALO = registerSimple("golden_halo");
    public static final DefaultParticleType DIAMOND_HALO = registerSimple("diamond_halo");

    // Level up particles
    public static final DefaultParticleType LEVEL_UP_BURST = registerSimple("level_up_burst");

    public static void register() {
        FuntimeVisualsMod.LOGGER.info("Registering particles...");
    }

    private static DefaultParticleType registerSimple(String id) {
        DefaultParticleType particleType = FabricParticleTypes.simple();
        Registry.register(Registries.PARTICLE_TYPE, FuntimeVisualsMod.id(id), particleType);
        return particleType;
    }

    public static DefaultParticleType getParticle(String id) {
        ParticleType<?> type = Registries.PARTICLE_TYPE.get(FuntimeVisualsMod.id(id));
        return type instanceof DefaultParticleType ? (DefaultParticleType) type : null;
    }
}
