package com.garube.extractiveindustries.guidebook;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Tracks per-world which players have already received the starter "Resource Extraction and You" guidebook.
 */
public class GuidebookSavedData extends SavedData {
    private static final String DATA_NAME = "extractiveindustries_guidebook";
    private static final String TAG_RECEIVED_PLAYERS = "receivedPlayers";
    private static final Factory<GuidebookSavedData> FACTORY =
            new Factory<>(GuidebookSavedData::new, GuidebookSavedData::load);

    private final Set<String> receivedPlayers;

    public GuidebookSavedData() {
        this(new HashSet<>());
    }

    private GuidebookSavedData(Set<String> receivedPlayers) {
        this.receivedPlayers = receivedPlayers;
    }

    public boolean hasPlayerReceivedGuidebook(Player player) {
        return receivedPlayers.contains(player.getStringUUID());
    }

    public void markPlayerReceivedGuidebook(Player player) {
        if (receivedPlayers.add(player.getStringUUID())) {
            setDirty();
        }
    }

    public static GuidebookSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        Set<String> players = new HashSet<>();
        ListTag list = tag.getList(TAG_RECEIVED_PLAYERS, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            players.add(list.getString(i));
        }
        return new GuidebookSavedData(players);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (String uuid : receivedPlayers) {
            list.add(StringTag.valueOf(uuid));
        }
        tag.put(TAG_RECEIVED_PLAYERS, list);
        return tag;
    }

    public static GuidebookSavedData get(MinecraftServer server) {
        ServerLevel overworld = server.getLevel(ServerLevel.OVERWORLD);
        if (overworld == null) {
            throw new IllegalStateException("Overworld is not loaded");
        }
        return overworld.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }
}
