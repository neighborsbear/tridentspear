package com.neighborsbear.tridentspear;

import java.util.Map;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

// 바닐라 삼지창에 창의 기능(찌르기, 돌격)을 입히고, 설정 파일의 돌격 항목을 아이템 기본값에 적용한다.
@EventBusSubscriber(modid = tridentspear.MODID)
public class ModItemComponents {

    // 다른 모드가 기본 컴포넌트를 먼저 바꿔 둔 뒤의 값을 보도록 우선순위를 가장 낮게 둔다
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void modifyDefaults(ModifyDefaultComponentsEvent event) {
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