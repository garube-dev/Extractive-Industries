package com.garube.extractiveindustries.materials;

import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.materials.part.PartTemplate;
import com.garube.extractiveindustries.materials.property.MaterialHardness;
import com.garube.extractiveindustries.materials.recipe.StandardRecipes;
import com.garube.extractiveindustries.materials.set.MaterialBlockSet;
import com.garube.extractiveindustries.materials.set.MaterialSet;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

public final class SaltBuilder {
    private final @Nullable String defaultEnglishName;
    private final @Nullable String defaultSaltName;
    private @Nullable String cationEnglishName;
    private @Nullable String cationId;
    private @Nullable String cationFormula;
    private boolean cationPolyatomic = false;
    private @Nullable Double cationMolarMass;
    private @Nullable Integer cationCharge;

    private @Nullable Integer meanRgb;
    private int @Nullable [] gradientColors;
    private @Nullable String colorampName;
    private MaterialSet materialSet = MaterialSet.COMMON;
    private MaterialHardness hardness = MaterialHardness.SOFT;
    private @Nullable String chemicalName;
    private @Nullable String chemicalFormula;
    private @Nullable Double molarMass;
    private @Nullable Integer formalCharge;
    private final List<String> extraResourceTags = new ArrayList<>();
    private @Nullable MaterialBlockSet blockSet = MaterialBlockSet.REDSTONE;
    private boolean includeStandardParts = true;
    private boolean includeStandardRecipes = true;
    private final List<PartTemplate> extraParts = new ArrayList<>();
    private final List<Consumer<MaterialBuilder.RecipeContext>> extraRecipes = new ArrayList<>();

    private final EnumMap<SaltAnion, SaltAnionOptions> selectedAnions = new EnumMap<>(SaltAnion.class);

    private SaltBuilder(@Nullable String englishName, @Nullable String saltName) {
        this.defaultEnglishName = englishName;
        this.defaultSaltName = saltName;
    }

    public static SaltBuilder create() {
        return new SaltBuilder(null, null);
    }

    public static SaltBuilder create(String englishName, String saltName) {
        return new SaltBuilder(englishName, saltName);
    }

    public static SaltBuilder forCation(String cationEnglishName) {
        return create().cation(cationEnglishName);
    }

    public static SaltBuilder forCation(String cationEnglishName, String cationId) {
        return create().cation(cationEnglishName, cationId);
    }

    public SaltBuilder cation(String cationEnglishName) {
        return cation(cationEnglishName, toId(cationEnglishName));
    }

    public SaltBuilder cation(String cationEnglishName, String cationId) {
        if (cationEnglishName.isBlank()) {
            throw new IllegalArgumentException("Cation English name must not be blank");
        }
        if (cationId.isBlank()) {
            throw new IllegalArgumentException("Cation id must not be blank");
        }
        this.cationEnglishName = cationEnglishName;
        this.cationId = cationId;
        return this;
    }

    public SaltBuilder chloride() {
        return anion(SaltAnion.CHLORIDE);
    }

