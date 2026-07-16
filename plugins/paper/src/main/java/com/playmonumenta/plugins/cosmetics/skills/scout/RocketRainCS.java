package com.playmonumenta.plugins.cosmetics.skills.scout;

import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.DisplayEntityUtils;
import java.util.List;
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

public class RocketRainCS extends VolleyCS {

	public static final String NAME = "Rocket Rain";

	private static final Particle.DustTransition TRANSITION = new Particle.DustTransition(Color.fromRGB(255, 153, 51), Color.fromRGB(96, 24, 12), 0.8f);
	private static final Color COLOR = Color.fromRGB(255, 153, 51);

	@Override
	public Material getDisplayItem() {
		return Material.FIREWORK_ROCKET;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void volleyEffect(Player player, List<Projectile> projectiles) {
		World world = player.getWorld();
		world.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 1f, 1f);
		world.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 1.2f, 1.333f);
		world.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 1.4f, 1.777f);
		world.playSound(player.getLocation(), Sound.ENTITY_BREEZE_SHOOT, SoundCategory.PLAYERS, 1f, 1.4f);
		Location loc = player.getEyeLocation();
		Vector startDir = loc.getDirection();
		loc.add(startDir);
		loc.setPitch(loc.getPitch() + 90);
		Vector dir2 = loc.getDirection();
		new PPCircle(Particle.CAMPFIRE_COSY_SMOKE, loc, 0.6).countPerMeter(1.5).extra(0.1)
			.delta(dir2.getX(), dir2.getY(), dir2.getZ()).directionalMode(true).rotateDelta(true)
			.axes(dir2, dir2.clone().crossProduct(startDir)).ringMode(true).spawnAsPlayerActive(player);
		new PPCircle(Particle.WHITE_SMOKE, loc, 0.5).countPerMeter(2).extra(0.1)
			.delta(dir2.getX(), dir2.getY(), dir2.getZ()).directionalMode(true).rotateDelta(true)
			.axes(dir2, dir2.clone().crossProduct(startDir)).ringMode(true).spawnAsPlayerActive(player);

		for (Projectile proj : projectiles) {
			DisplayEntityUtils.disguiseProjectile(proj, DisplayEntityUtils.generateRPItem(Material.TIPPED_ARROW, "Sentry's Arrow"),
				new Vector3f(1, 1, 1), new Vector3f(0, 0, -0.5f), new Quaternionf().rotateYXZ((float) Math.toRadians(90), 0f, (float) Math.toRadians(45)),
				(Location l, int tick) -> {
					if (tick > 0) {
						new PartialParticle(Particle.SMOKE_NORMAL, l, 1).delta(0.1).extra(0.01).spawnAsPlayerPassive(player);
						new PartialParticle(Particle.DUST_COLOR_TRANSITION, l, 2).delta(0.1).data(TRANSITION).spawnAsPlayerPassive(player);
						new PartialParticle(Particle.SPELL_MOB_AMBIENT, l, 1)
							.delta(COLOR.getRed() / 255D, COLOR.getGreen() / 255D, COLOR.getBlue() / 255D).extra(1).directionalMode(true).spawnAsPlayerActive(player);
					}
				});
		}
	}

	@Override
	public Particle trailParticle() {
		return Particle.SMALL_FLAME;
	}
}
