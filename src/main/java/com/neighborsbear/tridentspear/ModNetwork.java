package com.neighborsbear.tridentspear;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = tridentspear.MODID)
public class ModNetwork {

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // "1"은 네트워크 버전. 패킷 구조를 바꿀 때 올린다
        final PayloadRegistrar registrar = event.registrar("1");

        // 클라이언트 -> 서버 전용 패킷
        registrar.playToServer(
                ThrowRequestPayload.TYPE,
                ThrowRequestPayload.STREAM_CODEC,
                ServerPayloadHandler::handleThrowRequest);
    }
}