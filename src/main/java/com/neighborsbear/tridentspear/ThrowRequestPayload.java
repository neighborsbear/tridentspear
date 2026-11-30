package com.neighborsbear.tridentspear;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

// 클라이언트 -> 서버: "이 손에 든 아이템을 던지고 싶다"
public record ThrowRequestPayload(boolean offHand, int chargeTicks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ThrowRequestPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(tridentspear.MODID, "throw_request"));

    public static final StreamCodec<ByteBuf, ThrowRequestPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ThrowRequestPayload::offHand,
            ByteBufCodecs.VAR_INT, ThrowRequestPayload::chargeTicks,
            ThrowRequestPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}