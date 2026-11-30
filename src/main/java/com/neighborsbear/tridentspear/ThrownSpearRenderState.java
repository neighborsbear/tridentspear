package com.neighborsbear.tridentspear;

import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;

// 렌더러에 넘길 정보: 아이템 모델(부모가 가지고 있음) + 날아가는 방향
public class ThrownSpearRenderState extends ThrownItemRenderState {
    public float xRot;
    public float yRot;
}