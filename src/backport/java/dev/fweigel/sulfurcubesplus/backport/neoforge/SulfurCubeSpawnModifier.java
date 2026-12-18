package dev.fweigel.sulfurcubesplus.backport.neoforge;

import com.mojang.serialization.MapCodec;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBackport;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeSpawnConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

public final class SulfurCubeSpawnModifier implements BiomeModifier {

    public static final SulfurCubeSpawnModifier INSTANCE = new SulfurCubeSpawnModifier();
    public static final MapCodec<SulfurCubeSpawnModifier> CODEC = MapCodec.unit(INSTANCE);

    private SulfurCubeSpawnModifier() {}

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        SulfurCubeSpawnConfig config = SulfurCubeSpawnConfig.INSTANCE;
        if (phase == Phase.ADD && config.enabled() && biome.is(Biomes.DRIPSTONE_CAVES)) {
            builder.getMobSpawnSettings().addSpawn(MobCategory.MONSTER, config.weight(),
                    new MobSpawnSettings.SpawnerData(SulfurCubeBackport.SULFUR_CUBE, config.minGroup(), config.maxGroup()));
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
