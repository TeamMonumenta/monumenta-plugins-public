package com.playmonumenta.plugins.adapters;

import com.google.gson.JsonObject;
import com.playmonumenta.mixinapi.v1.CustomMeleeAttackGoal;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.event.server.ServerResourcesReloadedEvent;
import io.papermc.paper.util.CollisionUtil;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.commands.ReloadCommand;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.LandOnOwnersShoulderGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.DefendVillageTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.functions.SetNbtFunction;
import net.minecraft.world.level.storage.loot.providers.number.BinomialDistributionGenerator;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.ScoreboardValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.level.storage.loot.providers.score.ScoreboardNameProvider;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_20_R3.CraftLootTable;
import org.bukkit.craftbukkit.v1_20_R3.CraftParticle;
import org.bukkit.craftbukkit.v1_20_R3.CraftServer;
import org.bukkit.craftbukkit.v1_20_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftCreature;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftEntityType;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftEntityTypes;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftHoglin;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftMob;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftParrot;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftPiglin;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftPiglinBrute;
import org.bukkit.craftbukkit.v1_20_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_20_R3.inventory.CraftInventoryView;
import org.bukkit.craftbukkit.v1_20_R3.inventory.CraftItemStack;
import org.bukkit.craftbukkit.v1_20_R3.scoreboard.CraftScoreboard;
import org.bukkit.craftbukkit.v1_20_R3.util.CraftNamespacedKey;
import org.bukkit.craftbukkit.v1_20_R3.util.CraftVector;
import org.bukkit.entity.AbstractSkeleton;
import org.bukkit.entity.CaveSpider;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Drowned;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fox;
import org.bukkit.entity.Hoglin;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.PiglinBrute;
import org.bukkit.entity.Player;
import org.bukkit.entity.Spider;
import org.bukkit.entity.Wither;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.memory.MemoryKey;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.LootTable;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("checkstyle:TypeName")
public class VersionAdapter_v1_20_R3 implements VersionAdapter {
	public static class CustomDamageSource extends DamageSource {
		private final boolean mBlockable;
		@Nullable
		private final String mKilledUsingMsg;
		@Nullable
		private final net.minecraft.world.entity.Entity mDamager;
		private final boolean mCauseKnockback;
		private final boolean mBypassIFrames;

		public CustomDamageSource(Holder<DamageType> type, @Nullable net.minecraft.world.entity.Entity damager, @Nullable net.minecraft.world.entity.Entity directSource,
								  boolean blockable, @Nullable String killedUsingMsg, boolean causeKnockback, boolean bypassIFrames) {
			super(type, directSource, damager);
			mDamager = damager;
			mBlockable = blockable;
			mKilledUsingMsg = killedUsingMsg;
			mCauseKnockback = causeKnockback;
			mBypassIFrames = bypassIFrames;
		}

		@Override
		public Component getLocalizedDeathMessage(@NotNull net.minecraft.world.entity.LivingEntity killed) {
			if (this.mDamager == null) {
				// death.attack.magic=%1$s was killed by magic
				String s = "death.attack.magic";
				return Component.translatable(s, killed.getDisplayName());
			} else if (mKilledUsingMsg == null || mKilledUsingMsg.isEmpty()) {
				// death.attack.mob=%1$s was killed by %2$s
				String s = "death.attack.mob";
				return Component.translatable(s, killed.getDisplayName(), this.mDamager.getDisplayName());
			} else {
				// death.attack.indirectMagic.item=%1$s was killed by %2$s using %3$s
				String s = "death.attack.indirectMagic.item";
				return Component.translatable(s, killed.getDisplayName(), this.mDamager.getDisplayName(), mKilledUsingMsg);
			}
		}

		@Override
		public boolean is(@NotNull TagKey<DamageType> tag) {
			if (!mCauseKnockback && (tag.equals(DamageTypeTags.NO_KNOCKBACK) || tag.equals(DamageTypeTags.NO_IMPACT))) {
				return true;
			} else if (mBypassIFrames && tag.equals(DamageTypeTags.BYPASSES_COOLDOWN)) {
				return true;
			} else if (!mBlockable && tag.equals(DamageTypeTags.BYPASSES_SHIELD)) {
				return true;
			}
			return super.is(tag);
		}

		@Override
		public boolean is(@NotNull ResourceKey<DamageType> typeKey) {
			// Stored in DamageTypes
			// return super.is(typeKey);
			return false;
		}
	}

	public static class CustomMobAgroMeleeAttack extends MeleeAttackGoal implements CustomMeleeAttackGoal {
		@FunctionalInterface
		public interface RangePredicate {
			boolean test(PathfinderMob mob, net.minecraft.world.entity.LivingEntity target, double attackRangeSqr);
		}

		public static class Builder {
			private final PathfinderMob mMob;
			@Nullable
			private DamageAction mAction = null;
			private boolean mRequireSight = false;
			private RangePredicate mRangeChecker = (mob, target, attackRangeSqr) -> {
				double dx = mob.getX() - target.getX();
				double dy = mob.getY() + mob.getBbHeight() / 2 - (target.getY() + target.getBbHeight() / 2);
				double dz = mob.getZ() - target.getZ();

				return dx * dx + dy * dy + dz * dz <= attackRangeSqr;
			};
			private double mAttackRange = 0;
			private double mSpeed = 1;
			private boolean mPauseWhenMobIdle = false;

			public Builder(PathfinderMob entity) {
				this.mMob = entity;
			}

			public Builder action(DamageAction action) {
				this.mAction = action;
				return this;
			}

			public Builder requireSight(boolean requireSight) {
				this.mRequireSight = requireSight;
				return this;
			}

			public Builder attackRange(double attackRange) {
				this.mAttackRange = attackRange;
				return this;
			}

			public Builder speed(double speed) {
				this.mSpeed = speed;
				return this;
			}

