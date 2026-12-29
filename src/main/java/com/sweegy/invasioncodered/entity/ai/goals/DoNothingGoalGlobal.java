package com.sweegy.invasioncodered.entity.ai.goals;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;

import java.util.EnumSet;

public class DoNothingGoalGlobal extends Goal {
	protected final Mob mob;

	public DoNothingGoalGlobal(Mob mob) {
		this.mob = mob;
		this.setFlags(EnumSet.of(
				Goal.Flag.MOVE,
				Goal.Flag.LOOK,
				Goal.Flag.JUMP
		));
	}

	public void start() {
		mob.getNavigation().stop();
	}

	public boolean canUse() {
		return isInAction();
	}

	public boolean canContinueToUse() {
		return isInAction();
	}

	protected boolean isInAction() {
		return true;
	}
}