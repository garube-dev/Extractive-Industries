package com.garube.extractiveindustries.materials.part;

import com.garube.extractiveindustries.materials.set.MaterialBlockSet;
import com.garube.extractiveindustries.materials.set.MaterialOreSet;
import com.garube.extractiveindustries.materials.set.MaterialRawSet;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public sealed interface TextureGenParams {
    record NoTexture() implements TextureGenParams {}

    record Block(MaterialBlockSet blockSet) implements TextureGenParams {}

    record ColumnBlock() implements TextureGenParams {}

    record DoubleIngot() implements TextureGenParams {}

    record Gem() implements TextureGenParams {}

    record HotIngot() implements TextureGenParams {}

    record Ore(ResourceLocation stoneType, MaterialOreSet oreSet) implements TextureGenParams {}

    record RawMetal(boolean isBlock, MaterialRawSet rawSet) implements TextureGenParams {}

    record SimpleRecoloredBlock() implements TextureGenParams {}

    record SimpleRecoloredItem(@Nullable PartKey basePart, @Nullable String overlay) implements TextureGenParams {
        public SimpleRecoloredItem() {
            this(null, null);
        }
    }

    record NormalizedTintedBlock(String templateTextureId) implements TextureGenParams {}

    record AtomicSymbol() implements TextureGenParams {}
}
