package com.neighborsbear.tridentspear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.neighborsbear.tridentspear.SpearHandFlip;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin {

    // 손에 든 아이템을 그리는 submit 호출 직전에 끼어든다
    @Inject(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void tridentspear$flipThrownSpear(ArmedEntityRenderState renderState,
                                              ItemStackRenderState itemStackRenderState, ItemStack item, HumanoidArm arm, PoseStack poseStack,
                                              SubmitNodeCollector nodeCollector, int packedLight, CallbackInfo ci) {
        SpearHandFlip.apply(renderState, arm, poseStack, item);
    }
}