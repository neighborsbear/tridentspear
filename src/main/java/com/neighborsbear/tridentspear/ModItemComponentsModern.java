package com.neighborsbear.tridentspear;

import java.util.Map;

import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

// 새 방식(Initializer)이 있는 NeoForge(26.1.2 이후 빌드)용. 이 클래스는 새 방식이 있을 때만 불러야 한다.
final class ModItemComponentsModern {

    private ModItemComponentsModern() {
    }

    static void register(ModifyDefaultComponentsEvent event) {
        event.modify(Items.TRIDENT, (builder, lookup, target) -> {
            SpearComponents.applyTrident(builder);
            builder.set(DataComponents.DAMAGE_TYPE, lookup.getOrThrow(DamageTypes.SPEAR));
        });
        tridentspear.LOGGER.debug("[trident] spear components applied to trident");

        for (Map.Entry<Item, TuningConfig.ItemTuning> entry : TuningConfig.all().entrySet()) {
            Item item = entry.getKey();
            if (item == Items.TRIDENT || !entry.getValue().hasChargeSettings()) {
                continue;
            }
            event.modify(item, (builder, lookup, target) -> SpearComponents.applyConfig(item, builder));
        }
    }
}