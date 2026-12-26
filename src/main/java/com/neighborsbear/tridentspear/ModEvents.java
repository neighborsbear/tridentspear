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
        // 플레이어만 해당한다. 드라운드 같은 몹의 삼지창은 바닐라 그대로 둔다
        if (event.getEntity() instanceof Player
                && stack.getItem() instanceof TridentItem && stack.has(DataComponents.KINETIC_WEAPON)) {
            // 취소하면 아이템에 "사용을 멈췄다"는 알림이 가지 않아서, 바닐라 던지기와 급류가 실행되지 않는다
            event.setCanceled(true);
        }
    }

    // 바닐라 삼지창의 use()는 "급류가 있는데 물 밖" 또는 "다음 사용에 부서질 내구도(마지막 1칸)"일 때
    // 우클릭 자체를 거부한다. 지금은 돌격이 있으니, 그런 경우에도 우클릭 차징(돌격)은 되게 한다.
    // 던지기는 따로 막는다 (클라이언트와 서버가 같은 규칙으로 거부한다)
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        if (!(stack.getItem() instanceof TridentItem) || !stack.has(DataComponents.KINETIC_WEAPON)) {
            return;
        }
        boolean riptideOutOfWater = SpearRiptide.strength(player, stack) > 0.0F && !player.isInWaterOrRain();
        boolean lastDurability = stack.nextDamageWillBreak();
        // 바닐라가 거부할 상황만 가로챈다. 그 외에는 바닐라 동작 그대로다
        if (riptideOutOfWater || lastDurability) {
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
        // 몹의 삼지창은 돌격하지 않으므로 소리도 내지 않는다
        if (!(entity instanceof Player) || kinetic == null || !(stack.getItem() instanceof TridentItem)) {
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