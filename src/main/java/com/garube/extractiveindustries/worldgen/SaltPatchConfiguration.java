package com.garube.extractiveindustries.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Configuration for irregular surface salt-sand patches in Overworld Salt Flats.
 */
public record SaltPatchConfiguration(
        BlockState patchBlock,
        int minRadius,
        int maxRadius,
        int depth
) implements FeatureConfiguration {
    public static final Codec<SaltPatchConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BlockState.CODEC.fieldOf("patch_block").forGetter(SaltPatchConfiguration::patchBlock),
                    Codec.intRange(1, 12).fieldOf("min_radius").forGetter(SaltPatchConfiguration::minRadius),
                    Codec.intRange(1, 12).fieldOf("max_radius").forGetter(SaltPatchConfiguration::maxRadius),
                    Codec.intRange(1, 4).fieldOf("depth").forGetter(SaltPatchConfiguration::depth)
            ).apply(instance, SaltPatchConfiguration::new)
    );
}
