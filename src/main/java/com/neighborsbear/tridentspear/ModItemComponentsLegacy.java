package com.neighborsbear.tridentspear;

import java.util.Map;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

// 옛 방식(Consumer)만 있는 NeoForge(26.1.0, 26.1.1)용.
// 이 방식에서는 피해 종류(DAMAGE_TYPE)를 만들 정보가 전달되지 않아서 삼지창에는 넣지 않는다.
final class ModItemComponentsLegacy {

    private ModItemComponentsLegacy() {
    }

    @SuppressWarnings("removal")
    static void register(ModifyDefaultComponentsEvent event) {
        event.modify(Items.TRIDENT, builder -> SpearComponents.applyTrident(builder));
        tridentspear.LOGGER.debug("[trident] spear components applied to trident (legacy)");

        for (Map.Entry<Item, TuningConfig.ItemTuning> entry : TuningConfig.all().entrySet()) {
            Item item = entry.getKey();
            if (item == Items.TRIDENT || !entry.getValue().hasChargeSettings()) {
                continue;
            }
            event.modify(item, builder -> SpearComponents.applyConfig(item, builder));
        }
    }
}