package com.playmonumenta.plugins.cosmetics.skills.scout.ranger;

import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.DisplayEntityUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class TheDisintegratinatorCS extends GaleShotCS {

	public static final String NAME = "The Disintegratinator";

	private static final Particle.DustTransition TRANSITION = new Particle.DustTransition(Color.fromRGB(255, 153, 51), Color.fromRGB(96, 24, 12), 1.4f);

	@Override
	public Material getDisplayItem() {
		return Material.GOLDEN_HORSE_ARMOR;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void fire(Player player, Projectile proj) {
		final World world = player.getWorld();
		final Location playerLoc = player.getLocation();
		world.playSound(playerLoc, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1f, 0.9f);
		world.playSound(playerLoc, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 1.3f, 1f);
		world.playSound(playerLoc, "block.vault.break", SoundCategory.PLAYERS, 1.6f, 0.6f);
		world.playSound(playerLoc, Sound.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, SoundCategory.PLAYERS, 0.6f, 1.5f);
		world.playSound(playerLoc, Sound.ENTITY_ALLAY_AMBIENT_WITHOUT_ITEM, SoundCategory.PLAYERS, 1f, 2f);
		world.playSound(playerLoc, Sound.ENTITY_GENERIC_EXTINGUISH_FIRE, SoundCategory.PLAYERS, 0.8f, 1.1f);
		world.playSound(playerLoc, Sound.ENTITY_BREEZE_DEATH, SoundCategory.PLAYERS, 1.2f, 1.6f);
		world.playSound(playerLoc, Sound.ITEM_CROSSBOW_SHOOT, SoundCategory.PLAYERS, 1.2f, 0.8f);

		DisplayEntityUtils.disguiseProjectile(proj, DisplayEntityUtils.generateRPItem(Material.DIAMOND_PICKAXE, "Gem-Tipped Boilerdrill"),
			new Vector3f(3f, 3f, 1.5f), new Vector3f(), new Quaternionf().rotateYXZ((float) Math.toRadians(-45), (float) Math.toRadians(90), 0f),
			(Location l, int tick) -> {
			if (tick > 0) {
				double multiplier = 0.5 * proj.getVelocity().length();
				new PartialParticle(Particle.SWEEP_ATTACK, l, 1).delta(0.1).spawnAsPlayerActive(player);
				new PartialParticle(Particle.FLAME, l, 10).delta(0.2 * multiplier).extra(0.025 * (0.5 + multiplier)).spawnAsPlayerActive(player);
				new PartialParticle(Particle.SMALL_FLAME, l, 10).delta(0.3 * multiplier).extra(0.06 * (0.25 + multiplier)).spawnAsPlayerActive(player);
				new PartialParticle(Particle.TRIAL_SPAWNER_DETECTION, l, 5).delta(0.2 * multiplier).extra(0.025 * (0.5 + multiplier)).spawnAsPlayerActive(player);
				new PartialParticle(Particle.DUST_COLOR_TRANSITION, l, 6).delta(0.2 * (1 + multiplier)).data(TRANSITION).spawnAsPlayerActive(player);
				new PartialParticle(Particle.EXPLOSION_NORMAL, l).count(1).delta(0.2).extra(0.1).spawnAsPlayerActive(player);
			}
		});
	}

	@Override
	public void hit(final Player player, final Location location) {
		new PartialParticle(Particle.EXPLOSION_LARGE, location).minimumCount(1).spawnAsPlayerActive(player);
		location.getWorld().playSound(location, "block.vault.break", 1.2f, 0.8f);
		location.getWorld().playSound(location, Sound.ENTITY_IRON_GOLEM_DAMAGE, 1f, 0.6f);
	}

	@Override
	public void hitBlock(final Player player, final Location location) {
		new PartialParticle(Particle.EXPLOSION_LARGE, location, 6).delta(0.5).spawnAsPlayerActive(player);
		new PartialParticle(Particle.CAMPFIRE_COSY_SMOKE, location).count(25).delta(0.2).extra(0.2).spawnAsPlayerActive(player);
		new PartialParticle(Particle.EXPLOSION_NORMAL, location).count(15).delta(0.2).extra(0.1).spawnAsPlayerActive(player);
		location.getWorld().playSound(location, "block.vault.break", 1.5f, 0.7f);
		location.getWorld().playSound(location, Sound.ENTITY_IRON_GOLEM_DAMAGE, 1.3f, 0.5f);
		location.getWorld().playSound(location, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.4f, 1.2f);
	}

	@Override
	public void imbue(final Location playerLoc) {
		final World world = playerLoc.getWorld();
		world.playSound(playerLoc, Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1.6f, 1.8f);
		world.playSound(playerLoc, Sound.ITEM_TRIDENT_RETURN, 1.2f, 1f);
	}

	@Override
	public void tick(Player player, Location loc) {
		int tick = Bukkit.getCurrentTick();
		Location l1 = LocationUtils.getEntityCenter(player).add(Math.sin(Math.toRadians(tick) * 6), 0.25 * Math.sin(Math.toRadians(tick) * 5), Math.cos(Math.toRadians(tick) * 6));
		Location l2 = LocationUtils.getEntityCenter(player).add(Math.sin(Math.toRadians(tick) * 6 + Math.PI), 0.25 * Math.cos(Math.toRadians(tick) * 5), Math.cos(Math.toRadians(tick) * 6 + Math.PI));
		new PartialParticle(Particle.FIREWORKS_SPARK, l1).delta(0.05).extra(0.01).spawnAsPlayerActive(player);
		new PartialParticle(Particle.FIREWORKS_SPARK, l2).delta(0.05).extra(0.01).spawnAsPlayerActive(player);
	}
}
