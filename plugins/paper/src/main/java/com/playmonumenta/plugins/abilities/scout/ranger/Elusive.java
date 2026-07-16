package com.playmonumenta.plugins.abilities.scout.ranger;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.classes.PlayerSpec;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.scout.ranger.ElusiveCS;
import com.playmonumenta.plugins.events.AbilityCastEvent;
import com.playmonumenta.plugins.events.DamageEvent;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WHITE;

public class Elusive extends Ability {
	private static final double DAMAGE_REDUCTION = 0.025;
	private static final int MAX_STACKS = 4;

	public static final AbilityInfo<Elusive> INFO =
		new AbilityInfo<>(Elusive.class, "Elusive", Elusive::new)
			.linkedSpell(ClassAbility.ELUSIVE)
			.description(getDescription())
			.displayItem(Material.PHANTOM_MEMBRANE)
			.canUse(player -> PlayerSpec.getPlayerSpec(player) == PlayerSpec.RANGER);

	private final double mDR;
	private final int mMaxStacks;
	private final ElusiveCS mCosmetic;

	private int mStacks;

	public Elusive(Plugin plugin, Player player) {
		super(plugin, player, INFO);
		mDR = DAMAGE_REDUCTION;
		mMaxStacks = MAX_STACKS;
		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(mPlayer, new ElusiveCS());
	}

	@Override
	public void onHurt(DamageEvent event, @Nullable Entity damager, @Nullable LivingEntity source) {
		if (mStacks < 1 || !event.getType().isDefendable()) {
			return;
		}

		double dmgReduction = 1 - mDR * mStacks;

		mStacks = 0;
		mCosmetic.stacks(mPlayer, mStacks);

		event.setBaseDamage(event.getBaseDamage() * dmgReduction);
	}

	@Override
	public boolean abilityCastEvent(AbilityCastEvent event) {
		ClassAbility ability = event.getSpell();

		if (ability != null &&
			!ability.equals(ClassAbility.SWIFTNESS) && !ability.equals(ClassAbility.GALE_SHOT)) {
			mStacks = Math.min(++mStacks, mMaxStacks);
			mCosmetic.stacks(mPlayer, mStacks);
		}

		return true;
	}

	@Override
	public void periodicTrigger(boolean twoHertz, boolean oneSecond, int ticks) {
		mCosmetic.periodicTrigger(mPlayer);
	}

	@Override
	public void invalidate() {
		mCosmetic.invalidate();
	}

	public static Description<Elusive> getDescription() {
		return new FormattedDescriptionBuilder<>(() -> INFO)
			.addLine("Gain +%p *Resistance* against the next").styles(WHITE)
			.statValues(stat(a -> a.mDR, DAMAGE_REDUCTION))
			.addLine("hit taken per ability used, up to %d stacks.")
				.statValues(stat(a -> a.mMaxStacks, MAX_STACKS));
	}
}
