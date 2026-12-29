package com.sweegy.invasioncodered.entity.cuccita;

import com.sweegy.invasioncodered.client.model.animations.indices.CuccitaAnimationIndex;
import com.sweegy.invasioncodered.entity.ai.goals.DoNothingGoalGlobal;
import com.sweegy.invasioncodered.entity.ai.goals.CopyOwnerTargetGoal;
import com.sweegy.invasioncodered.entity.ravager_hunter.RavagerHunterEntity;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModEntities;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import com.sweegy.invasioncodered.interfaces.IUsingSimpleFadingAnims;
import com.sweegy.invasioncodered.interfaces.SimpleFadingOutAnimation;
import com.sweegy.invasioncodered.util.animation.EntityModelCache;
import com.sweegy.invasioncodered.util.animation.SimpleFadingAnimationController;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.phys.Vec3;
//? if <1.21.1 {
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.PlayMessages;
//?} else {

/*import net.neoforged.neoforge.event.EventHooks;

*///?}

import javax.annotation.Nullable;
import java.util.UUID;

public class CuccitaEntity extends Monster implements TraceableEntity, IUsingSimpleFadingAnims {
    public static final EntityDataAccessor<Byte> DATA_actionState = SynchedEntityData.defineId(CuccitaEntity.class, EntityDataSerializers.BYTE);

    private static final int DEFLECTION_DURATION = 10;
    private static final EntityDataAccessor<Boolean> DATA_deflecting =
            SynchedEntityData.defineId(CuccitaEntity.class, EntityDataSerializers.BOOLEAN);
    private long deflectionUntil;