			public Builder pauseWhenMobIdle(boolean pauseWhenMobIdle) {
				this.mPauseWhenMobIdle = pauseWhenMobIdle;
				return this;
			}

			public Builder rangeChecker(RangePredicate rangeChecker) {
				this.mRangeChecker = rangeChecker;
				return this;
			}

			public CustomMobAgroMeleeAttack build() {
				return new CustomMobAgroMeleeAttack(mMob, mAction, mRequireSight, mAttackRange, mSpeed,
					mPauseWhenMobIdle,
					mRangeChecker);
			}
		}

		public static Builder builder(PathfinderMob mob) {
			return new Builder(mob);
		}

		@Nullable
		private final VersionAdapter.DamageAction mDamageAction;
		private final boolean mRequireSight;
		private final double mAttackRangeSquared;
		private final RangePredicate mRangeChecker;

		private CustomMobAgroMeleeAttack(
			PathfinderMob entity,
			@Nullable VersionAdapter.DamageAction action,
			boolean requireSight,
			double attackRange,
			double speed,
			boolean pauseWhenMobIdle,
			RangePredicate rangeChecker
		) {
			super(entity, speed, pauseWhenMobIdle);
			mDamageAction = action;
			this.mRequireSight = requireSight;
			mAttackRangeSquared = attackRange * attackRange;
			this.mRangeChecker = rangeChecker;
		}

		@Override
		protected void checkAndPerformAttack(@NotNull net.minecraft.world.entity.LivingEntity target) {
			if (this.isTimeToAttack() && isWithinAttackRange(target.getBukkitLivingEntity()) && (!mRequireSight || this.mob.getSensing().hasLineOfSight(target))) {
				this.resetAttackCooldown();
				this.mob.swing(InteractionHand.MAIN_HAND);
				if (mDamageAction == null) {
					this.mob.doHurtTarget(target);
				} else {
					mDamageAction.damage(target.getBukkitLivingEntity());
				}
			}
		}

		// The naming scheme here is a bit terrible, sorry :(
		@Override
		public boolean isWithinAttackRange(LivingEntity e) {
			final var target = ((CraftLivingEntity) e).getHandle();

			if (mAttackRangeSquared == 0) {
				return this.mob.isWithinMeleeAttackRange(target);
			}

			return mRangeChecker.test(mob, target, mAttackRangeSquared);
		}
	}

