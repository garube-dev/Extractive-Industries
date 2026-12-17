package com.garube.extractiveindustries.chemistry;

import com.garube.extractiveindustries.materials.Material;
import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.property.MaterialProperty;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

/**
 * Resolves any potential salt (derived from {@link ChemicalIons} or registered in
 * {@link MaterialRegistry}) without registering Minecraft blocks/items for every pair.
 */
public final class SaltCatalog {
    private static final Map<String, PotentialSalt> CACHE = new ConcurrentHashMap<>();
    private static volatile @Nullable List<ChemicalIon> anionsLongestIdFirst;

    private SaltCatalog() {
    }

    /**
     * Resolves a salt by its registry/catalog ID (e.g., {@code "sodium_chloride"},
     * {@code "iron_ii_sulfate"}, {@code "potassium_permanganate"}).
     */
    public static @Nullable PotentialSalt resolve(String saltId) {
        if (saltId == null || saltId.isBlank()) {
            return null;
        }
        String normalized = saltId.trim().toLowerCase(Locale.ROOT);
        PotentialSalt cached = CACHE.get(normalized);
        if (cached != null) {
            return cached;
        }

        // Check registered MaterialRegistry salts first so curated names/formulas/colors win.
        Material registered = MaterialRegistry.getNullableMaterial(normalized);
        if (registered != null && Boolean.TRUE.equals(registered.get(MaterialProperty.IS_SALT))) {
            PotentialSalt fromMaterial = fromRegisteredMaterial(registered);
            if (fromMaterial != null) {
                CACHE.put(normalized, fromMaterial);
                return fromMaterial;
            }
        }

        // Dynamically split "<cationId>_<anionId>" using longest matching anion suffix.
        for (ChemicalIon anion : getAnionsLongestFirst()) {
            String suffix = "_" + anion.id();
            if (normalized.endsWith(suffix) && normalized.length() > suffix.length()) {
                String cationPart = normalized.substring(0, normalized.length() - suffix.length());
                ChemicalIon cation = ChemicalIons.getCation(cationPart);
                if (cation != null) {
                    PotentialSalt generated = PotentialSalt.of(cation, anion);
                    CACHE.put(normalized, generated);
                    CACHE.put(generated.id(), generated);
                    return generated;
                }
            }
        }
        return null;
    }

    public static PotentialSalt resolveOrCreate(ChemicalIon cation, ChemicalIon anion) {
        PotentialSalt salt = PotentialSalt.of(cation, anion);
        PotentialSalt existing = resolve(salt.id());
        if (existing != null) {
            return existing;
        }
        CACHE.put(salt.id(), salt);
        return salt;
    }

    public static @Nullable PotentialSalt resolve(String cationId, String anionId) {
        ChemicalIon cation = ChemicalIons.getCation(cationId);
        ChemicalIon anion = ChemicalIons.getAnion(anionId);
        if (cation == null || anion == null) {
            return null;
        }
        return resolveOrCreate(cation, anion);
    }

    /**
     * Generates all potential salts across every cation and anion in {@link ChemicalIons}.
     * Intended for in-memory querying/lookup rather than eager Minecraft registry creation.
     */
    public static List<PotentialSalt> allPotentialSalts() {
        List<PotentialSalt> result = new ArrayList<>();
        for (ChemicalIon cation : ChemicalIons.cations()) {
            for (ChemicalIon anion : ChemicalIons.anions()) {
                result.add(resolveOrCreate(cation, anion));
            }
        }
        return List.copyOf(result);
    }

    private static @Nullable PotentialSalt fromRegisteredMaterial(Material material) {
        List<String> tags = material.get(MaterialProperty.RESOURCE_TAGS);
        ChemicalIon cation = null;
        ChemicalIon anion = null;
        if (tags != null) {
            for (String tag : tags) {
                if (cation == null) {
                    cation = ChemicalIons.getCation(tag);
                }
                if (anion == null) {
                    anion = ChemicalIons.getAnion(tag);
                }
            }
        }
        if (cation == null || anion == null) {
            // Try suffix match on material.name if resource tags didn't carry both ions
            for (ChemicalIon candidateAnion : getAnionsLongestFirst()) {
                String suffix = "_" + candidateAnion.id();
                if (material.name.endsWith(suffix) && material.name.length() > suffix.length()) {
                    String prefix = material.name.substring(0, material.name.length() - suffix.length());
                    ChemicalIon candidateCation = ChemicalIons.getCation(prefix);
                    if (candidateCation != null) {
                        cation = candidateCation;
                        anion = candidateAnion;
                        break;
                    }
                }
            }
        }
        if (cation == null || anion == null) {
            return null;
        }

        PotentialSalt base = PotentialSalt.of(cation, anion);
        String formula = material.get(MaterialProperty.CHEMICAL_FORMULA);
        Double molarMass = material.get(MaterialProperty.MOLAR_MASS);
        String chemicalName = material.get(MaterialProperty.CHEMICAL_NAME);
        int rgb = extractMaterialRgb(material, base.rgb());
        return new PotentialSalt(
                material.name,
                material.englishName,
                chemicalName != null ? chemicalName : material.englishName,
                formula != null ? formula : base.formula(),
                molarMass != null ? molarMass : base.molarMass(),
                cation,
                anion,
                base.cationCount(),
                base.anionCount(),
                rgb
        );
    }

    private static int extractMaterialRgb(Material material, int fallback) {
        int[] gradient = material.get(MaterialProperty.GRADIENT_COLORS);
        if (gradient != null && gradient.length > 0) {
            return gradient[gradient.length / 2] & 0xFFFFFF;
        }
        Integer meanRgb = material.get(MaterialProperty.MEAN_RGB);
        if (meanRgb != null && meanRgb != 0) {
            return meanRgb & 0xFFFFFF;
        }
        return fallback;
    }

    private static List<ChemicalIon> getAnionsLongestFirst() {
        List<ChemicalIon> list = anionsLongestIdFirst;
        if (list == null) {
            list = ChemicalIons.anions().stream()
                    .sorted(Comparator.comparingInt((ChemicalIon ion) -> ion.id().length()).reversed())
                    .toList();
            anionsLongestIdFirst = list;
        }
        return list;
    }
}
