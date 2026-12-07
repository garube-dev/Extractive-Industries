package com.garube.extractiveindustries.client.textures;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.client.textures.coloramp.Coloramp;
import com.garube.extractiveindustries.client.textures.coloramp.HotIngotColoramp;
import com.garube.extractiveindustries.materials.Material;
import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.materials.part.MaterialItemPart;
import com.garube.extractiveindustries.materials.part.OrePart;
import com.garube.extractiveindustries.materials.part.TextureGenParams;
import com.garube.extractiveindustries.materials.property.MaterialProperty;
import com.garube.extractiveindustries.materials.set.MaterialBlockSet;
import com.garube.extractiveindustries.materials.set.MaterialOreSet;
import com.garube.extractiveindustries.materials.set.MaterialRawSet;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;

/**
 * Generates textures for data-driven {@link Material} and salt parts using MI materialset templates and coloramps.
 */
final class PartTextureGenerator {
    private final Coloramp coloramp;
    private final TextureManager tm;
    private final Material material;
    private final String materialName;
    private final String itemPath;

    private PartTextureGenerator(Coloramp coloramp, TextureManager tm, Material material, MaterialItemPart part) {
        this.coloramp = coloramp;
        this.tm = tm;
        this.material = material;
        this.materialName = material.name;
        this.itemPath = ResourceLocation.parse(part.getItemId()).getPath();
    }

    static void processPart(Coloramp coloramp, TextureManager tm, Material material, MaterialItemPart part) {
        try {
            new PartTextureGenerator(coloramp, tm, material, part).build(part);
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate texture for material " + material.name + " part " + part.key(), e);
        }
    }

    private void build(MaterialItemPart part) throws IOException {
        TextureGenParams params = part.getTextureGenParams();
        if (params instanceof TextureGenParams.NoTexture) {
            return;
        }
        String materialSet = material.get(MaterialProperty.SET).name;

        if (params instanceof TextureGenParams.Block block) {
            String output = ExtractiveIndustries.MODID + ":textures/block/" + itemPath + ".png";
            processBlock(block.blockSet(), output);
        } else if (params instanceof TextureGenParams.ColumnBlock) {
            processColumn(part, materialSet);
        } else if (params instanceof TextureGenParams.DoubleIngot) {
            String output = ExtractiveIndustries.MODID + ":textures/item/" + itemPath + ".png";
            processDoubleIngot(materialSet, output);
        } else if (params instanceof TextureGenParams.Gem) {
            String output = ExtractiveIndustries.MODID + ":textures/item/" + itemPath + ".png";
            processGem(output);
        } else if (params instanceof TextureGenParams.HotIngot) {
            EiTextures.generateItemPartTexture(
                    tm, EiParts.INGOT.key().key, null, materialSet, itemPath, false,
                    new HotIngotColoramp(coloramp, 0.1, 0.5)
            );
        } else if (params instanceof TextureGenParams.Ore ore) {
            String output = ExtractiveIndustries.MODID + ":textures/block/" + itemPath + ".png";
            processOre(ore.stoneType(), ore.oreSet(), output);
        } else if (params instanceof TextureGenParams.RawMetal rawMetal) {
            String output = ExtractiveIndustries.MODID + ":textures/" + (rawMetal.isBlock() ? "block/" : "item/") + itemPath + ".png";
            processRawMetal(rawMetal.isBlock(), rawMetal.rawSet(), output);
        } else if (params instanceof TextureGenParams.SimpleRecoloredBlock) {
            EiTextures.generateItemPartTexture(tm, part.key().key, null, materialSet, itemPath, true, coloramp);
        } else if (params instanceof TextureGenParams.SimpleRecoloredItem item) {
            String partTemplate = Objects.requireNonNullElse(item.basePart(), part.key()).key;
            EiTextures.generateItemPartTexture(tm, partTemplate, item.overlay(), materialSet, itemPath, false, coloramp);
        } else if (params instanceof TextureGenParams.NormalizedTintedBlock normalized) {
            String output = ExtractiveIndustries.MODID + ":textures/block/" + itemPath + ".png";
            EiTextures.generateNormalizedTintedBlock(tm, normalized.templateTextureId(), output, coloramp.getMeanRGB());
        }
    }

