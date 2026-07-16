package com.playmonumenta.plugins.cosmetics.skills.scout.hunter;

import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkill;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class DeadeyeCS implements CosmeticSkill {

	@Override
	public ClassAbility getAbility() {
		return ClassAbility.DEADEYE;
	}

	@Override
	public Material getDisplayItem() {
		return Material.NETHER_STAR;
	}

	public void periodicTrigger(Player player) {

	}

	public void invalidate() {

	}
}
