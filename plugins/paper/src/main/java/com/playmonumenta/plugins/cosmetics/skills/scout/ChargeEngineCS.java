package com.playmonumenta.plugins.cosmetics.skills.scout;

import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.ParticleUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class ChargeEngineCS extends SwiftnessCS {

	public static final String NAME = "Charge Engine";

	@Override
	public Material getDisplayItem() {
		return Material.HONEYCOMB;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void swiftnessDoubleJump(final Player player, final Location blockLoc) {
		Location eyeLoc = player.getEyeLocation();
		Vector dir = eyeLoc.getDirection();
		eyeLoc.setPitch(eyeLoc.getPitch() + 90);
		Vector pVec = eyeLoc.getDirection();
		new PPCircle(Particle.SMOKE_NORMAL, eyeLoc.subtract(dir.clone().multiply(0.3)), 0.8).count(35).extraRange(-0.05, -0.25)
			.delta(dir.getX(), dir.getY(), dir.getZ()).directionalMode(true)
			.axes(pVec, pVec.clone().crossProduct(dir)).ringMode(true).spawnAsPlayerActive(player);
		new PPCircle(Particle.SMOKE_NORMAL, eyeLoc, 0.7).count(25).extraRange(-0.15, -0.4)
			.delta(dir.getX(), dir.getY(), dir.getZ()).directionalMode(true)
			.axes(pVec, pVec.clone().crossProduct(dir)).ringMode(true).spawnAsPlayerActive(player);
		new PPCircle(Particle.SMOKE_LARGE, eyeLoc.clone().add(dir.clone().multiply(0.3)), 0.5).count(15).extraRange(-0.25, -0.55)
			.delta(dir.getX(), dir.getY(), dir.getZ()).directionalMode(true)
			.axes(pVec, pVec.clone().crossProduct(dir)).ringMode(true).spawnAsPlayerActive(player);
		ParticleUtils.drawParticleCircleExplosion(player, eyeLoc, 0, 0.9, 0, 0,
			20, 10f, false, 0, 0.1, Particle.WAX_ON);
		ParticleUtils.drawParticleCircleExplosion(player, eyeLoc.clone().add(dir.clone().multiply(0.15)), 0, 1.15, 0, 0,
			20, 25f, false, 0, 0.1, Particle.WAX_ON);

		new PartialParticle(Particle.GUST, eyeLoc, 1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.SMALL_FLAME, eyeLoc, 20, 0.25, 0.45, 0.25, 0.1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.FLAME, eyeLoc, 10, 0.25, 0.45, 0.25, 0.1).spawnAsPlayerActive(player);

		player.getWorld().playSound(blockLoc, Sound.ENTITY_BLAZE_AMBIENT, SoundCategory.PLAYERS, 0.5f, 1.6f);
		player.getWorld().playSound(blockLoc, Sound.ITEM_TRIDENT_RIPTIDE_1, SoundCategory.PLAYERS, 1f, 1f);
		player.getWorld().playSound(blockLoc, Sound.BLOCK_TRIAL_SPAWNER_SPAWN_MOB, SoundCategory.PLAYERS, 2f, 1.5f);
	}

	@Override
	public void swiftnessDash(final Player player, Location loc) {
		swiftnessDoubleJump(player, loc);
	}

	@Override
	public void swiftnessDashTick(Player player, Vector dir) {

	}
}
