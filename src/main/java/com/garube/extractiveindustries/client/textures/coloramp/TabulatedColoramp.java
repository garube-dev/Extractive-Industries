package com.garube.extractiveindustries.client.textures.coloramp;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.client.textures.TextureHelper;
import com.garube.extractiveindustries.client.textures.TextureManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import org.jetbrains.annotations.Nullable;

/**
 * Coloramp backed by a 256-entry lookup table, loaded from a gradient_maps or coloramps PNG asset
 * if present, interpolated across explicit gradient color stops, or shaded uniformly from a mean RGB.
 */
public class TabulatedColoramp implements Coloramp {
    private final int[] colors = new int[256];
    private final int meanRGB;

    public TabulatedColoramp(TextureManager tm, int meanRGB, String colorampName) {
        this(tm, meanRGB, null, colorampName);
    }

    public TabulatedColoramp(
            TextureManager tm,
            int meanRGB,
            int @Nullable [] gradientStops,
            @Nullable String colorampName
    ) {
        String asset = findGradientAsset(tm, colorampName);
        if (asset != null) {
            try (NativeImage image = tm.getAssetAsTexture(asset)) {
                int width = Math.max(1, image.getWidth());
                for (int i = 0; i < 256; i++) {
                    int x = width == 256 ? i : Math.min(width - 1, (i * width) / 256);
                    int abgr = image.getPixelRGBA(x, 0);
                    colors[i] = TextureHelper.toRGB(
                            TextureHelper.getR(abgr),
                            TextureHelper.getG(abgr),
                            TextureHelper.getB(abgr)
                    );
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to read gradient map " + asset, e);
            }
            this.meanRGB = (meanRGB & 0xFFFFFF) != 0 ? (meanRGB & 0xFFFFFF) : colors[128];
        } else if (gradientStops != null && gradientStops.length > 0) {
            fillFromStops(gradientStops);
            this.meanRGB = (meanRGB & 0xFFFFFF) != 0 ? (meanRGB & 0xFFFFFF) : colors[128];
        } else {
            this.meanRGB = meanRGB & 0xFFFFFF;
            fillUniform();
        }
    }

    public TabulatedColoramp(int meanRGB) {
        this.meanRGB = meanRGB & 0xFFFFFF;
        fillUniform();
    }

    public TabulatedColoramp(int[] gradientStops) {
        if (gradientStops.length == 0) {
            throw new IllegalArgumentException("Gradient stops must not be empty");
        }
        fillFromStops(gradientStops);
        this.meanRGB = colors[128];
    }

    private static @Nullable String findGradientAsset(TextureManager tm, @Nullable String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String[] candidates = {
                ExtractiveIndustries.MODID + ":textures/gradient_maps/" + name + ".png",
                ExtractiveIndustries.MODID + ":textures/coloramps/" + name + ".png",
                "modern_industrialization:textures/gradient_maps/" + name + ".png",
                "modern_industrialization:textures/coloramps/" + name + ".png"
        };
        for (String candidate : candidates) {
            if (tm.hasAsset(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private void fillFromStops(int[] stops) {
        if (stops.length == 1) {
            int single = stops[0] & 0xFFFFFF;
            int r = TextureHelper.getRrgb(single);
            int g = TextureHelper.getGrgb(single);
            int b = TextureHelper.getBrgb(single);
            for (int i = 0; i < 256; i++) {
                colors[i] = TextureHelper.toRGB((r * i) / 255, (g * i) / 255, (b * i) / 255);
            }
            return;
        }
        for (int i = 0; i < 256; i++) {
            double t = i / 255.0;
            double scaled = t * (stops.length - 1);
            int idx = Math.min(stops.length - 2, (int) Math.floor(scaled));
            double localT = scaled - idx;
            int c0 = stops[idx] & 0xFFFFFF;
            int c1 = stops[idx + 1] & 0xFFFFFF;
            int r = (int) Math.round(TextureHelper.getRrgb(c0) * (1.0 - localT) + TextureHelper.getRrgb(c1) * localT);
            int g = (int) Math.round(TextureHelper.getGrgb(c0) * (1.0 - localT) + TextureHelper.getGrgb(c1) * localT);
            int b = (int) Math.round(TextureHelper.getBrgb(c0) * (1.0 - localT) + TextureHelper.getBrgb(c1) * localT);
            colors[i] = TextureHelper.toRGB(r, g, b);
        }
    }

    private void fillUniform() {
        int r = TextureHelper.getRrgb(meanRGB);
        int g = TextureHelper.getGrgb(meanRGB);
        int b = TextureHelper.getBrgb(meanRGB);
        for (int i = 0; i < 256; i++) {
            colors[i] = TextureHelper.toRGB((r * i) / 255, (g * i) / 255, (b * i) / 255);
        }
    }

    @Override
    public int getRGB(double luminance) {
        int index = Math.clamp((int) Math.round(luminance * 255.0), 0, 255);
        return colors[index];
    }

    @Override
    public int getMeanRGB() {
        return meanRGB;
    }
}
