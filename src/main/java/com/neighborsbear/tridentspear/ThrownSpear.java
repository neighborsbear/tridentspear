package com.neighborsbear.tridentspear;

import java.util.Collection;
import java.util.List;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

// 던져진 창. 던진 아이템 스택을 들고 있어서, 어떤 창이든 자기 모양으로 그려지고 줍으면 그대로 돌아온다
public class ThrownSpear extends AbstractArrow implements ItemSupplier {
    // 클라이언트가 창 모양을 그릴 수 있도록, 던진 아이템을 서버에서 클라이언트로 동기화한다
    private static final EntityDataAccessor<ItemStack> DATA_SPEAR_ITEM =
            SynchedEntityData.defineId(ThrownSpear.class, EntityDataSerializers.ITEM_STACK);

    // 이미 피해를 줬는지 (한 번 맞히면 더 이상 다른 대상을 맞히지 않는다)
    private boolean dealtDamage = false;

    // 월드 로드, 네트워크 생성용 생성자
    public ThrownSpear(EntityType<? extends ThrownSpear> type, Level level) {
        super(type, level);
    }

    // 플레이어가 던질 때 쓰는 생성자
    public ThrownSpear(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.THROWN_SPEAR.get(), owner, level, stack, null);
        this.entityData.set(DATA_SPEAR_ITEM, stack.copy());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPEAR_ITEM, ItemStack.EMPTY);
    }

    // ItemSupplier: 렌더러가 이 아이템 모양으로 그린다
    @Override
    public ItemStack getItem() {
        return this.entityData.get(DATA_SPEAR_ITEM);
    }

    // 던진 아이템 정보가 없을 때만 쓰이는 대비용 값
    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.STICK);
    }

    // 인챈트 효과는 던진 아이템에서 읽는다.
    // 서버에서는 줍기용 원본 스택을, 클라이언트에서는 동기화된 스택을 쓴다 (클라이언트는 원본 스택을 모른다)
    @Override
    public ItemStack getWeaponItem() {
        return this.level().isClientSide() ? this.getItem() : this.getPickupItemStackOrigin();
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    // 물속에서 느려지는 정도 (삼지창과 같은 값)
    @Override
    protected float getWaterInertia() {
        return 0.99F;
    }

    @Override
    public void tick() {
        // 땅에 박힌 지 조금 지나면 더 이상 대상을 맞히지 않는다
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }
        super.tick();
    }

    // 한 번에 하나의 대상만 맞힌다
    @Override
    protected Collection<EntityHitResult> findHitEntities(Vec3 start, Vec3 end) {
        if (this.dealtDamage) {
            return List.of();
        }
        EntityHitResult hit = this.findHitEntity(start, end);
        return hit != null ? List.of(hit) : List.of();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        Entity attacker = owner == null ? this : owner;
        DamageSource source = this.damageSources().trident(this, attacker);

        // 던진 창 아이템의 공격 피해를 읽는다 (최소 피해보다 낮으면 최소 피해)
        float damage = ThrowDamage.fromStack(this.getWeaponItem());
        if (this.level() instanceof ServerLevel serverLevel) {
            // 날카로움 같은 인챈트 효과를 던진 아이템 기준으로 반영한다
            damage = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), target, source, damage);
        }

        if (!this.level().isClientSide()) {
            tridentspear.LOGGER.info("[spear] hit target={} damage={}", target.getName().getString(), damage);
        }

        this.dealtDamage = true;

        if (target.hurtOrSimulate(source, damage)) {
            if (target.getType() == EntityType.ENDERMAN) {
                return;
            }
            if (this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSourceOnBreak(
                        serverLevel, target, source, this.getWeaponItem(), breakItem -> this.kill(serverLevel));
            }
            if (target instanceof LivingEntity living) {
                this.doKnockback(living, source);
                this.doPostHurtEffects(living);
            }
        }

        // 맞은 뒤에는 거의 멈춰서 아래로 떨어진다
        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01D, -0.1D, -0.01D));
        this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);
    }

    // 던진 사람만 주울 수 있다 (삼지창과 같은 규칙)
    @Override
    public void playerTouch(Player player) {
        if (this.ownedBy(player) || this.getOwner() == null) {
            super.playerTouch(player);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("DealtDamage", this.dealtDamage);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.dealtDamage = input.getBooleanOr("DealtDamage", false);
        this.entityData.set(DATA_SPEAR_ITEM, this.getPickupItemStackOrigin().copy());
    }
}