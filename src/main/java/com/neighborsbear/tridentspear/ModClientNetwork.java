package com.neighborsbear.tridentspear;

import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// 서버가 보내준 "다른 플레이어의 던지기 차징 자세"를 받아서 기록한다
@EventBusSubscriber(modid = tridentspear.MODID, value = Dist.CLIENT)
public class ModClientNetwork {

    @SubscribeEvent
    public static void registerClientPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(ThrowPoseBroadcastPayload.TYPE, ModClientNetwork::handleThrowPose);
    }

    private static void handleThrowPose(final ThrowPoseBroadcastPayload payload, final IPayloadContext context) {
        if (payload.active()) {
            InteractionHand hand = payload.offHand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            ThrowPoseState.set(payload.entityId(), hand, 1);
        } else {
            ThrowPoseState.clear(payload.entityId());
        }
    }
}