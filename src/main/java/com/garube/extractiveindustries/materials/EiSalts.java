package com.garube.extractiveindustries.materials;

/**
 * Central registration class for all data-driven salts built with {@link SaltBuilder}
 * and {@link MaterialRegistry#addSalt(SaltBuilder)} / {@link MaterialRegistry#addSalts(SaltBuilder)}.
 */
public final class EiSalts {
    private EiSalts() {
    }

    public static void init() {
        MaterialRegistry.addSalts(SaltBuilder.forCation("Sodium")
                .cationChemical("Na", 22.99, 1)
                .gradient(0x181012, 0x94727C, 0xFADDE6, 0xFFFFFF)
                .allAnions()
                .chloride(SaltBuilder.SaltAnionOptions::shiny));

        MaterialRegistry.addSalts(SaltBuilder.forCation("Potassium")
                .cationChemical("K", 39.10, 1)
                .gradient(0x1A1012, 0x9A747C, 0xFCD8E0, 0xFFFFFF)
                .allAnions()
                .saltName(SaltAnion.CARBONATE, "Potash", "potassium_carbonate")
                .chloride(SaltBuilder.SaltAnionOptions::shiny));

        MaterialRegistry.addSalts(SaltBuilder.forCation("Calcium")
                .cationChemical("Ca", 40.08, 2)
                .gradient(0x161616, 0x8E8E8E, 0xF6F6F6, 0xFFFFFF)
                .allAnions()
                .saltName(SaltAnion.CARBONATE, "Limestone", "calcium_carbonate")
                .saltName(SaltAnion.HYDROXIDE, "Slaked Lime", "calcium_hydroxide")
                .fluoride(SaltBuilder.SaltAnionOptions::shiny));

        MaterialRegistry.addSalts(SaltBuilder.forCation("Lithium")
                .cationChemical("Li", 6.94, 1)
                .gradient(0x1C140E, 0xA17D62, 0xFCE3CC, 0xFFFFFF)
                .allAnions()
                .chloride(SaltBuilder.SaltAnionOptions::shiny));

        MaterialRegistry.addSalts(SaltBuilder.forCation("Magnesium")
                .cationChemical("Mg", 24.31, 2)
                .gradient(0x121314, 0x73767A, 0xDCE0E4, 0xFFFFFF)
                .allAnions()
                .chloride(SaltBuilder.SaltAnionOptions::shiny)
                .fluoride(SaltBuilder.SaltAnionOptions::shiny)
                .sulfate(SaltBuilder.SaltAnionOptions::shiny));

        MaterialRegistry.addSalts(SaltBuilder.forCation("Ammonium")
                .cationChemical("NH₄", true, 18.04, 1)
                .gradient(0x142416, 0x629E6A, 0xB8EBBF, 0xE6FFE9)
                .allAnions()
                .chloride(SaltBuilder.SaltAnionOptions::shiny)
                .nitrate(SaltBuilder.SaltAnionOptions::shiny));
    }
}
