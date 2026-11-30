package com.neighborsbear.tridentspear;

import java.util.function.Supplier;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(tridentspear.MODID);

    // 던져진 창 (투사체라서 MISC, 크기는 삼지창과 비슷하게)
    public static final Supplier<EntityType<ThrownSpear>> THROWN_SPEAR = ENTITY_TYPES.registerEntityType(
            "thrown_spear",
            ThrownSpear::new,
            MobCategory.MISC,
            builder -> builder.sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));
}