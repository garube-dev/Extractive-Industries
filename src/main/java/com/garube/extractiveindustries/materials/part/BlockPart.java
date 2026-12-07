package com.garube.extractiveindustries.materials.part;

import com.garube.extractiveindustries.materials.set.MaterialBlockSet;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public class BlockPart implements PartKeyProvider {
    public PartTemplate of(MaterialBlockSet set) {
        return of(set, 5.0F, 6.0F, 1);
    }

    public PartTemplate of(MaterialBlockSet set, float hardness, float resistance, int miningLevel) {
        return new PartTemplate("Block of %s", key().key)
                .withCustomPath("%s_block", "storage_blocks/%s")
                .asBlock(new TextureGenParams.Block(set), hardness, resistance, miningLevel, true, SoundType.METAL, MapColor.METAL);
    }

    public PartTemplate ofSalt(MaterialBlockSet set) {
        return new PartTemplate("%s Block", key().key)
                .withCustomPath("%s_block", "storage_blocks/%s")
                .asBlock(new TextureGenParams.Block(set), 1.5F, 3.0F, 1, true, SoundType.STONE, MapColor.QUARTZ);
    }

    @Override
    public PartKey key() {
        return new PartKey("block");
    }
}
