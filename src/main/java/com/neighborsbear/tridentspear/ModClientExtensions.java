package com.neighborsbear.tridentspear;

import java.util.Set;
import java.util.TreeSet;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

// 클라이언트에서만 로드된다
@EventBusSubscriber(modid = tridentspear.MODID, value = Dist.CLIENT)
public class ModClientExtensions {

    // 26.1부터는 이 시점에 아이템의 기본 컴포넌트를 읽을 수 없어서(ItemStack을 만들 수 없다),
    // 컴포넌트 대신 아이템 id의 이름으로 창과 삼지창을 고른다.
    // 우선순위를 가장 낮게 두어 다른 모드의 등록이 모두 끝난 뒤에 실행하고,
    // 이미 다른 모드가 확장을 등록한 아이템은 건너뛴다 (같은 아이템에 두 번 등록하면 게임이 멈춘다)
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        SpearThrowClientExtensions extensions = new SpearThrowClientExtensions();
        int count = 0;
        Set<String> namespaces = new TreeSet<>();
        Set<String> skipped = new TreeSet<>();
        for (Item item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (!looksLikeSpearOrTrident(item, id)) {
                continue;
            }
            if (event.isItemRegistered(item)) {
                skipped.add(id.toString());
                continue;
            }
            event.registerItem(extensions, item);
            namespaces.add(id.getNamespace());
            count++;
        }
        tridentspear.LOGGER.debug("[pose] registered throw pose for {} items from {}", count, namespaces);
        if (!skipped.isEmpty()) {
            tridentspear.LOGGER.info("[pose] skipped items that already have client extensions from other mods: {}", skipped);
        }
    }

    private static boolean looksLikeSpearOrTrident(Item item, Identifier id) {
        if (item == Items.TRIDENT) {
            return true;
        }
        String path = id.getPath();
        return path.contains("spear") || path.contains("trident");
    }
}