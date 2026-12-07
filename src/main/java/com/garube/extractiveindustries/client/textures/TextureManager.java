package com.garube.extractiveindustries.client.textures;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiConsumer;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.VanillaPackResourcesBuilder;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/**
 * Manages loading template assets and writing generated textures (or overrides) during datagen and client startup.
 */
public class TextureManager {
    @FunctionalInterface
    public interface IORunnable {
        void run() throws IOException;

        default void safeRun() {
            try {
                run();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private final ResourceProvider rm;
    private final BiConsumer<NativeImage, String> textureWriter;
    private final BiConsumer<JsonElement, String> mcMetaWriter;
    private final Queue<IORunnable> endRunnables = new ConcurrentLinkedQueue<>();
    private final Set<String> generatedTextures = ConcurrentHashMap.newKeySet();
    private static final Gson GSON = new Gson();

    public TextureManager(
            ResourceProvider rm,
            BiConsumer<NativeImage, String> textureWriter,
            BiConsumer<JsonElement, String> mcMetaWriter
    ) {
        this.rm = rm;
        this.textureWriter = textureWriter;
        this.mcMetaWriter = mcMetaWriter;
    }

    public boolean hasAsset(String asset) {
        return rm.getResource(ResourceLocation.parse(asset)).isPresent();
    }

    public NativeImage getAssetAsTexture(String textureId) throws IOException {
        Optional<Resource> resource = rm.getResource(ResourceLocation.parse(textureId));
        if (resource.isPresent()) {
            try (var stream = resource.get().open()) {
                return NativeImage.read(stream);
            }
        }
        throw new IOException("Couldn't find texture " + textureId);
    }

    public void addTexture(String textureId, NativeImage image) throws IOException {
        addTexture(textureId, image, false);
    }

    public void addTexture(String textureId, NativeImage image, boolean closeImage) throws IOException {
        if (!textureId.contains(":textures/")) {
            throw new IllegalArgumentException("Invalid texture location: " + textureId);
        }

        String overrideId = textureId.replace(":textures/", ":datagen_texture_overrides/");
        Optional<Resource> overrideResource = rm.getResource(ResourceLocation.parse(overrideId));

        if (overrideResource.isPresent()) {
            try (var stream = overrideResource.get().open();
                    var overrideImage = NativeImage.read(stream)) {
                textureWriter.accept(overrideImage, textureId);
            }
        } else {
            textureWriter.accept(image, textureId);
        }

        generatedTextures.add(textureId.replace(":textures/", ":"));

        if (closeImage) {
            image.close();
        }
    }

    public void addMcMeta(String path, JsonElement mcMeta) {
        mcMetaWriter.accept(mcMeta, path);
    }

    public void runAtEnd(IORunnable runnable) {
        endRunnables.add(runnable);
    }

    public CompletableFuture<?> doEndWork() {
        CompletableFuture<?>[] tasks = endRunnables.stream()
                .map(r -> CompletableFuture.runAsync(r::safeRun, Util.backgroundExecutor()))
                .toArray(CompletableFuture[]::new);
        endRunnables.clear();
        return CompletableFuture.allOf(tasks);
    }

    public void markTexturesAsGenerated(@Nullable ExistingFileHelper helper) {
        if (helper == null) {
            return;
        }
        for (String texture : generatedTextures) {
            helper.trackGenerated(ResourceLocation.parse(texture), PackType.CLIENT_RESOURCES, "", "textures");
        }
    }

    public static Gson gson() {
        return GSON;
    }

    public static PackLocationInfo makePackInfo(String id) {
        return new PackLocationInfo(id, Component.literal(id), PackSource.BUILT_IN, Optional.empty());
    }

    /**
     * Builds an isolated {@link CloseableResourceManager} exposing vanilla block templates,
     * Modern Industrialization materialsets, and Extractive Industries' own resources.
     */
    public static CloseableResourceManager openTemplateResourceManager(@Nullable Path overrideModResourcesPath) {
        return openTemplateResourceManager(overrideModResourcesPath, false);
    }

    public static CloseableResourceManager openTemplateResourceManager(
            @Nullable Path overrideModResourcesPath,
            boolean runtimeDatagen
    ) {
        List<PackResources> packs = new ArrayList<>();
        packs.add(new VanillaPackResourcesBuilder()
                .exposeNamespace("minecraft")
                .applyDevelopmentConfig()
                .pushJarResources()
                .build(makePackInfo("vanilla-textures")));
        addModPack(packs, "modern_industrialization");
        if (overrideModResourcesPath != null) {
            packs.add(new PathPackResources(makePackInfo("ei-template-src"), overrideModResourcesPath));
        } else {
            addModPack(packs, ExtractiveIndustries.MODID);
        }
        if (runtimeDatagen) {
            Path extraDatagenResources = net.neoforged.fml.loading.FMLPaths.GAMEDIR.get()
                    .resolve(ExtractiveIndustries.MODID)
                    .resolve("extra_datagen_resources");
            if (java.nio.file.Files.isDirectory(extraDatagenResources)) {
                packs.add(new com.garube.extractiveindustries.resource.GeneratedPathPackResources(
                        makePackInfo("ei-extra-datagen"),
                        extraDatagenResources,
                        PackType.CLIENT_RESOURCES
                ));
            }
        }
        return new MultiPackResourceManager(PackType.CLIENT_RESOURCES, packs);
    }

    private static void addModPack(List<PackResources> packs, String modId) {
        var modFile = ModList.get().getModFileById(modId);
        if (modFile != null) {
            packs.add(new PathPackResources(makePackInfo(modId + "-templates"),
                    modFile.getFile().getSecureJar().getRootPath()));
        }
    }
}
