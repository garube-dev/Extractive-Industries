package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.mixin.MultiNoiseBiomeSourceParameterListMixin;
import com.garube.extractiveindustries.registry.ModBiomes;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * Integrates the Salt Flat biome into Overworld climate parameter basins and provides its surface rules.
 */
public final class SaltFlatWorldGen {
    private static final long MIN_FLAT_DESERT_EROSION = Climate.quantizeCoord(0.45F);
    private static final long MAX_DRY_MANGROVE_HUMIDITY = Climate.quantizeCoord(-0.1F);
    private static final long MAX_ARID_DESERT_HUMIDITY = Climate.quantizeCoord(-0.35F);

    private SaltFlatWorldGen() {
    }

    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        var access = event.getServer().registryAccess();
        Optional<Registry<Biome>> biomesOpt = access.registry(Registries.BIOME);
        Optional<Registry<MultiNoiseBiomeSourceParameterList>> paramListsOpt =
                access.registry(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);
        if (biomesOpt.isEmpty() || paramListsOpt.isEmpty()) {
            return;
        }

        Registry<Biome> biomes = biomesOpt.get();
        if (!biomes.containsKey(ModBiomes.SALT_FLAT)) {
            return;
        }

        for (MultiNoiseBiomeSourceParameterList list : paramListsOpt.get()) {
            MultiNoiseBiomeSourceParameterListMixin accessor = (MultiNoiseBiomeSourceParameterListMixin) (Object) list;
            if (accessor.extractiveindustries$getPreset() == MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD) {
                accessor.extractiveindustries$setParameters(
                        injectSaltFlatBiomes(accessor.extractiveindustries$getParameters(), biomes.asLookup())
                );
            }
        }
    }

    public static Climate.ParameterList<Holder<Biome>> injectSaltFlatBiomes(
            Climate.ParameterList<Holder<Biome>> original,
            HolderGetter<Biome> biomes
    ) {
        Optional<Holder.Reference<Biome>> saltFlatOpt = biomes.get(ModBiomes.SALT_FLAT);
        if (saltFlatOpt.isEmpty()) {
            return original;
        }

        Holder<Biome> saltFlat = saltFlatOpt.get();
        List<Pair<Climate.ParameterPoint, Holder<Biome>>> updated = new ArrayList<>(original.values().size());
        for (Pair<Climate.ParameterPoint, Holder<Biome>> entry : original.values()) {
            Climate.ParameterPoint point = entry.getFirst();
            Holder<Biome> biome = entry.getSecond();
            if (shouldReplaceWithSaltFlat(point, biome)) {
                updated.add(Pair.of(point, saltFlat));
            } else {
                updated.add(entry);
            }
        }
        return new Climate.ParameterList<>(updated);
    }

    private static boolean shouldReplaceWithSaltFlat(Climate.ParameterPoint point, Holder<Biome> biome) {
        if (biome.is(Biomes.MANGROVE_SWAMP) && point.humidity().max() <= MAX_DRY_MANGROVE_HUMIDITY) {
            return true;
        }
        return biome.is(Biomes.DESERT)
                && point.erosion().min() >= MIN_FLAT_DESERT_EROSION
                && point.humidity().max() <= MAX_ARID_DESERT_HUMIDITY
                && point.weirdness().max() <= 0L;
    }

    public static SurfaceRules.RuleSource prependSaltFlatSurfaceRule(SurfaceRules.RuleSource original) {
        SurfaceRules.RuleSource saltState = SurfaceRules.state(ModBlocks.SALT.get().defaultBlockState());
        SurfaceRules.RuleSource saltFlatRule = SurfaceRules.ifTrue(
                SurfaceRules.abovePreliminarySurface(),
                SurfaceRules.ifTrue(
                        SurfaceRules.isBiome(ModBiomes.SALT_FLAT),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, saltState),
                                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, saltState),
                                SurfaceRules.ifTrue(SurfaceRules.DEEP_UNDER_FLOOR, saltState),
                                SurfaceRules.ifTrue(SurfaceRules.VERY_DEEP_UNDER_FLOOR, saltState)
                        )
                )
        );
        return SurfaceRules.sequence(saltFlatRule, original);
    }
}
