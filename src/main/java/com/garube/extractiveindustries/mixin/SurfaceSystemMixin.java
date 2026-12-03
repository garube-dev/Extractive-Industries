package com.garube.extractiveindustries.mixin;

import com.garube.extractiveindustries.registry.ModBiomes;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.worldgen.SaltFlatWorldGen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.SurfaceSystem;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SurfaceSystem.class)
public class SurfaceSystemMixin {
    @Shadow
    @Final
    private BlockState defaultBlock;

    @ModifyVariable(method = "buildSurface", at = @At("HEAD"), argsOnly = true)
    private SurfaceRules.RuleSource extractiveindustries$prependSaltFlatSurface(SurfaceRules.RuleSource ruleSource) {
        if (this.defaultBlock.is(Blocks.STONE)) {
            return SaltFlatWorldGen.prependOverworldSurfaceRules(ruleSource);
        }
        if (this.defaultBlock.is(Blocks.NETHERRACK)) {
            return SaltFlatWorldGen.prependNetherSaltFlatSurfaceRule(ruleSource);
        }
        return ruleSource;
    }

    @Inject(method = "buildSurface", at = @At("TAIL"))
    private void extractiveindustries$drySaltFlatBasins(
            RandomState randomState,
            BiomeManager biomeManager,
            Registry<Biome> biomes,
            boolean useLegacyRandomSource,
            WorldGenerationContext context,
            ChunkAccess chunk,
            NoiseChunk noiseChunk,
            SurfaceRules.RuleSource ruleSource,
            CallbackInfo ci
    ) {
        if (this.defaultBlock.is(Blocks.NETHERRACK) && biomes.containsKey(ModBiomes.NETHER_SALT_FLAT)) {
            ChunkPos chunkPos = chunk.getPos();
            int minX = chunkPos.getMinBlockX();
            int minZ = chunkPos.getMinBlockZ();
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    int x = minX + dx;
                    int z = minZ + dz;
                    if (biomeManager.getBiome(cursor.set(x, 40, z)).is(ModBiomes.NETHER_SALT_FLAT)) {
                        SaltFlatWorldGen.shapeNetherSaltFlatColumn(chunk, x, z);
                    }
                }
            }
            return;
        }
        boolean hasSaltFlat = biomes.containsKey(ModBiomes.SALT_FLAT);
        boolean hasOilSands = biomes.containsKey(ModBiomes.OIL_SANDS);
        if (!this.defaultBlock.is(Blocks.STONE) || (!hasSaltFlat && !hasOilSands)) {
            return;
        }

        ChunkPos chunkPos = chunk.getPos();
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockState saltState = ModBlocks.HALITE.get().defaultBlockState();

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = minX + dx;
                int z = minZ + dz;
                int topY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, dx, dz);
                Holder<Biome> biome = biomeManager.getBiome(cursor.set(x, useLegacyRandomSource ? 0 : topY + 1, z));
                if (hasOilSands && biome.is(ModBiomes.OIL_SANDS)) {
                    SaltFlatWorldGen.shapeOilSandsColumn(chunk, x, z, topY);
                    continue;
                }
                if (!hasSaltFlat || !biome.is(ModBiomes.SALT_FLAT)) {
                    continue;
                }

                // Replace shallow sea-level aquifer water in flat basins with a dry salt crust.
                if (topY >= 58 && topY <= 64 && chunk.getBlockState(cursor.set(x, topY, z)).is(Blocks.WATER)) {
                    for (int y = topY; y >= 58; y--) {
                        cursor.set(x, y, z);
                        if (!chunk.getBlockState(cursor).is(Blocks.WATER)) {
                            break;
                        }
                        chunk.setBlockState(cursor, saltState, false);
                    }
                }
            }
        }
    }
}
