package com.playmonumenta.plugins.cosmetics.skills.scout;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.particle.PPLine;
import com.playmonumenta.plugins.particle.PPSpiral;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.ParticleUtils;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;

public class FirewallCS extends PartingShotCS {

	public static final String NAME = "Firewall";

	@Override
	public Material getDisplayItem() {
		return Material.FIRE_CHARGE;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void dodge(World world, Player player, Location loc, double radius) {
		world.playSound(loc, Sound.ITEM_TRIDENT_RIPTIDE_3, SoundCategory.PLAYERS, 1.2f, 0.9f);
		world.playSound(loc, Sound.ENTITY_GLOW_SQUID_AMBIENT, SoundCategory.PLAYERS, 1.8f, 0.9f);
		world.playSound(loc, Sound.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.75f, 0.9f);
		world.playSound(loc, Sound.BLOCK_CONDUIT_DEACTIVATE, SoundCategory.PLAYERS, 1.5f, 0.6f);
		world.playSound(loc, Sound.ENTITY_BREEZE_SHOOT, SoundCategory.PLAYERS, 0.5f, 1.2f);
		world.playSound(loc, Sound.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1f, 1.1f);
		world.playSound(loc, Sound.BLOCK_CANDLE_EXTINGUISH, SoundCategory.PLAYERS, 1.5f, 0.8f);
		world.playSound(loc, "block.vault.break", SoundCategory.PLAYERS, 1f, 0.8f);

		new PartialParticle(Particle.FLAME, LocationUtils.getHalfHeightLocation(player))
			.count(60)
			.delta(0.2, 0.2, 0.2)
			.extra(0.25f)
			.spawnAsPlayerActive(player);

		loc.setPitch(0);
		loc.add(0, 0.25, 0);

		new PPSpiral(Particle.SQUID_INK, loc, radius).ticks(10).extra(0.02).countPerBlockPerCurve(3).spawnAsPlayerActive(player);
		ParticleUtils.drawParticleCircleExplosion(player, loc, 0, 1, 1, 0,
			50, 1f, false, 0, Particle.SQUID_INK);

		new BukkitRunnable() {
			int mTicks = 0;

			@Override
			public void run() {
				new PPCircle(Particle.WAX_ON, loc, radius).ringMode(true).delta(0.1, 1, 0.05)
					.extraRange(3, 36 - 0.6 * mTicks).directionalMode(true).rotateDelta(true)
					.countPerMeter(1 - 0.04 * mTicks).spawnAsPlayerActive(player);
				new PPCircle(Particle.TRIAL_SPAWNER_DETECTION, loc, radius).ringMode(true).delta(0.2, 1, 0.1)
					.extraRange(0.1, 0.6 - 0.01 * mTicks).directionalMode(true).rotateDelta(true)
					.countPerMeter(1.5 - 0.06 * mTicks).spawnAsPlayerActive(player);
				if (mTicks >= 20) {
					cancel();
				}
				mTicks++;
			}
		}.runTaskTimer(Plugin.getInstance(), 0, 1);
	}

	@Override
	public void tickEffect(Player player, boolean fourHertz, boolean twoHertz, boolean oneHertz) {
		new PartialParticle(Particle.SMALL_FLAME, LocationUtils.getHalfHeightLocation(player))
			.count(3)
			.delta(0.2, 0.5, 0.2)
			.extra(0.1f)
			.spawnAsPlayerBuff(player);
	}

	@Override
	public void shoot(World world, Player player, Location loc, Projectile proj) {
		world.playSound(loc, Sound.ITEM_TRIDENT_RIPTIDE_1, SoundCategory.PLAYERS, 1.2f, 1.1f);
		world.playSound(loc, Sound.BLOCK_CANDLE_EXTINGUISH, SoundCategory.PLAYERS, 1.5f, 0.8f);
		world.playSound(loc, Sound.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 1.2f, 0.8f);
		world.playSound(loc, Sound.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 2f, 0.5f);
	}

	@Override
	public void hitMob(World world, Player player, Location loc) {
		world.playSound(loc, Sound.BLOCK_CONDUIT_ATTACK_TARGET, SoundCategory.PLAYERS, 1.5f, 2f);
		new PartialParticle(Particle.SQUID_INK, loc).minimumCount(1).count(5).delta(0.1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.SMOKE_LARGE, loc).count(10).delta(0.1).extra(0.25f).spawnAsPlayerActive(player);
	}

	@Override
	public void expire(World world, Player player, Location loc) {
		world.playSound(loc, Sound.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.8f, 0.9f);
	}

	@Override
	public String getDummyName() {
		return "ConnectionJammer";
	}

	@Override
	public void revealStart(World world, Player player, Location loc, double radius, List<LivingEntity> mobs) {
		new PartialParticle(Particle.FLASH, loc).count(1).minimumCount(1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.GUST, loc).count(1).minimumCount(1).spawnAsPlayerActive(player);

		new PartialParticle(Particle.SQUID_INK, loc).count(25).extraRange(0.2, 0.4).spawnAsPlayerActive(player);

		Location startLoc = loc.clone().add(0, 0.5, 0);
		mobs.forEach(m ->
			new PPLine(Particle.WAX_ON, startLoc, LocationUtils.getEntityCenter(m))
				.countPerMeter(4).delay(4).delta(0.04).extra(1).spawnAsPlayerActive(player));

		world.playSound(loc, "block.vault.break", SoundCategory.PLAYERS, 2f, 0.8f);
		world.playSound(loc, Sound.BLOCK_CONDUIT_AMBIENT_SHORT, SoundCategory.PLAYERS, 1.5f, 2f);
		world.playSound(loc, Sound.BLOCK_CONDUIT_AMBIENT_SHORT, SoundCategory.PLAYERS, 1.5f, 1.5f);
		world.playSound(loc, Sound.BLOCK_CONDUIT_AMBIENT_SHORT, SoundCategory.PLAYERS, 1.5f, 1f);
		world.playSound(loc, Sound.ENTITY_ELDER_GUARDIAN_CURSE, SoundCategory.PLAYERS, 0.2f, 1.4f);
	}

	@Override
	public void revealOnTarget(World world, Player player, LivingEntity mob) {
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () ->
			new PartialParticle(Particle.SMALL_FLAME, LocationUtils.getEntityCenter(mob), 25).extra(0.15).spawnAsPlayerActive(player),
			4);
	}
}
