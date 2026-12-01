package com.garube.extractiveindustries.network;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.FluidPumpBlockEntity;
import com.garube.extractiveindustries.block.QuarryBlockEntity;
import com.garube.extractiveindustries.block.TunnelBorerBlockEntity;
import com.garube.extractiveindustries.block.WellDrillerBlockEntity;
import com.garube.extractiveindustries.menu.MachineMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Serverbound payload sent from machine GUIs to update per-machine speed (for Pump and Quarry)
 * and mining diameter (for Quarry).
 */
public record UpdateMachineConfigPayload(BlockPos pos, int speedPercent, int diameter) implements CustomPacketPayload {
    public static final Type<UpdateMachineConfigPayload> TYPE =
            new Type<>(ExtractiveIndustries.id("update_machine_config"));

    public static final StreamCodec<ByteBuf, UpdateMachineConfigPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, UpdateMachineConfigPayload::pos,
                    ByteBufCodecs.VAR_INT, UpdateMachineConfigPayload::speedPercent,
                    ByteBufCodecs.VAR_INT, UpdateMachineConfigPayload::diameter,
                    UpdateMachineConfigPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleServer(UpdateMachineConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            applySettings(player, payload);
        });
    }

    public static boolean applySettings(ServerPlayer player, UpdateMachineConfigPayload payload) {
        if (!player.level().isLoaded(payload.pos()) || !player.canInteractWithBlock(payload.pos(), 4.0D)) {
            return false;
        }
        if (!(player.containerMenu instanceof MachineMenu machineMenu)
                || !machineMenu.getBlockPos().equals(payload.pos())) {
            return false;
        }

        BlockEntity blockEntity = player.level().getBlockEntity(payload.pos());
        if (blockEntity instanceof FluidPumpBlockEntity pump) {
            pump.setSpeedPercent(payload.speedPercent());
            return true;
        }
        if (blockEntity instanceof QuarryBlockEntity quarry) {
            quarry.setSpeedPercent(payload.speedPercent());
            if (payload.diameter() > 0) {
                quarry.setDiameter(payload.diameter());
            }
            return true;
        }
        if (blockEntity instanceof WellDrillerBlockEntity driller) {
            driller.setSpeedPercent(payload.speedPercent());
            return true;
        }
        if (blockEntity instanceof TunnelBorerBlockEntity borer) {
            borer.setSpeedPercent(payload.speedPercent());
            if (payload.diameter() > 0) {
                borer.setDiameter(payload.diameter());
            }
            return true;
        }
        return false;
    }
}
