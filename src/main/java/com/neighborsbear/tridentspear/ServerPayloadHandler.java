package com.neighborsbear.tridentspear;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ServerPayloadHandler {
    // 클라이언트가 보낸 값을 그대로 믿지 않고, 서버도 최소 차징 틱을 다시 확인한다
    private static final int MIN_THROW_CHARGE_TICKS = 10;

    // 서버의 메인 스레드에서 실행된다
    public static void handleThrowRequest(final ThrowRequestPayload payload, final IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        InteractionHand hand = payload.offHand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack stack = player.getItemInHand(hand);

        tridentspear.LOGGER.info("[server] throw request player={} hand={} chargeTicks={} item={}",
                player.getName().getString(),
                hand,
                payload.chargeTicks(),
                BuiltInRegistries.ITEM.getKey(stack.getItem()));

        // 던질 수 있는 아이템인지 서버가 다시 확인한다 (지금은 창의 돌격 컴포넌트가 있는 아이템)
        if (stack.isEmpty() || !stack.has(DataComponents.KINETIC_WEAPON)) {
            tridentspear.LOGGER.info("[server] throw rejected: not a throwable item");
            return;
        }
        if (payload.chargeTicks() < MIN_THROW_CHARGE_TICKS) {
            tridentspear.LOGGER.info("[server] throw rejected: charge too short");
            return;
        }

        boolean creative = player.getAbilities().instabuild;

        // 내구도가 마지막 1칸이면 던질 수 없다 (바닐라 삼지창과 같은 규칙, 크리에이티브는 제외)
        if (!creative && stack.nextDamageWillBreak()) {
            tridentspear.LOGGER.info("[server] throw rejected: last durability point");
            return;
        }

        // 급류: 던지는 대신 돌진한다. 물이나 비 속에서만 쓸 수 있다
        if (SpearRiptide.strength(player, stack) > 0.0F) {
            if (!player.isInWaterOrRain()) {
                tridentspear.LOGGER.info("[server] riptide rejected: not in water or rain");
                return;
            }
            stack.hurtWithoutBreaking(1, player);
            SpearRiptide.launch(player, stack);
            level.playSound(null, player, ThrowSounds.forStack(stack), SoundSource.PLAYERS, 1.0F, 1.0F);
            player.stopUsingItem();
            tridentspear.LOGGER.info("[server] riptide item={}", BuiltInRegistries.ITEM.getKey(stack.getItem()));
            return;
        }

        // 던질 창 1개의 복사본을 만들고, 던질 때 내구도를 1 깎는다
        ItemStack thrownStack = stack.copyWithCount(1);
        thrownStack.hurtWithoutBreaking(1, player);

        ThrownSpear thrown = new ThrownSpear(level, player, thrownStack);
        thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.5F, 1.0F);

        if (creative) {
            // 크리에이티브: 손에 창이 그대로 남으므로, 던진 창은 크리에이티브만 주울 수 있게 한다
            thrown.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        } else {
            // 서바이벌: 손에서 창 1개가 사라진다 (다른 모드가 창을 겹칠 수 있게 했으면 나머지는 남는다)
            stack.shrink(1);
            if (stack.isEmpty()) {
                player.setItemInHand(hand, ItemStack.EMPTY);
            }
        }

        level.addFreshEntity(thrown);

        // 던지는 소리: 인챈트가 지정한 소리가 있으면 그것, 없으면 바닐라 삼지창 소리
        thrown.playSound(ThrowSounds.forStack(thrownStack), 1.0F, 1.0F);

        // 진행 중이던 우클릭 차징(돌격)은 끝낸다
        player.stopUsingItem();

        tridentspear.LOGGER.info("[server] threw item={} durability={}/{}",
                BuiltInRegistries.ITEM.getKey(thrownStack.getItem()),
                thrownStack.getMaxDamage() - thrownStack.getDamageValue(),
                thrownStack.getMaxDamage());
    }
}