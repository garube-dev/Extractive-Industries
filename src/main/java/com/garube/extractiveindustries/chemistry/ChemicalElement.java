package com.garube.extractiveindustries.chemistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * Periodic table elements, each carrying a parsed {@link ElectronConfiguration} used to derive
 * candidate monatomic cation charges, monatomic anion charges, oxidation-state bounds, and
 * standard max-oxidation oxoanions.
 */
public enum ChemicalElement {
    HYDROGEN(1, "H", "Hydrogen", 1.008, "1s1", Category.REACTIVE_NONMETAL, 0xE6F2FF),
    HELIUM(2, "He", "Helium", 4.0026, "1s2", Category.NOBLE_GAS, 0xD9FFFF),
    LITHIUM(3, "Li", "Lithium", 6.94, "[He] 2s1", Category.ALKALI_METAL, 0xFCE3CC),
    BERYLLIUM(4, "Be", "Beryllium", 9.0122, "[He] 2s2", Category.ALKALINE_EARTH, 0xC2FF00),
    BORON(5, "B", "Boron", 10.81, "[He] 2s2 2p1", Category.METALLOID, 0xFFB5B5),
    CARBON(6, "C", "Carbon", 12.011, "[He] 2s2 2p2", Category.REACTIVE_NONMETAL, 0x4A4A4A),
    NITROGEN(7, "N", "Nitrogen", 14.007, "[He] 2s2 2p3", Category.REACTIVE_NONMETAL, 0xB8EBBF),
    OXYGEN(8, "O", "Oxygen", 15.999, "[He] 2s2 2p4", Category.REACTIVE_NONMETAL, 0xE8EEF5),
    FLUORINE(9, "F", "Fluorine", 18.998, "[He] 2s2 2p5", Category.HALOGEN, 0xD9F7BE),
    NEON(10, "Ne", "Neon", 20.180, "[He] 2s2 2p6", Category.NOBLE_GAS, 0xB3E3F5),
    SODIUM(11, "Na", "Sodium", 22.990, "[Ne] 3s1", Category.ALKALI_METAL, 0xFADDE6),
    MAGNESIUM(12, "Mg", "Magnesium", 24.305, "[Ne] 3s2", Category.ALKALINE_EARTH, 0xDCE0E4),
    ALUMINUM(13, "Al", "Aluminum", 26.982, "[Ne] 3s2 3p1", Category.POST_TRANSITION_METAL, 0xDAE4EC),
    SILICON(14, "Si", "Silicon", 28.085, "[Ne] 3s2 3p2", Category.METALLOID, 0xC8D0D8),
    PHOSPHORUS(15, "P", "Phosphorus", 30.974, "[Ne] 3s2 3p3", Category.REACTIVE_NONMETAL, 0xFF8000),
    SULFUR(16, "S", "Sulfur", 32.06, "[Ne] 3s2 3p4", Category.REACTIVE_NONMETAL, 0xF5E663),
    CHLORINE(17, "Cl", "Chlorine", 35.45, "[Ne] 3s2 3p5", Category.HALOGEN, 0xB9F27C),
    ARGON(18, "Ar", "Argon", 39.948, "[Ne] 3s2 3p6", Category.NOBLE_GAS, 0x80D1E3),
    POTASSIUM(19, "K", "Potassium", 39.098, "[Ar] 4s1", Category.ALKALI_METAL, 0xFCD8E0),
    CALCIUM(20, "Ca", "Calcium", 40.078, "[Ar] 4s2", Category.ALKALINE_EARTH, 0xF6F6F6),
    SCANDIUM(21, "Sc", "Scandium", 44.956, "[Ar] 3d1 4s2", Category.TRANSITION_METAL, 0xE6E6E6),
    TITANIUM(22, "Ti", "Titanium", 47.867, "[Ar] 3d2 4s2", Category.TRANSITION_METAL, 0xB4A9C8),
    VANADIUM(23, "V", "Vanadium", 50.942, "[Ar] 3d3 4s2", Category.TRANSITION_METAL, 0xA6A6AB),
    CHROMIUM(24, "Cr", "Chromium", 51.996, "[Ar] 3d5 4s1", Category.TRANSITION_METAL, 0xDCE4EB),
    MANGANESE(25, "Mn", "Manganese", 54.938, "[Ar] 3d5 4s2", Category.TRANSITION_METAL, 0xE09EC4),
    IRON(26, "Fe", "Iron", 55.845, "[Ar] 3d6 4s2", Category.TRANSITION_METAL, 0xD8D8DC),
    COBALT(27, "Co", "Cobalt", 58.933, "[Ar] 3d7 4s2", Category.TRANSITION_METAL, 0x3E76DF),
    NICKEL(28, "Ni", "Nickel", 58.693, "[Ar] 3d8 4s2", Category.TRANSITION_METAL, 0xCFC38A),
    COPPER(29, "Cu", "Copper", 63.546, "[Ar] 3d10 4s1", Category.TRANSITION_METAL, 0xE57A4E),
    ZINC(30, "Zn", "Zinc", 65.38, "[Ar] 3d10 4s2", Category.TRANSITION_METAL, 0xBAC4B4),
    GALLIUM(31, "Ga", "Gallium", 69.723, "[Ar] 3d10 4s2 4p1", Category.POST_TRANSITION_METAL, 0xC28F8F),
    GERMANIUM(32, "Ge", "Germanium", 72.630, "[Ar] 3d10 4s2 4p2", Category.METALLOID, 0x668F8F),
    ARSENIC(33, "As", "Arsenic", 74.922, "[Ar] 3d10 4s2 4p3", Category.METALLOID, 0x6E7878),
    SELENIUM(34, "Se", "Selenium", 78.971, "[Ar] 3d10 4s2 4p4", Category.REACTIVE_NONMETAL, 0xFFA100),
    BROMINE(35, "Br", "Bromine", 79.904, "[Ar] 3d10 4s2 4p5", Category.HALOGEN, 0xA62929),
    KRYPTON(36, "Kr", "Krypton", 83.798, "[Ar] 3d10 4s2 4p6", Category.NOBLE_GAS, 0x5CB8D1),
    RUBIDIUM(37, "Rb", "Rubidium", 85.468, "[Kr] 5s1", Category.ALKALI_METAL, 0x702EB0),
    STRONTIUM(38, "Sr", "Strontium", 87.62, "[Kr] 5s2", Category.ALKALINE_EARTH, 0x00FF00),
    YTTRIUM(39, "Y", "Yttrium", 88.906, "[Kr] 4d1 5s2", Category.TRANSITION_METAL, 0x94FFFF),
    ZIRCONIUM(40, "Zr", "Zirconium", 91.224, "[Kr] 4d2 5s2", Category.TRANSITION_METAL, 0x94E0E0),
    NIOBIUM(41, "Nb", "Niobium", 92.906, "[Kr] 4d4 5s1", Category.TRANSITION_METAL, 0x73C2C9),
    MOLYBDENUM(42, "Mo", "Molybdenum", 95.95, "[Kr] 4d5 5s1", Category.TRANSITION_METAL, 0x54B5B5),
    TECHNETIUM(43, "Tc", "Technetium", 98.0, "[Kr] 4d5 5s2", Category.TRANSITION_METAL, 0x3B9E9E),
    RUTHENIUM(44, "Ru", "Ruthenium", 101.07, "[Kr] 4d7 5s1", Category.TRANSITION_METAL, 0x248F8F),
    RHODIUM(45, "Rh", "Rhodium", 102.91, "[Kr] 4d8 5s1", Category.TRANSITION_METAL, 0x0A7D8C),
    PALLADIUM(46, "Pd", "Palladium", 106.42, "[Kr] 4d10", Category.TRANSITION_METAL, 0x006985),
    SILVER(47, "Ag", "Silver", 107.87, "[Kr] 4d10 5s1", Category.TRANSITION_METAL, 0xEAECF0),
    CADMIUM(48, "Cd", "Cadmium", 112.41, "[Kr] 4d10 5s2", Category.TRANSITION_METAL, 0xFFD98F),
    INDIUM(49, "In", "Indium", 114.82, "[Kr] 4d10 5s2 5p1", Category.POST_TRANSITION_METAL, 0xA67573),
    TIN(50, "Sn", "Tin", 118.71, "[Kr] 4d10 5s2 5p2", Category.POST_TRANSITION_METAL, 0xC8D2DC),
    ANTIMONY(51, "Sb", "Antimony", 121.76, "[Kr] 4d10 5s2 5p3", Category.METALLOID, 0x9E63B5),
    TELLURIUM(52, "Te", "Tellurium", 127.60, "[Kr] 4d10 5s2 5p4", Category.METALLOID, 0xD47A00),
    IODINE(53, "I", "Iodine", 126.90, "[Kr] 4d10 5s2 5p5", Category.HALOGEN, 0x940094),
    XENON(54, "Xe", "Xenon", 131.29, "[Kr] 4d10 5s2 5p6", Category.NOBLE_GAS, 0x429EB0),
    CESIUM(55, "Cs", "Cesium", 132.91, "[Xe] 6s1", Category.ALKALI_METAL, 0x57178F),
    BARIUM(56, "Ba", "Barium", 137.33, "[Xe] 6s2", Category.ALKALINE_EARTH, 0x00C900),
    LANTHANUM(57, "La", "Lanthanum", 138.91, "[Xe] 5d1 6s2", Category.LANTHANIDE, 0xD4B26A),
    CERIUM(58, "Ce", "Cerium", 140.12, "[Xe] 4f1 5d1 6s2", Category.LANTHANIDE, 0xFFFFC7),
    PRASEODYMIUM(59, "Pr", "Praseodymium", 140.91, "[Xe] 4f3 6s2", Category.LANTHANIDE, 0xD9FFC7),
    NEODYMIUM(60, "Nd", "Neodynium", 144.24, "[Xe] 4f4 6s2", Category.LANTHANIDE, 0xA69BB8),
    PROMETHIUM(61, "Pm", "Promethium", 145.0, "[Xe] 4f5 6s2", Category.LANTHANIDE, 0xA3FFC7),
    SAMARIUM(62, "Sm", "Samarium", 150.36, "[Xe] 4f6 6s2", Category.LANTHANIDE, 0x8FFFC7),
    EUROPIUM(63, "Eu", "Europium", 151.96, "[Xe] 4f7 6s2", Category.LANTHANIDE, 0x61FFC7),
    GADOLINIUM(64, "Gd", "Gadolinium", 157.25, "[Xe] 4f7 5d1 6s2", Category.LANTHANIDE, 0x45FFC7),
    TERBIUM(65, "Tb", "Terbium", 158.93, "[Xe] 4f9 6s2", Category.LANTHANIDE, 0x30FFC7),
    DYSPROSIUM(66, "Dy", "Dysprosium", 162.50, "[Xe] 4f10 6s2", Category.LANTHANIDE, 0x1FFFC7),
    HOLMIUM(67, "Ho", "Holmium", 164.93, "[Xe] 4f11 6s2", Category.LANTHANIDE, 0x00FF9C),
    ERBIUM(68, "Er", "Erbium", 167.26, "[Xe] 4f12 6s2", Category.LANTHANIDE, 0x00E675),
    THULIUM(69, "Tm", "Thulium", 168.93, "[Xe] 4f13 6s2", Category.LANTHANIDE, 0x00D452),
    YTTERBIUM(70, "Yb", "Ytterbium", 173.05, "[Xe] 4f14 6s2", Category.LANTHANIDE, 0x00BF38),
    LUTETIUM(71, "Lu", "Lutetium", 174.97, "[Xe] 4f14 5d1 6s2", Category.LANTHANIDE, 0x00AB24),
    HAFNIUM(72, "Hf", "Hafnium", 178.49, "[Xe] 4f14 5d2 6s2", Category.TRANSITION_METAL, 0x4DC2FF),
    TANTALUM(73, "Ta", "Tantalum", 180.95, "[Xe] 4f14 5d3 6s2", Category.TRANSITION_METAL, 0x4DA6FF),
    TUNGSTEN(74, "W", "Tungsten", 183.84, "[Xe] 4f14 5d4 6s2", Category.TRANSITION_METAL, 0x5E6472),
    RHENIUM(75, "Re", "Rhenium", 186.21, "[Xe] 4f14 5d5 6s2", Category.TRANSITION_METAL, 0x267DAB),
    OSMIUM(76, "Os", "Osmium", 190.23, "[Xe] 4f14 5d6 6s2", Category.TRANSITION_METAL, 0x266696),
    IRIDIUM(77, "Ir", "Iridium", 192.22, "[Xe] 4f14 5d7 6s2", Category.TRANSITION_METAL, 0x175487),
    PLATINUM(78, "Pt", "Platinum", 195.08, "[Xe] 4f14 5d9 6s1", Category.TRANSITION_METAL, 0xD0D0E0),
    GOLD(79, "Au", "Gold", 196.97, "[Xe] 4f14 5d10 6s1", Category.TRANSITION_METAL, 0xF2CA38),
    MERCURY(80, "Hg", "Mercury", 200.59, "[Xe] 4f14 5d10 6s2", Category.TRANSITION_METAL, 0xB8B8D0),
    THALLIUM(81, "Tl", "Thallium", 204.38, "[Xe] 4f14 5d10 6s2 6p1", Category.POST_TRANSITION_METAL, 0xA6544D),
    LEAD(82, "Pb", "Lead", 207.2, "[Xe] 4f14 5d10 6s2 6p2", Category.POST_TRANSITION_METAL, 0x6E718A),
    BISMUTH(83, "Bi", "Bismuth", 208.98, "[Xe] 4f14 5d10 6s2 6p3", Category.POST_TRANSITION_METAL, 0x9E4FB5),
    POLONIUM(84, "Po", "Polonium", 209.0, "[Xe] 4f14 5d10 6s2 6p4", Category.POST_TRANSITION_METAL, 0xAB5C00),
    ASTATINE(85, "At", "Astatine", 210.0, "[Xe] 4f14 5d10 6s2 6p5", Category.HALOGEN, 0x754F45),
    RADON(86, "Rn", "Radon", 222.0, "[Xe] 4f14 5d10 6s2 6p6", Category.NOBLE_GAS, 0x428296),
    FRANCIUM(87, "Fr", "Francium", 223.02, "[Rn] 7s1", Category.ALKALI_METAL, 0x420066),
    RADIUM(88, "Ra", "Radium", 226.03, "[Rn] 7s2", Category.ALKALINE_EARTH, 0x007D00),
    ACTINIUM(89, "Ac", "Actinium", 227.03, "[Rn] 6d1 7s2", Category.ACTINIDE, 0x70ABFA),
    THORIUM(90, "Th", "Thorium", 232.04, "[Rn] 6d2 7s2", Category.ACTINIDE, 0x00BAFF),
    PROTACTINIUM(91, "Pa", "Protactinium", 231.04, "[Rn] 5f2 6d1 7s2", Category.ACTINIDE, 0x00A1FF),
    URANIUM(92, "U", "Uranium", 238.03, "[Rn] 5f3 6d1 7s2", Category.ACTINIDE, 0x4E9E40),
    NEPTUNIUM(93, "Np", "Neptunium", 237.05, "[Rn] 5f4 6d1 7s2", Category.ACTINIDE, 0x0080FF),
    PLUTONIUM(94, "Pu", "Plutonium", 244.06, "[Rn] 5f6 7s2", Category.ACTINIDE, 0x006BFF),
    AMERICIUM(95, "Am", "Americium", 243.0, "[Rn] 5f7 7s2", Category.ACTINIDE, 0x545CF2),
    CURIUM(96, "Cm", "Curium", 247.0, "[Rn] 5f7 6d1 7s2", Category.ACTINIDE, 0x785CE3),
    BERKELIUM(97, "Bk", "Berkelium", 247.0, "[Rn] 5f9 7s2", Category.ACTINIDE, 0x8A4FE3),
    CALIFORNIUM(98, "Cf", "Californium", 251.0, "[Rn] 5f10 7s2", Category.ACTINIDE, 0xA136D4),
    EINSTEINIUM(99, "Es", "Einsteinium", 252.0, "[Rn] 5f11 7s2", Category.ACTINIDE, 0xB31FD4),
    FERMIUM(100, "Fm", "Fermium", 257.0, "[Rn] 5f12 7s2", Category.ACTINIDE, 0xB31FBA),
    MENDELEVIUM(101, "Md", "Mendelevium", 258.0, "[Rn] 5f13 7s2", Category.ACTINIDE, 0xB30DA6),
    NOBELIUM(102, "No", "Nobelium", 259.0, "[Rn] 5f14 7s2", Category.ACTINIDE, 0xBD0D87),
    LAWRENCIUM(103, "Lr", "Lawrencium", 266.0, "[Rn] 5f14 7s2 7p1", Category.ACTINIDE, 0xC70066),
    RUTHERFORDIUM(104, "Rf", "Rutherfordium", 267.0, "[Rn] 5f14 6d2 7s2", Category.TRANSITION_METAL, 0xCC0059),
    DUBNIUM(105, "Db", "Dubnium", 268.0, "[Rn] 5f14 6d3 7s2", Category.TRANSITION_METAL, 0xD1004F),
    SEABORGIUM(106, "Sg", "Seaborgium", 269.0, "[Rn] 5f14 6d4 7s2", Category.TRANSITION_METAL, 0xD90045),
    BOHRIUM(107, "Bh", "Bohrium", 270.0, "[Rn] 5f14 6d5 7s2", Category.TRANSITION_METAL, 0xE00038),
    HASSIUM(108, "Hs", "Hassium", 277.0, "[Rn] 5f14 6d6 7s2", Category.TRANSITION_METAL, 0xE6002E),
    MEITNERIUM(109, "Mt", "Meitnerium", 278.0, "[Rn] 5f14 6d7 7s2", Category.TRANSITION_METAL, 0xEB0026),
    DARMSTADTIUM(110, "Ds", "Darmstadtium", 281.0, "[Rn] 5f14 6d8 7s2", Category.TRANSITION_METAL, 0xF00020),
    ROENTGENIUM(111, "Rg", "Roentgenium", 282.0, "[Rn] 5f14 6d9 7s2", Category.TRANSITION_METAL, 0xF4001A),
    COPERNICIUM(112, "Cn", "Copernicium", 285.0, "[Rn] 5f14 6d10 7s2", Category.TRANSITION_METAL, 0xF70014),
    NIHONIUM(113, "Nh", "Nihonium", 286.0, "[Rn] 5f14 6d10 7s2 7p1", Category.POST_TRANSITION_METAL, 0xF90010),
    FLEROVIUM(114, "Fl", "Flerovium", 289.0, "[Rn] 5f14 6d10 7s2 7p2", Category.POST_TRANSITION_METAL, 0xFA000D),
    MOSCOVIUM(115, "Mc", "Moscovium", 289.0, "[Rn] 5f14 6d10 7s2 7p3", Category.POST_TRANSITION_METAL, 0xFB000A),
    LIVERMORIUM(116, "Lv", "Livermorium", 293.0, "[Rn] 5f14 6d10 7s2 7p4", Category.POST_TRANSITION_METAL, 0xFC0007),
    TENNESSINE(117, "Ts", "Tennessine", 294.0, "[Rn] 5f14 6d10 7s2 7p5", Category.HALOGEN, 0xFD0005),
    OGANESSON(118, "Og", "Oganesson", 294.0, "[Rn] 5f14 6d10 7s2 7p6", Category.NOBLE_GAS, 0xFE0003);

