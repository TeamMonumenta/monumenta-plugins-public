package com.playmonumenta.plugins.bosses.bosses;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.SpellManager;
import com.playmonumenta.plugins.bosses.parameters.BossParam;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.EntityUtils;
import java.util.Collections;
import java.util.List;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDeathEvent;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.bosses.bosses.CoordinatedAttackBoss.IGNORE_TAG;
import static com.playmonumenta.plugins.bosses.bosses.CoordinatedAttackBoss.coordinateAttack;

public class CoordinatedAttackOnDeathBoss extends BossAbilityGroup {

	public static final String identityTag = "boss_coordinatedattackondeath";

	public static class Parameters extends BossParameters {
		@BossParam(help = "detection range of the ability")
		public int DETECTION = 40;
		@BossParam(help = "mobs closer than X blocks to the player will not be flung")
		public double PLAYER_RADIUS = 5;
		@BossParam(help = "mobs more than X blocks from the mob will not be flung")
		public double MOB_RADIUS = 40;
		@BossParam(help = "color the selected mobs will glow before jumping")
		public String COLOR = "gold";
		@BossParam(help = "delay before the selected mobs jump")
		public int WINDUP = 20;
		@BossParam(help = "maximum number of mobs that can be launched")
		public int AFFECTED_MOB_CAP = 4;
	}

	private final Parameters mParam;

	public CoordinatedAttackOnDeathBoss(Plugin plugin, LivingEntity boss) {
		super(plugin, identityTag, boss);

		mParam = Parameters.getParameters(boss, identityTag, new Parameters());
		super.constructBoss(SpellManager.EMPTY, Collections.emptyList(), -1, null);
	}

	@Override
	public void death(@Nullable EntityDeathEvent event) {
		if (event != null) {
			LivingEntity boss = event.getEntity();
			LivingEntity target = ((Mob) boss).getTarget();
			if (target == null) {
				target = mBoss.getKiller();
			}
			if (target instanceof Player playerTarget) {
				if (playerTarget.isDead() || !playerTarget.isOnline()) {
					return;
				}

				World world = mBoss.getWorld();
				Location targetLoc = target.getLocation();

				List<LivingEntity> mobs;
				mobs = EntityUtils.getNearbyMobs(mBoss.getLocation(), mParam.MOB_RADIUS);
				List<LivingEntity> closemobs;
				closemobs = EntityUtils.getNearbyMobs(targetLoc, mParam.PLAYER_RADIUS);
				mobs.removeIf(mob -> mob.getScoreboardTags().contains(IGNORE_TAG));
				mobs.removeAll(closemobs);
				Collections.shuffle(mobs);
				NamedTextColor color = NamedTextColor.NAMES.valueOr(mParam.COLOR, NamedTextColor.RED);
				int i = coordinateAttack(mPlugin, boss, playerTarget, mobs, color, mParam.WINDUP, mParam.AFFECTED_MOB_CAP);

				if (i > 0) {
					// Only show the effects if any mobs were valid to launch
					new PartialParticle(Particle.VILLAGER_ANGRY, mBoss.getEyeLocation(), 8, 0.3, 0.3, 0.3, 0).spawnAsEntityActive(mBoss);

					world.playSound(targetLoc, Sound.EVENT_RAID_HORN, SoundCategory.HOSTILE, 50f, 1.5f);
					new PartialParticle(Particle.VILLAGER_ANGRY, targetLoc, 20, 1, 0, 1, 0).spawnAsEntityActive(mBoss);
					new PartialParticle(Particle.SPELL_WITCH, targetLoc, 20, 1, 0.5, 1, 0).spawnAsEntityActive(mBoss);
				}
			}
		}
	}
}
