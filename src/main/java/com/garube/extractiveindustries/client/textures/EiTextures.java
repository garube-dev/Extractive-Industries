package com.garube.extractiveindustries.client.textures;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.client.textures.coloramp.Coloramp;
import com.garube.extractiveindustries.client.textures.coloramp.TabulatedColoramp;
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
            new ItemStyle(ModItems.PULVERIZED_HALITE, "crushed_dust", "shiny", 0xEAE6E7),
            new ItemStyle(ModItems.PULVERIZED_SYLVITE, "crushed_dust", "shiny", 0xF0BCA4),
            new ItemStyle(ModItems.SALT_DUST, "dust", "shiny", 0xEAE6E7),
            new ItemStyle(ModItems.ALKALI_SALT_SAND_DUST, "dust", "shiny", 0xDCD6CE),
            new ItemStyle(ModItems.POTASSIUM_SALT_DUST, "dust", "shiny", 0xF0BCA4),
            new ItemStyle(ModItems.SODA_ASH_DUST, "dust", "common", 0xE7E3DD),
            new ItemStyle(ModItems.POTASH_DUST, "dust", "common", 0xDDB3AF)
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
        map.put(ModChemicalCompounds.CALCIUM_CARBONATE, 0xD2CBB8);
        map.put(ModChemicalCompounds.CALCIUM_OXIDE, 0xE2DED8);
        map.put(ModChemicalCompounds.CALCIUM_HYDROXIDE, 0xEAE6DE);
        map.put(ModChemicalCompounds.CALCIUM_SULFATE, 0xE2DAD2);
        map.put(ModChemicalCompounds.CALCIUM_PHOSPHATE, 0xDEDBC8);
        map.put(ModChemicalCompounds.CALCIUM_NITRATE, 0xE5DDD0);
        map.put(ModChemicalCompounds.CALCIUM_FLUORIDE, 0xC694EA);
        map.put(ModChemicalCompounds.CALCIUM_CHLORIDE, 0xE1E2E4);
        map.put(ModChemicalCompounds.SODIUM_CARBONATE, 0xE7E3DD);
        map.put(ModChemicalCompounds.SODIUM_HYDROXIDE, 0xEFEFF2);
        map.put(ModChemicalCompounds.SODIUM_SULFATE, 0xE4E0D6);
        map.put(ModChemicalCompounds.SODIUM_PHOSPHATE, 0xE0E0CE);
        map.put(ModChemicalCompounds.SODIUM_NITRATE, 0xE5EDF5);
        map.put(ModChemicalCompounds.SODIUM_FLUORIDE, 0xD6E1E8);
        map.put(ModChemicalCompounds.SODIUM_CHLORIDE, 0xEAE6E7);
        map.put(ModChemicalCompounds.POTASSIUM_CARBONATE, 0xDDB3AF);
        map.put(ModChemicalCompounds.POTASSIUM_HYDROXIDE, 0xEAE6E2);
        map.put(ModChemicalCompounds.POTASSIUM_SULFATE, 0xE8D6CA);
        map.put(ModChemicalCompounds.POTASSIUM_PHOSPHATE, 0xE5D3D9);
        map.put(ModChemicalCompounds.POTASSIUM_NITRATE, 0xEAE1CB);
        map.put(ModChemicalCompounds.POTASSIUM_FLUORIDE, 0xE1D4E2);
        map.put(ModChemicalCompounds.POTASSIUM_CHLORIDE, 0xF0BCA4);
        map.put(ModChemicalCompounds.LITHIUM_CARBONATE, 0xECECF0);
        map.put(ModChemicalCompounds.LITHIUM_HYDROXIDE, 0xEEF0F4);
        map.put(ModChemicalCompounds.LITHIUM_SULFATE, 0xDFDEE3);
        map.put(ModChemicalCompounds.LITHIUM_PHOSPHATE, 0xDCE1DA);
        map.put(ModChemicalCompounds.LITHIUM_NITRATE, 0xE2DCE0);
        map.put(ModChemicalCompounds.LITHIUM_FLUORIDE, 0xD7E2E4);
        map.put(ModChemicalCompounds.LITHIUM_CHLORIDE, 0xE1E5E8);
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
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.SODA_ASH, "minecraft:textures/block/sand.png", 0xEDE9E3, true);
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.LIMESTONE, "minecraft:textures/block/stone.png", 0xD2CBB8, true);
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.GYPSUM, "minecraft:textures/block/stone.png", 0xE2DAD2, true);
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.HALITE, ModMetals.BlockStyle.COAL.templateTextureId(), 0xEAE6E7, false);
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.POTASH, ModMetals.BlockStyle.COAL.templateTextureId(), 0xDDB3AF, false);
        generateNaturalBlockTexture(tm, defer, ModMineralBlocks.SYLVITE, ModMetals.BlockStyle.COAL.templateTextureId(), 0xF0BCA4, false);

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenComposeAsync(v -> tm.doEndWork(), Util.backgroundExecutor())
                .thenRun(() -> tm.markTexturesAsGenerated(fileHelper))
                .thenRun(() -> ExtractiveIndustries.LOGGER.info("Generated dynamic Extractive Industries textures."));
    }

    private static boolean shouldSkipExisting(TextureManager tm, String textureId) {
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

    private static void generateNormalizedTintedBlock(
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
        String dustSet = compound == ModChemicalCompounds.CALCIUM_FLUORIDE
                || compound == ModChemicalCompounds.SODIUM_CHLORIDE
                || compound == ModChemicalCompounds.POTASSIUM_CHLORIDE
                || compound == ModChemicalCompounds.LITHIUM_CHLORIDE
                ? "shiny"
                : "common";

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

    private static @Nullable NativeImage generateLayeredTexture(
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
}
