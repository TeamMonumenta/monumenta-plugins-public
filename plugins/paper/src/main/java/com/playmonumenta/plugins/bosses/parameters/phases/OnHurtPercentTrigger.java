package com.playmonumenta.plugins.bosses.parameters.phases;

import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.utils.EntityUtils;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public class OnHurtPercentTrigger extends Trigger {
	public static final String IDENTIFIER = "ON_HURT_PERCENT";

	private final @Nullable ClassAbility mClassAbility;
	private final @Nullable DamageEvent.DamageType mDamageType;
	private final double mTotalDamage;
	private double mCurrentDamage = 0;


	public OnHurtPercentTrigger(double totalDamage) {
		mTotalDamage = totalDamage;
		mDamageType = null;
		mClassAbility = null;
	}

	public OnHurtPercentTrigger(DamageEvent.DamageType type, double totalDamage) {
		mTotalDamage = totalDamage;
		mDamageType = type;
		mClassAbility = null;
	}

	public OnHurtPercentTrigger(ClassAbility ability, double totalDamage) {
		mTotalDamage = totalDamage;
		mClassAbility = ability;
		mDamageType = null;
	}


	@Override
	public boolean test(LivingEntity boss) {
		return mCurrentDamage >= mTotalDamage;
	}

	@Override
	public void reset(LivingEntity boss) {
		mCurrentDamage -= mTotalDamage;
		mCurrentDamage = Math.max(0, mCurrentDamage);
	}

	@Override
	public boolean onHurt(LivingEntity boss, @Nullable LivingEntity damager, DamageEvent event) {
		double maxHealth = EntityUtils.getMaxHealth(boss);
		if (event.getAbility() == mClassAbility && mClassAbility != null) {
			mCurrentDamage += event.getFinalDamage(true) / maxHealth;
		} else if (event.getType() == mDamageType) {
			mCurrentDamage += event.getFinalDamage(true) / maxHealth;
		} else if (mClassAbility == null && mDamageType == null) {
			mCurrentDamage += event.getFinalDamage(true) / maxHealth;
		}

		return mCurrentDamage >= mTotalDamage;
	}


}
