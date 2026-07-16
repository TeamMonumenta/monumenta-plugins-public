package com.playmonumenta.plugins.abilities.cleric.paladin;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.abilities.cleric.Crusade;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.classes.PlayerSpec;
import com.playmonumenta.plugins.effects.PercentKnockbackResist;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WHITE;

public class Unwavering extends Ability {
	public static final double KBR_INCREMENT = 0.08;
	public static final double MAX_KBR = 0.4;
	public static final double RADIUS = 8;
	private static final String SOURCE = "UnwaveringKBR";

	public static final AbilityInfo<Unwavering> INFO =
		new AbilityInfo<>(Unwavering.class, "Unwavering", Unwavering::new)
			.linkedSpell(ClassAbility.UNWAVERING)
			.description(getDescription())
			.displayItem(Material.GOLDEN_CHESTPLATE)
			.canUse(player -> PlayerSpec.getPlayerSpec(player) == PlayerSpec.PALADIN);

	private final double mKBRIncrement;
	private final double mMaxKBR;
	private final double mRadius;

	public Unwavering(final Plugin plugin, final Player player) {
		super(plugin, player, INFO);
		mKBRIncrement = KBR_INCREMENT;
		mMaxKBR = MAX_KBR;
		mRadius = RADIUS;
	}

	@Override
	public void periodicTrigger(boolean twoHertz, boolean oneSecond, int ticks) {
		if (twoHertz) {
			List<LivingEntity> heretics = EntityUtils.getNearbyMobs(mPlayer.getLocation(), mRadius)
				.stream()
				.filter(Crusade::enemyTriggersAbilities)
				.filter(e -> !ScoreboardUtils.checkTag(e, AbilityUtils.IGNORE_TAG))
				.toList();
			if (!heretics.isEmpty()) {
				mPlugin.mEffectManager.addEffect(mPlayer, SOURCE, new PercentKnockbackResist(19, Math.min(mMaxKBR, mKBRIncrement * heretics.size()), SOURCE).displaysTime(false));
			}
		}
	}

	public static Description<Unwavering> getDescription() {
		return new FormattedDescriptionBuilder<>(() -> INFO)
			.addLine("You gain +%p *Knockback Resistance* per").styles(WHITE)
				.statValues(stat(a -> a.mKBRIncrement, KBR_INCREMENT))
			.addLine("*Heretic* within %d blocks, up to +%p.").styles(DescriptionUtils.CLERIC_HERETIC)
				.statValues(
					stat(a -> a.mRadius, RADIUS),
					stat(a -> a.mMaxKBR, MAX_KBR));
	}
}
