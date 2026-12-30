package com.sweegy.invasioncodered.entity.stonecutterman;
//? if >=1.21.1 {


/*import net.minecraft.server.level.ServerLevel;

*///?}

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import net.minecraft.world.phys.Vec3;
import com.sweegy.invasioncodered.util.GroundWaveParticles;
import com.sweegy.invasioncodered.util.SpreadGroundWaveParticles;
import com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex;
import com.sweegy.invasioncodered.config.InvasionCodeRedConfig;
import com.sweegy.invasioncodered.entity.ai.goals.AvoidTargetGoal;
import com.sweegy.invasioncodered.entity.ai.goals.DoNothingGoal;
import com.sweegy.invasioncodered.entity.ai.RecentAttackerTracker;
import com.sweegy.invasioncodered.entity.ai.actions.ActionCommand;
import com.sweegy.invasioncodered.entity.cuccita.CuccitaEntity;
import com.sweegy.invasioncodered.entity.cuccita.CuccitaTamedEntity;
import com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManActionSelector;
import com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManActions;
import com.sweegy.invasioncodered.entity.stonecutterman.control.StoneCutterManBodyRotationControl;
import com.sweegy.invasioncodered.entity.control.movecontrol.SpeedySlowRotMoveControl;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModEntities;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import com.sweegy.invasioncodered.interfaces.FadingOutAnimation;
import com.sweegy.invasioncodered.interfaces.IActionStateMob;
import com.sweegy.invasioncodered.interfaces.IUsingFadingAnims;
import com.sweegy.invasioncodered.network.SyncBossBarRenderPacket;
import com.sweegy.invasioncodered.util.EntityUtil;
import com.sweegy.invasioncodered.util.animation.EntityModelCache;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
//? if <1.21.1 {
import net.minecraftforge.network.PlayMessages;
//?}

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class StoneCutterManEntity extends Raider implements IActionStateMob, IUsingFadingAnims {
    public static final EntityDataAccessor<Byte> DATA_actionState = SynchedEntityData.defineId(StoneCutterManEntity.class, EntityDataSerializers.BYTE);
    public static final EntityDataAccessor<Boolean> DATA_updateAnim = SynchedEntityData.defineId(StoneCutterManEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> DATA_stopLegAnim = SynchedEntityData.defineId(StoneCutterManEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Byte> DATA_animSpeed = SynchedEntityData.defineId(StoneCutterManEntity.class, EntityDataSerializers.BYTE);
    public static final EntityDataAccessor<Byte> DATA_moveTimestep = SynchedEntityData.defineId(StoneCutterManEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<CompoundTag> DATA_groundWave = SynchedEntityData.defineId(StoneCutterManEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private GroundWaveParticles groundWave;
    private static final int BASE_ROT_LIMIT = 90;

    public final RecentAttackerTracker attackerTracker = new RecentAttackerTracker(this, 8);
    public final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.WHITE, ServerBossEvent.BossBarOverlay.PROGRESS);

    public int actionTicks, actionProgress, prevActionState = 0,
            animIdx = 0, sprintTickO, sprintTick, legActiveTickO, legActiveTick,
            spamComboCount = 0, spamComboSucceedCount = 0,
            screamCooltime = 0, ramModeCoolTime = 0, jumpAttackCooltime = 0,
            avoidTicks = 0;
    public int ramGroupTicks;
    public final int[] selectionAttempts = new int[40];
    public Vec3 dirtOrigin;
    public float dirtYaw;
    public float slideKickYaw;
    public float animSpeed = 1f;
    public float animTicks = 0f, animTicksO = 0f, fadeInTicks = 5f, fadeInTicksO = 5f;
    public boolean updatedActionInitially = false, shouldUpdateAnim = true, isProcessingDamage = true, isKnocked = false, spamAttackReady = false, isInAction = false, canBounce = false;
    private EntityModelCache animCache;
    private ActionCommand<StoneCutterManEntity> currentAction;
    public ArrayList<FadingOutAnimation> fadingAnims = new ArrayList<FadingOutAnimation>();
    public SpeedySlowRotMoveControl stoneCutterManMoveControl;

    //? if <1.21.1 {
    public StoneCutterManEntity(PlayMessages.SpawnEntity packet, Level world) {
        this(InvasioncoderedsweegyportModEntities.STONECUTTER_MAN.get(), world);
    }

    //?}
    public StoneCutterManEntity(EntityType<StoneCutterManEntity> type, Level world) {
        super(type, world);
        //? if <1.21.1 {
        setMaxUpStep(1.6f);
        //?} else {
        
        /*getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.6f);
        
        *///?}
        xpReward = 450;
        noCulling = true;
        setNoAi(false);
        setPersistenceRequired();
        //? if <1.21.1 {
        setMaxUpStep(1.1f);
        //?} else {
        
        /*getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.1f);
        
        *///?}
        stoneCutterManMoveControl = new SpeedySlowRotMoveControl(this);
        moveControl = stoneCutterManMoveControl;
    }

    protected BodyRotationControl createBodyControl() {
        return new StoneCutterManBodyRotationControl(this);
    }

    @Override
    protected int calculateFallDamage(float fallDistance, float damageMultiplier) {
        return super.calculateFallDamage(fallDistance * 0.3f, damageMultiplier);
    }

    @Override
    @Nullable
    //? if <1.21.1 {
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34297_, DifficultyInstance p_34298_, MobSpawnType p_34299_, @Nullable SpawnGroupData p_34300_, @Nullable CompoundTag p_34301_) {
    //?} else {
    
    /*public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34297_, DifficultyInstance p_34298_, MobSpawnType p_34299_, @Nullable SpawnGroupData p_34300_) {
    
    *///?}
        setActionState(StoneCutterManAnimationIndex.anims_intro);
        EntityUtil.setConfigattribute(this, InvasionCodeRedConfig.GASHSLIT_HEALTH_MULTIPLIER.get());
        //? if <1.21.1 {
        return super.finalizeSpawn(p_34297_, p_34298_, p_34299_, p_34300_, p_34301_);
        //?} else {
        
        /*return super.finalizeSpawn(p_34297_, p_34298_, p_34299_, p_34300_);
        
        *///?}
    }

    public List<FadingOutAnimation> getFadingAnims() {
        return fadingAnims;
    }

    public float getFadeInTime(float partialTicks) {
        return Math.min(Mth.lerp(partialTicks, fadeInTicksO, fadeInTicks), 5) * 0.2f;
    }

    public int getAnimIndex() {
        return animIdx - 1;
    }

    public float getAnimTicks(float partialTicks) {
        return Mth.lerp(partialTicks, animTicksO, animTicks);
    }

    public EntityModelCache getAnimCache() {
        if (this.animCache == null) {
            this.animCache = new EntityModelCache();
        }
        return this.animCache;
    }

    public int getActionState() {
        return entityData.get(DATA_actionState);
    }

    public void setActionState(int input) {
        entityData.set(DATA_actionState, (byte) input);
        currentAction = StoneCutterManActions.COMMAND_MAP.get(input);
        if (input > 0 && input < selectionAttempts.length) selectionAttempts[input] = 0;
        if (input == anims_ram || input == anims_spin) selectionAttempts[anims_intro_ram] = 0;
        if (input == anims_doubleattack2) selectionAttempts[anims_running] = 0;
        actionTicks = actionProgress = ramGroupTicks = 0;
        canBounce = false;
        spamAttackReady = false;
        dirtOrigin = null;
        setInAction(input != 0);
        entityData.set(DATA_updateAnim, !entityData.get(DATA_updateAnim));
        stoneCutterManMoveControl.rotationLimit = BASE_ROT_LIMIT;
        setNoGravity(false);
        setStopLegAnim(false);
        setSprinting(false);
        setAnimSpeed(1);
    }

    public boolean isInDeathAction() {
        return entityData.get(DATA_actionState) == StoneCutterManAnimationIndex.anims_dead;
    }

    public void setStopLegAnim(boolean input) {
        entityData.set(DATA_stopLegAnim, input);
    }

    public boolean isLegAnimStop() {
        return entityData.get(DATA_stopLegAnim);
    }

    public void setInAction(boolean input) {
        isInAction = input;
    }

    public boolean isInAction() {
        return isInAction;
    }

    public void setAnimSpeed(int val) {
        entityData.set(DATA_animSpeed, (byte) val);
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> p_21104_) {
        super.onSyncedDataUpdated(p_21104_);
        if (level().isClientSide()) {
            if (p_21104_.equals(DATA_updateAnim)) {
                shouldUpdateAnim = true;
            }
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        lookControl = new LookControl(this) {
            protected boolean resetXRotOnTick() {
                return StoneCutterManEntity.this.getActionState() == 0;
            }
        };
        goalSelector.addGoal(0, new DoNothingGoal(this));
        goalSelector.addGoal(1, new AvoidTargetGoal(this, 4, 1.2) {
                    @Override
                    public boolean canUse() {
                        return StoneCutterManEntity.this.avoidTicks > 0 && super.canUse();
                    }

                    @Override
                    public boolean canContinueToUse() {
                        return StoneCutterManEntity.this.avoidTicks > 0 && super.canContinueToUse();
                    }
                }
        );
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false) {
            @Override
            //? if <1.21.1 {
            protected double getAttackReachSqr(LivingEntity entity) {
                return -1;
            //?} else {
            
            /*protected void checkAndPerformAttack(LivingEntity target) {
            
            *///?}
            }
        });
        this.targetSelector.addGoal(1, (new HurtByTargetGoal(this, Raider.class)));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, LivingEntity.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(5, new FloatGoal(this));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_FIRE))
            return false;
        this.isProcessingDamage = true;
        boolean tookDamage = super.hurt(source, amount);
        this.isProcessingDamage = false;
        if (tookDamage && this.isAlive() && !this.level().isClientSide()) {
            if (!isNoAi() && onGround()) {
                int rand = random.nextInt(100);
                if (rand < InvasionCodeRedConfig.STONE_CUTTER_MAN_KNOCK_CHANCE.get()) {
                    int knock = random.nextInt(5);
                    setActionState(knock < 3 ? anims_knocked : knock == 3 ? anims_knocked2 : anims_knocked3);
                } else if (rand < InvasionCodeRedConfig.STONE_CUTTER_MAN_KNOCK_CHANCE.get() + InvasionCodeRedConfig.STONE_CUTTER_MAN_SIDE_MOVE_CHANCE.get()) {
                    setActionState(random.nextBoolean() ? anims_sidemove : anims_sidemove2);
                }
            }
            if (source.getEntity() instanceof LivingEntity attacker) {
                this.attackerTracker.onAttackedBy(attacker);
            }
        }
        return tookDamage;
    }

    @Override
    public void setHealth(float health) {
        if (health < this.getHealth() && !this.isProcessingDamage) {
            return;
        }
        this.isProcessingDamage = false;
        super.setHealth(health);
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (!level().isClientSide()) {
            int actionState = getActionState();
            if (!updatedActionInitially) {
                boolean ready = spamAttackReady, bounce = canBounce;
                setActionState(actionState);
                spamAttackReady = ready;
                canBounce = bounce || actionState == anims_spin;
                updatedActionInitially = true;
            }

            attackerTracker.tick();
            if (isNoAi() && isAlive()) {
                if (actionState != 0) setActionState(0);
                return;
            }
            if (actionState == 0) {
                if ((tickCount & 7) == 0) {
                    LivingEntity target = getTarget();
                    if (target != null) {
                        StoneCutterManActionSelector.INSTANCE.evaluateAndChoose(this, target, getX(), getY(), getZ());
                    }
                }
            } else {
                if (currentAction != null) {
                    currentAction.execute(level(), this, getX(), getY(), getZ());
                }
            }

        }
        if (level().isClientSide()) {
            handleClientTick();
        }
    }

    public void startGroundWave(Vec3 origin, float yaw, double length, double width, double groundSearch, int duration) {
        if (!level().isClientSide()) {
            entityData.set(DATA_groundWave, GroundWaveParticles.event(origin,yaw,length,width,groundSearch,duration,level().getGameTime()));
        }
    }

    public void startGroundWave(Vec3 origin, float yaw, double length, double width, double maxGroundSearchHeight, int duration, double minRotation, double maxRotation, double branchChance, Vec3 baseSpreadDirection, double randomScale, double minVelocity, double maxVelocity) {
        if (!level().isClientSide()) {
            entityData.set(DATA_groundWave, SpreadGroundWaveParticles.spreadEvent(origin,yaw,length,width,maxGroundSearchHeight,duration,level().getGameTime(),minRotation,maxRotation,branchChance,baseSpreadDirection,randomScale,minVelocity,maxVelocity, 0.33, getBbWidth()));
        }
    }

    private void handleClientTick() {
        if (groundWave == null) groundWave = new SpreadGroundWaveParticles();
        groundWave.tick(this,entityData.get(DATA_groundWave));
        if (shouldUpdateAnim) {
            if (animTicks != 0 && prevActionState != 0) {
                float duration = fadeOutDuration(prevActionState);
                FadingOutAnimation fade = new FadingOutAnimation(getFadingAnims(), animTicks, duration, prevActionState - 1, 1f);
                fade.remainingFadeOutTime = duration * Math.min(fadeInTicks * 0.2f, 1f);
                getFadingAnims().add(fade);
            }
            prevActionState = animIdx = entityData.get(DATA_actionState);
            animTicks = animTicksO = fadeInTicks = fadeInTicksO = 0f;
            shouldUpdateAnim = false;
        }
        animSpeed = switch (animIdx) {
            case anims_air -> 3f;
            case anims_sidemove, anims_sidemove2 -> 2f;
            case anims_roll -> 1.5f;
            default -> entityData.get(DATA_animSpeed);
        };

        this.animTicksO = this.animTicks;
        this.animTicks = this.animTicks + this.animSpeed;
        this.fadeInTicksO = this.fadeInTicks;
        this.sprintTickO = this.sprintTick;
        this.legActiveTickO = this.legActiveTick;
        this.fadeInTicks = Math.min(this.fadeInTicks + 5f / fadeInDuration(animIdx), 5);
        this.sprintTick = isAggressive() ? Math.min(this.sprintTick + 1, 5) : Math.max(this.sprintTick - 1, 0);
        this.legActiveTick = !isLegAnimStop() ? Math.min(this.legActiveTick + Math.round(animSpeed), 5) : Math.max(this.legActiveTick - Math.round(animSpeed), 0);

        for (FadingOutAnimation anim : this.getFadingAnims()) {
            anim.tick();
        }
    }

    private static float fadeInDuration(int state) {
        return switch (state) {
            case anims_air -> 5f/3f;
            case anims_sidemove, anims_sidemove2 -> 2.5f;
            case anims_roll, anims_kick, anims_uppercut, anims_knocked2, anims_knocked3 -> 2f;
            case anims_divedown -> 1f;
            default -> 5f;
        };
    }

    private static float fadeOutDuration(int state) {
        return switch (state) {
            case anims_roll, anims_kick, anims_uppercut -> 3f;
            case anims_divedown -> 2f;
            default -> 5f;
        };
    }

    @Override
    protected void tickDeath() {
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
        SyncBossBarRenderPacket.setBossbarType(player, bossInfo, 6);
        if (!isAlive()) {
            this.bossInfo.setProgress(0);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
        SyncBossBarRenderPacket.removeBossbarType(player, bossInfo);
    }

    @Override
    public void customServerAiStep() {
        super.customServerAiStep();
        this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    //? if <1.21.1 {
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_actionState, (byte) 0);
        this.entityData.define(DATA_updateAnim, false);
        this.entityData.define(DATA_stopLegAnim, false);
        this.entityData.define(DATA_animSpeed, (byte) 1);
        this.entityData.define(DATA_moveTimestep, (byte) 1);
        this.entityData.define(DATA_groundWave, new CompoundTag());
    //?} else {
    
    /*protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_actionState, (byte) 0);
        builder.define(DATA_updateAnim, false);
        builder.define(DATA_stopLegAnim, false);
        builder.define(DATA_animSpeed, (byte) 1);
        builder.define(DATA_moveTimestep, (byte) 1);
        builder.define(DATA_groundWave, new CompoundTag());
    
    *///?}
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte("DataactionState", this.entityData.get(DATA_actionState));
        compound.putBoolean("DataupdateAnim", this.entityData.get(DATA_updateAnim));
        compound.putBoolean("spamAttackReady", this.spamAttackReady);
        compound.putBoolean("canBounce", this.canBounce);
        compound.putBoolean("isInAction", isInAction);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("DataactionState")) {
            this.entityData.set(DATA_actionState, compound.getByte("DataactionState"));
            currentAction = StoneCutterManActions.COMMAND_MAP.get(getActionState());
        }
        if (compound.contains("DataupdateAnim"))
            this.entityData.set(DATA_updateAnim, compound.getBoolean("DataupdateAnim"));
        if (compound.contains("spamAttackReady"))
            spamAttackReady = compound.getBoolean("spamAttackReady");
        canBounce = compound.getBoolean("canBounce");
        if (compound.contains("isInAction"))
            isInAction = compound.getBoolean("isInAction");
    }

    public static AttributeSupplier.Builder createAttributes() {
        AttributeSupplier.Builder builder = Mob.createMobAttributes();
        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.4);
        builder = builder.add(Attributes.MAX_HEALTH, 490);
        builder = builder.add(Attributes.ARMOR, 0);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 19);
        builder = builder.add(Attributes.FOLLOW_RANGE, 64);
        builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
        return builder;
    }

    public float getDamageMultiplier() {
        return 2f - getHealth() / getMaxHealth();
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide()) {
            setActionState(StoneCutterManAnimationIndex.anims_Explode);
            setYRot(yBodyRot);
            setXRot(0);
            setYHeadRot(yBodyRot);
            removeAllEffects();
            setAnimSpeed(1);
            setStopLegAnim(true);
            this.bossInfo.setProgress(0);
        }
    }

    public boolean isAlliedTo(Entity p_32665_) {
        if (p_32665_ == null) {
            return false;
        } else if (p_32665_ == this) {
            return true;
        } else if (super.isAlliedTo(p_32665_)) {
            return true;
        }

        else {
            return (p_32665_ instanceof CuccitaEntity) || (p_32665_ instanceof CuccitaTamedEntity);
        }
    }

    @Override
    public SoundEvent getHurtSound(DamageSource ds) {
        return InvasioncoderedsweegyportModSounds.STONECUTTERMAN_HURT.get();
    }

    @Override
    //? if <1.21.1 {
    public void applyRaidBuffs(int num, boolean logic) {
    //?} else {
    
    /*public void applyRaidBuffs(ServerLevel level, int num, boolean logic) {
    
    *///?}
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.EMPTY;
    }
}
