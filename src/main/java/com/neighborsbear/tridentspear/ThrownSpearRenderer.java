package com.neighborsbear.tridentspear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

// 던져진 창을 "손에 든 모델"로, 날아가는 방향에 맞춰 그린다
public class ThrownSpearRenderer extends EntityRenderer<ThrownSpear, ThrownSpearRenderState> {

    // ---- 보정값 (처음에는 모두 0, 시험하면서 조정한다) ----
    // 손에 든 모델의 기울기를 날아가는 방향에 맞추는 회전 (도 단위)
    private static final float MODEL_ROT_X = 180.0F;
    private static final float MODEL_ROT_Y = 0.0F;
    private static final float MODEL_ROT_Z = 0.0F;
    // 회전한 뒤 모델을 밀어주는 거리 (블록 단위). 창끝이 벽에 닿는 위치를 맞추는 용도
    private static final float MODEL_OFFSET_X = 0.0F;
    private static final float MODEL_OFFSET_Y = 0.0F;
    private static final float MODEL_OFFSET_Z = 0.0F;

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
        // 아이콘 모델(GROUND) 대신 손에 드는 모델을 고른다. 전용 모델이 없는 아이템은 자동 입체 모델이 된다
        this.itemModelResolver.updateForNonLiving(
                state.item, entity.getItem(), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entity);
    }

    @Override
    public void submit(ThrownSpearRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        poseStack.pushPose();
        // 날아가는 방향으로 눕힌다 (삼지창 렌더러와 같은 기본 회전)
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yRot - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(state.xRot + 90.0F));
        // 손에 든 모델의 자세를 보정한다
        poseStack.mulPose(Axis.XP.rotationDegrees(MODEL_ROT_X));
        poseStack.mulPose(Axis.YP.rotationDegrees(MODEL_ROT_Y));
        poseStack.mulPose(Axis.ZP.rotationDegrees(MODEL_ROT_Z));
        poseStack.translate(MODEL_OFFSET_X, MODEL_OFFSET_Y, MODEL_OFFSET_Z);

        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();

        super.submit(state, poseStack, collector, camera);
    }
}