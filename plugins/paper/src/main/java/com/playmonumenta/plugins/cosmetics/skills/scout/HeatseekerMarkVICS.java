package com.playmonumenta.plugins.cosmetics.skills.scout;

import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.BlockUtils;
import com.playmonumenta.plugins.utils.FastUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.ParticleUtils;
import java.util.AbstractMap;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Fox;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public class HeatseekerMarkVICS extends HuntingCompanionCS {

	public static final String NAME = "Heatseeker Mark VI";

	@Override
	public Material getDisplayItem() {
		return Material.COPPER_INGOT;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public String getFoxName() {
		return "HeatseekerMarkVI";
	}

	@Override
	public void foxTick(LivingEntity summon, Player player, @Nullable LivingEntity target, int t) {
		((Fox) summon).setSitting(false);
		// Speed up smoke when moving
		if (t % 10 == 0 || (t % 5 == 0 && summon.isOnGround() && summon.getForwardsMovement() > 0)) {
			new PartialParticle(Particle.WHITE_SMOKE, summon.getLocation().add(0, 0.25, 0)).count(2).extra(0.03).spawnAsPlayerActive(player);
		}
		if (t % 4 == 0 && summon.isOnGround() && summon.getForwardsMovement() > 0) {
			summon.getWorld().playSound(summon.getLocation(), Sound.BLOCK_COPPER_STEP, 0.2f, 1f);
		}
	}

	@Override
	public void foxAmbient(World world, Location loc) {

	}

	@Override
	public void foxOnAggro(World world, Location loc) {
		world.playSound(loc, Sound.ITEM_SPYGLASS_USE, 1.4f, 0.75f);
	}

	@Override
	public void foxOnAttack(World world, Location loc) {
		world.playSound(loc, "block.vault.place", 1.2f, 1f);
		world.playSound(loc, "block.vault.place", 1.2f, 0.75f);
		world.playSound(loc, Sound.ENTITY_IRON_GOLEM_DAMAGE, 0.8f, 1.2f);
	}

	@Override
	public void onPounce(World world, Location loc, Player player, LivingEntity summon, double radius) {
		world.playSound(loc, Sound.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 0.7f, 1.6f);
		world.playSound(loc, Sound.ENTITY_IRON_GOLEM_DEATH, SoundCategory.PLAYERS, 0.7f, 1.2f);
		world.playSound(loc, Sound.ENTITY_IRON_GOLEM_HURT, SoundCategory.PLAYERS, 1.2f, 1.2f);
		world.playSound(loc, Sound.ENTITY_IRON_GOLEM_DAMAGE, SoundCategory.PLAYERS, 1.2f, 0.8f);
		world.playSound(loc, Sound.ENTITY_WARDEN_ATTACK_IMPACT, SoundCategory.PLAYERS, 1.2f, 1f);
		world.playSound(loc, Sound.ENTITY_ALLAY_HURT, SoundCategory.PLAYERS, 1f, 1f);
		Material ground = LocationUtils.fallToGround(loc, 0).add(0, -0.5, 0).getBlock().getType();
		if (ground == Material.AIR) {
			ground = Material.COPPER_BLOCK;
		}
		BlockData block = ground.createBlockData();
		ParticleUtils.explodingRingEffect(Plugin.getInstance(), loc, radius, 0, 4,
			List.of(
				new AbstractMap.SimpleEntry<Double, ParticleUtils.SpawnParticleAction>(1.0, (Location location) ->
					new PartialParticle(Particle.BLOCK_CRACK, location, 1)
						.data(block).directionalMode(true).spawnAsPlayerActive(player))
			)
		);
		new PartialParticle(Particle.LAVA, loc, 10).spawnAsPlayerActive(player);
		loc.setPitch(0);
		ParticleUtils.drawParticleCircleExplosion(player, loc, 0, radius, 0, 0, 15, 0.4f,
			true, 0, Particle.SMALL_FLAME);
		ParticleUtils.drawParticleCircleExplosion(player, loc, 0, radius, 0, 0, 35, 0.24f,
			true, 0, Particle.FLAME);
		new PartialParticle(Particle.FLASH, loc).minimumCount(1).spawnAsPlayerActive(player);
		new PPCircle(Particle.EXPLOSION_NORMAL, loc, radius).countPerMeter(1).extra(0.08).spawnAsPlayerActive(player);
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
	public void onJump(World world, Location loc, Player player, LivingEntity summon, LivingEntity target) {
		world.playSound(loc, Sound.ENTITY_WARDEN_ATTACK_IMPACT, 1.5f, 1.25f);
		world.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BIT, 1.8f, Constants.NotePitches.FS12);
		new PartialParticle(Particle.NOTE, loc.clone().add(0, 0.5, 0), 1, 0.25, 0, 0.25).extra(FastUtils.randomIntInRange(0, 24)).spawnAsPlayerActive(player);
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
			world.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BIT, 1.8f, Constants.NotePitches.B17);
			new PartialParticle(Particle.NOTE, loc.clone().add(0, 0.75, 0), 1, 0.25, 0, 0.25).extra(FastUtils.randomIntInRange(0, 24)).spawnAsPlayerActive(player);
		}, 1);
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
			world.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BIT, SoundCategory.PLAYERS, 1.8f, Constants.NotePitches.E22);
			new PartialParticle(Particle.NOTE, loc.clone().add(0, 1, 0), 1, 0.25, 0, 0.25).extra(FastUtils.randomIntInRange(0, 24)).spawnAsPlayerActive(player);
		}, 2);
	}

	@Override
	public void foxOnTeleport(World world, Location loc, Player player, LivingEntity summon) {

	}

	@Override
	public void pounceTick(LivingEntity summon, Player player, @Nullable LivingEntity target, int t) {
		new PartialParticle(Particle.TRIAL_SPAWNER_DETECTION, summon.getLocation(), 2).delta(0.15).extra(0.1).spawnAsPlayerActive(player);
	}
}
