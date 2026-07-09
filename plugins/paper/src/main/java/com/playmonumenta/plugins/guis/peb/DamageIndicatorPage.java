package com.playmonumenta.plugins.guis.peb;

import com.playmonumenta.plugins.utils.DamageDisplayUtils;
import org.bukkit.Material;

public class DamageIndicatorPage extends PebPage {
	DamageIndicatorPage(PebGui gui) {
		super(
			gui,
			Material.IRON_SWORD,
			"Damage Indicator Options",
			"Click to choose your preferences for damage splashes and mob health in names."
		);
	}

	@Override
	protected void render() {
		super.render();

		entry(
			Material.NAME_TAG,
			"Mob Health Display",
			"Show mob health under their name tags."
		).cycle(DamageDisplayUtils.NAMETAG_SHOW_HEALTH,
			"Hidden",
			"Full",
			"Hide Name"
		).set(2, 3);

		entry(
			Material.IRON_SWORD,
			"Damage Splashes",
			"Show damage splashes when dealing damage."
		).cycle(DamageDisplayUtils.SHOW_SPLASH_SCORE, "Hidden", "Only damage amount", "Show amount and type").set(2, 5);
	}
}
