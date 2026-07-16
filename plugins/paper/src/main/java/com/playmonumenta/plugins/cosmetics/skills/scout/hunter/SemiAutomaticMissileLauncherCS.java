package com.playmonumenta.plugins.cosmetics.skills.scout.hunter;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.DisplayEntityUtils;
import com.playmonumenta.plugins.utils.MetadataUtils;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class SemiAutomaticMissileLauncherCS extends QuiverStormCS {

	public static final String NAME = "Semi-Automatic Missile Launcher";

	private static final Particle.DustTransition COLOR = new Particle.DustTransition(Color.fromRGB(255, 153, 51), Color.fromRGB(96, 24, 12), 0.8f);

	@Override
	public Material getDisplayItem() {
		return Material.DISPENSER;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void arrowLaunch(Player player) {
		World world = player.getWorld();
		new PartialParticle(Particle.SMOKE_NORMAL, player.getEyeLocation().add(player.getLocation().getDirection()), 5, 0, 0, 0, 0.2f).spawnAsPlayerPassive(player);

		if (MetadataUtils.checkOnceThisTick(Plugin.getInstance(), player, "QuiverStormCSFiredThisTick")) {
			world.playSound(player.getLocation(), Sound.BLOCK_COPPER_DOOR_OPEN, SoundCategory.PLAYERS, 1f, 0.9f);
			world.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 0.6f, 1.35f);
			world.playSound(player.getLocation(), "block.vault.break", SoundCategory.PLAYERS, 0.9f, 1.2f);
			world.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_NETHERITE, SoundCategory.PLAYERS, 0.9f, 1.4f);
		}
	}

	@Override
	public void arrowEffect(Plugin plugin, Projectile proj, Player player, int extraArrows) {
		plugin.mProjectileEffectTimers.addEntity(proj, Particle.SMALL_FLAME);
		if (extraArrows > 0) {
			player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BREEZE_SHOOT, SoundCategory.PLAYERS, 0.5f, 1.5f);
		}

		DisplayEntityUtils.disguiseProjectile(proj, DisplayEntityUtils.generateRPItem(Material.TIPPED_ARROW, "Sentry's Arrow"),
			new Vector3f(1, 1, 1), new Vector3f(0, 0, -0.5f), new Quaternionf().rotateYXZ((float) Math.toRadians(90), 0f, (float) Math.toRadians(45)),
			(Location l, int tick) -> {
			if (tick > 0) {
				new PartialParticle(Particle.DUST_COLOR_TRANSITION, l, 5).delta(0.1).data(COLOR).spawnAsPlayerPassive(player);
				if (extraArrows > 0) {
					Vector dir = proj.getVelocity().normalize();
					new PartialParticle(Particle.WAX_ON, l).delta(dir.getX(), dir.getY(), dir.getZ()).directionalMode(true).extraRange(12, 15).spawnAsPlayerPassive(player);
				}
			}
		});
	}
}
