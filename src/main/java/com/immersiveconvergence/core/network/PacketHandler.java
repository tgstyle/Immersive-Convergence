package com.immersiveconvergence.core.network;

import com.immersiveconvergence.api.network.ICChannel;
import com.immersiveconvergence.api.network.MessageMenuSync;
import com.immersiveconvergence.api.network.MessageMenuUpdate;
import com.immersiveconvergence.api.network.MessageMultiblockData;
import com.immersiveconvergence.api.network.MessageMultiblockTemplates;
import com.immersiveconvergence.api.network.MessageOSDRequest;
import com.immersiveconvergence.api.network.MessageOSDSync;
import com.immersiveconvergence.api.network.MessageTileSync;
import com.immersiveconvergence.core.util.ICLib;

public class PacketHandler {
    public static final ICChannel CHANNEL = new ICChannel(ICLib.rl("main"), "5");

    public static void initialize() {
        CHANNEL.registerMessage(MessageTileSync.class, MessageTileSync::new);
        CHANNEL.registerMessage(MessageMenuUpdate.class, MessageMenuUpdate::new);
        CHANNEL.registerMessage(MessageMenuSync.class, MessageMenuSync::new);
        CHANNEL.registerMessage(MessageMultiblockData.class, MessageMultiblockData::new);
        CHANNEL.registerMessage(MessageMultiblockTemplates.class, MessageMultiblockTemplates::new);
        CHANNEL.registerMessage(ICWireSyncPacket.class, ICWireSyncPacket::new);
        CHANNEL.registerMessage(ICWireDeltaPacket.class, ICWireDeltaPacket::new);
        CHANNEL.registerMessage(MessageOSDRequest.class, MessageOSDRequest::new);
        CHANNEL.registerMessage(MessageOSDSync.class, MessageOSDSync::new);
    }
}
