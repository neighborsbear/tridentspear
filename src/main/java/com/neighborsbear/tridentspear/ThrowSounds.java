package com.neighborsbear.tridentspear;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

// 던질 때 나는 소리를 정하는 곳
public class ThrowSounds {

    // 지금은 모든 창이 바닐라 삼지창 던지기 소리를 쓴다.
    // 나중에 "아이템별로 소리를 따로 지정하고, 지정이 없으면 삼지창 소리"를 만들 때 이 메서드만 고치면 된다.
    public static SoundEvent forStack(ItemStack stack) {
        return SoundEvents.TRIDENT_THROW.value();
    }
}