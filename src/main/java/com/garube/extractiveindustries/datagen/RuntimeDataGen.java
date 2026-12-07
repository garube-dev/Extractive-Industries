package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.DetectedVersion;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.registries.VanillaRegistries;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class RuntimeDataGen {
    @FunctionalInterface
    public interface DataGenConfig {
        void run(
                DataGenerator gen,
                ExistingFileHelper fileHelper,
                CompletableFuture<HolderLookup.Provider> registries,
                boolean run,
                boolean runtimeDatagen
        );
    }

    private RuntimeDataGen() {
    }

    public static void run(DataGenConfig... configs) {
        try {
            runInner(configs);
        } catch (Exception ex) {
            ExtractiveIndustries.LOGGER.error("Failed to run Extractive Industries runtime datagen", ex);
        }
    }

    private static void runInner(DataGenConfig... configs) throws Exception {
        Path modFolder = FMLPaths.GAMEDIR.get().resolve(ExtractiveIndustries.MODID);

        Path extraDatagenResources = modFolder.resolve("extra_datagen_resources");
        Files.createDirectories(extraDatagenResources
                .resolve("assets")
                .resolve(ExtractiveIndustries.MODID)
                .resolve("textures")
                .resolve("gradient_maps"));
        Files.createDirectories(extraDatagenResources
                .resolve("assets")
                .resolve(ExtractiveIndustries.MODID)
                .resolve("datagen_texture_overrides"));

        Path dataOutput = modFolder.resolve("runtime_datagen");

        ExtractiveIndustries.LOGGER.info("Starting Extractive Industries runtime data generation");

        var modFileInfo = LoadingModList.get().getModFileById(ExtractiveIndustries.MODID);
        CompletableFuture<HolderLookup.Provider> registriesFuture =
                CompletableFuture.supplyAsync(VanillaRegistries::createLookup, Util.backgroundExecutor());
        DataGenerator gen = new DataGenerator(dataOutput, DetectedVersion.tryDetectVersion(), true);

        ExistingFileHelper disabledFileHelper = new ExistingFileHelper(List.of(), Set.of(), false, null, null);
        for (DataGenConfig config : configs) {
            config.run(gen, disabledFileHelper, registriesFuture, true, true);
        }

        gen.run();

        ExtractiveIndustries.LOGGER.info("Calculating Extractive Industries runtime pack delta");

        Path cleanedOutput = modFolder.resolve("generated_resources");
        if (Files.exists(cleanedOutput)) {
            try (Stream<Path> walk = Files.walk(cleanedOutput)) {
                walk.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
            }
        }
        Files.createDirectories(cleanedOutput);

        Path cacheDir = dataOutput.resolve(".cache");
        if (!Files.isDirectory(cacheDir)) {
            ExtractiveIndustries.LOGGER.warn("Runtime datagen cache directory missing at {}", cacheDir);
            return;
        }

        try (Stream<Path> cacheStream = Files.walk(cacheDir, 1)) {
            cacheStream.forEach(cachePath -> {
                if (Files.isDirectory(cachePath)) {
                    return;
                }

                Map<String, String> newCache = readCache(cachePath);
                Path bundledCachePath = modFileInfo.getFile().findResource(".cache/" + cachePath.getFileName());
                Map<String, String> oldCache = Files.isRegularFile(bundledCachePath)
                        ? readCache(bundledCachePath)
                        : Map.of();

                for (Map.Entry<String, String> newEntry : newCache.entrySet()) {
                    String relPath = newEntry.getKey();
                    Path generatedFile = dataOutput.resolve(relPath);
                    if (!Files.isRegularFile(generatedFile)) {
                        continue;
                    }

                    if (!oldCache.isEmpty()) {
                        String oldHash = oldCache.get(relPath);
                        if (newEntry.getValue().equals(oldHash)) {
                            continue;
                        }
                    } else {
                        Path bundledResource = modFileInfo.getFile().findResource(relPath);
                        try {
                            if (Files.isRegularFile(bundledResource) && Files.mismatch(generatedFile, bundledResource) == -1L) {
                                continue;
                            }
                        } catch (IOException ignored) {
                        }
                    }

                    Path destPath = cleanedOutput.resolve(relPath);
                    try {
                        Files.createDirectories(destPath.getParent());
                        Files.copy(generatedFile, destPath);
                    } catch (IOException e) {
                        ExtractiveIndustries.LOGGER.error("Failed to copy runtime datagen file {}", relPath, e);
                    }
                }
            });
        }

        ExtractiveIndustries.LOGGER.info("Successfully finished Extractive Industries runtime data generation");
    }

    private static Map<String, String> readCache(Path path) {
        try (var reader = Files.newBufferedReader(path)) {
            Map<String, String> map = new HashMap<>();
            // Skip header line
            reader.readLine();
            reader.lines().forEach(line -> {
                if (line.isBlank()) {
                    return;
                }
                String[] parts = line.split(" ", 2);
                if (parts.length == 2) {
                    map.put(parts[1], parts[0]);
                }
            });
            return map;
        } catch (IOException e) {
            ExtractiveIndustries.LOGGER.warn("Failed to read datagen cache file {}", path, e);
            return Map.of();
        }
    }
}
