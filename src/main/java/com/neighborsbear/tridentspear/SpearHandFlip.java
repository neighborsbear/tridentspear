package com.neighborsbear.tridentspear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

// 던지기 차징 중인 손의 아이템만 돌린다 (3인칭)
public class SpearHandFlip {
    // 창이 반대로 보이는 것을 바로잡는 회전 (팔의 길이 방향 축, 도 단위)
    private static final float FLIP_DEGREES = 180.0F;

    // 바닐라가 손에 든 아이템을 그리기 직전에 불린다
    public static void apply(ArmedEntityRenderState renderState, HumanoidArm arm, PoseStack poseStack) {
        if (!(renderState instanceof AvatarRenderState avatar)) {
            return;
        }
        ThrowPoseState.Entry entry = ThrowPoseState.get(avatar.id);
        if (entry == null) {
            return;
        }
        // 이 팔이 던지기 차징 중인 손의 팔인지 확인한다
        InteractionHand hand = arm == avatar.mainArm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (entry.hand() != hand) {
            return;
        }
        poseStack.mulPose(Axis.ZP.rotationDegrees(FLIP_DEGREES));
    }
}