package com.playmonumenta.plugins.utils;

import com.google.common.base.Preconditions;
import com.playmonumenta.common.LocUtil;
import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.scout.PartingShot;
import com.playmonumenta.plugins.bosses.BossManager;
import com.playmonumenta.plugins.bosses.bosses.CrowdControlImmunityBoss;
import com.playmonumenta.plugins.bosses.bosses.FakePlayerBoss;
import com.playmonumenta.plugins.bosses.bosses.GenericTargetBoss;
import com.playmonumenta.plugins.bosses.bosses.HostileBoss;
import com.playmonumenta.plugins.bosses.bosses.ImmortalMountBoss;
import com.playmonumenta.plugins.bosses.bosses.ImmortalPassengerBoss;
import com.playmonumenta.plugins.bosses.bosses.PlayerDamageOnlyBoss;
import com.playmonumenta.plugins.bosses.bosses.PlayerTargetBoss;
import com.playmonumenta.plugins.bosses.bosses.TrainingDummyBoss;
import com.playmonumenta.plugins.bosses.bosses.WormSegmentBoss;
import com.playmonumenta.plugins.effects.Aesthetics;
import com.playmonumenta.plugins.effects.BaseMovementSpeedModifyEffect;
import com.playmonumenta.plugins.effects.Bleed;
import com.playmonumenta.plugins.effects.CCImmuneEffect;
import com.playmonumenta.plugins.effects.CustomDamageOverTime;
import com.playmonumenta.plugins.effects.DisableAI;
import com.playmonumenta.plugins.effects.DisableGravity;
import com.playmonumenta.plugins.effects.Effect;
import com.playmonumenta.plugins.effects.EffectManager;
import com.playmonumenta.plugins.effects.Frozen;
import com.playmonumenta.plugins.effects.Paralyze;
import com.playmonumenta.plugins.effects.PercentDamageDealt;
import com.playmonumenta.plugins.effects.PercentDamageReceived;
import com.playmonumenta.plugins.effects.PercentSpeed;
import com.playmonumenta.plugins.effects.RecoilDisable;
import com.playmonumenta.plugins.effects.SelfishVulnerability;
import com.playmonumenta.plugins.effects.SplitArrowIframesEffect;
import com.playmonumenta.plugins.events.DamageEvent.DamageType;
import com.playmonumenta.plugins.itemstats.ItemStatManager;
import com.playmonumenta.plugins.itemstats.enchantments.FireProtection;
import com.playmonumenta.plugins.itemstats.enchantments.Inferno;
import com.playmonumenta.plugins.itemstats.enums.AttributeType;
import com.playmonumenta.plugins.itemstats.enums.EnchantmentType;
import com.playmonumenta.plugins.listeners.DamageListener;
import com.playmonumenta.plugins.listeners.EntityListener;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.protocollib.CursedListener;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Predicate;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class EntityUtils {
	private static final EnumSet<EntityType> UNDEAD_MOBS = EnumSet.of(
		EntityType.ZOMBIE,
		EntityType.ZOMBIE_VILLAGER,
		EntityType.ZOMBIFIED_PIGLIN,
		EntityType.HUSK,
		EntityType.SKELETON,
		EntityType.WITHER_SKELETON,
		EntityType.STRAY,
		EntityType.WITHER,
		EntityType.ZOMBIE_HORSE,
		EntityType.SKELETON_HORSE,
		EntityType.PHANTOM,
		EntityType.DROWNED,
		EntityType.ZOGLIN
	);

	private static final EnumSet<EntityType> BEAST_MOBS = EnumSet.of(
		EntityType.CREEPER,
		EntityType.BLAZE,
		EntityType.GHAST,
		EntityType.ENDERMAN,
		EntityType.ENDER_DRAGON,
		EntityType.WOLF,
		EntityType.OCELOT,
		EntityType.HOGLIN,
		EntityType.RAVAGER,
		EntityType.STRIDER,
		EntityType.SLIME,
		EntityType.MAGMA_CUBE,
		EntityType.SHULKER,
		EntityType.SPIDER,
		EntityType.CAVE_SPIDER,
		EntityType.SILVERFISH,
		EntityType.ENDERMITE,
		EntityType.AXOLOTL,
		EntityType.BEE,
		EntityType.POLAR_BEAR,
		EntityType.BAT,
		EntityType.CAT,
		EntityType.CHICKEN,
		EntityType.COW,
		EntityType.DONKEY,
		EntityType.FOX,
		EntityType.GOAT,
		EntityType.GLOW_SQUID,
		EntityType.HORSE,
		EntityType.LLAMA,
		EntityType.MULE,
		EntityType.MUSHROOM_COW,
		EntityType.PANDA,
		EntityType.PARROT,
		EntityType.PIG,
		EntityType.RABBIT,
		EntityType.SHEEP,
		EntityType.DOLPHIN,
		EntityType.GUARDIAN,
		EntityType.ELDER_GUARDIAN,
		EntityType.SQUID,
		EntityType.TURTLE,
		EntityType.COD,
		EntityType.SALMON,
		EntityType.TROPICAL_FISH,
		EntityType.PUFFERFISH,
		EntityType.FROG,
		EntityType.TADPOLE,
		EntityType.SNIFFER
	);

	// This list is hardcoded for Crusade description & Duelist advancement
	private static final EnumSet<EntityType> HUMANLIKE_MOBS = EnumSet.of(
		EntityType.EVOKER,
		EntityType.ILLUSIONER,
		EntityType.PILLAGER,
		EntityType.VINDICATOR,

		EntityType.VEX,
		EntityType.WITCH,

		EntityType.PIGLIN,
		EntityType.PIGLIN_BRUTE,

		EntityType.IRON_GOLEM,
		EntityType.SNOWMAN,

		EntityType.GIANT,

		EntityType.ALLAY,
		EntityType.WARDEN
	);

	private static final EnumSet<EntityType> FLYING_MOBS = EnumSet.of(
		EntityType.BEE,
		EntityType.BLAZE,
		EntityType.BAT,
		EntityType.WITHER,
		EntityType.GHAST,
		EntityType.PARROT,
		EntityType.PHANTOM,
		EntityType.VEX,
		EntityType.ALLAY
	);

	private static final EnumSet<EntityType> WATER_MOBS = EnumSet.of(
		EntityType.AXOLOTL,
		EntityType.DOLPHIN,
		EntityType.DROWNED,
		EntityType.GLOW_SQUID,
		EntityType.GUARDIAN,
		EntityType.ELDER_GUARDIAN,
		EntityType.SQUID,
		EntityType.TURTLE,
		EntityType.COD,
		EntityType.SALMON,
		EntityType.TROPICAL_FISH,
		EntityType.PUFFERFISH,
		EntityType.TADPOLE,
		EntityType.FROG
	);

	private static final String COOLING_ATTR_NAME = "CoolingSlownessAttr";
	private static final String STUN_ATTR_NAME = "StunSlownessAttr";
	private static final String STAGGER_ATTR_NAME = "StaggerSlownessAttr";
	private static final String IGNORE_TAUNT_TAG = "taunt_ignore";
	private static final String SILENCE_IMMUNE_TAG = "boss_silenceimmune";
	/**
	 * Mobs with this tag don't trigger 'on death' effects from other mobs and players
	 */
	public static final String IGNORE_DEATH_TRIGGERS_TAG = "boss_no_death_triggers";
	public static final String DONT_ENTER_BOATS_TAG = "boss_no_boat_riding";
	public static final String HOSTILE_TAG = "Hostile";
	public static final String EXPLOSION_IMMUNE_TAG = "ExplosionImmune";
	public static final Set<String> VIRTUAL_ENTITY_BOSSTAGS = Set.of(
		ImmortalPassengerBoss.identityTag,
		ImmortalMountBoss.identityTag,
		WormSegmentBoss.identityTag
	);
	private static final Map<LivingEntity, Integer> COOLING_MOBS = new HashMap<>();
	private static final Map<LivingEntity, Integer> STUNNED_MOBS = new HashMap<>();
	private static final Map<LivingEntity, Integer> FROZEN_MOBS = new HashMap<>(); // Frozen is just stun but without the visuals
	private static final Map<LivingEntity, Integer> SILENCED_MOBS = new HashMap<>();
	private static final Map<LivingEntity, Integer> STAGGERED_MOBS = new HashMap<>();
	private static @Nullable BukkitRunnable mobsTracker = null;

	private static final Particle.DustOptions STUN_COLOR = new Particle.DustOptions(Color.fromRGB(255, 255, 100), 1.0f);
	private static final Particle.DustOptions STAGGER_COLOR = new Particle.DustOptions(Color.fromRGB(247, 77, 9), 1.0f);
	private static final Particle.DustOptions SILENCE_COLOR = new Particle.DustOptions(Color.fromRGB(13, 13, 13), 1.0f);
	private static final Particle.DustOptions TAUNT_COLOR = new Particle.DustOptions(Color.fromRGB(200, 0, 0), 1.0f);

	private static void startTracker(Plugin plugin) {
		mobsTracker = new BukkitRunnable() {
			int mRotation = 0;

			@Override
			public void run() {
				mRotation += 20;

				Iterator<Map.Entry<LivingEntity, Integer>> coolingIter = COOLING_MOBS.entrySet().iterator();
				Iterator<Map.Entry<LivingEntity, Integer>> stunnedIter = STUNNED_MOBS.entrySet().iterator();
				Iterator<Map.Entry<LivingEntity, Integer>> frozenIter = FROZEN_MOBS.entrySet().iterator();
				Iterator<Map.Entry<LivingEntity, Integer>> silencedIter = SILENCED_MOBS.entrySet().iterator();
				Iterator<Map.Entry<LivingEntity, Integer>> staggeredIter = STAGGERED_MOBS.entrySet().iterator();

				while (coolingIter.hasNext()) {
					Map.Entry<LivingEntity, Integer> cooling = coolingIter.next();
					LivingEntity mob = cooling.getKey();
					cooling.setValue(cooling.getValue() - 1);

					if (cooling.getValue() <= 0 || mob.isDead() || !mob.isValid()) {
						removeAttribute(mob, Attribute.GENERIC_MOVEMENT_SPEED, COOLING_ATTR_NAME);

						if (mob instanceof Mob m) {
							m.setTarget(getNearestPlayer(mob.getLocation(), getAttributeOrDefault(mob, Attribute.GENERIC_FOLLOW_RANGE, 0)));
						}

						coolingIter.remove();
					}
				}

				while (stunnedIter.hasNext()) {
					Map.Entry<LivingEntity, Integer> stunned = stunnedIter.next();
					LivingEntity mob = stunned.getKey();
					stunned.setValue(stunned.getValue() - 1);

					if (mob instanceof Vex || mob instanceof Flying) {
						mob.setVelocity(new Vector(0, 0, 0));
					}

					double angle = Math.toRadians(mRotation);
					Location l = mob.getLocation();
					l.add(FastUtils.cos(angle) * 0.5, mob.getHeight(), FastUtils.sin(angle) * 0.5);
					new PartialParticle(Particle.REDSTONE, l, 5, 0, 0, 0, STUN_COLOR).spawnAsEnemyBuff();

					if (stunned.getValue() <= 0 || mob.isDead() || !mob.isValid()) {
						removeAttribute(mob, Attribute.GENERIC_MOVEMENT_SPEED, STUN_ATTR_NAME);
						stunnedIter.remove();
					}
				}

				while (frozenIter.hasNext()) {
					Map.Entry<LivingEntity, Integer> frozen = frozenIter.next();
					LivingEntity mob = frozen.getKey();
					frozen.setValue(frozen.getValue() - 1);

					if (mob instanceof Vex || mob instanceof Flying) {
						mob.setVelocity(new Vector(0, 0, 0));
					}

					if (frozen.getValue() <= 0 || mob.isDead() || !mob.isValid()) {
						removeAttribute(mob, Attribute.GENERIC_MOVEMENT_SPEED, STUN_ATTR_NAME);
						frozenIter.remove();
					}
				}

				while (silencedIter.hasNext()) {
					Map.Entry<LivingEntity, Integer> silenced = silencedIter.next();
					LivingEntity mob = silenced.getKey();
					silenced.setValue(silenced.getValue() - 1);

					double angle = Math.toRadians(mRotation);
					Location l = mob.getLocation();
					l.add(FastUtils.cos(angle) * 0.5, mob.getHeight(), FastUtils.sin(angle) * 0.5);
					new PartialParticle(Particle.REDSTONE, l, 5, 0, 0, 0, SILENCE_COLOR).spawnAsEnemyBuff();

					if (silenced.getValue() <= 0 || mob.isDead() || !mob.isValid()) {
						silencedIter.remove();
					}
				}

				while (staggeredIter.hasNext()) {
					Map.Entry<LivingEntity, Integer> staggered = staggeredIter.next();
					LivingEntity mob = staggered.getKey();
					staggered.setValue(staggered.getValue() - 1);

					if (mob instanceof Vex || mob instanceof Flying) {
						mob.setVelocity(new Vector(0, 0, 0));
					}

					double angle = Math.toRadians(mRotation);
					Location l = mob.getLocation();
					l.add(FastUtils.cos(angle) * 0.5, mob.getHeight(), FastUtils.sin(angle) * 0.5);
					new PartialParticle(Particle.REDSTONE, l, 5, 0, 0, 0, STAGGER_COLOR).spawnAsEnemyBuff();

					if (staggered.getValue() <= 0 || mob.isDead() || !mob.isValid()) {
						removeAttribute(mob, Attribute.GENERIC_MOVEMENT_SPEED, STAGGER_ATTR_NAME);
						staggeredIter.remove();
					}
				}
			}
		};

		mobsTracker.runTaskTimer(plugin, 0, 1);
	}

	// Affected by Smite
	public static boolean isUndead(Entity mob) {
		// Fake Players are "human-like"
		if (FakePlayerBoss.is(mob)) {
			return false;
		}
		return UNDEAD_MOBS.contains(mob.getType());
	}

	// Affected by Slayer
	public static boolean isBeast(Entity mob) {
		// Fake Players are "human-like"
		if (FakePlayerBoss.is(mob)) {
			return false;
		}
		return BEAST_MOBS.contains(mob.getType());
	}

	// Affected by Duelist
	public static boolean isHumanlike(Entity mob) {
		// Fake Players are "human-like"
		if (FakePlayerBoss.is(mob)) {
			return true;
		}
		return HUMANLIKE_MOBS.contains(mob.getType());
	}

	public static boolean isFlyingMob(Entity mob) {
		return isFlyingMob(mob.getType());
	}

	public static boolean isFlyingMob(EntityType type) {
		return FLYING_MOBS.contains(type);
	}

	public static boolean isFlyingMobOrRidingFlyingMob(LivingEntity mob) {
		if (isFlyingMob(mob)) {
			return true;
		}
		if (mob.getVehicle() instanceof LivingEntity vehicle) {
			return isFlyingMobOrRidingFlyingMob(vehicle);
		}
		return false;
	}

	public static boolean isWaterMob(Entity mob) {
		return isWaterMob(mob.getType());
	}

	public static boolean isWaterMob(EntityType type) {
		return WATER_MOBS.contains(type);
	}

	public static boolean isVirtualMob(Entity entity) {
		for (String tag : VIRTUAL_ENTITY_BOSSTAGS) {
			if (entity.getScoreboardTags().contains(tag)) {
				return true;
			}
		}
		return false;
	}

	// Affected by Abyssal
	public static boolean isInWater(Entity mob) {
		return LocationUtils.isLocationInWater(mob.getLocation()) || LocationUtils.isLocationInWater(mob.getLocation().subtract(0, 1, 0));
	}

	public static boolean touchesLava(Entity entity) {
		BoundingBox boundingBox = entity.getBoundingBox();
		for (int x = (int) Math.floor(boundingBox.getMinX()); x < boundingBox.getMaxX(); x++) {
			for (int y = (int) Math.floor(boundingBox.getMinY()); y < boundingBox.getMaxY(); y++) {
				for (int z = (int) Math.floor(boundingBox.getMinZ()); z < boundingBox.getMaxZ(); z++) {
					if (entity.getWorld().getBlockAt(x, y, z).getType() == Material.LAVA) {
						return true;
					}
				}
			}
		}
		return false;
	}

	public static boolean isElite(Entity entity) {
		return ScoreboardUtils.checkTag(entity, "Elite");
	}

	public static boolean isBoss(Entity entity) {
		return ScoreboardUtils.checkTag(entity, "Boss");
	}

	// Check for if a mob is CCImmune, meaning cannot be stunned, cannot be slowed, etc.
	public static boolean isCCImmuneMob(Entity entity) {
		return isBoss(entity)
			|| ScoreboardUtils.checkTag(entity, CrowdControlImmunityBoss.identityTag)
			|| EffectManager.getInstance().hasEffect(entity, CCImmuneEffect.class);
	}

	public static boolean isTrainingDummy(Entity entity) {
		return ScoreboardUtils.checkTag(entity, TrainingDummyBoss.identityTag);
	}

	public static boolean isHostileMob(@Nullable Entity entity) {
		return isHostileMob(entity, false);
	}

	public static boolean isHostileMob(@Nullable Entity entity, boolean checkingOnSpawn) {
		if (!(entity instanceof Mob mob)) {
			return false;
		}
		if (entity.getScoreboardTags().contains("SkillImmune")) {
			return false;
		}

		if (mob instanceof Enemy || mob instanceof PolarBear || mob instanceof PufferFish || mob instanceof SkeletonHorse || mob instanceof ZombieHorse || entity instanceof Bee) {
			return true;
		} else if (mob instanceof Wolf wolf) {
			if (wolf.isAngry() && wolf.getOwner() == null) {
				return true;
			}
		} else if (mob instanceof Rabbit rabbit) {
			if (rabbit.getRabbitType() == Rabbit.Type.THE_KILLER_BUNNY) {
				return true;
			}
		}

		if (mob.getTarget() instanceof Player) {
			return true;
		} else if (mob.getScoreboardTags().contains(HOSTILE_TAG)) {
			return true;
		} else {
			return checkingOnSpawn && (mob.getScoreboardTags().contains(PlayerTargetBoss.identityTag) || mob.getScoreboardTags().contains(HostileBoss.identityTag));
		}
	}

	public static boolean isFireResistant(LivingEntity mob) {
		return mob instanceof Blaze || mob instanceof Ghast || mob instanceof MagmaCube || mob instanceof PigZombie || mob instanceof Wither
			|| mob instanceof WitherSkeleton || mob.hasPotionEffect(PotionEffectType.FIRE_RESISTANCE);
	}

	public static boolean isStillLoaded(Entity entity) {
		Location loc = entity.getLocation();
		if (!LocUtil.isLoaded(loc)) {
			return false;
		}

		for (Entity ne : loc.getWorld().getNearbyEntities(loc, 0.75, 0.75, 0.75)) {
			if (ne.getUniqueId().equals(entity.getUniqueId())) {
				return true;
			}
		}

		return false;
	}

	public static @Nullable Player getPlayerAtCursor(Player player, double range, double hitboxSize) {
		return getPlayerAtCursor(player, range, null, hitboxSize);
	}

	public static @Nullable Player getPlayerAtCursor(Player player, double range, @Nullable Predicate<Entity> filter) {
		return getPlayerAtCursor(player, range, filter, 0.425);
	}

	public static @Nullable Player getPlayerAtCursor(Player player, double range, @Nullable Predicate<Entity> filter, double hitboxSize) {
		Predicate<Entity> playerFilter = e -> e instanceof Player p && p != player && p.getGameMode() != GameMode.SPECTATOR;
		if (filter != null) {
			playerFilter = playerFilter.and(filter);
		}
		return (Player) getEntityAtCursor(player, range, playerFilter, hitboxSize);
	}

	public static @Nullable LivingEntity getHostileEntityAtCursor(Player player, double range) {
		return getHostileEntityAtCursor(player, range, null);
	}

	public static @Nullable LivingEntity getHostileEntityAtCursor(Player player, double range, @Nullable Predicate<Entity> filter) {
		Predicate<Entity> hostileFilter = e -> isHostileMob(e) && !ScoreboardUtils.checkTag(e, AbilityUtils.IGNORE_TAG) && !e.isDead() && e.isValid();
		if (filter != null) {
			hostileFilter = hostileFilter.and(filter);
		}
		return getEntityAtCursor(player, range, hostileFilter);
	}

	public static @Nullable LivingEntity getEntityAtCursor(Player player, double range) {
		return getEntityAtCursor(player, range, null);
	}

	public static @Nullable LivingEntity getEntityAtCursor(Player player, double range, @Nullable Predicate<Entity> filter) {
		return getEntityAtCursor(player, range, filter, 0.425);
	}

	/**
	 * Get the nearest entity that the player is looking at
	 *
	 * @param player     player
	 * @param range      range
	 * @param filter     predicate to filter mobs
	 * @param hitboxSize the size of the ray traced
	 * @return entity
	 */
	public static @Nullable LivingEntity getEntityAtCursor(Player player, double range, @Nullable Predicate<Entity> filter, double hitboxSize) {
		World world = player.getWorld();
		Location eyeLoc = player.getEyeLocation();
		RayTraceResult result = world.rayTrace(eyeLoc, eyeLoc.getDirection(), range, FluidCollisionMode.NEVER, true, hitboxSize,
			e -> (filter == null || filter.test(e))
				// verify that the entity is actually ahead of the player (in case a large hitbox overlaps from behind)
				&& player.getLocation().getDirection().dot(e.getLocation().subtract(player.getLocation()).toVector()) > 0);
		// the raySize parameter changes the size of entity bounding boxes, so the entity may actually be outside the max range, hence the range check here
		if (result != null && result.getHitEntity() instanceof LivingEntity le && le.getLocation().distance(player.getLocation()) < range) {
			return le;
		}
		return null;
	}

	public static Set<LivingEntity> getEntitiesAtCursor(Player player, double range, @Nullable Predicate<Entity> filter) {
		return getEntitiesAtCursor(player, range, filter, 0.425);
	}

	public static Set<LivingEntity> getEntitiesAtCursor(Player player, double range, @Nullable Predicate<Entity> filter, double hitboxSize) {
		Set<LivingEntity> entities = new HashSet<>();
		LivingEntity e = getEntityAtCursor(player, range, filter);
		while (e != null) {
			entities.add(e);
			Predicate<Entity> noRepeat = entity -> !(entity instanceof LivingEntity && entities.contains(entity));
			e = getEntityAtCursor(player, range, filter == null ? noRepeat : noRepeat.and(filter), hitboxSize);
		}
		return entities;
	}

	public static Projectile spawnProjectile(LivingEntity player, double yawOffset, double pitchOffset, Vector offset, float speed, EntityType projectileType) {
		final var projectileClass = Preconditions.checkNotNull(projectileType.getEntityClass());

		Location loc = player.getEyeLocation();
		loc.add(offset);

		// Start with the assumption the player is facing due South (yaw 0.0, pitch 0.0, no offset, speed of 1.0
		Vector dir = new Vector(0.0, 0.0, 1.0);
		// Apply pitch/yaw offset to get arrow pattern
		dir = VectorUtils.rotateXAxis(dir, pitchOffset);
		dir = VectorUtils.rotateYAxis(dir, yawOffset);
		// Apply player pitch/yaw to rotate that pattern to match the player's direction
		dir = VectorUtils.rotateXAxis(dir, loc.getPitch());
		dir = VectorUtils.rotateYAxis(dir, loc.getYaw());

		// Change the location's direction to match the arrow's direction
		loc.setDirection(dir);

		World world = player.getWorld();

		// Spawn the arrow at the specified location, direction, and speed
		Projectile projectile = (Projectile) world.spawn(loc, projectileClass);
		projectile.setVelocity(dir.normalize().multiply(speed));
		projectile.setShooter(player);
		return projectile;
	}

	public static List<Projectile> spawnVolley(LivingEntity player, int numProjectiles, float speed, double spacing, EntityType projectileType) {
		List<Projectile> projectiles = new ArrayList<>();

		for (int i = 0; i < numProjectiles; i++) {
			double yaw = spacing * (i - (numProjectiles - 1) / 2f);
			Projectile arrow = spawnProjectile(player, yaw, 0.0, new Vector(0, 0, 0), speed, projectileType);
			projectiles.add(arrow);
		}

		return projectiles;
	}

	/**
	 * Spawns a Volley assigned to this player. Automatically makes safe piercing and pickup status.
	 *
	 * @param player Shooter
	 * @param numProjectiles Number of projectiles to shoot
	 * @param spacing Spacing (in degrees) between projectiles
	 * @param baseProjectile Projectile to copy stats / textures from
	 * @param piercing Piercing level (only works on arrows)
	 * @return List of volleyed projectiles
	 */
	public static List<Projectile> spawnVolleyOfProjectile(Player player, int numProjectiles, double spacing, Projectile baseProjectile, int piercing, @Nullable Collection<String> metadataTags) {
		List<Projectile> projectiles = spawnVolley(player, numProjectiles, (float) baseProjectile.getVelocity().length(), spacing, baseProjectile.getType());

		for (Projectile proj : projectiles) {
			AbilityUtils.inheritProjectileStats(player, proj, baseProjectile);
			if (metadataTags != null) {
				for (String metadata : metadataTags) {
					proj.setMetadata(metadata, new FixedMetadataValue(Plugin.getInstance(), 0));
				}
			}
			ProjectileLaunchEvent event = new ProjectileLaunchEvent(proj);
			Bukkit.getPluginManager().callEvent(event);

			if (proj instanceof AbstractArrow arrow) {
				arrow.setPickupStatus(AbstractArrow.PickupStatus.CREATIVE_ONLY);
				arrow.setCritical(baseProjectile instanceof AbstractArrow projectileArrow && projectileArrow.isCritical());
				if (!(arrow instanceof Trident)) {
					arrow.setPierceLevel(piercing);
				}
			} else if (proj instanceof ThrowableProjectile throwable && baseProjectile instanceof ThrowableProjectile oldThrowable) {
				ItemUtils.setSnowballItem(throwable, oldThrowable.getItem());
			}
		}

		return projectiles;
	}

	public static AreaEffectCloud spawnAreaEffectCloud(World world, Location loc, Collection<PotionEffect> effects, float radius, int duration) {
		AreaEffectCloud cloud = (AreaEffectCloud) world.spawnEntity(loc, EntityType.AREA_EFFECT_CLOUD);

		for (PotionEffect effect : effects) {
			cloud.addCustomEffect(effect, false);
		}

		cloud.setRadius(radius);
		cloud.setDuration(duration);

		return cloud;
	}

	/*
	 * This spawns a potion with a high downward velocity so that it can immediately be splashed
	 */
	public static ThrownPotion spawnSplashPotion(Player player, ItemStack potionStack, Boolean shooter) {
		//Create item as type splash or lingering and set entity item to the inv potion
		ThrownPotion potion = (ThrownPotion) player.getWorld().spawnEntity(player.getEyeLocation(), EntityType.SPLASH_POTION);
		potion.setItem(potionStack);

		if (shooter) {
			potion.setShooter(player);
		}

		// Potions sometimes miss players if they are moving so increase velocity to compensate
		potion.setVelocity(new Vector(0, -0.5, 0));

		return potion;
	}

	public static ThrownPotion spawnSplashPotion(Player player, ItemStack potionStack) {
		return spawnSplashPotion(player, potionStack, true);
	}

	public static boolean withinRangeOfMonster(Player player, double range) {
		List<Entity> entities = player.getNearbyEntities(range, range, range);
		for (Entity entity : entities) {
			if (isHostileMob(entity) && !entity.getScoreboardTags().contains("summon_ignore")) {
				return true;
			}
		}

		return false;
	}

	/**
	 * Returns a List of LivingEntity objects in the bounding box with the specified dimensions.
	 *
	 * @param loc       Location representing center of the bounding box
	 * @param rx        distance from center to faces perpendicular to x-axis
	 * @param ry        distance from center to faces perpendicular to y-axis
	 * @param rz        distance from center to faces perpendicular to z-axis
	 * @param predicate predicate to filter returned mobs, e.g. {@link #isHostileMob(Entity) isHostileMob} to only return hostile mobs
	 * @return List of LivingEntity objects within the given bounding box matching the given predicate
	 */
	public static List<LivingEntity> getNearbyMobs(Location loc, double rx, double ry, double rz, Predicate<LivingEntity> predicate) {
		return new ArrayList<>(loc.getWorld().getNearbyLivingEntities(loc, rx, ry, rz,
			entity -> !entity.isDead() && entity.isValid() && predicate.test(entity)));
	}

	public static List<LivingEntity> getNearbyMobs(Location loc, double rx, double ry, double rz) {
		return getNearbyMobs(loc, rx, ry, rz, EntityUtils::isHostileMob);
	}

	public static List<LivingEntity> getNearbyMobs(Location loc, double radius, @Nullable LivingEntity getter) {
		List<LivingEntity> list = getNearbyMobs(loc, radius, radius, radius);
		list.remove(getter);
		return list;
	}

	public static List<LivingEntity> getNearbyMobs(Location loc, double radius, LivingEntity getter, boolean ignoreStack) {
		List<LivingEntity> list = getNearbyMobs(loc, radius, radius, radius);
		if (ignoreStack) {
			List<LivingEntity> mobs = new ArrayList<>();
			if (getter.getVehicle() != null) {
				getStackedMobsBelow(getter, mobs);
			}

			if (!getter.getPassengers().isEmpty()) {
				getStackedMobsAbove(getter, mobs);
			}
			for (LivingEntity mob : mobs) {
				list.remove(mob);
			}
		}
		return list;
	}

	public static List<LivingEntity> getNearbyMobs(Location loc, double radius) {
		return getNearbyMobs(loc, radius, radius, radius);
	}

	public static List<LivingEntity> getNearbyMobs(Location loc, double radius, EnumSet<EntityType> types) {
		return getNearbyMobs(loc, radius, radius, radius, e -> types.contains(e.getType()));
	}

	public static List<LivingEntity> getNearbyMobsInSphere(Location loc, double radius, @Nullable LivingEntity getter) {
		double radiusSquared = radius * radius;
		List<LivingEntity> list = getNearbyMobs(loc, radius, radius, radius,
			e -> isHostileMob(e) && e.getLocation().distanceSquared(loc) <= radiusSquared);
		list.remove(getter);
		return list;
	}

	public static List<LivingEntity> getNearbyMobsInCylinder(Location loc, double radius, double halfHeight, @Nullable LivingEntity getter) {
		double radiusSquared = radius * radius;
		List<LivingEntity> list = getNearbyMobs(loc, radius, halfHeight, radius,
			e -> isHostileMob(e) && e.getLocation().toVector().setY(0).distanceSquared(loc.toVector().setY(0)) <= radiusSquared);
		list.remove(getter);
		return list;
	}

	public static void getStackedMobsAbove(Entity base, List<LivingEntity> prior) {
		if (isHostileMob(base)) {
			prior.add((LivingEntity) base);
		}

		for (Entity entity : base.getPassengers()) {
			getStackedMobsAbove(entity, prior);
		}
	}

	public static void getStackedMobsBelow(Entity base, List<LivingEntity> prior) {
		if (isHostileMob(base)) {
			prior.add((LivingEntity) base);
		}

		if (base.getVehicle() != null) {
			getStackedMobsBelow(base.getVehicle(), prior);
		}
	}

	public static Entity getEntityStackBase(Entity entity) {
		Entity vehicle = entity.getVehicle();
		if (vehicle != null) {
			return getEntityStackBase(vehicle);
		}
		return entity;
	}

	public static void teleportStack(Entity entity, Location loc) {
		NmsUtils.getVersionAdapter().setEntityLocation(getEntityStackBase(entity), loc.toVector(), loc.getYaw(), loc.getPitch());
	}

	public static List<LivingEntity> getMobsInLine(Location loc, Vector direction, double range, double halfHitboxLength) {
		Set<LivingEntity> nearbyMobs = new HashSet<>(getNearbyMobs(loc, range));
		List<LivingEntity> mobsInLine = new ArrayList<>();

		Vector shift = direction.normalize().multiply(halfHitboxLength);
		BoundingBox hitbox = BoundingBox.of(loc, halfHitboxLength * 2, halfHitboxLength * 2, halfHitboxLength * 2);

		for (double r = 0; r < range; r += halfHitboxLength) {
			Iterator<LivingEntity> iter = nearbyMobs.iterator();
			while (iter.hasNext()) {
				LivingEntity mob = iter.next();
				if (mob.getBoundingBox().overlaps(hitbox)) {
					mobsInLine.add(mob);
					iter.remove();
				}
			}

			hitbox.shift(shift);
		}

		return mobsInLine;
	}

	public static List<LivingEntity> getMobsInLine(Location startLocation, Location endLocation, double halfHitboxLength) {
		Vector dir = LocationUtils.getDirectionTo(endLocation, startLocation);
		double distance = startLocation.distance(endLocation);
		return getMobsInLine(startLocation, dir, distance, halfHitboxLength);
	}

	public static List<Player> getPlayersInLine(Location loc, Vector direction, double range, double halfHitboxLength, Player self) {
		Set<Player> nearbyPlayers = new HashSet<>(PlayerUtils.playersInRange(loc, range, true));
		List<Player> playersInLine = new ArrayList<>();

		Vector shift = direction.normalize().multiply(halfHitboxLength);
		BoundingBox hitbox = BoundingBox.of(loc, halfHitboxLength * 2, halfHitboxLength * 2, halfHitboxLength * 2);

		for (double r = 0; r < range; r += halfHitboxLength) {
			Iterator<Player> iter = nearbyPlayers.iterator();
			while (iter.hasNext()) {
				Player p = iter.next();
				if (p.getName().equals(self.getName())) {
					iter.remove();
					continue;
				}
				if (p.getBoundingBox().overlaps(hitbox)) {
					playersInLine.add(p);
					iter.remove();
				}
			}

			hitbox.shift(shift);
		}

		return playersInLine;
	}

	public static @Nullable LivingEntity getNearestMob(Location loc, double radius, LivingEntity getter) {
		return getNearestMob(loc, getNearbyMobs(loc, radius, getter));
	}

	public static @Nullable LivingEntity getNearestMob(Location loc, double radius) {
		return getNearestMob(loc, getNearbyMobs(loc, radius));
	}

	public static @Nullable <T extends LivingEntity> T getNearestMob(Location loc, List<T> nearbyMobs) {
		return nearbyMobs
			.stream()
			.min(Comparator.comparingDouble(e -> e.getLocation().distanceSquared(loc)))
			.orElse(null);
	}

	public static @Nullable Player getNearestPlayer(Location loc, double radius) {
		return getNearestPlayer(loc, radius, true);
	}

	public static @Nullable Player getNearestPlayer(Location loc, double radius, boolean includeNonTargetable) {
		return getNearestPlayer(loc, PlayerUtils.playersInRange(loc, radius, includeNonTargetable));
	}

	public static @Nullable Player getNearestPlayer(Location loc, List<Player> players) {
		return players
			.stream()
			.min(Comparator.comparingDouble(e -> e.getLocation().distanceSquared(loc)))
			.orElse(null);
	}

	/**
	 * Gets players within radius of the location and sorts them by distance.
	 * <p>
	 * <b>WARNING: Distance is sorted from furthest to closest</b>,
	 * i.e. The player 20 blocks away is closer to the front of the list than the player 10 blocks away.
	 * If you want to find the closest players, use the end of the list, the farthest, use the beginning.
	 */
	public static List<Player> getNearestPlayers(Location loc, double radius) {
		List<Player> nearbyPlayers = PlayerUtils.playersInRange(loc, radius, true);
		nearbyPlayers.sort(Comparator.<Player>comparingDouble(e -> e.getLocation().distanceSquared(loc)).reversed());
		return nearbyPlayers;
	}

	public static @Nullable LivingEntity getNearestHostileTargetable(Location loc, double range) {
		return loc.getNearbyEntitiesByType(LivingEntity.class, range, range, range)
			.stream()
			.filter(e -> e.isValid() && isHostileMob(e) && !e.getScoreboardTags().contains(AbilityUtils.IGNORE_TAG))
			.min(Comparator.comparingDouble(e -> e.getLocation().distanceSquared(loc)))
			.orElse(null);
	}

	public static final String VULNERABILITY_EFFECT_NAME = "VulnerabilityEffect";

	public static void applyVulnerability(Plugin plugin, int ticks, double amount, LivingEntity mob) {
		plugin.mEffectManager.addEffect(mob, VULNERABILITY_EFFECT_NAME, new PercentDamageReceived(ticks, amount));
	}

	public static void applySelfishVulnerability(Plugin plugin, int ticks, double amount, LivingEntity mob, Player target) {
		plugin.mEffectManager.addEffect(mob, VULNERABILITY_EFFECT_NAME, new SelfishVulnerability(ticks, amount, target));
	}

	public static boolean isVulnerable(Plugin plugin, LivingEntity mob) {
		NavigableSet<Effect> vulns = plugin.mEffectManager.getEffects(mob, VULNERABILITY_EFFECT_NAME);
		return vulns != null;
	}

	public static void applyBleed(Plugin plugin, Player player, LivingEntity mob, int stacks) {
		if (ImmortalPassengerBoss.isDamageTransferringImmortalPassenger(mob)) {
			actuallyApplyBleed(plugin, player, ImmortalPassengerBoss.getMortalMount(mob), stacks);
		} else if (ImmortalMountBoss.isDamageTransferringImmortalMount(mob)) {
			for (LivingEntity victim : ImmortalMountBoss.getMortalPassengers(mob)) {
				actuallyApplyBleed(plugin, player, victim, stacks);
			}
		} else {
			WormSegmentBoss wormSegmentBoss = BossManager.getInstance().getBoss(mob, WormSegmentBoss.class);
			if (wormSegmentBoss != null) {
				actuallyApplyBleed(plugin, player, wormSegmentBoss.getHead(), stacks);
			} else {
				actuallyApplyBleed(plugin, player, mob, stacks);
			}
		}
	}

	private static void actuallyApplyBleed(Plugin plugin, Player player, LivingEntity mob, int stacks) {
		if (mob == null) {
			return;
		}
		Bleed bleedEffect = plugin.mEffectManager.getActiveEffect(mob, Bleed.class);
		if (bleedEffect == null) {
			bleedEffect = new Bleed();
			plugin.mEffectManager.addEffect(mob, Bleed.BLEED_EFFECT_NAME, bleedEffect);
		}
		bleedEffect.incrementStacks(player, mob, stacks);
	}

	public static void applyHemorrhageCooldown(Plugin plugin, LivingEntity mob, boolean applyWeakness) {
		Bleed bleedEffect = plugin.mEffectManager.getActiveEffect(mob, Bleed.class);
		if (bleedEffect == null) {
			plugin.mEffectManager.addEffect(mob, Bleed.BLEED_EFFECT_NAME, new Bleed());
			bleedEffect = plugin.mEffectManager.getActiveEffect(mob, Bleed.class);
		}
		if (bleedEffect != null) {
			bleedEffect.actuallyApplyHemorrhageCooldown(mob, applyWeakness);
		} else {
			// Should never happen
			MMLog.warning("Bleeding attempted to hemorrhage to a mob which somehow did not have any Bleed effect, despite it being added previously.");
		}
	}

	public static boolean isBleeding(Plugin plugin, LivingEntity mob) {
		return plugin.mEffectManager.hasEffect(mob, Bleed.BLEED_EFFECT_NAME);
	}

	public static void setBleedTicks(Plugin plugin, LivingEntity mob, int ticks) {
		NavigableSet<Effect> bleeds = plugin.mEffectManager.getEffects(mob, Bleed.BLEED_EFFECT_NAME);
		if (bleeds != null) {
			Effect bleed = bleeds.last();
			bleed.setDuration(ticks);
		}
	}

	public static final String SLOW_EFFECT_NAME = "SlowEffect";
	public static final String NEGATIVE_SLOW_EFFECT_NAME = "SlowEffectNegative";

	public static void applySlow(Plugin plugin, int ticks, double amount, LivingEntity mob) {
		applySlow(plugin, ticks, amount, mob, amount > 0 ? SLOW_EFFECT_NAME : NEGATIVE_SLOW_EFFECT_NAME);
	}

	// Don't use this method directly unless there is a reason the slow should stack with other slows
	public static void applySlow(Plugin plugin, int ticks, double amount, LivingEntity mob, String effectString) {
		if (!isCCImmuneMob(mob)) {
			plugin.mEffectManager.addEffect(mob, SLOW_EFFECT_NAME, new PercentSpeed(ticks, -amount, effectString));
		}
	}

	public static boolean isSlowed(Plugin plugin, LivingEntity mob) {
		return plugin.mEffectManager.hasEffect(mob, SLOW_EFFECT_NAME);
	}

	public static int getSlowTicks(Plugin plugin, LivingEntity mob) {
		NavigableSet<Effect> slows = plugin.mEffectManager.getEffects(mob, SLOW_EFFECT_NAME);
		if (slows != null) {
			Effect slow = slows.last();
			return slow.getDuration();
		} else {
			return 0;
		}
	}

	public static void setSlowTicks(Plugin plugin, LivingEntity mob, int ticks) {
		setSlowTicks(plugin, mob, ticks, SLOW_EFFECT_NAME);
	}


	public static void setSlowTicks(Plugin plugin, LivingEntity mob, int ticks, String effectName) {
		NavigableSet<Effect> slows = plugin.mEffectManager.getEffects(mob, effectName);
		if (slows != null) {
			Effect slow = slows.last();
			slow.setDuration(ticks);
		}
	}

	/**
	 * Roots a mob in place without giving the mob a slowness debuff that is counted by abilities or such,
	 * is not resisted by any mob, and can also be cancelled separately.
	 * Currently only used for spells that root the caster.
	 */
	public static void selfRoot(LivingEntity mob, int ticks) {
		Plugin.getInstance().mEffectManager.addEffect(mob, "SelfRoot", new BaseMovementSpeedModifyEffect(ticks, -1));
	}

	public static void cancelSelfRoot(LivingEntity mob) {
		Plugin.getInstance().mEffectManager.clearEffects(mob, "SelfRoot");
	}

	public static final String WEAKEN_EFFECT_NAME = "WeakenEffect";
	public static final String NEGATIVE_WEAKEN_EFFECT_NAME = "WeakenEffectNegative";
	private static final String WEAKEN_EFFECT_AESTHETICS_NAME = "WeakenEffectAesthetics";

	private static final EnumSet<DamageType> WEAKEN_EFFECT_AFFECTED_DAMAGE_TYPES = EnumSet.of(
		DamageType.MELEE,
		DamageType.PROJECTILE
	);

	public static void applyWeaken(Plugin plugin, int ticks, double amount, LivingEntity mob) {
		applyWeaken(plugin, ticks, amount, mob, WEAKEN_EFFECT_AFFECTED_DAMAGE_TYPES);
	}

	public static void applyWeaken(Plugin plugin, int ticks, double amount, LivingEntity mob, @Nullable EnumSet<DamageType> affectedDamageTypes) {
		applyWeaken(plugin, ticks, amount, mob, affectedDamageTypes, amount > 0 ? WEAKEN_EFFECT_NAME : NEGATIVE_WEAKEN_EFFECT_NAME);
	}

	// Don't use this method directly unless there is a reason the weaken should stack with other weakens
	public static void applyWeaken(Plugin plugin, int ticks, double amount, LivingEntity mob, @Nullable EnumSet<DamageType> affectedDamageTypes, String effectString) {
		plugin.mEffectManager.addEffect(mob, effectString, new PercentDamageDealt(ticks, -amount).damageTypes(affectedDamageTypes));
		plugin.mEffectManager.addEffect(mob, WEAKEN_EFFECT_AESTHETICS_NAME, new Aesthetics(ticks,
			(entity, fourHertz, twoHertz, oneHertz) -> {
				if (fourHertz) {
					if (!(mob instanceof Player p)) {
						return;
					}
					Location rightHand = PlayerUtils.getRightSide(p.getEyeLocation(), 0.45).subtract(0, .8, 0);
					Location leftHand = PlayerUtils.getRightSide(p.getEyeLocation(), -0.45).subtract(0, .8, 0);
					new PartialParticle(Particle.SMOKE_NORMAL, leftHand, 2, 0.05f, 0.05f, 0.05f, 0).spawnAsPlayerActive(p);
					new PartialParticle(Particle.SMOKE_NORMAL, rightHand, 2, 0.05f, 0.05f, 0.05f, 0).spawnAsPlayerActive(p);
				}
			},
			(entity) -> {

			}));
	}

	public static boolean isWeakened(Plugin plugin, LivingEntity mob) {
		return plugin.mEffectManager.hasEffect(mob, WEAKEN_EFFECT_NAME);
	}

	public static int getWeakenTicks(Plugin plugin, LivingEntity mob) {
		NavigableSet<Effect> weaks = plugin.mEffectManager.getEffects(mob, WEAKEN_EFFECT_NAME);
		if (weaks != null) {
			Effect weak = weaks.last();
			return weak.getDuration();
		} else {
			return 0;
		}
	}

	public static void setWeakenTicks(Plugin plugin, LivingEntity mob, int ticks) {
		setWeakenTicks(plugin, mob, ticks, WEAKEN_EFFECT_NAME);
	}

	public static void setWeakenTicks(Plugin plugin, LivingEntity mob, int ticks, String effectName) {
		NavigableSet<Effect> weaks = plugin.mEffectManager.getEffects(mob, effectName);
		NavigableSet<Effect> weaksAesthetics = plugin.mEffectManager.getEffects(mob, WEAKEN_EFFECT_AESTHETICS_NAME);
		if (weaks != null) {
			Effect weak = weaks.last();
			weak.setDuration(ticks);
		}
		if (weaksAesthetics != null) {
			Effect weak = weaksAesthetics.last();
			weak.setDuration(ticks);
		}
	}

	public static boolean hasDamageOverTime(Plugin plugin, LivingEntity mob) {
		return plugin.mEffectManager.hasEffect(mob, CustomDamageOverTime.class);
	}

	public static int getDamageOverTimeCount(Plugin plugin, LivingEntity mob) {
		return plugin.mEffectManager.getEffects(mob, CustomDamageOverTime.class).size();
	}

	public static double getHighestDamageOverTime(Plugin plugin, LivingEntity mob) {
		double highest = 0;
		for (Effect effect : plugin.mEffectManager.getEffects(mob, CustomDamageOverTime.class)) {
			highest = Math.max(highest, effect.getMagnitude());
		}
		return highest;
	}

	public static void setFireTicksIfLower(int fireTicks, LivingEntity target, @Nullable Entity applier) {
		if (target.getFireTicks() < fireTicks && !isFireResistant(target)) {
			target.setFireTicks(fireTicks);
			if (!(target instanceof Player)) {
				BossManager.getInstance().bossIgnited(target, fireTicks, applier);
			}
		}
	}

	public static void applyFire(Plugin plugin, int fireTicks, LivingEntity target, @Nullable LivingEntity applier) {
		applyFire(plugin, fireTicks, target, applier, true);
	}

	public static void applyFire(Plugin plugin, int fireTicks, LivingEntity target, @Nullable LivingEntity applier, boolean applyInferno) {
		if (applier instanceof Player player && applyInferno) {
			applyFire(plugin, fireTicks, target, player, plugin.mItemStatManager.getPlayerItemStats(player));
		} else if (target instanceof Player player) {
			fireTicks = FireProtection.getFireDuration(fireTicks, plugin.mItemStatManager.getEnchantmentLevel(player, EnchantmentType.FIRE_PROTECTION));
			setFireTicksIfLower(fireTicks, player, null);
		} else {
			setFireTicksIfLower(fireTicks, target, applier);
		}
	}

	public static void applyFire(Plugin plugin, int fireTicks, LivingEntity target, Player player, @Nullable ItemStatManager.PlayerItemStats playerItemStats) {
		applyFire(plugin, fireTicks, target, player, playerItemStats, 1.0);
	}

	public static void applyFire(Plugin plugin, int fireTicks, LivingEntity target, Player player, @Nullable ItemStatManager.PlayerItemStats playerItemStats, double infernoScale) {
		if (target instanceof ArmorStand || target.isInvulnerable()) {
			return;
		}

		int inferno = plugin.mItemStatManager.getEnchantmentLevel(playerItemStats, EnchantmentType.INFERNO);
		if (inferno > 0) {
			Inferno.apply(plugin, player, playerItemStats, (int) Math.floor(inferno * infernoScale), target, fireTicks);
		}
		setFireTicksIfLower(fireTicks, target, player);
	}

	public static void applyTaunt(LivingEntity tauntedEntity, LivingEntity targetedEntity) {
		applyTaunt(tauntedEntity, targetedEntity, true);
	}

	public static void applyTaunt(LivingEntity tauntedEntity, LivingEntity targetedEntity, boolean particles) {
		if (!tauntedEntity.getScoreboardTags().contains(IGNORE_TAUNT_TAG)) {
			//TODO - when all the mobs in game use only generic target remove these lines
			PlayerTargetBoss playerTargetBoss = BossManager.getInstance().getBoss(tauntedEntity, PlayerTargetBoss.class);
			if (playerTargetBoss != null && targetedEntity instanceof Player player) {
				playerTargetBoss.setTarget(player);
			}
			//todo end

			PlayerDamageOnlyBoss playerDamageOnlyBoss = BossManager.getInstance().getBoss(tauntedEntity, PlayerDamageOnlyBoss.class);
			if (playerDamageOnlyBoss != null && !(targetedEntity instanceof Player)) {
				return;
			}

			GenericTargetBoss boss = BossManager.getInstance().getBoss(tauntedEntity, GenericTargetBoss.class);
			if (boss != null) {
				boss.setTarget(targetedEntity);
			}

			//vanilla taunt
			Mob tauntedMob = (Mob) tauntedEntity;
			tauntedMob.setTarget(targetedEntity);

			if (particles && targetedEntity instanceof Player player) {
				new PartialParticle(Particle.REDSTONE, tauntedEntity.getEyeLocation().add(0, 0.5, 0), 12, 0.4, 0.5, 0.4, TAUNT_COLOR).spawnAsPlayerActive(player);
			}

			// Damage the taunted enemy to keep focus on the player who casted the taunt.
			// Damage bypasses iframes & doesn't affect velocity
			DamageUtils.damage(targetedEntity, tauntedMob, DamageType.UNSCALABLE_SKILL, 0.001, null, true, false);

		}
	}

	public static boolean isCooling(LivingEntity mob) {
		return COOLING_MOBS.containsKey(mob);
	}

	public static void removeCooling(LivingEntity mob) {
		if (COOLING_MOBS.containsKey(mob)) {
			COOLING_MOBS.put(mob, 0);
		}
	}

	// Used when a mob is rendered immobile as a result of its own actions, e.g. TP-Behind; behaves similarly to stun
	public static void applyCooling(Plugin plugin, int ticks, LivingEntity mob) {
		if (mobsTracker == null || mobsTracker.isCancelled()) {
			startTracker(plugin);
		}

		if (mob instanceof Mob m) {
			m.setTarget(null);
		}

		// Only reduce speed if mob is not already in map. We can avoid storing original speed by just +/- 10.
		Integer t = COOLING_MOBS.get(mob);
		if (t == null) {
			addAttribute(mob, Attribute.GENERIC_MOVEMENT_SPEED, new AttributeModifier(COOLING_ATTR_NAME, -10, AttributeModifier.Operation.ADD_NUMBER));
		}
		if (t == null || t < ticks) {
			COOLING_MOBS.put(mob, ticks);
		}
	}

	public static boolean isStunned(Entity mob) {
		return STUNNED_MOBS.containsKey(mob) || FROZEN_MOBS.containsKey(mob);
	}

	public static void removeStun(LivingEntity mob) {
		STUNNED_MOBS.put(mob, 0);
		FROZEN_MOBS.put(mob, 0);
	}

	public static void applyStun(Plugin plugin, int ticks, LivingEntity mob) {
		applyStun(plugin, ticks, mob, true);
	}

	public static void applyStun(Plugin plugin, int ticks, LivingEntity mob, boolean stunVisuals) {
		if (isCCImmuneMob(mob)) {
			return;
		}

		if (mobsTracker == null || mobsTracker.isCancelled()) {
			startTracker(plugin);
		}

		if (mob instanceof Piglin || mob instanceof PiglinBrute) {
			NmsUtils.getVersionAdapter().clearPiglinTarget(mob);
		} else if (mob instanceof Mob m) {
			m.setTarget(null);
		}

		if (MetadataUtils.checkOnceThisTick(plugin, mob, "StunnedThisTick")) {
			/* Fake "event" so bosses can handle being stunned if they need to */
			BossManager.getInstance().entityStunned(mob);
		}

		// Only reduce speed if mob is not already in map
		Map<LivingEntity, Integer> mobMap = stunVisuals ? STUNNED_MOBS : FROZEN_MOBS;
		Integer t = mobMap.get(mob);
		if (t == null) {
			addAttribute(mob, Attribute.GENERIC_MOVEMENT_SPEED, new AttributeModifier(STUN_ATTR_NAME, -1, Operation.MULTIPLY_SCALAR_1));
			if (mob instanceof Mob m) {
				NmsUtils.getVersionAdapter().cancelStrafe(m);
			}
		}
		if (t == null || t < ticks) {
			mobMap.put(mob, ticks);
		}
	}

	public static boolean isStaggered(Entity mob) {
		if (mob instanceof LivingEntity livingEntity) {
			return STAGGERED_MOBS.containsKey(livingEntity);
		}
		return false;
	}

	public static void applyStagger(Plugin plugin, int ticks, LivingEntity mob) {
		if (isCCImmuneMob(mob)) {
			return;
		}

		if (mobsTracker == null || mobsTracker.isCancelled()) {
			startTracker(plugin);
		}

		if (mob instanceof Mob m) {
			m.setTarget(null);
		}

		// Only reduce speed if mob is not already in map
		Integer t = STAGGERED_MOBS.get(mob);
		if (t == null) {
			addAttribute(mob, Attribute.GENERIC_MOVEMENT_SPEED, new AttributeModifier(STAGGER_ATTR_NAME, -1, Operation.MULTIPLY_SCALAR_1));
			if (mob instanceof Mob m) {
				NmsUtils.getVersionAdapter().cancelStrafe(m);
			}
		}
		if (t == null || t < ticks) {
			STAGGERED_MOBS.put(mob, ticks);
		}
	}

	public static void removeStagger(LivingEntity mob) {
		STAGGERED_MOBS.put(mob, 0);
	}

	public static final String NO_RECOIL_EFFECT_NAME = "DisableRecoilMidair";

	public static void applyRecoilDisable(Plugin plugin, int ticks, int amount, LivingEntity mob) {
		plugin.mEffectManager.addEffect(mob, NO_RECOIL_EFFECT_NAME, new RecoilDisable(ticks, amount));
	}

	public static double getRecoilDisableAmount(Plugin plugin, LivingEntity mob) {
		NavigableSet<Effect> disable = plugin.mEffectManager.getEffects(mob, NO_RECOIL_EFFECT_NAME);
		if (disable != null) {
			Effect d = disable.last();
			return d.getMagnitude();
		} else {
			return 0;
		}
	}

	public static boolean isRecoilDisable(Plugin plugin, LivingEntity mob, int amount) {
		return getRecoilDisableAmount(plugin, mob) >= amount;
	}

	private static final String ARROW_IFRAMES_EFFECT_NAME = "SplitArrrowIframesEffect";

	public static void applyArrowIframes(Plugin plugin, int ticks, LivingEntity mob) {
		plugin.mEffectManager.addEffect(mob, ARROW_IFRAMES_EFFECT_NAME, new SplitArrowIframesEffect(ticks));
	}

	public static boolean hasArrowIframes(Plugin plugin, LivingEntity mob) {
		return plugin.mEffectManager.hasEffect(mob, ARROW_IFRAMES_EFFECT_NAME);
	}

	public static boolean isSilenced(Entity mob) {
		return SILENCED_MOBS.containsKey(mob);
	}

	public static void removeSilence(LivingEntity mob) {
		SILENCED_MOBS.put(mob, 0);
	}

	public static void applySilence(Plugin plugin, int ticks, LivingEntity mob) {
		if (isBoss(mob) || ScoreboardUtils.checkTag(mob, SILENCE_IMMUNE_TAG)) {
			return;
		}

		if (mobsTracker == null || mobsTracker.isCancelled()) {
			startTracker(plugin);
		}

		/* Fake "event" so bosses can handle being silenced if they need to */
		BossManager.getInstance().entitySilenced(mob);

		Integer t = SILENCED_MOBS.get(mob);
		if (t == null || t < ticks) {
			SILENCED_MOBS.put(mob, ticks);
		}
	}

	private static final String DISABLE_AI_SOURCE = "DisableAI";

	/*
	 *  TODO
	 *  There are a lot places (spells, bosses) that disable AI temporarily.
	 *  Ideally they would all use this method to prevent interrupting each other
	 *  but the work for that has not been done.
	 */

	public static void disableAI(Plugin plugin, LivingEntity entity, int duration) {
		plugin.mEffectManager.addEffect(entity, DISABLE_AI_SOURCE, new DisableAI(duration));
	}

	private static final String DISABLE_GRAVITY_SOURCE = "DisableGravity";

	public static void disableGravity(Plugin plugin, Entity entity, int duration) {
		plugin.mEffectManager.addEffect(entity, DISABLE_GRAVITY_SOURCE, new DisableGravity(duration));
	}

	public static void applyFreeze(Plugin plugin, int ticks, LivingEntity mob) {
		if (isCCImmuneMob(mob)) {
			return;
		}

		applyStun(plugin, ticks, mob, false); // Freeze should apply a stun effect to cancel mob spells
		plugin.mEffectManager.addEffect(mob, "Frozen", new Frozen(ticks));
	}

	public static boolean isFrozen(LivingEntity mob) {
		return Plugin.getInstance().mEffectManager.hasEffect(mob, "Frozen");
	}

	public static void removeFreeze(Plugin plugin, LivingEntity mob) {
		plugin.mEffectManager.clearEffects(mob, "Frozen");
	}

	@Contract("null -> true")
	public static boolean shouldPauseSpells(@Nullable LivingEntity entity) {
		return entity == null || isStaggered(entity);
	}

	@Contract("null -> true")
	public static boolean shouldCancelSpells(@Nullable LivingEntity entity) {
		return entity == null || !entity.isValid() || entity.isDead() || isSilenced(entity) || isStunned(entity) || isFrozen(entity);
	}

	/*
	 * When we retrieve the location of the projectile, we get the location of the projectile the tick before
	 * it hits; any location data retrieved from later ticks is unreliable. This relies on the fact that the
	 * location on the tick before the actual hit is close to the location of the actual hit.
	 */
	public static Location getProjectileHitLocation(ProjectileHitEvent event) {
		Projectile proj = event.getEntity();
		World world = proj.getWorld();
		BoundingBox hitbox = proj.getBoundingBox();
		Vector increment = proj.getVelocity();
		int increments = (int) (increment.length() * 15);
		increment.normalize().multiply(0.1);

		Block block = event.getHitBlock();
		BoundingBox target = block != null ? block.getBoundingBox() : event.getHitEntity().getBoundingBox();

		for (int i = 0; i < increments; i++) {
			hitbox.shift(increment);
			if (hitbox.overlaps(target)) {
				return hitbox.getCenter().add(increment).toLocation(world);
			}
		}

		// If our manual search didn't find the target, then just default to the buggy location value
		return proj.getLocation();
	}

	// Only use this to set max health of newly spawned mobs
	public static void scaleMaxHealth(LivingEntity mob, double modifierPercent, String modifierName) {
		// Make sure the mob never has an invalid health
		if (modifierPercent < 0) {
			mob.setHealth(mob.getHealth() * (1 + modifierPercent));
		}

		addAttribute(mob, Attribute.GENERIC_MAX_HEALTH,
			new AttributeModifier(modifierName, modifierPercent, Operation.MULTIPLY_SCALAR_1));
		mob.setHealth(mob.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
	}

	public static void addAttribute(Attributable attributable, Attribute attribute, AttributeModifier modifier) {
		AttributeInstance instance = attributable.getAttribute(attribute);
		if (instance != null) {
			instance.addModifier(modifier);
		}
	}

	public static void removeAttribute(Attributable attributable, Attribute attribute, String modifierName) {
		AttributeInstance instance = attributable.getAttribute(attribute);
		if (instance != null) {
			for (AttributeModifier modifier : instance.getModifiers()) {
				if (modifier != null && modifier.getName().equals(modifierName)) {
					instance.removeModifier(modifier);
				}
			}
		}
	}

	public static void replaceAttribute(Attributable attributable, Attribute attribute, AttributeModifier attributeModifier) {
		removeAttribute(attributable, attribute, attributeModifier.getName());
		addAttribute(attributable, attribute, attributeModifier);
	}

	public static void removeAttributesContaining(Attributable attributable, Attribute attribute, String modifierName) {
		AttributeInstance instance = attributable.getAttribute(attribute);
		if (instance != null) {
			for (AttributeModifier modifier : instance.getModifiers()) {
				if (modifier != null && modifier.getName().contains(modifierName)) {
					instance.removeModifier(modifier);
				}
			}
		}
	}

	public static boolean hasAttributesContaining(Attributable attributable, Attribute attribute, String modifierName) {
		AttributeInstance instance = attributable.getAttribute(attribute);
		if (instance != null) {
			for (AttributeModifier modifier : instance.getModifiers()) {
				if (modifier != null && modifier.getName().contains(modifierName)) {
					return true;
				}
			}
		}
		return false;
	}


	public static double getMaxHealth(Attributable entity) {
		AttributeInstance maxHealth = entity.getAttribute(Attribute.GENERIC_MAX_HEALTH);
		return maxHealth == null ? 0 : maxHealth.getValue();
	}

	/**
	 * Returns {@code entity.getAttribute(attribute).getValue(value)} if the attribute exists, or {@code def} if not.
	 */
	public static double getAttributeOrDefault(Attributable entity, Attribute attribute, double def) {
		AttributeInstance attr = entity.getAttribute(attribute);
		return attr == null ? def : attr.getValue();
	}

	/**
	 * Returns {@code entity.getAttribute(attribute).getBaseValue(value)} if the attribute exists, or {@code def} if not.
	 */
	public static double getAttributeBaseOrDefault(Attributable entity, Attribute attribute, double def) {
		AttributeInstance attr = entity.getAttribute(attribute);
		return attr == null ? def : attr.getBaseValue();
	}

	/**
	 * Null-safe version of {@code entity.getAttribute(attribute).setBaseValue(value)}
	 */
	public static void setAttributeBase(Attributable entity, Attribute attribute, double value) {
		AttributeInstance attr = entity.getAttribute(attribute);
		if (attr != null) {
			attr.setBaseValue(value);
		}
	}

	public static void setMaxHealthAndHealth(LivingEntity entity, double value) {
		setAttributeBase(entity, Attribute.GENERIC_MAX_HEALTH, value);
		entity.setHealth(value);
	}

	public static boolean isSomeArrow(Entity projectile) {
		return isSomeArrow(projectile.getType());
	}

	public static boolean isSomeArrow(EntityType entityType) {
		// TippedArrow is deprecated
		return entityType == EntityType.ARROW || entityType == EntityType.SPECTRAL_ARROW;
	}

	public static final String PARALYZE_EFFECT_NAME = "ParalyzeEffect";

	public static void paralyze(Plugin plugin, int ticks, LivingEntity mob) {
		plugin.mEffectManager.addEffect(mob, PARALYZE_EFFECT_NAME, new Paralyze(ticks, plugin));
	}

	public static boolean isParalyzed(Plugin plugin, LivingEntity mob) {
		return plugin.mEffectManager.hasEffect(mob, PARALYZE_EFFECT_NAME);
	}

	public static void removeParalysis(Plugin plugin, LivingEntity mob) {
		NavigableSet<Effect> paralyses = plugin.mEffectManager.getEffects(mob, PARALYZE_EFFECT_NAME);
		if (paralyses != null) {
			paralyses.last().setDuration(0);
		}
	}

	public static double calculateCreeperExplosionDamage(Creeper creeper, LivingEntity entity, double originalDamage) {
		double baseDamage = getAttributeBaseOrDefault(creeper, Attribute.GENERIC_ATTACK_DAMAGE, 0);

		//Vanilla creepers have 2 attack damage for some reason - if we haven't intentionally set it, don't change the damage
		if (baseDamage <= 2) {
			return originalDamage;
		}

		double power = creeper.getExplosionRadius();
		if (creeper.isPowered()) {
			power *= 2;
		}

		return getAdjustedBlastDamage(power, originalDamage, baseDamage);
	}

	public static double getAdjustedBlastDamage(double power, double originalDamage, double baseDamage) {
		//Vanilla formula for maximum damage taken
		double maxOriginalDamage = 2 * 7 * power + 1;

		//1 damage is constant and doesn't scale
		double ratio = (originalDamage - 1) / (maxOriginalDamage - 1);
		return ratio * (baseDamage - 1) + 1;
	}

	// Adds a tag which removes the entity on unload.
	// See EntityListener, EntityRemoveFromWorldEvent
	public static void setRemoveEntityOnUnload(Entity e) {
		e.getScoreboardTags().add(Constants.Tags.REMOVE_ON_UNLOAD);
	}

	public static void disableBlockPlacement(FallingBlock fallingBlock) {
		fallingBlock.getScoreboardTags().add("DisableBlockPlacement");
	}

	public static double getCounterclockwiseAngle(Entity e1, Entity e2) {
		Vector lineOfSight = e2.getLocation().toVector().subtract(e1.getLocation().toVector());
		return Math.atan2(-lineOfSight.getX(), lineOfSight.getZ());
	}

	public static boolean isAbilityTriggeringProjectile(Projectile proj, boolean requireCritical) {
		if (proj instanceof AbstractArrow arrow) {
			return !requireCritical
				|| arrow.isCritical()
				|| (arrow.getShooter() instanceof Player player && PartingShot.hasImbuement(player))
				|| arrow instanceof Trident;
		} else if (proj instanceof Snowball) {
			ItemStatManager.PlayerItemStats projectileItemStats = DamageListener.getProjectileItemStats(proj);
			return projectileItemStats != null
				&& projectileItemStats.getMainhandAddStats().get(AttributeType.PROJECTILE_DAMAGE_ADD.getItemStat()) > 0;
		}
		return false;
	}

	public static boolean isShopShulker(@Nullable Entity entity) {
		if (entity instanceof Shulker shulker && ServerProperties.getShardName().equals("plots")) {
			Set<String> tags = shulker.getScoreboardTags();
			return tags.contains("player_shop") || tags.contains("guild_shop");
		}
		return false;
	}

	public static List<BlockState> getTileEntitiesInRange(Location location, int radius, Predicate<Block> blockPredicate) {
		double radiusSquared = 1.0 * radius * radius;
		List<BlockState> result = new ArrayList<>();
		for (int x = -radius; x < radius + 16; x += 16) {
			for (int z = -radius; z < radius + 16; z += 16) {
				Location offsetLocation = location.clone().add(x, 0, z);
				if (LocUtil.isLoaded(offsetLocation)) {
					result.addAll(offsetLocation.getChunk().getTileEntities(block -> block.getLocation().distanceSquared(location) <= radiusSquared && blockPredicate.test(block), false));
				}
			}
		}
		return result;
	}

	public static boolean hasTileEntityInRange(Location location, int radius, Predicate<Block> blockPredicate) {
		double radiusSquared = 1.0 * radius * radius;
		for (int x = -radius; x < radius + 16; x += 16) {
			for (int z = -radius; z < radius + 16; z += 16) {
				Location offsetLocation = location.clone().add(x, 0, z);
				if (LocUtil.isLoaded(offsetLocation)
					&& !offsetLocation.getChunk().getTileEntities(block -> block.getLocation().distanceSquared(location) <= radiusSquared && blockPredicate.test(block), false).isEmpty()) {
					return true;
				}
			}
		}
		return false;
	}

	public static LivingEntity copyMob(LivingEntity entity) {
		return copyMob(entity, entity.getLocation());
	}

	public static LivingEntity copyMob(LivingEntity entity, Location location) {
		LivingEntity newSpawn = (LivingEntity) entity.getWorld().spawnEntity(location, entity.getType());
		EntityEquipment equipment = entity.getEquipment();
		EntityEquipment newEquipment = newSpawn.getEquipment();
		if (equipment != null && newEquipment != null) {
			newEquipment.setBoots(equipment.getBoots());
			newEquipment.setLeggings(equipment.getLeggings());
			newEquipment.setChestplate(equipment.getChestplate());
			newEquipment.setHelmet(equipment.getHelmet());
			newEquipment.setItemInMainHand(equipment.getItemInMainHand());
			newEquipment.setItemInOffHand(equipment.getItemInOffHand());
		}
		newSpawn.customName(entity.customName());
		newSpawn.setInvisible(entity.isInvisible());
		newSpawn.setGlowing(entity.isGlowing());
		newSpawn.setRotation(entity.getLocation().getYaw(), entity.getLocation().getPitch());
		if (newSpawn instanceof Slime newSlime && entity instanceof Slime slime) {
			newSlime.setSize(slime.getSize());
			newSlime.addScoreboardTag("boss_nosplit");
		} else if (newSpawn instanceof Phantom newPhantom && entity instanceof Phantom phantom) {
			newPhantom.setSize(phantom.getSize());
		} else if (newSpawn instanceof Creeper newCreeper && entity instanceof Creeper creeper) {
			newCreeper.setPowered(creeper.isPowered());
		} else if (newSpawn instanceof Ageable newAgeable && entity instanceof Ageable ageable) {
			newAgeable.setAge(ageable.getAge());
			if (newSpawn instanceof ZombieVillager newVillager && entity instanceof ZombieVillager villager) {
				newVillager.setVillagerType(villager.getVillagerType());
			}
		} else if (newSpawn instanceof Shulker newShulker && entity instanceof Shulker shulker) {
			newShulker.setColor(shulker.getColor());
		}
		return newSpawn;
	}

	public static void fireworkAnimation(Entity entity) {
		fireworkAnimation(entity.getLocation());
	}

	public static void fireworkAnimation(Location loc) {
		fireworkAnimation(loc, List.of(Color.RED, Color.GREEN, Color.BLUE), FireworkEffect.Type.BURST, 5);
	}

	public static void fireworkAnimation(Location loc, List<Color> colors, FireworkEffect.Type type, int delay) {
		fireworkAnimation(loc, colors, type, delay, false);
	}

	public static void fireworkAnimation(Location loc, List<Color> colors, FireworkEffect.Type type, int delay, boolean flicker) {
		Firework fw = (Firework) loc.getWorld().spawnEntity(loc, EntityType.FIREWORK);
		FireworkMeta fwm = fw.getFireworkMeta();
		FireworkEffect.Builder fwBuilder = FireworkEffect.builder();
		fwBuilder.withColor(colors);
		fwBuilder.with(type);
		if (flicker) {
			fwBuilder.withFlicker();
		}
		FireworkEffect fwEffect = fwBuilder.build();
		fwm.addEffect(fwEffect);
		fw.setFireworkMeta(fwm);

		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), fw::detonate, delay);
	}

	/**
	 * Changes the size on a slime (or magma cube) or phantom without changing its current health, max health, damage, or armor
	 */
	public static void setSize(LivingEntity entity, int size) {
		double maxHealthBase = getAttributeBaseOrDefault(entity, Attribute.GENERIC_MAX_HEALTH, 0);
		double atkDamage = getAttributeBaseOrDefault(entity, Attribute.GENERIC_ATTACK_DAMAGE, 0);
		double armor = getAttributeBaseOrDefault(entity, Attribute.GENERIC_ARMOR, 0);
		double currentHealth = entity.getHealth();
		if (entity instanceof Slime slime) {
			slime.setSize(size);
		} else if (entity instanceof Phantom phantom) {
			phantom.setSize(size);
		}
		setAttributeBase(entity, Attribute.GENERIC_MAX_HEALTH, maxHealthBase);
		setAttributeBase(entity, Attribute.GENERIC_ATTACK_DAMAGE, atkDamage);
		setAttributeBase(entity, Attribute.GENERIC_ARMOR, armor);
		entity.setHealth(currentHealth);
	}

	/**
	 * Gets the size of a slime (or magma cube) or phantom. Returns 0 for other mobs.
	 */
	public static int getSize(LivingEntity entity) {
		if (entity instanceof Slime slime) {
			return slime.getSize();
		} else if (entity instanceof Phantom phantom) {
			return phantom.getSize();
		}
		return 0;
	}

	/**
	 * Makes an item entity invulnerable by adding the appropriate tag,
	 * so that EntityListener can cancel the appropriate hurt events.
	 */
	public static void makeItemInvulnerable(Item item) {
		item.addScoreboardTag(EntityListener.INVULNERABLE_ITEM_TAG);
	}

	public static BlockDisplay spawnBlockDisplay(World world, Location loc, Material type, float width, float height, boolean fullBrightness) {
		return spawnBlockDisplay(world, loc, type.createBlockData(), width, height, fullBrightness);
	}

	public static BlockDisplay spawnBlockDisplay(World world, Location loc, BlockData blockData, float width, float height, boolean fullBrightness) {
		BlockDisplay display = world.spawn(loc, BlockDisplay.class);
		display.setBlock(blockData);
		scaleDisplay(display, width, height);
		if (fullBrightness) {
			lightDisplay(display);
		}
		return display;
	}

	public static void scaleDisplay(Display display, float width, float height) {
		scaleDisplay(display, width, height, width);
	}

	public static void scaleDisplay(Display display, float x, float y, float z) {
		display.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(x, y, z), new Quaternionf()));
	}

	public static void lightDisplay(Display display) {
		display.setBrightness(new Display.Brightness(15, 15));
	}

	public static @Nullable Item createUnpickableItem(Material material, Location location) {
		Entity itemEntity = location.getWorld().spawnEntity(location, EntityType.DROPPED_ITEM);
		if (itemEntity instanceof Item item) {
			item.setItemStack(new ItemStack(material));
			item.setCanMobPickup(false);
			item.setCanPlayerPickup(false);
			makeItemInvulnerable(item);

			return item;
		}
		return null;
	}

	public static boolean isInFieldOfView(LivingEntity entity, LivingEntity entityInSight) {
		Vector lineOfSight = new Vector(0, 0, 1);
		lineOfSight.rotateAroundY(Math.toRadians(-entity.getLocation().getYaw()));
		Vector mobToPlayer = entityInSight.getLocation().toVector().subtract(entity.getLocation().toVector());
		return !(lineOfSight.angle(mobToPlayer) > Math.toRadians(75.0));
	}

	// Checks feet, eyes, and 4 corners of the entity (corners calculated at the middle y value between feet and eyes).
	public static boolean playerCantSeeEntity(Player player, LivingEntity entity) {
		World world = player.getWorld();
		Location eyeLocation = entity.getEyeLocation();
		Location feetLocation = entity.getLocation();
		double midHeight = (eyeLocation.getY() + feetLocation.getY()) / 2;
		double xCoord = feetLocation.getX();
		double zCoord = feetLocation.getZ();
		double entityHalfWidth = entity.getWidth() / 2;

		return !player.hasLineOfSight(eyeLocation) && !player.hasLineOfSight(feetLocation)
			&& !player.hasLineOfSight(new Location(world, xCoord + entityHalfWidth, midHeight, zCoord + entityHalfWidth))
			&& !player.hasLineOfSight(new Location(world, xCoord + entityHalfWidth, midHeight, zCoord - entityHalfWidth))
			&& !player.hasLineOfSight(new Location(world, xCoord - entityHalfWidth, midHeight, zCoord + entityHalfWidth))
			&& !player.hasLineOfSight(new Location(world, xCoord - entityHalfWidth, midHeight, zCoord - entityHalfWidth));
	}

	// returns change in mob's health
	public static double healMob(LivingEntity mob, double healAmount) {
		if (healAmount <= 0 || mob.isDead()) {
			return 0;
		}

		EntityRegainHealthEvent event = new EntityRegainHealthEvent(mob, healAmount, EntityRegainHealthEvent.RegainReason.CUSTOM);
		Bukkit.getPluginManager().callEvent(event);
		if (!event.isCancelled()) {
			double oldHealth = mob.getHealth();
			double newHealth = Math.min(oldHealth + event.getAmount(), getMaxHealth(mob));
			mob.setHealth(newHealth);

			return newHealth - oldHealth;
		}

		return 0;
	}


	// From minecraft.wiki
	public enum Aerodynamics {
		DEFAULT(0.08, 0.98, 0.91),
		BOATS(0.04, 1.0, 0.9),
		SLOW_FALLING(0.01, 0.98, 0.91),
		FISHING_BOB(0.03, 0.92, 0.92),
		MINECART(0.04, 0.95, 0.95),
		NO_GRAVITY_PROJECTILES(0.0, 0.95, 0.95),
		DANGEROUS_WITHER_SKULL(0.0, 0.73, 0.73),
		WIND_CHARGES(0.0, 1.0, 1.0),
		ITEMS_AND_FALLING_BLOCKS(0.04, 0.98, 0.98),
		EXPERIENCE_ORB(0.03, 0.98, 0.98),
		BALLS(0.03, 0.99, 0.99),
		PROJECTILES(0.05, 0.99, 0.99),
		SPLASH_POTION(0.05, 0.99, 0.99),
		BOTTLE_OF_ENCHANTING(0.07, 0.99, 0.99),
		LLAMA_SPIT(0.06, 0.99, 0.99),
		;

		private final double mGravity;
		private final double mVerticalDrag;
		private final double mHorizontalDrag;

		Aerodynamics(double gravity, double vDrag, double hDrag) {
			mGravity = gravity;
			mVerticalDrag = vDrag;
			mHorizontalDrag = hDrag;
		}

		public double getGravity() {
			return mGravity;
		}

		public double getVerticalDrag() {
			return mVerticalDrag;
		}

		public double getHorizontalDrag() {
			return mHorizontalDrag;
		}
	}

	public static Aerodynamics getEntityAerodynamics(Entity entity) {
		if (entity instanceof LivingEntity livingEntity && livingEntity.hasPotionEffect(PotionEffectType.SLOW_FALLING)) {
			return Aerodynamics.SLOW_FALLING;
		}

		EntityType entityType = entity.getType();

		return switch (entityType) {
			case BOAT,
				 CHEST_BOAT -> Aerodynamics.BOATS;
			case FISHING_HOOK -> Aerodynamics.FISHING_BOB;
			case MINECART,
			     MINECART_CHEST,
			     MINECART_COMMAND,
			     MINECART_FURNACE,
			     MINECART_HOPPER,
			     MINECART_MOB_SPAWNER,
			     MINECART_TNT -> Aerodynamics.MINECART;
			case FIREBALL,
				 DRAGON_FIREBALL,
				 FIREWORK -> Aerodynamics.NO_GRAVITY_PROJECTILES;
			case WITHER_SKULL -> {
				// special little guy
				if (entity instanceof WitherSkull skull && skull.isCharged()) {
					yield Aerodynamics.DANGEROUS_WITHER_SKULL;
				}
				yield Aerodynamics.NO_GRAVITY_PROJECTILES;
			}
			case EGG,
				 SNOWBALL,
				 ENDER_PEARL -> Aerodynamics.BALLS;
			case SPLASH_POTION -> Aerodynamics.SPLASH_POTION;
			case THROWN_EXP_BOTTLE -> Aerodynamics.BOTTLE_OF_ENCHANTING;
			case LLAMA_SPIT -> Aerodynamics.LLAMA_SPIT;
			case ARROW,
				 SPECTRAL_ARROW,
				 TRIDENT -> Aerodynamics.PROJECTILES;
			case WIND_CHARGE -> Aerodynamics.WIND_CHARGES;
			default -> Aerodynamics.DEFAULT;
		};
	}

	// Gets the launch velocity of the mob as if it's NOT on the ground!!!
	// Use version adapter to set onGround to false!
	public static Vector getRawLaunchVelocity(Entity entity, Location targetLocation, int ticks) {
		if (entity.isInWater()) {
			// Work in progress; this isn't exactly accurate
			OptionalDouble distSquare = LocationUtils.safeDistanceSquared(entity.getLocation(), targetLocation);
			if (distSquare.isEmpty()) {
				return new Vector(0, 0, 0);
			}
			double speed = calcHorizontal(Math.sqrt(distSquare.getAsDouble()), 0.8, ticks);
			return LocationUtils.getDirectionTo(targetLocation, entity.getLocation()).multiply(speed);
		} else {
			Location displacement = targetLocation.clone().subtract(entity.getLocation());
			Aerodynamics aerodynamics = getEntityAerodynamics(entity);

			double x = calcHorizontal(displacement.x(), aerodynamics.getHorizontalDrag(), ticks);
			double y = calcVertical(displacement.y(), aerodynamics.getVerticalDrag(), aerodynamics.getGravity(), ticks);
			double z = calcHorizontal(displacement.z(), aerodynamics.getHorizontalDrag(), ticks);

			return new Vector(x, y, z);
		}
	}

	private static double calcHorizontal(double hDisplacement, double hDrag, double ticks) {
		if (ticks <= 0) {
			return hDisplacement;
		}
		return hDisplacement * (1 - hDrag) / (1 - Math.pow(hDrag, ticks - 1));
	}

	private static double calcVertical(double vDisplacement, double vDrag, double gravity, double ticks) {
		if (ticks <= 0) {
			return vDisplacement;
		}
		double n = ticks - 1;
		return ((1 - vDrag) * vDisplacement + vDrag * n * gravity) / (1 - Math.pow(vDrag, n)) - gravity * vDrag / (1 - vDrag);
	}

	// returns change in mob's health
	public static double healMobPercent(LivingEntity mob, double healPercentage) {
		// note that healPercentage is a percentage - 100 is a full heal, 50 is a half heal, etc.
		if (healPercentage <= 0 || mob.isDead()) {
			return 0;
		}
		double healAmount = getMaxHealth(mob) * healPercentage / 100;
		EntityRegainHealthEvent event = new EntityRegainHealthEvent(mob, healAmount, EntityRegainHealthEvent.RegainReason.CUSTOM);
		Bukkit.getPluginManager().callEvent(event);
		if (!event.isCancelled()) {
			double oldHealth = mob.getHealth();
			double newHealth = Math.min(oldHealth + event.getAmount(), getMaxHealth(mob));
			mob.setHealth(newHealth);

			return newHealth - oldHealth;
		}

		return 0;
	}

	public static void setDirection(Vector direction, Entity entity) {
		double[] yawPitch = VectorUtils.vectorToRotation(direction);
		if (!Double.isFinite(yawPitch[0]) || !Double.isFinite(yawPitch[1])) {
			return;
		}
		entity.setRotation((float) yawPitch[0], (float) yawPitch[1]);
	}

	public static void hideEntityAndNametag(Entity entity) {
		entity.setInvisible(true);
		CursedListener.hideNametag(entity);
	}

	public static void showEntityAndNametag(Entity entity) {
		entity.setInvisible(false);
		CursedListener.showNametag(entity);
	}

	public static void makeVisibleOnlyTo(Entity entity, Player player) {
		NmsUtils.getVersionAdapter().setVisibleByDefaultRaw(entity, false);
		for (Player p : entity.getTrackedBy()) {
			if (!player.equals(p)) {
				p.hideEntity(Plugin.getInstance(), entity);
			}
		}
	}
}
