package com.garube.extractiveindustries.materials;

/**
 * Standard salt anions supported by {@link SaltBuilder}.
 */
public enum SaltAnion {
    CHLORIDE("Chloride", "chloride", "Cl", "Cl⁻", false, 35.45, -1),
    FLUORIDE("Fluoride", "fluoride", "F", "F⁻", false, 19.00, -1),
    CARBONATE("Carbonate", "carbonate", "CO₃", "CO₃²⁻", true, 60.01, -2),
    SULFATE("Sulfate", "sulfate", "SO₄", "SO₄²⁻", true, 96.06, -2),
    PHOSPHATE("Phosphate", "phosphate", "PO₄", "PO₄³⁻", true, 94.97, -3),
    NITRATE("Nitrate", "nitrate", "NO₃", "NO₃⁻", true, 62.00, -1),
    HYDROXIDE("Hydroxide", "hydroxide", "OH", "OH⁻", true, 17.01, -1),
    OXIDE("Oxide", "oxide", "O", "O²⁻", false, 16.00, -2),
    SULFIDE("Sulfide", "sulfide", "S", "S²⁻", false, 32.06, -2),
    BORATE("Borate", "borate", "BO₃", "BO₃³⁻", true, 58.81, -3),
    ACETATE("Acetate", "acetate", "CH₃COO", "CH₃COO⁻", true, 59.04, -1),
    TUNGSTATE("Tungstate", "tungstate", "WO₄", "WO₄²⁻", true, 247.84, -2),
    CYANIDE("Cyanide", "cyanide", "CN", "CN⁻", true, 26.02, -1),
    ARSENATE("Arsenate", "arsenate", "AsO₄", "AsO₄³⁻", true, 138.92, -3);

    private final String englishName;
    private final String id;
    private final String formula;
    private final String ionFormula;
    private final boolean polyatomic;
    private final double molarMass;
    private final int formalCharge;

    SaltAnion(
            String englishName,
            String id,
            String formula,
            String ionFormula,
            boolean polyatomic,
            double molarMass,
            int formalCharge
    ) {
        this.englishName = englishName;
        this.id = id;
        this.formula = formula;
        this.ionFormula = ionFormula;
        this.polyatomic = polyatomic;
        this.molarMass = molarMass;
        this.formalCharge = formalCharge;
    }

    public String englishName() {
        return englishName;
    }

    public String id() {
        return id;
    }

    public String formula() {
        return formula;
    }

    public String ionFormula() {
        return ionFormula;
    }

    public boolean polyatomic() {
        return polyatomic;
    }

    public double molarMass() {
        return molarMass;
    }

    public int formalCharge() {
        return formalCharge;
    }
}
