package com.tetanusmod.client;

import com.tetanusmod.TetanusMod;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;

final class TetanusParticle extends SpriteBillboardParticle {
    private final float spin;

    static void register() {
        ParticleFactoryRegistry.getInstance().register(TetanusMod.TETANUS_PARTICLE,
                sprites -> (type, world, x, y, z, vx, vy, vz) -> new TetanusParticle(world, sprites, x, y, z, vx, vy, vz));
    }

    private TetanusParticle(ClientWorld world, SpriteProvider sprites, double x, double y, double z,
                            double vx, double vy, double vz) {
        super(world, x, y, z);
        setSprite(sprites);
        setVelocity(vx, vy + 0.025, vz);
        velocityMultiplier = 0.98F;
        scale = 0.08F + random.nextFloat() * 0.04F;
        maxAge = 24 + random.nextInt(10);
        angle = prevAngle = random.nextFloat() * 6.283185F;
        spin = random.nextBoolean() ? 0.055F : -0.055F;
    }

    @Override
    public void tick() {
        super.tick();
        prevAngle = angle;
        angle += spin;
        setAlpha(Math.min(1.0F, Math.max(0.0F, (maxAge - age) / 9.0F)));
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
