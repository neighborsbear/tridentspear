package com.neighborsbear.tridentspear;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = tridentspear.MODID)
public class ModNetwork {

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // "2"는 네트워크 버전. 패킷 구조를 바꿀 때 올린다
        final PayloadRegistrar registrar = event.registrar("2");

        // 클라이언트 -> 서버: 던지기 요청
        registrar.playToServer(
                ThrowRequestPayload.TYPE,
                ThrowRequestPayload.STREAM_CODEC,
                ServerPayloadHandler::handleThrowRequest);

        // 클라이언트 -> 서버: 던지기 차징 자세 시작/끝
        registrar.playToServer(
                ThrowPosePayload.TYPE,
                ThrowPosePayload.STREAM_CODEC,
                ThrowPoseSync::handleClientUpdate);

        // 서버 -> 클라이언트: 다른 플레이어의 던지기 차징 자세
        // 받는 쪽 처리는 클라이언트 전용 클래스(ModClientNetwork)에서 등록한다
        registrar.playToClient(
                ThrowPoseBroadcastPayload.TYPE,
                ThrowPoseBroadcastPayload.STREAM_CODEC);
    }
}