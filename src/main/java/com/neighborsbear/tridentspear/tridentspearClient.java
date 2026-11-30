package com.neighborsbear.tridentspear;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = tridentspear.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = tridentspear.MODID, value = Dist.CLIENT)
public class tridentspearClient {
    // 던지기 차징이 이 틱(20틱 = 1초) 이상이어야 "충분히 차징한 것"으로 본다 (바닐라 삼지창 기준값)
    private static final int MIN_THROW_CHARGE_TICKS = 10;

    // 던지기 차징이 확정된 상태인지
    private static boolean throwCharging = false;
    // 확정된 뒤 좌클릭을 누르고 있던 틱 수
    private static int throwChargeTicks = 0;
    // 지난 틱에 좌클릭이 눌려 있었는지 ("새로 눌렀는가"를 알아내려고 기억해 둔다)
    private static boolean prevAttackDown = false;
    // 확정 시점에 들고 있던 아이템과 손 (도중에 바뀌면 취소하려고 기억해 둔다)
    private static Item latchedItem = null;
    private static InteractionHand latchedHand = null;
    // 던지기 차징을 시작한 플레이어(나)의 엔티티 번호. 자세 표시를 지울 때 쓴다
    private static int latchedEntityId = -1;

    public tridentspearClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        tridentspear.LOGGER.info("HELLO FROM CLIENT SETUP");
        tridentspear.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    // 매 클라이언트 틱(1초에 20번)마다 실행된다
    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        // 월드에 들어가 있지 않거나 화면(메뉴, 인벤토리)이 열려 있으면 취소한다
        if (player == null || mc.screen != null) {
            cancelThrow("player/screen");
            prevAttackDown = false;
            return;
        }

        boolean attackDown = mc.options.keyAttack.isDown(); // 좌클릭 키가 눌려 있는가
        boolean attackPressed = attackDown && !prevAttackDown; // 이번 틱에 새로 눌렀는가
        prevAttackDown = attackDown;

        if (!throwCharging) {
            // 아직 확정 전: 우클릭 차징(아이템 사용) 중에 좌클릭을 새로 누르면 즉시 던지기 차징을 시작한다
            if (player.isUsingItem() && attackPressed) {
                throwCharging = true;
                throwChargeTicks = 1;
                latchedHand = player.getUsedItemHand();
                latchedItem = player.getUseItem().getItem();
                latchedEntityId = player.getId();
                ThrowPoseState.set(latchedEntityId, latchedHand, throwChargeTicks);
                tridentspear.LOGGER.info("[throw] START item={} rightUsingTicks={}",
                        BuiltInRegistries.ITEM.getKey(latchedItem),
                        player.getTicksUsingItem());
            }
            return;
        }

        // 확정된 상태: 우클릭은 상관없고 좌클릭만 본다
        ItemStack held = player.getItemInHand(latchedHand);
        if (held.getItem() != latchedItem) {
            cancelThrow("item changed");
            return;
        }

        if (attackDown) {
            throwChargeTicks++;
            ThrowPoseState.set(latchedEntityId, latchedHand, throwChargeTicks);
        } else {
            // 좌클릭을 뗀 순간 = 던지는 순간
            boolean enough = throwChargeTicks >= MIN_THROW_CHARGE_TICKS;
            tridentspear.LOGGER.info("[throw] RELEASE item={} chargeTicks={} enough={}",
                    BuiltInRegistries.ITEM.getKey(latchedItem),
                    throwChargeTicks,
                    enough);

            if (enough) {
                // 충분히 차징했을 때만 서버에 던져달라고 요청한다
                ClientPacketDistributor.sendToServer(
                        new ThrowRequestPayload(latchedHand == InteractionHand.OFF_HAND, throwChargeTicks));
            }
            resetThrow();
        }
    }

    // 이유를 로그에 남기고 상태를 초기화한다 (던지기 차징 중이었을 때만 로그를 남긴다)
    private static void cancelThrow(String reason) {
        if (throwCharging) {
            tridentspear.LOGGER.info("[throw] CANCEL reason={}", reason);
        }
        resetThrow();
    }

    private static void resetThrow() {
        // 던지기 자세 표시를 지운다
        if (latchedEntityId != -1) {
            ThrowPoseState.clear(latchedEntityId);
            latchedEntityId = -1;
        }
        throwCharging = false;
        throwChargeTicks = 0;
        latchedItem = null;
        latchedHand = null;
    }
}