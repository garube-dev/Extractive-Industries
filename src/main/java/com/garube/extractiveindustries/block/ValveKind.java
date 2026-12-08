package com.garube.extractiveindustries.block;

/**
 * Defines the six multiblock inlet and outlet valve variants (Item, Fluid, Energy x Inlet, Outlet).
 */
public enum ValveKind {
    ITEM_INLET("item_inlet_valve", IOType.ITEM, true, "Item Inlet Valve"),
    ITEM_OUTLET("item_outlet_valve", IOType.ITEM, false, "Item Outlet Valve"),
    FLUID_INLET("fluid_inlet_valve", IOType.FLUID, true, "Fluid Inlet Valve"),
    FLUID_OUTLET("fluid_outlet_valve", IOType.FLUID, false, "Fluid Outlet Valve"),
    ENERGY_INLET("energy_inlet_valve", IOType.ENERGY, true, "Energy Inlet Valve"),
    ENERGY_OUTLET("energy_outlet_valve", IOType.ENERGY, false, "Energy Outlet Valve");

    public enum IOType {
        ITEM,
        FLUID,
        ENERGY
    }

    private final String id;
    private final IOType ioType;
    private final boolean inlet;
    private final String englishName;

    ValveKind(String id, IOType ioType, boolean inlet, String englishName) {
        this.id = id;
        this.ioType = ioType;
        this.inlet = inlet;
        this.englishName = englishName;
    }

    public String id() {
        return id;
    }

    public IOType ioType() {
        return ioType;
    }

    public boolean isInlet() {
        return inlet;
    }

    public boolean isOutlet() {
        return !inlet;
    }

    public String englishName() {
        return englishName;
    }
}