    public enum Category {
        ALKALI_METAL,
        ALKALINE_EARTH,
        TRANSITION_METAL,
        LANTHANIDE,
        ACTINIDE,
        POST_TRANSITION_METAL,
        METALLOID,
        REACTIVE_NONMETAL,
        HALOGEN,
        NOBLE_GAS
    }

    public record OxoanionSpec(String id, String englishName, int oxygenCount, int charge) {}

    private static final Map<String, ChemicalElement> BY_SYMBOL;
    private static final Map<String, ChemicalElement> BY_ID;

    static {
        Map<String, ChemicalElement> symMap = new LinkedHashMap<>();
        Map<String, ChemicalElement> idMap = new LinkedHashMap<>();
        for (ChemicalElement el : values()) {
            symMap.put(el.symbol, el);
            idMap.put(el.id(), el);
        }
        BY_SYMBOL = Collections.unmodifiableMap(symMap);
        BY_ID = Collections.unmodifiableMap(idMap);
    }

    private final int atomicNumber;
    private final String symbol;
    private final String englishName;
    private final double atomicMass;
    private final ElectronConfiguration electronConfiguration;
    private final Category category;
    private final int defaultRgb;

    ChemicalElement(
            int atomicNumber,
            String symbol,
            String englishName,
            double atomicMass,
            String electronConfiguration,
            Category category,
            int defaultRgb
    ) {
        this.atomicNumber = atomicNumber;
        this.symbol = symbol;
        this.englishName = englishName;
        this.atomicMass = atomicMass;
        this.electronConfiguration = ElectronConfiguration.parse(electronConfiguration);
        if (this.electronConfiguration.totalElectrons() != atomicNumber) {
            throw new IllegalStateException(
                    "Electron configuration electron count (" + this.electronConfiguration.totalElectrons()
                            + ") does not match atomic number " + atomicNumber + " for " + symbol
            );
        }
        this.category = category;
        this.defaultRgb = defaultRgb & 0xFFFFFF;
    }

