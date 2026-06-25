package com.playmonumenta.plugins.discoveries;

import com.bergerkiller.bukkit.common.events.EntityRemoveEvent;
import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.playmonumenta.common.LocUtil;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import com.playmonumenta.plugins.utils.AdvancementUtils;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.plugins.utils.MetadataUtils;
import com.playmonumenta.plugins.utils.NmsUtils;
import com.playmonumenta.redissync.BukkitConfigAPI;
import com.playmonumenta.redissync.MonumentaRedisSyncAPI;
import com.playmonumenta.redissync.RedisAPI;
import com.playmonumenta.redissync.event.PlayerSaveEvent;
import de.tr7zw.nbtapi.NBT;
import de.tr7zw.nbtapi.iface.ReadableNBT;
import dev.jorel.commandapi.wrappers.FunctionWrapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Marker;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.util.RayTraceResult;
import org.jetbrains.annotations.Nullable;

public class DiscoveryManager implements Listener {
	private static final String DISCOVERY_IDENTIFIER_TAG = "ItemDiscovery";
	private static final String REDIS_PLAYER_KEY = "Discoveries";
	private static final String REDIS_STORAGE_ALL_KEY = BukkitConfigAPI.getServerDomain() + ":discoveries:listall";
	private static final String REDIS_STORAGE_DEVSHARD_KEY = BukkitConfigAPI.getServerDomain() + ":discoveries:listdevshard"; // separated storage for dev shards
	private static final String REDIS_ID_ALL_KEY = BukkitConfigAPI.getServerDomain() + ":discoveries:idall";
	private static final String REDIS_ID_DEVSHARD_KEY = BukkitConfigAPI.getServerDomain() + ":discoveries:iddevshard"; // separated storage for dev shards
	private static final int DISPLAY_RANGE = 30;

	private static final String VIEW_PERMISSION = "monumenta.discovery.view";
	private static final String COLLECT_PERMISSION = "monumenta.discovery.collect";

	// Data that is currently loaded
	private static final ArrayList<ItemDiscovery> mActiveDiscoveries = new ArrayList<>();
	private static final Map<UUID, List<Integer>> mPlayerDiscoveryData = new HashMap<>();

	// fix for "already collected" message after collecting discovery
	private static final String INTERACT_METAKEY = "DiscoveryManagerInteract";

	public static void update() {
		ArrayList<ItemDiscovery> invalidatedDiscoveries = new ArrayList<>();
		for (ItemDiscovery discovery : mActiveDiscoveries) {
			// ensure the discovery is valid before proceeding
			if (discovery.getMarker() != null && discovery.getMarker().isValid()) {
				// process what to show each nearby player
				Collection<Player> nearbyPlayers = discovery.getMarker().getLocation().getNearbyPlayers(DISPLAY_RANGE);
				nearbyPlayers.removeIf(player -> !player.hasPermission(VIEW_PERMISSION));
				List<Player> collectedPlayers = nearbyPlayers.stream().filter(nearbyPlayer -> getCollectedDiscoveries(nearbyPlayer).contains(discovery.mId)).toList();

				discovery.runEffect(collectedPlayers, true);

				nearbyPlayers.removeAll(collectedPlayers);
				discovery.runEffect(nearbyPlayers.stream().toList(), false);
			} else {
				invalidatedDiscoveries.add(discovery);
			}
		}
		mActiveDiscoveries.removeAll(invalidatedDiscoveries);
	}

	private static String getRedisStorageKey() {
		return ServerProperties.getShardName().contains("dev") ? REDIS_STORAGE_DEVSHARD_KEY : REDIS_STORAGE_ALL_KEY;
	}

	private static String getRedisIdKey() {
		return ServerProperties.getShardName().contains("dev") ? REDIS_ID_DEVSHARD_KEY : REDIS_ID_ALL_KEY;
	}

	// -- Loading and unloading player data --

