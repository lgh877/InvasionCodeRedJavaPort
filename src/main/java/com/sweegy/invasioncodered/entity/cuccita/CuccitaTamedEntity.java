package com.sweegy.invasioncodered.entity.cuccita;

import com.sweegy.invasioncodered.client.model.animations.indices.CuccitaAnimationIndex;
import com.sweegy.invasioncodered.entity.ravager_hunter.RavagerHunterEntity;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModEntities;
import com.sweegy.invasioncodered.interfaces.IUsingSimpleFadingAnims;
import com.sweegy.invasioncodered.interfaces.SimpleFadingOutAnimation;
import com.sweegy.invasioncodered.util.animation.EntityModelCache;
import com.sweegy.invasioncodered.util.animation.SimpleFadingAnimationController;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.PlayMessages;

import javax.annotation.Nullable;
import java.util.UUID;

public class CuccitaTamedEntity extends TamableAnimal implements IUsingSimpleFadingAnims {
    private static final float LEASH_FOLLOW_DISTANCE = 10.0F;
    private static final float LEASH_PULL_DISTANCE = 10.0F;
    private static final float LEASH_BREAK_DISTANCE = 30.0F;

    private final SimpleFadingAnimationController simpleFade =
            new SimpleFadingAnimationController(3.0F, 3.0F);
    private final EntityModelCache animCache = new EntityModelCache();
    private int animIdx;

    @Nullable
    private UUID pendingLeashHolderUUID;
    @Nullable
    private BlockPos pendingLeashFencePos;

    public CuccitaTamedEntity(PlayMessages.SpawnEntity packet, Level level) {
        this(InvasioncoderedsweegyportModEntities.CUCCITA_TAMED.get(), level);
    }

    public CuccitaTamedEntity(EntityType<? extends CuccitaTamedEntity> type, Level level) {
        super(type, level);
        this.xpReward = 10;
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
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.0D, 9.0F, 4.0F, false));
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

    @Override
    public boolean hurt(DamageSource source, float amount) {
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
                        && !ForgeEventFactory.onAnimalTame(this, player)) {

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
    public boolean canBeLeashed(Player player) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        updateSwingTime();
        if (!level().isClientSide() && isOrderedToSit() && getTarget() != null) {
            setTarget(null);
        }
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (level().isClientSide()) {
            handleClientAnimation();
        }
    }

    private void handleClientAnimation() {
        simpleFade.transitionTo(animIdx);
        simpleFade.tick();
        if(swinging){
            animIdx = CuccitaAnimationIndex.anims_attack;
        } else if (walkAnimation.isMoving()) {
            animIdx = CuccitaAnimationIndex.anims_run;
        } else{
            animIdx = CuccitaAnimationIndex.anims_pose;
        }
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
    protected void tickLeash() {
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
        onLeashDistance(distance);
        if (distance > LEASH_BREAK_DISTANCE) {
            dropLeash(true, true);
            clearRestriction();
            return;
        }
        if (distance > LEASH_FOLLOW_DISTANCE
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
