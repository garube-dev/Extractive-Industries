package com.garube.extractiveindustries.client.textures;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.ExplosiveBlock;
import com.garube.extractiveindustries.client.textures.coloramp.Coloramp;
import com.garube.extractiveindustries.client.textures.coloramp.TabulatedColoramp;
import com.garube.extractiveindustries.materials.Material;
import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.part.MaterialItemPart;
import com.garube.extractiveindustries.materials.property.MaterialProperty;
import com.garube.extractiveindustries.registry.ModChemicalCompounds;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMetals;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import com.garube.extractiveindustries.registry.ModMineralOres;
import com.google.gson.JsonElement;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

/**
 * Generates Extractive Industries textures using Modern Industrialization's materialset templates
 * and coloramp tinting, both at runtime (client startup) and during data generation.
 */
public final class EiTextures {
    private static final String MI_MATERIALSETS = "modern_industrialization:textures/materialsets/";
    private static final String[] PART_LAYERS = { "_underlay", "", "_overlay" };

    public record OreStyle(String oreTemplate, String rawTemplate, int meanRgb, boolean shiny) {}

    public record ItemStyle(DeferredItem<Item> item, String template, String materialSet, int rgb) {}

    private static final Map<ModMineralBlocks, OreStyle> ORE_STYLES = buildOreStyles();
    private static final List<ItemStyle> EXTRA_ITEM_STYLES = List.of(
            new ItemStyle(ModItems.PULVERIZED_CHALCOCITE, "crushed_dust", "common", 0xD4824E),
            new ItemStyle(ModItems.PULVERIZED_HEMATITE, "crushed_dust", "common", 0xB8625A),
            new ItemStyle(ModItems.PULVERIZED_GOLD, "crushed_dust", "shiny", 0xF2CA38),
            new ItemStyle(ModItems.SALT_DUST, "dust", "shiny", 0xEAE6E7),
            new ItemStyle(ModItems.ALKALI_SALT_SAND_DUST, "dust", "shiny", 0xDCD6CE),
            new ItemStyle(ModItems.POTASSIUM_SALT_DUST, "dust", "shiny", 0xF0BCA4)
    );
    private static final Map<ModChemicalCompounds, Integer> COMPOUND_COLORS = buildCompoundColors();

    private EiTextures() {
    }

