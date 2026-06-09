package com.playmonumenta.plugins.abilities.cleric;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.classes.PlayerClass;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.cleric.CrusadeCS;
import com.playmonumenta.plugins.effects.CrusadeTag;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;

public class Crusade extends Ability {
	public static final int TAG_DURATION = 10 * 20;
	public static final String CHARM_DURATION = "Crusade Duration";

	public static final AbilityInfo<Crusade> INFO =
		new AbilityInfo<>(Crusade.class, "Crusade", Crusade::new)
			.linkedSpell(ClassAbility.CRUSADE)
			.description(getDescription())
			.canUse(player -> PlayerClass.getPlayerClass(player) == PlayerClass.CLERIC)
			.displayItem(Material.WOODEN_SWORD);

	private final int mDuration;
	public final CrusadeCS mCosmetic;

	public Crusade(Plugin plugin, Player player) {
		super(plugin, player, INFO);
		mDuration = CharmManager.getDuration(mPlayer, CHARM_DURATION, TAG_DURATION);

		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new CrusadeCS());
	}

	@Override
	public boolean onDamage(DamageEvent event, LivingEntity enemy) {
		if (event.getAbility() == null || event.getAbility().isFake()) {
			return false;
		}
		addCrusadeTag(enemy);

		return false;
	}

	public static boolean enemyTriggersAbilities(LivingEntity enemy) {
		return EntityUtils.isUndead(enemy) || EntityUtils.isHumanlike(enemy) || Plugin.getInstance().mEffectManager.hasEffect(enemy, CrusadeTag.class);
	}

	private void addCrusadeTag(LivingEntity enemy) {
		if (!EntityUtils.isUndead(enemy) && !EntityUtils.isHumanlike(enemy)) {
			mPlugin.mEffectManager.addEffect(enemy, "CrusadeTag", new CrusadeTag(mDuration, mCosmetic));
		}
	}

	public static void addCrusadeTag(LivingEntity enemy, @Nullable Crusade crusade) {
		if (crusade == null) {
			return;
		}
		crusade.addCrusadeTag(enemy);
	}

	public static Description<Crusade> getDescription() {
		return new FormattedDescriptionBuilder<>(() -> INFO)
			.addLine("After being damaged or debuffed by one")
			.addLine("of your abilities, any mob will be treated")
			.addLine("as a *Heretic* for %t.").styles(DescriptionUtils.CLERIC_HERETIC)
				.statValues(stat(a -> a.mDuration, TAG_DURATION));
	}
}
