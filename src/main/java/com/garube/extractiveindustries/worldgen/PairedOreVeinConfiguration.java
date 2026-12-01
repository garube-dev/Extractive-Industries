package com.garube.extractiveindustries.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Configuration for two ores that always generate intertwined within the same large vein.
 */
public record PairedOreVeinConfiguration(
        BlockState primaryOre,
        BlockState secondaryOre,
        int minBlocks,
        int maxBlocks,
        int radius
) implements FeatureConfiguration {
    public static final Codec<PairedOreVeinConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BlockState.CODEC.fieldOf("primary_ore").forGetter(PairedOreVeinConfiguration::primaryOre),
                    BlockState.CODEC.fieldOf("secondary_ore").forGetter(PairedOreVeinConfiguration::secondaryOre),
                    Codec.INT.fieldOf("min_blocks").forGetter(PairedOreVeinConfiguration::minBlocks),
                    Codec.INT.fieldOf("max_blocks").forGetter(PairedOreVeinConfiguration::maxBlocks),
                    Codec.INT.fieldOf("radius").forGetter(PairedOreVeinConfiguration::radius)
            ).apply(instance, PairedOreVeinConfiguration::new)
    );
}
