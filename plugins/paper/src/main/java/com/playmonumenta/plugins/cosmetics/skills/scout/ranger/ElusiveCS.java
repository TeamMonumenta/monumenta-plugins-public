package com.playmonumenta.plugins.cosmetics.skills.scout.ranger;

import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkill;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ElusiveCS implements CosmeticSkill {

	@Override
	public ClassAbility getAbility() {
		return ClassAbility.ELUSIVE;
	}

	@Override
	public Material getDisplayItem() {
		return Material.PHANTOM_MEMBRANE;
	}

	public void stacks(Player player, int stacks) {

	}

	public void periodicTrigger(Player player) {

	}

	public void invalidate() {

	}
}
