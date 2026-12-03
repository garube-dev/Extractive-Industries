package com.garube.extractiveindustries.client.textures;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Generates missing or template-based Extractive Industries textures at client startup and registers
 * the generated directory as a built-in client resource pack, replicating Modern Industrialization.
 */
@EventBusSubscriber(modid = ExtractiveIndustries.MODID, value = Dist.CLIENT)
public final class ClientTextureGenerator {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ClientTextureGenerator() {
    }

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }

        Path generatedRoot = FMLPaths.GAMEDIR.get()
                .resolve(ExtractiveIndustries.MODID)
                .resolve("generated_resources");
        generateRuntimeTextures(generatedRoot);

        PackLocationInfo info = new PackLocationInfo(
                ExtractiveIndustries.MODID + "/generated_resources",
                Component.literal("Extractive Industries Generated Textures"),
                PackSource.BUILT_IN,
                Optional.empty()
        );
        Pack pack = Pack.readMetaAndCreate(
                info,
                new Pack.ResourcesSupplier() {
                    @Override
                    public PackResources openPrimary(PackLocationInfo loc) {
                        return new GeneratedPathPackResources(loc, generatedRoot, PackType.CLIENT_RESOURCES);
                    }

                    @Override
                    public PackResources openFull(PackLocationInfo loc, Pack.Metadata metadata) {
                        return new GeneratedPathPackResources(loc, generatedRoot, PackType.CLIENT_RESOURCES);
                    }
                },
                PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(true, Pack.Position.TOP, false)
        );
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }

    private static void generateRuntimeTextures(Path outputRoot) {
        try (CloseableResourceManager manager = TextureManager.openTemplateResourceManager(null)) {
            EiTextures.offerTextures(
                    (image, textureId) -> writeTexture(outputRoot, image, textureId),
                    (json, path) -> writeJson(outputRoot, json, path),
                    manager,
                    null
            ).join();
        } catch (Throwable t) {
            ExtractiveIndustries.LOGGER.error("Failed to run runtime texture generation", t);
        }
    }

    private static void writeTexture(Path outputRoot, NativeImage image, String textureId) {
        Path path = outputRoot.resolve("assets").resolve(textureId.replace(':', '/'));
        try {
            Files.createDirectories(path.getParent());
            image.writeToFile(path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write runtime texture " + textureId, e);
        }
    }

    private static void writeJson(Path outputRoot, JsonElement json, String assetPath) {
        Path path = outputRoot.resolve("assets").resolve(assetPath.replace(':', '/'));
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write runtime asset metadata " + assetPath, e);
        }
    }
}
