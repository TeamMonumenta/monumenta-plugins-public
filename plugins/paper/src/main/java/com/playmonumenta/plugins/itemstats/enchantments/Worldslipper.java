package com.playmonumenta.plugins.itemstats.enchantments;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.scout.hunter.QuiverStorm;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.itemstats.Enchantment;
import com.playmonumenta.plugins.itemstats.enums.EnchantmentType;
import com.playmonumenta.plugins.particle.PPLine;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.PlayerUtils;
import com.playmonumenta.plugins.utils.VectorUtils;
import com.playmonumenta.plugins.utils.ZoneUtils;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

public class Worldslipper implements Enchantment {

	private static final double OFFSET = 2.7;
	private static final double Y_FACTOR = 0.5;

	@Override
	public EnchantmentType getEnchantmentType() {
		return EnchantmentType.WORLDSLIPPER;
	}

	@Override
	public String getName() {
		return "Worldslipper";
	}

	@Override
	public void onDamageDelayed(Plugin plugin, Player player, double value, DamageEvent event, LivingEntity enemy) {
		if (!(event.getDamager() instanceof Projectile projectile)) {
			return;
		}
		if (value <= 0 || !projectile.getLocation().isChunkLoaded()) {
			return;
		}
		if (projectile.hasMetadata(QuiverStorm.ARROW_METADATA)) {
			return; // I'll save you from QStorm Worldslipper, but if you choose to Volley that's on you
		}
		if (ZoneUtils.hasZoneProperty(player.getLocation(), ZoneUtils.ZoneProperty.NO_MOBILITY_ABILITIES)) {
			return;
		}
		World world = projectile.getWorld();
		if (!world.equals(player.getWorld())) {
			return;
		}
		final Location projHitLoc;
		if (VectorUtils.lenientContains(event.getDamagee().getBoundingBox(), projectile.getLocation().toVector())) {
			projHitLoc = projectile.getLocation();
		} else {
			final Vector projHitVec = VectorUtils.raycastToBoundingBox(
				projectile.getLocation().toVector(),
				projectile.getVelocity().normalize(),
				event.getDamagee().getBoundingBox(),
				projectile.getBoundingBox().getWidthX(),
				projectile.getBoundingBox().getHeight(),
				projectile.getBoundingBox().getWidthZ());
			projHitLoc = projHitVec != null ? projHitVec.toLocation(world) : projectile.getLocation();
		}
		if (ZoneUtils.hasZoneProperty(projHitLoc, ZoneUtils.ZoneProperty.NO_MOBILITY_ABILITIES)) {
			return;
		}

		Vector feetToEyes = player.getEyeLocation().subtract(player.getLocation()).toVector();

		Vector projDir = projectile.getVelocity();
		if (projDir.getX() == 0 && projDir.getZ() == 0) {
			projDir = new Vector(0, -1, 0);
		} else {
			projDir.setY(0).normalize();
			projDir.setY(-Y_FACTOR * projDir.length()).normalize();
		}

		// Check for a valid place to put the player.
		boolean teleportSuccess = false;
		Location tpLoc = projHitLoc.clone().setDirection(projDir);
		BoundingBox movingPlayerBox = player.getBoundingBox();
		movingPlayerBox.shift(tpLoc.clone().subtract(player.getEyeLocation())); // Player's eyes should end up where the projectile hit

		// First check if there is a valid place exactly where the player wants to land up
		BoundingBox exactLanding = movingPlayerBox.clone().shift(projDir.clone().multiply(-OFFSET));
		if (!LocationUtils.collidesWithBlocks(exactLanding, world)) {
			tpLoc.add(projDir.clone().multiply(-OFFSET));
			tpLoc.add(feetToEyes.clone().multiply(-1)); // Move the tpLoc to the player's feet, accounting for different poses (swimming)
			teleportSuccess = true;
		} else if (!LocationUtils.collidesWithBlocks(exactLanding.shift(0, 2, 0), world)) {
			// Second check if we can go up a bit from the desired landing location
			LocationUtils.travelTillObstructed(
					world,
					exactLanding,
					2,
					new Vector(0, -1, 0),
					0.1
			); // Always true
			tpLoc = exactLanding
					.getCenter()
					.setY(exactLanding.getMinY())
					.toLocation(world);
			tpLoc.setDirection(LocationUtils.getDirectionTo(projHitLoc, tpLoc.clone().add(feetToEyes)));
			teleportSuccess = true;
		} else if (!LocationUtils.collidesWithBlocks(movingPlayerBox, world)) {
			// Third check if we should move backwards from the entity
			LocationUtils.travelTillObstructed(
					world,
					movingPlayerBox,
					OFFSET,
					projDir.clone().multiply(-1),
					0.1
			); // Always true
			tpLoc = movingPlayerBox
					.getCenter()
					.setY(movingPlayerBox.getMinY())
					.toLocation(world);
			teleportSuccess = true;
		} else {
			// Fourth check if we can use a blink teleport
			Location backBlink = LocationUtils.blinkTeleportDestination(player, tpLoc.toVector());
			if (backBlink != null) {
				tpLoc = backBlink.setDirection(LocationUtils.getDirectionTo(projHitLoc, backBlink.add(feetToEyes)));
				teleportSuccess = true;
			}
		}

		if (teleportSuccess) {
			new PartialParticle(Particle.REVERSE_PORTAL, player.getEyeLocation(), 20)
				.delta(0.2)
				.extra(1)
				.spawnAsPlayerActive(player);
			player.hideEntity(plugin, projectile);
			PlayerUtils.playerTeleport(player, tpLoc);
			new PartialParticle(Particle.PORTAL, player.getEyeLocation(), 20)
				.delta(0.3)
				.extra(1)
				.spawnAsPlayerActive(player);
			world.playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.7f, 1.5f);
			world.playSound(player, Sound.BLOCK_CAMPFIRE_CRACKLE, SoundCategory.PLAYERS, 2, 0.9f);
			world.playSound(player, Sound.BLOCK_CAMPFIRE_CRACKLE, SoundCategory.PLAYERS, 3, 0.8f);
			world.playSound(player, Sound.BLOCK_ENDER_CHEST_OPEN, SoundCategory.PLAYERS, 0.8f, 1.3f);

			// Crosshair
			Vector mobCentreToHitLoc = projHitLoc.toVector().subtract(event.getDamagee().getLocation().toVector());
			boolean isXSide = Math.abs(mobCentreToHitLoc.getX()) < Math.abs(mobCentreToHitLoc.getZ());
			new PPLine(Particle.ELECTRIC_SPARK,
				projHitLoc.clone().add(new Vector(isXSide ? 0.35 : 0, 0, isXSide ? 0 : 0.35)),
				projHitLoc.clone().subtract(new Vector(isXSide ? 0.35 : 0, 0, isXSide ? 0 : 0.35)))
				.countPerMeter(10)
				.spawnAsPlayerActive(player);
			new PPLine(Particle.ELECTRIC_SPARK,
				projHitLoc.clone().add(new Vector(0, 0.35, 0)),
				projHitLoc.clone().subtract(new Vector(0, 0.35, 0)))
				.countPerMeter(10)
				.spawnAsPlayerActive(player);
		} else {
			world.playSound(player, Sound.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 1.2f, 1.0f);
		}
	}
}
