package com.playmonumenta.plugins.bosses.bosses;

import com.destroystokyo.paper.entity.Pathfinder;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.SpellManager;
import com.playmonumenta.plugins.bosses.parameters.BossParam;
import com.playmonumenta.plugins.bosses.spells.Spell;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.plugins.utils.NmsUtils;
import com.playmonumenta.plugins.utils.VectorUtils;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class JumpCritBoss extends BossAbilityGroup {
	public static final String identityTag = "boss_jump_crit";
	public static final int detectionRange = 100;

	public static class Parameters extends BossParameters {
		@BossParam(help = "Range to the target required needed for the jump crit")
		public double RANGE = 3.5;

		@BossParam(help = "Jump velocity relative to walk speed")
		public double JUMP_VELOCITY = 1.25;
	}

	public JumpCritBoss(Plugin plugin, LivingEntity boss) {
		super(plugin, identityTag, boss);

		if (!(mBoss instanceof Mob mob)) {
			MMLog.warning(identityTag + " only works on mobs! Entity name='" + boss.getName() + "', tags=[" + String.join(",", boss.getScoreboardTags()) + "]");
			return;
		}
		Parameters p = BossParameters.getParameters(boss, identityTag, new Parameters());
		double rangeSquared = Math.max(p.RANGE * p.RANGE, 0.05);
		double bossMeleeRange = boss.getWidth() + 0.2;

		Spell spell = new Spell() {
			@Nullable
			private Pathfinder.PathResult mPathResult = null;

			@Override
			public void run() {
				Pathfinder pathfinder = mob.getPathfinder();
				LivingEntity target = mob.getTarget();
				if (target == null) {
					return;
				}
				if (!mBoss.isOnGround()) {
					return;
				}

				if (mPathResult != null) {
					pathfinder.moveTo(mPathResult);
					mPathResult = null;
				}

				double dist = target.getEyeLocation().distanceSquared(mBoss.getEyeLocation());
				if (dist > rangeSquared || dist < bossMeleeRange) {
					return;
				}
				@Nullable
				Pathfinder.PathResult currentPath = pathfinder.getCurrentPath();
				if (currentPath == null) {
					return;
				}
				@Nullable
				Location point = currentPath.getFinalPoint();
				if (point == null) {
					return;
				}

				Vector dir = LocationUtils.getDirectionTo(target.getLocation(), mBoss.getLocation());
				double speed = Math.max(EntityUtils.getAttributeOrDefault(mBoss, Attribute.GENERIC_MOVEMENT_SPEED, 0), mob.getForwardsMovement());
				mBoss.setVelocity(new Vector(
					dir.getX() * p.JUMP_VELOCITY * speed,
					NmsUtils.getVersionAdapter().getJumpVelocity(mBoss),
					dir.getZ() * p.JUMP_VELOCITY * speed
				));
				double[] yawPitch = VectorUtils.vectorToRotation(dir);
				boss.setRotation((float) yawPitch[0], (float) yawPitch[1]);

				mPathResult = pathfinder.getCurrentPath();
				pathfinder.stopPathfinding();
			}

			@Override
			public int cooldownTicks() {
				return 0;
			}
		};
		super.constructBoss(SpellManager.EMPTY, List.of(spell), detectionRange, null, 10);
	}
}
