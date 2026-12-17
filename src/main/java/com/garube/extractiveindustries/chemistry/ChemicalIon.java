package com.garube.extractiveindustries.chemistry;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Unified ion model for both monatomic (element-derived) and polyatomic cations/anions.
 */
public final class ChemicalIon {
    private final String id;
    private final String englishName;
    private final String formula;
    private final boolean polyatomic;
    private final int charge;
    private final double molarMass;
    private final Map<ChemicalElement, Integer> composition;
    private final int rgb;

    public ChemicalIon(
            String id,
            String englishName,
            String formula,
            boolean polyatomic,
            int charge,
            Map<ChemicalElement, Integer> composition,
            int rgb
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Ion id must not be blank");
        }
        if (englishName == null || englishName.isBlank()) {
            throw new IllegalArgumentException("Ion englishName must not be blank");
        }
        if (formula == null || formula.isBlank()) {
            throw new IllegalArgumentException("Ion formula must not be blank");
        }
        if (charge == 0) {
            throw new IllegalArgumentException("Ion charge must be non-zero for " + id);
        }
        if (composition == null || composition.isEmpty()) {
            throw new IllegalArgumentException("Ion composition must not be empty for " + id);
        }
        this.id = id;
        this.englishName = englishName;
        this.formula = formula;
        this.polyatomic = polyatomic;
        this.charge = charge;
        this.composition = Collections.unmodifiableMap(composition);
        this.rgb = rgb & 0xFFFFFF;

        double mass = 0.0;
        for (Map.Entry<ChemicalElement, Integer> entry : composition.entrySet()) {
            if (entry.getValue() <= 0) {
                throw new IllegalArgumentException("Element count must be positive for " + entry.getKey() + " in " + id);
            }
            mass += entry.getKey().atomicMass() * entry.getValue();
        }
        this.molarMass = Math.round(mass * 100.0) / 100.0;
    }

    public String id() {
        return id;
    }

    public String englishName() {
        return englishName;
    }

    public String formula() {
        return formula;
    }

    public boolean polyatomic() {
        return polyatomic;
    }

    public int charge() {
        return charge;
    }

    public boolean isCation() {
        return charge > 0;
    }

    public boolean isAnion() {
        return charge < 0;
    }

    public double molarMass() {
        return molarMass;
    }

    public Map<ChemicalElement, Integer> composition() {
        return composition;
    }

    public int rgb() {
        return rgb;
    }

    public String ionFormula() {
        int abs = Math.abs(charge);
        StringBuilder sb = new StringBuilder(formula);
        if (abs > 1) {
            sb.append(toSuperscript(abs));
        }
        sb.append(charge > 0 ? '⁺' : '⁻');
        return sb.toString();
    }

    private static String toSuperscript(int value) {
        String s = Integer.toString(value);
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            sb.append(switch (s.charAt(i)) {
                case '0' -> '⁰';
                case '1' -> '¹';
                case '2' -> '²';
                case '3' -> '³';
                case '4' -> '⁴';
                case '5' -> '⁵';
                case '6' -> '⁶';
                case '7' -> '⁷';
                case '8' -> '⁸';
                case '9' -> '⁹';
                default -> s.charAt(i);
            });
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChemicalIon that)) {
            return false;
        }
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return englishName + " (" + ionFormula() + ")";
    }
}
