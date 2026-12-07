package com.garube.extractiveindustries.client.datagen;

import com.garube.extractiveindustries.client.textures.EiTextures;
import com.garube.extractiveindustries.client.textures.TextureManager;
import com.google.common.hash.Hashing;
import com.google.gson.JsonElement;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Data provider that runs {@link EiTextures} during {@code runData} and registers generated textures
 * with {@link ExistingFileHelper} so blockstate and item model providers validate cleanly.
 */
public final class ModTexturesProvider implements DataProvider {
    private final PackOutput packOutput;
    private final ExistingFileHelper existingFileHelper;
    private final boolean runtimeDatagen;

    public ModTexturesProvider(PackOutput packOutput, ExistingFileHelper existingFileHelper) {
        this(packOutput, existingFileHelper, false);
    }

    public ModTexturesProvider(PackOutput packOutput, ExistingFileHelper existingFileHelper, boolean runtimeDatagen) {
        this.packOutput = packOutput;
        this.existingFileHelper = existingFileHelper;
        this.runtimeDatagen = runtimeDatagen;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        Path mainResources = packOutput.getOutputFolder().resolve("../../main/resources").normalize();
        CloseableResourceManager manager = TextureManager.openTemplateResourceManager(
                !runtimeDatagen && Files.isDirectory(mainResources) ? mainResources : null,
                runtimeDatagen
        );
        List<CompletableFuture<?>> jsonFutures = new ArrayList<>();

        return EiTextures.offerTextures(
                (image, textureId) -> writeTexture(cachedOutput, image, textureId),
                (json, path) -> jsonFutures.add(saveJson(cachedOutput, json, path)),
                manager,
                existingFileHelper
        ).whenComplete((ok, err) -> manager.close())
                .thenRunAsync(() -> CompletableFuture.allOf(jsonFutures.toArray(new CompletableFuture[0])).join(),
                        Util.backgroundExecutor());
    }

    private void writeTexture(CachedOutput cache, NativeImage image, String textureId) {
        Path path = packOutput.getOutputFolder().resolve("assets").resolve(textureId.replace(':', '/'));
        try {
            byte[] bytes = image.asByteArray();
            cache.writeIfNeeded(path, bytes, Hashing.sha256().hashBytes(bytes));
        } catch (IOException e) {
            throw new RuntimeException("Failed to write generated texture " + textureId, e);
        }
    }

    private CompletableFuture<?> saveJson(CachedOutput cache, JsonElement json, String path) {
        Path outputPath = packOutput.getOutputFolder().resolve("assets").resolve(path.replace(':', '/'));
        return DataProvider.saveStable(cache, json, outputPath);
    }

    @Override
    public String getName() {
        return "Dynamic Textures";
    }
}
