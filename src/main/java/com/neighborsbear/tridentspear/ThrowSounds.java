package com.neighborsbear.tridentspear;

import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

// 던지거나 돌진할 때 나는 소리를 정하는 곳
public class ThrowSounds {

    // 1순위: 인챈트가 지정한 소리 (급류는 급류 소리)
    // 2순위: 설정 파일에서 이 아이템에 지정한 소리
    // 3순위: 바닐라 삼지창 던지기 소리
    public static SoundEvent forStack(ItemStack stack) {
        Optional<Holder<SoundEvent>> enchantSound =
                EnchantmentHelper.pickHighestLevel(stack, EnchantmentEffectComponents.TRIDENT_SOUND);
        if (enchantSound.isPresent()) {
            return enchantSound.get().value();
        }
        SoundEvent configured = TuningConfig.throwSound(stack);
        if (configured != null) {
            return configured;
        }
        return SoundEvents.TRIDENT_THROW.value();
    }
}