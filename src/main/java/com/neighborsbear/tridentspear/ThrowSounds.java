package com.neighborsbear.tridentspear;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

// 던지거나 돌진할 때 나는 소리를 정하는 곳
public class ThrowSounds {

    // 아이템의 인챈트가 소리를 지정하면 그 소리(급류는 급류 소리), 없으면 바닐라 삼지창 던지기 소리를 쓴다.
    // 나중에 "아이템별로 소리를 따로 지정"하는 기능은 이 메서드를 확장하면 된다.
    public static SoundEvent forStack(ItemStack stack) {
        Holder<SoundEvent> holder = EnchantmentHelper
                .pickHighestLevel(stack, EnchantmentEffectComponents.TRIDENT_SOUND)
                .orElse(SoundEvents.TRIDENT_THROW);
        return holder.value();
    }
}