package com.neighborsbear.tridentspear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.neighborsbear.tridentspear.SpearThrowClientExtensions;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

// NeoForge 26.1.0.x 빌드는 창/삼지창 같은 일반 아이템에 1인칭 손 변환 훅(applyForgeHandTransform)을 부르지 않는다.
// 그래서 우리 확장이 붙은 아이템에 한해 같은 순서(변환 -> 아이템 그리기)로 직접 처리한다.
// 훅이 있는 빌드(26.1.1, 26.1.2)에서도 결과가 같아서 버전을 가르지 않는다.
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @Shadow
    public abstract void renderItem(LivingEntity mob, ItemStack itemStack, ItemDisplayContext type,
                                    PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords);

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void tridentspear$handTransform(AbstractClientPlayer player, float frameInterp, float xRot,
                                            InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight,
                                            PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                                            CallbackInfo ci) {
        if (player.isScoping() || itemStack.isEmpty()) {
            return;
        }
        if (itemStack.getItem() instanceof MapItem || itemStack.getItem() instanceof CrossbowItem) {
            return;
        }
        IClientItemExtensions extensions = IClientItemExtensions.of(itemStack);
        if (!(extensions instanceof SpearThrowClientExtensions)) {
            return;
        }
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        if (localPlayer == null) {
            return;
        }

        boolean isMainHand = hand == InteractionHand.MAIN_HAND;
        HumanoidArm arm = isMainHand ? player.getMainArm() : player.getMainArm().getOpposite();

        poseStack.pushPose();
        boolean handled = extensions.applyForgeHandTransform(
                poseStack, localPlayer, arm, itemStack, frameInterp, inverseArmHeight, attack);
        if (handled) {
            this.renderItem(player, itemStack,
                    arm == HumanoidArm.RIGHT ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                    poseStack, submitNodeCollector, lightCoords);
            poseStack.popPose();
            ci.cancel();
        } else {
            poseStack.popPose();
        }
    }
}