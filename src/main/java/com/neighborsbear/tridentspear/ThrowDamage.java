package com.neighborsbear.tridentspear;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

// 던진 창의 기본 피해를 정하는 곳
public class ThrowDamage {
    // 던진 창이 줄 수 있는 최소 피해 (나무 창처럼 공격 피해가 0인 무기를 위한 값)
    public static final float MIN_DAMAGE = 0.5F;

    // 아이템의 공격 피해(툴팁에서 오른쪽 값)를 읽는다. 최소 피해보다 낮으면 최소 피해를 돌려준다.
    // 지금은 "더하기" 방식의 수정치만 합산한다. 배율 방식의 수정치는 다루지 않는다.
    public static float fromStack(ItemStack stack) {
        double[] sum = {0.0};
        stack.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.equals(Attributes.ATTACK_DAMAGE)
                    && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                sum[0] += modifier.amount();
            }
        });
        return (float) Math.max(sum[0], MIN_DAMAGE);
    }
}