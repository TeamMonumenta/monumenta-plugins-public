package com.playmonumenta.plugins.cosmetics.skills.scout.hunter;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.particle.PPLine;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.ParticleUtils;
import com.playmonumenta.plugins.utils.VectorUtils;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class HyperchargedRailgunCS extends PredatorStrikeCS {

	public static final String NAME = "Hypercharged Railgun";

	private static final Particle.DustOptions ORANGE = new Particle.DustOptions(Color.fromRGB(255, 153, 51), 1.4f);
	private static final Particle.DustOptions YELLOW = new Particle.DustOptions(Color.fromRGB(255, 212, 128), 1.3f);
	private static final Particle.DustOptions LIGHT = new Particle.DustOptions(Color.fromRGB(255, 255, 204), 1.2f);

	@Override
	public Material getDisplayItem() {
		return Material.POWERED_RAIL;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void strikeTick(Player player, int tick) {
		if (tick <= 20 && tick % 2 == 0) {
			player.playSound(player.getLocation(), Sound.ITEM_SPYGLASS_USE, 1f, (float) (0.075 * tick));
		}
		Location middleLoc = LocationUtils.getEntityCenter(player);
		Vector vec = VectorUtils.randomUnitVector();
		vec.setY(vec.getY() * 2);
		new PartialParticle(Particle.WAX_ON, middleLoc.add(vec), 1).directionalMode(true).delta(vec.getX(), vec.getY(), vec.getZ()).extra(10).spawnAsPlayerActive(player);
	}

	@Override
	public void strikeParticleLine(Player player, Location startLoc, Location endLoc) {
		double distance = Math.sqrt(LocationUtils.safeDistanceSquared(startLoc, endLoc).orElse(0));
		// 8 blocks travelled per tick

		Vector dir = startLoc.getDirection();
		Vector side = dir.clone().crossProduct(new Vector(0, 1, 0)).normalize();
		Vector up = dir.clone().crossProduct(side).normalize();

		new PPLine(Particle.FIREWORKS_SPARK, startLoc.clone().add(dir), endLoc).countPerMeter(3).extraRange(0.02, 0.1).delay((int) (distance / 8)).spawnAsPlayerActive(player);
		new PPLine(Particle.EXPLOSION_NORMAL, startLoc.clone().add(dir), endLoc).countPerMeter(1).extraRange(0.02, 0.1).delay((int) (distance / 8)).spawnAsPlayerActive(player);

		for (int i = 1; i < 0.25 * distance; i++) {
			Location finalLoc = startLoc.clone().add(dir.clone().multiply(4 * i));
			int finalI = i;
			// Circles
			new PPCircle(Particle.END_ROD, finalLoc.clone().add(dir.clone().multiply(2)), 0.2 + 0.3 / finalI).axes(up, side).countPerMeter(3).extra(0.01).spawnAsPlayerActive(player);
			Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
				for (int j = 0; j < 3; j++) {
					// Triangles
					Vector corner1 = VectorUtils.rotateTargetDirection(up, j * 120 + finalI * 40, 0);
					Vector corner2 = VectorUtils.rotateTargetDirection(up, (1 + j) * 120 + finalI * 40, 0);
					Particle.DustOptions color = finalI % 3 == 0 ? LIGHT : (finalI % 3 == 1 ? ORANGE : YELLOW);
					new PPLine(Particle.REDSTONE, finalLoc.clone().add(corner1.clone().multiply(1.5 + (double) 1 / finalI)), finalLoc.clone().add(corner2.clone().multiply(0.8 + (double) 2 / finalI)))
						.data(color).delta(0.03).countPerMeter(8).spawnAsPlayerActive(player);
					new PPLine(Particle.SPELL_MOB_AMBIENT, finalLoc.clone().add(corner1.clone().multiply(1.5 + (double) 1 / finalI)), finalLoc.clone().add(corner2.clone().multiply(0.8 + (double) 2 / finalI)))
						.delta(color.getColor().getRed() / 255D, color.getColor().getGreen() / 255D, color.getColor().getBlue() / 255D).extra(1).directionalMode(true).countPerMeter(2).spawnAsPlayerActive(player);
				}
			}, i / 2);
		}
	}

	@Override
	public void strikeSoundReady(World world, Player player) {
		world.playSound(player.getLocation(), "block.vault.insert_item", SoundCategory.PLAYERS, 1f, 1f);
		world.playSound(player.getLocation(), Sound.ITEM_CROSSBOW_LOADING_MIDDLE, SoundCategory.PLAYERS, 1f, 1f);
		world.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.8f);
		ParticleUtils.drawParticleCircleExplosion(player, player.getLocation().add(0, 0.4, 0).setDirection(new Vector(1, 0, 0)), 0, 0.5, 0, 0,
			15, 0.25f, false, 0, 0, Particle.FIREWORKS_SPARK);
	}

	@Override
	public void strikeLaunch(World world, Player player) {
		Location loc = player.getLocation();
		world.playSound(loc, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 1.1f, 1.1f);
		world.playSound(loc, "block.vault.open_shutter", SoundCategory.PLAYERS, 1.1f, 0.8f);
	}

	@Override
	public void strikeSplinter(Player player, Location loc, double angle, double radius) {
		World world = player.getWorld();
		strikeExplode(world, player, loc, radius);

		world.playSound(loc, Sound.ENTITY_GLOW_SQUID_SQUIRT, SoundCategory.PLAYERS, 1.4f, 1.2f);

		new BukkitRunnable() {
			double mRadius = 0;
			final double mDegree = VectorUtils.vectorToRotation(loc.getDirection().setY(0).normalize())[0] + 90;

			@Override
			public void run() {
				if (mRadius > radius) {
					this.cancel();
					return;
				}
				mRadius += radius / 5;

				new PPCircle(Particle.FIREWORKS_SPARK, loc, mRadius).arcDegree(mDegree - angle, mDegree + angle).countPerMeter(3).delta(0, 0.1, 0).extra(0.05).spawnAsPlayerActive(player);
				world.playSound(loc.clone().add(loc.getDirection().multiply(mRadius)), Sound.ENTITY_FIREWORK_ROCKET_TWINKLE_FAR, SoundCategory.PLAYERS, 0.25f, 0.8f);
			}
		}.runTaskTimer(Plugin.getInstance(), 0, 2);
	}

	@Override
	public void strikeExplode(World world, Player player, Location loc, double radius) {
		world.playSound(loc, Sound.BLOCK_CONDUIT_DEACTIVATE, SoundCategory.PLAYERS, 2f, 1f);
		world.playSound(loc, Sound.ITEM_TRIDENT_THUNDER, SoundCategory.PLAYERS, 1.3f, 1f);
		world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 2f, 1.1f);
		world.playSound(loc, Sound.ENTITY_ALLAY_DEATH, SoundCategory.PLAYERS, 1.5f, 1.1f);
		world.playSound(loc, Sound.ENTITY_FIREWORK_ROCKET_TWINKLE_FAR, SoundCategory.PLAYERS, 1.2f, 1.0f);
		new PartialParticle(Particle.FLASH, loc, 3).spawnAsPlayerActive(player).minimumCount(1);
		new PartialParticle(Particle.END_ROD, loc, 20, 0, 0, 0, 0.25).spawnAsPlayerActive(player);
		new PartialParticle(Particle.EXPLOSION_LARGE, loc, 5, 1, 1, 1, 0).minimumCount(1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.EXPLOSION_NORMAL, loc, 25, 0, 0, 0, 0.225).spawnAsPlayerActive(player);
		new PartialParticle(Particle.FIREWORKS_SPARK, loc, 60, 0, 0, 0, 0.225).spawnAsPlayerActive(player);
	}

	@Override
	public void strikeImpact(Runnable runnable, Location target, Player player) {
		// Run when strikeParticleLine() reaches the target
		double distance = Math.sqrt(LocationUtils.safeDistanceSquared(player.getEyeLocation(), target).orElse(0));
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), runnable, (long) distance / 8L);
	}
}
