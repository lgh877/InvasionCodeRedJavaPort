package com.sweegy.invasioncodered.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public class StonecutterLandParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private static final int LIFETIME = 40;
    private static final float SIZE = 0.3F;
    private static final double ACCELERATION_Y = -6;

    protected StonecutterLandParticle(ClientLevel level, double x, double y, double z,
            double vx, double vy, double vz, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.lifetime = LIFETIME;
        this.quadSize = SIZE / 2.0F;
        this.gravity = 0.0F;
        this.friction = 1.0F;
        this.hasPhysics = true;
        this.xd = vx / 20.0;
        this.yd = vy / 20.0;
        this.zd = vz / 20.0;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0x00F000F0;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.yd += ACCELERATION_Y / 400.0;
        double attemptedX = this.xd;
        double attemptedY = this.yd;
        double attemptedZ = this.zd;
        double oldX = this.x;
        double oldY = this.y;
        double oldZ = this.z;
        this.move(attemptedX, attemptedY, attemptedZ);
        boolean hitX = Math.abs(this.x - oldX - attemptedX) > 1.0E-6;
        boolean hitY = Math.abs(this.y - oldY - attemptedY) > 1.0E-6;
        boolean hitZ = Math.abs(this.z - oldZ - attemptedZ) > 1.0E-6;
        if (hitX) this.xd = -attemptedX * 0.4;
        if (hitY) this.yd = -attemptedY * 0.4;
        if (hitZ) this.zd = -attemptedZ * 0.4;
        if (hitX || hitY || hitZ) {
            double horizontalSpeed = Math.hypot(this.xd, this.zd);
            if (horizontalSpeed > 0.0) {
                double factor = Math.max(0.0, 1.0 - 0.005 / horizontalSpeed);
                this.xd *= factor;
                this.zd *= factor;
            }
        }
        this.setSpriteFromAge(this.sprites);
    }

    public static ParticleProvider<SimpleParticleType> provider(SpriteSet sprites) {
        return (type, level, x, y, z, vx, vy, vz) ->
                new StonecutterLandParticle(level, x, y, z, vx, vy, vz, sprites);
    }
}
