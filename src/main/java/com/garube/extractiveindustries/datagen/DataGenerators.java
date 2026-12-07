package com.garube.extractiveindustries.datagen;

import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class DataGenerators {
    private DataGenerators() {
    }

    public static void gatherData(GatherDataEvent event) {
        if (event.includeServer()) {
            ModDataGenServer.configure(
                    event.getGenerator(),
                    event.getExistingFileHelper(),
                    event.getLookupProvider(),
                    true,
                    false
            );
        }
    }
}
