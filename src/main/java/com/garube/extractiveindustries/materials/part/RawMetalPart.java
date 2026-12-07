package com.garube.extractiveindustries.materials.part;

import com.garube.extractiveindustries.materials.set.MaterialRawSet;
import java.util.List;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public record RawMetalPart(boolean isBlock) implements PartKeyProvider {
    public PartTemplate of(MaterialRawSet set) {
        PartTemplate part = new PartTemplate(isBlock ? "Block of Raw %s" : "Raw %s", key().key);
        if (isBlock) {
            return part
                    .asBlock(new TextureGenParams.RawMetal(true, set), 5.0F, 6.0F, 1, true, SoundType.STONE, MapColor.RAW_IRON)
                    .withCustomPath("raw_%s_block", "storage_blocks/raw_%s");
        }
        return part
                .withTexture(new TextureGenParams.RawMetal(false, set))
                .withCustomPath("raw_%s", "raw_materials/%s");
    }

    public List<PartTemplate> ofAll(MaterialRawSet set) {
        return List.of(EiParts.RAW_METAL.of(set), EiParts.RAW_METAL_BLOCK.of(set));
    }

    @Override
    public PartKey key() {
        return new PartKey("raw_metal" + (isBlock ? "_block" : ""));
    }
}