    public int atomicNumber() {
        return atomicNumber;
    }

    public String symbol() {
        return symbol;
    }

    public String id() {
        return englishName.toLowerCase(Locale.ROOT);
    }

    public String englishName() {
        return englishName;
    }

    public double atomicMass() {
        return atomicMass;
    }

    public ElectronConfiguration electronConfiguration() {
        return electronConfiguration;
    }

    public Category category() {
        return category;
    }

    public int defaultRgb() {
        return defaultRgb;
    }

    public static @Nullable ChemicalElement bySymbol(String symbol) {
        return BY_SYMBOL.get(symbol);
    }

    public static @Nullable ChemicalElement byId(String id) {
        return BY_ID.get(id.toLowerCase(Locale.ROOT));
    }

    /**
     * Derives the monatomic anion charge directly from {@link #electronConfiguration} for
     * reactive nonmetals and halogens (e.g. {@code Cl -> -1}, {@code O -> -2}, {@code N -> -3}).
     */
    public @Nullable Integer monatomicAnionCharge() {
        if (category != Category.HALOGEN && category != Category.REACTIVE_NONMETAL) {
            return null;
        }
        // Carbon does not form simple monatomic C4- salts in aqueous/mineral salt chemistry.
        if (this == CARBON) {
            return null;
        }
        return electronConfiguration.octetAnionCharge();
    }

