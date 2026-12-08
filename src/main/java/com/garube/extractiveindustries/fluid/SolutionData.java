package com.garube.extractiveindustries.fluid;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * Immutable solute composition attached to aqueous solution {@link FluidStack}s and solution buckets.
 * Concentrations are stored in millimolar (mM, i.e. mmol/L), normalized to a 1L (1000 mB) water bucket.
 */
public record SolutionData(Map<String, Integer> solutes) {
    public static final int TINY_DUST_MILLIMOLAR = 100;
    public static final int DUST_MILLIMOLAR = 900;
    public static final int BASE_WATER_TINT = 0xFF3F76E4;

    public static final SolutionData EMPTY = new SolutionData(Map.of());

    public static final Codec<SolutionData> CODEC = Codec.unboundedMap(Codec.STRING, ExtraCodecs.POSITIVE_INT)
            .xmap(SolutionData::of, SolutionData::solutes);

    public static final StreamCodec<ByteBuf, SolutionData> STREAM_CODEC =
            ByteBufCodecs.map(
                    size -> new TreeMap<String, Integer>(),
                    ByteBufCodecs.STRING_UTF8,
                    ByteBufCodecs.VAR_INT
            ).map(SolutionData::of, data -> new TreeMap<>(data.solutes()));

    private static final DecimalFormat AMOUNT_FORMAT = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    public SolutionData {
        TreeMap<String, Integer> normalized = new TreeMap<>();
        if (solutes != null) {
            for (Map.Entry<String, Integer> entry : solutes.entrySet()) {
                String saltId = entry.getKey();
                Integer millimolar = entry.getValue();
                if (saltId != null && !saltId.isBlank() && millimolar != null && millimolar > 0) {
                    normalized.merge(saltId, millimolar, SolutionData::safeAdd);
                }
            }
        }
        solutes = Collections.unmodifiableSortedMap(normalized);
    }

    public static SolutionData of(Map<String, Integer> solutes) {
        if (solutes == null || solutes.isEmpty()) {
            return EMPTY;
        }
        SolutionData data = new SolutionData(solutes);
        return data.isEmpty() ? EMPTY : data;
    }

    public boolean isEmpty() {
        return solutes.isEmpty();
    }

    public int millimolar(String saltId) {
        return solutes.getOrDefault(saltId, 0);
    }

    public int totalMillimolar() {
        int total = 0;
        for (int millimolar : solutes.values()) {
            total = safeAdd(total, millimolar);
        }
        return total;
    }

    public double millimolesInVolume(String saltId, int millibuckets) {
        return millimolar(saltId) * (millibuckets / (double) FluidType.BUCKET_VOLUME);
    }

    public SolutionData withAdded(String saltId, int millimolar) {
        if (millimolar <= 0 || saltId == null || saltId.isBlank()) {
            return this;
        }
        TreeMap<String, Integer> next = new TreeMap<>(solutes);
        next.merge(saltId, millimolar, SolutionData::safeAdd);
        return new SolutionData(next);
    }

    public SolutionData withAddedAll(Map<String, Integer> additions) {
        if (additions == null || additions.isEmpty()) {
            return this;
        }
        TreeMap<String, Integer> next = new TreeMap<>(solutes);
        for (Map.Entry<String, Integer> entry : additions.entrySet()) {
            if (entry.getKey() != null && !entry.getKey().isBlank() && entry.getValue() != null && entry.getValue() > 0) {
                next.merge(entry.getKey(), entry.getValue(), SolutionData::safeAdd);
            }
        }
        return next.isEmpty() ? EMPTY : new SolutionData(next);
    }

