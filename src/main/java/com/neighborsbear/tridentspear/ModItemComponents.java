package com.neighborsbear.tridentspear;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

// 바닐라 삼지창에 창의 기능(찌르기, 돌격)을 입히고, 설정 파일의 돌격 항목을 아이템 기본값에 적용한다.
// NeoForge 26.1.0/26.1.1은 옛 방식(Consumer)만, 26.1.2 이후 빌드는 새 방식(Initializer)도 있어서
// 실행할 때 어느 쪽인지 확인해서 맞는 클래스를 부른다.
// 새 방식의 클래스(Initializer)를 이 클래스에서 직접 쓰면 옛 버전에서 크래시가 나므로 일부러 다른 클래스로 나눴다.
@EventBusSubscriber(modid = tridentspear.MODID)
public class ModItemComponents {

    private static final boolean HAS_INITIALIZER = hasInitializerApi();

    // 다른 모드가 기본 컴포넌트를 먼저 바꿔 둔 뒤의 값을 보도록 우선순위를 가장 낮게 둔다
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void modifyDefaults(ModifyDefaultComponentsEvent event) {
        if (HAS_INITIALIZER) {
            tridentspear.LOGGER.debug("[trident] using Initializer API");
            ModItemComponentsModern.register(event);
        } else {
            tridentspear.LOGGER.info("[trident] this NeoForge has no Initializer API; using the older API (trident damage type is not applied)");
            ModItemComponentsLegacy.register(event);
        }
    }

    private static boolean hasInitializerApi() {
        try {
            Class.forName("net.neoforged.neoforge.event.ModifyDefaultComponentsEvent$Initializer",
                    false, ModItemComponents.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}