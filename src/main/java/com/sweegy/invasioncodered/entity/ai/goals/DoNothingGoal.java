package com.sweegy.invasioncodered.entity.ai.goals;

import com.sweegy.invasioncodered.interfaces.IActionStateMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;

import java.util.EnumSet;

public class DoNothingGoal<T extends Mob & IActionStateMob> extends Goal {
	protected final T mob;

	public DoNothingGoal(T mob) {
		this.mob = mob;
		this.setFlags(EnumSet.of(//
				Goal.Flag.MOVE, //
				Goal.Flag.LOOK, //
				Goal.Flag.JUMP//
		));
	}

	public void start() {
		mob.getNavigation().stop();
	}

	public boolean canUse() {
		return mob.isInAction();
	}

	public boolean canContinueToUse() {
		return mob.isInAction();
	}
}