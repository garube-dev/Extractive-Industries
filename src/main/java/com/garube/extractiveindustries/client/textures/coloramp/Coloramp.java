package com.garube.extractiveindustries.client.textures.coloramp;

import com.mojang.blaze3d.platform.NativeImage;

/**
 * Maps grayscale pixel luminance [0.0, 1.0] to a 24-bit RGB color palette.
 */
public interface Coloramp {
    int getRGB(double luminance);

    int getMeanRGB();

    default NativeImage bakeAsImage() {
        NativeImage image = new NativeImage(256, 256, true);
        for (int i = 0; i < 256; i++) {
            int rgb = getRGB(i / 255.0);
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            int abgr = (255 << 24) | (b << 16) | (g << 8) | r;
            for (int j = 0; j < 256; j++) {
                image.setPixelRGBA(i, j, abgr);
            }
        }
        return image;
    }
}
