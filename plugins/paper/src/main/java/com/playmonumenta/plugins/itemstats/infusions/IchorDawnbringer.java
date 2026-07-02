package com.playmonumenta.plugins.itemstats.infusions;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.effects.IchorCooldown;
import com.playmonumenta.plugins.effects.IchorDawnEffect;
import com.playmonumenta.plugins.itemstats.Infusion;
import com.playmonumenta.plugins.itemstats.enums.InfusionType;
import com.playmonumenta.plugins.itemstats.enums.StatPriority;
import com.playmonumenta.plugins.listeners.IchorListener;
import com.playmonumenta.plugins.utils.PlayerUtils;
import com.playmonumenta.plugins.utils.StringUtils;
import java.util.Comparator;
import java.util.List;
import org.apache.commons.math3.util.FastMath;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerItemConsumeEvent;

public class IchorDawnbringer implements Infusion {
	private static final int COOLDOWN = 20 * 20;
	private static final String ICHOR_DAWNBRINGER_COOLDOWN = IchorListener.ITEM_NAME + " - Dawnbringer";
	private static final int RANGE = 10;
	private static final double HEALING = 0.1;
	private static final int PLAYER_CAP = 3;
	private static final int BUFF_DURATION = 5 * 20;
	private static final String EFFECT = "IchorDawnHealingEffect";
	public static final String DESCRIPTION = String.format("You and up to %s other players within %s blocks gain %s%% healing rate for %s seconds, halved when taking damage. Cooldown: %s seconds.",
		PLAYER_CAP,
		RANGE,
		StringUtils.multiplierToPercentage(HEALING),
		StringUtils.ticksToSeconds(BUFF_DURATION),
		StringUtils.ticksToSeconds(COOLDOWN)
	);

	@Override
	public InfusionType getInfusionType() {
		return InfusionType.ICHOR_DAWNBRINGER;
	}

	@Override
	public StatPriority getPriorityAmount() {
		return StatPriority.BEFORE_DEFAULT;
	}

	@Override
	public String getName() {
		return IchorListener.ITEM_NAME + " - Dawnbringer";
	}

	@Override
	public void onConsume(Plugin plugin, Player player, double value, PlayerItemConsumeEvent event) {
		int adjustedCooldown = Refresh.reduceCooldown(plugin, player, COOLDOWN);
		if (plugin.mEffectManager.hasEffect(player, ICHOR_DAWNBRINGER_COOLDOWN)) {
			return;
		}
		plugin.mEffectManager.addEffect(player, ICHOR_DAWNBRINGER_COOLDOWN, new IchorCooldown(adjustedCooldown, ICHOR_DAWNBRINGER_COOLDOWN));
		ichorDawnbringer(plugin, player, 1);
	}

	public static void ichorDawnbringer(Plugin plugin, Player player, double multiplier) {
		int adjustedBuffDuration = (int) (Quench.getDurationScaling(plugin, player) * BUFF_DURATION);
		double healingBuff = HEALING * multiplier;
		List<Player> playersInRange = PlayerUtils.playersInRange(player.getLocation(), RANGE, true);
		Location loc = player.getLocation();
		playersInRange.sort(Comparator.comparing(p -> p.getLocation().distance(loc)));
		int count = playersInRange.size();
		for (int i = 0; i < FastMath.min(count, PLAYER_CAP + 1); i++) {
			plugin.mEffectManager.addEffect(playersInRange.get(i), EFFECT, new IchorDawnEffect(player, adjustedBuffDuration, healingBuff));
		}
	}
}