    /**
     * Derives candidate monatomic cation oxidation states from {@link #electronConfiguration},
     * ordered with the primary/most representative salt state first.
     */
    public List<Integer> candidateCationCharges() {
        if (electronConfiguration.isNobleGas()
                || category == Category.HALOGEN
                || category == Category.REACTIVE_NONMETAL && this != HYDROGEN) {
            return List.of();
        }
        if (this == HYDROGEN) {
            return List.of(1);
        }
        if (category == Category.ALKALI_METAL) {
            return List.of(electronConfiguration.outerS());
        }
        if (category == Category.ALKALINE_EARTH) {
            return List.of(electronConfiguration.outerS());
        }

        // Nonmetallic metalloids (B, Si, Ge, Te) don't typically form free simple aqueous cations.
        if (this == BORON || this == SILICON || this == TELLURIUM) {
            return List.of();
        }

        Set<Integer> charges = new LinkedHashSet<>();
        int s = electronConfiguration.outerS();
        int p = electronConfiguration.outerP();
        int d = electronConfiguration.innerD();
        int period = electronConfiguration.period();

        switch (electronConfiguration.block()) {
            case S -> {
                if (s > 0) {
                    charges.add(s);
                }
            }
            case P -> {
                int groupValence = s + p;
                if (p == 1) {
                    // Group 13: Al (+3), heavy elements show inert-pair +1 as secondary (Tl prefers +1).
                    if (period >= 6) {
                        charges.add(1);
                        charges.add(3);
                    } else if (period >= 4) {
                        charges.add(3);
                        charges.add(1);
                    } else {
                        charges.add(3);
                    }
                } else if (p == 2) {
                    // Group 14: Sn/Pb/Ge prefer +2 via inert pair effect, +4 secondary.
                    charges.add(2);
                    charges.add(4);
                } else if (p == 3) {
                    // Group 15 metalloids/metals: As/Sb/Bi -> +3 primary, +5 secondary (except Bi mainly +3).
                    charges.add(3);
                    if (this == ANTIMONY) {
                        charges.add(5);
                    }
                } else if (p == 4) {
                    charges.add(2);
                    charges.add(4);
                } else if (groupValence > 0 && groupValence <= 4) {
                    charges.add(groupValence);
                }
            }
            case D -> {
                int maxValence = electronConfiguration.maxValenceOxidationState();
                // Special well-known primary states for transition metals while bounding by valence electrons:
                if (this == IRON) {
                    charges.add(3);
                    charges.add(2);
                } else if (this == COPPER) {
                    charges.add(2);
                    charges.add(1);
                } else if (this == GOLD) {
                    charges.add(3);
                    charges.add(1);
                } else if (this == CHROMIUM) {
                    charges.add(3);
                    charges.add(2);
                    charges.add(6);
                } else if (this == TITANIUM || this == ZIRCONIUM || this == HAFNIUM) {
                    charges.add(4);
                    if (this == TITANIUM) {
                        charges.add(3);
                    }
                } else if (this == TUNGSTEN || this == MOLYBDENUM) {
                    charges.add(6);
                    charges.add(4);
                } else if (this == VANADIUM || this == NIOBIUM || this == TANTALUM) {
                    charges.add(5);
                    if (this == VANADIUM) {
                        charges.add(4);
                        charges.add(3);
                        charges.add(2);
                    }
                } else if (this == SILVER) {
                    charges.add(1);
                } else if (d == 10 && s == 2) {
                    charges.add(2);
                    if (this == MERCURY) {
                        charges.add(1);
                    }
                } else if (d == 10 && s == 1) {
                    charges.add(1);
                    charges.add(2);
                } else if (d == 10 && s == 0) {
                    // Palladium ([Kr] 4d10): d-promotion yields +2, +4
                    charges.add(2);
                    charges.add(4);
                } else {
                    if (s > 0) {
                        charges.add(s);
                    }
                    if (s + d >= 3 && s + d <= 4) {
                        charges.add(s + d);
                    } else if (s + d > 4) {
                        charges.add(3);
                        if (maxValence <= 6) {
                            charges.add(maxValence);
                        }
                    }
                }
            }
            case F -> {
                if (this == THORIUM) {
                    charges.add(4);
                } else if (this == URANIUM) {
                    charges.add(4);
                    charges.add(6);
                } else if (this == CERIUM) {
                    charges.add(3);
                    charges.add(4);
                } else if (this == EUROPIUM || this == YTTERBIUM || this == NOBELIUM) {
                    charges.add(3);
                    charges.add(2);
                } else {
                    charges.add(3);
                }
            }
        }
        return List.copyOf(charges);
    }

