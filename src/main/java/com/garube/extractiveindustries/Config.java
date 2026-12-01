package com.garube.extractiveindustries;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue FE_PER_EU = BUILDER
            .comment("How many Forge Energy (FE) units equal 1 Modern Industrialization EU for FE interoperability.")
            .defineInRange("fePerEu", 10, 1, 1000);

    public static final ModConfigSpec.IntValue QUARRY_MINING_SIZE = BUILDER
            .comment("Interior width and depth (in blocks) of a Quarry's mining area behind the machine.")
            .defineInRange("quarryMiningSize", 9, 3, 33);

    public static final ModConfigSpec.IntValue QUARRY_FRAME_TICKS_PER_BLOCK = BUILDER
            .comment("Ticks required for a Quarry to build each frame block (lower is faster).")
            .defineInRange("quarryFrameTicksPerBlock", 2, 1, 200);

    public static final ModConfigSpec.IntValue QUARRY_MINE_TICKS_PER_BLOCK = BUILDER
            .comment("Ticks required for a Quarry to mine each target block (lower is faster).")
            .defineInRange("quarryMineTicksPerBlock", 10, 1, 200);

    public static final ModConfigSpec.IntValue PUMP_WORK_TICKS = BUILDER
            .comment("Ticks required for a Fluid Pump to extend a pipe or drain a fluid source (lower is faster).")
            .defineInRange("pumpWorkTicks", 20, 1, 200);

    public static final ModConfigSpec.IntValue WELL_DRILLER_WORK_TICKS = BUILDER
            .comment("Ticks required for a Well Driller to break a block and extend its drill column (lower is faster).")
            .defineInRange("wellDrillerWorkTicks", 15, 1, 200);

    public static final ModConfigSpec.IntValue TUNNEL_BORER_MINING_SIZE = BUILDER
            .comment("Interior width and height (in blocks) of a Tunnel Borer's horizontal tunnel.")
            .defineInRange("tunnelBorerMiningSize", 5, 3, 33);

    public static final ModConfigSpec.IntValue TUNNEL_BORER_LENGTH = BUILDER
            .comment("Maximum horizontal distance (in blocks) a Tunnel Borer excavates forward.")
            .defineInRange("tunnelBorerLength", 64, 8, 128);

    public static final ModConfigSpec.IntValue TUNNEL_BORER_FRAME_TICKS_PER_BLOCK = BUILDER
            .comment("Ticks required for a Tunnel Borer to build each frame block (lower is faster).")
            .defineInRange("tunnelBorerFrameTicksPerBlock", 2, 1, 200);

    public static final ModConfigSpec.IntValue TUNNEL_BORER_MINE_TICKS_PER_BLOCK = BUILDER
            .comment("Ticks required for a Tunnel Borer to mine each target block (lower is faster).")
            .defineInRange("tunnelBorerMineTicksPerBlock", 10, 1, 200);

    static final ModConfigSpec SPEC = BUILDER.build();
}
