package com.neighborsbear.tridentspear;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

// 서버 -> 클라이언트: "이 엔티티(플레이어)가 던지기 차징 자세를 시작했다/끝냈다"
public record ThrowPoseBroadcastPayload(int entityId, boolean active, boolean offHand) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ThrowPoseBroadcastPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(tridentspear.MODID, "throw_pose_broadcast"));

    public static final StreamCodec<ByteBuf, ThrowPoseBroadcastPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ThrowPoseBroadcastPayload::entityId,
            ByteBufCodecs.BOOL, ThrowPoseBroadcastPayload::active,
            ByteBufCodecs.BOOL, ThrowPoseBroadcastPayload::offHand,
            ThrowPoseBroadcastPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}