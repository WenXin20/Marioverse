package com.wenxin2.marioverse.network.server_bound.data;

import com.wenxin2.marioverse.Marioverse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record TransferOwnerPayload(int containerId, int action, String playerName) implements CustomPacketPayload {
    public static final Type<TransferOwnerPayload> PAYLOAD = new Type<>(ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "transfer_owner_payload"));
    public static final int ADD = 1;
    public static final int REMOVE = 2;
    public static final int TRANSFER = 0;

    @NotNull
    @Override
    public Type<TransferOwnerPayload> type() {
        return PAYLOAD;
    }

    public static final StreamCodec<FriendlyByteBuf, TransferOwnerPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, TransferOwnerPayload::containerId,
                    ByteBufCodecs.VAR_INT, TransferOwnerPayload::action,
                    ByteBufCodecs.stringUtf8(16), TransferOwnerPayload::playerName,
                    TransferOwnerPayload::new);
}