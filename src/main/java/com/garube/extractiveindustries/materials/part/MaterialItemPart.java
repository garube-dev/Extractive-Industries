package com.garube.extractiveindustries.materials.part;

import com.garube.extractiveindustries.materials.MaterialBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public sealed interface MaterialItemPart extends PartKeyProvider, ItemLike permits MaterialItemPartImpl {
    static MaterialItemPart external(PartKey key, String taggedItemId, String itemId) {
        return new MaterialItemPartImpl(key, taggedItemId, itemId, ctx -> {}, new TextureGenParams.NoTexture(), false);
    }

    static MaterialItemPart external(PartKeyProvider part, String taggedItemId, String itemId) {
        return external(part.key(), taggedItemId, itemId);
    }

    static MaterialItemPart external(PartKeyProvider part, String itemId) {
        return external(part, itemId, itemId);
    }

    String getTaggedItemId();

    default Ingredient getTaggedIngredient() {
        String taggedItem = getTaggedItemId();
        if (taggedItem.startsWith("#")) {
            return Ingredient.of(ItemTags.create(ResourceLocation.parse(taggedItem.substring(1))));
        }
        return Ingredient.of(asItem());
    }

    String getItemId();

    @Override
    default Item asItem() {
        return BuiltInRegistries.ITEM.getOrThrow(ResourceKey.create(Registries.ITEM, ResourceLocation.parse(getItemId())));
    }

    default Block asBlock() {
        return BuiltInRegistries.BLOCK.getOrThrow(ResourceKey.create(Registries.BLOCK, ResourceLocation.parse(getItemId())));
    }

    void register(MaterialBuilder.PartContext partContext);

    TextureGenParams getTextureGenParams();

    boolean isInternal();
}
