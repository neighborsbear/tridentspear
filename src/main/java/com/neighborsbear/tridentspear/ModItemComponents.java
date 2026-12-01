package com.neighborsbear.tridentspear;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.KineticWeapon;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

// 바닐라 삼지창에 창의 기능(찌르기, 돌격)을 입힌다
@EventBusSubscriber(modid = tridentspear.MODID)
public class ModItemComponents {

    @SubscribeEvent
    public static void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        event.modify(Items.TRIDENT, builder -> {
            // 찌르기와 공격 범위 등은 바닐라 네더라이트 창에서 그대로 가져온다 (삼지창의 공격력과 공격 속도는 그대로 둔다)
            DataComponentMap netherite = Items.NETHERITE_SPEAR.components();
            copy(builder, netherite, DataComponents.PIERCING_WEAPON);       // 좌클릭 찌르기
            copy(builder, netherite, DataComponents.ATTACK_RANGE);          // 공격 범위
            copy(builder, netherite, DataComponents.MINIMUM_ATTACK_CHARGE); // 찌르기에 필요한 최소 공격 충전
            copy(builder, netherite, DataComponents.SWING_ANIMATION);       // 찌르기 동작
            copy(builder, netherite, DataComponents.USE_EFFECTS);           // 돌격 중 질주 가능
            copy(builder, netherite, DataComponents.DAMAGE_TYPE);           // 피해 종류

            // 우클릭 돌격은 두 창을 섞는다: 지속시간 등은 가벼운 다이아 창, 피해 배수는 네더라이트 창
            KineticWeapon fromNetherite = netherite.get(DataComponents.KINETIC_WEAPON);
            KineticWeapon fromDiamond = Items.DIAMOND_SPEAR.components().get(DataComponents.KINETIC_WEAPON);
            if (fromNetherite != null && fromDiamond != null) {
                builder.set(DataComponents.KINETIC_WEAPON, new KineticWeapon(
                        fromDiamond.contactCooldownTicks(),
                        fromDiamond.delayTicks(),
                        fromDiamond.dismountConditions(),
                        fromDiamond.knockbackConditions(),
                        fromDiamond.damageConditions(),
                        fromDiamond.forwardMovement(),
                        fromNetherite.damageMultiplier(),
                        fromDiamond.sound(),
                        fromDiamond.hitSound()));
            }
        });
        tridentspear.LOGGER.info("[trident] spear components applied to trident");
    }

    private static <T> void copy(DataComponentPatch.Builder builder, DataComponentMap from, DataComponentType<T> type) {
        T value = from.get(type);
        if (value != null) {
            builder.set(type, value);
        }
    }
}