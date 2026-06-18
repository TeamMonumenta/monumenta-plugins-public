package com.playmonumenta.plugins.bosses.bosses;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.parameters.BossParam;
import com.playmonumenta.plugins.effects.PercentSpeed;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Pose;

public class SneakBoss extends BossAbilityGroup {
	public static final String identityTag = "boss_player_sneak";
	private static final String SLOW_SOURCE = "SneakBossSlow";

	public static class Parameters extends BossParameters {
		@BossParam(help = "How much slowness to apply when sneaking")
		public double SLOW = 0.5;
	}

	public SneakBoss(Plugin plugin, LivingEntity boss) {
		super(plugin, identityTag, boss);

		Parameters parameters = BossParameters.getParameters(boss, identityTag, new Parameters());
		boss.setPose(Pose.SNEAKING);
		plugin.mEffectManager.addEffect(boss, SLOW_SOURCE, new PercentSpeed(999999999, -parameters.SLOW, SLOW_SOURCE));
	}


	@Override
	public void unload(UnloadReason reason) {
		super.unload(reason);
		if (reason.entityStillValid()) {
			mBoss.setPose(Pose.STANDING);
		}
		mPlugin.mEffectManager.clearEffects(mBoss, SLOW_SOURCE);
	}
}
