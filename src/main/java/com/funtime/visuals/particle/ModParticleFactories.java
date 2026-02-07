package com.funtime.visuals.particle;

import com.funtime.visuals.FuntimeVisualsMod;
import com.funtime.visuals.registry.ModParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;

public class ModParticleFactories {

    public static void register() {
        FuntimeVisualsMod.LOGGER.info("Registering particle factories...");

        // Aura particles
        ParticleFactoryRegistry.getInstance().register(ModParticles.FLAME_AURA, AuraParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.HEARTS_AURA, AuraParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.NOTE_AURA, AuraParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.MAGIC_AURA, AuraParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.SNOW_AURA, AuraParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.ENDER_AURA, AuraParticle.Factory::new);

        // Trail particles
        ParticleFactoryRegistry.getInstance().register(ModParticles.COLOR_TRAIL, TrailParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.SPARKLE_TRAIL, TrailParticle.Factory::new);

        // Halo particles
        ParticleFactoryRegistry.getInstance().register(ModParticles.GOLDEN_HALO, HaloParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.DIAMOND_HALO, HaloParticle.Factory::new);

        // Level up particles
        ParticleFactoryRegistry.getInstance().register(ModParticles.LEVEL_UP_BURST, AuraParticle.Factory::new);
    }
}
