package com.garube.extractiveindustries.client.textures.coloramp;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.client.textures.TextureHelper;
import com.garube.extractiveindustries.client.textures.TextureManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;

/**
 * Coloramp backed by a 256-entry lookup table, loaded from a coloramp PNG asset if present
 * or shaded linearly from a base RGB color.
 */
public class TabulatedColoramp implements Coloramp {
    private final int[] colors = new int[256];
    private final int meanRGB;

    public TabulatedColoramp(TextureManager tm, int meanRGB, String materialName) {
        this.meanRGB = meanRGB & 0xFFFFFF;
        String eiColoramp = ExtractiveIndustries.MODID + ":textures/coloramps/" + materialName + ".png";
        String miColoramp = "modern_industrialization:textures/coloramps/" + materialName + ".png";
        String asset = tm.hasAsset(eiColoramp) ? eiColoramp : (tm.hasAsset(miColoramp) ? miColoramp : null);
        if (asset != null) {
            try (NativeImage image = tm.getAssetAsTexture(asset)) {
                for (int i = 0; i < 256; i++) {
                    int abgr = image.getPixelRGBA(i, 0);
                    colors[i] = TextureHelper.toRGB(
                            TextureHelper.getR(abgr),
                            TextureHelper.getG(abgr),
                            TextureHelper.getB(abgr)
                    );
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to read coloramp " + asset, e);
            }
        } else {
            fillUniform();
        }
    }

    public TabulatedColoramp(int meanRGB) {
        this.meanRGB = meanRGB & 0xFFFFFF;
        fillUniform();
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
