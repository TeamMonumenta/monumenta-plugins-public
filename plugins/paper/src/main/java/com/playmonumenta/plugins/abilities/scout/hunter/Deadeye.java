package com.playmonumenta.plugins.abilities.scout.hunter;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.classes.PlayerSpec;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.scout.hunter.DeadeyeCS;
import com.playmonumenta.plugins.events.DamageEvent;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;

public class Deadeye extends Ability {
	private static final double DAMAGE_BONUS = 0.02;
	private static final int MAX_DISTANCE = 25;

	public static final AbilityInfo<Deadeye> INFO =
		new AbilityInfo<>(Deadeye.class, "Deadeye", Deadeye::new)
			.linkedSpell(ClassAbility.DEADEYE)
			.description(getDescription())
			.displayItem(Material.FERMENTED_SPIDER_EYE)
			.canUse(player -> PlayerSpec.getPlayerSpec(player) == PlayerSpec.HUNTER);

	private final double mDamageBonusPerBlock;
	private final int mMaxDistance;
	private final DeadeyeCS mCosmetic;

	public Deadeye(Plugin plugin, Player player) {
		super(plugin, player, INFO);
		mDamageBonusPerBlock = DAMAGE_BONUS;
		mMaxDistance = MAX_DISTANCE;
		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(mPlayer, new DeadeyeCS());
	}

	@Override
	public boolean onDamage(DamageEvent event, LivingEntity enemy) {
		double distance = mPlayer.getLocation().distance(enemy.getLocation());
		double dmgBoost = mDamageBonusPerBlock * Math.min(distance, mMaxDistance);

		if (ClassAbility.PREDATOR_STRIKE.equals(event.getAbility())) {
			dmgBoost *= 2;
		}

		dmgBoost += 1;

		event.updateDamageWithMultiplier(dmgBoost, DamageEvent.DamageType.getAllProjectileTypes());

		return false;
	}

	@Override
	public void periodicTrigger(boolean twoHertz, boolean oneSecond, int ticks) {
		mCosmetic.periodicTrigger(mPlayer);
	}

	@Override
	public void invalidate() {
		mCosmetic.invalidate();
	}

	public static Description<Deadeye> getDescription() {
		return new FormattedDescriptionBuilder<>(() -> INFO)
			.addLine("Deal an additional %p (p) per block")
			.statValues(stat(a -> a.mDamageBonusPerBlock, DAMAGE_BONUS))
			.addLine("distance to the mob, up to %d block scaling.")
			.statValues(stat(a -> a.mMaxDistance, MAX_DISTANCE))
			.addLine("*Predator Strike* gains double the damage bonus.").styles(UNDERLINED);
	}
}
