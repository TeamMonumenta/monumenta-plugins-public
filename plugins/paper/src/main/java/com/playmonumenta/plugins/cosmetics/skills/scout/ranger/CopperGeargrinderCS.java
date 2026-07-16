package com.playmonumenta.plugins.cosmetics.skills.scout.ranger;

import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.DisplayEntityUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.FastUtils;
import com.playmonumenta.plugins.utils.ParticleUtils;
import java.util.HashMap;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.Nullable;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public class CopperGeargrinderCS extends RendingRazorCS {

	public static final String NAME = "Copper Geargrinder";

	private float mStartingAngle = 0;
	private final HashMap<Integer, ItemDisplay> mRazorDisplayMap = new HashMap<>();

	@Override
	public Material getDisplayItem() {
		return Material.CUT_COPPER_SLAB;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public Material getSpinningMaterial() {
		return Material.GOLDEN_HOE;
	}

	@Override
	public String getSpinningName() {
		return "Copper Geargrinder";
	}

	@Override
	public void razorCast(Player player) {
		final World world = player.getWorld();
		final Location playerLoc = player.getLocation();
		mStartingAngle = player.getLocation().getYaw();
		world.playSound(playerLoc, Sound.ITEM_TRIDENT_RIPTIDE_1, SoundCategory.PLAYERS, 0.5f, 1.2f);
		world.playSound(playerLoc, Sound.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 1, 0.7f);
		world.playSound(playerLoc, Sound.ENTITY_WITCH_THROW, SoundCategory.PLAYERS, 1, 0.7f);
		world.playSound(playerLoc, Sound.ENTITY_BREEZE_SHOOT, SoundCategory.PLAYERS, 1, 2);
		world.playSound(playerLoc, "block.vault.insert_item_fail", SoundCategory.PLAYERS, 1, 1.2f);
	}

	@Override
	public void tick(Player player, World world, Location loc, double bladeRadius, int degrees) {
		world.playSound(loc, Sound.ITEM_AXE_SCRAPE, SoundCategory.PLAYERS, 1f, 0.9f);
		world.playSound(loc, Sound.BLOCK_COPPER_DOOR_CLOSE, SoundCategory.PLAYERS, 0.6f, 2f);

		float pitch = FastUtils.randomFloatInRange(8, 35) * (FastUtils.RANDOM.nextBoolean() ? -1.0f : 0.5f);
		loc.setPitch(pitch);
		loc.setYaw(mStartingAngle - degrees + 15);

		if (degrees % 120 == 0) {
			final int rings = (int) Math.round(bladeRadius);
			for (int i = 0; i < 2; i++) {
				if (i == 1) {
					loc.setYaw(loc.getYaw() + 180);
				}

				ParticleUtils.drawHalfArc(loc, bladeRadius / 2, 180, -50, 100, rings, 0.5, false, 90,
					(pLoc, ring, angleProgress) -> {
					if (ring == rings) {
						new PartialParticle(Particle.CRIT, pLoc, 1).delta(0.05).extra(0.1).spawnAsPlayerActive(player);
					} else {
						new PartialParticle(Particle.DUST_COLOR_TRANSITION, pLoc, 1)
							.data(new Particle.DustTransition(ParticleUtils.getTransition(
								Color.fromRGB(255, 153, 51),
								Color.fromRGB(255, 212, 128),
								(double) ring / (rings - 1)
							), Color.fromRGB(255, 153, 51), 0.7f + 0.6f * (float) angleProgress * ring / rings))
							.spawnAsPlayerActive(player);
					}
				});
			}
		}
	}

	@Override
	public void razorHit(final Player player, final Location location) {
		World world = player.getWorld();
		new PartialParticle(Particle.ELECTRIC_SPARK, location).count(15).delta(0.2).extra(1).spawnAsPlayerActive(player);
		world.playSound(location, Sound.ITEM_TRIDENT_RETURN, SoundCategory.PLAYERS, 1.2f, 0.9f);
		world.playSound(location, "block.vault.break", SoundCategory.PLAYERS, 1.5f, 0.8f);
	}

	@Override
	public void razorPierce(Player player, Location location) {
		World world = player.getWorld();
		new PartialParticle(Particle.ELECTRIC_SPARK, location).count(10).delta(0.2).extra(0.5).spawnAsPlayerActive(player);
		world.playSound(location, Sound.ITEM_TRIDENT_HIT, SoundCategory.PLAYERS, 1f, 0.8f);
		world.playSound(location, Sound.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, SoundCategory.PLAYERS, 0.2f, 1.1f);
		world.playSound(location, "block.vault.break", SoundCategory.PLAYERS, 1.2f, 1.2f);
	}

	@Override
	public void razorReturned(final Location playerLoc, int startingTick) {
		final World world = playerLoc.getWorld();
		world.playSound(playerLoc, Sound.ENTITY_EVOKER_CAST_SPELL, 0.4f, 1.6f);
		world.playSound(playerLoc, "block.vault.insert_item", 1.4f, 1.3f);
		world.playSound(playerLoc, Sound.ENTITY_WITCH_THROW, 1, 0.7f);
	}

	@Override
	public void onDeath() {
		// Just in case the player dies / unloads, hopefully proof against memory leaks
		for (ItemDisplay display : mRazorDisplayMap.values()) {
			if (display != null && display.isValid()) {
				display.remove();
			}
		}
		mRazorDisplayMap.clear();
	}

	@Override
	public void addItemDisplay(Player player, double radius) {
		int currentTick = Bukkit.getCurrentTick();
		Location loc = player.getLocation();

		if (mRazorDisplayMap.get(currentTick) != null) {
			mRazorDisplayMap.get(currentTick).remove();
		}

		float size = (float) (radius + sizeOffset());

		mRazorDisplayMap.put(currentTick,
			loc.getWorld().spawn(loc, ItemDisplay.class));
		EntityUtils.setRemoveEntityOnUnload(mRazorDisplayMap.get(currentTick));
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(),
			() -> {
				if (mRazorDisplayMap.get(currentTick) != null) {
					mRazorDisplayMap.get(currentTick).remove();
				}
				mRazorDisplayMap.remove(currentTick);
			}, Constants.TICKS_PER_MINUTE);
		mRazorDisplayMap.get(currentTick).setItemStack(DisplayEntityUtils.generateRPItem(getSpinningMaterial(), getSpinningName()));
		mRazorDisplayMap.get(currentTick).setTransformation(
			new Transformation(
				new Vector3f(),
				new AxisAngle4f(),
				new Vector3f(size, size, size / 2),
				new AxisAngle4f()
			));
		mRazorDisplayMap.get(currentTick).setTeleportDuration(2);
		mRazorDisplayMap.get(currentTick).setInterpolationDelay(0);
	}

	@Override
	public void spinDisplay(Location location, int startingTick) {
		ItemDisplay display = mRazorDisplayMap.get(startingTick);
		if (display != null) {
			Location loc = location.clone();
			loc.setYaw(80 * (startingTick - Bukkit.getCurrentTick()));
			loc.setPitch(90);
			display.teleport(loc);
		}
	}

	@Override
	public void removeDisplay(int startingTick) {
		ItemDisplay display = mRazorDisplayMap.remove(startingTick);
		if (display != null) {
			display.remove();
		}
	}
}
