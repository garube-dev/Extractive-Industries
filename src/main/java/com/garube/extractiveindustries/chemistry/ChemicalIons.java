package com.garube.extractiveindustries.chemistry;

import com.garube.extractiveindustries.materials.SaltAnion;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Registry of all monatomic cations/anions and oxoanions derived from {@link ChemicalElement}'s
 * {@link ElectronConfiguration}, together with declared non-oxoanion polyatomic ions validated
 * against element oxidation-state bounds.
 */
public final class ChemicalIons {
    private static final Map<String, ChemicalIon> CATIONS = new LinkedHashMap<>();
    private static final Map<String, ChemicalIon> CATION_ALIASES = new LinkedHashMap<>();
    private static final Map<String, ChemicalIon> ANIONS = new LinkedHashMap<>();

    static {
        initIons();
    }

    private ChemicalIons() {
    }

    private static void initIons() {
        // 1. Element-derived monatomic cations and anions + max-oxidation oxoanions
        for (ChemicalElement element : ChemicalElement.values()) {
            List<Integer> cationCharges = element.candidateCationCharges();
            if (!cationCharges.isEmpty()) {
                boolean multiValent = cationCharges.size() > 1;
                for (int i = 0; i < cationCharges.size(); i++) {
                    int charge = cationCharges.get(i);
                    String id = multiValent
                            ? element.id() + "_" + toRomanLower(charge)
                            : element.id();
                    String name = multiValent
                            ? element.englishName() + "(" + toRomanUpper(charge) + ")"
                            : element.englishName();
                    ChemicalIon ion = new ChemicalIon(
                            id,
                            name,
                            element.symbol(),
                            false,
                            charge,
                            Map.of(element, 1),
                            element.defaultRgb()
                    );
                    CATIONS.put(id, ion);
                    if (i == 0 && multiValent) {
                        // Allow bare element IDs like "iron" or "copper" to resolve to the primary oxidation state.
                        CATION_ALIASES.put(element.id(), ion);
                    }
                }
            }

            Integer anionCharge = element.monatomicAnionCharge();
            if (anionCharge != null) {
                String anionId = monatomicAnionId(element);
                String anionName = monatomicAnionName(element);
                ChemicalIon anion = new ChemicalIon(
                        anionId,
                        anionName,
                        element.symbol(),
                        false,
                        anionCharge,
                        Map.of(element, 1),
                        element.defaultRgb()
                );
                ANIONS.put(anionId, anion);
            }

            ChemicalElement.OxoanionSpec oxo = element.maxOxoanion();
            if (oxo != null) {
                String formula = element.symbol() + "O" + toSubscript(oxo.oxygenCount());
                Map<ChemicalElement, Integer> comp = new LinkedHashMap<>();
                comp.put(element, 1);
                comp.put(ChemicalElement.OXYGEN, oxo.oxygenCount());
                ChemicalIon oxoAnion = new ChemicalIon(
                        oxo.id(),
                        oxo.englishName(),
                        formula,
                        true,
                        oxo.charge(),
                        comp,
                        blendRgb(element.defaultRgb(), 0xFFFFFF, 0.45)
                );
                ANIONS.put(oxo.id(), oxoAnion);
            }
        }

        // 2. Declared polyatomic ions whose structures are not simple single-central-atom oxoanions,
        //    validated against each constituent element's electron-configuration oxidation bounds.
        registerDeclaredPolyatomic(
                "ammonium",
                "Ammonium",
                "NH₄",
                1,
                0xB8EBBF,
                Map.of(ChemicalElement.NITROGEN, 1, ChemicalElement.HYDROGEN, 4),
                Map.of(ChemicalElement.NITROGEN, -3, ChemicalElement.HYDROGEN, 1)
        );
        registerDeclaredPolyatomic(
                "hydroxide",
                "Hydroxide",
                "OH",
                -1,
                0xE6F2FF,
                Map.of(ChemicalElement.OXYGEN, 1, ChemicalElement.HYDROGEN, 1),
                Map.of(ChemicalElement.OXYGEN, -2, ChemicalElement.HYDROGEN, 1)
        );
        registerDeclaredPolyatomic(
                "cyanide",
                "Cyanide",
                "CN",
                -1,
                0xD0E8F2,
                Map.of(ChemicalElement.CARBON, 1, ChemicalElement.NITROGEN, 1),
                Map.of(ChemicalElement.CARBON, 2, ChemicalElement.NITROGEN, -3)
        );
        registerDeclaredPolyatomic(
                "acetate",
                "Acetate",
                "CH₃COO",
                -1,
                0xF0E6D8,
                Map.of(ChemicalElement.CARBON, 2, ChemicalElement.HYDROGEN, 3, ChemicalElement.OXYGEN, 2),
                Map.of(ChemicalElement.CARBON, 0, ChemicalElement.HYDROGEN, 1, ChemicalElement.OXYGEN, -2)
        );
        registerDeclaredPolyatomic(
                "bicarbonate",
                "Bicarbonate",
                "HCO₃",
                -1,
                0xF4F4F4,
                Map.of(ChemicalElement.HYDROGEN, 1, ChemicalElement.CARBON, 1, ChemicalElement.OXYGEN, 3),
                Map.of(ChemicalElement.HYDROGEN, 1, ChemicalElement.CARBON, 4, ChemicalElement.OXYGEN, -2)
        );
        registerDeclaredPolyatomic(
                "bisulfate",
                "Bisulfate",
                "HSO₄",
                -1,
                0xFAF4D8,
                Map.of(ChemicalElement.HYDROGEN, 1, ChemicalElement.SULFUR, 1, ChemicalElement.OXYGEN, 4),
                Map.of(ChemicalElement.HYDROGEN, 1, ChemicalElement.SULFUR, 6, ChemicalElement.OXYGEN, -2)
        );
        registerDeclaredPolyatomic(
                "nitrite",
                "Nitrite",
                "NO₂",
                -1,
                0xD6F0DC,
                Map.of(ChemicalElement.NITROGEN, 1, ChemicalElement.OXYGEN, 2),
                Map.of(ChemicalElement.NITROGEN, 3, ChemicalElement.OXYGEN, -2)
        );
        registerDeclaredPolyatomic(
                "sulfite",
                "Sulfite",
                "SO₃",
                -2,
                0xF7F0C6,
                Map.of(ChemicalElement.SULFUR, 1, ChemicalElement.OXYGEN, 3),
                Map.of(ChemicalElement.SULFUR, 4, ChemicalElement.OXYGEN, -2)
        );
        registerDeclaredPolyatomic(
                "dichromate",
                "Dichromate",
                "Cr₂O₇",
                -2,
                0xFF6A1A,
                Map.of(ChemicalElement.CHROMIUM, 2, ChemicalElement.OXYGEN, 7),
                Map.of(ChemicalElement.CHROMIUM, 6, ChemicalElement.OXYGEN, -2)
        );
        registerDeclaredPolyatomic(
                "metasilicate",
                "Metasilicate",
                "SiO₃",
                -2,
                0xDDE3E8,
                Map.of(ChemicalElement.SILICON, 1, ChemicalElement.OXYGEN, 3),
                Map.of(ChemicalElement.SILICON, 4, ChemicalElement.OXYGEN, -2)
        );
    }

