package com.funtime.visuals.particle;

import net.minecraft.client.particle.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;

public class HaloParticle extends SpriteBillboardParticle {
    private final SpriteProvider spriteProvider;
    private final float initialX;
    private final float initialZ;
    private final float initialY;
    private float angle;

    protected HaloParticle(ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteProvider spriteProvider) {
        super(world, x, y + 2.2, z, velocityX, velocityY, velocityZ);
        this.spriteProvider = spriteProvider;
        this.setSprite(spriteProvider);

        this.initialX = (float) x;
        this.initialY = (float) y + 2.2f;
        this.initialZ = (float) z;
        this.angle = random.nextFloat() * (float) (Math.PI * 2);

        this.scale = 0.08f + random.nextFloat() * 0.05f;
        this.maxAge = 40 + random.nextInt(20);
        this.alpha = 0.7f;

        this.velocityX = 0;
        this.velocityY = 0;
        this.velocityZ = 0;
        this.gravityStrength = 0.0f;
        this.collidesWithWorld = false;

        // Golden color
        this.red = 1.0f;
        this.green = 0.9f;
        this.blue = 0.3f;
    }

    @Override
    public void tick() {
        super.tick();

        // Orbit around the head
        float radius = 0.3f;
        angle += 0.05f;
        this.x = initialX + Math.cos(angle) * radius;
        this.z = initialZ + Math.sin(angle) * radius;

        // Fade in and out
        float lifeProgress = (float) this.age / this.maxAge;
        if (lifeProgress < 0.2f) {
            this.alpha = 0.7f * (lifeProgress / 0.2f);
        } else if (lifeProgress > 0.8f) {
            this.alpha = 0.7f * ((1.0f - lifeProgress) / 0.2f);
        }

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
            return new HaloParticle(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider);
        }
    }
}
