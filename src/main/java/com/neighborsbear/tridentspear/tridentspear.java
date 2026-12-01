package com.neighborsbear.tridentspear;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

// 창과 삼지창을 합치는 모드의 메인 클래스. 값은 neoforge.mods.toml의 모드 id와 같아야 한다
@Mod(tridentspear.MODID)
public class tridentspear {
    public static final String MODID = "tridentspear";
    public static final Logger LOGGER = LogUtils.getLogger();

    public tridentspear(IEventBus modEventBus) {
        // 던져진 창 엔티티를 등록한다
        ModEntities.ENTITY_TYPES.register(modEventBus);
    }
}