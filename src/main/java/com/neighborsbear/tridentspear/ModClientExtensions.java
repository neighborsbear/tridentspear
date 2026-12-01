package com.neighborsbear.tridentspear;

import java.util.Set;
import java.util.TreeSet;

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
        Set<String> namespaces = new TreeSet<>();
        for (Item item : BuiltInRegistries.ITEM) {
            // 창의 돌격 컴포넌트가 있는 아이템이면 어느 모드의 것이든 등록한다.
            // 바닐라 삼지창은 이 모드가 컴포넌트를 붙여주는 아이템이라 따로 포함한다
            if (item == Items.TRIDENT || item.getDefaultInstance().has(DataComponents.KINETIC_WEAPON)) {
                event.registerItem(extensions, item);
                namespaces.add(BuiltInRegistries.ITEM.getKey(item).getNamespace());
                count++;
            }
        }
        tridentspear.LOGGER.debug("[pose] registered throw pose for {} items from {}", count, namespaces);
    }
}