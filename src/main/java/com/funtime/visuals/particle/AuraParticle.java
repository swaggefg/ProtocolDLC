package com.funtime.visuals.particle;

import net.minecraft.client.particle.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;

public class AuraParticle extends SpriteBillboardParticle {
    private final SpriteProvider spriteProvider;

    protected AuraParticle(ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteProvider spriteProvider) {
        super(world, x, y, z, velocityX, velocityY, velocityZ);
        this.spriteProvider = spriteProvider;
        this.setSprite(spriteProvider);

        this.scale = 0.1f + random.nextFloat() * 0.1f;
        this.maxAge = 20 + random.nextInt(20);
        this.alpha = 0.6f;
        this.velocityX = velocityX * 0.01;
        this.velocityY = velocityY * 0.01 + 0.005;
        this.velocityZ = velocityZ * 0.01;
        this.gravityStrength = 0.0f;
        this.collidesWithWorld = false;
    }

    @Override
    public void tick() {
        super.tick();

        // Fade out
        float lifeProgress = (float) this.age / this.maxAge;
        this.alpha = 0.6f * (1.0f - lifeProgress);

        // Slow rise
        this.velocityY *= 0.95;

        if (this.age >= this.maxAge) {
            this.markDead();
        }
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Factory implements ParticleFactory<DefaultParticleType> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        @Override
        public Particle createParticle(DefaultParticleType parameters, ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
            return new AuraParticle(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider);
        }
    }
}
