package com.neighborsbear.tridentspear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;

// 몹의 삼지창은 던지는 무기다. 바닐라는 돌격 컴포넌트가 있으면 누가 쓰든 돌격 판정을 해서,
// 삼지창을 조준하는 드라운드에게 닿기만 해도 돌격 피해를 입는다. 몹이 삼지창을 쓸 때는 막는다
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "onUseTick", at = @At("HEAD"), cancellable = true)
    private void tridentspear$noMobTridentCharge(Level level, LivingEntity user, int remainingTicks, CallbackInfo ci) {
        if (!(user instanceof Player) && ((ItemStack) (Object) this).getItem() instanceof TridentItem) {
            ci.cancel();
        }
    }
}