    private static void registerDeclaredPolyatomic(
            String id,
            String englishName,
            String formula,
            int netCharge,
            int rgb,
            Map<ChemicalElement, Integer> composition,
            Map<ChemicalElement, Integer> oxidationStates
    ) {
        int computedCharge = 0;
        for (Map.Entry<ChemicalElement, Integer> entry : composition.entrySet()) {
            ChemicalElement element = entry.getKey();
            int count = entry.getValue();
            Integer ox = oxidationStates.get(element);
            if (ox == null || !element.isValidOxidationState(ox)) {
                throw new IllegalStateException(
                        "Invalid oxidation state " + ox + " for " + element.symbol() + " in polyatomic ion " + id
                );
            }
            computedCharge += ox * count;
        }
        if (computedCharge != netCharge) {
            throw new IllegalStateException(
                    "Oxidation states sum to " + computedCharge + " instead of " + netCharge + " for " + id
            );
        }

        ChemicalIon ion = new ChemicalIon(id, englishName, formula, true, netCharge, composition, rgb);
        if (netCharge > 0) {
            CATIONS.put(id, ion);
        } else {
            ANIONS.put(id, ion);
        }
    }

    public static Collection<ChemicalIon> cations() {
        return Collections.unmodifiableCollection(CATIONS.values());
    }

