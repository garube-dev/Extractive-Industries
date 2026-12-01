package com.garube.extractiveindustries.mixin;

import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.core.Holder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MultiNoiseBiomeSourceParameterList.class)
public interface MultiNoiseBiomeSourceParameterListMixin {
    @Accessor("preset")
    MultiNoiseBiomeSourceParameterList.Preset extractiveindustries$getPreset();

    @Accessor("parameters")
    Climate.ParameterList<Holder<Biome>> extractiveindustries$getParameters();

    @Accessor("parameters")
    @Mutable
    void extractiveindustries$setParameters(Climate.ParameterList<Holder<Biome>> parameters);
}
