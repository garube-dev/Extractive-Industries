package com.garube.extractiveindustries.materials;

import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.materials.part.MaterialItemPart;
import com.garube.extractiveindustries.materials.part.PartKey;
import com.garube.extractiveindustries.materials.part.PartKeyProvider;
import com.garube.extractiveindustries.materials.part.PartTemplate;
import com.garube.extractiveindustries.materials.property.MaterialHardness;
import com.garube.extractiveindustries.materials.property.MaterialProperty;
import com.garube.extractiveindustries.materials.recipe.builder.MaterialRecipeBuilder;
import com.garube.extractiveindustries.materials.set.MaterialSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

public final class MaterialBuilder {
    private final Map<PartKey, MaterialItemPart> partsMap = new TreeMap<>();
    private final Map<MaterialProperty<?>, Object> properties = new IdentityHashMap<>();
    private final String englishName;
    private final String materialName;
    private final Queue<RecipeAction> recipesActions = new LinkedList<>();
    private @Nullable SaltBuilder saltBuilder;
    private @Nullable ToolAndArmorBuilder toolAndArmorBuilder;

    public MaterialBuilder(String englishName, String materialName) {
        this.englishName = englishName;
        this.materialName = materialName;
        for (MaterialProperty<?> prop : MaterialProperty.PROPERTIES) {
            properties.put(prop, prop.defaultValue);
        }
    }

    public String getMaterialName() {
        return materialName;
    }