    public int computeTintColor() {
        if (solutes.isEmpty()) {
            return BASE_WATER_TINT;
        }
        long weightedR = 0;
        long weightedG = 0;
        long weightedB = 0;
        long totalWeight = 0;
        for (Map.Entry<String, Integer> entry : solutes.entrySet()) {
            int saltRgb = SolutionHelper.getSaltRgb(entry.getKey());
            int millimolar = entry.getValue();
            weightedR += (long) ((saltRgb >> 16) & 0xFF) * millimolar;
            weightedG += (long) ((saltRgb >> 8) & 0xFF) * millimolar;
            weightedB += (long) (saltRgb & 0xFF) * millimolar;
            totalWeight += millimolar;
        }
        if (totalWeight <= 0) {
            return BASE_WATER_TINT;
        }
        double soluteR = weightedR / (double) totalWeight;
        double soluteG = weightedG / (double) totalWeight;
        double soluteB = weightedB / (double) totalWeight;

        // Stronger visual tint as concentration grows toward 3600 mM, while staying recognizably aqueous.
        double blend = Math.min(0.65, 0.15 + (totalWeight / 3600.0) * 0.50);
        int baseR = (BASE_WATER_TINT >> 16) & 0xFF;
        int baseG = (BASE_WATER_TINT >> 8) & 0xFF;
        int baseB = BASE_WATER_TINT & 0xFF;

        int r = Math.clamp((int) Math.round(baseR * (1.0 - blend) + soluteR * blend), 0, 255);
        int g = Math.clamp((int) Math.round(baseG * (1.0 - blend) + soluteG * blend), 0, 255);
        int b = Math.clamp((int) Math.round(baseB * (1.0 - blend) + soluteB * blend), 0, 255);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public Component getFluidDisplayName() {
        if (solutes.isEmpty()) {
            return Component.translatable("fluid.extractiveindustries.solution");
        }
        if (solutes.size() == 1) {
            String saltId = solutes.keySet().iterator().next();
            return Component.literal(SolutionHelper.formatSaltName(saltId) + " Solution");
        }
        if (solutes.size() == 2) {
            var it = solutes.keySet().iterator();
            String first = SolutionHelper.formatSaltName(it.next());
            String second = SolutionHelper.formatSaltName(it.next());
            return Component.literal(first + " & " + second + " Solution");
        }
        return Component.translatable("fluid.extractiveindustries.mixed_solution");
    }

    public Component getBucketDisplayName() {
        if (solutes.isEmpty()) {
            return Component.translatable("item.extractiveindustries.solution_bucket");
        }
        if (solutes.size() == 1) {
            String saltId = solutes.keySet().iterator().next();
            return Component.literal(SolutionHelper.formatSaltName(saltId) + " Solution Bucket");
        }
        if (solutes.size() == 2) {
            var it = solutes.keySet().iterator();
            String first = SolutionHelper.formatSaltName(it.next());
            String second = SolutionHelper.formatSaltName(it.next());
            return Component.literal(first + " & " + second + " Solution Bucket");
        }
        return Component.translatable("item.extractiveindustries.mixed_solution_bucket");
    }

    public void appendTooltips(FluidStack stack, List<Component> tooltip) {
        if (solutes.isEmpty()) {
            return;
        }
        int volume = stack.isEmpty() ? FluidType.BUCKET_VOLUME : stack.getAmount();
        for (Map.Entry<String, Integer> entry : solutes.entrySet()) {
            String saltId = entry.getKey();
            int millimolar = entry.getValue();
            String saltName = SolutionHelper.formatSaltName(saltId);
            String formula = SolutionHelper.getChemicalFormula(saltId);
            String label = formula != null && !formula.equals(saltName)
                    ? saltName + " (" + formula + ")"
                    : saltName;
            String amountText = volume == FluidType.BUCKET_VOLUME
                    ? millimolar + " mM"
                    : AMOUNT_FORMAT.format(millimolesInVolume(saltId, volume)) + " mmol (" + millimolar + " mM)";
            tooltip.add(Component.literal(label + ": " + amountText).withStyle(ChatFormatting.AQUA));
        }
    }

    private static int safeAdd(int a, int b) {
        long sum = (long) a + (long) b;
        return sum >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) sum;
    }
}
