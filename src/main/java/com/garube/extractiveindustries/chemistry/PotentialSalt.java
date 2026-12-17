package com.garube.extractiveindustries.chemistry;

import java.util.Objects;

/**
 * Lightweight chemical definition for any charge-balanced cation + anion salt pair,
 * computed without registering dedicated Minecraft blocks/items.
 */
public final class PotentialSalt {
    private final String id;
    private final String englishName;
    private final String chemicalName;
    private final String formula;
    private final double molarMass;
    private final ChemicalIon cation;
    private final ChemicalIon anion;
    private final int cationCount;
    private final int anionCount;
    private final int rgb;

    public PotentialSalt(
            String id,
            String englishName,
            String chemicalName,
            String formula,
            double molarMass,
            ChemicalIon cation,
            ChemicalIon anion,
            int cationCount,
            int anionCount,
            int rgb
    ) {
        this.id = id;
        this.englishName = englishName;
        this.chemicalName = chemicalName;
        this.formula = formula;
        this.molarMass = molarMass;
        this.cation = cation;
        this.anion = anion;
        this.cationCount = cationCount;
        this.anionCount = anionCount;
        this.rgb = rgb & 0xFFFFFF;
    }

    public static PotentialSalt of(ChemicalIon cation, ChemicalIon anion) {
        if (!cation.isCation() || !anion.isAnion()) {
            throw new IllegalArgumentException("Invalid cation/anion pair: " + cation + " + " + anion);
        }
        int cationAbs = cation.charge();
        int anionAbs = Math.abs(anion.charge());
        int gcd = gcd(cationAbs, anionAbs);
        int cCount = anionAbs / gcd;
        int aCount = cationAbs / gcd;

        String id = cation.id() + "_" + anion.id();
        String name = cation.englishName() + " " + anion.englishName();
        String formula = formatIonCount(cation.formula(), cation.polyatomic(), cCount)
                + formatIonCount(anion.formula(), anion.polyatomic(), aCount);
        double mass = Math.round((cCount * cation.molarMass() + aCount * anion.molarMass()) * 100.0) / 100.0;
        int rgb = computeSaltColor(cation, anion);
        return new PotentialSalt(id, name, name, formula, mass, cation, anion, cCount, aCount, rgb);
    }

    public String id() {
        return id;
    }

    public String englishName() {
        return englishName;
    }

    public String chemicalName() {
        return chemicalName;
    }

    public String formula() {
        return formula;
    }

    public double molarMass() {
        return molarMass;
    }

    public ChemicalIon cation() {
        return cation;
    }

    public ChemicalIon anion() {
        return anion;
    }

    public int cationCount() {
        return cationCount;
    }

    public int anionCount() {
        return anionCount;
    }

    public int rgb() {
        return rgb;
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
            sb.append((char) ('₀' + (digits.charAt(i) - '0')));
        }
        return sb.toString();
    }

    private static int computeSaltColor(ChemicalIon cation, ChemicalIon anion) {
        // Salts are typically lighter/chalkier than elemental metals unless colored by transition/chromate anions.
        int cRgb = cation.rgb();
        int aRgb = anion.rgb();
        int r = Math.clamp((int) Math.round((((cRgb >> 16) & 0xFF) * 0.55 + ((aRgb >> 16) & 0xFF) * 0.45)), 0, 255);
        int g = Math.clamp((int) Math.round((((cRgb >> 8) & 0xFF) * 0.55 + ((aRgb >> 8) & 0xFF) * 0.45)), 0, 255);
        int b = Math.clamp((int) Math.round(((cRgb & 0xFF) * 0.55 + (aRgb & 0xFF) * 0.45)), 0, 255);
        return (r << 16) | (g << 8) | b;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PotentialSalt that)) {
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
        return englishName + " (" + formula + ")";
    }
}
