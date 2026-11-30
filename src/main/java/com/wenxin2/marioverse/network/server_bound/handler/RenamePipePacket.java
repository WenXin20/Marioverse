package com.wenxin2.marioverse.network.server_bound.handler;

import com.wenxin2.marioverse.blocks.entities.WarpPipeBlockEntity;
import com.wenxin2.marioverse.inventory.WarpPipeMenu;
import com.wenxin2.marioverse.network.server_bound.data.RenamePipePayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class RenamePipePacket {
    public static final RenamePipePacket INSTANCE = new RenamePipePacket();

    public static RenamePipePacket get() {
        return INSTANCE;
    }

    public void handle(final RenamePipePayload payload, IPayloadContext context) {
        if (context.flow().isServerbound()) {
            context.enqueueWork(() -> {
                if (payload.customName() == null)
                    return;
                ServerPlayer player = (ServerPlayer) context.player();
                if (player.containerMenu.containerId == payload.containerId()
                        && player.containerMenu instanceof WarpPipeMenu menu) {
                    menu.getAccess().execute((level, pos) -> {
                        if (level.getBlockEntity(pos) instanceof WarpPipeBlockEntity pipeBE) {
                            Component name = Component.literal(payload.customName());
                            pipeBE.setCustomName(name);
                            pipeBE.setPipeName(name);
                        }
                    });
                }
            });
        }
    }
}