    public SaltBuilder chloride(int... gradientColors) {
        return anion(SaltAnion.CHLORIDE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder chloride(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.CHLORIDE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder chloride(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.CHLORIDE, configurer);
    }

    public SaltBuilder fluoride() {
        return anion(SaltAnion.FLUORIDE);
    }

    public SaltBuilder fluoride(int... gradientColors) {
        return anion(SaltAnion.FLUORIDE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder fluoride(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.FLUORIDE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder fluoride(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.FLUORIDE, configurer);
    }

    public SaltBuilder carbonate() {
        return anion(SaltAnion.CARBONATE);
    }

    public SaltBuilder carbonate(int... gradientColors) {
        return anion(SaltAnion.CARBONATE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder carbonate(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.CARBONATE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder carbonate(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.CARBONATE, configurer);
    }

    public SaltBuilder sulfate() {
        return anion(SaltAnion.SULFATE);
    }

    public SaltBuilder sulfate(int... gradientColors) {
        return anion(SaltAnion.SULFATE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder sulfate(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.SULFATE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder sulfate(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.SULFATE, configurer);
    }

    public SaltBuilder phosphate() {
        return anion(SaltAnion.PHOSPHATE);
    }

    public SaltBuilder phosphate(int... gradientColors) {
        return anion(SaltAnion.PHOSPHATE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder phosphate(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.PHOSPHATE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder phosphate(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.PHOSPHATE, configurer);
    }

    public SaltBuilder nitrate() {
        return anion(SaltAnion.NITRATE);
    }

    public SaltBuilder nitrate(int... gradientColors) {
        return anion(SaltAnion.NITRATE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder nitrate(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.NITRATE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder nitrate(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.NITRATE, configurer);
    }

    public SaltBuilder hydroxide() {
        return anion(SaltAnion.HYDROXIDE);
    }

    public SaltBuilder hydroxide(int... gradientColors) {
        return anion(SaltAnion.HYDROXIDE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder hydroxide(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.HYDROXIDE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder hydroxide(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.HYDROXIDE, configurer);
    }

    public SaltBuilder oxide() {
        return anion(SaltAnion.OXIDE);
    }

    public SaltBuilder oxide(int... gradientColors) {
        return anion(SaltAnion.OXIDE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder oxide(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.OXIDE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder oxide(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.OXIDE, configurer);
    }

    public SaltBuilder sulfide() {
        return anion(SaltAnion.SULFIDE);
    }

    public SaltBuilder sulfide(int... gradientColors) {
        return anion(SaltAnion.SULFIDE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder sulfide(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.SULFIDE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder sulfide(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.SULFIDE, configurer);
    }

    public SaltBuilder borate() {
        return anion(SaltAnion.BORATE);
    }

    public SaltBuilder borate(int... gradientColors) {
        return anion(SaltAnion.BORATE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder borate(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.BORATE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder borate(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.BORATE, configurer);
    }

    public SaltBuilder acetate() {
        return anion(SaltAnion.ACETATE);
    }

    public SaltBuilder acetate(int... gradientColors) {
        return anion(SaltAnion.ACETATE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder acetate(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.ACETATE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder acetate(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.ACETATE, configurer);
    }

    public SaltBuilder tungstate() {
        return anion(SaltAnion.TUNGSTATE);
    }

    public SaltBuilder tungstate(int... gradientColors) {
        return anion(SaltAnion.TUNGSTATE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder tungstate(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.TUNGSTATE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder tungstate(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.TUNGSTATE, configurer);
    }

    public SaltBuilder cyanide() {
        return anion(SaltAnion.CYANIDE);
    }

    public SaltBuilder cyanide(int... gradientColors) {
        return anion(SaltAnion.CYANIDE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder cyanide(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.CYANIDE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder cyanide(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.CYANIDE, configurer);
    }

    public SaltBuilder arsenate() {
        return anion(SaltAnion.ARSENATE);
    }

    public SaltBuilder arsenate(int... gradientColors) {
        return anion(SaltAnion.ARSENATE, opts -> applyColorOrGradient(opts, gradientColors));
    }

    public SaltBuilder arsenate(String chemicalFormula, int... gradientColors) {
        return anion(SaltAnion.ARSENATE, opts -> applyFormulaAndColor(opts, chemicalFormula, gradientColors));
    }

    public SaltBuilder arsenate(Consumer<SaltAnionOptions> configurer) {
        return anion(SaltAnion.ARSENATE, configurer);
    }

    public SaltBuilder anion(SaltAnion anion) {
        selectedAnions.computeIfAbsent(anion, k -> new SaltAnionOptions());
        return this;
    }

    public SaltBuilder anion(SaltAnion anion, Consumer<SaltAnionOptions> configurer) {
        SaltAnionOptions options = selectedAnions.computeIfAbsent(anion, k -> new SaltAnionOptions());
        configurer.accept(options);
        return this;
    }

    public SaltBuilder anions(SaltAnion... anions) {
        for (SaltAnion anion : anions) {
            anion(anion);
        }
        return this;
    }

    public SaltBuilder allAnions() {
        return anions(SaltAnion.values());
    }

    public SaltBuilder allAnions(Consumer<SaltAnionOptions> configurer) {
        for (SaltAnion anion : SaltAnion.values()) {
            anion(anion, configurer);
        }
        return this;
    }

    public SaltBuilder saltName(SaltAnion anion, String englishName) {
        return anion(anion, opts -> opts.name(englishName));
    }

    public SaltBuilder saltName(SaltAnion anion, String englishName, String saltId) {
        return anion(anion, opts -> opts.name(englishName, saltId));
    }

    public SaltBuilder color(int meanRgb) {
        this.meanRgb = meanRgb & 0xFFFFFF;
        return this;
    }

    public SaltBuilder gradient(int... colors) {
        if (colors.length == 0) {
            throw new IllegalArgumentException("Gradient colors must not be empty");
        }
        this.gradientColors = colors.clone();
        return this;
    }

    public SaltBuilder coloramp(String colorampName) {
        this.colorampName = colorampName;
        return this;
    }

    public SaltBuilder shiny() {
        this.materialSet = MaterialSet.SHINY;
        return this;
    }

    public SaltBuilder common() {
        this.materialSet = MaterialSet.COMMON;
        return this;
    }

    public SaltBuilder materialSet(MaterialSet set) {
        this.materialSet = set;
        return this;
    }

    public SaltBuilder hardness(MaterialHardness hardness) {
        this.hardness = hardness;
        return this;
    }

    public SaltBuilder cationChemical(String formula, double molarMass, int cationCharge) {
        return cationChemical(formula, false, molarMass, cationCharge);
    }

    public SaltBuilder cationChemical(String formula, boolean polyatomic, double molarMass, int cationCharge) {
        if (formula.isBlank()) {
            throw new IllegalArgumentException("Cation formula must not be blank");
        }
        if (cationCharge <= 0) {
            throw new IllegalArgumentException("Cation charge must be positive: " + cationCharge);
        }
        this.cationFormula = formula;
        this.cationPolyatomic = polyatomic;
        this.cationMolarMass = molarMass;
        this.cationCharge = cationCharge;
        return this;
    }

    public SaltBuilder chemicalName(String chemicalName) {
        this.chemicalName = chemicalName;
        return this;
    }

    public SaltBuilder chemicalFormula(String formula) {
        this.chemicalFormula = formula;
        return this;
    }

    public SaltBuilder molarMass(double molarMass) {
        this.molarMass = molarMass;
        return this;
    }

    public SaltBuilder formalCharge(int formalCharge) {
        this.formalCharge = formalCharge;
        return this;
    }

    public SaltBuilder charge(int charge) {
        return formalCharge(charge);
    }

    public SaltBuilder resourceTags(String... tags) {
        extraResourceTags.addAll(List.of(tags));
        return this;
    }

    public SaltBuilder blockSet(@Nullable MaterialBlockSet blockSet) {
        this.blockSet = blockSet;
        return this;
    }

    public SaltBuilder noBlock() {
        this.blockSet = null;
        return this;
    }

    public SaltBuilder withoutStandardParts() {
        this.includeStandardParts = false;
        return this;
    }

    public SaltBuilder withoutStandardRecipes() {
        this.includeStandardRecipes = false;
        return this;
    }

    public SaltBuilder addParts(PartTemplate... parts) {
        extraParts.addAll(List.of(parts));
        return this;
    }

    public SaltBuilder addRecipes(Consumer<MaterialBuilder.RecipeContext> recipes) {
        extraRecipes.add(recipes);
        return this;
    }

    public List<MaterialBuilder> toMaterialBuilders() {
        if (selectedAnions.isEmpty()) {
            if (defaultEnglishName == null || defaultSaltName == null) {
                throw new IllegalStateException("SaltBuilder with cation '" + cationEnglishName
                        + "' must enable at least one anion (.chloride(), .fluoride(), .carbonate(), .sulfate(), .phosphate(), .nitrate(), .hydroxide(), .oxide(), .sulfide(), .borate(), .acetate(), .tungstate(), .arsenate(), or .allAnions())");
            }
            return List.of(buildSingleSalt(defaultEnglishName, defaultSaltName, cationId, null, null, defaultEnglishName));
        }

        String effCationEnglish = cationEnglishName != null ? cationEnglishName : defaultEnglishName;
        String effCationId = cationId != null ? cationId : defaultSaltName;
        if (effCationEnglish == null || effCationEnglish.isBlank() || effCationId == null || effCationId.isBlank()) {
            throw new IllegalStateException("A cation must be specified when anion options are configured on SaltBuilder");
        }

        List<MaterialBuilder> builders = new ArrayList<>(selectedAnions.size());
        for (Map.Entry<SaltAnion, SaltAnionOptions> entry : selectedAnions.entrySet()) {
            SaltAnion anion = entry.getKey();
            SaltAnionOptions opts = entry.getValue();
            String defaultGeneratedEnglishName = effCationEnglish + " " + anion.englishName();
            String englishName = opts.englishName != null ? opts.englishName : defaultGeneratedEnglishName;
            String saltName = opts.saltId != null ? opts.saltId : effCationId + "_" + anion.id();
            builders.add(buildSingleSalt(englishName, saltName, effCationId, anion, opts, defaultGeneratedEnglishName));
        }
        return List.copyOf(builders);
    }

    public MaterialBuilder toMaterialBuilder() {
        List<MaterialBuilder> builders = toMaterialBuilders();
        if (builders.size() != 1) {
            throw new IllegalStateException("Use toMaterialBuilders() when multiple salt anions are configured (" + builders.size() + " salts)");
        }
        return builders.getFirst();
    }

    private MaterialBuilder buildSingleSalt(
            String englishName,
            String saltName,
            @Nullable String effCationId,
            @Nullable SaltAnion anion,
            @Nullable SaltAnionOptions opts,
            String defaultGeneratedEnglishName
    ) {
        MaterialBuilder builder = new MaterialBuilder(englishName, saltName)
                .salt(true)
                .hardness(opts != null && opts.hardness != null ? opts.hardness : this.hardness)
                .set(opts != null && opts.materialSet != null ? opts.materialSet : this.materialSet);

        boolean optsOverrodeColor = opts != null && (opts.gradientColors != null || opts.meanRgb != null);
        int[] effGradient = optsOverrodeColor ? opts.gradientColors : this.gradientColors;
        Integer effMeanRgb = optsOverrodeColor ? opts.meanRgb : this.meanRgb;
        if (effGradient != null) {
            builder.gradient(effGradient);
        }
        if (effMeanRgb != null) {
            builder.color(effMeanRgb);
        }

        String effColoramp = opts != null && opts.colorampName != null ? opts.colorampName : this.colorampName;
        if (effColoramp != null) {
            builder.coloramp(effColoramp);
        }

        String effChemicalName = opts != null && opts.chemicalName != null
                ? opts.chemicalName
                : (this.chemicalName != null ? this.chemicalName : (anion != null ? defaultGeneratedEnglishName : null));
        if (effChemicalName != null) {
            builder.chemicalName(effChemicalName);
        }

        String computedFormula = null;
        Double computedMolarMass = null;
        Integer computedFormalCharge = null;
        if (anion != null
                && this.cationFormula != null
                && this.cationMolarMass != null
                && this.cationCharge != null
                && this.cationCharge > 0) {
            int anionAbsCharge = Math.abs(anion.formalCharge());
            int gcd = gcd(this.cationCharge, anionAbsCharge);
            int cationCount = anionAbsCharge / gcd;
            int anionCount = this.cationCharge / gcd;
            computedFormula = formatIonCount(this.cationFormula, this.cationPolyatomic, cationCount)
                    + formatIonCount(anion.formula(), anion.polyatomic(), anionCount);
            computedMolarMass = Math.round((cationCount * this.cationMolarMass + anionCount * anion.molarMass()) * 100.0) / 100.0;
            computedFormalCharge = 0;
        }

        String effFormula = opts != null && opts.chemicalFormula != null
                ? opts.chemicalFormula
                : (this.chemicalFormula != null ? this.chemicalFormula : computedFormula);
        if (effFormula != null) {
            builder.chemicalFormula(effFormula);
        }

        Double effMolarMass = opts != null && opts.molarMass != null
                ? opts.molarMass
                : (this.molarMass != null ? this.molarMass : computedMolarMass);
        if (effMolarMass != null) {
            builder.molarMass(effMolarMass);
        }

        Integer effFormalCharge = opts != null && opts.formalCharge != null
                ? opts.formalCharge
                : (this.formalCharge != null ? this.formalCharge : computedFormalCharge);
        if (effFormalCharge != null) {
            builder.formalCharge(effFormalCharge);
        }

        Set<String> tags = new LinkedHashSet<>();
        if (effCationId != null) {
            tags.add(effCationId);
        }
        if (anion != null) {
            tags.add(anion.id());
        }
        tags.addAll(this.extraResourceTags);
        if (opts != null) {
            tags.addAll(opts.extraResourceTags);
        }
        if (!tags.isEmpty()) {
            builder.resourceTags(tags.toArray(String[]::new));
        }

        boolean effStandardParts = opts != null && opts.includeStandardParts != null
                ? opts.includeStandardParts
                : this.includeStandardParts;
        MaterialBlockSet effBlockSet = opts != null && opts.blockSetOverridden ? opts.blockSet : this.blockSet;
        if (effStandardParts) {
            builder.addParts(EiParts.SALT_PARTS);
            if (effBlockSet != null) {
                builder.addParts(EiParts.BLOCK.ofSalt(effBlockSet));
            }
        }
        if (!this.extraParts.isEmpty()) {
            builder.addParts(this.extraParts);
        }
        if (opts != null && !opts.extraParts.isEmpty()) {
            builder.addParts(opts.extraParts);
        }

        boolean effStandardRecipes = opts != null && opts.includeStandardRecipes != null
                ? opts.includeStandardRecipes
                : this.includeStandardRecipes;
        if (effStandardRecipes) {
            builder.addRecipes(StandardRecipes::apply);
        }
        for (Consumer<MaterialBuilder.RecipeContext> recipeConsumer : this.extraRecipes) {
            builder.addRecipes(recipeConsumer);
        }
        if (opts != null) {
            for (Consumer<MaterialBuilder.RecipeContext> recipeConsumer : opts.extraRecipes) {
                builder.addRecipes(recipeConsumer);
            }
        }
        return builder;
    }

    private static int gcd(int a, int b) {
        while (b != 0) {
            int tmp = a % b;
            a = b;
            b = tmp;
        }
        return Math.max(1, a);
    }

    private static String formatIonCount(String formula, boolean polyatomic, int count) {
        if (count <= 1) {
            return formula;
        }
        String sub = toSubscript(count);
        return polyatomic ? "(" + formula + ")" + sub : formula + sub;
    }

    private static String toSubscript(int count) {
        String digits = Integer.toString(count);
        StringBuilder sb = new StringBuilder(digits.length());
        for (int i = 0; i < digits.length(); i++) {
            char c = digits.charAt(i);
            sb.append((char) ('₀' + (c - '0')));
        }
        return sb.toString();
    }

    boolean hasAnyAnions() {
        return !selectedAnions.isEmpty();
    }

    void inheritColorDefaults(@Nullable Integer defaultMeanRgb, int @Nullable [] defaultGradientColors, @Nullable String defaultColorampName) {
        if (this.gradientColors == null && this.meanRgb == null) {
            if (defaultGradientColors != null && defaultGradientColors.length > 0) {
                this.gradientColors = defaultGradientColors.clone();
            } else if (defaultMeanRgb != null && defaultMeanRgb != 0) {
                this.meanRgb = defaultMeanRgb & 0xFFFFFF;
            }
        }
        if (this.colorampName == null && defaultColorampName != null) {
            this.colorampName = defaultColorampName;
        }
    }

    static void applyColorOrGradient(SaltAnionOptions opts, int... gradientColors) {
        if (gradientColors.length == 1) {
            opts.color(gradientColors[0]);
        } else if (gradientColors.length > 1) {
            opts.gradient(gradientColors);
        }
    }

    static void applyFormulaAndColor(SaltAnionOptions opts, String chemicalFormula, int... gradientColors) {
        opts.chemicalFormula(chemicalFormula);
        applyColorOrGradient(opts, gradientColors);
    }

    private static String toId(String englishName) {
        String id = englishName.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (id.isEmpty()) {
            throw new IllegalArgumentException("Could not derive registry id from cation name: " + englishName);
        }
        return id;
    }

    public static final class SaltAnionOptions {
        private @Nullable String englishName;
        private @Nullable String saltId;
        private @Nullable Integer meanRgb;
        private int @Nullable [] gradientColors;
        private @Nullable String colorampName;
        private @Nullable MaterialSet materialSet;
        private @Nullable MaterialHardness hardness;
        private @Nullable String chemicalName;
        private @Nullable String chemicalFormula;
        private @Nullable Double molarMass;
        private @Nullable Integer formalCharge;
        private final List<String> extraResourceTags = new ArrayList<>();
        private @Nullable MaterialBlockSet blockSet;
        private boolean blockSetOverridden = false;
        private @Nullable Boolean includeStandardParts;
        private @Nullable Boolean includeStandardRecipes;
        private final List<PartTemplate> extraParts = new ArrayList<>();
        private final List<Consumer<MaterialBuilder.RecipeContext>> extraRecipes = new ArrayList<>();

        public SaltAnionOptions name(String englishName) {
            if (englishName.isBlank()) {
                throw new IllegalArgumentException("Custom salt English name must not be blank");
            }
            this.englishName = englishName;
            return this;
        }

        public SaltAnionOptions name(String englishName, String saltId) {
            return name(englishName).id(saltId);
        }

        public SaltAnionOptions englishName(String englishName) {
            return name(englishName);
        }

        public SaltAnionOptions id(String saltId) {
            if (saltId.isBlank()) {
                throw new IllegalArgumentException("Custom salt id must not be blank");
            }
            this.saltId = saltId;
            return this;
        }

        public SaltAnionOptions color(int meanRgb) {
            this.meanRgb = meanRgb & 0xFFFFFF;
            return this;
        }

        public SaltAnionOptions gradient(int... colors) {
            if (colors.length == 0) {
                throw new IllegalArgumentException("Gradient colors must not be empty");
            }
            this.gradientColors = colors.clone();
            return this;
        }

        public SaltAnionOptions coloramp(String colorampName) {
            this.colorampName = colorampName;
            return this;
        }

        public SaltAnionOptions shiny() {
            this.materialSet = MaterialSet.SHINY;
            return this;
        }

        public SaltAnionOptions common() {
            this.materialSet = MaterialSet.COMMON;
            return this;
        }

        public SaltAnionOptions materialSet(MaterialSet set) {
            this.materialSet = set;
            return this;
        }

        public SaltAnionOptions hardness(MaterialHardness hardness) {
            this.hardness = hardness;
            return this;
        }

        public SaltAnionOptions chemicalName(String chemicalName) {
            this.chemicalName = chemicalName;
            return this;
        }

        public SaltAnionOptions chemicalFormula(String formula) {
            this.chemicalFormula = formula;
            return this;
        }

        public SaltAnionOptions molarMass(double molarMass) {
            this.molarMass = molarMass;
            return this;
        }

        public SaltAnionOptions formalCharge(int formalCharge) {
            this.formalCharge = formalCharge;
            return this;
        }

        public SaltAnionOptions charge(int charge) {
            return formalCharge(charge);
        }

        public SaltAnionOptions resourceTags(String... tags) {
            extraResourceTags.addAll(List.of(tags));
            return this;
        }

        public SaltAnionOptions blockSet(@Nullable MaterialBlockSet blockSet) {
            this.blockSet = blockSet;
            this.blockSetOverridden = true;
            return this;
        }

        public SaltAnionOptions noBlock() {
            return blockSet(null);
        }

        public SaltAnionOptions withoutStandardParts() {
            this.includeStandardParts = false;
            return this;
        }

        public SaltAnionOptions withoutStandardRecipes() {
            this.includeStandardRecipes = false;
            return this;
        }

        public SaltAnionOptions addParts(PartTemplate... parts) {
            extraParts.addAll(List.of(parts));
            return this;
        }

        public SaltAnionOptions addRecipes(Consumer<MaterialBuilder.RecipeContext> recipes) {
            extraRecipes.add(recipes);
            return this;
        }
    }
}