    private static Map<ModMineralBlocks, OreStyle> buildOreStyles() {
        Map<ModMineralBlocks, OreStyle> map = new LinkedHashMap<>();
        registerOrePair(map, ModMineralBlocks.APATITE_ORE, ModMineralBlocks.DEEPSLATE_APATITE_ORE, "redstone", "iridium", 0x46B8B0, true);
        registerOrePair(map, ModMineralBlocks.CHROMITE_ORE, ModMineralBlocks.DEEPSLATE_CHROMITE_ORE, "gold", "gold", 0x7A7088, false);
        registerOrePair(map, ModMineralBlocks.RUBY_ORE, ModMineralBlocks.DEEPSLATE_RUBY_ORE, "emerald", "iridium", 0xD62839, true);
        registerOrePair(map, ModMineralBlocks.SAPPHIRE_ORE, ModMineralBlocks.DEEPSLATE_SAPPHIRE_ORE, "emerald", "iridium", 0x2B59C3, true);
        registerOrePair(map, ModMineralBlocks.BAUXITE_ORE, ModMineralBlocks.DEEPSLATE_BAUXITE_ORE, "gold", "copper", 0xC85A32, false);
        registerOrePair(map, ModMineralBlocks.BASTNASITE_ORE, ModMineralBlocks.DEEPSLATE_BASTNASITE_ORE, "diamond", "uranium", 0xD49B35, true);
        registerOrePair(map, ModMineralBlocks.MONAZITE_ORE, ModMineralBlocks.DEEPSLATE_MONAZITE_ORE, "diamond", "uranium", 0xD96B27, true);
        registerOrePair(map, ModMineralBlocks.WOLFRAMITE_ORE, ModMineralBlocks.DEEPSLATE_WOLFRAMITE_ORE, "gold", "iron", 0x565D6B, false);
        registerOrePair(map, ModMineralBlocks.GALENA_ORE, ModMineralBlocks.DEEPSLATE_GALENA_ORE, "iron", "iron", 0x8488AD, true);
        registerOrePair(map, ModMineralBlocks.SPHALERITE_ORE, ModMineralBlocks.DEEPSLATE_SPHALERITE_ORE, "gold", "gold", 0xB8874A, false);
        registerOrePair(map, ModMineralBlocks.PITCHBLENDE_ORE, ModMineralBlocks.DEEPSLATE_PITCHBLENDE_ORE, "gold", "uranium", 0x4B943D, false);
        registerOrePair(map, ModMineralBlocks.CASSITERITE_ORE, ModMineralBlocks.DEEPSLATE_CASSITERITE_ORE, "copper", "copper", 0xB8C7D1, false);
        registerOrePair(map, ModMineralBlocks.CHALCOPYRITE_ORE, ModMineralBlocks.DEEPSLATE_CHALCOPYRITE_ORE, "iron", "copper", 0xCFA042, true);
        registerOrePair(map, ModMineralBlocks.RUTILE_ORE, ModMineralBlocks.DEEPSLATE_RUTILE_ORE, "copper", "copper", 0xA83E3A, true);
        registerOrePair(map, ModMineralBlocks.ILMENITE_ORE, ModMineralBlocks.DEEPSLATE_ILMENITE_ORE, "iron", "copper", 0x675E7C, false);
        registerOrePair(map, ModMineralBlocks.ACANTHITE_ORE, ModMineralBlocks.DEEPSLATE_ACANTHITE_ORE, "gold", "gold", 0xCED7DC, true);
        registerOrePair(map, ModMineralBlocks.ERYTHRITE_ORE, ModMineralBlocks.DEEPSLATE_ERYTHRITE_ORE, "diamond", "iron", 0xCE4493, true);
        registerOrePair(map, ModMineralBlocks.PENTLANDITE_ORE, ModMineralBlocks.DEEPSLATE_PENTLANDITE_ORE, "iron", "iron", 0xCFC37E, false);
        registerOrePair(map, ModMineralBlocks.SPODUMENE_ORE, ModMineralBlocks.DEEPSLATE_SPODUMENE_ORE, "gold", "iridium", 0xDF88BD, true);
        registerOrePair(map, ModMineralBlocks.CRYOLITE_ORE, ModMineralBlocks.DEEPSLATE_CRYOLITE_ORE, "diamond", "iridium", 0xD2EAFA, true);
        registerOrePair(map, ModMineralBlocks.FLUORITE_ORE, ModMineralBlocks.DEEPSLATE_FLUORITE_ORE, "quartz", "iridium", 0x9452E0, true);
        return Map.copyOf(map);
    }

    private static Map<ModChemicalCompounds, Integer> buildCompoundColors() {
        EnumMap<ModChemicalCompounds, Integer> map = new EnumMap<>(ModChemicalCompounds.class);
        return Map.copyOf(map);
    }

    private static void registerOrePair(
            Map<ModMineralBlocks, OreStyle> map,
            ModMineralBlocks stoneOre,
            ModMineralBlocks deepslateOre,
            String template,
            String rawTemplate,
            int rgb,
            boolean shiny
    ) {
        OreStyle style = new OreStyle(template, rawTemplate, rgb, shiny);
        map.put(stoneOre, style);
        map.put(deepslateOre, style);
    }

