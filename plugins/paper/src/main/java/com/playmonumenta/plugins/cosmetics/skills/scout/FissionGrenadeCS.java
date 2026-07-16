package com.playmonumenta.plugins.cosmetics.skills.scout;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.BlockUtils;
import com.playmonumenta.plugins.utils.FastUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.ParticleUtils;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.jetbrains.annotations.Nullable;

public class FissionGrenadeCS extends ShrapnelBombCS {

	public static final String NAME = "Fission Grenade";

	private static final Particle.DustOptions ORANGE = new Particle.DustOptions(Color.fromRGB(255, 153, 51), 1.3f);
	private static final Particle.DustOptions LIGHT = new Particle.DustOptions(Color.fromRGB(255, 255, 204), 1.4f);

	@Override
	public Material getDisplayItem() {
		return Material.DEEPSLATE_COPPER_ORE;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void bombShoot(World world, Player player) {
		Location loc = LocationUtils.getHalfHeightLocation(player);

		world.playSound(loc, Sound.ENTITY_CREEPER_PRIMED, SoundCategory.PLAYERS, 1f, 2f);
		world.playSound(loc, Sound.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 1f, 0.75f);
		world.playSound(loc, Sound.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 1f, 1f);
		world.playSound(loc, Sound.ITEM_SPYGLASS_USE, SoundCategory.PLAYERS, 1f, 1f);
	}

	@Override
	public void bombTick(World world, Player player, Projectile bomb, int tick) {
		if (tick % 10 == 0) {
			world.playSound(bomb.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, SoundCategory.PLAYERS, 0.8f, 1.333f);
		} else if (tick % 10 == 5) {
			world.playSound(bomb.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, SoundCategory.PLAYERS, 0.8f, 1f);
		}
	}

	@Override
	public void bombExplode(World world, Player player, Location loc, double radius) {
		loc.setPitch(0);

		new PartialParticle(Particle.GUST, loc, 2).minimumCount(1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.FLAME, loc).count(50).extraRange(0.05, 0.2).spawnAsPlayerActive(player);
		new PartialParticle(Particle.SMOKE_NORMAL, loc).count(30).extraRange(0.05, 0.2).spawnAsPlayerActive(player);
		new PartialParticle(Particle.CAMPFIRE_COSY_SMOKE, loc).count(20).extraRange(0.025, 0.1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.REDSTONE, loc).count(25).delta(0.25 * radius).data(LIGHT).spawnAsPlayerActive(player);
		new PartialParticle(Particle.LAVA, loc).count(15).spawnAsPlayerActive(player);
		new PPCircle(Particle.REDSTONE, loc.clone().subtract(0, 0.15, 0), radius).countPerMeter(2.5).delta(0.1).data(ORANGE).spawnAsPlayerActive(player);

		ParticleUtils.drawParticleCircleExplosion(player, loc.clone().subtract(0, 0.15, 0), 0, radius, 0, 0, 25, 0.4f,
			true, 0, Particle.EXPLOSION_NORMAL);
		ParticleUtils.drawParticleCircleExplosion(player, loc, 0, radius, 0, 0, 50, 0.24f,
			true, 0, Particle.TRIAL_SPAWNER_DETECTION);

		world.playSound(loc, Sound.BLOCK_DECORATED_POT_SHATTER, SoundCategory.PLAYERS, 1.3f, 1.0f);
		world.playSound(loc, Sound.BLOCK_DECORATED_POT_SHATTER, SoundCategory.PLAYERS, 1.3f, 1.333f);
		world.playSound(loc, Sound.BLOCK_DECORATED_POT_SHATTER, SoundCategory.PLAYERS, 1.3f, 0.75f);
		world.playSound(loc, Sound.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.8f, 1f);
		world.playSound(loc, Sound.ENTITY_SKELETON_CONVERTED_TO_STRAY, SoundCategory.PLAYERS, 1f, 0.8f);
		world.playSound(loc, Sound.ENTITY_IRON_GOLEM_DAMAGE, SoundCategory.PLAYERS, 1.6f, 0.5f);
		world.playSound(loc, Sound.BLOCK_PISTON_EXTEND, SoundCategory.PLAYERS, 1f, 1f);
		world.playSound(loc, Sound.ENTITY_ALLAY_HURT, SoundCategory.PLAYERS, 0.6f, 0.7f);
		world.playSound(loc, Sound.BLOCK_CONDUIT_DEACTIVATE, SoundCategory.PLAYERS, 0.4f, 0.8f);

		List<Block> blocks = BlockUtils.getBlocksInCylinder(loc, Math.min(3, radius - 1), 3);
		blocks.removeIf(b -> !b.isSolid());
		int entityId = FastUtils.randomIntInRange(0, 999999);
		for (int i = 0; i < blocks.size(); i++) {
			Location blockLoc = blocks.get(i).getLocation();
			double distance = BlockUtils.getCenterBlockLocation(blocks.get(i)).distance(loc);
			final int finalI = i;
			if (FastUtils.RANDOM.nextDouble() <= 1 - 0.1 * Math.pow(distance, 2)) {
				Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () ->
					player.sendBlockDamage(blockLoc, FastUtils.randomFloatInRange(0.75f - 0.2f * (float) distance, 1 - 0.25f * (float) distance), entityId + finalI),
					(long) distance);
				Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () ->
					player.sendBlockDamage(blockLoc, 0, entityId + finalI),
					40 - (long) distance);
			}
		}
	}

	@Override
	public void bombEnhancementExplode(World world, Player player, Location loc, double radius) {
		Location locParticle = loc.clone().add(0, 0.2, 0);
		locParticle.setPitch(0);

		ParticleUtils.drawParticleCircleExplosion(player, locParticle, 0, radius, 0, 0, 45, 0.24f,
			true, 0, Particle.TRIAL_SPAWNER_DETECTION);
		ParticleUtils.drawParticleCircleExplosion(player, locParticle, 0, radius, 0, 0, 10, 0.24f,
			true, 0, Particle.LAVA);

		new PartialParticle(Particle.EXPLOSION_LARGE, loc, 1).minimumCount(1).spawnAsPlayerActive(player);
		new PartialParticle(Particle.CAMPFIRE_COSY_SMOKE, loc, 15).extra(0.15).spawnAsPlayerActive(player);
	}

	@Override
	public Material getShrapnelItem() {
		return Material.DEEPSLATE_COPPER_ORE;
	}

	@Override
	public void shrapnelTick(World world, Player player, Location loc) {
		new PartialParticle(Particle.SMOKE_NORMAL, loc, 5, 0.075, 0.075, 0.075).spawnAsPlayerActive(player);
		new PartialParticle(Particle.BLOCK_CRACK, loc, 5, 0.05, 0.05, 0.05)
			.data(Material.DEEPSLATE_COPPER_ORE.createBlockData())
			.spawnAsPlayerActive(player);
		new PartialParticle(Particle.BLOCK_CRACK, loc, 3, 0.075, 0.075, 0.075)
			.data(Material.COPPER_BLOCK.createBlockData())
			.spawnAsPlayerActive(player);
	}

	@Override
	public String getBase64Head() {
		return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzMyNzc1OGZiMzg1MmI4NzRlMTJhMzFkOTBiNmNjYWY3N2M3ZGU4MjE1YWI4NDM3MDNjNzY2ODI1NDRiNjA3In19fQ==";
	}

	@Override
	public void firstStrike(World world, Player player, LivingEntity target) {
		Location loc = target.getLocation();

		world.playSound(loc, Sound.BLOCK_DECORATED_POT_SHATTER, SoundCategory.PLAYERS, 1f, 1.0f);
		world.playSound(loc, Sound.BLOCK_DECORATED_POT_SHATTER, SoundCategory.PLAYERS, 1f, 1.333f);
		world.playSound(loc, Sound.BLOCK_DECORATED_POT_SHATTER, SoundCategory.PLAYERS, 1f, 0.75f);
		world.playSound(loc, Sound.ENTITY_IRON_GOLEM_DAMAGE, SoundCategory.PLAYERS, 1.2f, 0.5f);
	}
}
