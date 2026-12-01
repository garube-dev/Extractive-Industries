package com.garube.extractiveindustries.network;

import com.garube.extractiveindustries.ExtractiveIndustries;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetworking {
    private ModNetworking() {
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(ExtractiveIndustries.MODID).versioned("1");
        registrar.playToServer(
                UpdateMachineConfigPayload.TYPE,
                UpdateMachineConfigPayload.STREAM_CODEC,
                UpdateMachineConfigPayload::handleServer
        );
    }
}
