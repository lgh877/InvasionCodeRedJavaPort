package com.sweegy.invasioncodered.entity.cuccita;

import com.sweegy.invasioncodered.client.model.animations.indices.CuccitaAnimationIndex;
import com.sweegy.invasioncodered.entity.ai.goals.DoNothingGoalGlobal;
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
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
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

public class CuccitaTamedEntity extends TamableAnimal implements IUsingSimpleFadingAnims {
    private static final float LEASH_FOLLOW_DISTANCE = 10.0F;
    private static final float LEASH_PULL_DISTANCE = 10.0F;
    private static final float LEASH_BREAK_DISTANCE = 30.0F;

    private static final int DEFLECTION_DURATION = 10;
    private static final EntityDataAccessor<Boolean> DATA_deflecting =
            SynchedEntityData.defineId(CuccitaTamedEntity.class, EntityDataSerializers.BOOLEAN);
    private long deflectionUntil;

    private static final EntityDataAccessor<Boolean> DATA_pouncing =
            SynchedEntityData.defineId(CuccitaTamedEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_pouncePitch =
            SynchedEntityData.defineId(CuccitaTamedEntity.class, EntityDataSerializers.FLOAT);
    private CuccitaPounceGoal pounceGoal;
    private float pouncePitchOld;
    private float pouncePitch;

    private final SimpleFadingAnimationController simpleFade =
            new SimpleFadingAnimationController(3.0F, 3.0F);
    private final EntityModelCache animCache = new EntityModelCache();
    private int animIdx;

    @Nullable
    private UUID pendingLeashHolderUUID;
    @Nullable
    private BlockPos pendingLeashFencePos;

    //? if <1.21.1 {
    public CuccitaTamedEntity(PlayMessages.SpawnEntity packet, Level level) {
        this(InvasioncoderedsweegyportModEntities.CUCCITA_TAMED.get(), level);
    }

    //?}
    public CuccitaTamedEntity(EntityType<? extends CuccitaTamedEntity> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    @Override
    //? if <1.21.1 {
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_deflecting, false);
        this.entityData.define(DATA_pouncing, false);
        this.entityData.define(DATA_pouncePitch, 0.0F);
    //?} else {
    
    /*protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_deflecting, false);
        builder.define(DATA_pouncing, false);
        builder.define(DATA_pouncePitch, 0.0F);
    
    *///?}
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 230.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.ARMOR, 20.0D);
    }

    public EntityModelCache getAnimCache() {
        return animCache;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(-1, new DoNothingGoalGlobal(this) {
            @Override
            protected boolean isInAction() {
                return CuccitaTamedEntity.this.isDeflecting();
            }
        });
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.pounceGoal = new CuccitaPounceGoal(this, () -> this.isDeflecting() || this.isOrderedToSit(),
                this::setPouncing, this::setPouncePitch){
            @Override
            protected void playSound(Mob mob){
                mob.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_ATTACK.get(), 1, mob.getRandom().nextFloat() * 1.5f + 0.5f);
            }
        };
        goalSelector.addGoal(2, this.pounceGoal);
        //? if <1.21.1 {
        goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.0D, 9.0F, 4.0F, false));
        //?} else {
        
        /*goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.0D, 9.0F, 4.0F));
        
        *///?}
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.24D, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.3D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(
                this, Monster.class, 10, true, false,
                target -> target != null && !isAlliedTo(target) && canAttack(target)
        ));
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target == getOwner() || isAlliedTo(target)) {
            return false;
        }
        if (target instanceof RavagerHunterEntity
                || target instanceof StoneCutterManEntity) {
            return false;
        }
        if (target instanceof TamableAnimal other
                && getOwnerUUID() != null
                && getOwnerUUID().equals(other.getOwnerUUID())) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return canAttack(target);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof RavagerHunterEntity
                || entity instanceof StoneCutterManEntity) {
            return true;
        }
        if (entity instanceof TamableAnimal other
                && getOwnerUUID() != null
                && getOwnerUUID().equals(other.getOwnerUUID())) {
            return true;
        }
        return super.isAlliedTo(entity);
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
        Entity attacker = source.getEntity();
        if (attacker != null && isAlliedTo(attacker)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!this.isTame() && stack.is(Items.IRON_INGOT)) {
            if (!this.level().isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                if (this.getRandom().nextInt(5) == 0
                        //? if <1.21.1 {
                        && !ForgeEventFactory.onAnimalTame(this, player)) {
                        //?} else {
                        
                        /*&& !EventHooks.onAnimalTame(this, player)) {
                        
                        *///?}

                    this.tame(player);
                    this.getNavigation().stop();
                    this.setTarget(null);
                    this.setHealth(this.getMaxHealth());
                    this.setPersistenceRequired();

                    this.level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    this.level().broadcastEntityEvent(this, (byte) 6);
                }
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        else if (isOwnedBy(player) && player.getItemInHand(hand).isEmpty()) {
            if (!level().isClientSide()) {
                setOrderedToSit(!isOrderedToSit());
                setTarget(null);
                getNavigation().stop();
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canMate(Animal other) {
        return false;
    }

    @Nullable
    @Override
    public CuccitaTamedEntity getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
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
    public void tick() {
        tickDeflection();
        super.tick();
        //? if >=1.21.1 {
        
        /*tickExtendedLeash();
        
        *///?}
        if (!level().isClientSide() && pounceGoal != null && isPouncing()) {
            pounceGoal.afterMovement();
        }
        updateSwingTime();
        if (!level().isClientSide() && isOrderedToSit() && getTarget() != null) {
            setTarget(null);
        }
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (level().isClientSide()) {
            this.pouncePitchOld = this.pouncePitch;
            this.pouncePitch = this.entityData.get(DATA_pouncePitch);
            handleClientAnimation();
        }
    }

    private void handleClientAnimation() {
        if (isDeflecting()) {
            animIdx = CuccitaAnimationIndex.anims_shake;
        } else if (swinging) {
            animIdx = CuccitaAnimationIndex.anims_attack;
        }else if (walkAnimation.isMoving()) {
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
        int duration = 8;
        if (swinging) {
            if (++swingTime >= duration) {
                swingTime = 0;
                swinging = false;
            }
        } else {
            swingTime = 0;
        }
        attackAnim = (float) swingTime / duration;
    }

    public void inheritLeash(@Nullable Entity holder, @Nullable UUID pendingUUID,
                             @Nullable BlockPos pendingFence) {
        if (holder != null) {
            setLeashedTo(holder, true);
        } else {
            pendingLeashHolderUUID = pendingUUID;
            pendingLeashFencePos = pendingFence == null ? null : pendingFence.immutable();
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
            setDeltaMovement(getDeltaMovement().add(direction.scale(strength)));
            hasImpulse = true;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (getLeashHolder() != null) return;
        if (pendingLeashHolderUUID != null) {
            CompoundTag leash = new CompoundTag();
            leash.putUUID("UUID", pendingLeashHolderUUID);
            tag.put("Leash", leash);
        } else if (pendingLeashFencePos != null) {
            CompoundTag leash = new CompoundTag();
            leash.putInt("X", pendingLeashFencePos.getX());
            leash.putInt("Y", pendingLeashFencePos.getY());
            leash.putInt("Z", pendingLeashFencePos.getZ());
            tag.put("Leash", leash);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        pendingLeashHolderUUID = null;
        pendingLeashFencePos = null;
        if (!tag.contains("Leash", Tag.TAG_COMPOUND)) return;
        CompoundTag leash = tag.getCompound("Leash");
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

    @Nullable
    @Override
    public SimpleFadingOutAnimation getFadingOutAnimation() {
        return simpleFade.getFadingOutAnimation();
    }

    @Override
    public void setFadingOutAnimation(@Nullable SimpleFadingOutAnimation animation) {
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
