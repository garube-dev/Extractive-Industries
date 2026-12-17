package com.garube.extractiveindustries.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Configuration for a weighted multi-ore geological vein / deposit system
 * containing primary host ores, secondary companion ores, trace ores, and optional gangue accents.
 */
public record GeologicalVeinConfiguration(
        int minBlocks,
        int maxBlocks,
        int horizontalRadius,
        int verticalRadius,
        HostMode hostMode,
        int primaryWeight,
        List<OreEntry> primaryOres,
        int secondaryWeight,
        List<OreEntry> secondaryOres,
        int traceWeight,
        List<OreEntry> traceOres,
        int gangueWeight,
        List<OreEntry> gangueOres
) implements FeatureConfiguration {

    public GeologicalVeinConfiguration {
        primaryOres = List.copyOf(primaryOres);
        secondaryOres = List.copyOf(secondaryOres);
        traceOres = List.copyOf(traceOres);
        gangueOres = List.copyOf(gangueOres);
    }

    public static final Codec<GeologicalVeinConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("min_blocks").forGetter(GeologicalVeinConfiguration::minBlocks),
                    Codec.INT.fieldOf("max_blocks").forGetter(GeologicalVeinConfiguration::maxBlocks),
                    Codec.INT.fieldOf("horizontal_radius").forGetter(GeologicalVeinConfiguration::horizontalRadius),
                    Codec.INT.fieldOf("vertical_radius").forGetter(GeologicalVeinConfiguration::verticalRadius),
                    HostMode.CODEC.optionalFieldOf("host_mode", HostMode.STONE_OR_DEEPSLATE)
                            .forGetter(GeologicalVeinConfiguration::hostMode),
                    Codec.INT.fieldOf("primary_weight").forGetter(GeologicalVeinConfiguration::primaryWeight),
                    OreEntry.CODEC.listOf().fieldOf("primary_ores").forGetter(GeologicalVeinConfiguration::primaryOres),
                    Codec.INT.optionalFieldOf("secondary_weight", 0)
                            .forGetter(GeologicalVeinConfiguration::secondaryWeight),
                    OreEntry.CODEC.listOf().optionalFieldOf("secondary_ores", List.of())
                            .forGetter(GeologicalVeinConfiguration::secondaryOres),
                    Codec.INT.optionalFieldOf("trace_weight", 0)
                            .forGetter(GeologicalVeinConfiguration::traceWeight),
                    OreEntry.CODEC.listOf().optionalFieldOf("trace_ores", List.of())
                            .forGetter(GeologicalVeinConfiguration::traceOres),
                    Codec.INT.optionalFieldOf("gangue_weight", 0)
                            .forGetter(GeologicalVeinConfiguration::gangueWeight),
                    OreEntry.CODEC.listOf().optionalFieldOf("gangue_ores", List.of())
                            .forGetter(GeologicalVeinConfiguration::gangueOres)
            ).apply(instance, GeologicalVeinConfiguration::new)
    );

    public enum HostMode implements StringRepresentable {
        STONE_OR_DEEPSLATE,
        SEDIMENTARY,
        SUBSOIL_LATERITE;

        public static final Codec<HostMode> CODEC = StringRepresentable.fromEnum(HostMode::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public record OreEntry(
            BlockState stoneState,
            Optional<BlockState> deepslateState,
            int weight
    ) {
        public OreEntry(BlockState stoneState, int weight) {
            this(stoneState, Optional.empty(), weight);
        }

        public OreEntry(BlockState stoneState, BlockState deepslateState, int weight) {
            this(stoneState, Optional.of(deepslateState), weight);
        }

        public BlockState stateFor(boolean deepslate) {
            return deepslate ? deepslateState.orElse(stoneState) : stoneState;
        }

        public static final Codec<OreEntry> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        BlockState.CODEC.fieldOf("stone_state").forGetter(OreEntry::stoneState),
                        BlockState.CODEC.optionalFieldOf("deepslate_state").forGetter(OreEntry::deepslateState),
                        Codec.INT.optionalFieldOf("weight", 1).forGetter(OreEntry::weight)
                ).apply(instance, OreEntry::new)
        );
    }
}
