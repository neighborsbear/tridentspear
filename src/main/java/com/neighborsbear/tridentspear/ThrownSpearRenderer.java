package com.neighborsbear.tridentspear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemUseAnimation;

// 던져진 창을 "손에 든 모델"로, 날아가는 방향에 맞춰 그린다
public class ThrownSpearRenderer extends EntityRenderer<ThrownSpear, ThrownSpearRenderState> {

    // 보정값: 회전X 회전Y 회전Z 이동X 이동Y 이동Z (회전은 도, 이동은 블록)
    // 손에 든 모델의 기울기를 날아가는 방향에 맞추고, 박히는 깊이를 삼지창과 비슷하게 맞춘다
    private static final float[] SPEAR_VALUES = {180.0F, 90.0F, 0.0F, 0.0F, -0.75F, 0.0F};
    // 삼지창 계열은 손 모델의 방향이 달라서 값이 다르다
    private static final float[] TRIDENT_VALUES = {180.0F, -60.0F, 0.0F, 0.0F, -0.5F, 0.0F};

    private final ItemModelResolver itemModelResolver;

    public ThrownSpearRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public ThrownSpearRenderState createRenderState() {
        return new ThrownSpearRenderState();
    }

    @Override
    public void extractRenderState(ThrownSpear entity, ThrownSpearRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yRot = entity.getYRot(partialTick);
        state.xRot = entity.getXRot(partialTick);
        state.isTrident = entity.getItem().getUseAnimation() == ItemUseAnimation.TRIDENT;
        // 아이콘 모델(GROUND) 대신 손에 드는 모델을 고른다. 전용 모델이 없는 아이템은 자동 입체 모델이 된다
        this.itemModelResolver.updateForNonLiving(
                state.item, entity.getItem(), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entity);
    }

    @Override
    public void submit(ThrownSpearRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        float[] v = state.isTrident ? TRIDENT_VALUES : SPEAR_VALUES;

        poseStack.pushPose();
        // 날아가는 방향으로 눕힌다 (삼지창 렌더러와 같은 기본 회전)
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yRot - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(state.xRot + 90.0F));
        // 손에 든 모델의 자세를 보정한다
        poseStack.mulPose(Axis.XP.rotationDegrees(v[0]));
        poseStack.mulPose(Axis.YP.rotationDegrees(v[1]));
        poseStack.mulPose(Axis.ZP.rotationDegrees(v[2]));
        poseStack.translate(v[3], v[4], v[5]);

        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();

        super.submit(state, poseStack, collector, camera);
    }
}