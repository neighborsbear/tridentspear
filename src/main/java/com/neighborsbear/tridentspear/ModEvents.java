package com.neighborsbear.tridentspear;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.KineticWeapon;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = tridentspear.MODID)
public class ModEvents {

    // 삼지창의 우클릭을 뗄 때 일어나는 바닐라 던지기를 막는다 (던지기는 우클릭 중 좌클릭 차징으로 한다)
    @SubscribeEvent
    public static void onUseItemStop(LivingEntityUseItemEvent.Stop event) {
        ItemStack stack = event.getItem();
        if (stack.getItem() instanceof TridentItem && stack.has(DataComponents.KINETIC_WEAPON)) {
            // 취소하면 아이템에 "사용을 멈췄다"는 알림이 가지 않아서, 바닐라 던지기와 급류가 실행되지 않는다
            event.setCanceled(true);
        }
    }

    // 급류가 붙은 삼지창도 물 밖에서 우클릭 차징(돌격)이 되게 한다.
    // 바닐라 삼지창은 "급류가 있는데 물 밖이면 우클릭 자체를 거부"하지만, 지금은 돌격이 있으니 그러면 안 된다.
    // 던지기는 별도로 막는다 (물이나 비 속에서만 급류 모션으로 나간다)
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        if (!(stack.getItem() instanceof TridentItem) || !stack.has(DataComponents.KINETIC_WEAPON)) {
            return;
        }
        // 바닐라가 거부할 상황만 가로챈다: 급류가 있고, 물 밖이고, 내구도가 남아 있을 때
        if (SpearRiptide.strength(player, stack) > 0.0F
                && !player.isInWaterOrRain()
                && !stack.nextDamageWillBreak()) {
            // 바닐라 use()가 하는 일과 같다: 사용을 시작한다 (클라이언트와 서버 양쪽에서 실행된다)
            player.startUsingItem(event.getHand());
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
        }
    }

    // 삼지창으로 우클릭 차징(돌격)을 시작할 때 창의 돌격 사운드를 낸다
    @SubscribeEvent
    public static void onUseItemStart(LivingEntityUseItemEvent.Start event) {
        LivingEntity entity = event.getEntity();
        ItemStack stack = event.getItem();
        KineticWeapon kinetic = stack.get(DataComponents.KINETIC_WEAPON);
        // 바닐라 창은 Item.use가 돌격 사운드를 내지만, 삼지창은 자체 use가 그걸 하지 않아서 여기서 낸다
        if (kinetic == null || !(stack.getItem() instanceof TridentItem)) {
            return;
        }

        // 소리는 클라이언트와 서버 양쪽에서 낸다.
        // 서버는 본인을 뺀 다른 사람에게 보내고, 본인은 자기 클라이언트에서 직접 듣는다 (바닐라 창과 같은 방식)
        if (kinetic.sound().isPresent()) {
            // 아이템에 들어 있는 돌격 사운드를 그대로 쓴다
            kinetic.makeSound(entity);
        } else {
            // 지정된 사운드가 없으면 바닐라 창의 돌격 사운드를 쓴다
            entity.level().playSound(entity, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.SPEAR_USE.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }
}