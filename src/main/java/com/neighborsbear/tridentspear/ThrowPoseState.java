package com.neighborsbear.tridentspear;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;

// 클라이언트에서 "누가 어느 손으로 던지기 차징 중인지"를 기억한다 (자세를 그리는 데 쓴다)
// 엔티티 번호로 저장한다. 내 상태는 내 입력 처리가, 다른 플레이어의 상태는 서버가 보낸 알림이 넣는다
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

    // 월드를 나갈 때 전부 지운다
    public static void clearAll() {
        STATES.clear();
    }

    // 월드에서 사라진 엔티티(멀리 떠났거나 접속을 끊은 플레이어)의 기록을 지운다
    public static void removeMissing(Level level) {
        if (STATES.isEmpty()) {
            return;
        }
        STATES.keySet().removeIf(id -> level.getEntity(id) == null);
    }
}