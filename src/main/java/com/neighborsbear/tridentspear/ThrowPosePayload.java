package com.neighborsbear.tridentspear;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

// 클라이언트 -> 서버: "던지기 차징 자세를 시작했다/끝냈다"
public record ThrowPosePayload(boolean active, boolean offHand) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ThrowPosePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(tridentspear.MODID, "throw_pose"));

    public static final StreamCodec<ByteBuf, ThrowPosePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ThrowPosePayload::active,
            ByteBufCodecs.BOOL, ThrowPosePayload::offHand,
            ThrowPosePayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}