	public static final ResourceKey<DamageType> CUSTOM_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("monumenta:custom"));

	public VersionAdapter_v1_20_R3(@SuppressWarnings("PMD.UnusedFormalParameter") Logger logger) {
	}

	@Override
	public void removeAllMetadata(Plugin plugin) {
		final var server = (CraftServer) plugin.getServer();
		server.getEntityMetadata().removeAll(plugin);
		server.getPlayerMetadata().removeAll(plugin);
		server.getWorldMetadata().removeAll(plugin);
		for (final var world : Bukkit.getWorlds()) {
			((CraftWorld) world).getBlockMetadata().removeAll(plugin);
		}
	}

	@Override
	public void customDamageEntity(@Nullable LivingEntity damager, @Nullable Entity directSource, LivingEntity damagee, double amount,
								   boolean blockable, @Nullable String killedUsingMsg, boolean causeKnockback, boolean bypassIFrames) {
		// this will throw if not present in the datapack
		final var type = ((CraftLivingEntity) damagee).getHandle()
			.level()
			.registryAccess()
			.registryOrThrow(Registries.DAMAGE_TYPE)
			.getHolder(CUSTOM_DAMAGE).get();

		final var reason = new CustomDamageSource(
			type,
			damager == null ? null : ((CraftLivingEntity) damager).getHandle(),
			directSource == null ? null : ((CraftEntity) directSource).getHandle(),
			blockable,
			killedUsingMsg,
			causeKnockback,
			bypassIFrames
		);

		((CraftLivingEntity) damagee).getHandle().hurt(reason, (float) amount);
	}

	// Can't get around this.
	@SuppressWarnings("unchecked")
	@Override
	public <T extends Entity> T duplicateEntity(T entity) {
		final var newEntity = (T) entity.getWorld().spawnEntity(entity.getLocation(), entity.getType());

		final var tag = ((CraftEntity) entity).getHandle().saveWithoutId(new CompoundTag());
		tag.remove("UUID");
		tag.remove("UUIDMost");
		tag.remove("UUIDLeast");

		((CraftEntity) newEntity).getHandle().load(tag);

		return newEntity;
	}

	@Override
	public Vector getActualDirection(Entity entity) {
		final var vector = new Vector();

		double pitch = ((CraftEntity) entity).getHandle().getXRot();
		double yaw = ((CraftEntity) entity).getHandle().getYRot();

		vector.setY(-Math.sin(Math.toRadians(pitch)));

		double xz = Math.cos(Math.toRadians(pitch));

		vector.setX(-xz * Math.sin(Math.toRadians(yaw)));
		vector.setZ(xz * Math.cos(Math.toRadians(yaw)));

		return vector;
	}

	@Override
	public int getAttackCooldown(LivingEntity entity) {
		return ((CraftLivingEntity) entity).getHandle().attackStrengthTicker;
	}

	@Override
	public void setAttackCooldown(LivingEntity entity, int newCooldown) {
		((CraftLivingEntity) entity).getHandle().attackStrengthTicker = newCooldown;
	}

	@Override
	public void releaseActiveItem(LivingEntity entity, boolean clearActiveItem) {
		final var nmsEntity = ((CraftLivingEntity) entity).getHandle();
		if (clearActiveItem) {
			nmsEntity.releaseUsingItem();
		} else {
			// This code is adapted from releaseActiveItem(), without the call to clearActiveItem() (can't use exactly
			// because of private fields)
			final var activeItem = nmsEntity.getUseItem();
			if (!activeItem.isEmpty()) {
				activeItem.releaseUsing(nmsEntity.level(), nmsEntity, nmsEntity.getUseItemRemainingTicks());
				if (activeItem.useOnRelease()) {
					nmsEntity.updatingUsingItem();
				}
			}
		}
	}

	@Override
	public void stunShield(Player player, int ticks) {
		player.setCooldown(Material.SHIELD, ticks);
		if (player.getActiveItem().getType() == Material.SHIELD) {
			releaseActiveItem(player, true);
		}
	}

	@Override
	public void cancelStrafe(Mob mob) {
		((CraftMob) mob).getHandle().setXxa(0);
		((CraftMob) mob).getHandle().setZza(0);
	}

	@Override
	public void disablePerching(Parrot parrot) {
		((CraftParrot) parrot).getHandle()
			.goalSelector
			.getAvailableGoals()
			.removeIf(w -> w.getGoal() instanceof LandOnOwnersShoulderGoal);
	}

	@Override
	public void setAggressive(Creature entity, DamageAction action, double attackRange) {
		final var mob = ((CraftCreature) entity).getHandle();
		final var agro = CustomMobAgroMeleeAttack.builder(mob)
			.action(action)
			.requireSight(true)
			.attackRange(attackRange)
			.build();
		final var attack = new NearestAttackableTargetGoal<>(mob, net.minecraft.world.entity.player.Player.class,
			true);

		mob.goalSelector.addGoal(0, agro);
		mob.targetSelector.addGoal(2, attack);
	}

	@Override
	public void setFriendly(Creature entity, DamageAction action, Predicate<LivingEntity> predicate,
							double attackRange) {
		final var entityCreature = ((CraftCreature) entity).getHandle();

		setHuntingCompanion(entity, action, attackRange);

		final var goal = new NearestAttackableTargetGoal<>(
			entityCreature,
			net.minecraft.world.entity.LivingEntity.class, 10, false, false,
			entityLiving -> {
				try {
					return predicate.test(entityLiving.getBukkitLivingEntity());
				} catch (Exception e) {
					return predicate.test(null);
				}

			}
		);

		entityCreature.targetSelector.addGoal(2, goal);
	}

	@Override
	public void setHuntingCompanion(Creature entity, DamageAction action, double attackRange) {
		final var entityCreature = ((CraftCreature) entity).getHandle();

		// removing panic mode
		entityCreature.goalSelector
			.getAvailableGoals()
			.stream()
			.filter(task -> task.getGoal() instanceof PanicGoal)
			.findFirst()
			.ifPresent(goal -> entityCreature.goalSelector.removeGoal(goal));

		// Removing others NearestAttackableTargetGoal
		entityCreature.targetSelector
			.getAvailableGoals()
			.stream()
			.filter(task -> task.getGoal() instanceof NearestAttackableTargetGoal)
			.forEach(wrapped -> entityCreature.targetSelector.removeGoal(wrapped));

		final var goal = CustomMobAgroMeleeAttack.builder(entityCreature)
			.action(action)
			.requireSight(true)
			.attackRange(attackRange)
			.rangeChecker((mob, target, attackRangeSqr) -> {
				double x = mob.getX();
				double y = mob.getY() + 1;
				double z = mob.getZ();
				return target.distanceToSqr(x, y, z) <= attackRangeSqr;
			})
			.build();

		entityCreature.goalSelector.addGoal(0, goal);
	}

	@Override
	public void setAttackRange(Creature entity, double attackRange) {
		final var mob = ((CraftCreature) entity).getHandle();

		mob.goalSelector
			.getAvailableGoals()
			.stream()
			.filter(goal -> goal.getGoal() instanceof MeleeAttackGoal)
			.findFirst()
			.ifPresent(goal -> {
				mob.goalSelector.getAvailableGoals().remove(goal);
				mob.goalSelector.addGoal(
					goal.getPriority(),
					CustomMobAgroMeleeAttack.builder(mob)
						.pauseWhenMobIdle(true)
						.attackRange(attackRange)
						.build()
				);
			});
	}

	@Override
	public void runConsoleCommandSilently(String command) {
		// bypasses dispatchServerCommand and ServerCommandEvent
		final var server = MinecraftServer.getServer();
		final var commandSourceStack = server.createCommandSourceStack().withSuppressedOutput();
		final var parsed = server.getCommands().getDispatcher().parse(command, commandSourceStack);
		server.getCommands().performCommand(parsed, command);
	}

	@Override
	public boolean hasCollision(World world, BoundingBox aabb) {
		final var bb = new AABB(
			aabb.getMinX(), aabb.getMinY(), aabb.getMinZ(),
			aabb.getMaxX(), aabb.getMaxY(), aabb.getMaxZ()
		);

		return !((CraftWorld) world).getHandle().noCollision(bb);
	}

	@Override
	public boolean hasCollisionWithBlocks(World world, BoundingBox aabb, boolean loadChunks) {
		return hasCollisionWithBlocks(world, aabb, loadChunks, mat -> mat != Material.SCAFFOLDING);
	}

	@Override
	public boolean hasCollisionWithBlocks(World world, BoundingBox aabb, boolean loadChunks,
										  Predicate<Material> checkedTypes) {
		//boolean loadChunks, boolean collidesWithUnloaded, boolean checkBorder, boolean checkOnly
		// loadChunks, false, false, true
		return CollisionUtil.getCollisionsForBlocksOrWorldBorder(
			((CraftWorld) world).getHandle(),
			null,
			new AABB(aabb.getMinX(), aabb.getMinY(), aabb.getMinZ(), aabb.getMaxX(), aabb.getMaxY(), aabb.getMaxZ()),
			new ArrayList<>(),
			new ArrayList<>(),
			(loadChunks ? CollisionUtil.COLLISION_FLAG_LOAD_CHUNKS : 0) | CollisionUtil.COLLISION_FLAG_CHECK_ONLY,
			(state, pos) -> checkedTypes.test(state.getBukkitMaterial())
		);
	}

	@Override
	public Set<Block> getCollidingBlocks(World world, BoundingBox aabb, boolean loadChunks) {
		List<AABB> collisions = new ArrayList<>();
		CollisionUtil.getCollisionsForBlocksOrWorldBorder(
			((CraftWorld) world).getHandle(),
			null,
			new AABB(aabb.getMinX(), aabb.getMinY(), aabb.getMinZ(), aabb.getMaxX(), aabb.getMaxY(), aabb.getMaxZ()),
			new ArrayList<>(),
			collisions,
			loadChunks ? CollisionUtil.COLLISION_FLAG_LOAD_CHUNKS : 0,
			(state, pos) -> state.getBukkitMaterial() != Material.SCAFFOLDING
		);

		Set<Block> result = new HashSet<>();
		for (final var collision : collisions) {
			// This assumes that block collision centers are within their block.
			Vec3 center = collision.getCenter();
			result.add(world.getBlockAt((int) Math.floor(center.x), (int) Math.floor(center.y),
				(int) Math.floor(center.z)));
		}
		return result;
	}

	static {
		WitherBoss.TARGETING_CONDITIONS.selector(le -> le instanceof Player);
	}

	@Override
	public void mobAIChanges(Mob mob) {
		final var availableGoals = ((CraftMob) mob).getHandle().goalSelector.getAvailableGoals();
		final var availableTargetGoals = ((CraftMob) mob).getHandle().targetSelector.getAvailableGoals();

		if (mob instanceof Fox || mob instanceof AbstractSkeleton) {
			// prevent foxes running from players, wolves, and polar bears, and skeletons running away from wolves
			availableGoals.removeIf(goal -> goal.getGoal() instanceof AvoidEntityGoal<?>);

			if (mob instanceof WitherSkeleton) {
				// prevent wither skeletons from attacking piglins
				availableTargetGoals.removeIf(goal -> goal.getGoal() instanceof NearestAttackableTargetGoal<?> natg &&
					AbstractPiglin.class.isAssignableFrom(natg.targetType));
			}
		} else if (mob instanceof IronGolem) {
			// prevent iron golems defending villages and attacking mobs
			availableTargetGoals.removeIf(goal -> goal.getGoal() instanceof DefendVillageTargetGoal);
			availableTargetGoals.removeIf(goal -> goal.getGoal() instanceof NearestAttackableTargetGoal<?> natg
				&& natg.targetType == net.minecraft.world.entity.Mob.class);
		} else if (mob instanceof Drowned) {
			// prevent drowneds from attacking mobs
			availableTargetGoals.removeIf(goal -> goal.getGoal() instanceof NearestAttackableTargetGoal<?> natg
				&& net.minecraft.world.entity.Mob.class.isAssignableFrom(natg.targetType));
		} else if (mob instanceof org.bukkit.entity.Evoker) {
			// disable vexes and fangs on evokers with the proper tags
			if (mob.getScoreboardTags().contains("boss_evoker_no_vex")) {
				availableGoals.removeIf(goal -> goal.getGoal() instanceof Evoker.EvokerSummonSpellGoal);
			}
			if (mob.getScoreboardTags().contains("boss_evoker_no_fangs")) {
				availableGoals.removeIf(goal -> goal.getGoal() instanceof Evoker.EvokerAttackSpellGoal);
			}
		} else if (mob instanceof Wolf) {
			// prevent wolves from attacking animals and skeletons
			availableTargetGoals.removeIf(goal -> goal.getGoal() instanceof NearestAttackableTargetGoal<?> natg
				&& net.minecraft.world.entity.monster.AbstractSkeleton.class.isAssignableFrom(natg.targetType));
			availableTargetGoals.removeIf(goal -> goal.getGoal() instanceof NonTameRandomTargetGoal);
			// disable panicking and avoiding llamas
			availableGoals.removeIf(goal -> goal.getGoal().getClass().getDeclaringClass() == net.minecraft.world.entity.animal.Wolf.class);
		} else if (mob instanceof Enderman) {
			// remove all special enderman goals (freeze when looked at, attack staring player, take/drop block)
			availableGoals.removeIf(goal -> goal.getGoal().getClass().getDeclaringClass() == EnderMan.class);
			availableTargetGoals.removeIf(goal -> goal.getGoal().getClass().getDeclaringClass() == EnderMan.class);
		} else if (mob instanceof Wither) {
			// make withers only attack players and not other mobs
			availableTargetGoals.removeIf(goal -> goal.getGoal() instanceof NearestAttackableTargetGoal);
			availableTargetGoals.add(new WrappedGoal(2, new NearestAttackableTargetGoal<>(((CraftMob) mob).getHandle(),
				net.minecraft.world.entity.player.Player.class, false, false)));
		} else if (mob instanceof Spider) {
			// allow spiders to target and attack even with something riding them or if it's too bright
			availableGoals.removeIf(goal -> goal.getGoal().getClass().getDeclaringClass() == net.minecraft.world.entity.monster.Spider.class);
			double attackRange = mob instanceof CaveSpider ? 1.5 : 1.8; // lower than vanilla, even lower for cave
			// spiders
			availableGoals.add(new WrappedGoal(4,
				CustomMobAgroMeleeAttack.builder((PathfinderMob) ((CraftMob) mob).getHandle())
					.pauseWhenMobIdle(true)
					.attackRange(attackRange)
					.build()));
			availableTargetGoals.add(new WrappedGoal(2, new NearestAttackableTargetGoal<>(((CraftMob) mob).getHandle(),
				net.minecraft.world.entity.player.Player.class, false, false)));
			// disable leaping if desired
			if (mob.getScoreboardTags().contains("boss_spider_no_leap")) {
				availableGoals.removeIf(goal -> goal.getGoal() instanceof LeapAtTargetGoal);
			}
		} else if (mob instanceof org.bukkit.entity.Bee) {
			// for bees used as aggressive mobs, disable the peaceful behaviours of pollination and using bee hives
			if (mob.getScoreboardTags().contains("boss_targetplayer") || mob.getScoreboardTags().contains(
				"boss_generictarget")) {
				availableGoals.removeIf(goal ->
					goal.getGoal() instanceof Bee.BeeEnterHiveGoal
						|| goal.getGoal() instanceof Bee.BeePollinateGoal
						|| goal.getGoal() instanceof Bee.BeeLocateHiveGoal
						|| goal.getGoal() instanceof Bee.BeeGoToHiveGoal
						|| goal.getGoal() instanceof Bee.BeeGoToKnownFlowerGoal
						|| goal.getGoal() instanceof Bee.BeeGrowCropGoal
				);
			}
		} else if (mob instanceof Creeper) {
			if (mob.getScoreboardTags().contains("boss_creeper_no_swell")) {
				availableGoals.removeIf(goal -> goal.getGoal() instanceof SwellGoal);
			}
		} else if (mob instanceof Piglin bukkitPiglin) {
			bukkitPiglin.setIsAbleToHunt(false);
			bukkitPiglin.setMemory(MemoryKey.ADMIRING_DISABLED, true);
			// For piglins, disable various activities we don't want (e.g. interactions with items), and also allow baby piglins to attack
			net.minecraft.world.entity.monster.piglin.Piglin piglin = ((CraftPiglin) mob).getHandle();
			int minRangedDistance = (int) parseBossTagNumber(mob, "boss_piglin", "minRangedDistance", 5);
			int maxRangedDistance = (int) parseBossTagNumber(mob, "boss_piglin", "maxRangedDistance", 8);
			int minShotDelay = Math.max(1, (int) parseBossTagNumber(mob, "boss_piglin", "minShotDelay", 20));
			int maxShotDelay = Math.max(minShotDelay, (int) parseBossTagNumber(mob, "boss_piglin", "maxShotDelay", 40));
			int attackSpeed = Math.max(1, (int) parseBossTagNumber(mob, "boss_piglin", "meleeAttackSpeed", 20));
			piglin.brain = CustomBrains.makePiglinBrain(piglin, minRangedDistance, maxRangedDistance, minShotDelay, maxShotDelay, attackSpeed);
		} else if (mob instanceof PiglinBrute) {
			int attackSpeed = Math.max(1, (int) parseBossTagNumber(mob, "boss_piglin", "meleeAttackSpeed", 20));
			net.minecraft.world.entity.monster.piglin.PiglinBrute piglinBrute = ((CraftPiglinBrute) mob).getHandle();
			piglinBrute.brain = CustomBrains.makePiglinBruteBrain(piglinBrute, attackSpeed);
		} else if (mob instanceof Hoglin) {
			net.minecraft.world.entity.monster.hoglin.Hoglin hoglin = ((CraftHoglin) mob).getHandle();
			hoglin.brain = CustomBrains.makeHoglinBrain(hoglin);
		}
		// prevent all mobs from attacking iron golems and turtles
		availableTargetGoals.removeIf(goal -> goal.getGoal() instanceof NearestAttackableTargetGoal<?> natg
			&& (natg.targetType == net.minecraft.world.entity.animal.IronGolem.class
			|| natg.targetType == Turtle.class
			|| natg.targetType == AbstractVillager.class));
	}

	@Override
	public void clearPiglinTarget(LivingEntity pigType) {
		net.minecraft.world.entity.Entity entity = ((CraftEntity) pigType).getHandle();
		if (entity instanceof AbstractPiglin piglin) {
			CustomBrains.dropAbstractPiglinAggro(piglin);
		}
	}

	private static double parseBossTagNumber(Entity entity, String bossTagId, String bossTagValue, double defaultValue) {
		if (entity.getScoreboardTags().contains(bossTagId)) {
			Pattern valuePattern = Pattern.compile("[,\\[]\\s*" + bossTagValue.toLowerCase(Locale.ROOT) + "=(\\d+(\\.\\d+)?)");
			for (String tag : entity.getScoreboardTags()) {
				if (tag.startsWith(bossTagId + "[")) {
					Matcher matcher = valuePattern.matcher(tag.toLowerCase(Locale.ROOT));
					if (matcher.find()) {
						return Double.parseDouble(matcher.group(1));
					}
				}
			}
		}
		return defaultValue;
	}

	@Override
	public Object toVanillaChatComponent(net.kyori.adventure.text.Component component) {
		return PaperAdventure.asVanilla(component);
	}

	@Override
	public Object appendEntityName(Entity entity, net.kyori.adventure.text.Component append) {
		net.minecraft.world.entity.Entity nmsEntity = ((CraftEntity) entity).getHandle();
		Component possiblyMutableName = nmsEntity.getDisplayName();
		MutableComponent name = possiblyMutableName instanceof MutableComponent mutableComponent
			? mutableComponent
			: MutableComponent.create(possiblyMutableName.getContents());
		return name.append(PaperAdventure.asVanilla(append));
	}

	@SuppressWarnings("ReferenceEquality")
	@Override
	public boolean isSameItem(@Nullable ItemStack item1, @Nullable ItemStack item2) {
		return item1 == item2 || (item1 instanceof CraftItemStack lhs && item2 instanceof CraftItemStack rhs && lhs.handle == rhs.handle);
	}

	@Override
	public void forceDismountVehicle(Entity entity) {
		((CraftEntity) entity).getHandle().stopRiding(true);
	}

	@Override
	public ItemStack getUsedProjectile(Player player, ItemStack weapon) {
		return CraftItemStack.asCraftMirror(((CraftPlayer) player).getHandle().getProjectile(CraftItemStack.asNMSCopy(weapon)));
	}

	@Override
	public net.kyori.adventure.text.Component getDisplayName(ItemStack item) {
		return PaperAdventure.asAdventure(CraftItemStack.asNMSCopy(item).getHoverName());
	}

	@Override
	public void moveEntity(Entity entity, Vector movement) {
		((CraftEntity) entity).getHandle().move(MoverType.SELF, CraftVector.toNMS(movement));
	}

	@Override
	public void setEntityLocation(Entity entity, Vector target, float yaw, float pitch) {
		((CraftEntity) entity).getHandle().moveTo(target.getX(), target.getY(), target.getZ(), yaw, pitch);
	}

	@Override
	public JsonObject getScoreHolderScoresAsJson(String scoreHolder, org.bukkit.scoreboard.Scoreboard scoreboard) {
		final var nmsScoreboard = ((CraftScoreboard) scoreboard).getHandle();

		final var data = new JsonObject();

		final var scores = nmsScoreboard.playerScores.get(scoreHolder);
		if (scores == null) {
			// No scores for this player
			return data;
		}

		scores.listRawScores().forEach((key, value) -> data.addProperty(key.getName(), value.value()));

		return data;
	}

	@Override
	public void resetScoreHolderScores(String scoreHolder, org.bukkit.scoreboard.Scoreboard scoreboard) {
		Scoreboard nmsScoreboard = ((CraftScoreboard) scoreboard).getHandle();
		nmsScoreboard.resetAllPlayerScores(() -> scoreHolder);
	}

	@Override
	public void disableRangedAttackGoal(LivingEntity entity) {
		((CraftMob) entity).getHandle().goalSelector
			.getAvailableGoals()
			.removeIf(w -> w.getGoal() instanceof RangedAttackGoal);
	}

	@Override
	public void forceSyncEntityPositionData(Entity entity) {
		final var mcEntity = ((CraftEntity) entity).getHandle();
		final var tracker = mcEntity.tracker;

		if (tracker != null) {
			tracker.serverEntity.broadcast.accept(new ClientboundTeleportEntityPacket(mcEntity));
		}
	}

	private static final Map<UUID, Long> mFlushingPlayers = new ConcurrentHashMap<>();
	// Netty's default watermark is 64kb, but that throttles too much for us
	// TODO: increased hard limit to 25MB which should never be reached, but if it is, we should definitely drop packets
	private static final long mMaxQueueBytes = 25 * 1000 * 1024L; // 5 mb;
	private static final long mRetryQueueByes = 25 * 1000 * 1024L; // 256 kb
	private static final long mFlushQueueBytes = 32 * 1024L; // 32 kb;
	private static final long mTimeoutNanos = TimeUnit.MILLISECONDS.toNanos(1);

	/**
	 * @return 0 if the packet was sent, 1 if the packet was dropped and should be requeued, -1 if the packet was dropped
	 */
	@Override
	public <T> int sendParticle(Particle particle, Player player, double x, double y, double z, int count, double offsetX, double offsetY, double offsetZ, double extra, @Nullable T data, boolean force) {
		Channel channel = ((CraftPlayer) player).getHandle().connection.connection.channel;
		if (channel == null || !channel.isActive()) {
			return -1;
		}
		ChannelPipeline pipeline = channel.pipeline();
		ChannelHandlerContext ctx = pipeline.context("packet_handler");
		if (ctx == null) {
			ctx = pipeline.lastContext();
		}
		if (ctx == null) {
			return -1;
		}
		final Channel ctxChannel = ctx.channel();
		if (ctxChannel == null) {
			return -1;
		}

		final int flushedQueueSize = ctxChannel.unsafe().outboundBuffer().size();
		final long unflushedQueueBytes = ctxChannel.unsafe().outboundBuffer().totalPendingWriteBytes();
		if (flushedQueueSize >= 8192 || unflushedQueueBytes >= mMaxQueueBytes) {
			// too many packets in the queue, drop this one
			return -1;
		}
		final UUID uuid = player.getUniqueId();
		final long currentTime = System.nanoTime();
		final long flushTime = mFlushingPlayers.getOrDefault(player.getUniqueId(), 0L);
		final boolean timeout = currentTime - flushTime >= mTimeoutNanos;
		// stop writing once the queue is too big and we are not flushing
		if (!timeout && unflushedQueueBytes >= mRetryQueueByes) {
			return 1;
		}
		// translate particles from legacy format (why bukkit)
		final ClientboundLevelParticlesPacket packet = new ClientboundLevelParticlesPacket(CraftParticle.createParticleParam(particle, data), force, x, y, z, (float) offsetX, (float) offsetY, (float) offsetZ, (float) extra, count);
		if (unflushedQueueBytes >= mFlushQueueBytes && timeout) {
			mFlushingPlayers.put(uuid, currentTime);
			ctxChannel.writeAndFlush(packet, ctx.voidPromise());
		} else {
			if (timeout) {
				mFlushingPlayers.remove(uuid);
			}
			ctxChannel.write(packet, ctx.voidPromise());
		}
		return 0;
	}


	@Override
	public Object replaceWorldNames(Object packet, Consumer<WorldNameReplacementToken> handler) {
		final CommonPlayerSpawnInfo info;

		if (packet instanceof ClientboundLoginPacket loginPacket) {
			info = loginPacket.commonPlayerSpawnInfo();
		} else if (packet instanceof ClientboundRespawnPacket respawnPacket) {
			info = respawnPacket.commonPlayerSpawnInfo();
		} else {
			throw new IllegalStateException();
		}

		final var currentWorldKey = info.dimension();

		final var token =
			new WorldNameReplacementToken(Objects.requireNonNull(MinecraftServer.getServer().getLevel(currentWorldKey)).getWorld());
		handler.accept(token);

		if (token.getKey() == null) {
			return packet;
		}

		final var replacedWorldKey = ResourceKey.create(Registries.DIMENSION,
			CraftNamespacedKey.toMinecraft(token.getKey()));

		final var newInfo = new CommonPlayerSpawnInfo(
			info.dimensionType(),
			replacedWorldKey,
			info.seed(),
			info.gameType(),
			info.previousGameType(),
			info.isDebug(),
			info.isFlat(),
			info.lastDeathLocation(),
			info.portalCooldown()
		);

		if (packet instanceof ClientboundLoginPacket loginPacket) {
			return new ClientboundLoginPacket(
				loginPacket.playerId(),
				loginPacket.hardcore(),
				loginPacket.levels().stream().map(key -> key.equals(currentWorldKey) ? replacedWorldKey : key).collect(Collectors.toSet()),
				loginPacket.maxPlayers(),
				loginPacket.chunkRadius(),
				loginPacket.simulationDistance(),
				loginPacket.reducedDebugInfo(),
				loginPacket.showDeathScreen(),
				loginPacket.doLimitedCrafting(),
				newInfo
			);
		} else {
			ClientboundRespawnPacket respawnPacket = (ClientboundRespawnPacket) packet;
			return new ClientboundRespawnPacket(
				newInfo,
				respawnPacket.dataToKeep()
			);
		}
	}

	@Override
	public void sendOpenSignPacket(Player player, int blockX, int blockY, int blockZ, boolean b) {
		((CraftPlayer) player).getHandle().connection.send(new ClientboundOpenSignEditorPacket(new BlockPos(blockX, blockY, blockZ), b));
	}

	@Override
	public void setHeadRotation(Entity bukkitEntity, float yaw, float pitch) {
		net.minecraft.world.entity.Entity handle = ((CraftEntity) bukkitEntity).getHandle();
		handle.setXRot(pitch);
		handle.setYHeadRot(yaw);
	}

	@Override
	public float getHeadYaw(Entity bukkitEntity) {
		net.minecraft.world.entity.Entity handle = ((CraftEntity) bukkitEntity).getHandle();
		return handle.getYHeadRot();
	}

	@Override
	public Entity spawnWorldlessEntity(EntityType type, World world) {
		@Nullable
		net.minecraft.world.entity.Entity entity = CraftEntityType.bukkitToMinecraft(type).create(((CraftWorld) world).getHandle());
		if (entity == null) {
			throw new IllegalArgumentException("Failed to create entity of type: " + type.name());
		}
		return entity.getBukkitEntity();
	}

	@Override
	public Entity spawnWorldlessEntity(Class<? extends Entity> clazz, World world) {
		return spawnWorldlessEntity(CraftEntityTypes.getEntityTypeData(clazz).entityType(), world);
	}

	@Override
	public void spawnPlayerNametag(Player clientPlayer, Player targetPlayer, Set<Map.Entry<Entity, Entity>> entities) {
		net.minecraft.world.entity.Entity mcTargetPlayer = ((CraftEntity) targetPlayer).getHandle();
		net.minecraft.server.level.ServerPlayer mcClientPlayer = ((CraftPlayer) clientPlayer).getHandle();

		// Some of these fields probably have to be zeroed
		List<Packet<ClientGamePacketListener>> list = new ArrayList<>();
		org.bukkit.Location targetLocation = targetPlayer.getLocation();

		// add text displays
		for (Map.Entry<Entity, Entity> e : entities) {
			Entity entity = e.getKey();
			net.minecraft.world.entity.Entity mcEntity = ((CraftEntity) entity).getHandle();
			list.add(new ClientboundAddEntityPacket(
				mcEntity.getId(),
				mcEntity.getUUID(),
				targetLocation.getX(),
				targetLocation.getY(),
				targetLocation.getZ(),
				mcEntity.getXRot(),
				mcEntity.getYRot(),
				mcEntity.getType(),
				0,
				mcEntity.getDeltaMovement(),
				mcEntity.getYHeadRot()
			));
			Packet<ClientGamePacketListener> packet = getEntityDataPacket(mcEntity);
			if (packet != null) {
				list.add(packet);
			}

			Entity entity2 = e.getValue();
			net.minecraft.world.entity.Entity mcEntity2 = ((CraftEntity) entity2).getHandle();
			list.add(new ClientboundAddEntityPacket(
				mcEntity2.getId(),
				mcEntity2.getUUID(),
				targetLocation.getX(),
				targetLocation.getY(),
				targetLocation.getZ(),
				mcEntity2.getXRot(),
				mcEntity2.getYRot(),
				mcEntity2.getType(),
				0,
				mcEntity2.getDeltaMovement(),
				mcEntity2.getYHeadRot()
			));
			packet = getEntityDataPacket(mcEntity2);
			if (packet != null) {
				list.add(packet);
			}
		}

		List<Entity> meow = new ArrayList<>();
		for (Map.Entry<Entity, Entity> e : entities) {
			Entity entity = e.getKey();
			meow.add(entity);
		}
		list.add(getEntityPassengersPacket(mcTargetPlayer, meow.toArray(new Entity[0])));
		for (Map.Entry<Entity, Entity> e : entities) {
			Entity entity = e.getKey();
			Entity entity2 = e.getValue();
			net.minecraft.world.entity.Entity mcEntity = ((CraftEntity) entity).getHandle();
			list.add(getEntityPassengersPacket(mcEntity, entity2));
		}
		mcClientPlayer.connection.send(new ClientboundBundlePacket(list));
	}

	@Override
	public void removePlayerNametag(Player clientPlayer, Player targetPlayer, Entity... targetEntities) {
		IntList targetIds = new IntArrayList(targetEntities.length);
		for (Entity targetEntity : targetEntities) {
			targetIds.add(targetEntity.getEntityId());
		}

		net.minecraft.server.level.ServerPlayer mcClientPlayer = ((CraftPlayer) clientPlayer).getHandle();
		List<Packet<ClientGamePacketListener>> list = new ArrayList<>();
		list.add(new ClientboundRemoveEntitiesPacket(targetIds));
		mcClientPlayer.connection.send(new ClientboundBundlePacket(list));
	}

	@Override
	public void updatePlayerNametag(Player clientPlayer, Entity... entities) {
		List<Packet<ClientGamePacketListener>> list = new ArrayList<>();
		net.minecraft.server.level.ServerPlayer mcClientPlayer = ((CraftPlayer) clientPlayer).getHandle();
		for (Entity targetEntity : entities) {
			net.minecraft.world.entity.Entity mcTargetEntity = ((CraftEntity) targetEntity).getHandle();

			Packet<ClientGamePacketListener> packet = getEntityDataPacket(mcTargetEntity);
			if (packet != null) {
				list.add(packet);
			}
		}
		if (!list.isEmpty()) {
			// no need to bundle if there's only one packet
			if (list.size() == 1) {
				mcClientPlayer.connection.send(list.get(0));
				return;
			}
			mcClientPlayer.connection.send(new ClientboundBundlePacket(list));
		}
	}

	private @Nullable ClientboundSetEntityDataPacket getEntityDataPacket(net.minecraft.world.entity.Entity entity) {
		SynchedEntityData synchedEntityData = entity.getEntityData();
		// usb: accesswidener ftw
		List<SynchedEntityData.DataValue<?>> list = synchedEntityData.packAll();
		if (list != null) {
			return new ClientboundSetEntityDataPacket(entity.getId(), list);
		}
		return null;
	}

	private ClientboundSetPassengersPacket getEntityPassengersPacket(net.minecraft.world.entity.Entity vehicle, Entity... passengers) {
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		List<net.minecraft.world.entity.Entity> originalPassengers = vehicle.getPassengers();
		IntList passengerIds = new IntArrayList();
		for (net.minecraft.world.entity.Entity p : originalPassengers) {
			passengerIds.add(p.getId());
		}
		for (Entity p : passengers) {
			passengerIds.add(p.getEntityId());
		}
		buf.writeVarInt(vehicle.getId());
		buf.writeVarIntArray(passengerIds.toIntArray());

		return new ClientboundSetPassengersPacket(buf);
	}

	@Override
	public double getJumpVelocity(LivingEntity entity) {
		net.minecraft.world.entity.LivingEntity e = ((CraftLivingEntity) entity).getHandle();
		return e.getJumpPower();
	}

	@Override
	public void setNotOnGround(Entity entity) {
		((CraftEntity) entity).getHandle().setOnGround(false);
	}

	@Override
	public void setSelectionHint(InventoryView view, int index) {
		AbstractContainerMenu containerMenu = ((CraftInventoryView) view).getHandle();
		if (containerMenu instanceof MerchantMenu merchantMenu) {
			merchantMenu.setSelectionHint(index);
		}
	}

	@Override
	public CompletableFuture<Void> reloadAsync(ServerResourcesReloadedEvent.Cause cause, Executor async,
											   boolean rescan) {
		final var server = MinecraftServer.getServer();
		final var packs = server.getPackRepository();
		final var selectedPacks = packs.getSelectedIds();

		final var dataPacks = rescan ?
			ReloadCommand.discoverNewPacks(packs, server.getWorldData(), selectedPacks) :
			selectedPacks;

		return CompletableFuture
			.supplyAsync(() -> server.reloadResources(dataPacks, cause), async)
			.thenCompose(s -> s);
	}

	private boolean isNonZero(NumberProvider np) {
		if (np instanceof ConstantValue(float value)) {
			return value > 0.001;
		} else if (np instanceof UniformGenerator(NumberProvider min, NumberProvider max)) {
			return isNonZero(min) || isNonZero(max);
		} else if (np instanceof BinomialDistributionGenerator(NumberProvider n, NumberProvider p)) {
			// if n == 0, then no rolls => 0
			// if p == 0, then P(X != 0) = 0
			return isNonZero(n) && isNonZero(p);
		} else if (np instanceof ScoreboardValue(ScoreboardNameProvider target, String score, float scale)) {
			return scale > 0.001;
		}

		// unknown, bail and assume it's true
		return true;
	}

	@Override
	public boolean hasBonusRolls(LootTable table) {
		return ((CraftLootTable) table).getHandle().pools
			.stream()
			.anyMatch(pool -> isNonZero(pool.bonusRolls));
	}

	@Override
	public Stream<NamespacedKey> lootTableChildren(LootTable table) {
		return ((CraftLootTable) table).getHandle().pools
			.stream()
			.flatMap(pool -> pool.entries.stream())
			.map(entry -> entry instanceof LootTableReference ref ? ref : null)
			.filter(Objects::nonNull)
			.map(entry -> CraftNamespacedKey.fromMinecraft(entry.name));
	}

	@Override
	public Stream<NamespacedKey> allLootTables() {
		return MinecraftServer.getServer().getLootData()
			.getKeys(LootDataType.TABLE)
			.stream()
			.map(CraftNamespacedKey::fromMinecraft);
	}

	@Override
	public Optional<ItemStack> materializeItemLikeLootTable(LootTable table) {
		final var pools = ((CraftLootTable) table).getHandle().pools;

		if (pools.size() != 1) {
			return Optional.empty();
		}

		final var pool = pools.getFirst();

		if (!(pool.rolls instanceof ConstantValue(float value)) || value != 1) {
			return Optional.empty();
		}

		if (pool.entries.size() != 1 || !(pool.entries.getFirst() instanceof LootItem lootItem)) {
			return Optional.empty();
		}

		if (lootItem.functions.size() != 1 ||
			!(lootItem.functions.getFirst() instanceof SetNbtFunction nbtFunction)) {
			return Optional.empty();
		}

		final var item = lootItem.item.value();

		return Optional.of(nbtFunction.run(item.getDefaultInstance(), null).asBukkitCopy());
	}

	@Override
	public void setVisibleByDefaultRaw(Entity entity, boolean to) {
		((CraftEntity) entity).getHandle().visibleByDefault = to;
	}
}