    public String getEnglishName() {
        return englishName;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(MaterialProperty<T> prop) {
        return (T) properties.get(prop);
    }

    public boolean hasPart(PartKeyProvider part) {
        return partsMap.containsKey(part.key());
    }

    public <T> MaterialBuilder set(MaterialProperty<T> prop, T value) {
        this.properties.put(prop, value);
        return this;
    }

    public MaterialBuilder color(int meanRgb) {
        return set(MaterialProperty.MEAN_RGB, meanRgb & 0xFFFFFF);
    }

    public MaterialBuilder gradient(int... gradientColors) {
        if (gradientColors.length == 0) {
            throw new IllegalArgumentException("Gradient colors must not be empty for material " + materialName);
        }
        int[] masked = new int[gradientColors.length];
        for (int i = 0; i < gradientColors.length; i++) {
            masked[i] = gradientColors[i] & 0xFFFFFF;
        }
        set(MaterialProperty.GRADIENT_COLORS, masked);
        if (Integer.valueOf(0).equals(properties.get(MaterialProperty.MEAN_RGB))) {
            set(MaterialProperty.MEAN_RGB, masked[masked.length / 2]);
        }
        return this;
    }

    public MaterialBuilder coloramp(String colorampName) {
        return set(MaterialProperty.COLORAMP_NAME, colorampName);
    }

    public MaterialBuilder set(MaterialSet materialSet) {
        return set(MaterialProperty.SET, materialSet);
    }

    public MaterialBuilder hardness(MaterialHardness hardness) {
        return set(MaterialProperty.HARDNESS, hardness);
    }

    public MaterialBuilder chemicalName(String chemicalName) {
        return set(MaterialProperty.CHEMICAL_NAME, chemicalName);
    }

    public MaterialBuilder chemicalFormula(String formula) {
        return set(MaterialProperty.CHEMICAL_FORMULA, formula);
    }

    public MaterialBuilder molarMass(double molarMass) {
        return set(MaterialProperty.MOLAR_MASS, molarMass);
    }

    public MaterialBuilder formalCharge(int formalCharge) {
        return set(MaterialProperty.FORMAL_CHARGE, formalCharge);
    }

    public MaterialBuilder charge(int charge) {
        return formalCharge(charge);
    }

    public MaterialBuilder saltCation(String formula, double molarMass, int cationCharge) {
        getOrCreateSaltBuilder().cationChemical(formula, molarMass, cationCharge);
        return this;
    }

    public MaterialBuilder saltCation(String formula, boolean polyatomic, double molarMass, int cationCharge) {
        getOrCreateSaltBuilder().cationChemical(formula, polyatomic, molarMass, cationCharge);
        return this;
    }

    public MaterialBuilder resourceTags(String... tags) {
        return set(MaterialProperty.RESOURCE_TAGS, List.of(tags));
    }

    public MaterialBuilder salt(boolean isSalt) {
        return set(MaterialProperty.IS_SALT, isSalt);
    }

    public MaterialBuilder salt(SaltAnion anion) {
        getOrCreateSaltBuilder().anion(anion);
        return this;
    }

    public MaterialBuilder salt(SaltAnion anion, Consumer<SaltBuilder.SaltAnionOptions> configurer) {
        getOrCreateSaltBuilder().anion(anion, configurer);
        return this;
    }

    public MaterialBuilder salt(SaltAnion anion, int... gradientColors) {
        getOrCreateSaltBuilder().anion(anion, opts -> SaltBuilder.applyColorOrGradient(opts, gradientColors));
        return this;
    }

    public MaterialBuilder salt(SaltAnion anion, String chemicalFormula, int... gradientColors) {
        getOrCreateSaltBuilder().anion(anion, opts -> SaltBuilder.applyFormulaAndColor(opts, chemicalFormula, gradientColors));
        return this;
    }

    public MaterialBuilder salts(SaltAnion... anions) {
        getOrCreateSaltBuilder().anions(anions);
        return this;
    }

    public MaterialBuilder salts(Consumer<SaltBuilder> configurer) {
        configurer.accept(getOrCreateSaltBuilder());
        return this;
    }

    public MaterialBuilder allSalts() {
        getOrCreateSaltBuilder().allAnions();
        return this;
    }

    public MaterialBuilder allSalts(Consumer<SaltBuilder.SaltAnionOptions> configurer) {
        getOrCreateSaltBuilder().allAnions(configurer);
        return this;
    }

    public MaterialBuilder saltName(SaltAnion anion, String englishName) {
        getOrCreateSaltBuilder().saltName(anion, englishName);
        return this;
    }

    public MaterialBuilder saltName(SaltAnion anion, String englishName, String saltId) {
        getOrCreateSaltBuilder().saltName(anion, englishName, saltId);
        return this;
    }

    private SaltBuilder getOrCreateSaltBuilder() {
        if (saltBuilder == null) {
            saltBuilder = SaltBuilder.forCation(englishName, materialName);
        }
        return saltBuilder;
    }

    public List<MaterialBuilder> toSaltMaterialBuilders() {
        if (saltBuilder == null || !saltBuilder.hasAnyAnions()) {
            return List.of();
        }
        saltBuilder.inheritColorDefaults(
                (Integer) properties.get(MaterialProperty.MEAN_RGB),
                (int[]) properties.get(MaterialProperty.GRADIENT_COLORS),
                (String) properties.get(MaterialProperty.COLORAMP_NAME)
        );
        return saltBuilder.toMaterialBuilders();
    }

    public MaterialBuilder toolsAndArmor(Consumer<ToolAndArmorBuilder> configurer) {
        configurer.accept(getOrCreateToolAndArmorBuilder());
        return this;
    }

    public MaterialBuilder equipment(Consumer<ToolAndArmorBuilder> configurer) {
        return toolsAndArmor(configurer);
    }

    public MaterialBuilder tools(Consumer<ToolAndArmorBuilder.ToolOptions> configurer) {
        getOrCreateToolAndArmorBuilder().tools(configurer);
        return this;
    }

    public MaterialBuilder armor(Consumer<ToolAndArmorBuilder.ArmorOptions> configurer) {
        getOrCreateToolAndArmorBuilder().armor(configurer);
        return this;
    }

    private ToolAndArmorBuilder getOrCreateToolAndArmorBuilder() {
        if (toolAndArmorBuilder == null) {
            toolAndArmorBuilder = ToolAndArmorBuilder.forMaterial(englishName, materialName);
        }
        return toolAndArmorBuilder;
    }

    public @Nullable ToolAndArmorBuilder toToolAndArmorBuilder() {
        if (toolAndArmorBuilder == null || !toolAndArmorBuilder.isEnabled()) {
            return null;
        }
        TagKey<Item> defaultRepairTag = resolveDefaultEquipmentRepairTag();
        toolAndArmorBuilder.inheritMaterialDefaults(
                (Integer) properties.get(MaterialProperty.MEAN_RGB),
                (int[]) properties.get(MaterialProperty.GRADIENT_COLORS),
                (String) properties.get(MaterialProperty.COLORAMP_NAME),
                (MaterialSet) properties.get(MaterialProperty.SET),
                defaultRepairTag
        );
        return toolAndArmorBuilder;
    }

    private TagKey<Item> resolveDefaultEquipmentRepairTag() {
        MaterialItemPart repairPart = partsMap.get(EiParts.INGOT.key());
        if (repairPart == null) {
            repairPart = partsMap.get(EiParts.GEM.key());
        }
        if (repairPart != null) {
            String taggedItemId = repairPart.getTaggedItemId();
            if (taggedItemId.startsWith("#")) {
                return ItemTags.create(ResourceLocation.parse(taggedItemId.substring(1)));
            }
        }
        String prefix = partsMap.containsKey(EiParts.GEM.key()) && !partsMap.containsKey(EiParts.INGOT.key())
                ? "gems/"
                : "ingots/";
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", prefix + materialName));
    }

    public MaterialBuilder addParts(PartTemplate... providers) {
        for (PartTemplate provider : providers) {
            addPart(provider.create(materialName, englishName));
        }
        return this;
    }

    public MaterialBuilder addMaterialItemParts(MaterialItemPart... parts) {
        for (MaterialItemPart part : parts) {
            addPart(part);
        }
        return this;
    }

    public MaterialBuilder addParts(List<?> parts) {
        for (Object part : parts) {
            if (part instanceof MaterialItemPart itemPart) {
                addMaterialItemParts(itemPart);
            } else if (part instanceof PartTemplate template) {
                addMaterialItemParts(template.create(materialName, englishName));
            } else {
                throw new IllegalArgumentException("Invalid part type: " + part.getClass());
            }
        }
        return this;
    }

    private void addPart(MaterialItemPart part) {
        if (partsMap.put(part.key(), part) != null) {
            throw new IllegalStateException("Part " + part.key() + " is already registered for material " + materialName);
        }
    }

    @SafeVarargs
    public final MaterialBuilder addRecipes(Consumer<RecipeContext>... consumers) {
        recipesActions.add(new RecipeAction() {
            @Override
            void apply(RecipeContext recipeContext) {
                for (Consumer<RecipeContext> consumer : consumers) {
                    consumer.accept(recipeContext);
                }
            }
        });
        return this;
    }

    public MaterialBuilder cancelRecipes(String... recipeIds) {
        recipesActions.add(new RecipeAction() {
            @Override
            void apply(RecipeContext context) {
                for (String recipeId : recipeIds) {
                    context.removeRecipe(recipeId);
                }
            }
        });
        return this;
    }

    public Material build(RegisteringEvent... events) {
        PartContext context = new PartContext();
        for (MaterialItemPart part : partsMap.values()) {
            part.register(context);
        }
        for (RegisteringEvent event : events) {
            event.onRegister(context);
        }
        return new Material(materialName, englishName, Collections.unmodifiableMap(properties), Collections.unmodifiableMap(partsMap), this::buildRecipes);
    }

    public void buildRecipes(RecipeOutput output) {
        Map<String, MaterialRecipeBuilder> recipesMap = new HashMap<>();
        RecipeContext recipeContext = new RecipeContext(recipesMap);
        for (RecipeAction action : recipesActions) {
            action.apply(recipeContext);
        }
        for (MaterialRecipeBuilder builder : recipesMap.values()) {
            builder.save(output);
        }
    }

    public class PartContext {
        public String getMaterialName() {
            return materialName;
        }

        public String getMaterialEnglishName() {
            return englishName;
        }

        public @Nullable MaterialItemPart getMaterialPart(PartKeyProvider part) {
            return partsMap.get(part.key());
        }

        @SuppressWarnings("unchecked")
        public <T> T get(MaterialProperty<T> prop) {
            return (T) properties.get(prop);
        }
    }

    public class RecipeContext {
        private final Map<String, MaterialRecipeBuilder> recipesMap;

        public RecipeContext(Map<String, MaterialRecipeBuilder> recipesMap) {
            this.recipesMap = recipesMap;
        }

        public void addRecipe(MaterialRecipeBuilder builder) {
            if (recipesMap.containsKey(builder.getRecipeId())) {
                if (recipesMap.get(builder.getRecipeId()).isCanceled()) {
                    recipesMap.remove(builder.getRecipeId());
                } else {
                    throw new IllegalStateException(
                            "Duplicate registration of recipe " + builder.getRecipeId() + " for Material " + getMaterialName());
                }
            }
            recipesMap.put(builder.getRecipeId(), builder);
        }

        public void removeRecipe(String recipeId) {
            if (recipesMap.remove(recipeId) == null) {
                throw new IllegalArgumentException("Recipe does not exist and cannot be cancelled: " + recipeId + " for Material " + materialName);
            }
        }

        public @Nullable MaterialItemPart getPart(PartKeyProvider part) {
            return partsMap.get(part.key());
        }

        public boolean hasInternalPart(PartKeyProvider partKey) {
            MaterialItemPart part = getPart(partKey);
            return part != null && part.isInternal();
        }

        public String getMaterialName() {
            return materialName;
        }

        @SuppressWarnings("unchecked")
        public <T> T get(MaterialProperty<T> prop) {
            return (T) properties.get(prop);
        }
    }

    public abstract static class RecipeAction {
        abstract void apply(RecipeContext context);
    }

    @FunctionalInterface
    public interface RegisteringEvent {
        void onRegister(PartContext context);
    }
}
