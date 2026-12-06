package com.astrotech.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AstroSparkParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    protected AstroSparkParticle(ClientLevel level, double x, double y, double z,
                                 double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z, xd, yd, zd);
        this.sprites = sprites;
        this.friction = 0.88F;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.quadSize = 0.22F + this.random.nextFloat() * 0.16F;
        this.lifetime = 8 + this.random.nextInt(8);
        this.rCol = 1.0F;
        this.gCol = 0.72F + this.random.nextFloat() * 0.25F;
        this.bCol = 0.2F;
        if (this.sprites != null) {
            try {
                this.setSpriteFromAge(this.sprites);
            } catch (Exception ignored) {
                this.remove();
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed && this.sprites != null) {
            try {
                this.setSpriteFromAge(this.sprites);
            } catch (Exception ignored) {
                this.remove();
            }
            this.alpha = 1.0F - ((float) this.age / (float) this.lifetime);
        }
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z, double xd, double yd, double zd) {
            return new AstroSparkParticle(level, x, y, z, xd, yd, zd, this.sprites);
        }
    }
}
