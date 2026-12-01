package com.neighborsbear.tridentspear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;

// 손에 든 아이템의 방향을 맞춘다 (3인칭)
public class SpearHandFlip {
    // 창이 던지기 자세(팔을 머리 위로 든 자세)에서 반대로 보이는 것을 바로잡는 회전 (팔의 길이 방향 축, 도 단위)
    private static final float SPEAR_THROW_FLIP_DEGREES = 180.0F;
    // 삼지창이 돌격 자세(창 자세)에서 반대로 보이는 것을 바로잡는 회전 (팔의 길이 방향 축, 도 단위)
    private static final float TRIDENT_CHARGE_FLIP_DEGREES = 180.0F;

    // 바닐라가 손에 든 아이템을 그리기 직전에 불린다
    public static void apply(ArmedEntityRenderState renderState, HumanoidArm arm, PoseStack poseStack,
                             ItemStack item) {
        if (!(renderState instanceof AvatarRenderState avatar)) {
            return;
        }
        InteractionHand hand = arm == avatar.mainArm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        boolean isTrident = item.getUseAnimation() == ItemUseAnimation.TRIDENT;

        // 던지기 차징 중인 손
        ThrowPoseState.Entry entry = ThrowPoseState.get(avatar.id);
        if (entry != null && entry.hand() == hand) {
            // 삼지창 계열은 손 모델이 이미 팔을 든 자세에 맞춰져 있어서 돌리지 않는다
            if (!isTrident) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(SPEAR_THROW_FLIP_DEGREES));
            }
            return;
        }

        // 삼지창으로 우클릭 차징(돌격) 중: 자세가 창 자세로 바뀌어서, 삼지창을 뒤집어 방향을 맞춘다
        if (isTrident && avatar.isUsingItem && avatar.useItemHand == hand) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(TRIDENT_CHARGE_FLIP_DEGREES));
        }
    }
}