    public @Nullable Integer preferredCationCharge() {
        List<Integer> charges = candidateCationCharges();
        return charges.isEmpty() ? null : charges.getFirst();
    }

    /**
     * Checks whether an assigned oxidation state (used in validating polyatomic ions) falls within
     * the range permitted by this element's {@link #electronConfiguration}.
     */
    public boolean isValidOxidationState(int oxidationState) {
        if (electronConfiguration.isNobleGas()) {
            return oxidationState == 0;
        }
        if (this == FLUORINE) {
            return oxidationState == -1 || oxidationState == 0;
        }
        if (this == OXYGEN) {
            return oxidationState >= -2 && oxidationState <= 2;
        }
        if (this == HYDROGEN) {
            return oxidationState == -1 || oxidationState == 0 || oxidationState == 1;
        }
        int maxPositive = Math.max(
                electronConfiguration.maxValenceOxidationState(),
                candidateCationCharges().stream().mapToInt(Integer::intValue).max().orElse(0)
        );
        Integer minNegative = monatomicAnionCharge();
        int minAllowed = minNegative != null ? minNegative : 0;
        return oxidationState >= minAllowed && oxidationState <= maxPositive;
    }

    /**
     * Derives the standard max-oxidation-state oxoanion {@code EO_k^q-} directly from
     * {@link #electronConfiguration} using Period 2 trigonal ({@code k=3}) vs. Period 3+ tetrahedral
     * ({@code k=4}) coordination rules, for elements that commonly form oxoanions.
     */
    public @Nullable OxoanionSpec maxOxoanion() {
        if (this == OXYGEN || this == FLUORINE || electronConfiguration.isNobleGas()) {
            return null;
        }
        boolean oxoFormer = category == Category.REACTIVE_NONMETAL
                || category == Category.METALLOID
                || category == Category.HALOGEN
                || this == CHROMIUM
                || this == MANGANESE
                || this == MOLYBDENUM
                || this == TUNGSTEN
                || this == VANADIUM;
        if (!oxoFormer || this == HYDROGEN || this == GERMANIUM || this == ANTIMONY) {
            return null;
        }

        int maxOx = electronConfiguration.maxValenceOxidationState();
        int oxygenCount = electronConfiguration.period() <= 2 ? 3 : 4;
        int charge = maxOx - 2 * oxygenCount;
        if (charge >= 0) {
            return null;
        }

        return switch (this) {
            case BORON -> new OxoanionSpec("borate", "Borate", oxygenCount, charge);
            case CARBON -> new OxoanionSpec("carbonate", "Carbonate", oxygenCount, charge);
            case NITROGEN -> new OxoanionSpec("nitrate", "Nitrate", oxygenCount, charge);
            case SILICON -> new OxoanionSpec("silicate", "Silicate", oxygenCount, charge);
            case PHOSPHORUS -> new OxoanionSpec("phosphate", "Phosphate", oxygenCount, charge);
            case SULFUR -> new OxoanionSpec("sulfate", "Sulfate", oxygenCount, charge);
            case CHLORINE -> new OxoanionSpec("perchlorate", "Perchlorate", oxygenCount, charge);
            case VANADIUM -> new OxoanionSpec("vanadate", "Vanadate", oxygenCount, charge);
            case CHROMIUM -> new OxoanionSpec("chromate", "Chromate", oxygenCount, charge);
            case MANGANESE -> new OxoanionSpec("permanganate", "Permanganate", oxygenCount, charge);
            case ARSENIC -> new OxoanionSpec("arsenate", "Arsenate", oxygenCount, charge);
            case SELENIUM -> new OxoanionSpec("selenate", "Selenate", oxygenCount, charge);
            case BROMINE -> new OxoanionSpec("perbromate", "Perbromate", oxygenCount, charge);
            case MOLYBDENUM -> new OxoanionSpec("molybdate", "Molybdate", oxygenCount, charge);
            case TELLURIUM -> new OxoanionSpec("tellurate", "Tellurate", oxygenCount, charge);
            case IODINE -> new OxoanionSpec("periodate", "Periodate", oxygenCount, charge);
            case TUNGSTEN -> new OxoanionSpec("tungstate", "Tungstate", oxygenCount, charge);
            default -> null;
        };
    }
}
