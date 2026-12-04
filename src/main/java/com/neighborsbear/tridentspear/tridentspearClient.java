package com.neighborsbear.tridentspear;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

// 클라이언트에서만 로드된다. 던지기 입력(우클릭 중 좌클릭 차징)을 처리한다
@Mod(value = tridentspear.MODID, dist = Dist.CLIENT)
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

    // 지금은 던질 수 없는 상태인지
    // - 급류가 있는데 물이나 비 밖일 때
    // - 서바이벌에서 내구도가 마지막 1칸일 때 (바닐라 삼지창과 같은 규칙)
    // 서버도 같은 규칙으로 거부한다. 던질 수 없으면 던지기 차징 자세도 나오지 않게 한다.
    private static boolean cannotThrow(LocalPlayer player, ItemStack stack) {
        boolean riptideOutOfWater = SpearRiptide.strength(player, stack) > 0.0F && !player.isInWaterOrRain();
        boolean lastDurability = !player.getAbilities().instabuild && stack.nextDamageWillBreak();
        return riptideOutOfWater || lastDurability;
    }

    // 던지기 차징 자세의 시작/끝을 서버에 알린다 (서버가 근처의 다른 플레이어에게 전달한다)
    private static void sendPose(boolean active, boolean offHand) {
        // 월드를 나가는 중에는 연결이 없을 수 있다
        if (Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new ThrowPosePayload(active, offHand));
        }
    }

    // 매 클라이언트 틱(1초에 20번)마다 실행된다
    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        // 월드에 들어가 있지 않으면: 기억해 둔 던지기 자세를 모두 지우고 취소한다
        if (player == null) {
            ThrowPoseState.clearAll();
            cancelThrow("no player");
            prevAttackDown = false;
            return;
        }
        // 화면(메뉴, 인벤토리)이 열려 있으면 취소한다
        if (mc.gui.screen() != null) {
            cancelThrow("screen");
            prevAttackDown = false;
            return;
        }

        // 월드에서 사라진 다른 플레이어의 자세 기록을 지운다
        ThrowPoseState.removeMissing(mc.level);

        boolean attackDown = mc.options.keyAttack.isDown(); // 좌클릭 키가 눌려 있는가
        boolean attackPressed = attackDown && !prevAttackDown; // 이번 틱에 새로 눌렀는가
        prevAttackDown = attackDown;

        if (!throwCharging) {
            // 아직 확정 전: 우클릭 차징(아이템 사용) 중에 좌클릭을 새로 누르면 즉시 던지기 차징을 시작한다
            if (player.isUsingItem() && attackPressed) {
                // 던질 수 없는 상태면 던지기 차징을 시작하지 않는다 (자세도 나오지 않게 한다. 우클릭 돌격은 그대로 된다)
                if (cannotThrow(player, player.getUseItem())) {
                    return;
                }
                throwCharging = true;
                throwChargeTicks = 1;
                latchedHand = player.getUsedItemHand();
                latchedItem = player.getUseItem().getItem();
                latchedEntityId = player.getId();
                ThrowPoseState.set(latchedEntityId, latchedHand, throwChargeTicks);
                // 다른 플레이어 화면에도 자세가 보이도록 서버에 알린다
                sendPose(true, latchedHand == InteractionHand.OFF_HAND);
                tridentspear.LOGGER.debug("[throw] START item={} rightUsingTicks={}",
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

        // 차징 도중 던질 수 없는 상태가 되면 던지기 차징을 취소한다 (자세도 같이 사라진다)
        if (cannotThrow(player, held)) {
            cancelThrow("cannot throw");
            return;
        }

        if (attackDown) {
            throwChargeTicks++;
            ThrowPoseState.set(latchedEntityId, latchedHand, throwChargeTicks);
        } else {
            // 좌클릭을 뗀 순간 = 던지는 순간
            boolean enough = throwChargeTicks >= MIN_THROW_CHARGE_TICKS;
            tridentspear.LOGGER.debug("[throw] RELEASE item={} chargeTicks={} enough={}",
                    BuiltInRegistries.ITEM.getKey(latchedItem),
                    throwChargeTicks,
                    enough);

            if (enough) {
                boolean offHand = latchedHand == InteractionHand.OFF_HAND;
                ItemStack riptideStack = player.getItemInHand(latchedHand);
                if (SpearRiptide.strength(player, riptideStack) > 0.0F) {
                    // 급류: 던지는 대신 돌진한다 (던질 수 없는 상태는 위에서 이미 걸러졌다)
                    // 내 화면에서도 바로 움직이도록 클라이언트에서도 같은 동작을 한다
                    SpearRiptide.launch(player, riptideStack);
                    ClientPacketDistributor.sendToServer(new ThrowRequestPayload(offHand, throwChargeTicks));
                } else {
                    // 충분히 차징했을 때만 서버에 던져달라고 요청한다
                    ClientPacketDistributor.sendToServer(new ThrowRequestPayload(offHand, throwChargeTicks));
                }
            }
            resetThrow();
        }
    }

    // 이유를 로그에 남기고 상태를 초기화한다 (던지기 차징 중이었을 때만 로그를 남긴다)
    private static void cancelThrow(String reason) {
        if (throwCharging) {
            tridentspear.LOGGER.debug("[throw] CANCEL reason={}", reason);
        }
        resetThrow();
    }

    private static void resetThrow() {
        // 던지기 차징 중이었다면, 끝났다고 서버에 알린다 (다른 플레이어 화면의 자세도 사라진다)
        if (throwCharging) {
            sendPose(false, false);
        }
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