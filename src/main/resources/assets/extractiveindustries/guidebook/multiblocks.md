---
navigation:
  title: "3x3x3 Brick Multiblocks"
  icon: "extractiveindustries:kiln"
  position: 2
item_ids:
  - extractiveindustries:firebrick
  - extractiveindustries:foundry_bricks
  - extractiveindustries:blast_furnace_bricks
  - extractiveindustries:coke_oven
  - extractiveindustries:alloy_foundry
  - extractiveindustries:blast_furnace
  - extractiveindustries:kiln
  - extractiveindustries:charcoal_furnace
  - extractiveindustries:item_inlet_valve
  - extractiveindustries:item_outlet_valve
  - extractiveindustries:fluid_inlet_valve
  - extractiveindustries:fluid_outlet_valve
  - extractiveindustries:energy_inlet_valve
  - extractiveindustries:energy_outlet_valve
  - extractiveindustries:borosilicate_glass
  - extractiveindustries:borosilicate_tank
---

# Brick & Terracotta Multiblocks

Extractive Industries provides five **hollow multiblocks**: a **3x3x4 Terracotta Kiln** and four **3x3x3 brick multiblocks**.

## Building a Structure

To assemble any multiblock:

1. Place the **controller block** in the **center of the front face**, one layer above the 3x3 base (second layer from the bottom), facing outward.
2. Fill the outer shell behind and around the controller with the required casing block—or swap any outer casing block for an **Inlet or Outlet Valve**.
3. Leave the **center interior empty (Air)**: 1 block in the middle of 3x3x3 structures, and the 2-block-tall center shaft inside the 3x3x4 Kiln.
4. Supply solid furnace fuel, liquid fuel (via a Fluid Inlet Valve), or EU/FE power (via an Energy Inlet Valve), and insert materials into the input slot(s).

The controller automatically forms when the structure is complete and exposes neo-compatible `ItemHandler` automation on its faces. Click the **progress indicator bar** inside any multiblock GUI to browse all recipes for that machine in JEI.

## Multiblock Valves

Replace any outer casing block in the shell with valves to automate inputs, outputs, liquid fuels, or electric power:

- <ItemLink id="extractiveindustries:item_inlet_valve" /> / <ItemLink id="extractiveindustries:item_outlet_valve" />: 4-slot item hatches that pull from or push into adjacent inventories on their port face.
- <ItemLink id="extractiveindustries:fluid_inlet_valve" /> / <ItemLink id="extractiveindustries:fluid_outlet_valve" />: 16,000 mB fluid tanks; linked **Fluid Inlet Valves** burn Lava, Crude Oil, or Ethanol to power the multiblock instead of coal.
- <ItemLink id="extractiveindustries:energy_inlet_valve" /> / <ItemLink id="extractiveindustries:energy_outlet_valve" />: 16,000 EU buffers supporting both Modern Industrialization EU and NeoForge FE; linked **Energy Inlet Valves** power multiblocks electrically at 4 EU/t.

**Port Controls:** Shift-right-click a valve (or click the **Port** button in its GUI) to rotate its active transfer face. Any Inlet valve can be shapelessly crafted into its corresponding Outlet valve and vice versa.

<Recipe id="extractiveindustries:item_inlet_valve" />

<Recipe id="extractiveindustries:fluid_inlet_valve" />

<Recipe id="extractiveindustries:energy_inlet_valve" />

## Early & Firebrick Machines

- <ItemLink id="extractiveindustries:kiln" /> (**3x3x4 Terracotta** casing, hollow 1x2x1 center, 2 inputs -> 2 outputs): High-heat ceramic, glass, limestone, and brick firing.
- <ItemLink id="extractiveindustries:coke_oven" /> (**3x3x3 Firebrick** casing, hollow center, 1 input -> 1 output): Cokes coal and carbonizes fuels.
- <ItemLink id="extractiveindustries:charcoal_furnace" /> (**3x3x3 Firebrick** casing, hollow center, 2 inputs -> 2 outputs): Pyrolysis of wood logs and tar sands into charcoal, coal, and potash byproducts.

<Recipe id="extractiveindustries:coke_oven" />

<Recipe id="extractiveindustries:kiln" />

<Recipe id="extractiveindustries:charcoal_furnace" />

## Advanced Brick Machines

- <ItemLink id="extractiveindustries:alloy_foundry" /> (**Foundry Bricks** casing, 2 inputs -> 1 output): Smelts bronze, brass, electrum, cupronickel, and invar alloys.
- <ItemLink id="extractiveindustries:blast_furnace" /> (**Blast Furnace Bricks** casing, 2 inputs -> 1 output): High-temperature metallurgical smelting.

<Recipe id="extractiveindustries:alloy_foundry" />

<Recipe id="extractiveindustries:blast_furnace" />

## Borosilicate Glass & Multiblock Tanks

<ItemLink id="extractiveindustries:borosilicate_glass" /> is crafted from Glass, Silicon Dioxide (Quartz), and Limestone (or fired in a **Kiln**) and used to construct <ItemLink id="extractiveindustries:borosilicate_tank" />s.

- **10 Buckets Per Block:** Each Borosilicate Tank block adds **10,000 mB** (10 buckets) of storage.
- **Freeform Multiblocks:** Adjacent Borosilicate Tank blocks (sharing empty or matching fluid) automatically merge into a larger shared tank accessible from any block face.
- **Inspection & Automation:** Right-click with an empty hand to view stored fluid and capacity; use buckets or fluid pipes on any block, or read comparator levels and dynamic fluid lighting.

<Recipe id="extractiveindustries:borosilicate_glass" />

<Recipe id="extractiveindustries:borosilicate_tank" />

