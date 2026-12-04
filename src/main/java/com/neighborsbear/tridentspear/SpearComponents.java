package com.neighborsbear.tridentspear;

import java.util.Optional;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.UseEffects;

// 삼지창에 붙일 창 컴포넌트 값. 새 방식/옛 방식 양쪽에서 쓰므로 Initializer를 참조하지 않는다.
// 26.1부터는 이 시점에 다른 아이템의 components()를 읽을 수 없어서 (아직 묶이기 전이라 크래시)
// 바닐라 창의 값을 코드로 옮겨 적었다.
final class SpearComponents {

    private SpearComponents() {
    }

    // 삼지창: DAMAGE_TYPE을 뺀 나머지 전부
    static void applyTrident(DataComponentMap.Builder builder) {
        // 찌르기와 공격 범위 등: 바닐라 네더라이트 창의 값 (삼지창의 공격력과 공격 속도는 그대로 둔다)
        builder.set(DataComponents.PIERCING_WEAPON, new PiercingWeapon(
                true, false,
                Optional.of(SoundEvents.SPEAR_ATTACK),
                Optional.of(SoundEvents.SPEAR_HIT)));
        builder.set(DataComponents.ATTACK_RANGE,
                new AttackRange(2.0F, 4.5F, 2.0F, 6.5F, 0.125F, 0.5F));
        builder.set(DataComponents.MINIMUM_ATTACK_CHARGE, 1.0F);
        builder.set(DataComponents.SWING_ANIMATION,
                new SwingAnimation(SwingAnimationType.STAB, (int) (1.15F * 20)));
        builder.set(DataComponents.USE_EFFECTS, new UseEffects(true, false, 1.0F));

        // 우클릭 돌격: 지속시간 등은 다이아 창, 피해 배수는 네더라이트 창
        KineticWeapon mixed = new KineticWeapon(
                10,
                (int) (0.5F * 20),
                KineticWeapon.Condition.ofAttackerSpeed(60, 10.0F),
                KineticWeapon.Condition.ofAttackerSpeed(130, 5.1F),
                KineticWeapon.Condition.ofRelativeSpeed(200, 4.6F),
                0.38F,
                1.2F,
                Optional.of(SoundEvents.SPEAR_USE),
                Optional.of(SoundEvents.SPEAR_HIT));
        // 설정 파일에 삼지창의 돌격 항목이 있으면 위의 기본값 위에 덮어쓴다
        builder.set(DataComponents.KINETIC_WEAPON, TuningConfig.applyCharge(Items.TRIDENT, mixed));
    }

    // 설정 파일에 돌격 항목이 있는 다른 아이템: 그 아이템 "자기 builder"의 값만 읽어서 수정
    static void applyConfig(Item item, DataComponentMap.Builder builder) {
        KineticWeapon base = builder.get(DataComponents.KINETIC_WEAPON);
        if (base == null) {
            tridentspear.LOGGER.warn("[config] {} has no kinetic weapon component; charge settings ignored",
                    BuiltInRegistries.ITEM.getKey(item));
            return;
        }
        builder.set(DataComponents.KINETIC_WEAPON, TuningConfig.applyCharge(item, base));
    }
}