package com.garube.extractiveindustries.materials.set;

public enum MaterialSet {
    METALLIC("common"),
    COMMON("common"),
    SHINY("shiny"),
    STONE("common"),
    DULL("common");

    public final String name;

    MaterialSet(String name) {
        this.name = name;
    }
}
