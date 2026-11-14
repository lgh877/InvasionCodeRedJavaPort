package com.sweegy.invasioncodered.entity.ravager_hunter.actions;

import com.sweegy.invasioncodered.client.model.animations.indices.RavagerHunterAnimationIndex;
import com.sweegy.invasioncodered.entity.ravager_hunter.RavagerHunterEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.LevelAccessor;

public class RavagerHunterBowAttackAction {
    private RavagerHunterBowAttackAction() {}

    public static void execute(LevelAccessor world, RavagerHunterEntity mob, double x, double y, double z) {
        int actionTicks = mob.actionTicks++;
        mob.setDeltaMovement(
                mob.getDeltaMovement().x * 0.5,
                mob.getDeltaMovement().y > 0 ? mob.getDeltaMovement().y * 0.5 : mob.getDeltaMovement().y,
                mob.getDeltaMovement().z * 0.5
        );
        if (actionTicks < 10) {
            LivingEntity target = mob.getTarget();
            if (target != null && target.isAlive()) {
                mob.getLookControl().setLookAt(target, 60.0F, 60.0F);
            }
        }else{
            LivingEntity target = mob.getTarget();
            if (target != null && target.isAlive()) {
                mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
        }
        if (actionTicks == 0) {
            mob.setInAction(true);
            mob.startUsingItem(ProjectileUtil.getWeaponHoldingHand(mob, item -> item instanceof ProjectileWeaponItem));
        } else if (actionTicks == 20) {
            LivingEntity target = mob.getTarget();
            mob.stopUsingItem();
            if (target != null && target.isAlive()) {
//                Arrow arrow = new Arrow(mob.level(), mob);
//                arrow.setBaseDamage(4.0D);
//                arrow.setKnockback(1);
//                double dx = target.getX() - mob.getX();
//                double dy = target.getY(0.3333333333D) - arrow.getY();
//                double dz = target.getZ() - mob.getZ();
//                double horizontal = Math.sqrt(dx * dx + dz * dz);
//                arrow.shoot(dx, dy + horizontal * 0.2D, dz, 1.6F, 8.0F);
//                mob.level().addFreshEntity(arrow);
//                mob.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 1.0F);
                ItemStack itemstack = mob.getProjectile(mob.getItemInHand(ProjectileUtil.getWeaponHoldingHand(mob, item -> item instanceof net.minecraft.world.item.BowItem)));
                AbstractArrow abstractarrow = ProjectileUtil.getMobArrow(mob, itemstack, BowItem.getPowerForTime(20));
                abstractarrow.setPos(mob.position().add(0,mob.getBbWidth()*1.642,0));
                if (mob.getMainHandItem().getItem() instanceof net.minecraft.world.item.BowItem)
                    abstractarrow = ((net.minecraft.world.item.BowItem)mob.getMainHandItem().getItem()).customArrow(abstractarrow);
                double dx = target.getX() - mob.getX();
                double dy = target.getY(0.3333333333D) - abstractarrow.getY();
                double dz = target.getZ() - mob.getZ();
                double horizontal = Math.sqrt(dx * dx + dz * dz);
                abstractarrow.shoot(dx, dy + horizontal * 0.2D, dz, 1.6F, 8.0F);
                mob.level().addFreshEntity(abstractarrow);
                mob.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 1.0F);
            }
        } else if (actionTicks > 24) {
            mob.setInAction(false);
            mob.setActionState(RavagerHunterAnimationIndex.anims_bowwalk);
        }
    }
}
