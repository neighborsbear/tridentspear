package com.neighborsbear.tridentspear;

import java.util.Collection;
import java.util.List;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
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
    // 충성 수치(돌아오는 가속도). 0이면 돌아오지 않는다. 클라이언트에서도 같은 움직임을 계산하려고 동기화한다
    private static final EntityDataAccessor<Byte> DATA_LOYALTY =
            SynchedEntityData.defineId(ThrownSpear.class, EntityDataSerializers.BYTE);

    // 이미 피해를 줬는지 (한 번 맞히면 더 이상 다른 대상을 맞히지 않는다)
    private boolean dealtDamage = false;
    // 돌아오기 시작한 뒤 지난 틱 수 (돌아오는 소리를 한 번만 내려고 센다)
    private int returnTicks = 0;

    // 월드 로드, 네트워크 생성용 생성자
    public ThrownSpear(EntityType<? extends ThrownSpear> type, Level level) {
        super(type, level);
    }

    // 플레이어가 던질 때 쓰는 생성자
    public ThrownSpear(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.THROWN_SPEAR.get(), owner, level, stack, stack);
        this.entityData.set(DATA_SPEAR_ITEM, stack.copy());
        this.entityData.set(DATA_LOYALTY, loyaltyFromStack(stack));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPEAR_ITEM, ItemStack.EMPTY);
        builder.define(DATA_LOYALTY, (byte) 0);
    }

    // 던진 아이템의 충성 인챈트 수치를 읽는다 (서버에서만 계산할 수 있다)
    private byte loyaltyFromStack(ItemStack stack) {
        if (this.level() instanceof ServerLevel serverLevel) {
            int value = (int) EnchantmentHelper.getTridentReturnToOwnerAcceleration(serverLevel, stack, this);
            return (byte) Math.max(0, Math.min(127, value));
        }
        return 0;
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

    // 인챈트 효과는 던진 아이템에서 읽는다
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

    // 던진 사람에게 돌아올 수 있는 상태인지
    private boolean canReturnTo(Entity owner) {
        if (!owner.isAlive()) {
            return false;
        }
        return !(owner instanceof ServerPlayer) || !owner.isSpectator();
    }

    @Override
    public void tick() {
        // 땅에 박힌 지 조금 지나면 더 이상 대상을 맞히지 않는다
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }

        // 충성: 맞히거나 박힌 뒤에는 던진 사람에게 돌아온다
        byte loyalty = this.entityData.get(DATA_LOYALTY);
        Entity owner = this.getOwner();
        if (loyalty > 0 && (this.dealtDamage || this.isNoPhysics()) && owner != null) {
            if (!canReturnTo(owner)) {
                // 주인이 죽었거나 관전 모드면, 그 자리에 아이템을 떨어뜨리고 사라진다
                if (this.level() instanceof ServerLevel serverLevel && this.pickup == AbstractArrow.Pickup.ALLOWED) {
                    this.spawnAtLocation(serverLevel, this.getPickupItem(), 0.1F);
                }
                this.discard();
            } else {
                // 벽을 통과하며 주인의 눈 위치를 향해 가속한다
                this.setNoPhysics(true);
                Vec3 toOwner = owner.getEyePosition().subtract(this.position());
                this.setPosRaw(this.getX(), this.getY() + toOwner.y * 0.015D * loyalty, this.getZ());
                double acceleration = 0.05D * loyalty;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.95D).add(toOwner.normalize().scale(acceleration)));
                if (this.returnTicks == 0) {
                    this.playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
                }
                this.returnTicks++;
            }
        }

        super.tick();
    }

    // 충성으로 돌아오는 중에는 시간이 지나도 사라지지 않는다
    @Override
    protected void tickDespawn() {
        byte loyalty = this.entityData.get(DATA_LOYALTY);
        if (this.pickup != AbstractArrow.Pickup.ALLOWED || loyalty <= 0) {
            super.tickDespawn();
        }
    }

    // 돌아오는 중에는 던진 사람의 인벤토리로 바로 들어간다
    @Override
    protected boolean tryPickup(Player player) {
        return super.tryPickup(player)
                || (this.isNoPhysics() && this.ownedBy(player) && player.getInventory().add(this.getPickupItem()));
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
        float damage = TuningConfig.throwDamage(this.getWeaponItem(), ThrowDamage.fromStack(this.getWeaponItem()));
        if (this.level() instanceof ServerLevel serverLevel) {
            // 날카로움 같은 인챈트 효과를 던진 아이템 기준으로 반영한다
            damage = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), target, source, damage);
        }

        if (!this.level().isClientSide()) {
            tridentspear.LOGGER.debug("[spear] hit target={} damage={}", target.getName().getString(), damage);
        }

        this.dealtDamage = true;

        if (target.hurtOrSimulate(source, damage)) {
            // 발전 과제: 던져서 몹에게 피해를 줬으면 발전 과제를 준다
            awardThrowAdvancement();
            if (target.getType() == EntityTypes.ENDERMAN) {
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

    // 발전 과제: 던진 창이 몹에게 피해를 줬을 때 발전 과제를 준다
    // - 삼지창: 바닐라 "준비하시고... 쏘세요!". 던진 삼지창이 바닐라 삼지창 엔티티가 아니라서
    //           바닐라 조건에는 걸리지 않으므로 여기서 직접 준다
    // - 그 외의 창: 이 모드의 "투창 명수"
    private void awardThrowAdvancement() {
        if (!(this.getOwner() instanceof ServerPlayer player)) {
            return;
        }
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Identifier id = this.getItem().getItem() instanceof TridentItem
                ? Identifier.withDefaultNamespace("adventure/throw_trident")
                : Identifier.fromNamespaceAndPath(tridentspear.MODID, "throw_spear");
        AdvancementHolder advancement = serverLevel.getServer().getAdvancements().get(id);
        if (advancement == null) {
            return;
        }
        // 조건 이름을 몰라도 되도록, 아직 달성하지 않은 조건을 전부 달성시킨다
        PlayerAdvancements advancements = player.getAdvancements();
        for (String criterion : advancements.getOrStartProgress(advancement).getRemainingCriteria()) {
            advancements.award(advancement, criterion);
        }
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
        this.entityData.set(DATA_LOYALTY, loyaltyFromStack(this.getPickupItemStackOrigin()));
    }
}