package com.playmonumenta.plugins.bosses.spells.aurora;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.ChargeUpManager;
import com.playmonumenta.plugins.bosses.bosses.aurora.Aurora;
import com.playmonumenta.plugins.bosses.spells.Spell;
import com.playmonumenta.plugins.bosses.spells.aurora.SpellCelestialPillars.Pillar;
import com.playmonumenta.plugins.cosmetics.skills.rogue.StarCosmeticsFunctions;
import com.playmonumenta.plugins.effects.CustomDamageOverTime;
import com.playmonumenta.plugins.effects.DamageImmunity;
import com.playmonumenta.plugins.events.DamageEvent.DamageType;
import com.playmonumenta.plugins.integrations.LibraryOfSoulsIntegration;
import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.particle.PPExplosion;
import com.playmonumenta.plugins.particle.PPPillar;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.potion.PotionManager.PotionID;
import com.playmonumenta.plugins.tracking.TrackingManager;
import com.playmonumenta.plugins.utils.DamageUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.FastUtils;
import com.playmonumenta.plugins.utils.Hitbox;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.plugins.utils.MovementUtils;
import com.playmonumenta.plugins.utils.PlayerUtils;
import com.playmonumenta.plugins.utils.PotionUtils;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import com.playmonumenta.scriptedquests.growables.GrowableAPI;
import com.playmonumenta.structures.StructuresAPI;
import java.util.EnumSet;
import java.util.List;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class SpellSupernova extends Spell {
	private static final int ENRAGE_TIME = 80 * 20;
	private static final String ENRAGE_NAME = "Supernova (☠)";
	private static final String SPELL_NAME = "Weak Supernova";
	private static final List<List<Vector>> STARS = List.of(
		StarCosmeticsFunctions.interpolatePolygon(StarCosmeticsFunctions.generateStarVertices(4, 4.5, 1.7, false, false), 15),
		StarCosmeticsFunctions.interpolatePolygon(StarCosmeticsFunctions.generateStarVertices(4, 4.5, 2.0, false, false), 15),
		StarCosmeticsFunctions.interpolatePolygon(StarCosmeticsFunctions.generateStarVertices(5, 4.5, 1.5, false, false), 15)
	);
	private static final int LEVITATION_TIME = 4 * 20;
	private static final Vector NEGATIVE_CORNER = Pillar.GREEN.getOffset();
	private static final Vector POSITIVE_CORNER = Pillar.RED.getOffset();
	private static final int SLOW_FALL_DURATION = 3 * 20;

	private final Plugin mPlugin;
	private final LivingEntity mBoss;
	private final Location mCenter;
	private final Location mRaisedCenter;
	private final Location mSupernovaCenter;

	private final ChargeUpManager mChargeUpManager;

	public SpellSupernova(Plugin plugin, LivingEntity boss, Location center) {
		mPlugin = plugin;
		mBoss = boss;
		mCenter = center;
		mRaisedCenter = mCenter.clone().add(0, 32, 0);
		mSupernovaCenter = mRaisedCenter.clone().add(0, 20, 0);

		mChargeUpManager = new ChargeUpManager(boss,
			ENRAGE_TIME,
			Component.text("Casting ", NamedTextColor.RED).append(Component.text(ENRAGE_NAME, NamedTextColor.LIGHT_PURPLE)),
			BossBar.Color.RED,
			BossBar.Overlay.PROGRESS,
			Aurora.DETECTION_RANGE
		);
	}

	@Override
	public void run() {
		run(() -> {
		});
	}

	public void run(Runnable onFinish) {
		mChargeUpManager.setTime(0);

		mBoss.teleport(mSupernovaCenter);
		mBoss.setVelocity(new Vector());

		Entity hitMe = LibraryOfSoulsIntegration.summon(mSupernovaCenter, "HitMe");
		if (hitMe == null) {
			MMLog.severe("Soul \"HitMe\" doesn't exist!");
			return;
		}
		EnumSet<DamageType> allButMelee = EnumSet.allOf(DamageType.class);
		allButMelee.remove(DamageType.MELEE);
		mPlugin.mEffectManager.addEffect(hitMe, "MeleeDamageOnly", new DamageImmunity(99999999, allButMelee));

		mBoss.setInvulnerable(true);
		mBoss.setGravity(true);
		mBoss.setAI(false);

		EntityUtils.selfRoot(mBoss, ENRAGE_TIME);

		EntityUtils.getNearbyMobs(mCenter, Aurora.ARENA_RADIUS + 12, mBoss).forEach(entity -> {
			new PartialParticle(Particle.SOUL_FIRE_FLAME, entity.getLocation())
				.count(25)
				.extra(0.15)
				.spawnAsBoss();

			entity.remove();
		});

		List<Player> players = Aurora.playersInRange(mCenter);

		for (Player player : players) {
			mPlugin.mEffectManager.addEffect(player, "SpaceInversionImmunity", new DamageImmunity(LEVITATION_TIME, EnumSet.allOf(DamageType.class)));
			mPlugin.mPotionManager.addPotion(player, PotionID.BOSS, new PotionEffect(PotionEffectType.LEVITATION, LEVITATION_TIME, 4, true, false, false));
			player.setVelocity(new Vector(0, 2, 0));
			ScoreboardUtils.addEntityToTeam(player, TrackingManager.UNPUSHABLE_TEAM);

			Location loc = mRaisedCenter.clone().add(FastUtils.randomBoolean() ? POSITIVE_CORNER : NEGATIVE_CORNER);
			GrowableAPI.grow("AuroraParkour", mSupernovaCenter.clone().subtract(0, 1, 0), 1, 8, false);
			player.sendMessage(Component.text("You feel your Loamskattar Catalyst inverting the space between you and Aurora...", NamedTextColor.AQUA));
			Bukkit.getScheduler().runTaskLater(mPlugin, () -> {
				player.teleport(loc);
				player.setVelocity(new Vector(0, 0.5, 0));
				player.playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.5f, 0.1f);
				player.playSound(player, Sound.BLOCK_TRIAL_SPAWNER_SPAWN_MOB, SoundCategory.PLAYERS, 1.5f, 0.5f);
				mPlugin.mPotionManager.addPotion(player, PotionID.BOSS, new PotionEffect(PotionEffectType.BLINDNESS, 10, 0, true, false, false));

				player.setFireTicks(0);
				PotionUtils.clearNegatives(mPlugin, player);

				player.sendMessage(Component.text("Aurora and Delfia are preparing a devastating attack, reach the center to break their focus!", NamedTextColor.GRAY));
			}, LEVITATION_TIME);
		}

		World world = mBoss.getWorld();
		world.playSound(mSupernovaCenter, Sound.BLOCK_TRIAL_SPAWNER_SPAWN_MOB, SoundCategory.HOSTILE, 9.0f, 0.9f);
		world.playSound(mSupernovaCenter, Sound.BLOCK_PORTAL_TRAVEL, SoundCategory.HOSTILE, 9.0f, 0.9f);
		world.playSound(mSupernovaCenter, Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.HOSTILE, 9.0f, 1.25f);
		world.playSound(mSupernovaCenter, Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, SoundCategory.HOSTILE, 9.0f, 0.5f);

		BukkitRunnable bukkitRunnable = new BukkitRunnable() {
			@Override
			public void run() {
				if (mChargeUpManager.nextTick()) {
					world.playSound(mSupernovaCenter, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 4.0f, 0.1f);
					world.playSound(mSupernovaCenter, Sound.BLOCK_BEACON_DEACTIVATE, SoundCategory.HOSTILE, 4.0f, 1.0f);
					world.playSound(mSupernovaCenter, Sound.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.HOSTILE, 4.0f, 0.1f);
					world.playSound(mSupernovaCenter, Sound.AMBIENT_CRIMSON_FOREST_MOOD, SoundCategory.HOSTILE, 9.0f, 1.5f, 500);
					world.playSound(mSupernovaCenter, Sound.AMBIENT_CRIMSON_FOREST_MOOD, SoundCategory.HOSTILE, 9.0f, 1.5f, 500);

					new PartialParticle(Particle.EXPLOSION_LARGE, mSupernovaCenter)
						.minimumCount(1)
						.extra(4)
						.spawnAsBoss();

					new PPExplosion(Particle.SOUL_FIRE_FLAME, mSupernovaCenter)
						.count(350)
						.delta(0, 0.5, 0)
						.speed(2)
						.spawnAsBoss();

					new PPExplosion(Particle.SMOKE_LARGE, mSupernovaCenter)
						.count(200)
						.delta(0, 1, 0)
						.speed(3)
						.spawnAsBoss();

					for (Player player : players) {
						mPlugin.mEffectManager.addEffect(player, "Death", new CustomDamageOverTime(20, 1, 2, null, null, DamageType.AILMENT));
						Bukkit.getScheduler().runTaskLater(mPlugin, () -> PlayerUtils.killPlayer(player, mBoss, ENRAGE_NAME), 20);
					}
					this.cancel();
					return;
				}

				int tick = mChargeUpManager.getTime();
				double progress = (double) tick / mChargeUpManager.getChargeTime();

				new PPPillar(Particle.SCULK_CHARGE, mSupernovaCenter, 2)
					.count((int) (50 * progress))
					.delta(0.5)
					.data(FastUtils.randomFloatInRange(0, 6.2f))
					.extra(0.1)
					.spawnAsBoss();

				for (Player player : players) {
					if (player.getY() < mRaisedCenter.getY()) {
						player.setFallDistance(0);
						player.teleport(mRaisedCenter.clone().add(FastUtils.randomBoolean() ? POSITIVE_CORNER : NEGATIVE_CORNER));
						player.setVelocity(new Vector(0, 0.25, 0));
						player.playSound(player, Sound.ITEM_ARMOR_EQUIP_NETHERITE, SoundCategory.HOSTILE, 0.9f, 0.9f);
					} else if (!hitMe.isValid()) {
						Hitbox.SphereHitbox hitbox = new Hitbox.SphereHitbox(mSupernovaCenter, 4);
						for (Player otherPlayer : players) {
							Bukkit.getScheduler().runTaskLater(mPlugin, () -> {
								mPlugin.mPotionManager.addPotion(otherPlayer, PotionID.BOSS, new PotionEffect(PotionEffectType.SLOW_FALLING, SLOW_FALL_DURATION, 0));
								otherPlayer.setVelocity(new Vector(0, -1.0, 0));
							}, 12);
							if (hitbox.intersects(otherPlayer.getBoundingBox())) {
								DamageUtils.damage(mBoss, player, DamageType.BLAST, 10, null, false, false, SPELL_NAME);
								MovementUtils.knockAway(mSupernovaCenter, player, 0.8f, 0, false);
							}
						}

						new PartialParticle(Particle.SONIC_BOOM, mSupernovaCenter).minimumCount(1).spawnAsBoss();
						new PartialParticle(Particle.SCULK_SOUL, mSupernovaCenter)
							.count(120)
							.extra(0.5)
							.spawnAsBoss();
						new PartialParticle(Particle.END_ROD, mSupernovaCenter)
							.count(60)
							.extra(0.4)
							.spawnAsBoss();

						world.playSound(mSupernovaCenter, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 4.0f, 2.0f);
						world.playSound(mSupernovaCenter, Sound.ENTITY_ZOMBIE_VILLAGER_CONVERTED, SoundCategory.HOSTILE, 4.0f, 0.8f);
						world.playSound(mSupernovaCenter, Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, SoundCategory.HOSTILE, 4.0f, 0.1f);
						world.playSound(mSupernovaCenter, Sound.BLOCK_BEACON_DEACTIVATE, SoundCategory.HOSTILE, 4.0f, 1.0f);

						onFinish.run();
						mBoss.setAI(true);
						mBoss.setInvulnerable(false);

						this.cancel();
						return;
					}
				}
				if (tick % 20 == 0) {
					double angle = FastUtils.randomDoubleInRange(0, 2 * Math.PI);
					for (Vector vector : STARS.get((tick / 20) % 3)) {
						Location loc = mSupernovaCenter.clone().add(vector.rotateAroundY(angle));
						new PartialParticle(Particle.END_ROD, loc).spawnAsBoss();
					}
					new PPCircle(Particle.TRIAL_SPAWNER_DETECTION, mSupernovaCenter, 2.5)
						.count(60)
						.spawnAsBoss();
					world.playSound(mSupernovaCenter, Sound.BLOCK_ENDER_CHEST_OPEN, SoundCategory.HOSTILE, 5.0f, 2.0f * tick / mChargeUpManager.getChargeTime());
					world.playSound(mSupernovaCenter, Sound.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.HOSTILE, 5.0f, 1.0f * tick / mChargeUpManager.getChargeTime());
				}
			}

			@Override
			public synchronized void cancel() throws IllegalStateException {
				super.cancel();

				StructuresAPI.loadAndPasteStructure("aurora/clear", mRaisedCenter.clone().subtract(new Vector(20, 1, 20)), false, false);
				for (Player player : players) {
					ScoreboardUtils.addEntityToTeam(player, "players");
				}
				players.clear();
				EntityUtils.cancelSelfRoot(mBoss);
			}
		};
		mActiveRunnables.add(bukkitRunnable);
		bukkitRunnable.runTaskTimer(mPlugin, LEVITATION_TIME + 1, 1);
	}

	@Override
	public int cooldownTicks() {
		return 0;
	}
}