    public static Collection<ChemicalIon> anions() {
        return Collections.unmodifiableCollection(ANIONS.values());
    }

    public static @Nullable ChemicalIon getCation(String id) {
        if (id == null) {
            return null;
        }
        String key = id.toLowerCase(Locale.ROOT);
        ChemicalIon direct = CATIONS.get(key);
        return direct != null ? direct : CATION_ALIASES.get(key);
    }

    public static @Nullable ChemicalIon getAnion(String id) {
        return id == null ? null : ANIONS.get(id.toLowerCase(Locale.ROOT));
    }

    public static ChemicalIon fromSaltAnion(SaltAnion saltAnion) {
        ChemicalIon ion = ANIONS.get(saltAnion.id());
        if (ion == null) {
            throw new IllegalStateException("Missing ChemicalIon mapping for SaltAnion " + saltAnion);
        }
        return ion;
    }

    private static String monatomicAnionId(ChemicalElement element) {
        return switch (element) {
            case HYDROGEN -> "hydride";
            case NITROGEN -> "nitride";
            case OXYGEN -> "oxide";
            case FLUORINE -> "fluoride";
            case PHOSPHORUS -> "phosphide";
            case SULFUR -> "sulfide";
            case CHLORINE -> "chloride";
            case SELENIUM -> "selenide";
            case BROMINE -> "bromide";
            case IODINE -> "iodide";
            case ASTATINE -> "astatide";
            default -> element.id() + "ide";
        };
    }

    private static String monatomicAnionName(ChemicalElement element) {
        String id = monatomicAnionId(element);
        return id.substring(0, 1).toUpperCase(Locale.ROOT) + id.substring(1);
    }

    private static String toRomanUpper(int n) {
        return switch (n) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            default -> Integer.toString(n);
        };
    }

    private static String toRomanLower(int n) {
        return toRomanUpper(n).toLowerCase(Locale.ROOT);
    }

    private static String toSubscript(int n) {
        String digits = Integer.toString(n);
        StringBuilder sb = new StringBuilder(digits.length());
        for (int i = 0; i < digits.length(); i++) {
            sb.append((char) ('₀' + (digits.charAt(i) - '0')));
        }
        return sb.toString();
    }

    private static int blendRgb(int rgbA, int rgbB, double weightB) {
        int rA = (rgbA >> 16) & 0xFF;
        int gA = (rgbA >> 8) & 0xFF;
        int bA = rgbA & 0xFF;
        int rB = (rgbB >> 16) & 0xFF;
        int gB = (rgbB >> 8) & 0xFF;
        int bB = rgbB & 0xFF;
        int r = Math.clamp((int) Math.round(rA * (1.0 - weightB) + rB * weightB), 0, 255);
        int g = Math.clamp((int) Math.round(gA * (1.0 - weightB) + gB * weightB), 0, 255);
        int b = Math.clamp((int) Math.round(bA * (1.0 - weightB) + bB * weightB), 0, 255);
        return (r << 16) | (g << 8) | b;
    }
}
