package com.playmonumenta.plugins.delves;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.playmonumenta.common.LocUtil;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.BossManager;
import com.playmonumenta.plugins.chunk.ChunkPartialUnloadEvent;
import com.playmonumenta.plugins.commands.SpawnerCountCommand;
import com.playmonumenta.plugins.delves.abilities.Astral;
import com.playmonumenta.plugins.delves.abilities.Berserk;
import com.playmonumenta.plugins.delves.abilities.Bountiful;
import com.playmonumenta.plugins.delves.abilities.ChanceCubes;
import com.playmonumenta.plugins.delves.abilities.Chivalrous;
import com.playmonumenta.plugins.delves.abilities.Chronology;
import com.playmonumenta.plugins.delves.abilities.Colossal;
import com.playmonumenta.plugins.delves.abilities.Fragile;
import com.playmonumenta.plugins.delves.abilities.Gravity;
import com.playmonumenta.plugins.delves.abilities.Haunted;
import com.playmonumenta.plugins.delves.abilities.HealCut;
import com.playmonumenta.plugins.delves.abilities.Idolatry;
import com.playmonumenta.plugins.delves.abilities.Infernal;
import com.playmonumenta.plugins.delves.abilities.Morbid;
import com.playmonumenta.plugins.delves.abilities.Riftborn;
import com.playmonumenta.plugins.delves.abilities.StatMultiplier;
import com.playmonumenta.plugins.delves.abilities.Twisted;
import com.playmonumenta.plugins.delves.mobabilities.TwistedMiniBoss;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import com.playmonumenta.plugins.utils.ChestUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.plugins.utils.MetadataUtils;
import com.playmonumenta.plugins.utils.NamespacedKeyUtils;
import com.playmonumenta.plugins.utils.PlayerUtils;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import com.playmonumenta.plugins.utils.ZoneUtils;
import com.playmonumenta.redissync.MonumentaRedisSyncAPI;
import com.playmonumenta.redissync.event.PlayerSaveEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.SpawnerSpawnEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class DelvesManager implements Listener {
	public static final String KEY_DELVES_PLUGIN_DATA = "MonumentaDelves";
	protected static final double DELVES_MAX_PARTY_DISTANCE = 32.0;


	/**
	 * This structure contains All the delves mods picked by online players (in this shard)
	 * <p>
	 * it's structured in this way:
	 * <PlayerID, <DungeonID, <ModifierID, points>>>
	 */
	public static final Map<UUID, Map<String, DungeonDelveInfo>> PLAYER_DELVE_DUNGEON_MOD_MAP = new HashMap<>();
	public static final String PHANTOM_NAME = "LoomingConsequence";
	public static final NamespacedKey SPAWNER_BREAKS_DATA_KEY = NamespacedKeyUtils.fromString("monumenta:spawners_broken");
	public static final NamespacedKey SPAWNER_COUNT_DATA_KEY = NamespacedKeyUtils.fromString("monumenta:spawners_total");

	//List of all the shard where we can use delves
	public static final ImmutableSet<String> DUNGEONS = ImmutableSet.of(
		"white",
		"orange",
		"magenta",
		"lightblue",
		"yellow",
		"willows",
		"reverie",
		"lime",
		"pink",
		"gray",
		"lightgray",
		"cyan",
		"purple",
		"teal",
		"forum",
		"shiftingcity",
		"dev1",
		"dev2",
		"dev3",
		"dev4",
		"mobs",
		"depths",
		"corridors",
		"ring",
		"ruin",
		"portal",
		"blue",
		"brown",
		"indigo",
		"zenith",
		"futurama"
	);

	private static final String HAS_DELVE_MODIFIER_TAG = "DelveModifiersApplied";
	public static final String AVOID_MODIFIERS = "boss_delveimmune";
	public static @Nullable CreatureSpawner NEXT_SPAWN_SPAWNER_BLOCK_REFERENCE = null;

	public static int getRank(Player player, DelvesModifier modifier) {
		if (player == null || modifier == null) {
			return 0;
		}

		DungeonDelveInfo info = DelvesUtils.getDelveInfo(player);
		return info.get(modifier);
	}

	//return all players running this dungeon or in MAX_PARTY_DISTANCE radius
	public static List<Player> getParty(Location loc) {
		List<Player> players = DelvesUtils.playerInRangeForDelves(loc);

		if (players.isEmpty()) {
			//somehow a mobs delve mobs spawned with a distance longer then MAX_PARTY_DISTANCE from the party
			//if this happens in R3 we need to increase MAX_PARTY_DISTANCE - make a log
			List<Player> playerInWorld = new ArrayList<>(loc.getWorld().getPlayers());
			if (playerInWorld.isEmpty()) {
				MMLog.warning("[DelveManager] No players in world on spawn of a (potential) delve mob");
				return playerInWorld;
			}
			playerInWorld.sort((player1, player2) -> Double.compare(
				LocUtil.safeDistanceSquared(loc, player1.getLocation()).orElse(Double.MAX_VALUE),
				LocUtil.safeDistanceSquared(loc, player2.getLocation()).orElse(Double.MAX_VALUE)));
			Player player = playerInWorld.get(0);
			MMLog.warning("[DelveManager] Party Empty when spawned a delveMob - Real Distance: " + Math.sqrt(LocUtil.safeDistanceSquared(loc, player.getLocation()).orElse(Double.MAX_VALUE)));
			return List.of(player);
		}

		return players;

	}

	private static void loadPlayerData(Player player) {
		JsonObject obj;
		try {
			obj = MonumentaRedisSyncAPI.getPlayerPluginData(player.getUniqueId(), KEY_DELVES_PLUGIN_DATA);
		} catch (Exception e) {
			MMLog.severe("[DelveManager] error while loading player info", e);
			return;
		}

		if (obj == null) {
			return;
		}

		JsonArray dungeonArr = obj.getAsJsonArray("dungeons");
		if (dungeonArr == null || dungeonArr.isEmpty()) {
			return;
		}

		for (int i = 0; i < dungeonArr.size(); i++) {
			JsonObject dungeonObj = dungeonArr.get(i).getAsJsonObject();
			try {
				String name = dungeonObj.get("dungeonName").getAsString();

				loadPlayerDungeonData(player, name, dungeonObj);
			} catch (Exception e) {
				MMLog.severe("[DelveManager] error while loading player info", e);
				player.sendMessage(Component.text("Some of your delve data have not loaded correctly, try reloading!", NamedTextColor.RED).hoverEvent(HoverEvent.showText(Component.text(e.toString()))));
			}
		}
	}

	protected static void loadPlayerDungeonData(Player player, String dungeonName, JsonObject dungeonObj) throws RuntimeException {
		DungeonDelveInfo info = new DungeonDelveInfo();

		JsonElement presetId = dungeonObj.get("presetId");
		if (presetId != null) {
			info.mPresetId = presetId.getAsInt();
		}

		DelvePreset preset = DelvePreset.getDelvePreset(info.mPresetId);
		// Exempt entropy presets as they have rolled modifiers.
		if (preset != null && !preset.mModifiers.containsKey(DelvesModifier.ENTROPY)) {
			// if a preset is saved, ignore the saved modifiers and update to the preset instead
			info.mModifierPoint.putAll(preset.mModifiers);
			info.recalculateTotalPoint();
		} else {
			JsonArray delveModArr = dungeonObj.getAsJsonArray("delveMods");
			if (delveModArr == null) {
				return;
			}
			for (int delveIterator = 0; delveIterator < delveModArr.size(); delveIterator++) {
				JsonObject delveObj = delveModArr.get(delveIterator).getAsJsonObject();
				DelvesModifier delveMod = DelvesModifier.fromName(delveObj.getAsJsonPrimitive("delveModName").getAsString());
				if (delveMod == null) {
					continue;
				}

				int lvl = delveObj.getAsJsonPrimitive("delveModLvl").getAsInt();

				if (lvl > 0) {
					info.put(delveMod, lvl);
				}

			}
		}

		DelvesUtils.getOrAddDelveInfoMap(player).putIfAbsent(dungeonName, info);
		DelvesUtils.updateDelveScoreBoard(player);
	}

	public static void savePlayerData(Player player, String dungeon, Map<DelvesModifier, Integer> mods, int presetId) {
		Map<String, DungeonDelveInfo> playerDungeonInfo = DelvesUtils.getOrAddDelveInfoMap(player);
		DungeonDelveInfo ddinfo = playerDungeonInfo.computeIfAbsent(dungeon, key -> new DungeonDelveInfo());
		ddinfo.mModifierPoint.clear();
		for (DelvesModifier mod : mods.keySet()) {
			ddinfo.mModifierPoint.put(mod, mods.get(mod));
		}
		ddinfo.mPresetId = presetId;
		ddinfo.recalculateTotalPoint();
	}

	public static boolean validateDelvePreset(Player player, String dungeon) {
		DelvePreset delvePreset;
		if (dungeon.equals("ring")) {
			int presetId = ScoreboardUtils.getScoreboardValue(player, DelvePreset.PRESET_SCOREBOARD).orElse(0);
			if (presetId == 0) {
				return true;
			}
			delvePreset = DelvePreset.getDelvePreset(presetId);
		} else {
			delvePreset = DelvePreset.getDelvePreset(dungeon);
		}
		if (delvePreset == null) {
			return false;
		}

		Map<String, DungeonDelveInfo> playerDungeonInfo = DelvesUtils.getDelveInfoMap(player);
		DungeonDelveInfo ddinfo = playerDungeonInfo.getOrDefault(dungeon, new DungeonDelveInfo());
		return DelvePreset.validatePresetModifiers(ddinfo, delvePreset, false);
	}

	protected static JsonObject convertPlayerData(Player player) {
		Map<String, DungeonDelveInfo> delveInfoMap = PLAYER_DELVE_DUNGEON_MOD_MAP.get(player.getUniqueId());
		if (delveInfoMap == null) {
			return new JsonObject();
		}

		JsonObject obj = new JsonObject();
		JsonArray dungeons = new JsonArray();
		obj.add("dungeons", dungeons);

		for (Map.Entry<String, DungeonDelveInfo> playerDungeonInfo : delveInfoMap.entrySet()) {
			dungeons.add(convertPlayerDungeonData(playerDungeonInfo.getKey(), playerDungeonInfo.getValue()));
		}

		return obj;
	}

	protected static JsonObject convertPlayerDungeonData(String dungeonName, DungeonDelveInfo playerDungeonInfo) {
		JsonObject dungeonObj = new JsonObject();
		dungeonObj.addProperty("dungeonName", dungeonName);

		JsonArray delveModArr = new JsonArray();
		dungeonObj.add("delveMods", delveModArr);
		for (Map.Entry<DelvesModifier, Integer> modLevelEntry : playerDungeonInfo.mModifierPoint.entrySet()) {
			JsonObject dungeonMod = new JsonObject();
			dungeonMod.addProperty("delveModName", modLevelEntry.getKey().name());
			dungeonMod.addProperty("delveModLvl", modLevelEntry.getValue());
			delveModArr.add(dungeonMod);
		}
		dungeonObj.addProperty("presetId", playerDungeonInfo.mPresetId);

		return dungeonObj;
	}

	public static int getSpawnersBroken(World world) {
		return world.getPersistentDataContainer().getOrDefault(SPAWNER_BREAKS_DATA_KEY, PersistentDataType.INTEGER, -1);
	}

	public static void setSpawnersBroken(World world, int count) {
		world.getPersistentDataContainer().set(SPAWNER_BREAKS_DATA_KEY, PersistentDataType.INTEGER, count);
	}

	public static int getSpawnersTotal(World world) {
		return world.getPersistentDataContainer().getOrDefault(SPAWNER_COUNT_DATA_KEY, PersistentDataType.INTEGER, -1);
	}

	@EventHandler(ignoreCancelled = true)
	public void playerSave(PlayerSaveEvent event) {
		JsonObject data = convertPlayerData(event.getPlayer());
		if (data != null) {
			event.setPluginData(KEY_DELVES_PLUGIN_DATA, data);
		}
	}

	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void entitySpawnEvent(EntitySpawnEvent event) {
		Entity entity = event.getEntity();
		if (!DelvesUtils.isInDelvableWorld(entity.getWorld()) || ZoneUtils.hasZoneProperty(entity, ZoneUtils.ZoneProperty.NO_DELVES)) {
			setForcedReferenceToSpawner(null);
			return;
		}

		/*
		 * Since this intercepts the CreatureSpawnEvent and SpawnerSpawnEvent,
		 * it seems that some modifiers get applied twice, which is annoying.
		 *
		 * Making sure that this only runs once per entity just future proofs
		 * it in case more events get added along the line that extend the
		 * EntitySpawnEvent.
		 */
		Set<String> tags = entity.getScoreboardTags();
		if (tags.contains(HAS_DELVE_MODIFIER_TAG) || tags.contains(AVOID_MODIFIERS)) {
			setForcedReferenceToSpawner(null);
			return;
		}

		if (!(entity instanceof LivingEntity livingEntity)) {
			setForcedReferenceToSpawner(null);
			return;
		}

		PotionEffect resistance = livingEntity.getPotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
		if (resistance != null && (resistance.getAmplifier() > 4 || resistance.getDuration() > 20 * 7)) {
			setForcedReferenceToSpawner(null);
			return;
		}

		Bukkit.getScheduler().runTask(Plugin.getInstance(), () -> setForcedReferenceToSpawner(null));

		List<Player> playerParty = getParty(entity.getLocation());
		if (playerParty.isEmpty()) {
			return;
		}
		if (EntityUtils.isHostileMob(entity, true)) {
			if (!playerParty.isEmpty()) {
				Map<DelvesModifier, Integer> delvesApplied = DelvesUtils.getPartyDelvePointsMap(playerParty);
				//check if this mob is summoned by command or by spawners
				if (NEXT_SPAWN_SPAWNER_BLOCK_REFERENCE != null) {
					// faked normal spawn - used for lospool spawners
					CreatureSpawner temp = NEXT_SPAWN_SPAWNER_BLOCK_REFERENCE;
					delvesApplied.forEach((mod, level) -> mod.applyDelve(livingEntity, level));
					Riftborn.applyModifiers(temp.getBlock(), delvesApplied.getOrDefault(DelvesModifier.RIFTBORN, 0));
					Idolatry.applyModifiers(temp, entity, delvesApplied.getOrDefault(DelvesModifier.IDOLATRY, 0));
					Chronology.applyModifiers(temp, delvesApplied.getOrDefault(DelvesModifier.CHRONOLOGY, 0));
					Infernal.applyModifiers(temp.getBlock(), entity, delvesApplied.getOrDefault(DelvesModifier.INFERNAL, 0));
				} else if (event instanceof SpawnerSpawnEvent spawnerSpawnEvent && spawnerSpawnEvent.getSpawner() != null) {
					// normal spawn - handle all the mods
					Riftborn.applyModifiers(spawnerSpawnEvent.getSpawner().getBlock(), delvesApplied.getOrDefault(DelvesModifier.RIFTBORN, 0));
					Idolatry.applyModifiers(spawnerSpawnEvent.getSpawner(), entity, delvesApplied.getOrDefault(DelvesModifier.IDOLATRY, 0));
					Chronology.applyModifiers(spawnerSpawnEvent.getSpawner(), delvesApplied.getOrDefault(DelvesModifier.CHRONOLOGY, 0));
					Infernal.applyModifiers(spawnerSpawnEvent.getSpawner().getBlock(), entity, delvesApplied.getOrDefault(DelvesModifier.INFERNAL, 0));

					delvesApplied.forEach((mod, level) -> mod.applyDelve(livingEntity, level));
				} else {
					//this mob is spawned by something that is not a spawner (plugin - command - egg)
					//give only death trigger abilities
					// Delay this by a tick to allow the 'delve immune' tag to be applied to the mob after spawning it
					if (entity.getScoreboardTags().contains(AVOID_MODIFIERS)) {
						setForcedReferenceToSpawner(null);
						return;
					}
					for (DelvesModifier mod : DelvesModifier.deathTriggerDelvesModifier()) {
						mod.applyDelve(livingEntity, delvesApplied.getOrDefault(mod, 0));

					}
					// Apply unyielding on all elites (e.g. gray evokers)
					DelvesModifier.UNYIELDING.applyDelve(livingEntity, delvesApplied.getOrDefault(DelvesModifier.UNYIELDING, 0));
				}
				//Giving tag so this function doesn't run twice on the same mob
				livingEntity.addScoreboardTag(HAS_DELVE_MODIFIER_TAG);

				//Mob stats should ALWAYS work on any mobs even if spawned by command plugin or spawners
				StatMultiplier.applyModifiers(livingEntity, DelvesUtils.getTotalPoints(delvesApplied));
			}
		} else if (entity instanceof ArmorStand stand) {
			// delve scale armor stands but do not apply modifiers other to them (useful for Tormented spawns)
			Map<DelvesModifier, Integer> delvesApplied = DelvesUtils.getPartyDelvePointsMap(playerParty);
			//Giving tag so this function doesn't run twice on the same mob
			livingEntity.addScoreboardTag(HAS_DELVE_MODIFIER_TAG);

			//Mob stats should ALWAYS work on any mobs even if spawned by command plugin or spawners
			StatMultiplier.applyModifiers(stand, DelvesUtils.getTotalPoints(delvesApplied));
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onEntityRegainHealthEvent(EntityRegainHealthEvent event) {
		if (!DelvesUtils.isInDelvableWorld(event.getEntity().getWorld())) {
			return;
		}
		HealCut.onHeal(event, DelvesUtils.getModifierLevel(event.getEntity().getLocation(), DelvesModifier.HEALCUT));
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void entityExplodeEvent(EntityExplodeEvent event) {
		if (!DelvesUtils.isInDelvableWorld(event.getEntity().getWorld())) {
			return;
		}
		event.blockList().removeIf(b -> (b.getType() == Material.CHEST && b.getState() instanceof Chest chest && chest.isLocked()) || b.hasMetadata("Unbreakable"));
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void playerJoinEvent(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		//load the delves
		loadPlayerData(player);
		if (getRank(player, DelvesModifier.HAUNTED) > 0 && !player.isDead() && !ZoneUtils.hasZoneProperty(player, ZoneUtils.ZoneProperty.NO_DELVES)) {
			Haunted.applyModifiers(player);
		}
		HealCut.onJoin(player, ZoneUtils.hasZoneProperty(player, ZoneUtils.ZoneProperty.NO_DELVES) ? 0 : getRank(player, DelvesModifier.HEALCUT));
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void entityDeathEvent(EntityDeathEvent event) {
		if ((getRank(event.getEntity().getKiller(), DelvesModifier.HAUNTED) > 0)) {
			if (event.getEntity().getKiller() == null
				|| event.getEntity().getScoreboardTags().contains(EntityUtils.IGNORE_DEATH_TRIGGERS_TAG)
				|| ZoneUtils.hasZoneProperty(event.getEntity(), ZoneUtils.ZoneProperty.NO_DELVES)) {
				return;
			}
			int multiplier = 1;
			if (EntityUtils.isElite(event.getEntity())) {
				multiplier = 4;
			} else if (EntityUtils.isBoss(event.getEntity())) {
				multiplier = 10;
			}
			Haunted.moveBackwards(event.getEntity().getKiller(), multiplier);
		}
		if ((getRank(event.getEntity().getKiller(), DelvesModifier.BERSERK) > 0)) {
			Berserk.applyModifiers(event.getEntity().getKiller(), event.getEntity());
		}

	}

	@EventHandler(ignoreCancelled = true)
	public void playerWalk(PlayerMoveEvent event) {
		Player player = event.getPlayer();
		if (!MetadataUtils.checkOnceInRecentTicks(Plugin.getInstance(), player, "Ran PlayerMoveEvent recently", 5)
			|| player.getGameMode() == GameMode.SPECTATOR
			|| player.getGameMode() == GameMode.CREATIVE
			|| (getRank(player, DelvesModifier.ASTRAL) == 0 && getRank(player, DelvesModifier.BOUNTIFUL) == 0)
			|| ZoneUtils.hasZoneProperty(player, ZoneUtils.ZoneProperty.NO_DELVES)) {
			return;
		}
		PotionEffect resistance = player.getPotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
		double resistanceLevel = (resistance == null ? 0 : resistance.getAmplifier() + 1);

		if (resistanceLevel >= 5) {
			return;
		}

		Block block = event.getTo().getBlock();
		Predicate<Block> blockPredicate = b -> b.getType() == Material.CHEST
				|| b.getType() == Material.TRAPPED_CHEST
				|| b.getType() == Material.SPAWNER;

		int astralRank = getRank(player, DelvesModifier.ASTRAL);
		int bountifulRank = getRank(player, DelvesModifier.BOUNTIFUL);

		List<Chunk> chunkList = LocationUtils.getSurroundingChunks(block, 32);
		for (Chunk chunk : chunkList) {
			for (BlockState interestingBlock : chunk.getTileEntities(blockPredicate, false)) {
				if (astralRank != 0
					&& interestingBlock instanceof Chest chest
					&& LocationUtils.blocksAreWithinRadius(block, interestingBlock.getBlock(), 32)
					&& ChestUtils.isAstrableChest(chest)
					&& PlayerUtils.hasLineOfSight(player, interestingBlock.getBlock())) {
					Astral.applyModifiers(chest, astralRank);
				} else if (bountifulRank != 0
					&& interestingBlock instanceof CreatureSpawner spawner
					&& LocationUtils.blocksAreWithinRadius(block, interestingBlock.getBlock(),
					spawner.getRequiredPlayerRange() * 2)) {
					Bountiful.applyModifiers(spawner, bountifulRank);
				}
			}
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void playerQuitEvent(PlayerQuitEvent event) {
		HealCut.onLeave(event.getPlayer());
		new BukkitRunnable() {

			@Override
			public void run() {
				Player p = event.getPlayer();
				if (!p.isOnline()) {
					PLAYER_DELVE_DUNGEON_MOD_MAP.remove(p.getUniqueId());
				}
			}

		}.runTaskLater(Plugin.getInstance(), 100);
	}

	@EventHandler(ignoreCancelled = true)
	public void onExpChange(PlayerExpChangeEvent event) {
		if (ServerProperties.getDepthsEnabled()) {
			// A17 Chronology shouldn't give extra xp in Zenith (or any similar thing in the future)
			return;
		}
		Player player = event.getPlayer();
		if (ZoneUtils.hasZoneProperty(player, ZoneUtils.ZoneProperty.NO_DELVES)) {
			return;
		}
		double expBuffPct = 0;
		for (DelvesModifier mod : DelvesModifier.rotatingDelveModifiers()) {
			if (getRank(player, mod) > 0) {
				expBuffPct = .25;
			}
		}
		event.setAmount((int) (event.getAmount() * (1.0 + expBuffPct)));
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerHurt(DamageEvent event) {
		if (event.getDamagee() instanceof Player player) {
			if (!DUNGEONS.contains(DelvesUtils.getDungeonName(player)) || ZoneUtils.hasZoneProperty(player, ZoneUtils.ZoneProperty.NO_DELVES)) {
				return;
			}

			Infernal.applyDamageModifiers(event, DelvesUtils.getModifierLevel(player, DelvesModifier.INFERNAL));
			Gravity.applyDamageModifiers(event, DelvesUtils.getModifierLevel(player, DelvesModifier.GRAVITY));

			//hard coded since magma cubes from Chivalrous should not do damage to player
			if (event.getDamager() != null && Chivalrous.MOUNT_NAMES[1].equals(event.getDamager().getName())) {
				event.setCancelled(true);
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onBlockBreakEventEarly(BlockBreakEvent event) {
		Block block = event.getBlock();
		if (!DelvesUtils.isInDelvableWorld(block.getWorld())) {
			return;
		}
		if ((block.getState() instanceof Chest chest && chest.isLocked()) || block.hasMetadata("Unbreakable")) {
			event.setCancelled(true);
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockBreakEventLate(BlockBreakEvent event) {
		if (!DUNGEONS.contains(DelvesUtils.getDungeonName(event.getPlayer()))
			|| !Plugin.IS_PLAY_SERVER
			|| ZoneUtils.hasZoneProperty(event.getBlock().getLocation(), ZoneUtils.ZoneProperty.NO_DELVES)) {
			return;
		}
		Gravity.gravityBlockBreakHandler(event.getBlock(), DelvesUtils.getModifierLevel(event.getBlock().getLocation(), DelvesModifier.GRAVITY));
		spawnerBreakEventHandler(event.getBlock());
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerVelocityChange(PlayerVelocityEvent event) {
		if (!DUNGEONS.contains(DelvesUtils.getDungeonName(event.getPlayer()))
			|| !Plugin.IS_PLAY_SERVER
			|| ZoneUtils.hasZoneProperty(event.getPlayer(), ZoneUtils.ZoneProperty.NO_DELVES)) {
			return;
		}
		if (DelvesUtils.getModifierLevel(event.getPlayer(), DelvesModifier.GRAVITY) == 0) {
			return;
		}
		Vector velocity = event.getVelocity();
		event.setVelocity(velocity.multiply(0.66));
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onFallBlock(final EntityChangeBlockEvent event) {
		if (!DelvesUtils.isInDelvableWorld(event.getBlock().getWorld())
			|| !Plugin.IS_PLAY_SERVER
			|| ZoneUtils.hasZoneProperty(event.getBlock().getLocation(), ZoneUtils.ZoneProperty.NO_DELVES)) {
			return;
		}
		if (event.getEntity() instanceof FallingBlock fallingBlock) {
			Location loc = event.getEntity().getLocation();
			if (event.getTo() == fallingBlock.getBlockData().getMaterial() && fallingBlock.hasMetadata(Gravity.PLAYER_PLACED_METADATA_KEY)) {
				if (Gravity.checkForSupport(loc, fallingBlock.getBlockData(), DelvesUtils.getModifierLevel(loc, DelvesModifier.GRAVITY))) {
					event.setCancelled(true);
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onLoom(final StructureGrowEvent event) {
		if (event.getPlayer() == null
			|| !DUNGEONS.contains(DelvesUtils.getDungeonName(event.getPlayer()))
			|| !Plugin.IS_PLAY_SERVER
			|| ZoneUtils.hasZoneProperty(event.getPlayer(), ZoneUtils.ZoneProperty.NO_DELVES)) {
			return;
		}
		Location loc = event.getLocation();
		new BukkitRunnable() {

			@Override
			public void run() {
				Block block = loc.getBlock();
				Block blockUnder = loc.clone().add(0, -1, 0).getBlock();
				Gravity.applyModifiers(block, blockUnder, DelvesUtils.getModifierLevel(block.getLocation(), DelvesModifier.GRAVITY));
			}
		}.runTaskLater(Plugin.getInstance(), 2);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onBlockPlaceEvent(BlockPlaceEvent event) {
		Location loc = event.getBlock().getLocation();
		if (!DUNGEONS.contains(DelvesUtils.getDungeonName(event.getPlayer()))
			|| !Plugin.IS_PLAY_SERVER
			|| ZoneUtils.hasZoneProperty(event.getPlayer(), ZoneUtils.ZoneProperty.NO_DELVES)) {
			return;
		}
		new BukkitRunnable() { // Need to delay gravity check to allow for firmament to switch the block out first

			@Override
			public void run() {
				Block block = loc.getBlock();
				Block blockUnder = loc.clone().add(0, -1, 0).getBlock();
				Gravity.applyModifiers(block, blockUnder, DelvesUtils.getModifierLevel(block.getLocation(), DelvesModifier.GRAVITY));
			}

		}.runTaskLater(Plugin.getInstance(), 2);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockExplodeEventLate(BlockExplodeEvent event) {
		if (!DelvesUtils.isInDelvableWorld(event.getBlock().getWorld())
			|| !Plugin.IS_PLAY_SERVER
			|| ZoneUtils.hasZoneProperty(event.getBlock().getLocation(), ZoneUtils.ZoneProperty.NO_DELVES)) {
			return;
		}
		Gravity.handleExplosion(event.blockList(), DelvesUtils.getModifierLevel(event.getBlock().getLocation(), DelvesModifier.GRAVITY));
		for (Block block : event.blockList()) {
			spawnerBreakEventHandler(block);
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityExplodeEventLate(EntityExplodeEvent event) {
		if (!DelvesUtils.isInDelvableWorld(event.getEntity().getWorld())
			|| !Plugin.IS_PLAY_SERVER
			|| ZoneUtils.hasZoneProperty(event.getEntity(), ZoneUtils.ZoneProperty.NO_DELVES)) {
			return;
		}
		Gravity.handleExplosion(event.blockList(), DelvesUtils.getModifierLevel(event.getLocation(), DelvesModifier.GRAVITY));
		for (Block block : event.blockList()) {
			spawnerBreakEventHandler(block);
		}
	}

	public void spawnerBreakEventHandler(Block block) {
		if (block.getType() != Material.SPAWNER) {
			return;
		}
		Location loc = block.getLocation();
		Colossal.applyModifiers(loc, DelvesUtils.getModifierLevel(loc, DelvesModifier.COLOSSAL));
		ChanceCubes.applyModifiers(loc, DelvesUtils.getModifierLevel(loc, DelvesModifier.CHANCECUBES));
		World world = loc.getWorld();

		// Shifting generates spawners randomly. Modifying the shifting plugin would be a lot of effort, so just count spawners on play for this case.
		boolean shiftingcity = ServerProperties.getShardName().equals("shiftingcity");
		int spawnersTotal = getSpawnersTotal(world);
		if (spawnersTotal == -1 && shiftingcity) {
			// Mark spawner counting as in progress
			world.getPersistentDataContainer().set(SPAWNER_COUNT_DATA_KEY, PersistentDataType.INTEGER, -2);
			// Start the counter - it will eventually update the total spawner count
			SpawnerCountCommand.count(null, world, 8, true);
		}

		// add one to spawner breaks
		if (spawnersTotal > 0 || shiftingcity) {
			int spawnersBroken = getSpawnersBroken(world);
			world.getPersistentDataContainer().set(SPAWNER_BREAKS_DATA_KEY, PersistentDataType.INTEGER, spawnersBroken < 0 ? 1 : spawnersBroken + 1);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void onChunkPartialUnloadEvent(ChunkPartialUnloadEvent event) {
		for (Entity entity : event.getEntities()) {
			if (entity.getScoreboardTags().contains(Twisted.TWISTED_MINIBOSS_TAG)) {
				Twisted.despawnTwistedMiniBoss((LivingEntity) entity);
				entity.remove();
			}
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerRespawn(PlayerRespawnEvent event) {
		Player player = event.getPlayer();
		if (getRank(player, DelvesModifier.HAUNTED) > 0 && !ZoneUtils.hasZoneProperty(player, ZoneUtils.ZoneProperty.NO_DELVES)) {
			Haunted.applyModifiers(player);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerDeath(PlayerDeathEvent event) {
		Player player = event.getEntity();
		if (!ZoneUtils.hasZoneProperty(player, ZoneUtils.ZoneProperty.NO_DELVES)) {
			if (getRank(player, DelvesModifier.HAUNTED) > 0) {
				for (Entity entity : player.getNearbyEntities(100, 100, 100)) {
					if (entity instanceof ArmorStand && entity.getScoreboardTags().contains(PHANTOM_NAME + player.getUniqueId())) {
						entity.remove();
					}
				}
			}
			if (!event.getKeepInventory()) {
				Fragile.applyModifiers(player, DelvesUtils.getModifierLevel(player, DelvesModifier.FRAGILE));
			}
			if (getRank(player, DelvesModifier.MORBID) > 0) {
				Morbid.applyModifiers(player, DelvesUtils.getModifierLevel(player, DelvesModifier.MORBID));
			}
		}

		for (LivingEntity mob : player.getLocation().getNearbyLivingEntities(25)) {
			TwistedMiniBoss boss = BossManager.getInstance().getBoss(mob, TwistedMiniBoss.class);
			if (boss != null) {
				boss.playerDeath(player);
			}
		}
	}

	//utility class to store date and modifier lvl on each player
	public static class DungeonDelveInfo {
		private final Map<DelvesModifier, Integer> mModifierPoint = new HashMap<>();

		public int mTotalPoint = 0;

		public int mPresetId = 0;

		@Override
		public String toString() {
			return "DungeonDelveInfo{" +
				"TotalPoint=" + mTotalPoint +
				",ModifierPoint=" + mModifierPoint +
				",PresetId=" + mPresetId +
				'}';
		}

		protected DungeonDelveInfo cloneDelveInfo() {
			DungeonDelveInfo info = new DungeonDelveInfo();
			info.mModifierPoint.putAll(this.mModifierPoint);
			info.mTotalPoint = this.mTotalPoint;
			info.mPresetId = this.mPresetId;
			return info;
		}

		public Map<DelvesModifier, Integer> getMap() {
			return new HashMap<>(mModifierPoint);
		}

		public void put(DelvesModifier mod, int level) {
			mModifierPoint.put(mod, level);
			recalculateTotalPoint();
		}

		public int get(DelvesModifier mod) {
			return mModifierPoint.getOrDefault(mod, 0);
		}

		public void recalculateTotalPoint() {
			mTotalPoint = 0;
			for (Map.Entry<DelvesModifier, Integer> entry : mModifierPoint.entrySet()) {
				mTotalPoint += entry.getValue() * entry.getKey().getPointsPerLevel();
			}
			mTotalPoint = Math.min(mTotalPoint, DelvesUtils.MAX_DEPTH_POINTS);
		}
	}

	public static void setForcedReferenceToSpawner(@Nullable CreatureSpawner creatureSpawner) {
		NEXT_SPAWN_SPAWNER_BLOCK_REFERENCE = creatureSpawner;
	}

}
