package com.neighborsbear.tridentspear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

// 던지기 차징 중에는 삼지창 던지기 자세를, 삼지창 돌격 중에는 창 자세를 보여준다
public class SpearThrowClientExtensions implements IClientItemExtensions {

    // 3인칭 팔 자세
    @Override
    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        // 던지기 차징 중인 손의 팔은 삼지창을 던질 때처럼 머리 위로 든다
        ThrowPoseState.Entry entry = ThrowPoseState.get(entity.getId());
        if (entry != null && entry.hand() == hand) {
            return HumanoidModel.ArmPose.THROW_TRIDENT;
        }
        // 삼지창 계열(사용 모션이 삼지창)로 우클릭 차징(돌격) 중이면 창 자세를 쓴다.
        // 바닐라는 삼지창을 이 경우에도 삼지창 자세로 처리해서 여기서 바꿔준다.
        // 삼지창이 아닌 창은 바닐라나 그 모드가 원래 정하는 자세를 존중해서 null을 돌려준다
        if (stack.getUseAnimation() == ItemUseAnimation.TRIDENT
                && entity.getUsedItemHand() == hand
                && entity.getUseItemRemainingTicks() > 0) {
            return HumanoidModel.ArmPose.SPEAR;
        }
        // null이면 바닐라가 평소처럼 정한다
        return null;
    }

    // 1인칭 손 변환
    // 26.3부터 두 번째 인자가 LocalPlayer가 아니라 PlayerRenderState로 바뀌었다.
    // 렌더 상태는 항상 메인 클라이언트 플레이어의 것이므로, 기존 로직을 그대로 쓰려고 LocalPlayer를 직접 가져온다
    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, PlayerRenderState playerRenderState, HumanoidArm arm,
                                           ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;

        // 던지기 차징 중: 삼지창 차징 때와 같은 모양으로 손을 움직인다
        ThrowPoseState.Entry entry = ThrowPoseState.get(player.getId());
        if (entry != null && entry.hand() == hand) {
            // 손의 기본 위치 (아이템을 꺼내는 동작 포함)
            poseStack.translate(side * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);

            // 삼지창 차징 자세
            poseStack.translate(side * -0.5F, 0.7F, 0.1F);
            poseStack.rotateDegrees(Axis.XP, -55.0F);
            poseStack.rotateDegrees(Axis.YP, side * 35.3F);
            poseStack.rotateDegrees(Axis.ZP, side * -9.785F);

            float time = entry.chargeTicks() + partialTick;
            float progress = Math.min(time / 10.0F, 1.0F);
            if (progress > 0.1F) {
                float shake = (float) Math.sin((time - 0.1F) * 1.3F) * (progress - 0.1F);
                poseStack.translate(0.0F, shake * 0.004F, 0.0F);
            }
            poseStack.translate(0.0F, 0.0F, progress * 0.2F);
            poseStack.scale(1.0F, 1.0F, 1.0F + progress * 0.2F);
            poseStack.rotateDegrees(Axis.YN, side * 45.0F);

            // true: 바닐라 변환은 건너뛴다 (아이템 그리기는 바닐라가 이어서 한다)
            return true;
        }

        // 삼지창으로 우클릭 차징(돌격) 중: 창의 1인칭 돌격 모션을 쓴다
        if (itemInHand.getUseAnimation() == ItemUseAnimation.TRIDENT
                && player.isUsingItem()
                && player.getUseItemRemainingTicks() > 0
                && player.getUsedItemHand() == hand) {
            poseStack.translate(side * 0.56F, -0.52F, -0.72F);
            float useTime = itemInHand.getUseDuration(player)
                    - (player.getUseItemRemainingTicks() - partialTick + 1.0F);
            SpearAnimations.firstPersonUse(
                    player.getTicksSinceLastKineticHitFeedback(partialTick), poseStack, useTime, arm, itemInHand);
            return true;
        }

        return false;
    }
}