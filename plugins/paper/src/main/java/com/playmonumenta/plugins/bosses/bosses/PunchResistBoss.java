package com.playmonumenta.plugins.bosses.bosses;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.SpellManager;
import java.util.Collections;
import org.bukkit.entity.LivingEntity;

public class PunchResistBoss extends BossAbilityGroup {
	public static final String identityTag = "boss_punchresist";

	public PunchResistBoss(Plugin plugin, LivingEntity boss) {
		super(plugin, identityTag, boss);
		super.constructBoss(SpellManager.EMPTY, Collections.emptyList(), 0, null);
	}
}
