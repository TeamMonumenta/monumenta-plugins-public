package com.playmonumenta.plugins.itemstats.infusions;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.effects.IchorCooldown;
import com.playmonumenta.plugins.effects.InnateEnchantEffect;
import com.playmonumenta.plugins.itemstats.Infusion;
import com.playmonumenta.plugins.itemstats.enums.EnchantmentType;
import com.playmonumenta.plugins.itemstats.enums.InfusionType;
import com.playmonumenta.plugins.itemstats.enums.StatPriority;
import com.playmonumenta.plugins.listeners.IchorListener;
import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.StringUtils;
import java.util.List;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.util.Vector;

public class IchorShadowdancer implements Infusion {
	private static final int COOLDOWN = 20 * 20;
	private static final String ICHOR_SHADOWDANCER_COOLDOWN = IchorListener.ITEM_NAME + " - Shadowdancer";
	private static final int MOB_REQ = 3;
	private static final double RANGE = 7;
	private static final double TECHNIQUE_LVL = 1;
	private static final int TECHNIQUE_DURATION = 16 * 20;
	private static final double FIRST_STRIKE_LVL = 1;
	private static final int FIRST_STRIKE_DURATION = 10 * 20;
	private static final String TECHNIQUE_EFFECT = "IchorShadowTechniqueEffect";
	private static final String FIRST_STRIKE_EFFECT = "IchorShadowFirstStrikeEffect";
	public static final String DESCRIPTION = String.format("If there are %s mobs or any Elite/Boss mobs within %s blocks, gain Technique %s innately for %s seconds, otherwise gain First Strike %s innately for %s seconds. Cooldown: %s seconds.",
		MOB_REQ,
		RANGE,
		(int) TECHNIQUE_LVL,
		StringUtils.ticksToSeconds(TECHNIQUE_DURATION),
		(int) FIRST_STRIKE_LVL,
		StringUtils.ticksToSeconds(FIRST_STRIKE_DURATION),
		StringUtils.ticksToSeconds(COOLDOWN)
	);

	@Override
	public InfusionType getInfusionType() {
		return InfusionType.ICHOR_SHADOWDANCER;
	}

	@Override
	public String getName() {
		return IchorListener.ITEM_NAME + " - Shadowdancer";
	}

	// Want it to run before healing enchants/infusions i.e. kapple.
	@Override
	public StatPriority getPriorityAmount() {
		return StatPriority.BEFORE_DEFAULT;
	}

	@Override
	public void onConsume(Plugin plugin, Player player, double value, PlayerItemConsumeEvent event) {
		int adjustedCooldown = Refresh.reduceCooldown(plugin, player, COOLDOWN);
		if (plugin.mEffectManager.hasEffect(player, ICHOR_SHADOWDANCER_COOLDOWN)) {
			return;
		}
		plugin.mEffectManager.addEffect(player, ICHOR_SHADOWDANCER_COOLDOWN, new IchorCooldown(adjustedCooldown, ICHOR_SHADOWDANCER_COOLDOWN));
		ichorShadowdancer(plugin, player, 1);
	}

	public static void ichorShadowdancer(Plugin plugin, Player player, double multiplier) {
		List<LivingEntity> nearbyMobs = EntityUtils.getNearbyMobs(player.getLocation(), RANGE);
		if (nearbyMobs.size() >= MOB_REQ || nearbyMobs.stream().anyMatch(e -> EntityUtils.isElite(e) || EntityUtils.isBoss(e))) {
			int adjustedEffectDuration = (int) (Quench.getDurationScaling(plugin, player) * TECHNIQUE_DURATION);
			plugin.mEffectManager.addEffect(player, TECHNIQUE_EFFECT,
				new InnateEnchantEffect(adjustedEffectDuration, EnchantmentType.TECHNIQUE.getItemStat(), TECHNIQUE_LVL * multiplier, false));
		} else {
			int adjustedEffectDuration = (int) (Quench.getDurationScaling(plugin, player) * FIRST_STRIKE_DURATION);
			plugin.mEffectManager.addEffect(player, FIRST_STRIKE_EFFECT,
				new InnateEnchantEffect(adjustedEffectDuration, EnchantmentType.FIRST_STRIKE.getItemStat(), FIRST_STRIKE_LVL * multiplier, false));
		}

		new PPCircle(Particle.REDSTONE, player.getLocation().add(new Vector(0, player.getHeight() + 0.3, 0)), 1).ringMode(true).count(15).data(new Particle.DustOptions(Color.fromRGB(60, 60, 60), 1.1f)).spawnAsPlayerPassive(player);
		player.playSound(player.getLocation(), Sound.ENTITY_WARDEN_ATTACK_IMPACT, SoundCategory.PLAYERS, 1f, 0.9f);
	}
}