    private void processBlock(MaterialBlockSet set, String outputTextureId) throws IOException {
        String template = set.templateTextureId();
        try (NativeImage image = tm.getAssetAsTexture(template)) {
            TextureHelper.colorize(image, coloramp);
            tm.addTexture(outputTextureId, image);
        }
    }

    private void processColumn(MaterialItemPart part, String materialSet) throws IOException {
        for (String suffix : new String[] { "side", "top" }) {
            EiTextures.generateItemPartTexture(
                    tm,
                    part.key().key + "_" + suffix,
                    null,
                    materialSet,
                    itemPath + "_" + suffix,
                    true,
                    coloramp
            );
        }
    }

    private void processDoubleIngot(String materialSet, String outputTextureId) {
        tm.runAtEnd(() -> {
            String existingIngot = switch (materialName) {
                case "iron", "gold", "copper" -> "minecraft:textures/item/" + materialName + "_ingot.png";
                default -> ExtractiveIndustries.MODID + ":textures/item/" + materialName + "_ingot.png";
            };
            String overrideIngot = existingIngot.replace(":textures/", ":datagen_texture_overrides/");
            NativeImage image;
            if (tm.hasAsset(overrideIngot)) {
                image = tm.getAssetAsTexture(overrideIngot);
            } else if ("iron".equals(materialName) || "gold".equals(materialName) || "copper".equals(materialName)) {
                image = tm.getAssetAsTexture(existingIngot);
            } else {
                image = EiTextures.generateLayeredTexture(tm, EiParts.INGOT.key().key, materialSet, coloramp);
                if (image == null && tm.hasAsset(existingIngot)) {
                    image = tm.getAssetAsTexture(existingIngot);
                }
            }
            if (image == null) {
                throw new IOException("No ingot template or texture found for double ingot of " + materialName);
            }
            try (NativeImage ingotImage = image) {
                TextureHelper.doubleIngot(ingotImage);
                tm.addTexture(outputTextureId, ingotImage);
            }
        });
    }

    private void processGem(String outputTextureId) throws IOException {
        String miGemTemplate = "modern_industrialization:textures/materialsets/gems/" + materialName + ".png";
        String template = tm.hasAsset(miGemTemplate) ? miGemTemplate : "minecraft:textures/item/emerald.png";
        try (NativeImage image = tm.getAssetAsTexture(template)) {
            TextureHelper.colorize(image, coloramp);
            tm.addTexture(outputTextureId, image);
        }
    }

    private void processOre(ResourceLocation stoneType, MaterialOreSet oreSet, String outputTextureId) throws IOException {
        String template = "modern_industrialization:textures/materialsets/ores/" + oreSet.name + ".png";
        boolean deepslate = stoneType.equals(OrePart.TYPE_DEEPSLATE);
        ResourceLocation host;
        if (stoneType.equals(OrePart.TYPE_STONE) || deepslate) {
            host = ResourceLocation.withDefaultNamespace(deepslate ? "deepslate" : "stone");
        } else {
            host = stoneType;
        }
        String hostTexture = host.getNamespace() + ":textures/block/" + host.getPath() + ".png";
        try (NativeImage hostImage = tm.getAssetAsTexture(hostTexture);
                NativeImage top = tm.getAssetAsTexture(template)) {
            TextureHelper.colorize(top, coloramp);
            try (NativeImage blended = TextureHelper.blend(hostImage, top)) {
                tm.addTexture(outputTextureId, blended);
            }
        }
    }

    private void processRawMetal(boolean isBlock, MaterialRawSet rawSet, String outputTextureId) throws IOException {
        String template = "modern_industrialization:textures/materialsets/raw/" + rawSet.name + (isBlock ? "_block" : "") + ".png";
        if (isBlock && !tm.hasAsset(template)) {
            template = "modern_industrialization:textures/materialsets/raw/iron_block.png";
        }
        try (NativeImage image = tm.getAssetAsTexture(template)) {
            TextureHelper.colorize(image, coloramp);
            tm.addTexture(outputTextureId, image);
        }
    }
}
