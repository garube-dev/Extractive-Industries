package com.garube.extractiveindustries.materials;

/**
 * Central registration class for all data-driven salts built with
 * {@link SaltBuilder}
 * and {@link MaterialRegistry#addSalt(SaltBuilder)} /
 * {@link MaterialRegistry#addSalts(SaltBuilder)}.
 *
 * <p>
 * Alkali metals (Li, Na, K, Rb, Cs, Fr) exist exclusively as salts here,
 * alongside Ammonium.
 */
public final class EiSalts {
        private EiSalts() {
        }

        public static void init() {
                MaterialRegistry.addSalts(SaltBuilder.forCation("Lithium")
                                .cationChemical("Li", 6.94, 1)
                                .gradient(0x1C140E, 0xA17D62, 0xFCE3CC, 0xFFFFFF)
                                .allAnions()
                                .chloride(SaltBuilder.SaltAnionOptions::shiny));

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

                MaterialRegistry.addSalts(SaltBuilder.forCation("Rubidium")
                                .cationChemical("Rb", 85.47, 1)
                                .gradient(0x1A1024, 0x7A4FA8, 0xD7C2F0, 0xFFFFFF)
                                .allAnions()
                                .chloride(SaltBuilder.SaltAnionOptions::shiny));

                MaterialRegistry.addSalts(SaltBuilder.forCation("Cesium")
                                .cationChemical("Cs", 132.91, 1)
                                .gradient(0x1C1524, 0x7E60A0, 0xE5D2F5, 0xFFFFFF)
                                .allAnions()
                                .chloride(SaltBuilder.SaltAnionOptions::shiny));

                MaterialRegistry.addSalts(SaltBuilder.forCation("Francium")
                                .cationChemical("Fr", 223.02, 1)
                                .gradient(0x160A22, 0x5A2E82, 0xB98CE0, 0xF4E6FF)
                                .allAnions()
                                .chloride(SaltBuilder.SaltAnionOptions::shiny));

                MaterialRegistry.addSalts(SaltBuilder.forCation("Ammonium")
                                .cationChemical("NH₄", true, 18.04, 1)
                                .gradient(0x142416, 0x629E6A, 0xB8EBBF, 0xE6FFE9)
                                .allAnions()
                                .chloride(SaltBuilder.SaltAnionOptions::shiny)
                                .nitrate(SaltBuilder.SaltAnionOptions::shiny));
        }
}
