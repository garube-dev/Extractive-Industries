package com.garube.extractiveindustries.client.textures;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import net.minecraft.SharedConstants;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;

/**
 * Path-backed pack resources for runtime-generated client assets, synthesizing {@code pack.mcmeta}
 * automatically just like Modern Industrialization's {@code GeneratedPathPackResources}.
 */
public class GeneratedPathPackResources extends PathPackResources {
    private final PackType type;

    public GeneratedPathPackResources(PackLocationInfo location, Path root, PackType type) {
        super(location, root);
        this.type = type;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... elements) {
        if (elements.length == 1 && "pack.mcmeta".equals(elements[0])) {
            String mcmeta = "{\"pack\":{\"pack_format\":"
                    + SharedConstants.getCurrentVersion().getPackVersion(type)
                    + ",\"description\":\"Extractive Industries runtime-generated resources\"}}";
            byte[] bytes = mcmeta.getBytes(StandardCharsets.UTF_8);
            return () -> new ByteArrayInputStream(bytes);
        }
        return super.getRootResource(elements);
    }
}
