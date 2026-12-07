package com.garube.extractiveindustries.client.textures;

import com.garube.extractiveindustries.client.textures.coloramp.Coloramp;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.Arrays;
import java.util.List;

/**
 * Pixel-level NativeImage manipulation helpers modeled after Modern Industrialization's texture pipeline.
 */
public final class TextureHelper {
    private TextureHelper() {
    }

    public static void colorize(NativeImage image, Coloramp coloramp) {
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                int color = image.getPixelRGBA(x, y);
                int alpha = getA(color);
                if (alpha == 0) {
                    continue;
                }
                double luminance = getLuminance(color);
                int rgb = coloramp.getRGB(luminance);
                image.setPixelRGBA(x, y, fromArgb(alpha, getRrgb(rgb), getGrgb(rgb), getBrgb(rgb)));
            }
        }
    }

    public static void setAlpha(NativeImage image, int alpha) {
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                int color = image.getPixelRGBA(x, y);
                image.setPixelRGBA(x, y, fromArgb(alpha, getR(color), getG(color), getB(color)));
            }
        }
    }

    public static double getLuminance(int abgr) {
        return (0.2126 * getR(abgr) + 0.7152 * getG(abgr) + 0.0722 * getB(abgr)) / 255.0;
    }

    public static int toRGB(int r, int g, int b) {
        return ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    public static int getRrgb(int rgb) {
        return (rgb >> 16) & 0xFF;
    }

    public static int getGrgb(int rgb) {
        return (rgb >> 8) & 0xFF;
    }

    public static int getBrgb(int rgb) {
        return rgb & 0xFF;
    }

    public static void adjustDimensions(List<NativeImage> images) {
        int maxWidth = 0;
        int maxHeight = 0;
        for (NativeImage image : images) {
            maxWidth = Math.max(maxWidth, image.getWidth());
            maxHeight = Math.max(maxHeight, image.getHeight());
        }

        for (int idx = 0; idx < images.size(); idx++) {
            NativeImage image = images.get(idx);
            if (maxWidth % image.getWidth() != 0 || maxHeight % image.getHeight() != 0) {
                throw new IllegalArgumentException(String.format(
                        "Mismatched dimensions, cannot adjust. Max: (%d, %d). Current: (%d, %d).",
                        maxWidth, maxHeight, image.getWidth(), image.getHeight()
                ));
            }
            int wFactor = maxWidth / image.getWidth();
            int hFactor = maxHeight / image.getHeight();
            if (wFactor == 1 && hFactor == 1) {
                continue;
            }
            NativeImage resized = new NativeImage(maxWidth, maxHeight, false);
            for (int x = 0; x < maxWidth; x++) {
                for (int y = 0; y < maxHeight; y++) {
                    resized.setPixelRGBA(x, y, image.getPixelRGBA(x / wFactor, y / hFactor));
                }
            }
            images.set(idx, resized);
        }
    }

    public static NativeImage blend(NativeImage originalSource, NativeImage originalTop) {
        List<NativeImage> images = Arrays.asList(originalSource, originalTop);
        adjustDimensions(images);
        NativeImage source = images.get(0);
        NativeImage top = images.get(1);

        NativeImage output = new NativeImage(source.getWidth(), source.getHeight(), false);
        try {
            for (int x = 0; x < source.getWidth(); x++) {
                for (int y = 0; y < source.getHeight(); y++) {
                    int sourceColor = source.getPixelRGBA(x, y);
                    int topColor = top.getPixelRGBA(x, y);
                    double alphaSource = getA(sourceColor) / 255.0;
                    double alphaTop = getA(topColor) / 255.0;
                    double alphaOut = alphaTop + alphaSource * (1.0 - alphaTop);
                    if (alphaOut <= 0.0) {
                        output.setPixelRGBA(x, y, 0);
                        continue;
                    }
                    int r = blendChannel(getR(sourceColor), getR(topColor), alphaSource, alphaTop, alphaOut);
                    int g = blendChannel(getG(sourceColor), getG(topColor), alphaSource, alphaTop, alphaOut);
                    int b = blendChannel(getB(sourceColor), getB(topColor), alphaSource, alphaTop, alphaOut);
                    output.setPixelRGBA(x, y, fromArgb((int) (alphaOut * 255.0), r, g, b));
                }
            }
        } finally {
            if (source != originalSource) {
                source.close();
            }
            if (top != originalTop) {
                top.close();
            }
        }
        return output;
    }

    private static int blendChannel(int src, int top, double alphaSrc, double alphaTop, double alphaOut) {
        return Math.clamp((int) ((top * alphaTop + src * alphaSrc * (1.0 - alphaTop)) / alphaOut), 0, 255);
    }

    public static void flip(NativeImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int[][] flipped = new int[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                flipped[x][height - y - 1] = image.getPixelRGBA(x, y);
            }
        }
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setPixelRGBA(x, y, flipped[x][y]);
            }
        }
    }

    public static NativeImage copy(NativeImage image) {
        NativeImage copy = new NativeImage(image.getWidth(), image.getHeight(), true);
        copy.copyFrom(image);
        return copy;
    }

    public static int getA(int abgr) {
        return (abgr >> 24) & 0xFF;
    }

    public static int getR(int abgr) {
        return abgr & 0xFF;
    }

    public static int getG(int abgr) {
        return (abgr >> 8) & 0xFF;
    }

    public static int getB(int abgr) {
        return (abgr >> 16) & 0xFF;
    }

    public static void doubleIngot(NativeImage image) {
        NativeImage lowerIngot = new NativeImage(image.getWidth(), image.getHeight(), true);
        lowerIngot.copyFrom(image);
        int shiftDown = lowerIngot.getHeight() * 2 / 16;
        for (int x = 0; x < lowerIngot.getWidth(); x++) {
            for (int y = lowerIngot.getHeight(); y-- > 0;) {
                if (y >= shiftDown) {
                    lowerIngot.setPixelRGBA(x, y, lowerIngot.getPixelRGBA(x, y - shiftDown));
                } else {
                    lowerIngot.setPixelRGBA(x, y, 0);
                }
            }
        }
        NativeImage upperIngot = new NativeImage(image.getWidth(), image.getHeight(), true);
        upperIngot.copyFrom(image);
        int shiftUp = upperIngot.getHeight() * 2 / 16;
        for (int x = 0; x < upperIngot.getWidth(); x++) {
            for (int y = 0; y < upperIngot.getHeight(); y++) {
                if (y + shiftUp < upperIngot.getHeight()) {
                    upperIngot.setPixelRGBA(x, y, upperIngot.getPixelRGBA(x, y + shiftUp));
                } else {
                    upperIngot.setPixelRGBA(x, y, 0);
                }
            }
        }
        NativeImage combined = blend(lowerIngot, upperIngot);
        image.copyFrom(combined);
        combined.close();
        lowerIngot.close();
        upperIngot.close();
    }

    public static int fromArgb(int a, int r, int g, int b) {
        return ((a & 0xFF) << 24) | ((b & 0xFF) << 16) | ((g & 0xFF) << 8) | (r & 0xFF);
    }
}
