package com.neighborsbear.tridentspear;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.InteractionHand;

// 클라이언트에서 "누가 어느 손으로 던지기 차징 중인지"를 기억한다 (자세를 그리는 데 쓴다)
// 엔티티 번호로 저장해서, 나중에 다른 플레이어의 상태도 같은 방식으로 넣을 수 있다
public class ThrowPoseState {
    public record Entry(InteractionHand hand, int chargeTicks) {
    }

    private static final Map<Integer, Entry> STATES = new HashMap<>();

    public static void set(int entityId, InteractionHand hand, int chargeTicks) {
        STATES.put(entityId, new Entry(hand, chargeTicks));
    }

    public static void clear(int entityId) {
        STATES.remove(entityId);
    }

    public static Entry get(int entityId) {
        return STATES.get(entityId);
    }
}