package com.funtime.visuals.particle;

import net.minecraft.client.particle.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.MathHelper;

public class TrailParticle extends SpriteBillboardParticle {
    private final SpriteProvider spriteProvider;
    private final float colorRed;
    private final float colorGreen;
    private final float colorBlue;

    protected TrailParticle(ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteProvider spriteProvider) {
        super(world, x, y, z, velocityX, velocityY, velocityZ);
        this.spriteProvider = spriteProvider;
        this.setSprite(spriteProvider);

        this.scale = 0.15f + random.nextFloat() * 0.1f;
        this.maxAge = 15 + random.nextInt(10);
        this.alpha = 0.8f;

        // Random rainbow colors
        float hue = random.nextFloat();
        int rgb = MathHelper.hsvToRgb(hue, 0.8f, 1.0f);
        this.colorRed = ((rgb >> 16) & 0xFF) / 255.0f;
        this.colorGreen = ((rgb >> 8) & 0xFF) / 255.0f;
        this.colorBlue = (rgb & 0xFF) / 255.0f;

        this.red = colorRed;
        this.green = colorGreen;
        this.blue = colorBlue;

        this.velocityX = velocityX * 0.5;
        this.velocityY = velocityY * 0.5;
        this.velocityZ = velocityZ * 0.5;
        this.gravityStrength = 0.05f;
        this.collidesWithWorld = true;
    }

    @Override
    public void tick() {
        super.tick();

        // Fade out
        float lifeProgress = (float) this.age / this.maxAge;
        this.alpha = 0.8f * (1.0f - lifeProgress);

        // Slow down
        this.velocityX *= 0.9;
        this.velocityZ *= 0.9;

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
            return new TrailParticle(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider);
        }
    }
}
