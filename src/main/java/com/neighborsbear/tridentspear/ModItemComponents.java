package com.neighborsbear.tridentspear;

import java.util.Map;
import java.util.Optional;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.UseEffects;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

// 바닐라 삼지창에 창의 기능(찌르기, 돌격)을 입히고, 설정 파일의 돌격 항목을 아이템 기본값에 적용한다.
// 26.1부터는 이 시점에 다른 아이템의 components()를 읽을 수 없다 (아직 묶이기 전이라 크래시).
// 그래서 삼지창 값은 바닐라 창의 값을 코드로 옮겨 적었고, 다른 아이템은 "그 아이템 자신의 builder"만 읽는다.
@EventBusSubscriber(modid = tridentspear.MODID)
public class ModItemComponents {

    // 다른 모드가 기본 컴포넌트를 먼저 바꿔 둔 뒤의 값을 보도록 우선순위를 가장 낮게 둔다
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void modifyDefaults(ModifyDefaultComponentsEvent event) {

        event.modify(Items.TRIDENT, (builder, lookup, target) -> {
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
            builder.set(DataComponents.DAMAGE_TYPE, lookup.getOrThrow(DamageTypes.SPEAR));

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
        });
        tridentspear.LOGGER.debug("[trident] spear components applied to trident");

        // 설정 파일에 돌격 항목이 있는 다른 아이템(다른 모드의 창 포함)에도 적용한다
        for (Map.Entry<Item, TuningConfig.ItemTuning> entry : TuningConfig.all().entrySet()) {
            Item item = entry.getKey();
            if (item == Items.TRIDENT || !entry.getValue().hasChargeSettings()) {
                continue;
            }
            event.modify(item, (builder, lookup, target) -> {
                KineticWeapon base = builder.get(DataComponents.KINETIC_WEAPON);
                if (base == null) {
                    tridentspear.LOGGER.warn("[config] {} has no kinetic weapon component; charge settings ignored",
                            BuiltInRegistries.ITEM.getKey(item));
                    return;
                }
                builder.set(DataComponents.KINETIC_WEAPON, TuningConfig.applyCharge(item, base));
            });
        }
    }
}