package com.playmonumenta.plugins.cosmetics.skills.scout.ranger;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.particle.PPLine;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.ParticleUtils;
import com.playmonumenta.plugins.utils.PlayerUtils;
import com.playmonumenta.plugins.utils.VectorUtils;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class TurboJetpackCS extends TacticalManeuverCS {

	public static final String NAME = "Turbo Jetpack";

	private static final Color COLOR = Color.fromRGB(255, 153, 51);
	private static final Particle.DustTransition TRANSITION = new Particle.DustTransition(COLOR, Color.fromRGB(96, 24, 12), 1.4f);

	@Override
	public Material getDisplayItem() {
		return Material.ELYTRA;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void maneuverStartEffect(World world, Player player, Vector dir) {
		Location loc = player.getLocation();
		world.playSound(loc, Sound.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 1.2f, 0.75f);
		world.playSound(loc, Sound.ENTITY_BREEZE_IDLE_AIR, SoundCategory.PLAYERS, 1.2f, 0.75f);
		world.playSound(loc, Sound.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.6f, 0.75f);
		world.playSound(loc, Sound.ENTITY_BAT_TAKEOFF, SoundCategory.PLAYERS, 0.7f, 1.2f);
		world.playSound(loc, Sound.ENTITY_BREEZE_JUMP, SoundCategory.PLAYERS, 1.3f, 1.3f);
		new PartialParticle(Particle.EXPLOSION_LARGE, loc, 3).delta(0.1).spawnAsPlayerActive(player);

		loc.setPitch(22.5f + 0.125f * loc.getPitch());
		ParticleUtils.drawParticleCircleExplosion(player, loc, 0, 1, 0, 0, 20, 0.4f,
			true, 0, Particle.CAMPFIRE_COSY_SMOKE);
		loc.setPitch(31.5f + 0.175f * loc.getPitch());
		ParticleUtils.drawParticleCircleExplosion(player, loc, 0, 0.5, 0, 0, 15, 0.25f,
			true, 0, Particle.SQUID_INK);
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> world.playSound(player.getLocation(), Sound.ENTITY_BREEZE_IDLE_AIR, SoundCategory.PLAYERS, 0.5f, 1f), 1);
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> world.playSound(player.getLocation(), Sound.ENTITY_BREEZE_IDLE_AIR, SoundCategory.PLAYERS, 0.5f, 1.5f), 2);

		new BukkitRunnable() {
			int mTicks = 0;

			@Override
			public void run() {
				Location loc = player.getLocation();
				loc.setPitch(0f);
				Location rightThruster = PlayerUtils.getRightSide(player.getEyeLocation(), 0.5).subtract(0, 0.8, 0);
				Location leftThruster = PlayerUtils.getRightSide(player.getEyeLocation(), -0.5).subtract(0, 0.8, 0);
				new PartialParticle(Particle.FLAME, rightThruster, mTicks < 10 ? 2 : 3).delta(0.01).extraRange(0.2 - 0.01 * mTicks, 0.25 - 0.0125 * mTicks).spawnAsPlayerActive(player);
				new PartialParticle(Particle.SPELL_MOB_AMBIENT, rightThruster, 1)
					.delta(COLOR.getRed() / 255D, COLOR.getGreen() / 255D, COLOR.getBlue() / 255D).extra(1).directionalMode(true).spawnAsPlayerActive(player);
				new PartialParticle(Particle.FLAME, leftThruster, mTicks < 10 ? 2 : 3).delta(0.01).extraRange(0.2 - 0.01 * mTicks, 0.25 - 0.0125 * mTicks).spawnAsPlayerActive(player);
				new PartialParticle(Particle.SPELL_MOB_AMBIENT, leftThruster, 1)
					.delta(COLOR.getRed() / 255D, COLOR.getGreen() / 255D, COLOR.getBlue() / 255D).extra(1).directionalMode(true).spawnAsPlayerActive(player);

				mTicks++;
				if (mTicks >= 15) {
					cancel();
				}
			}
		}.runTaskTimer(Plugin.getInstance(), 0, 1);
	}

	@Override
	public void maneuverLandEffect(World world, Player player) {
		// Draw cog
		Location loc = player.getLocation();
		loc.setPitch(0f);
		world.playSound(loc, Sound.ENTITY_BREEZE_LAND, 1.5f, 0.75f);
		world.playSound(loc, Sound.ENTITY_BREEZE_LAND, 1.5f, 1f);
		world.playSound(loc, "entity.breeze.wind_burst", 0.7f, 0.6f);
		Vector dir = loc.getDirection().multiply(2.5);
		loc.add(0, 0.1, 0);
		new PPCircle(Particle.DUST_COLOR_TRANSITION, loc, 1.5).countPerMeter(5).delta(0.1).data(TRANSITION).spawnAsPlayerActive(player);
		new PPCircle(Particle.DUST_COLOR_TRANSITION, loc, 2.5).countPerMeter(5).delta(0.1).data(TRANSITION).spawnAsPlayerActive(player);
		new PPCircle(Particle.TRIAL_SPAWNER_DETECTION, loc, 0).rotateDelta(true).directionalMode(true).delta(1, 0, 0).extraRange(0.3, 0.5).count(35).spawnAsPlayerActive(player);
		for (int i = 0; i < 8; i++) {
			Vector dirI = VectorUtils.rotateTargetDirection(dir, i * 45, 0);
			Vector peri1 = VectorUtils.rotateTargetDirection(dirI, -12.5, 0);
			Vector peri2 = VectorUtils.rotateTargetDirection(dirI, 12.5, 0);
			new PPLine(Particle.DUST_COLOR_TRANSITION, loc.clone().add(peri1), loc.clone().add(peri1).add(dirI)).countPerMeter(5).delta(0.1).data(TRANSITION)
				.delay(2).spawnAsPlayerActive(player);
			new PPLine(Particle.DUST_COLOR_TRANSITION, loc.clone().add(peri2), loc.clone().add(peri2).add(dirI)).countPerMeter(5).delta(0.1).data(TRANSITION)
				.delay(2).spawnAsPlayerActive(player);
			Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () ->
				new PPLine(Particle.DUST_COLOR_TRANSITION, loc.clone().add(peri1).add(dirI), loc.clone().add(peri2).add(dirI)).countPerMeter(5).delta(0.1)
				.data(TRANSITION).spawnAsPlayerActive(player), 2);
		}
	}

	@Override
	public void maneuverTickEffect(Player player) {

	}

	@Override
	public void maneuverHitEffect(World world, Player player, LivingEntity le) {
		world.playSound(le.getLocation(), Sound.ENTITY_BREEZE_HURT, SoundCategory.PLAYERS, 1.2f, 1.8f);
		world.playSound(le.getLocation(), "entity.breeze.deflect", SoundCategory.PLAYERS, 1f, 0.9f);
	}

	@Override
	public void maneuverRefresh(World world, Player player, LivingEntity entity, Location loc) {
		world.playSound(entity.getLocation(), "entity.breeze.charge", SoundCategory.PLAYERS, 1f, 1.4f);
		world.playSound(entity.getLocation(), Sound.ENTITY_BLAZE_AMBIENT, SoundCategory.PLAYERS, 0.1f, 1.8f);
		world.playSound(entity.getLocation(), Sound.ENTITY_BREEZE_HURT, SoundCategory.PLAYERS, 1f, 1.3f);
		new PartialParticle(Particle.FLAME, LocationUtils.getEntityCenter(entity), 5).delta(0.1).extra(0.1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.SMALL_FLAME, LocationUtils.getEntityCenter(entity), 10).delta(0.1).extra(0.15).spawnAsPlayerActive(player);
		new PartialParticle(Particle.REDSTONE, LocationUtils.getEntityCenter(entity), 20).delta(0.6).data(new Particle.DustOptions(COLOR, 1.0f)).spawnAsPlayerActive(player);
	}
}