	@EventHandler(ignoreCancelled = true)
	public void playerJoinEvent(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		JsonObject discoveryData = MonumentaRedisSyncAPI.getPlayerPluginData(player.getUniqueId(), REDIS_PLAYER_KEY);
		if (discoveryData != null) {
			List<Integer> collectedIds = new ArrayList<>();
			for (JsonElement id : discoveryData.getAsJsonArray("collectedIds")) {
				collectedIds.add(id.getAsInt());
			}
			mPlayerDiscoveryData.put(player.getUniqueId(), collectedIds);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void playerSaveEvent(PlayerSaveEvent event) {
		Player player = event.getPlayer();
		List<Integer> collectedIds = getCollectedDiscoveries(player);
		if (collectedIds != null) {
			JsonObject json = new JsonObject();
			JsonArray idsArray = new JsonArray();
			for (int i : collectedIds) {
				idsArray.add(i);
			}
			json.add("collectedIds", idsArray);
			event.setPluginData(REDIS_PLAYER_KEY, json);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void playerQuitEvent(PlayerQuitEvent event) {
		Player player = event.getPlayer();
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
			if (!player.isOnline()) {
				mPlayerDiscoveryData.remove(player.getUniqueId());
			}
		}, 100);
	}

	// -- Loading and unloading discoveries --

	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void entityAddToWorld(EntityAddToWorldEvent event) {
		if (event.getEntity() instanceof Marker marker && marker.getScoreboardTags().contains(DISCOVERY_IDENTIFIER_TAG)) {
			tryReadDiscovery(marker);
		}
	}

	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void entityRemoveFromWorld(EntityRemoveFromWorldEvent event) {
		if (event.getEntity() instanceof Marker marker && marker.getScoreboardTags().contains(DISCOVERY_IDENTIFIER_TAG)) {
			mActiveDiscoveries.removeIf(itemDiscovery -> itemDiscovery.mMarkerUUID.equals(marker.getUniqueId()));
		}
	}

	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void entityRemoveEvent(EntityRemoveEvent event) {
		if (event.getEntity() instanceof Marker marker && marker.isDead() && marker.getScoreboardTags().contains(DISCOVERY_IDENTIFIER_TAG)) {
			String uuid = marker.getUniqueId().toString();
			try (RedisAPI.BorrowedCommands<String, String> conn = RedisAPI.borrow()) {
				conn.hget(getRedisStorageKey(), uuid).toCompletableFuture().whenComplete((discoveryString, ex) -> {
					if (ex != null) {
						MMLog.severe("[Discoveries] Failed to get discovery data for deletion", ex);
						return;
					}
					if (discoveryString == null || discoveryString.isEmpty()) {
						return;
					}
					Bukkit.getScheduler().runTaskAsynchronously(Plugin.getInstance(), () -> {
						JsonObject discovery = new Gson().fromJson(discoveryString, JsonObject.class);
						discovery.addProperty("deleted", Instant.now().getEpochSecond());
						String data = discovery.toString();

						try (RedisAPI.BorrowedCommands<String, String> conn2 = RedisAPI.borrow()) {
							conn2.hset(getRedisStorageKey(), uuid, data).exceptionally(hsetEx -> {
								MMLog.severe("[Discoveries] Failed to store discovery deletion", hsetEx);
								return null;
							});
						}
					});
				});
			}
		}
	}

	// Helper class for NBT parsing
	private static class DiscoveryNBTData {
		final @Nullable Integer mId;
		final @Nullable String mTier;
		final @Nullable String mLoot;
		final @Nullable String mFunction;

		DiscoveryNBTData(@Nullable Integer id, @Nullable String tier, @Nullable String loot, @Nullable String function) {
			mId = id;
			mTier = tier;
			mLoot = loot;
			mFunction = function;
		}
	}

	// Attempt to read discovery data off the marker entity and load it if valid
	private static void tryReadDiscovery(Marker marker) {
		try {
			DiscoveryNBTData nbtData = NBT.getPersistentData(marker, nbt -> {
				ReadableNBT container = nbt.getCompound("discovery");
				if (container == null) {
					return null;
				}
				return new DiscoveryNBTData(container.getInteger("id"), container.getString("tier"), container.getString("loot"), container.getString("function"));
			});
			if (nbtData == null) {
				MMLog.warning(String.format("[Discovery] Missing compound key 'discovery' when parsing Discovery at Location: [%s, %s, %s] in World: %s", marker.getLocation().getX(), marker.getLocation().getY(), marker.getLocation().getZ(), marker.getWorld().getName()));
				return;
			}

			if (nbtData.mId == null) {
				MMLog.warning(String.format("[Discovery] Missing 'id' when parsing Discovery at Location: [%s, %s, %s] in World: %s", marker.getLocation().getX(), marker.getLocation().getY(), marker.getLocation().getZ(), marker.getWorld().getName()));
				return;
			}
			int id = nbtData.mId;

			if (nbtData.mTier == null) {
				MMLog.warning(String.format("[Discovery] Missing 'tier' when parsing Discovery at Location: [%s, %s, %s] in World: %s", marker.getLocation().getX(), marker.getLocation().getY(), marker.getLocation().getZ(), marker.getWorld().getName()));
				return;
			}
			ItemDiscovery.ItemDiscoveryTier tier = ItemDiscovery.ItemDiscoveryTier.valueOf(nbtData.mTier);

			String lootString = nbtData.mLoot;
			NamespacedKey lootKey = null;
			if (lootString != null && lootString.contains(":")) {
				String[] split = lootString.split(":", 2);
				lootKey = new NamespacedKey(split[0], split[1]);
			}
			if (lootKey == null) {
				MMLog.warning(String.format("[Discovery] Read invalid loot path when parsing Discovery at Location: [%s, %s, %s] in World: %s", marker.getLocation().getX(), marker.getLocation().getY(), marker.getLocation().getZ(), marker.getWorld().getName()));
				return;
			}

			String functionString = nbtData.mFunction;
			NamespacedKey functionKey = null;
			if (functionString != null && functionString.contains(":")) {
				String[] split = functionString.split(":", 2);
				functionKey = new NamespacedKey(split[0], split[1]);
			}
			if (functionKey != null && !FunctionWrapper.getFunctions().contains(functionKey)) {
				MMLog.warning(String.format("[Discovery] Read invalid function path when parsing Discovery at Location: [%s, %s, %s] in World: %s", marker.getLocation().getX(), marker.getLocation().getY(), marker.getLocation().getZ(), marker.getWorld().getName()));
				functionKey = null;
			}

			ItemDiscovery discovery = new ItemDiscovery(marker, id, tier, lootKey, functionKey);

			// add to the json list if it is somehow missing or update it if present
			try (RedisAPI.BorrowedCommands<String, String> conn = RedisAPI.borrow()) {
				String uuid = marker.getUniqueId().toString();
				conn.hset(getRedisStorageKey(), uuid, discovery.toJson().toString()).exceptionally(ex -> {
					MMLog.severe("[Discoveries] Failed to store discovery", ex);
					return null;
				});
			}

			mActiveDiscoveries.add(discovery);
		} catch (Exception e) {
			MMLog.severe(String.format("[Discoveries] Failed to read Discovery at Location: [%s, %s, %s] in World: %s", marker.getLocation().getX(), marker.getLocation().getY(), marker.getLocation().getZ(), marker.getWorld().getName()), e);
		}
	}

	// -- Interaction events --

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
	public void playerAnimationEvent(PlayerAnimationEvent event) {
		if (event.getAnimationType() == PlayerAnimationType.ARM_SWING) {
			Player player = event.getPlayer();

			RayTraceResult result = player.getWorld().rayTraceEntities(player.getEyeLocation(), player.getLocation().getDirection(), 3, 0.5, entity -> entity instanceof Marker && entity.getScoreboardTags().contains(DISCOVERY_IDENTIFIER_TAG));
			if (result != null && result.getHitEntity() instanceof Marker marker
				&& MetadataUtils.checkOnceInRecentTicks(Plugin.getInstance(), player, INTERACT_METAKEY, 5)) {
				if (!player.hasPermission(COLLECT_PERMISSION)) {
					player.sendActionBar(Component.text("You cannot currently collect this", NamedTextColor.RED));
					return;
				}

				Optional<ItemDiscovery> discoveryOptional = mActiveDiscoveries.stream().filter(discovery -> discovery.mMarkerUUID.equals(marker.getUniqueId())).findFirst();
				if (discoveryOptional.isPresent()) {
					ItemDiscovery targetedDiscovery = discoveryOptional.get();

					// check if not collected previously
					List<Integer> collectedIds = getCollectedDiscoveries(player);
					if (!collectedIds.contains(targetedDiscovery.mId)) {
						if (targetedDiscovery.giveLootToPlayer(player)) {
							// successfully given
							MMLog.info(String.format("[Discoveries] %s collected discovery with id %s", player.getName(), targetedDiscovery.mId));

							collectedIds.add(targetedDiscovery.mId);
							mPlayerDiscoveryData.replace(player.getUniqueId(), collectedIds);

							if (targetedDiscovery.mOptionalFunctionPath != null) {
								String command = String.format("execute in %s as %s at %s run function %s",
									targetedDiscovery.mWorldName,
									player.getUniqueId(),
									marker.getUniqueId(),
									targetedDiscovery.mOptionalFunctionPath);

								NmsUtils.getVersionAdapter().runConsoleCommandSilently(command);
							}

							// handle information advancement
							AdvancementUtils.grantAdvancement(player, "monumenta:handbook/money/discoveries");
						}
					} else {
						player.sendActionBar(Component.text("You have already collected this", TextColor.color(117, 117, 117)));
					}
				} else {
					MMLog.warning(String.format("[Discoveries] Player interacted with Discovery that was not loaded at Location: [%s, %s, %s] in World: %s", marker.getLocation().getX(), marker.getLocation().getY(), marker.getLocation().getZ(), marker.getWorld().getName()));
				}
			}
		}
	}

	private static List<Integer> getCollectedDiscoveries(Player player) {
		return mPlayerDiscoveryData.computeIfAbsent(player.getUniqueId(), uuid -> new ArrayList<>());
	}

	// returns the newly created discovery
	public static CompletableFuture<ItemDiscovery> createDiscovery(Location location, NamespacedKey lootPath, ItemDiscovery.ItemDiscoveryTier tier, @Nullable NamespacedKey optionalFunction) {
		CompletableFuture<ItemDiscovery> result = new CompletableFuture<>();
		try (RedisAPI.BorrowedCommands<String, String> conn = RedisAPI.borrow()) {
			conn.incr(getRedisIdKey()).toCompletableFuture().whenComplete((idLong, ex) -> {
				if (ex != null) {
					MMLog.severe("[Discoveries] Failed to get new id for discovery creation", ex);
					result.completeExceptionally(ex);
					return;
				}
				Bukkit.getScheduler().runTask(Plugin.getInstance(), () -> {
					try {
						Marker marker = location.getWorld().spawn(location, Marker.class);
						marker.addScoreboardTag(DISCOVERY_IDENTIFIER_TAG);
						marker.addScoreboardTag("RespawnPersistent"); // prevent the marker from being removed by respawning structures

						ItemDiscovery discovery = new ItemDiscovery(marker, Math.toIntExact(idLong), tier, lootPath, optionalFunction);
						mActiveDiscoveries.add(discovery);
						discovery.writeDataOnMarker();

						try (RedisAPI.BorrowedCommands<String, String> conn2 = RedisAPI.borrow()) {
							String uuid = marker.getUniqueId().toString();
							conn2.hset(getRedisStorageKey(), uuid, discovery.toJson().toString()).exceptionally(hsetEx -> {
								MMLog.severe("[Discoveries] Failed to store new discovery", hsetEx);
								return null;
							});
						}

						result.complete(discovery);
					} catch (Exception e) {
						MMLog.severe(String.format("[Discoveries] Failed to create discovery with data [Location: %s, %s, %s, Loot table: %s, Tier: %s, Optional function: %s]",
							location.getX(),
							location.getY(),
							location.getZ(),
							lootPath.getNamespace() + ":" + lootPath.getKey(),
							tier.name(),
							optionalFunction == null ? "-" : (optionalFunction.getNamespace() + ":" + optionalFunction.getKey())), e);
						result.completeExceptionally(e);
					}
				});
			});
		}

		return result;
	}

	// returns whether the provided discovery was deleted
	public static boolean removeDiscovery(ItemDiscovery discovery) {
		boolean wasPresent = mActiveDiscoveries.remove(discovery);
		Marker marker = discovery.getMarker();
		if (marker != null) {
			marker.remove();
		}
		return wasPresent;
	}

	// returns the amount of discoveries deleted
	public static int removeDiscovery(int id) {
		List<ItemDiscovery> toRemove = new ArrayList<>();
		for (ItemDiscovery discovery : mActiveDiscoveries) {
			if (discovery.mId == id) {
				toRemove.add(discovery);
			}
		}
		int total = 0;
		for (ItemDiscovery discovery : toRemove) {
			if (removeDiscovery(discovery)) {
				total++;
			}
		}
		return total;
	}

	// Future completes with true if the entry was actually deleted from the hashmap, false if nothing was deleted
	public static CompletableFuture<Boolean> removeDeleted(String uuid) {
		CompletableFuture<Boolean> returnFuture;
		try (RedisAPI.BorrowedCommands<String, String> conn = RedisAPI.borrow()) {
			returnFuture = conn.hdel(getRedisStorageKey(), uuid).toCompletableFuture().thenApply(n -> n == 1);
		}
		return returnFuture;
	}

	// returns whether the provided player's data was updated
	public static boolean setPlayerCollected(Player player, int id, boolean setCollected) {
		if (mPlayerDiscoveryData.containsKey(player.getUniqueId())) {
			// player is currently loaded
			List<Integer> collected = getCollectedDiscoveries(player);

			boolean updated = false;
			if (setCollected) {
				if (!collected.contains(id)) {
					collected.add(id);
					updated = true;
				}
			} else {
				updated = collected.removeIf(i -> i == id);
			}

			mPlayerDiscoveryData.replace(player.getUniqueId(), collected);
			return updated;
		} else {
			// player is not currently loaded - either offline or error
			return false;
		}
	}

	// returns the list of all ids that the provided player has collected
	public static @Nullable List<Integer> getPlayerCollected(Player player) {
		if (mPlayerDiscoveryData.containsKey(player.getUniqueId())) {
			return getCollectedDiscoveries(player);
		} else {
			// player is not currently loaded - either offline or error
			return null;
		}
	}

	// returns the discovery nearest to the provided location
	public static @Nullable ItemDiscovery getNearestToLocation(Location location) {
		List<ItemDiscovery> validDiscoveries = new ArrayList<>();
		for (ItemDiscovery discovery : mActiveDiscoveries) {
			if (discovery.mWorldName.equals(location.getWorld().getKey().asString())) {
				validDiscoveries.add(discovery);
			}
		}
		if (!validDiscoveries.isEmpty()) {
			validDiscoveries.sort(Comparator.comparingDouble(o -> LocUtil.safeDistanceSquared(o.mLocation, location).orElse(Double.MAX_VALUE)));
			return validDiscoveries.get(0);
		}

		return null;
	}

	public static List<ItemDiscovery> getDiscoveriesInRange(Location location, double range) {
		return mActiveDiscoveries.stream().filter(discovery -> LocUtil.withinRange(discovery.mLocation, location, range)).toList();
	}

	// returns a list of all loaded discoveries with the provided id
	public static List<ItemDiscovery> getById(int id) {
		List<ItemDiscovery> discoveries = new ArrayList<>();
		for (ItemDiscovery discovery : mActiveDiscoveries) {
			if (discovery.mId == id) {
				discoveries.add(discovery);
			}
		}
		return discoveries;
	}

	public static CompletableFuture<Void> setNextId(int nextId) {
		try (RedisAPI.BorrowedCommands<String, String> conn = RedisAPI.borrow()) {
			return conn.set(getRedisIdKey(), String.valueOf(nextId - 1)).toCompletableFuture().thenAccept(res -> { });
		}
	}

	// attempt to update the matching entry in the json list
	// will not wait for data to be stored
	private static void updateJsonList(ItemDiscovery discovery) {
		String uuid = discovery.mMarkerUUID.toString();
		try (RedisAPI.BorrowedCommands<String, String> conn = RedisAPI.borrow()) {
			conn.hset(getRedisStorageKey(), uuid, discovery.toJson().toString()).exceptionally(ex -> {
				MMLog.severe("[Discoveries] Failed to store discovery updateJsonList", ex);
				return null;
			});
		}
	}

	// returns whether the provided discovery was updated
	public static boolean setNewId(ItemDiscovery discovery, int newId) {
		if (discovery.mId == newId) {
			return false;
		}
		discovery.mId = newId;
		discovery.writeDataOnMarker();
		updateJsonList(discovery);
		return true;
	}

	// returns the amount of discoveries with the provided id updated
	public static int setNewId(int id, int newId) {
		int total = 0;
		for (ItemDiscovery discovery : mActiveDiscoveries) {
			if (discovery.mId == id) {
				if (setNewId(discovery, newId)) {
					total++;
				}
			}
		}
		return total;
	}

	// returns whether the provided discovery was updated
	public static boolean setNewLoot(ItemDiscovery discovery, NamespacedKey newLootTablePath) {
		if (discovery.mLootTablePath.equals(newLootTablePath)) {
			return false;
		}
		discovery.mLootTablePath = newLootTablePath;
		discovery.writeDataOnMarker();
		updateJsonList(discovery);
		return true;
	}

	// returns the amount of discoveries with the provided id updated
	public static int setNewLoot(int id, NamespacedKey newLootTablePath) {
		int total = 0;
		for (ItemDiscovery discovery : mActiveDiscoveries) {
			if (discovery.mId == id) {
				if (setNewLoot(discovery, newLootTablePath)) {
					total++;
				}
			}
		}
		return total;
	}

	// returns whether the provided discovery was updated
	public static boolean setNewTier(ItemDiscovery discovery, ItemDiscovery.ItemDiscoveryTier newTier) {
		if (discovery.mTier.equals(newTier)) {
			return false;
		}
		discovery.mTier = newTier;
		discovery.writeDataOnMarker();
		updateJsonList(discovery);
		return true;
	}

	// returns the amount of discoveries with the provided id updated
	public static int setNewTier(int id, ItemDiscovery.ItemDiscoveryTier newTier) {
		int total = 0;
		for (ItemDiscovery discovery : mActiveDiscoveries) {
			if (discovery.mId == id) {
				if (setNewTier(discovery, newTier)) {
					total++;
				}
			}
		}
		return total;
	}

	// returns whether the provided discovery was updated
	public static boolean setNewFunction(ItemDiscovery discovery, @Nullable NamespacedKey newOptionalFunctionPath) {
		if ((discovery.mOptionalFunctionPath == null && newOptionalFunctionPath == null)
			|| (!(discovery.mOptionalFunctionPath == null || newOptionalFunctionPath == null) && discovery.mOptionalFunctionPath.equals(newOptionalFunctionPath))) {
			return false;
		}
		discovery.mOptionalFunctionPath = newOptionalFunctionPath;
		discovery.writeDataOnMarker();
		updateJsonList(discovery);
		return true;
	}

	// returns the amount of discoveries with the provided id updated
	public static int setNewFunction(int id, @Nullable NamespacedKey newOptionalFunctionPath) {
		int total = 0;
		for (ItemDiscovery discovery : mActiveDiscoveries) {
			if (discovery.mId == id) {
				if (setNewFunction(discovery, newOptionalFunctionPath)) {
					total++;
				}
			}
		}
		return total;
	}

	public static List<ItemDiscovery> getAllLoadedDiscoveries() {
		return new ArrayList<>(mActiveDiscoveries);
	}

	public static CompletableFuture<List<JsonObject>> getAllDiscoveries() {
		try (RedisAPI.BorrowedCommands<String, String> conn = RedisAPI.borrow()) {
			return conn.hgetall(getRedisStorageKey()).toCompletableFuture().thenApply(map -> {
				Gson gson = new Gson();
				return map.values().stream()
					.map(jsonStr -> gson.fromJson(jsonStr, JsonObject.class))
					.collect(Collectors.toList());
			});
		}
	}
}
