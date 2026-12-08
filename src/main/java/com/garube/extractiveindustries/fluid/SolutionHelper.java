package com.garube.extractiveindustries.fluid;

import com.garube.extractiveindustries.materials.Material;
import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.materials.property.MaterialProperty;
import com.garube.extractiveindustries.registry.ModDataComponents;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;

/**
 * Lookup and construction helpers for dissolving salts into 1L aqueous solution stacks and buckets.
 */
public final class SolutionHelper {
    public record SaltSolute(String saltId, int millimolar) {}

    private static volatile @Nullable Map<Item, SaltSolute> saltItemCache;

    private SolutionHelper() {
    }

    public static Optional<SaltSolute> getSaltSolute(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(getSaltItemMap().get(stack.getItem()));
    }

    public static boolean isSaltSolute(ItemStack stack) {
        return getSaltSolute(stack).isPresent();
    }

    private static Map<Item, SaltSolute> getSaltItemMap() {
        Map<Item, SaltSolute> cache = saltItemCache;
        if (cache == null) {
            Map<Item, SaltSolute> built = new HashMap<>();
            for (MaterialRegistry.RegisteredItemEntry entry : MaterialRegistry.getRegisteredItems()) {
                if (!entry.isSalt()) {
                    continue;
                }
                if (entry.partKey().equals(EiParts.DUST.key())) {
                    built.put(entry.item().get(), new SaltSolute(entry.materialName(), SolutionData.DUST_MILLIMOLAR));
                } else if (entry.partKey().equals(EiParts.TINY_DUST.key())) {
                    built.put(entry.item().get(), new SaltSolute(entry.materialName(), SolutionData.TINY_DUST_MILLIMOLAR));
                }
            }
            built.put(ModItems.SALT_DUST.get(), new SaltSolute("sodium_chloride", SolutionData.DUST_MILLIMOLAR));
            built.put(ModItems.POTASSIUM_SALT_DUST.get(), new SaltSolute("potassium_chloride", SolutionData.DUST_MILLIMOLAR));
            cache = Map.copyOf(built);
            saltItemCache = cache;
        }
        return cache;
    }

    public static SolutionData getSolution(FluidStack stack) {
        if (stack.isEmpty()) {
            return SolutionData.EMPTY;
        }
        return stack.getOrDefault(ModDataComponents.SOLUTION.get(), SolutionData.EMPTY);
    }

    public static SolutionData getSolution(ItemStack stack) {
        if (stack.isEmpty()) {
            return SolutionData.EMPTY;
        }
        return stack.getOrDefault(ModDataComponents.SOLUTION.get(), SolutionData.EMPTY);
    }

    public static FluidStack createSolutionFluid(SolutionData data, int amount) {
        if (amount <= 0) {
            return FluidStack.EMPTY;
        }
        FluidStack stack = new FluidStack(ModFluids.SOLUTION.get(), amount);
        if (data != null && !data.isEmpty()) {
            stack.set(ModDataComponents.SOLUTION.get(), data);
        }
        return stack;
    }

    public static ItemStack createSolutionBucket(SolutionData data) {
        ItemStack stack = new ItemStack(ModItems.SOLUTION_BUCKET.get());
        if (data != null && !data.isEmpty()) {
            stack.set(ModDataComponents.SOLUTION.get(), data);
        }
        return stack;
    }

    public static String formatSaltName(String saltId) {
        Material material = MaterialRegistry.getNullableMaterial(saltId);
        if (material != null) {
            return material.englishName;
        }
        String[] parts = saltId.split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            if (part.length() > 1) {
                sb.append(part.substring(1).toLowerCase(Locale.ROOT));
            }
        }
        return sb.isEmpty() ? saltId : sb.toString();
    }

    public static @Nullable String getChemicalFormula(String saltId) {
        Material material = MaterialRegistry.getNullableMaterial(saltId);
        return material != null ? material.get(MaterialProperty.CHEMICAL_FORMULA) : null;
    }

    public static int getSaltRgb(String saltId) {
        Material material = MaterialRegistry.getNullableMaterial(saltId);
        if (material != null) {
            int[] gradient = material.get(MaterialProperty.GRADIENT_COLORS);
            if (gradient != null && gradient.length > 0) {
                return gradient[gradient.length / 2] & 0xFFFFFF;
            }
            Integer meanRgb = material.get(MaterialProperty.MEAN_RGB);
            if (meanRgb != null && meanRgb != 0) {
                return meanRgb & 0xFFFFFF;
            }
        }
        return 0xFFFFFF;
    }

    public static int defaultBucketVolume() {
        return FluidType.BUCKET_VOLUME;
    }
}
