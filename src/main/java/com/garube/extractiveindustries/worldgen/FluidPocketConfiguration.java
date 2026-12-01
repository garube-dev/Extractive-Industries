package com.garube.extractiveindustries.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Configuration for underground fluid/gas pocket reservoirs, with an optional gas cap
 * covering the upper dome of deep oil pockets and an optional satellite pocket
 * (such as uncommon helium veins near natural gas).
 */
public record FluidPocketConfiguration(
        BlockState fluidBlock,
        Optional<BlockState> gasCapBlock,
        int minRadiusXZ,
        int maxRadiusXZ,
        int minRadiusY,
        int maxRadiusY,
        Optional<SatelliteConfig> satellite
) implements FeatureConfiguration {
    public record SatelliteConfig(
            BlockState fluidBlock,
            float chance,
            int minRadiusXZ,
            int maxRadiusXZ,
            int minRadiusY,
            int maxRadiusY,
            int minGap,
            int maxGap
    ) {
        public static final Codec<SatelliteConfig> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        BlockState.CODEC.fieldOf("fluid_block").forGetter(SatelliteConfig::fluidBlock),
                        Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(SatelliteConfig::chance),
                        Codec.intRange(2, 16).fieldOf("min_radius_xz").forGetter(SatelliteConfig::minRadiusXZ),
                        Codec.intRange(2, 16).fieldOf("max_radius_xz").forGetter(SatelliteConfig::maxRadiusXZ),
                        Codec.intRange(1, 12).fieldOf("min_radius_y").forGetter(SatelliteConfig::minRadiusY),
                        Codec.intRange(1, 12).fieldOf("max_radius_y").forGetter(SatelliteConfig::maxRadiusY),
                        Codec.intRange(1, 24).fieldOf("min_gap").forGetter(SatelliteConfig::minGap),
                        Codec.intRange(1, 24).fieldOf("max_gap").forGetter(SatelliteConfig::maxGap)
                ).apply(instance, SatelliteConfig::new)
        );
    }

    public static final Codec<FluidPocketConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BlockState.CODEC.fieldOf("fluid_block").forGetter(FluidPocketConfiguration::fluidBlock),
                    BlockState.CODEC.optionalFieldOf("gas_cap_block").forGetter(FluidPocketConfiguration::gasCapBlock),
                    Codec.intRange(2, 28).fieldOf("min_radius_xz").forGetter(FluidPocketConfiguration::minRadiusXZ),
                    Codec.intRange(2, 28).fieldOf("max_radius_xz").forGetter(FluidPocketConfiguration::maxRadiusXZ),
                    Codec.intRange(1, 20).fieldOf("min_radius_y").forGetter(FluidPocketConfiguration::minRadiusY),
                    Codec.intRange(1, 20).fieldOf("max_radius_y").forGetter(FluidPocketConfiguration::maxRadiusY),
                    SatelliteConfig.CODEC.optionalFieldOf("satellite").forGetter(FluidPocketConfiguration::satellite)
            ).apply(instance, FluidPocketConfiguration::new)
    );

    public FluidPocketConfiguration(
            BlockState fluidBlock,
            int minRadiusXZ,
            int maxRadiusXZ,
            int minRadiusY,
            int maxRadiusY
    ) {
        this(fluidBlock, Optional.empty(), minRadiusXZ, maxRadiusXZ, minRadiusY, maxRadiusY, Optional.empty());
    }

    public FluidPocketConfiguration(
            BlockState fluidBlock,
            Optional<BlockState> gasCapBlock,
            int minRadiusXZ,
            int maxRadiusXZ,
            int minRadiusY,
            int maxRadiusY
    ) {
        this(fluidBlock, gasCapBlock, minRadiusXZ, maxRadiusXZ, minRadiusY, maxRadiusY, Optional.empty());
    }
}
