package com.playmonumenta.plugins.cosmetics.skills.scout;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.particle.PPPeriodic;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.FastUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.ParticleUtils;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import com.playmonumenta.plugins.utils.VectorUtils;
import net.kyori.adventure.text.format.NamedTextColor;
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
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class GravitationalDestabilizer3000CS extends WindBombCS {

	public static final String NAME = "Gravitational Destabilizer 3000";

	private static final Particle.DustOptions CYAN = new Particle.DustOptions(Color.fromRGB(108, 204, 194), 1.3f);

	@Override
	public Material getDisplayItem() {
		return Material.BEACON;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void onThrow(Plugin plugin, World world, Location loc) {
		world.playSound(loc, Sound.ENTITY_BREEZE_SHOOT, SoundCategory.PLAYERS, 1f, 1.2f);
		world.playSound(loc, Sound.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, SoundCategory.PLAYERS, 1.4f, 1.7f);
		world.playSound(loc, Sound.ENTITY_ALLAY_AMBIENT_WITHOUT_ITEM, SoundCategory.PLAYERS, 1.2f, 2f);
	}

	@Override
	public void aerial(Player player, LivingEntity bomb, int ticks, int maxDuration) {
		Location center = LocationUtils.getEntityCenter(bomb);
		World world = bomb.getWorld();

		Vector vec = new Vector(1, 0, 0);
		for (int i = 0; i < 2; i++) {
			Vector dir = VectorUtils.rotateTargetDirection(vec, i * 180 + ticks * 9, 0);
			new PartialParticle(Particle.CRIT_MAGIC, center.clone().add(dir)).spawnAsPlayerActive(player);
		}
		new PPPeriodic(Particle.GLOW, center).count(4).extra(1).spawnAsPlayerActive(player);

		if (ticks % 20 == 0) {
			world.playSound(center, Sound.BLOCK_CONDUIT_AMBIENT, SoundCategory.PLAYERS, 0.5f, 2f);
		}
	}

	@Override
	public void onExplode(Player player, World world, Location loc, double radius) {
		loc.add(0, 0.5, 0);
		world.playSound(loc, Sound.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 1.5f, 1.3f);
		world.playSound(loc, Sound.ENTITY_WARDEN_ATTACK_IMPACT, SoundCategory.PLAYERS, 1.8f, 1);
		world.playSound(loc, Sound.ENTITY_GLOW_SQUID_SQUIRT, SoundCategory.PLAYERS, 1.4f, 1.4f);
		world.playSound(loc, Sound.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 1.2f, 1.2f);
		world.playSound(loc, Sound.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.25f, 0.9f);
		world.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.6f, 1.8f);

		new PartialParticle(Particle.SONIC_BOOM, loc).minimumCount(1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.FLASH, loc, 2).minimumCount(1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.ENCHANTMENT_TABLE, loc, 100).extra(radius).spawnAsPlayerActive(player);
		new PartialParticle(Particle.CRIT_MAGIC, loc, 250).extra(0.3 * radius).spawnAsPlayerActive(player);
		new PartialParticle(Particle.SCULK_SOUL, loc, 30).extra(0.05 * radius).spawnAsPlayerActive(player);
		new PPCircle(Particle.REDSTONE, loc, radius).countPerMeter(2).delta(0.1).data(CYAN).spawnAsPlayerActive(player);
		ParticleUtils.drawParticleCircleExplosion(player, loc, FastUtils.randomDoubleInRange(-10, 10), radius, 0,
			FastUtils.randomDoubleInRange(-10, 10), 50, 0.1f * (float) radius,
			true, 0, Particle.END_ROD);

		new BukkitRunnable() {
			int mTicks = 0;
			@Override
			public void run() {
				ParticleUtils.drawParticleCircleExplosion(player, loc, 1, radius, 0, 30 * mTicks, 60,
					5f * (float) radius, true, 0, Particle.SCRAPE);

				mTicks++;
				if (mTicks >= 6) {
					cancel();
				}
			}
		}.runTaskTimer(Plugin.getInstance(), 0, 1);
	}

	@Override
	public void onVortexSpawn(Player player, World world, Location loc, double enhancePullDuration) {
		world.playSound(loc, Sound.BLOCK_END_PORTAL_SPAWN, SoundCategory.PLAYERS, 0.2f, 1.8f);
		world.playSound(loc, Sound.BLOCK_PORTAL_TRAVEL, SoundCategory.PLAYERS, 0.1f, 1.6f);
	}

	@Override
	public void onVortexTick(Player player, Location loc, double radius, int tick) {
		Location l = loc.clone();
		new PartialParticle(Particle.ENCHANTMENT_TABLE, l, (int) radius).extra(radius).spawnAsPlayerActive(player);
		l.subtract(0, 1.5, 0);
		Vector vec = new Vector(radius, 0, 0);
		for (int i = 0; i < 3; i++) {
			Vector dir = VectorUtils.rotateTargetDirection(vec, i * 120 + tick * 6, 0);
			Location newL = l.clone().add(dir);
			new PartialParticle(Particle.CRIT_MAGIC, newL, 6).delta(0.2).extra(0.1).spawnAsPlayerActive(player);
			new PartialParticle(Particle.GLOW, newL, 2).delta(0.2).spawnAsPlayerActive(player);
			new PartialParticle(Particle.REDSTONE, newL, 2).delta(0.2).data(CYAN).spawnAsPlayerActive(player);
		}
	}

	@Override
	public String getBase64Head() {
		return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzc0MDBlYTE5ZGJkODRmNzVjMzlhZDY4MjNhYzRlZjc4NmYzOWY0OGZjNmY4NDYwMjM2NmFjMjliODM3NDIyIn19fQ==";
	}

	@Override
	public Team getTeam() {
		return ScoreboardUtils.getExistingTeamOrCreate("unpushable_aqua", NamedTextColor.AQUA);
	}
}
