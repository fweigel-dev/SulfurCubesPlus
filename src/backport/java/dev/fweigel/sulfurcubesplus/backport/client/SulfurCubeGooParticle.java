package dev.fweigel.sulfurcubesplus.backport.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class SulfurCubeGooParticle extends BreakingItemParticle.ItemParticleProvider<SimpleParticleType> {
    private final SpriteSet sprites;

    public SulfurCubeGooParticle(SpriteSet sprites) {
        this.sprites = sprites;
    }

    @Override
    public Particle createParticle(
        SimpleParticleType options, ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random
    ) {
        return new BreakingItemParticle(level, x, y, z, this.sprites.first()) {};
    }
}
