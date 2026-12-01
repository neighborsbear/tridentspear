package com.neighborsbear.tridentspear;

import java.util.Map;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.KineticWeapon;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

// 바닐라 삼지창에 창의 기능(찌르기, 돌격)을 입히고, 설정 파일의 돌격 항목을 아이템 기본값에 적용한다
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
                KineticWeapon mixed = new KineticWeapon(
                        fromDiamond.contactCooldownTicks(),
                        fromDiamond.delayTicks(),
                        fromDiamond.dismountConditions(),
                        fromDiamond.knockbackConditions(),
                        fromDiamond.damageConditions(),
                        fromDiamond.forwardMovement(),
                        fromNetherite.damageMultiplier(),
                        fromDiamond.sound(),
                        fromDiamond.hitSound());
                // 설정 파일에 삼지창의 돌격 항목이 있으면 위의 기본값 위에 덮어쓴다
                builder.set(DataComponents.KINETIC_WEAPON, TuningConfig.applyCharge(Items.TRIDENT, mixed));
            }
        });
        tridentspear.LOGGER.debug("[trident] spear components applied to trident");

        // 설정 파일에 돌격 항목이 있는 다른 아이템(다른 모드의 창 포함)에도 적용한다
        for (Map.Entry<Item, TuningConfig.ItemTuning> entry : TuningConfig.all().entrySet()) {
            Item item = entry.getKey();
            if (item == Items.TRIDENT || !entry.getValue().hasChargeSettings()) {
                continue;
            }
            KineticWeapon base = item.components().get(DataComponents.KINETIC_WEAPON);
            if (base == null) {
                tridentspear.LOGGER.warn("[config] {} has no kinetic weapon component; charge settings ignored",
                        BuiltInRegistries.ITEM.getKey(item));
                continue;
            }
            event.modify(item, builder ->
                    builder.set(DataComponents.KINETIC_WEAPON, TuningConfig.applyCharge(item, base)));
        }
    }

    private static <T> void copy(DataComponentPatch.Builder builder, DataComponentMap from, DataComponentType<T> type) {
        T value = from.get(type);
        if (value != null) {
            builder.set(type, value);
        }
    }
}