    public static CompletableFuture<?> offerTextures(
            BiConsumer<NativeImage, String> textureWriter,
            BiConsumer<JsonElement, String> mcMetaWriter,
            ResourceProvider manager,
            @Nullable ExistingFileHelper fileHelper
    ) {
        TextureManager tm = new TextureManager(manager, textureWriter, mcMetaWriter);
        List<CompletableFuture<?>> futures = new ArrayList<>();
        Consumer<TextureManager.IORunnable> defer =
                r -> futures.add(CompletableFuture.runAsync(r::safeRun, Util.backgroundExecutor()));

        for (Map.Entry<ModMineralBlocks, OreStyle> entry : ORE_STYLES.entrySet()) {
            ModMineralBlocks blockDef = entry.getKey();
            OreStyle style = entry.getValue();
            String textureId = ExtractiveIndustries.MODID + ":textures/block/" + blockDef.id() + ".png";
            if (!shouldSkipExisting(tm, textureId)) {
                defer.accept(() -> generateOreTexture(tm, blockDef, style, textureId));
            }
        }

        for (ModMetals metal : ModMetals.values()) {
            Coloramp coloramp = new TabulatedColoramp(tm, metal.rgb(), metal.id());
            String materialSet = metal.shiny() ? "shiny" : "common";
            if (!metal.isVanillaBlock()) {
                String blockPath = BuiltInRegistries.BLOCK.getKey(metal.block()).getPath();
                String blockId = ExtractiveIndustries.MODID + ":textures/block/" + blockPath + ".png";
                if (!shouldSkipExisting(tm, blockId)) {
                    String template = metal.blockStyle().templateTextureId();
                    defer.accept(() -> generateColorizedTemplate(tm, template, blockId, coloramp));
                }
            }
            if (!metal.isVanillaIngot()) {
                String ingotPath = BuiltInRegistries.ITEM.getKey(metal.ingot()).getPath();
                String ingotId = ExtractiveIndustries.MODID + ":textures/item/" + ingotPath + ".png";
                if (!shouldSkipExisting(tm, ingotId)) {
                    defer.accept(() -> generateItemPartTexture(tm, "ingot", null, materialSet, ingotPath, false, coloramp));
                }
            }
            if (!metal.isVanillaNugget()) {
                String nuggetPath = BuiltInRegistries.ITEM.getKey(metal.nugget()).getPath();
                String nuggetId = ExtractiveIndustries.MODID + ":textures/item/" + nuggetPath + ".png";
                if (!shouldSkipExisting(tm, nuggetId)) {
                    defer.accept(() -> generateItemPartTexture(tm, "nugget", null, materialSet, nuggetPath, false, coloramp));
                }
            }
            String dustPath = BuiltInRegistries.ITEM.getKey(metal.dust()).getPath();
            String dustId = ExtractiveIndustries.MODID + ":textures/item/" + dustPath + ".png";
            if (!shouldSkipExisting(tm, dustId)) {
                defer.accept(() -> generateItemPartTexture(tm, "dust", null, materialSet, dustPath, false, coloramp));
            }
            if (metal.tinyDust() != null) {
                String tinyPath = BuiltInRegistries.ITEM.getKey(metal.tinyDust()).getPath();
                String tinyId = ExtractiveIndustries.MODID + ":textures/item/" + tinyPath + ".png";
                if (!shouldSkipExisting(tm, tinyId)) {
                    defer.accept(() -> generateItemPartTexture(tm, "tiny_dust", null, materialSet, tinyPath, false, coloramp));
                }
            }
        }

        for (ModMineralOres ore : ModMineralOres.values()) {
            OreStyle style = ORE_STYLES.get(ore.oreBlock());
            if (style == null) {
                continue;
            }
            Coloramp coloramp = new TabulatedColoramp(tm, style.meanRgb(), ore.name().toLowerCase());
            if (ore.rawItem() != null) {
                String rawPath = BuiltInRegistries.ITEM.getKey(ore.rawItem()).getPath();
                String rawId = ExtractiveIndustries.MODID + ":textures/item/" + rawPath + ".png";
                if (!shouldSkipExisting(tm, rawId)) {
                    defer.accept(() -> generateColorizedTemplate(tm, MI_MATERIALSETS + "raw/" + style.rawTemplate() + ".png", rawId, coloramp));
                }
            }
            if (ore.gemItem() != null) {
                String gemPath = BuiltInRegistries.ITEM.getKey(ore.gemItem()).getPath();
                String gemId = ExtractiveIndustries.MODID + ":textures/item/" + gemPath + ".png";
                if (!shouldSkipExisting(tm, gemId)) {
                    defer.accept(() -> generateColorizedTemplate(tm, "minecraft:textures/item/emerald.png", gemId, coloramp));
                }
            }
            if (ore.pulverizedItem() != null) {
                String pulverizedPath = BuiltInRegistries.ITEM.getKey(ore.pulverizedItem()).getPath();
                String pulverizedId = ExtractiveIndustries.MODID + ":textures/item/" + pulverizedPath + ".png";
                if (!shouldSkipExisting(tm, pulverizedId)) {
                    defer.accept(() -> generateItemPartTexture(
                            tm, "crushed_dust", null, style.shiny() ? "shiny" : "common", pulverizedPath, false, coloramp));
                }
            }
        }

        for (ItemStyle extra : EXTRA_ITEM_STYLES) {
            String path = BuiltInRegistries.ITEM.getKey(extra.item().get()).getPath();
            String textureId = ExtractiveIndustries.MODID + ":textures/item/" + path + ".png";
            if (!shouldSkipExisting(tm, textureId)) {
                Coloramp coloramp = new TabulatedColoramp(tm, extra.rgb(), path);
                defer.accept(() -> generateItemPartTexture(
                        tm, extra.template(), null, extra.materialSet(), path, false, coloramp));
            }
        }

        for (ModChemicalCompounds compound : ModChemicalCompounds.values()) {
            defer.accept(() -> generateMissingCompoundTextures(tm, compound));
        }

        // Generate BLOCKS.csv textures (SAND, STONE, COAL styles) when not overridden statically.
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.SALT_SAND, "minecraft:textures/block/sand.png", 0xF6F4F5, true);
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.ALKALI_SALT_SAND, "minecraft:textures/block/sand.png", 0xDCD6CE, true);
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.LITHIUM_SALT_SAND, "minecraft:textures/block/sand.png", 0xE5E9EC, true);
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.LIMESTONE, "minecraft:textures/block/stone.png", 0xD2CBB8, true);
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.GYPSUM, "minecraft:textures/block/stone.png", 0xE2DAD2, true);
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.HALITE, ModMetals.BlockStyle.COAL.templateTextureId(), 0xEAE6E7, false);

        for (Material material : MaterialRegistry.getMaterials().values()) {
            String colorampName = material.get(MaterialProperty.COLORAMP_NAME);
            if (colorampName == null) {
                colorampName = Boolean.TRUE.equals(material.get(MaterialProperty.IS_SALT))
                        && material.get(MaterialProperty.GRADIENT_COLORS) == null
                        && Integer.valueOf(0).equals(material.get(MaterialProperty.MEAN_RGB))
                        ? "salt"
                        : material.name;
            }
            int meanRgb = material.get(MaterialProperty.MEAN_RGB);
            int[] gradientColors = material.get(MaterialProperty.GRADIENT_COLORS);
            Coloramp coloramp = new TabulatedColoramp(tm, meanRgb, gradientColors, colorampName);
            for (MaterialItemPart part : material.getParts().values()) {
                defer.accept(() -> PartTextureGenerator.processPart(coloramp, tm, material, part));
            }
        }

        for (ExplosiveBlock.ExplosiveType type : ExplosiveBlock.ExplosiveType.values()) {
            for (String face : List.of("side", "top", "bottom")) {
                String textureId = ExtractiveIndustries.MODID + ":textures/block/" + type.id() + "_" + face + ".png";
                if (!shouldSkipExisting(tm, textureId)) {
                    String templateId = "minecraft:textures/block/tnt_" + face + ".png";
                    boolean checkerboard = !"side".equals(face);
                    defer.accept(() -> generateExplosiveTexture(tm, templateId, textureId, type, checkerboard, false));
                }
            }
            String minecartTextureId = ExtractiveIndustries.MODID + ":textures/item/" + type.id() + "_minecart.png";
            if (!shouldSkipExisting(tm, minecartTextureId)) {
                defer.accept(() -> generateExplosiveTexture(
                        tm, "minecraft:textures/item/tnt_minecart.png", minecartTextureId, type, false, true
                ));
            }
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenComposeAsync(v -> tm.doEndWork(), Util.backgroundExecutor())
                .thenRun(() -> tm.markTexturesAsGenerated(fileHelper))
                .thenRun(() -> ExtractiveIndustries.LOGGER.info("Generated dynamic Extractive Industries textures."));
    }

    static boolean shouldSkipExisting(TextureManager tm, String textureId) {
        String overrideId = textureId.replace(":textures/", ":datagen_texture_overrides/");
        return !tm.hasAsset(overrideId) && tm.hasAsset(textureId);
    }

    private static void generateOreTexture(
            TextureManager tm,
            ModMineralBlocks blockDef,
            OreStyle style,
            String outputTextureId
    ) throws IOException {
        boolean deepslate = blockDef.id().startsWith("deepslate_");
        String hostTexture = deepslate ? "minecraft:textures/block/deepslate.png" : "minecraft:textures/block/stone.png";
        String overlayTemplate = MI_MATERIALSETS + "ores/" + style.oreTemplate() + ".png";
        Coloramp coloramp = new TabulatedColoramp(tm, style.meanRgb(), blockDef.id());

        try (NativeImage host = tm.getAssetAsTexture(hostTexture);
                NativeImage oreOverlay = tm.getAssetAsTexture(overlayTemplate)) {
            TextureHelper.colorize(oreOverlay, coloramp);
            try (NativeImage composed = TextureHelper.blend(host, oreOverlay)) {
                tm.addTexture(outputTextureId, composed);
            }
        }
    }

    private static void generateNaturalBlockTexture(
            TextureManager tm,
            Consumer<TextureManager.IORunnable> defer,
            ModMineralBlocks blockDef,
            String templateTextureId,
            int rgb,
            boolean normalizeLuminance
    ) {
        String textureId = ExtractiveIndustries.MODID + ":textures/block/" + blockDef.id() + ".png";
        if (!shouldSkipExisting(tm, textureId)) {
            if (normalizeLuminance) {
                defer.accept(() -> generateNormalizedTintedBlock(tm, templateTextureId, textureId, rgb));
            } else {
                Coloramp coloramp = new TabulatedColoramp(tm, rgb, blockDef.id());
                defer.accept(() -> generateColorizedTemplate(tm, templateTextureId, textureId, coloramp));
            }
        }
    }

    static void generateNormalizedTintedBlock(
            TextureManager tm,
            String templateTextureId,
            String outputTextureId,
            int tintRgb
    ) throws IOException {
        int baseR = TextureHelper.getRrgb(tintRgb);
        int baseG = TextureHelper.getGrgb(tintRgb);
        int baseB = TextureHelper.getBrgb(tintRgb);
        try (NativeImage image = tm.getAssetAsTexture(templateTextureId)) {
            double minLum = 1.0;
            double maxLum = 0.0;
            for (int x = 0; x < image.getWidth(); x++) {
                for (int y = 0; y < image.getHeight(); y++) {
                    int abgr = image.getPixelRGBA(x, y);
                    if (TextureHelper.getA(abgr) > 0) {
                        double lum = TextureHelper.getLuminance(abgr);
                        minLum = Math.min(minLum, lum);
                        maxLum = Math.max(maxLum, lum);
                    }
                }
            }
            for (int x = 0; x < image.getWidth(); x++) {
                for (int y = 0; y < image.getHeight(); y++) {
                    int abgr = image.getPixelRGBA(x, y);
                    int alpha = TextureHelper.getA(abgr);
                    if (alpha == 0) {
                        continue;
                    }
                    double lum = TextureHelper.getLuminance(abgr);
                    double normalized = maxLum > minLum ? 0.78 + 0.22 * ((lum - minLum) / (maxLum - minLum)) : 0.90;
                    int r = Math.clamp((int) Math.round(normalized * baseR), 0, 255);
                    int g = Math.clamp((int) Math.round(normalized * baseG), 0, 255);
                    int b = Math.clamp((int) Math.round(normalized * baseB), 0, 255);
                    image.setPixelRGBA(x, y, TextureHelper.fromArgb(alpha, r, g, b));
                }
            }
            tm.addTexture(outputTextureId, image);
        }
    }

    private static void generateMissingCompoundTextures(TextureManager tm, ModChemicalCompounds compound) throws IOException {
        String dustPath = BuiltInRegistries.ITEM.getKey(compound.dust()).getPath();
        String dustTexture = ExtractiveIndustries.MODID + ":textures/item/" + dustPath + ".png";
        String tinyPath = BuiltInRegistries.ITEM.getKey(compound.tinyDust()).getPath();
        String tinyTexture = ExtractiveIndustries.MODID + ":textures/item/" + tinyPath + ".png";

        int defaultRgb = COMPOUND_COLORS.getOrDefault(compound, 0xE0E0E0);
        int rgb = sampleAverageRgbOrDefault(tm, dustTexture, defaultRgb);
        Coloramp coloramp = new TabulatedColoramp(tm, rgb, compound.id());
        String dustSet = "common";

        if (!shouldSkipExisting(tm, dustTexture)) {
            generateItemPartTexture(tm, "dust", null, dustSet, dustPath, false, coloramp);
        }
        if (!shouldSkipExisting(tm, tinyTexture)) {
            generateItemPartTexture(tm, "tiny_dust", null, dustSet, tinyPath, false, coloramp);
        }
        String blockPath = BuiltInRegistries.BLOCK.getKey(compound.storageBlock()).getPath();
        String blockTexture = ExtractiveIndustries.MODID + ":textures/block/" + blockPath + ".png";
        if (!shouldSkipExisting(tm, blockTexture)) {
            generateColorizedTemplate(tm, ModMetals.BlockStyle.REDSTONE.templateTextureId(), blockTexture, coloramp);
        }
    }

    private static int sampleAverageRgbOrDefault(TextureManager tm, String textureId, int fallbackRgb) {
        if (!tm.hasAsset(textureId)) {
            return fallbackRgb;
        }
        try (NativeImage img = tm.getAssetAsTexture(textureId)) {
            long rSum = 0;
            long gSum = 0;
            long bSum = 0;
            long count = 0;
            for (int x = 0; x < img.getWidth(); x++) {
                for (int y = 0; y < img.getHeight(); y++) {
                    int abgr = img.getPixelRGBA(x, y);
                    if (TextureHelper.getA(abgr) > 32) {
                        rSum += TextureHelper.getR(abgr);
                        gSum += TextureHelper.getG(abgr);
                        bSum += TextureHelper.getB(abgr);
                        count++;
                    }
                }
            }
            if (count == 0) {
                return fallbackRgb;
            }
            return TextureHelper.toRGB((int) (rSum / count), (int) (gSum / count), (int) (bSum / count));
        } catch (IOException e) {
            return fallbackRgb;
        }
    }

    private static void generateColorizedTemplate(
            TextureManager tm,
            String templateAsset,
            String outputTextureId,
            Coloramp coloramp
    ) throws IOException {
        try (NativeImage image = tm.getAssetAsTexture(templateAsset)) {
            TextureHelper.colorize(image, coloramp);
            tm.addTexture(outputTextureId, image);
        }
    }

    public static void generateItemPartTexture(
            TextureManager tm,
            String partTemplate,
            @Nullable String overlay,
            String materialSet,
            String path,
            boolean isBlock,
            Coloramp coloramp
    ) throws IOException {
        try (NativeImage generated = generateLayeredTexture(tm, partTemplate, materialSet, coloramp)) {
            if (generated == null) {
                throw new IOException("No template found for part " + partTemplate + " in set " + materialSet);
            }
            NativeImage finalTexture = generated;
            if (overlay != null) {
                String overlayTemplate = getTemplate("common", overlay, "");
                try (NativeImage overlayImage = tm.getAssetAsTexture(overlayTemplate)) {
                    finalTexture = TextureHelper.blend(generated, overlayImage);
                }
            }
            try {
                String target = String.format("%s:textures/%s/%s.png",
                        ExtractiveIndustries.MODID, isBlock ? "block" : "item", path);
                tm.addTexture(target, finalTexture);
            } finally {
                if (finalTexture != generated) {
                    finalTexture.close();
                }
            }
        }
    }

    static @Nullable NativeImage generateLayeredTexture(
            TextureManager tm,
            String partTemplate,
            String materialSet,
            Coloramp coloramp
    ) throws IOException {
        NativeImage image = null;
        for (String layer : PART_LAYERS) {
            String template = getTemplate(materialSet, partTemplate, layer);
            if (!tm.hasAsset(template)) {
                template = getTemplate("common", partTemplate, layer);
            }
            if (!tm.hasAsset(template)) {
                continue;
            }
            try (NativeImage layerImage = tm.getAssetAsTexture(template)) {
                if ("".equals(layer)) {
                    TextureHelper.colorize(layerImage, coloramp);
                }
                if (image == null) {
                    image = TextureHelper.copy(layerImage);
                } else {
                    NativeImage blended = TextureHelper.blend(image, layerImage);
                    image.close();
                    image = blended;
                }
            }
        }
        return image;
    }

    private static String getTemplate(String materialSet, String part, String suffix) {
        return String.format("%s%s/%s%s.png", MI_MATERIALSETS, materialSet, part, suffix);
    }

    private static void generateExplosiveTexture(
            TextureManager tm,
            String templateTextureId,
            String outputTextureId,
            ExplosiveBlock.ExplosiveType type,
            boolean checkerboard,
            boolean isMinecart
    ) throws IOException {
        boolean rainbow = type == ExplosiveBlock.ExplosiveType.STUNT_EXPLOSIVE;
        int primaryRgb = -1;
        int secondaryRgb = -1;
        if (!rainbow) {
            switch (type) {
                case NITROGLYCERIN -> {
                    primaryRgb = 0xF7D51D;
                    secondaryRgb = 0xF7D51D;
                }
                case NUCLEAR_WEAPON -> {
                    primaryRgb = 0x2EC42E;
                    secondaryRgb = 0x2EC42E;
                }
                case THERMONUCLEAR_WEAPON -> {
                    primaryRgb = 0x2E7CF6;
                    secondaryRgb = 0x2E7CF6;
                }
                case DYNAMITE -> {
                    primaryRgb = -1;
                    secondaryRgb = 0xF7D51D;
                }
                case MINING_NUKE -> {
                    primaryRgb = 0x2EC42E;
                    secondaryRgb = -1;
                }
                default -> throw new IllegalStateException("Unexpected explosive type: " + type);
            }
        }

        try (NativeImage image = tm.getAssetAsTexture(templateTextureId)) {
            int width = image.getWidth();
            int height = image.getHeight();
            int stickWidth = isMinecart ? Math.max(1, width / 8) : Math.max(1, width / 4);
            int stickHeight = Math.max(1, height / 4);

            int minR = 255;
            int maxR = 0;
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    int abgr = image.getPixelRGBA(x, y);
                    if (isTntStickPixel(abgr)) {
                        int r = TextureHelper.getR(abgr);
                        minR = Math.min(minR, r);
                        maxR = Math.max(maxR, r);
                    }
                }
            }

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    int abgr = image.getPixelRGBA(x, y);
                    if (!isTntStickPixel(abgr)) {
                        continue;
                    }
                    int targetRgb;
                    if (rainbow) {
                        float hue = checkerboard
                                ? (float) (x + y) / (float) Math.max(1, width + height)
                                : ((float) x / (float) Math.max(1, width)) * (isMinecart ? 1.5F : 1.0F);
                        targetRgb = hsvToRgb(hue, 0.92F, 1.0F);
                    } else {
                        int index = checkerboard ? ((x / stickWidth) + (y / stickHeight)) : (x / stickWidth);
                        targetRgb = (index & 1) != 0 ? secondaryRgb : primaryRgb;
                        if (targetRgb < 0) {
                            continue;
                        }
                    }
                    int alpha = TextureHelper.getA(abgr);
                    int r = TextureHelper.getR(abgr);
                    double norm = maxR > minR ? (double) (r - minR) / (maxR - minR) : 1.0;
                    double shade = 0.58 + 0.42 * norm;
                    int newR = Math.clamp((int) Math.round(TextureHelper.getRrgb(targetRgb) * shade), 0, 255);
                    int newG = Math.clamp((int) Math.round(TextureHelper.getGrgb(targetRgb) * shade), 0, 255);
                    int newB = Math.clamp((int) Math.round(TextureHelper.getBrgb(targetRgb) * shade), 0, 255);
                    image.setPixelRGBA(x, y, TextureHelper.fromArgb(alpha, newR, newG, newB));
                }
            }
            tm.addTexture(outputTextureId, image);
        }
    }

    private static int hsvToRgb(float hue, float saturation, float value) {
        float h = (hue % 1.0F + 1.0F) % 1.0F;
        float scaled = h * 6.0F;
        int sector = (int) Math.floor(scaled);
        float f = scaled - sector;
        float p = value * (1.0F - saturation);
        float q = value * (1.0F - saturation * f);
        float t = value * (1.0F - saturation * (1.0F - f));
        float r;
        float g;
        float b;
        switch (sector % 6) {
            case 0 -> { r = value; g = t; b = p; }
            case 1 -> { r = q; g = value; b = p; }
            case 2 -> { r = p; g = value; b = t; }
            case 3 -> { r = p; g = q; b = value; }
            case 4 -> { r = t; g = p; b = value; }
            default -> { r = value; g = p; b = q; }
        }
        int ir = Math.clamp(Math.round(r * 255.0F), 0, 255);
        int ig = Math.clamp(Math.round(g * 255.0F), 0, 255);
        int ib = Math.clamp(Math.round(b * 255.0F), 0, 255);
        return (ir << 16) | (ig << 8) | ib;
    }

    private static boolean isTntStickPixel(int abgr) {
        if (TextureHelper.getA(abgr) == 0) {
            return false;
        }
        int r = TextureHelper.getR(abgr);
        int g = TextureHelper.getG(abgr);
        int b = TextureHelper.getB(abgr);
        return r >= 80 && r > g * 1.45 && r > b * 1.45;
    }
}
