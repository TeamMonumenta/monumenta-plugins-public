package com.playmonumenta.plugins.bosses.bosses;

import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.BossManager;
import com.playmonumenta.plugins.bosses.SpellManager;
import com.playmonumenta.plugins.bosses.parameters.BossParam;
import com.playmonumenta.plugins.bosses.parameters.LoSPool;
import com.playmonumenta.plugins.delves.DelvesManager;
import com.playmonumenta.plugins.effects.ProjectileIframe;
import com.playmonumenta.plugins.events.CustomEffectApplyEvent;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.events.HemorrhageEvent;
import com.playmonumenta.plugins.listeners.MobListener;
import com.playmonumenta.plugins.utils.DamageUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.plugins.utils.MetadataUtils;
import com.playmonumenta.plugins.utils.NmsUtils;
import com.playmonumenta.plugins.utils.VectorUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class WormBoss extends BossAbilityGroup {
	public static final String identityTag = "boss_worm";
	public static final String IGNORE_WORM_TAG = WormSegmentBoss.identityTag;

	public static class Parameters extends BossParameters {
		public int DETECTION = 64;

		@BossParam(help = "If true, parts move along the exact same path that the head did. If false, they follow the segment in front of them, and non-flying segments get gravity if the head is on the ground.")
		public boolean SNAKE_MOVEMENT = false;

		@BossParam(help = "Number of segments of this worm, including the head and tail")
		public int LENGTH = 5;

		@BossParam(help = "Distance between segments, as a fraction of the segments' horizontal hitbox sizes.")
		public double SEGMENT_DISTANCE = 0.8;

		@BossParam(help = "Pool from which to take body segments. If not set, will use a copy of the main mob without passengers. These should probably have the delve immune tag.")
		public LoSPool BODY_POOL = LoSPool.LibraryPool.EMPTY;

		@BossParam(help = "Pool from which to take the tail segment. If not set, will use a copy of the main mob without passengers. These should probably have the delve immune tag.")
		public LoSPool TAIL_POOL = LoSPool.LibraryPool.EMPTY;

		@BossParam(help = "Pool from which to take body passengers.")
		public LoSPool BODY_PASSENGER_POOL = LoSPool.LibraryPool.EMPTY;

		@BossParam(help = "How often to place a body passenger (e.g. 3 = every third segment). The first is placed after this many body segments.")
		public int BODY_PASSENGER_INTERVAL = 1;

		@BossParam(help = "Pool from which to take the tail passenger.")
		public LoSPool TAIL_PASSENGER_POOL = LoSPool.LibraryPool.EMPTY;

		@BossParam(help = "Size of the body entities (for slimes etc.). -1 to use the head's size. Does not affect body segments if a mob pool is used for body segments.")
		public int BODY_SIZE = -1;
		@BossParam(help = "Size of the tail entity (for slimes etc.). -1 to use the head's size. Does not affect the tail if a mob pool is used for the tail.")
		public int TAIL_SIZE = -1;

	}

	private final List<LivingEntity> mParts = new ArrayList<>();
	private final Parameters mParams;
	private final WormMovement mMovement;
	private double mHeadDamageThisTick = 0;

	public WormBoss(Plugin plugin, LivingEntity boss) {
		super(plugin, identityTag, boss);

		mParams = BossParameters.getParameters(boss, identityTag, new Parameters());

		double bossInitialHp = EntityUtils.getAttributeBaseOrDefault(mBoss, Attribute.GENERIC_MAX_HEALTH, boss.getHealth());
		for (int i = 1; i < mParams.LENGTH - 1; i++) {
			summonPart(mParams, i, false, bossInitialHp);
		}
		summonPart(mParams, mParams.LENGTH - 1, true, bossInitialHp);

		mMovement = mParams.SNAKE_MOVEMENT ? new SnakeMovement(boss.getLocation().toVector()) : new FollowMovement();

		new BukkitRunnable() {
			private double mLastMaxHealth = -1;
			@Override
			public void run() {
				if (!mBoss.isValid()) {
					cancel();
					return;
				}
				double maxHealth = EntityUtils.getAttributeBaseOrDefault(mBoss, Attribute.GENERIC_MAX_HEALTH, 1);
				double health = Math.clamp(mBoss.getHealth(), 0, maxHealth);
				boolean setMaxHealth = false;
				if (mLastMaxHealth != maxHealth) {
					mLastMaxHealth = maxHealth;
					setMaxHealth = true;
				}
				for (LivingEntity part : mParts) {
					if (setMaxHealth) {
						EntityUtils.setAttributeBase(part, Attribute.GENERIC_MAX_HEALTH, maxHealth);
					}
					part.setHealth(health);
				}
				mMovement.move();
			}
		}.runTaskTimer(plugin, 0, 1);

		super.constructBoss(SpellManager.EMPTY, Collections.emptyList(), mParams.DETECTION, null);
	}

	private void summonPart(Parameters params, int index, boolean tail, double health) {
		double logIndex = Math.log(1 + index / 6.0);
		Location spawnLocation = mBoss.getLocation().add(VectorUtils.rotateYAxis(new Vector(mBoss.getWidth() * (0.8 + logIndex), 0, 0), 500 * logIndex));
		LivingEntity part = null;
		LoSPool pool = tail ? params.TAIL_POOL : params.BODY_POOL;
		if (pool != null) {
			part = (LivingEntity) pool.spawn(spawnLocation);
		}
		if (part == null) {
			part = EntityUtils.copyMob(mBoss, spawnLocation);
		}
		part.addScoreboardTag(DelvesManager.AVOID_MODIFIERS);
		part.addScoreboardTag(EntityUtils.IGNORE_DEATH_TRIGGERS_TAG);
		part.addScoreboardTag(EntityUtils.DONT_ENTER_BOATS_TAG);
		try {
			BossManager.getInstance().manuallyRegisterBoss(part, new WormSegmentBoss(mPlugin, part, mBoss, this));
		} catch (Exception e) {
			MMLog.severe("Failed to create boss WormSegmentBoss", e);
		}
		int size = tail ? params.TAIL_SIZE : params.BODY_SIZE;
		if (size >= 0) {
			EntityUtils.setSize(part, size);
		}
		String name = mBoss.getName();
		part.customName(Component.text(name + (tail ? " Tail" : " Body")));

		part.setSilent(true);
		part.getPassengers().forEach(passenger -> {
			passenger.setSilent(true);
			passenger.addScoreboardTag(DelvesManager.AVOID_MODIFIERS);
			passenger.addScoreboardTag(EntityUtils.IGNORE_DEATH_TRIGGERS_TAG);
			passenger.addScoreboardTag(EntityUtils.DONT_ENTER_BOATS_TAG);
			if (passenger instanceof LivingEntity livingEntity) {
				try {
					BossManager.getInstance().manuallyRegisterBoss(livingEntity, new WormSegmentBoss(mPlugin, livingEntity, null, null));
					// We still want the bosstag so that it doesn't proc Cloaked or UA or whatever, but we don't want damage transference, so set the head to null
				} catch (Exception e) {
					MMLog.severe("Failed to create boss WormSegmentBoss", e);
				}
			}
		});
		mParts.add(part);

		if (tail || index % params.BODY_PASSENGER_INTERVAL == 0) {
			LoSPool passengerPool = tail ? params.TAIL_PASSENGER_POOL : params.BODY_PASSENGER_POOL;
			Entity passenger = passengerPool.spawn(part.getLocation());
			if (passenger != null) {
				part.addPassenger(passenger);
			}
		}

		EntityUtils.setRemoveEntityOnUnload(part);
		part.setAI(false);
		mBoss.getCollidableExemptions().add(part.getUniqueId());
		EntityUtils.setAttributeBase(part, Attribute.GENERIC_MAX_HEALTH, health);
		part.setHealth(health);

		// prevent dropping XP (and items)
		MetadataUtils.setMetadata(part, Constants.SPAWNER_COUNT_METAKEY, MobListener.SPAWNER_DROP_THRESHOLD + 1);

	}

	public void segmentDamage(@Nullable LivingEntity livingDamager, double segmentDamageThisTick) {
		if (segmentDamageThisTick > mHeadDamageThisTick) {
			DamageUtils.damage(livingDamager, mBoss, DamageEvent.DamageType.UNSCALABLE, segmentDamageThisTick - mHeadDamageThisTick, null, false);
		}
	}

	@Override
	public void onHurt(DamageEvent event) {
		mHeadDamageThisTick = Math.max(mHeadDamageThisTick, event.getDamage());
		if (!MetadataUtils.checkOnceThisTick(mPlugin, mBoss, "ResetHeadDamage")) {
			return;
		}
		Bukkit.getScheduler().runTaskLater(mPlugin, () -> mHeadDamageThisTick = 0, 1);
	}

	@Override
	public void death(@Nullable EntityDeathEvent event) {
		for (LivingEntity part : mParts) {
			part.setInvulnerable(false);
			part.setHealth(0);
		}
	}

	@Override
	public void bossHemorrhaged(HemorrhageEvent event) {
		for (LivingEntity livingEntity : mParts) {
			if (!livingEntity.isDead()) {
				EntityUtils.applyHemorrhageCooldown(
					Plugin.getInstance(),
					livingEntity, true);
			}
		}
	}

	@Override
	public void customEffectAppliedToBoss(CustomEffectApplyEvent event) {
		if (event.getEffect() instanceof ProjectileIframe projectileIframe) {
			// Has to be hardcoded for proj iframes...
			for (LivingEntity part : mParts) {
				if (!part.isDead()) {
					Plugin.getInstance().mEffectManager
						.addEffect(part, ProjectileIframe.SOURCE, projectileIframe.cleanCopy());
				}
			}
		}
	}

	@Override
	public void unload(UnloadReason reason) {
		super.unload(reason);
		if (!mBoss.isDead()) {
			// Would really like to remove the entities here, but removal isn't allowed during chunk unloading
			// Instead just clear the list, the entities have REMOVE_ON_UNLOAD tag so they'll be removed when the chunk loads next
			mParts.clear();
		}
	}

	private interface WormMovement {
		void move();
	}

	private class FollowMovement implements WormMovement {

		private final double[] mFallSpeeds;

		private FollowMovement() {
			mFallSpeeds = new double[mParts.size()];
		}

		@Override
		public void move() {
			LivingEntity previousPart = mBoss;
			for (int i = 0; i < mParts.size(); i++) {
				LivingEntity part = mParts.get(i);
				// Disabling AI also disables gravity, but that makes worms look weird, so manually apply gravity
				if (mBoss.isOnGround() && !EntityUtils.isFlyingMob(part)) {
					double fallSpeed = mFallSpeeds[i]; // Using velocity to store this information is not possible, as it is reset to 0 every tick
					fallSpeed = fallSpeed * 0.98 - 0.08;
					NmsUtils.getVersionAdapter().moveEntity(part, new Vector(0, fallSpeed, 0));
					mFallSpeeds[i] = fallSpeed;
				} else {
					mFallSpeeds[i] = 0;
				}
				double desiredDistance = (previousPart.getBoundingBox().getWidthX() + part.getBoundingBox().getWidthX()) / 2 * mParams.SEGMENT_DISTANCE;
				Vector relativePosition = part.getLocation().toVector().subtract(previousPart.getLocation().toVector());
				double distance = relativePosition.length();
				if (distance > 0.001) {
					relativePosition.multiply(1 / distance);
					Location newLocation;
					if (distance > desiredDistance) {
						newLocation = previousPart.getLocation().add(relativePosition.clone().multiply(desiredDistance));
					} else {
						newLocation = part.getLocation();
					}
					// look at next segment
					newLocation.setDirection(relativePosition.multiply(-1));
					// Use NMS utils to move the segment even if it has a passenger
					NmsUtils.getVersionAdapter().setEntityLocation(part, newLocation.toVector(), newLocation.getYaw(), newLocation.getPitch());
				}
				previousPart = part;
			}
		}
	}

	private class SnakeMovement implements WormMovement {

		private static class SnakePosition {

			final Vector mPos;
			@Nullable SnakePosition mPrevious;
			final double mDistanceToPrevious;

			private SnakePosition(Vector pos, @Nullable SnakePosition last, double distanceToLast) {
				mPos = pos;
				mPrevious = last;
				mDistanceToPrevious = distanceToLast;
			}

		}

		private SnakePosition mFirst;

		private SnakeMovement(Vector pos) {
			SnakePosition previousPos = null;
			for (int i = mParts.size() - 1; i >= 0; i--) {
				LivingEntity part = mParts.get(i);
				previousPos = new SnakePosition(part.getLocation().toVector(), previousPos, previousPos == null ? Double.POSITIVE_INFINITY : previousPos.mPos.distance(part.getLocation().toVector()));
			}
			mFirst = new SnakePosition(pos, previousPos, previousPos == null ? Double.POSITIVE_INFINITY : previousPos.mPos.distance(pos));
		}

		@Override
		public void move() {

			add(mBoss.getLocation().toVector());

			double distance = 0;
			SnakePosition pos = mFirst;
			LivingEntity previousPart = mBoss;
			for (LivingEntity part : mParts) {
				double desiredDistance = (previousPart.getBoundingBox().getWidthX() + part.getBoundingBox().getWidthX()) / 2 * mParams.SEGMENT_DISTANCE;
				distance += desiredDistance;
				while (pos.mPrevious != null && distance > pos.mDistanceToPrevious) {
					distance -= pos.mDistanceToPrevious;
					pos = pos.mPrevious;
				}

				Vector newPos = pos.mPos.clone();
				if (pos.mPrevious != null) {
					newPos.add(pos.mPrevious.mPos.clone().subtract(pos.mPos).multiply(distance / pos.mDistanceToPrevious));
				}
				Location newLocation = newPos.toLocation(part.getWorld());
				// look at next segment
				newLocation.setDirection(previousPart.getLocation().toVector().subtract(newPos));
				// Use NMS utils to move the segment even if it has a passenger
				NmsUtils.getVersionAdapter().setEntityLocation(part, newLocation.toVector(), newLocation.getYaw(), newLocation.getPitch());
				previousPart = part;
			}
			if (pos.mPrevious != null) {
				pos.mPrevious.mPrevious = null;
			}

		}

		void add(Vector pos) {
			double distance = mFirst.mPos.distance(pos);
			mFirst = new SnakePosition(pos, mFirst, distance);
		}

	}

}