    private static final EntityDataAccessor<Boolean> DATA_pouncing =
            SynchedEntityData.defineId(CuccitaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_pouncePitch =
            SynchedEntityData.defineId(CuccitaEntity.class, EntityDataSerializers.FLOAT);
    private CuccitaPounceGoal pounceGoal;
    private float pouncePitchOld;
    private float pouncePitch;

    private final SimpleFadingAnimationController simpleFade =
            new SimpleFadingAnimationController(3.0F, 3.0F);
    private final EntityModelCache animCache = new EntityModelCache();

    private int animIdx = 0;
    private LivingEntity owner;
    private UUID ownerUUID;
    @Nullable
    private UUID pendingLeashHolderUUID;
    @Nullable
    private BlockPos pendingLeashFencePos;

    //? if <1.21.1 {
    public CuccitaEntity(PlayMessages.SpawnEntity packet, Level world) {
        this(InvasioncoderedsweegyportModEntities.CUCCITA.get(), world);
    }

    //?}
    public CuccitaEntity(EntityType<? extends CuccitaEntity> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public EntityModelCache getAnimCache() {
        return animCache;
    }

    @Override
    //? if <1.21.1 {
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_actionState, (byte) 0);
        this.entityData.define(DATA_deflecting, false);
        this.entityData.define(DATA_pouncing, false);
        this.entityData.define(DATA_pouncePitch, 0.0F);
    //?} else {
    
    /*protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_actionState, (byte) 0);
        builder.define(DATA_deflecting, false);
        builder.define(DATA_pouncing, false);
        builder.define(DATA_pouncePitch, 0.0F);
    
    *///?}
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.FOLLOW_RANGE, 64)
                .add(Attributes.ARMOR, 0.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(-1, new DoNothingGoalGlobal(this) {
            @Override
            protected boolean isInAction() {
                return CuccitaEntity.this.isDeflecting();
            }
        });
        goalSelector.addGoal(0, new FloatGoal(this));
        this.pounceGoal = new CuccitaPounceGoal(this, this::isDeflecting,
                this::setPouncing, this::setPouncePitch){
            @Override
            protected void playSound(Mob mob){
                mob.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_ATTACK.get(), 1, mob.getRandom().nextFloat() * 1.5f + 0.5f);
            }
        };
        goalSelector.addGoal(2, this.pounceGoal);
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.24D, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.3D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(0, new CopyOwnerTargetGoal<>(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    public void setOwner(@javax.annotation.Nullable LivingEntity p_36939_) {
        this.owner = p_36939_;
        this.ownerUUID = p_36939_ == null ? null : p_36939_.getUUID();
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null && this.ownerUUID != null && this.level() instanceof ServerLevel) {
            Entity entity = ((ServerLevel) this.level()).getEntity(this.ownerUUID);
            if (entity instanceof LivingEntity) {
                this.owner = (LivingEntity) entity;
            }
        }
        return this.owner;
    }

    @Override
    //? if <1.21.1 {
    public boolean canBeLeashed(Player player) {
    //?} else {
    
    /*public boolean canBeLeashed() {
    
    *///?}
        return true;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !(target instanceof RavagerHunterEntity)
                && !(target instanceof StoneCutterManEntity)
                && super.canAttack(target);
    }

    public boolean isDeflecting() {
        return this.entityData.get(DATA_deflecting);
    }

    public boolean isPouncing() {
        return this.entityData.get(DATA_pouncing);
    }

    private void setPouncing(boolean value) {
        this.entityData.set(DATA_pouncing, value);
    }

    private void setPouncePitch(float pitch) {
        this.entityData.set(DATA_pouncePitch, pitch);
    }

    public float getPouncePitch(float partialTicks) {
        return Mth.lerp(Mth.clamp(partialTicks, 0.0F, 1.0F),
                this.pouncePitchOld, this.pouncePitch);
    }

    @Override
    public void travel(Vec3 movementInput) {
        if (!level().isClientSide() && isPouncing() && pounceGoal != null) {
            pounceGoal.limitTravel();
            super.travel(Vec3.ZERO);
        } else {
            super.travel(movementInput);
        }
    }

    void beginDeflection() {
        if (this.level().isClientSide()) return;
        if (pounceGoal != null && isPouncing()) pounceGoal.stop();
        this.deflectionUntil = this.level().getGameTime() + DEFLECTION_DURATION;
        this.entityData.set(DATA_deflecting, true);
        this.getNavigation().stop();
        this.setSpeed(0.0F);
        this.setZza(0.0F);
        this.setXxa(0.0F);
    }

    private void tickDeflection() {
        if (!this.level().isClientSide() && this.isDeflecting()
                && this.level().getGameTime() >= this.deflectionUntil) {
            this.entityData.set(DATA_deflecting, false);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        return !this.isDeflecting() && super.doHurtTarget(target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.swinging && source.getDirectEntity() instanceof Projectile projectile
                && !source.is(DamageTypeTags.IS_EXPLOSION)) {
            if (!this.level().isClientSide()) {
                CuccitaProjectileDeflection.tryDeflect(this, projectile);
            }
            return false;
        }
        Entity sourceEntity = source.getEntity();
        if (sourceEntity != null && isAlliedTo(sourceEntity)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    private static final float TAME_SUCCESS_CHANCE = 0.2F;

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.IRON_INGOT)) {
            return super.mobInteract(player, hand);
        }

        if (level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (!(level() instanceof ServerLevel server)) {
            return InteractionResult.PASS;
        }

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        if (getRandom().nextFloat() >= TAME_SUCCESS_CHANCE) {
            server.broadcastEntityEvent(this, (byte) 6);
            return InteractionResult.CONSUME;
        }

        CuccitaTamedEntity tamed = InvasioncoderedsweegyportModEntities.CUCCITA_TAMED.get().create(server);
        if (tamed == null) {
            return InteractionResult.CONSUME;
        }

        tamed.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
        tamed.yBodyRot = yBodyRot;
        tamed.yHeadRot = yHeadRot;
        tamed.setDeltaMovement(getDeltaMovement());
        tamed.setCustomName(getCustomName());
        tamed.setCustomNameVisible(isCustomNameVisible());
        tamed.setSilent(isSilent());
        tamed.setNoAi(isNoAi());
        for (String tag : getTags()) {
            tamed.addTag(tag);
        }
        for (MobEffectInstance effect : getActiveEffects()) {
            tamed.addEffect(new MobEffectInstance(effect));
        }

        //? if <1.21.1 {
        if (ForgeEventFactory.onAnimalTame(tamed, player)) {
        //?} else {
        
        /*if (EventHooks.onAnimalTame(tamed, player)) {
        
        *///?}
            server.broadcastEntityEvent(this, (byte) 6);
            return InteractionResult.CONSUME;
        }

        tamed.tame(player);
        tamed.setOrderedToSit(false);
        tamed.setHealth(tamed.getMaxHealth());
        tamed.setPersistenceRequired();
        tamed.inheritLeash(getLeashHolder(), pendingLeashHolderUUID, pendingLeashFencePos);

        if (!server.addFreshEntity(tamed)) {
            server.broadcastEntityEvent(this, (byte) 6);
            return InteractionResult.CONSUME;
        }

        if (isLeashed()) {
            dropLeash(true, false);
        }
        pendingLeashHolderUUID = null;
        pendingLeashFencePos = null;
        discard();
        server.broadcastEntityEvent(tamed, (byte) 7);
        return InteractionResult.CONSUME;
    }

    @Override
    public void tick() {
        tickDeflection();
        super.tick();
        //? if >=1.21.1 {
        
        /*tickExtendedLeash();
        
        *///?}
        if (!level().isClientSide() && pounceGoal != null && isPouncing()) {
            pounceGoal.afterMovement();
        }
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if(level().isClientSide()){
            this.pouncePitchOld = this.pouncePitch;
            this.pouncePitch = this.entityData.get(DATA_pouncePitch);
            handleClientAnimation();
        }
    }

    private void restoreExtendedLeash(ServerLevel server) {
        if (pendingLeashHolderUUID != null) {
            Entity found = server.getEntity(pendingLeashHolderUUID);
            if (found == null) return;

            pendingLeashHolderUUID = null;
            if (found.isAlive() && found.level() == level()) {
                setLeashedTo(found, true);
            } else {
                clearRestriction();
            }
            return;
        }

        if (pendingLeashFencePos != null) {
            BlockPos pos = pendingLeashFencePos;
            if (!server.hasChunkAt(pos)) return;

            pendingLeashFencePos = null;
            if (server.getBlockState(pos).getBlock() instanceof FenceBlock) {
                setLeashedTo(LeashFenceKnotEntity.getOrCreateKnot(server, pos), true);
            } else {
                clearRestriction();
            }
        }
    }

    private static final float LEASH_FOLLOW_DISTANCE = 10.0F;
    private static final float LEASH_PULL_DISTANCE = 10.0F;
    private static final float LEASH_BREAK_DISTANCE = 30;

    @Override
    //? if <1.21.1 {
    protected void tickLeash() {
    //?} else {
    
    /*public boolean handleLeashAtDistance(Entity holder, float distance) {
        return false;
    }

    private void tickExtendedLeash() {
    
    *///?}
        if (level().isClientSide()) return;

        Entity holder = getLeashHolder();
        if (holder == null && level() instanceof ServerLevel server) {
            restoreExtendedLeash(server);
            holder = getLeashHolder();
        }

        if (holder == null) {
            if (pendingLeashHolderUUID == null && pendingLeashFencePos == null) {
                clearRestriction();
            }
            return;
        }

        pendingLeashHolderUUID = null;
        pendingLeashFencePos = null;

        if (!holder.isAlive() || holder.level() != level()) {
            dropLeash(true, true);
            clearRestriction();
            return;
        }

        float distance = distanceTo(holder);
        restrictTo(holder.blockPosition(), (int) LEASH_BREAK_DISTANCE - 5);
        //? if <1.21.1 {
        onLeashDistance(distance);
        //?}

        if (distance > LEASH_BREAK_DISTANCE) {
            dropLeash(true, true);
            clearRestriction();
            return;
        }

        if (!isDeflecting() && !isPouncing() && distance > LEASH_FOLLOW_DISTANCE
                && (getTarget() == null || !getTarget().isAlive())) {
            if ((tickCount & 3) == 0) {
                getNavigation().moveTo(holder, 1.25D);
            }
        }

        if (distance > LEASH_PULL_DISTANCE) {
            Vec3 direction = holder.position().subtract(position()).normalize();
            double strength = 0.12D;
            setDeltaMovement(getDeltaMovement().add(
                    direction.x * strength,
                    direction.y * strength,
                    direction.z * strength));
            hasImpulse = true;
        }
    }

    private void handleClientAnimation() {
        if (isDeflecting()) {
            animIdx = CuccitaAnimationIndex.anims_shake;
        } else if (swinging) {
            animIdx = CuccitaAnimationIndex.anims_attack;
        } else if (walkAnimation.isMoving()) {
            animIdx = CuccitaAnimationIndex.anims_run;
        } else {
            animIdx = CuccitaAnimationIndex.anims_pose;
        }
        if (simpleFade.getAnimIndex() != animIdx) {
            animCache.lastAnimStep = -1;
        }
        simpleFade.transitionTo(animIdx);
        simpleFade.tick();
    }

    @Override
    protected void updateSwingTime() {
        int i = 8;
        if (this.swinging) {
            ++this.swingTime;
            if (this.swingTime >= i) {
                this.swingTime = 0;
                this.swinging = false;
            }
        } else {
            this.swingTime = 0;
        }

        this.attackAnim = (float)this.swingTime / (float)i;
    }

    @Override
    public boolean isAlliedTo(net.minecraft.world.entity.Entity entity) {
        if (entity instanceof RavagerHunterEntity || entity instanceof StoneCutterManEntity) {
            return true;
        }
        return (getOwner() == entity) || super.isAlliedTo(entity);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
        if (getLeashHolder() != null) return;
        if (pendingLeashHolderUUID != null) {
            CompoundTag leash = new CompoundTag();
            leash.putUUID("UUID", pendingLeashHolderUUID);
            compound.put("Leash", leash);
        } else if (pendingLeashFencePos != null) {
            CompoundTag leash = new CompoundTag();
            leash.putInt("X", pendingLeashFencePos.getX());
            leash.putInt("Y", pendingLeashFencePos.getY());
            leash.putInt("Z", pendingLeashFencePos.getZ());
            compound.put("Leash", leash);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
        }
        pendingLeashHolderUUID = null;
        pendingLeashFencePos = null;

        if (!compound.contains("Leash", Tag.TAG_COMPOUND)) return;
        CompoundTag leash = compound.getCompound("Leash");
        if (leash.hasUUID("UUID")) {
            pendingLeashHolderUUID = leash.getUUID("UUID");
        } else if (leash.contains("X", Tag.TAG_INT)
                && leash.contains("Y", Tag.TAG_INT)
                && leash.contains("Z", Tag.TAG_INT)) {
            pendingLeashFencePos = new BlockPos(
                    leash.getInt("X"), leash.getInt("Y"), leash.getInt("Z"));
        }
    }

    @Override
    public float getFadeInTime(float partialTicks) {
        return simpleFade.getFadeInTime(partialTicks);
    }

    @Override
    public float getAnimTicks(float partialTicks) {
        return simpleFade.getAnimTicks(partialTicks);
    }

    @Override
    public int getAnimIndex() {
        return simpleFade.getAnimIndex();
    }

    @Override
    @javax.annotation.Nullable
    public SimpleFadingOutAnimation getFadingOutAnimation() {
        return simpleFade.getFadingOutAnimation();
    }

    @Override
    public void setFadingOutAnimation(@javax.annotation.Nullable SimpleFadingOutAnimation animation) {
        simpleFade.setFadingOutAnimation(animation);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WOLF_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOLF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOLF_DEATH;
    }
}
