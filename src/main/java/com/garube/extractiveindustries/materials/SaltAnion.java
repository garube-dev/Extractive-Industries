package com.garube.extractiveindustries.materials;

/**
 * Standard salt anions supported by {@link SaltBuilder}.
 */
public enum SaltAnion {
    CHLORIDE("Chloride", "chloride"),
    FLUORIDE("Fluoride", "fluoride"),
    CARBONATE("Carbonate", "carbonate"),
    SULFATE("Sulfate", "sulfate"),
    PHOSPHATE("Phosphate", "phosphate"),
    NITRATE("Nitrate", "nitrate"),
    HYDROXIDE("Hydroxide", "hydroxide"),
    OXIDE("Oxide", "oxide"),
    SULFIDE("Sulfide", "sulfide"),
    BORATE("Borate", "borate"),
    ACETATE("Acetate", "acetate"),
    TUNGSTATE("Tungstate", "tungstate"),
    CYANIDE("Cyanide", "cyanide"),
    ARSENATE("Arsenate", "arsenate");

    private final String englishName;
    private final String id;

    SaltAnion(String englishName, String id) {
        this.englishName = englishName;
        this.id = id;
    }

    public String englishName() {
        return englishName;
    }

    public String id() {
        return id;
    }
}
