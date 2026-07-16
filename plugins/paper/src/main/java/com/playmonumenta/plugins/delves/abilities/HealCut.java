package com.playmonumenta.plugins.delves.abilities;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityRegainHealthEvent;

public class HealCut {

	public static final String DESCRIPTION = "Healing is less effective.";
	public static final int DEFAULT_UNSAT_HEAL_RATE = 80;
	public static final int DEFAULT_SAT_HEAL_RATE = 10;

	private static final double CUT_AMOUNT = 0.3;

	public static Component[] rankDescription(int level) {
		return new Component[]{
			Component.text("Saturation no longer accelerates healing."),
			Component.text("All healing sources are reduced by " + Math.round((level - 1) * CUT_AMOUNT * 100) + "%.")
		};
	}

	public static void onHeal(EntityRegainHealthEvent event, int level) {
		if (event.getEntity() instanceof Player player) {
			if (level > 0) {
				player.setSaturatedRegenRate(DEFAULT_UNSAT_HEAL_RATE);
				event.setAmount(event.getAmount() * (1 - CUT_AMOUNT * (level - 1)));
			} else {
				player.setSaturatedRegenRate(DEFAULT_SAT_HEAL_RATE);
			}
		}
	}

	public static void onJoin(Player player, int level) {
		// If anyone wants to tweak saturated regen rate for other fun things, this code needs to be modified to account for it!
		player.setSaturatedRegenRate(level > 0 ? DEFAULT_UNSAT_HEAL_RATE : DEFAULT_SAT_HEAL_RATE);
	}

	public static void onLeave(Player player) {
		player.setSaturatedRegenRate(DEFAULT_SAT_HEAL_RATE);
	}
}
