package com.playmonumenta.plugins.cosmetics.skills.scout;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.DisplayEntityUtils;
import com.playmonumenta.plugins.utils.FastUtils;
import com.playmonumenta.plugins.utils.VectorUtils;
import org.bukkit.Color;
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
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class MountedArtilleryCS extends SharpshooterCS {

	public static final String NAME = "Mounted Artillery";

	private static final Particle.DustOptions ORANGE = new Particle.DustOptions(Color.fromRGB(255, 153, 51), 1.1f);
	private static final Particle.DustOptions YELLOW = new Particle.DustOptions(Color.fromRGB(255, 212, 128), 1.1f);
	private static final Particle.DustOptions LIGHT = new Particle.DustOptions(Color.fromRGB(255, 255, 204), 1.1f);

	private @Nullable BukkitRunnable mSwirlRunnable = null;
	private int mStacks = 0;

	@Override
	public Material getDisplayItem() {
		return Material.CROSSBOW;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void onShoot(Projectile proj, Player player) {
		DisplayEntityUtils.disguiseProjectile(proj, DisplayEntityUtils.generateRPItem(Material.TIPPED_ARROW, "Sentry's Arrow"),
			new Vector3f(1, 1, 1), new Vector3f(0, 0, -0.5f), new Quaternionf().rotateYXZ((float) Math.toRadians(90), 0f, (float) Math.toRadians(45)),
			(Location l, int tick) ->
				new PartialParticle(Particle.SMOKE_NORMAL, l, 1).delta(0.1).extra(0.01).spawnAsPlayerPassive(player));
		World world = player.getWorld();
		world.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 0.3f, 1.25f);
	}

	@Override
	public void hitEffect(Player player, LivingEntity enemy) {
		player.playSound(enemy.getLocation(), Sound.ENTITY_ARROW_HIT, SoundCategory.PLAYERS, 0.6f, 1.4f);
		player.playSound(enemy.getLocation(), Sound.ITEM_TRIDENT_HIT, SoundCategory.PLAYERS, 0.6f, 0.8f);
		player.playSound(enemy.getLocation(), "block.vault.break", SoundCategory.PLAYERS, 0.8f, 2f);
	}

	@Override
	public void stackCount(Player player, int stacks) {
		mStacks = stacks;
		// Create runnable on stack gain if not active
		if (mSwirlRunnable == null || mSwirlRunnable.isCancelled()) {
			mSwirlRunnable = new BukkitRunnable() {
				int mTicks = 0;

				@Override
				public void run() {
					if (!player.isOnline() || !player.isValid()) {
						cancel();
						return;
					}
					Location eyeLoc = player.getEyeLocation();
					Vector dir = eyeLoc.getDirection().setY(0).normalize();
					Vector up = VectorUtils.rotateTargetDirection(dir, 0, -90);
					eyeLoc.subtract(dir.multiply(0.5));
					int swirls = 0;
					if (mStacks == 30) {
						swirls = 3;
					} else if (mStacks >= 15) {
						swirls = 2;
					} else if (mStacks >= 1) {
						swirls = 1;
					}
					for (int i = 0; i < swirls; i++) {
						Vector vec = VectorUtils.rotateTargetDirection(up, i * (swirls == 3 ? 120 : 180) + mTicks * 8, 0).multiply(1.15);
						Particle.DustOptions color = i % 3 == 0 ? ORANGE : (i % 3 == 1 ? YELLOW : LIGHT);
						new PartialParticle(Particle.REDSTONE, eyeLoc.clone().add(vec), 1).data(color).delta(0.02).spawnAsPlayerPassive(player);
						new PartialParticle(Particle.SPELL_MOB_AMBIENT, eyeLoc.clone().add(vec), FastUtils.roundRandomly(0.4))
							.delta(color.getColor().getRed() / 255D, color.getColor().getGreen() / 255D, color.getColor().getBlue() / 255D).extra(1).directionalMode(true).spawnAsPlayerPassive(player);
					}
					mTicks++;
				}
			};
			mSwirlRunnable.runTaskTimer(Plugin.getInstance(), 0, 1);
		}
	}

	@Override
	public void invalidate() {
		if (mSwirlRunnable != null) {
			mSwirlRunnable.cancel();
		}
	}
}
