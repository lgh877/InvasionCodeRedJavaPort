package com.sweegy.invasioncodered.entity.gashslit;

import com.sweegy.invasioncodered.config.InvasionCodeRedConfig;
import com.sweegy.invasioncodered.entity.ai.goals.DoNothingGoalGlobal;
import com.sweegy.invasioncodered.entity.ai.goals.HeightLimitedRandomMoveGoal;
import com.sweegy.invasioncodered.entity.projectile.DamageConfigurableSmallFireballEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModEntities;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
//? if <1.21.1 {
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
//?}
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
//? if <1.21.1 {
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
//?} else {

/*import net.neoforged.neoforge.event.EventHooks;

*///?}

import javax.annotation.Nullable;
import java.util.EnumSet;

public class GashslitDragonTamedEntity extends TamableAnimal {
    private static final EntityDataAccessor<Boolean> DATA_isShooting =
            SynchedEntityData.defineId(GashslitDragonTamedEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Boolean> DATA_hovering =
            SynchedEntityData.defineId(GashslitDragonTamedEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_returningToHover =
            SynchedEntityData.defineId(GashslitDragonTamedEntity.class, EntityDataSerializers.BOOLEAN);

    private static final double HOVER_START_SQR = 0.9D * 0.9D;
    private static final double HOVER_STOP_SQR = 0.35D * 0.35D;
    private static final double FOLLOW_START_SQR = 9.0D * 9.0D;
    private static final double COMBAT_RETURN_START_SQR = 24.0D * 24.0D;
    private static final double OWNER_STOP_SQR = 4.0D * 4.0D;
    private static final double OWNER_TELEPORT_SQR = 32.0D * 32.0D;
    private static final int ROUTE_INTERVAL = 10;
    private static final double DIRECT_RANGE_SQR = 12.0D * 12.0D;
    private static final double DIRECT_SPEED = 0.30D;

    private boolean returningToOwner;
    private int routeCooldown;
    @Nullable
    private Vec3 directFlightTarget;

    private float flyAnimTicksO, flyAnimTicks;
    private int attackPoseO, attackPose, actionTicks;
    @Nullable
    private Vec3 hoverPosition;

    //? if <1.21.1 {
    public GashslitDragonTamedEntity(PlayMessages.SpawnEntity packet, Level level) {
        this(InvasioncoderedsweegyportModEntities.GASHSLIT_DRAGON_TAMED.get(), level);
    }

    //?}
    public GashslitDragonTamedEntity(EntityType<? extends GashslitDragonTamedEntity> type, Level level) {
        super(type, level);
        //? if <1.21.1 {
        setMaxUpStep(0.6F);
        //?} else {
        
        /*getAttribute(Attributes.STEP_HEIGHT).setBaseValue(0.6F);
        
        *///?}
        xpReward = 0;
        setPersistenceRequired();
        setNoGravity(true);
        this.moveControl = new FlyingMoveControl(this, 10, true) {
            @Override
            public void tick() {
                if (directFlightTarget != null && isReturnFlightActive()) {
                    stopInput();
                    steerDirectly(directFlightTarget);
                    return;
                }
                if ((isHovering() && !isReturningToHover()) || getShootingState()) {
                    stopInput();
                    return;
                }
                super.tick();
            }

            private void stopInput() {
                this.operation = Operation.WAIT;
                mob.setSpeed(0.0F);
                mob.setZza(0.0F);
                mob.setYya(0.0F);
                mob.setXxa(0.0F);
            }
        };
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ARMOR, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.FLYING_SPEED, 1.0D);
    }

    @Override
    //? if <1.21.1 {
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_isShooting, false);
        entityData.define(DATA_hovering, false);
        entityData.define(DATA_returningToHover, false);
    //?} else {
    
