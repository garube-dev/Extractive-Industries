package com.garube.extractiveindustries.materials.property;

import com.garube.extractiveindustries.materials.set.MaterialSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.jetbrains.annotations.Nullable;

public final class MaterialProperty<T> {
    private static final List<MaterialProperty<?>> PROPERTIES_LIST = new ArrayList<>();
    public static final List<MaterialProperty<?>> PROPERTIES = Collections.unmodifiableList(PROPERTIES_LIST);

    public static final MaterialProperty<Integer> MEAN_RGB = new MaterialProperty<>(0);
    public static final MaterialProperty<int @Nullable []> GRADIENT_COLORS = new MaterialProperty<>(null);
    public static final MaterialProperty<@Nullable String> COLORAMP_NAME = new MaterialProperty<>(null);
    public static final MaterialProperty<MaterialSet> SET = new MaterialProperty<>(MaterialSet.METALLIC);
    public static final MaterialProperty<MaterialHardness> HARDNESS = new MaterialProperty<>(MaterialHardness.AVERAGE);
    public static final MaterialProperty<Boolean> IS_SALT = new MaterialProperty<>(false);
    public static final MaterialProperty<@Nullable String> CHEMICAL_NAME = new MaterialProperty<>(null);
    public static final MaterialProperty<@Nullable String> CHEMICAL_FORMULA = new MaterialProperty<>(null);
    public static final MaterialProperty<@Nullable Double> MOLAR_MASS = new MaterialProperty<>(null);
    public static final MaterialProperty<@Nullable Integer> FORMAL_CHARGE = new MaterialProperty<>(null);
    public static final MaterialProperty<List<String>> RESOURCE_TAGS = new MaterialProperty<>(List.of());

    public final T defaultValue;

    public MaterialProperty(T defaultValue) {
        this.defaultValue = defaultValue;
        PROPERTIES_LIST.add(this);
    }
}
