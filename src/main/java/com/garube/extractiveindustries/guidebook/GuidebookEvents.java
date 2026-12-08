package com.garube.extractiveindustries.guidebook;

import com.garube.extractiveindustries.registry.ModItems;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Grants the "Resource Extraction and You" guidebook once per player per world on login.
 */
public final class GuidebookEvents {
    private GuidebookEvents() {
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            giveGuidebookIfFirstJoin(player);
        }
    }

    public static boolean giveGuidebookIfFirstJoin(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        GuidebookSavedData state = GuidebookSavedData.get(server);
        if (state.hasPlayerReceivedGuidebook(player)) {
            return false;
        }
        ItemStack guidebook = new ItemStack(ModItems.GUIDEBOOK.get());
        if (!player.getInventory().add(guidebook)) {
            player.drop(guidebook, false);
        }
        state.markPlayerReceivedGuidebook(player);
        return true;
    }
}
