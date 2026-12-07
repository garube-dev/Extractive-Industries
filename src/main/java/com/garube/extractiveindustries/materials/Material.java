package com.garube.extractiveindustries.materials;

import com.garube.extractiveindustries.materials.part.MaterialItemPart;
import com.garube.extractiveindustries.materials.part.PartKey;
import com.garube.extractiveindustries.materials.part.PartKeyProvider;
import com.garube.extractiveindustries.materials.property.MaterialProperty;
import java.util.Collections;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.data.recipes.RecipeOutput;
import org.jetbrains.annotations.Nullable;

public class Material {
    public final String name;
    public final String englishName;
    final Map<PartKey, MaterialItemPart> parts;
    private final Map<MaterialProperty<?>, Object> properties;
    public final Consumer<RecipeOutput> registerRecipes;

    Material(
            String name,
            String englishName,
            Map<MaterialProperty<?>, Object> properties,
            Map<PartKey, MaterialItemPart> parts,
            Consumer<RecipeOutput> registerRecipes
    ) {
        this.name = name;
        this.englishName = englishName;
        this.properties = properties;
        this.parts = parts;
        this.registerRecipes = registerRecipes;
    }

    public Map<PartKey, MaterialItemPart> getParts() {
        return Collections.unmodifiableMap(parts);
    }

    public @Nullable MaterialItemPart getNullablePart(PartKeyProvider part) {
        return parts.get(part.key());
    }

    public MaterialItemPart getPart(PartKeyProvider part) {
        MaterialItemPart ret = parts.get(part.key());
        if (ret == null) {
            throw new IllegalArgumentException("Can't find part " + part + " in material " + name);
        }
        return ret;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(MaterialProperty<T> prop) {
        return (T) properties.get(prop);
    }
}
