package com.neighborsbear.tridentspear;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

// 클라이언트에서만 로드된다
@EventBusSubscriber(modid = tridentspear.MODID, value = Dist.CLIENT)
public class ModClientExtensions {

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        SpearThrowClientExtensions extensions = new SpearThrowClientExtensions();
        int count = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            // 지금은 바닐라 창(돌격 컴포넌트가 있는 아이템)만 등록한다. 다른 모드 창은 호환 단계에서 다룬다
            boolean vanilla = "minecraft".equals(BuiltInRegistries.ITEM.getKey(item).getNamespace());
            if (vanilla && (item == Items.TRIDENT || item.getDefaultInstance().has(DataComponents.KINETIC_WEAPON))) {
                event.registerItem(extensions, item);
                count++;
            }
        }
        tridentspear.LOGGER.info("[pose] registered throw pose for {} items", count);
    }
}