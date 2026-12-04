package com.neighborsbear.tridentspear;

import java.util.Optional;

import net.minecraft.core.component.DataComponents;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

@EventBusSubscriber(modid = tridentspear.MODID)
public class ModItemComponents {

    @SubscribeEvent
    public static void modifyDefaults(ModifyDefaultComponentsEvent event) {

        // (a) 삼지창에 창 컴포넌트 부여.
        //     다른 아이템의 components()는 절대 읽지 않는다 (아직 bind 전이라 크래시).
        event.modify(Items.TRIDENT, (builder, lookup, target) -> {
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

            KineticWeapon base = new KineticWeapon(
                    10,
                    (int) (0.5F * 20),
                    KineticWeapon.Condition.ofAttackerSpeed(60, 10.0F),
                    KineticWeapon.Condition.ofAttackerSpeed(130, 5.1F),
                    KineticWeapon.Condition.ofRelativeSpeed(200, 4.6F),
                    0.38F,
                    1.2F,
                    Optional.of(SoundEvents.SPEAR_USE),
                    Optional.of(SoundEvents.SPEAR_HIT));
            builder.set(DataComponents.KINETIC_WEAPON, TuningConfig.applyCharge(Items.TRIDENT, base));
        });

        // (b) 설정 파일에 있는 다른 아이템: 그 아이템 "자기 builder"의 값만 읽어서 수정
        for (Item item : TuningConfig.all().keySet()) {
            if (item == Items.TRIDENT) continue;
            event.modify(item, (builder, lookup, target) -> {
                KineticWeapon current = builder.get(DataComponents.KINETIC_WEAPON);
                if (current == null) return;
                builder.set(DataComponents.KINETIC_WEAPON, TuningConfig.applyCharge(item, current));
            });
        }
    }
}