    /*protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_isShooting, false);
        builder.define(DATA_hovering, false);
        builder.define(DATA_returningToHover, false);
    
    *///?}
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        navigation.setCanPassDoors(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        lookControl = new LookControl(this) {
            @Override
            protected boolean resetXRotOnTick() {
                return getShootingState();
            }
        };
        goalSelector.addGoal(0, new ReturnFlightGoal());
        goalSelector.addGoal(1, new DoNothingGoalGlobal(this) {
            @Override
            public boolean isInAction() {
                return getShootingState();
            }
        });
        goalSelector.addGoal(2, new HeightLimitedRandomMoveGoal(this, 6){
            @Override
            protected boolean shouldLimitHeight() {
                return getTarget() == null || !getTarget().isAlive();
            }
        });
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class,
                10, true, false, target -> canAttack(target)));
    }

    public boolean isHovering() {
        return entityData.get(DATA_hovering);
    }

    public boolean isReturningToHover() {
        return entityData.get(DATA_returningToHover);
    }

    private boolean isReturnFlightActive() {
        return returningToOwner || isReturningToHover();
    }

    public boolean getShootingState() {
        return entityData.get(DATA_isShooting);
    }

    private void setShootingState(boolean shooting) {
        entityData.set(DATA_isShooting, shooting);
    }

    private void setHovering(boolean hovering) {
        setOrderedToSit(false);
        setInSittingPose(false);
        entityData.set(DATA_hovering, hovering);
        entityData.set(DATA_returningToHover, false);
        hoverPosition = hovering ? position() : null;
        returningToOwner = false;
        cancelAttack();
        stopReturnMovement();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!this.isTame() && stack.is(Items.NETHER_WART)) {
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
                    this.setShootingState(false);
                    this.actionTicks = 0;
                    this.setHealth(this.getMaxHealth());
                    this.setPersistenceRequired();

                    this.level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    this.level().broadcastEntityEvent(this, (byte) 6);
                }
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide());
        } else if (isOwnedBy(player) && player.getItemInHand(hand).isEmpty()) {
            if (!level().isClientSide()) {
                setHovering(!isHovering());
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target != null && !isAlliedTo(target)
                && target != getOwner() && super.canAttack(target);
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return canAttack(target);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity == getOwner()) {
            return true;
        }
        if (entity instanceof TamableAnimal other && getOwnerUUID() != null
                && getOwnerUUID().equals(other.getOwnerUUID())) {
            return true;
        }
        return super.isAlliedTo(entity);
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (level().isClientSide()) {
            flyAnimTicksO = flyAnimTicks;
            flyAnimTicks += 1.0F + walkAnimation.speed(0.0F);
            attackPoseO = attackPose;
            boolean shootPose = getShootingState() || (isHovering() && !isReturningToHover());
            attackPose = shootPose ? Math.min(5, attackPose + 1) : Math.max(0, attackPose - 1);
            return;
        }
        updateReturnState();
        if (isReturnFlightActive()) {
            cancelAttack();
        } else {
            tickCombat();
        }
    }

    private void cancelAttack() {
        if (getShootingState()) setShootingState(false);
        actionTicks = 0;
    }

    private void stopReturnMovement() {
        directFlightTarget = null;
        routeCooldown = 0;
        getNavigation().stop();
        getMoveControl().setWantedPosition(getX(), getY(), getZ(), 0.0D);
        setSpeed(0.0F);
        setZza(0.0F);
        setYya(0.0F);
        setXxa(0.0F);
    }

    @Nullable
    private LivingEntity getAvailableOwner() {
        LivingEntity owner = getOwner();
        return owner != null && owner.isAlive() && !owner.isSpectator()
                && owner.level() == level() ? owner : null;
    }

    private void updateReturnState() {
        if (isHovering()) {
            returningToOwner = false;
            if (hoverPosition == null) hoverPosition = position();
            boolean wasReturning = isReturningToHover();
            double distanceSqr = position().distanceToSqr(hoverPosition);
            boolean returning = !isPassenger() && !isLeashed()
                    && (wasReturning ? distanceSqr > HOVER_STOP_SQR : distanceSqr > HOVER_START_SQR);
            if (returning != wasReturning) {
                entityData.set(DATA_returningToHover, returning);
                stopReturnMovement();
            }
            return;
        }

        LivingEntity owner = getAvailableOwner();
        boolean wasReturning = returningToOwner;
        if (owner == null || isPassenger() || isLeashed()) {
            returningToOwner = false;
        } else {
            double distanceSqr = distanceToSqr(owner);
            LivingEntity target = getTarget();
            boolean fighting = target != null && target.isAlive() && canAttack(target);
            returningToOwner = wasReturning ? distanceSqr > OWNER_STOP_SQR
                    : distanceSqr >= (fighting ? COMBAT_RETURN_START_SQR : FOLLOW_START_SQR);
        }
        if (returningToOwner != wasReturning) stopReturnMovement();
    }

    private final class ReturnFlightGoal extends Goal {
        private ReturnFlightGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return isHovering() || returningToOwner;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            stopReturnMovement();
        }

        @Override
        public void stop() {
            stopReturnMovement();
        }

        @Override
        public void tick() {
            if (!isReturnFlightActive()) return;
            if (routeCooldown > 0) {
                --routeCooldown;
                return;
            }
            routeCooldown = ROUTE_INTERVAL - 1;
            if (isHovering()) {
                if (hoverPosition != null) routeTo(hoverPosition);
                return;
            }
            LivingEntity owner = getAvailableOwner();
            if (owner == null) return;
            if (distanceToSqr(owner) >= OWNER_TELEPORT_SQR && tryAirTeleport(owner)) {
                return;
            }
            routeTo(owner.position().add(0.0D, owner.getEyeHeight() + 0.25D, 0.0D));
        }
    }

    private void routeTo(Vec3 destination) {
        Vec3 offset = destination.subtract(position());
        if (offset.lengthSqr() <= DIRECT_RANGE_SQR
                && isClearFlightBox(getBoundingBox().expandTowards(offset.x, offset.y, offset.z), false)) {
            getNavigation().stop();
            directFlightTarget = destination;
        } else {
            directFlightTarget = null;
            getNavigation().moveTo(destination.x, destination.y, destination.z, 1.0D);
        }
    }

    private void steerDirectly(Vec3 destination) {
        Vec3 offset = destination.subtract(position());
        double distance = offset.length();
        if (distance < 1.0E-5D) return;
        double speed = Math.min(DIRECT_SPEED, distance * 0.20D);
        Vec3 motion = getDeltaMovement().scale(0.35D).add(offset.scale(speed / distance * 0.65D));
        if (!isClearFlightBox(getBoundingBox().expandTowards(motion.x, motion.y, motion.z), false)) {
            directFlightTarget = null;
            return;
        }
        setDeltaMovement(motion);
        float yaw = (float) (Mth.atan2(offset.z, offset.x) * 180.0D / Math.PI) - 90.0F;
        setYRot(Mth.rotLerp(0.35F, getYRot(), yaw));
        setYHeadRot(getYRot());
        float pitch = (float) (-Mth.atan2(offset.y, Math.sqrt(offset.x * offset.x + offset.z * offset.z))
                * 180.0D / Math.PI);
        setXRot(Mth.rotLerp(0.35F, getXRot(), pitch));
    }

    private boolean isClearFlightBox(AABB box, boolean checkEntities) {
        Level level = level();
        if (box.minY < level.getMinBuildHeight() || box.maxY > level.getMaxBuildHeight()
                || box.minX < level.getWorldBorder().getMinX() || box.maxX > level.getWorldBorder().getMaxX()
                || box.minZ < level.getWorldBorder().getMinZ() || box.maxZ > level.getWorldBorder().getMaxZ())
            return false;
        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);
        return level.hasChunksAt(min, max) && !level.containsAnyLiquid(box)
                && (checkEntities ? level.noCollision(this, box)
                : !level.getBlockCollisions(this, box).iterator().hasNext());
    }

    private boolean tryAirTeleport(LivingEntity owner) {
        for (int i = 0; i < 10; ++i) {
            int dx = getRandom().nextInt(7) - 3;
            int dz = getRandom().nextInt(7) - 3;
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) continue;
            double x = owner.getX() + dx;
            double y = owner.getY() + (i < 6 ? 1 + getRandom().nextInt(3) : getRandom().nextInt(3) - 1);
            double z = owner.getZ() + dz;
            AABB box = getBoundingBox().move(x - getX(), y - getY(), z - getZ());
            if (!isClearFlightBox(box, true)) continue;
            stopReturnMovement();
            moveTo(x, y, z, getYRot(), getXRot());
            setDeltaMovement(Vec3.ZERO);
            return true;
        }
        return false;
    }

    private void tickCombat() {
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || !canAttack(target)) {
            if (getShootingState()) setShootingState(false);
            actionTicks = 0;
            return;
        }
        if (!getShootingState()) {
            if ((tickCount & ((2 << InvasionCodeRedConfig.CURSED_DRAGON_SHOOT_FREQUENCY.get()) - 1)) == 0
                    && getRandom().nextDouble() > InvasionCodeRedConfig.CURSED_DRAGON_SHOOT_CHANCE.get()) {
                double range = 32.0D + (target.getBbWidth() + target.getBbHeight()) * 0.5D;
                if (position().distanceToSqr(target.position().add(0, target.getBbHeight() * 0.5D, 0))
                        < range * range && hasLineOfSight(target)) {
                    setShootingState(true);
                    actionTicks = 0;
                }
            }
            return;
        }
        lookAt(EntityAnchorArgument.Anchor.EYES,
                target.position().add(0, target.getBbHeight() * 0.5D, 0));
        int tick = actionTicks++;
        if (tick == 10 && hasLineOfSight(target)) {
            Vec3 direction = getLookAngle();
            DamageConfigurableSmallFireballEntity fireball = new DamageConfigurableSmallFireballEntity(
                    level(), this, direction.x, direction.y, direction.z);
            fireball.baseDamage = getAttributeValue(Attributes.ATTACK_DAMAGE);
            fireball.knockback = getAttributeValue(Attributes.ATTACK_KNOCKBACK)
                    * InvasionCodeRedConfig.CURSED_DRAGON_KNOCKBACK_MULTIPLIER.get();
            fireball.setPos(fireball.getX(), getEyeY() - getBbWidth() * 0.416D, fireball.getZ());
            level().addFreshEntity(fireball);
            playSound(SoundEvents.BLAZE_SHOOT, 1.0F, 1.0F);
        } else if (tick > 15) {
            setShootingState(false);
            actionTicks = 0;
        }
    }

    public float getShootAnimation(float partialTicks) {
        return Mth.lerp(partialTicks, (float) attackPoseO, (float) attackPose) * 0.2F;
    }

    public float getAnimationTicks(float partialTicks) {
        return Mth.lerp(partialTicks, flyAnimTicksO, flyAnimTicks);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Hovering", isHovering());
        if (isHovering() && hoverPosition != null) {
            tag.putDouble("HoverX", hoverPosition.x);
            tag.putDouble("HoverY", hoverPosition.y);
            tag.putDouble("HoverZ", hoverPosition.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        boolean hovering = tag.contains("Hovering") ? tag.getBoolean("Hovering") : isOrderedToSit();
        setOrderedToSit(false);
        setInSittingPose(false);
        entityData.set(DATA_hovering, hovering);
        entityData.set(DATA_returningToHover, false);
        hoverPosition = hovering && tag.contains("HoverX") && tag.contains("HoverY") && tag.contains("HoverZ")
                ? new Vec3(tag.getDouble("HoverX"), tag.getDouble("HoverY"), tag.getDouble("HoverZ")) : null;
        returningToOwner = false;
        directFlightTarget = null;
        routeCooldown = 0;
        cancelAttack();
    }

    @Override
    public void setYya(float input) {
        super.setYya(input * 0.5F);
    }

    @Override
    public void setNoGravity(boolean ignored) {
        super.setNoGravity(true);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        setNoGravity(true);
    }

    @Override
    protected float getFlyingSpeed() {
        return (float) getAttributeValue(Attributes.FLYING_SPEED);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_FIRE)
                || (source.getEntity() != null && isAlliedTo(source.getEntity()))) {
            return false;
        }
        return super.hurt(source, amount);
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
    public GashslitDragonTamedEntity getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    //? if <1.21.1 {
    public boolean canBeLeashed(Player player) {
        return !isHovering() && super.canBeLeashed(player);
    //?} else {
    
    /*public boolean canBeLeashed() {
        return !isHovering() && super.canBeLeashed();
    
    *///?}
    }

    @Override
    public float getVoicePitch() {
        return 2.0F;
    }

    @Override
    public SoundEvent getHurtSound(DamageSource source) {
        return InvasioncoderedsweegyportModSounds.GASH_DRAGON_HURT.get();
    }

    @Override
    public SoundEvent getDeathSound() {
        return InvasioncoderedsweegyportModSounds.GASH_DRAGON_DEATH.get();
    }
}
