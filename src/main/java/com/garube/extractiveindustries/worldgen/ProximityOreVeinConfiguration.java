package com.garube.extractiveindustries.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Configuration for an ore vein that only spawns near an anchor block or tag.
 */
public record ProximityOreVeinConfiguration(
        List<Block> anchorBlocks,
        Optional<TagKey<Block>> anchorTag,
        BlockState oreState,
        Optional<BlockState> deepslateOreState,
        int minBlocks,
        int maxBlocks,
        int searchRadius,
        boolean undergroundOnly,
        boolean allowGravelOrDirtHost
) implements FeatureConfiguration {
    public ProximityOreVeinConfiguration(
            List<Block> anchorBlocks,
            Optional<TagKey<Block>> anchorTag,
            BlockState oreState,
            int minBlocks,
            int maxBlocks,
            int searchRadius,
            boolean undergroundOnly,
            boolean allowGravelOrDirtHost
    ) {
        this(anchorBlocks, anchorTag, oreState, Optional.empty(), minBlocks, maxBlocks, searchRadius, undergroundOnly, allowGravelOrDirtHost);
    }

    public static final Codec<ProximityOreVeinConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BuiltInRegistries.BLOCK.byNameCodec().listOf().fieldOf("anchor_blocks")
                            .forGetter(ProximityOreVeinConfiguration::anchorBlocks),
                    TagKey.codec(Registries.BLOCK).optionalFieldOf("anchor_tag")
                            .forGetter(ProximityOreVeinConfiguration::anchorTag),
                    BlockState.CODEC.fieldOf("ore_state").forGetter(ProximityOreVeinConfiguration::oreState),
                    BlockState.CODEC.optionalFieldOf("deepslate_ore_state").forGetter(ProximityOreVeinConfiguration::deepslateOreState),
                    Codec.INT.fieldOf("min_blocks").forGetter(ProximityOreVeinConfiguration::minBlocks),
                    Codec.INT.fieldOf("max_blocks").forGetter(ProximityOreVeinConfiguration::maxBlocks),
                    Codec.INT.fieldOf("search_radius").forGetter(ProximityOreVeinConfiguration::searchRadius),
                    Codec.BOOL.fieldOf("underground_only").forGetter(ProximityOreVeinConfiguration::undergroundOnly),
                    Codec.BOOL.fieldOf("allow_gravel_or_dirt_host").forGetter(ProximityOreVeinConfiguration::allowGravelOrDirtHost)
            ).apply(instance, ProximityOreVeinConfiguration::new)
    );
}
