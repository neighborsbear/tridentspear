package com.neighborsbear.tridentspear;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// 던지기 차징 자세를 서버가 확인하고, 근처의 다른 플레이어에게 전달한다
@EventBusSubscriber(modid = tridentspear.MODID)
public class ThrowPoseSync {
    // 서버가 기억하는 "지금 던지기 차징 자세인 플레이어와 손"
    private static final Map<UUID, InteractionHand> ACTIVE = new HashMap<>();

    // 클라이언트가 보낸 자세 시작/끝을 처리한다
    public static void handleClientUpdate(final ThrowPosePayload payload, final IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        if (!payload.active()) {
            stop(player);
            return;
        }
        InteractionHand hand = payload.offHand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        // 던질 수 있는 아이템을 우클릭으로 쓰는 중일 때만 받아준다 (그렇지 않으면 무시)
        if (!isUsingThrowable(player, hand)) {
            return;
        }
        // 이미 같은 손으로 켜져 있으면 다시 전달하지 않는다
        if (ACTIVE.get(player.getUUID()) == hand) {
            return;
        }
        ACTIVE.put(player.getUUID(), hand);
        broadcast(player, true, hand);
    }

    private static boolean isUsingThrowable(ServerPlayer player, InteractionHand hand) {
        return player.isAlive()
                && player.isUsingItem()
                && player.getUsedItemHand() == hand
                && player.getUseItem().has(DataComponents.KINETIC_WEAPON);
    }

    private static void stop(ServerPlayer player) {
        if (ACTIVE.remove(player.getUUID()) != null) {
            broadcast(player, false, InteractionHand.MAIN_HAND);
        }
    }

    // 나를 볼 수 있는 다른 플레이어에게만 보낸다 (나 자신은 이미 알고 있다)
    private static void broadcast(ServerPlayer player, boolean active, InteractionHand hand) {
        PacketDistributor.sendToPlayersTrackingEntity(player,
                new ThrowPoseBroadcastPayload(player.getId(), active, hand == InteractionHand.OFF_HAND));
    }

    // 매 틱: 아이템 사용을 멈췄거나 죽었거나 손이 바뀌었으면 자세를 끝낸다
    // (클라이언트의 "끝" 알림이 빠져도 다른 사람 화면에 자세가 남지 않게 한다)
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        InteractionHand hand = ACTIVE.get(player.getUUID());
        if (hand == null) {
            return;
        }
        if (!isUsingThrowable(player, hand)) {
            stop(player);
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ACTIVE.clear();
    }
}