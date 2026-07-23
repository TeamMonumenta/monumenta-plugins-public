package com.playmonumenta.plugins.adapters;

import com.google.gson.JsonObject;
import io.papermc.paper.event.server.ServerResourcesReloadedEvent;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.LootTable;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("checkstyle:TypeName")
public class VersionAdapter_unsupported implements VersionAdapter {
	public VersionAdapter_unsupported() {

	}

	@Override
	public void removeAllMetadata(Plugin plugin) {

	}

	@Override
	public void customDamageEntity(@Nullable LivingEntity damager, @Nullable Entity directSource, LivingEntity damagee, double amount, boolean blockable, @Nullable String killedUsingMsg, boolean causeKnockback, boolean bypassIFrames) {
		damagee.damage(amount, damager);
	}

	// Can't get around this
	@SuppressWarnings("unchecked")
	@Override
	public <T extends Entity> T duplicateEntity(T entity) {
		return (T) entity.getWorld().spawnEntity(entity.getLocation(), entity.getType());
	}

	@Override
	public Vector getActualDirection(Entity entity) {
		return entity.getLocation().getDirection();
	}

	@Override
	public int getAttackCooldown(LivingEntity entity) {
		return 0;
	}

	@Override
	public void setAttackCooldown(LivingEntity entity, int newCooldown) {

	}

	@Override
	public void releaseActiveItem(LivingEntity entity, boolean clearActiveItem) {

	}

	@Override
	public void stunShield(Player player, int ticks) {

	}

	@Override
	public void cancelStrafe(Mob mob) {

	}

	@Override
	public void disablePerching(Parrot parrot) {

	}

	@Override
	public void setAggressive(Creature entity, DamageAction action, double attackRange) {

	}

	@Override
	public void setFriendly(Creature entity, DamageAction action, Predicate<LivingEntity> predicate, double attackRange) {

	}

	@Override
	public void setHuntingCompanion(Creature entity, DamageAction action, double attackRange) {

	}

	@Override
	public void setAttackRange(Creature entity, double attackRange) {

	}

	@Override
	public void runConsoleCommandSilently(String command) {
		Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
	}

	@Override
	public boolean hasCollision(World world, BoundingBox aabb) {
		return false;
	}

	@Override
	public boolean hasCollisionWithBlocks(World world, BoundingBox aabb, boolean loadChunks) {
		return false;
	}

	@Override
	public boolean hasCollisionWithBlocks(World world, BoundingBox aabb, boolean loadChunks, Predicate<Material> checkedTypes) {
		return false;
	}

	@Override
	public Set<Block> getCollidingBlocks(World world, BoundingBox aabb, boolean loadChunks) {
		return new HashSet<>();
	}

	@Override
	public void mobAIChanges(Mob entity) {
	}

	@Override
	public void clearPiglinTarget(LivingEntity piglin) {
	}

	@Override
	public Object toVanillaChatComponent(Component component) {
		throw new UnsupportedOperationException();
	}

	@Override
	public Object appendEntityName(Entity entity, Component append) {
		throw new UnsupportedOperationException();
	}

	@Override
	@SuppressWarnings("ReferenceEquality")
	public boolean isSameItem(@Nullable ItemStack item1, @Nullable ItemStack item2) {
		return item1 == item2;
	}

	@Override
	public void forceDismountVehicle(Entity entity) {
		entity.leaveVehicle();
	}

	@Override
	public ItemStack getUsedProjectile(Player player, ItemStack weapon) {
		return new ItemStack(Material.AIR);
	}

	@Override
	public Component getDisplayName(ItemStack item) {
		return item.displayName();
	}

	@Override
	public void moveEntity(Entity entity, Vector movement) {
		entity.teleport(entity.getLocation().add(movement));
	}

	@Override
	public void setEntityLocation(Entity entity, Vector target, float yaw, float pitch) {
		entity.teleport(new Location(entity.getWorld(), target.getX(), target.getY(), target.getZ(), yaw, pitch));
	}

	@Override
	public JsonObject getScoreHolderScoresAsJson(String scoreHolder, Scoreboard scoreboard) {
		return new JsonObject();
	}

	@Override
	public void resetScoreHolderScores(String scoreHolder, Scoreboard scoreboard) {
	}

	@Override
	public void disableRangedAttackGoal(LivingEntity entity) {
	}

	@Override
	public void forceSyncEntityPositionData(Entity entity) {
	}

	@Override
	public <T> int sendParticle(Particle particle, Player reciever, double x, double y, double z, int count, double offsetX, double offsetY, double offsetZ, double extra, @Nullable T data, boolean force) {
		reciever.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, extra, data);
		return 0;
	}

	@Override
	public Object replaceWorldNames(Object packet, Consumer<WorldNameReplacementToken> handler) {
		return packet;
	}

	@Override
	public void sendOpenSignPacket(Player player, int blockX, int blockY, int blockZ, boolean b) {

	}

	@Override
	public void setHeadRotation(Entity bukkitEntity, float yaw, float pitch) {

	}

	@Override
	public float getHeadYaw(Entity bukkitEntity) {
		return 0;
	}

	@Override
	@SuppressWarnings("NullAway")
	// Can't do this without an adapter - NPE in caller is preferable to spawning an entity somewhere they didn't expect
	public Entity spawnWorldlessEntity(EntityType type, World world) {
		return null;
	}

	@Override
	@SuppressWarnings("NullAway")
	// Can't do this without an adapter - NPE in caller is preferable to spawning an entity somewhere they didn't expect
	public Entity spawnWorldlessEntity(Class<? extends Entity> clazz, World world) {
		return null;
	}

	@Override
	public void spawnPlayerNametag(Player clientPlayer, Player targetPlayer, Set<Map.Entry<Entity, Entity>> entities) {

	}

	@Override
	public void removePlayerNametag(Player clientPlayer, Player targetPlayer, Entity... entities) {

	}

	@Override
	public void updatePlayerNametag(Player clientPlayer, Entity... entities) {
	}

	@Override
	public double getJumpVelocity(LivingEntity entity) {
		return 0.0d;
	}

	@Override
	public void setNotOnGround(Entity entity) {
	}

	@Override
	public void setSelectionHint(InventoryView view, int index) {
	}

	@Override
	public CompletableFuture<Void> reloadAsync(ServerResourcesReloadedEvent.Cause cause, Executor async, boolean rescan) {
		return CompletableFuture.runAsync(() -> Bukkit.getServer().reloadData(), Runnable::run);
	}

	@Override
	public boolean hasBonusRolls(LootTable table) {
		return false;
	}

	@Override
	public Stream<NamespacedKey> lootTableChildren(LootTable table) {
		return Stream.empty();
	}

	@Override
	public Stream<NamespacedKey> allLootTables() {
		return Stream.empty();
	}

	@Override
	public Optional<ItemStack> materializeItemLikeLootTable(LootTable table) {
		return Optional.empty();
	}

	@Override
	public void setVisibleByDefaultRaw(Entity entity, boolean to) {

	}
}
