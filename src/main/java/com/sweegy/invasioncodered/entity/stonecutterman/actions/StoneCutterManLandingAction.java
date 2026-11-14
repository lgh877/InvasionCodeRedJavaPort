package com.sweegy.invasioncodered.entity.stonecutterman.actions;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import com.sweegy.invasioncodered.util.ServerLevelRelatedUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class StoneCutterManLandingAction {

    private static final int LANDING_DURATION = 14;

    public static void execute(
            LevelAccessor world,
            StoneCutterManEntity mob,
            double x, double y, double z
    ) {
        int actionTicks = mob.actionTicks++;

        if (actionTicks == 0) {
            mob.setInAction(true);
            mob.setStopLegAnim(true);
            mob.setAnimSpeed(1);

            mob.addEffect(new MobEffectInstance(
                    MobEffects.DAMAGE_RESISTANCE,
                    80,
                    1,
                    false,
                    false
            ));

            Vec3 movement = mob.getDeltaMovement();

            mob.setDeltaMovement(
                    movement.x * 0.1D,
                    movement.y,
                    movement.z * 0.1D
            );

            mob.hasImpulse = true;
        }

        if (actionTicks < LANDING_DURATION) {
            attack(mob);
            ServerLevelRelatedUtils.sendParticles(
                    (ServerLevel) world,
                    InvasioncoderedsweegyportModParticleTypes.STONE_CUTTER_LAND.get(),
                    mob.getX(), mob.getEyeY(), mob.getZ(),
                    30, 0,0, 0, 1);
        } else {
            finish(mob);
        }
    }

    private static void attack(StoneCutterManEntity mob) {
        float attackDamage =
                (float) mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * mob.getDamageMultiplier();
        AABB area = mob.getBoundingBox().inflate(
                mob.getBbWidth() * 2,
                0.25D,
                mob.getBbWidth() * 2
        );

        List<LivingEntity> targets =
                mob.level().getEntitiesOfClass(
                        LivingEntity.class,
                        area,
                        entity -> entity != mob && entity.isAlive()
                );

        for (LivingEntity target : targets) {
            double dx = target.getX() - mob.getX();
            double dz = target.getZ() - mob.getZ();

            if (dx * dx + dz * dz
                    > mob.getBbWidth() * 2 * mob.getBbWidth() * 2) {
                continue;
            }

            target.invulnerableTime = 0;

            target.hurt(
                    mob.damageSources().mobAttack(mob),
                    attackDamage
            );
        }
    }

    private static void finish(StoneCutterManEntity mob) {
        mob.setInAction(false);
        mob.setActionState(0);
    }
}