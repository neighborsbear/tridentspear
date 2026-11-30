package com.neighborsbear.tridentspear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

// 던지기 차징 중에 삼지창 던지기 자세를 보여준다
public class SpearThrowClientExtensions implements IClientItemExtensions {

    // 3인칭: 던지기 차징 중인 손의 팔을 삼지창을 던질 때처럼 머리 위로 든다
    @Override
    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        ThrowPoseState.Entry entry = ThrowPoseState.get(entity.getId());
        if (entry != null && entry.hand() == hand) {
            return HumanoidModel.ArmPose.THROW_TRIDENT;
        }
        // null이면 바닐라가 평소처럼 정한다
        return null;
    }

    // 1인칭: 던지기 차징 중인 손을 삼지창 차징 때와 같은 모양으로 움직인다
    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm,
                                           ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
        ThrowPoseState.Entry entry = ThrowPoseState.get(player.getId());
        if (entry == null) {
            return false;
        }
        // 이 팔이 던지기 차징 중인 손의 팔인지 확인한다
        InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (entry.hand() != hand) {
            return false;
        }

        int side = arm == HumanoidArm.RIGHT ? 1 : -1;

        // 손의 기본 위치 (아이템을 꺼내는 동작 포함)
        poseStack.translate(side * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);

        // 삼지창 차징 자세
        poseStack.translate(side * -0.5F, 0.7F, 0.1F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-55.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * 35.3F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * -9.785F));

        float time = entry.chargeTicks() + partialTick;
        float progress = Math.min(time / 10.0F, 1.0F);
        if (progress > 0.1F) {
            float shake = (float) Math.sin((time - 0.1F) * 1.3F) * (progress - 0.1F);
            poseStack.translate(0.0F, shake * 0.004F, 0.0F);
        }
        poseStack.translate(0.0F, 0.0F, progress * 0.2F);
        poseStack.scale(1.0F, 1.0F, 1.0F + progress * 0.2F);
        poseStack.mulPose(Axis.YN.rotationDegrees(side * 45.0F));

        // true: 바닐라 변환은 건너뛴다 (아이템 그리기는 바닐라가 이어서 한다)
        return true;
    }
}