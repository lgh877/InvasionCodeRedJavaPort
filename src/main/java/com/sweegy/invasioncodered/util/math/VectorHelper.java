

package com.sweegy.invasioncodered.util.math;

import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;

public class VectorHelper {
	public static Vec3 calculateViewVector(float xRot, float yRot) {
		float f = xRot * (Mth.PI / 180F);
		float f1 = -yRot * (Mth.PI / 180F);
		float f2 = Mth.cos(f1);
		float f3 = Mth.sin(f1);
		float f4 = Mth.cos(f);
		float f5 = Mth.sin(f);
		return new Vec3((double) (f3 * f4), (double) (-f5), (double) (f2 * f4));
	}

	public static Vec3 calculateFlatViewVector(float yRot) {
		float f1 = -yRot * (Mth.PI / 180F);
		float f2 = Mth.cos(f1);
		float f3 = Mth.sin(f1);
		return new Vec3((double) f3, 0, (double) f2);
	}

	public static double getRequiredVelocityFlat(double d, int n, double f) {
		double S = (1 - Math.pow(f, n)) / (1 - f);
		return d / S;
	}

	public static double getRequiredVelocity(double d, int n, double f, double g) {
		double S = (1 - Math.pow(f, n)) / (1 - f);
		double v_term = (-g * f) / (1 - f);
		double gravityDist = v_term * (n - S / f);
		return (d - gravityDist) / S;
	}

	public static Vec3 getLightweightVelocity(double d, double dy, double targetS, double f, double g, int maxIter) {
		double Sn = 0;
		double Gn = 0;
		double fn = 1.0;
		double bestVx = 0;
		double bestVy = 0;
		double minDiff = Double.MAX_VALUE;
		for (int n = 1; n < maxIter; n++) {
			fn *= f;
			Sn += fn;
			if (n > 1) {
				Gn += (1 - fn / f) / (1 - f) * g;
			}
			double vx = d / Sn;
			double vy = (dy + Gn) / Sn;
			double currentS = Math.sqrt(vx * vx + vy * vy);
			double diff = Math.abs(currentS - targetS);
			if (diff < minDiff) {
				minDiff = diff;
				bestVx = vx;
				bestVy = vy;
			}
			if (currentS < targetS) {
				break;
			}
		}
		return new Vec3(bestVx, bestVy, 0);
	}

	public static Vec3 getRequiredAcceleration(int accelTime, Vec3 target, int n, double f) {
		double simX = 0, simY = 0, simZ = 0;
		double divisor = 0;
		double unitDist = 0;
		double unitVel = 0;
		for (int i = 0; i < n; i++) {
			unitVel *= f;
			if (i < accelTime)
				unitVel += 1.0;
			unitDist += unitVel;
		}

		double reqX = target.x - simX;
		double reqY = target.y - simY;
		double reqZ = target.z - simZ;
		return new Vec3(reqX / unitDist, reqY / unitDist, reqZ / unitDist);
	}

	public static Vec3 getRequiredAcceleration(int accelTime, Vec3 target, int n, double f, Vec3 currentVel) {
		double simX = 0, simY = 0, simZ = 0;
		double vX = currentVel.x, vY = currentVel.y, vZ = currentVel.z;
		double divisor = 0;
		for (int i = 0; i < n; i++) {
			vX *= f;
			vY *= f;
			vZ *= f;
			simX += vX;
			simY += vY;
			simZ += vZ;
		}
		double unitDist = 0;
		double unitVel = 0;
		for (int i = 0; i < n; i++) {
			unitVel *= f;
			if (i < accelTime)
				unitVel += 1.0;
			unitDist += unitVel;
		}

		double reqX = target.x - simX;
		double reqY = target.y - simY;
		double reqZ = target.z - simZ;
		return new Vec3(reqX / unitDist, reqY / unitDist, reqZ / unitDist);
	}

	public static Vec3 getRequiredAcceleration(int accelTime, Vec3 target, int n, double f1, double f2) {
		double simX = 0, simY = 0, simZ = 0;
		double unitDistXZ = 0;
		double unitVelXZ = 0;
		for (int i = 0; i < n; i++) {
			unitVelXZ *= f1;
			if (i < accelTime)
				unitVelXZ += 1.0;
			unitDistXZ += unitVelXZ;
		}

		double unitDistY = 0;
		double unitVelY = 0;
		for (int i = 0; i < n; i++) {
			unitVelY *= f2;
			if (i < accelTime)
				unitVelY += 1.0;
			unitDistY += unitVelY;
		}

		double reqX = target.x - simX;
		double reqY = target.y - simY;
		double reqZ = target.z - simZ;
		return new Vec3(reqX / unitDistXZ, reqY / unitDistY, reqZ / unitDistXZ);
	}

	public static Vec3 getRequiredAcceleration(int accelTime, Vec3 target, int n, double f1, double f2, Vec3 currentVel) {
		double simX = 0, simY = 0, simZ = 0;
		double vX = currentVel.x, vY = currentVel.y, vZ = currentVel.z;
		for (int i = 0; i < n; i++) {
			vX *= f1;
			vY *= f2;
			vZ *= f1;
			simX += vX;
			simY += vY;
			simZ += vZ;
		}
		double unitDistXZ = 0;
		double unitVelXZ = 0;
		for (int i = 0; i < n; i++) {
			unitVelXZ *= f1;
			if (i < accelTime)
				unitVelXZ += 1.0;
			unitDistXZ += unitVelXZ;
		}

		double unitDistY = 0;
		double unitVelY = 0;
		for (int i = 0; i < n; i++) {
			unitVelY *= f2;
			if (i < accelTime)
				unitVelY += 1.0;
			unitDistY += unitVelY;
		}

		double reqX = target.x - simX;
		double reqY = target.y - simY;
		double reqZ = target.z - simZ;
		return new Vec3(reqX / unitDistXZ, reqY / unitDistY, reqZ / unitDistXZ);
	}
}