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
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class AetherCannonCS extends LockdownCS {

	public static final String NAME = "Aether Cannon";

	private static final Particle.DustOptions ORANGE = new Particle.DustOptions(Color.fromRGB(255, 153, 51), 1.1f);
	private static final Particle.DustOptions YELLOW = new Particle.DustOptions(Color.fromRGB(255, 212, 128), 1.0f);

	@Override
	public Material getDisplayItem() {
		return Material.GLOWSTONE_DUST;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void lockdownShoot(Plugin plugin, Player player, Location loc, Location endLoc) {
		World world = player.getWorld();

		Location l = loc.clone();
		Vector dir = l.getDirection();
		l.add(dir);
		l.setPitch(l.getPitch() + 90);
		Vector dir2 = l.getDirection();
		new PPCircle(Particle.EXPLOSION_NORMAL, l, 0.5).countPerMeter(2).extra(0.2)
			.delta(dir2.getX(), dir2.getY(), dir2.getZ()).directionalMode(true).rotateDelta(true)
			.axes(dir2, dir2.clone().crossProduct(dir)).ringMode(true).spawnAsPlayerActive(player);
		new PPCircle(Particle.END_ROD, l, 0.65).countPerMeter(3).extra(0.3)
			.delta(dir2.getX(), dir2.getY(), dir2.getZ()).directionalMode(true).rotateDelta(true)
			.axes(dir2, dir2.clone().crossProduct(dir)).ringMode(true).spawnAsPlayerActive(player);
		new PartialParticle(Particle.SWEEP_ATTACK, l).minimumCount(1).spawnAsPlayerActive(player);

		world.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 1f, 1f);
		world.playSound(player.getLocation(), Sound.BLOCK_TRIAL_SPAWNER_OPEN_SHUTTER, SoundCategory.PLAYERS, 1f, 1f);
		world.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXTINGUISH_FIRE, SoundCategory.PLAYERS, 0.6f, 1.2f);
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
			player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.8f, 1.2f);
			player.getWorld().playSound(endLoc, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.8f, 1.2f);
			new PartialParticle(Particle.GUST, endLoc).minimumCount(1).spawnAsPlayerActive(player);
			new PartialParticle(Particle.EXPLOSION_NORMAL, endLoc, 20).extra(0.15).delta(0.2).spawnAsPlayerActive(player);
			}, 1);
	}

	@Override
	public void lockdownParticleLine(Player player, Location startLoc, Location endLoc, double radius, final double maxDistance) {
		Vector front = LocationUtils.getDirectionTo(endLoc, startLoc).multiply(0.2);
		double distance = Math.sqrt(LocationUtils.safeDistanceSquared(startLoc, endLoc).orElse(0));
		Vector up = VectorUtils.rotateTargetDirection(front, 0, -90).multiply(0.75);

		for (int i = 2; i < distance * 5 - 2; i++) {
			Vector swirlInner = VectorUtils.rotateTargetDirection(up, 180 + i * 36, 0).multiply(1 + 2D / i);
			Vector swirlOuter = VectorUtils.rotateTargetDirection(up, 180 - i * 36, 0).multiply(1.5 + 3D / i);
			new PartialParticle(Particle.REDSTONE, startLoc.clone().add(front.clone().multiply(i)).add(swirlInner)).count(1).data(YELLOW).spawnAsPlayerActive(player);
			new PartialParticle(Particle.REDSTONE, startLoc.clone().add(front.clone().multiply(i)).add(swirlOuter)).count(1).data(ORANGE).spawnAsPlayerActive(player);
		}
		new PPLine(Particle.SMALL_FLAME, startLoc.clone().add(front), endLoc.clone().subtract(front)).countPerMeter(1.5).offset(Math.random()).extra(0.05).delay(4).spawnAsPlayerActive(player);
	}

	@Override
	public void lockdownCharged(Player player) {
		World world = player.getWorld();
		world.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_NETHERITE, 1.3f, 0.8f);
		world.playSound(player.getLocation(), Sound.ITEM_SPYGLASS_USE, 1.5f, 0.4f);
	}

	@Override
	public void lockdownTick(Player player, int count, int total, int t) {
		new PPCircle(Particle.TRIAL_SPAWNER_DETECTION, player.getLocation(), 1.25).countPerMeter(0.2).delta(0.2).spawnAsPlayerActive(player);
	}

	@Override
	public void lockdownInitiate(Player player, int initialChargeTime) {
		Location loc = player.getLocation();
		loc.getDirection().setY(0);
		new PPCircle(Particle.TRIAL_SPAWNER_DETECTION, loc, 1.25).countPerMeter(4).spawnAsPlayerActive(player);
		ParticleUtils.drawParticleCircleExplosion(player, loc, 0, 0, 0, 0, 12, 0.25f,
			true, 0, Particle.SMOKE_LARGE);
		player.getWorld().playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, SoundCategory.PLAYERS, 1f, 1.6f / initialChargeTime * 20);
	}

	@Override
	public void lockdownCharging(Player player, double progress) {

	}

	@Override
	public void lockdownHit(Player player, LivingEntity e) {
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
			e.getWorld().playSound(e.getLocation(), "block.vault.break", SoundCategory.PLAYERS, 1.6f, 1f);
			e.getWorld().playSound(e.getLocation(), Sound.ENTITY_BREEZE_HURT, SoundCategory.PLAYERS, 1.5f, 1.3f);
			e.getWorld().playSound(e.getLocation(), Sound.ENTITY_ALLAY_HURT, SoundCategory.PLAYERS, 0.8f, 1.1f);
		}, 1);
	}

	@Override
	public void lockdownMiss(Player player) {
		player.playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, SoundCategory.PLAYERS, 1f, 1.2f);
	}

	@Override
	public void lockdownSuccess(Player player) {

	}
}
