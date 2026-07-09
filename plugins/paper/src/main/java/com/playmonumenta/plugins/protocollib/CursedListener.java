package com.playmonumenta.plugins.protocollib;

import com.bergerkiller.bukkit.common.entity.CommonEntityType;
import com.bergerkiller.bukkit.common.wrappers.ChatText;
import com.bergerkiller.bukkit.common.wrappers.DataWatcher;
import com.bergerkiller.generated.com.mojang.authlib.GameProfileHandle;
import com.bergerkiller.generated.com.mojang.authlib.properties.PropertyHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.PacketHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.ClientboundBundlePacketHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacketHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacketHandle.EnumPlayerInfoActionHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacketHandle.PlayerInfoDataHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutEntityDestroyHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutEntityMetadataHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutMountHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutScoreboardTeamHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutSpawnEntityHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutSpawnEntityLivingHandle;
import com.bergerkiller.generated.net.minecraft.world.entity.DisplayHandle;
import com.bergerkiller.generated.net.minecraft.world.entity.InteractionHandle;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.wrappers.Converters;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.Pair;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher.Registry;
import com.comphenix.protocol.wrappers.nbt.NbtCompound;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.bosses.BossParameters;
import com.playmonumenta.plugins.bosses.bosses.DisplayBoss;
import com.playmonumenta.plugins.bosses.bosses.FakePlayerBoss;
import com.playmonumenta.plugins.managers.GlowingManager;
import com.playmonumenta.plugins.managers.PlayerSkinManager;
import com.playmonumenta.plugins.managers.PlayerSkinManager.SkinData;
import com.playmonumenta.plugins.utils.DamageDisplayUtils;
import com.playmonumenta.plugins.utils.DamageDisplayUtils.MobHealthMode;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.ItemUtils;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.plugins.utils.MessagingUtils;
import com.playmonumenta.plugins.utils.NmsUtils;
import com.playmonumenta.plugins.utils.PacketUtils;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import dev.jorel.commandapi.CommandAPICommand;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

import static com.bergerkiller.generated.net.minecraft.world.entity.DisplayHandle.DATA_VIEW_RANGE;
import static com.bergerkiller.generated.net.minecraft.world.entity.DisplayHandle.TextDisplayHandle.DATA_TEXT;

/*
 * Why aren't we using a better plugin like Citizens or something?
 * Because this works and is funny :suffer:
 * - U5B_
 */
public class CursedListener extends PacketAdapter {
	public CursedListener(Plugin plugin) {
		super(plugin, ListenerPriority.LOW,
			Server.SPAWN_ENTITY,
			Server.ENTITY_DESTROY,
			Server.ENTITY_METADATA,
			Server.ENTITY_EQUIPMENT,
			Server.SCOREBOARD_TEAM,
			Server.MOUNT
		);
	}

	// TODO: remove when we are SURE the memory leak is gone
	public static void register() {
		new CommandAPICommand("fakeplayers")
			.withPermission("monumenta.fakeplayersdebug")
			.withSubcommand(new CommandAPICommand("print")
				.executesPlayer((sender, args) -> {
					sender.sendMessage(Component.text("-FakePlayers-", NamedTextColor.AQUA));
					FakePlayers.entityDataMap.entrySet().stream()
						.map(entry -> {
							EntityData data = entry.getValue();
							UUID uuid = entry.getKey();
							Entity entity = Bukkit.getEntity(uuid);
							boolean unloaded = entity == null || !EntityUtils.isStillLoaded(entity);
							return Component.text("[%s] (uuid: %s, name: %s, skin: %s, visibleTo: %d, trackedBy: %d)".formatted(
								unloaded ? "\uD83D\uDFAB" : "✔",
								uuid,
								entity == null ? "NULL" : entity.name(),
								data.entitySkin,
								data.visibleToPlayers.size(),
								entity != null ? entity.getTrackedBy().size() : 0
							), unloaded ? NamedTextColor.RED : NamedTextColor.GREEN);
						})
						.forEach(sender::sendMessage);
					sender.sendMessage(Component.text("-End-", NamedTextColor.AQUA));
				})
			)
			.withSubcommand(new CommandAPICommand("clear-scarymemoryleak")
				.executesPlayer((sender, args) -> {
					sender.sendMessage(Component.text("Clearing bad stuff in entityDataMap RN!!!", NamedTextColor.RED));
					FakePlayers.entityDataMap.entrySet().removeIf(entry -> {
						EntityData data = entry.getValue();
						Entity entity = Bukkit.getEntity(entry.getKey());
						return entity == null || !EntityUtils.isStillLoaded(entity) || data.visibleToPlayers.isEmpty() || entity.getTrackedBy().isEmpty();
					});
				})
			)
			.register();

		new CommandAPICommand("virtualnametags")
			.withPermission("monumenta.virtualnametagsdebug")
			.withSubcommand(new CommandAPICommand("print")
				.executesPlayer((sender, args) -> {
					sender.sendMessage(Component.text("-Virtual Nametags-", NamedTextColor.AQUA));
					VirtualNametags.nametagDataMap.entrySet().stream()
						.map(entry -> {
							NametagData data = entry.getValue();
							UUID uuid = entry.getKey();
							Entity entity = Bukkit.getEntity(uuid);
							boolean unloaded = entity == null || !EntityUtils.isStillLoaded(entity);
							return Component.text("[%s] (uuid: %s, name: %s, visibleTo: %d, trackedBy: %d)".formatted(
								unloaded ? "\uD83D\uDFAB" : "✔",
								uuid,
								entity == null ? "NULL" : entity.name(),
								data.visibleToPlayers.size(),
								entity != null ? entity.getTrackedBy().size() : 0
							), unloaded ? NamedTextColor.RED : NamedTextColor.GREEN);
						})
						.forEach(sender::sendMessage);
					sender.sendMessage(Component.text("-End-", NamedTextColor.AQUA));
				})
			)
			.withSubcommand(new CommandAPICommand("clear-scarymemoryleak")
				.executesPlayer((sender, args) -> {
					sender.sendMessage(Component.text("Clearing bad stuff in nametagDataMap RN!!!", NamedTextColor.RED));
					VirtualNametags.nametagDataMap.entrySet().removeIf(entry -> {
						NametagData data = entry.getValue();
						Entity entity = Bukkit.getEntity(entry.getKey());
						return entity == null || !EntityUtils.isStillLoaded(entity) || data.visibleToPlayers.isEmpty() || entity.getTrackedBy().isEmpty();
					});
				})
			)
			.register();
	}

	// Humanoid-looking mobs
	// Similar hitboxes to Players, with the exception of Giants (Eldrask)
	public static final Set<EntityType> WHITELISTED_ENTITIES = EnumSet.of(
		EntityType.VILLAGER,
		EntityType.WANDERING_TRADER,
		EntityType.ZOMBIE_VILLAGER
	);
	// TODO: make npc features
	public static final boolean NPCS_ENABLED = false;

	private record EntityData(int ownerId, String fakeName, SkinData entitySkin,
	                          FakePlayerBoss.Parameters params, Set<UUID> visibleToPlayers) {

		public static EntityData of(int id, SkinData entitySkin, FakePlayerBoss.Parameters params) {
			return new EntityData(
				id,
				FakePlayerBoss.convertIdToFakeName(id),
				entitySkin,
				params,
				new HashSet<>()
			);
		}
	}

	private record NametagData(int ownerId,
	                           int textId, UUID textUUID, DataWatcher textDataWatcher,
	                           int interactionId, UUID interactionUUID,
	                           PacketPlayOutEntityMetadataHandle interactionMetaPacket,
	                           Set<UUID> visibleToPlayers, VisibilityState visibilityState,
							   ModifiedNameCache nameCache
							   ) {
		// I may be killed for this
		private static class VisibilityState {
			public boolean mDamaged = false;
			public boolean mHidden = false;
		}

		private static class ModifiedNameCache {
			public double mLastHp = -1;
			public EnumMap<MobHealthMode, ChatText> mText = new EnumMap<>(MobHealthMode.class);

			public ChatText getName(double hpTest, MobHealthMode mode, Supplier<ChatText> nameSupplier) {
				double roundedHp = Math.ceil(hpTest);
				if (Math.abs(mLastHp - roundedHp) > 0.5) {
					mLastHp = roundedHp;
					mText.clear();
				}

				return mText.computeIfAbsent(mode, k -> nameSupplier.get());
			}
		}

		public static NametagData of(int id, TextDisplay nameTag, Interaction interaction) {
			int interactionEntityId = interaction.getEntityId();
			DataWatcher entityDatawatcher = DisplayHandle.TextDisplayHandle.fromBukkit(nameTag).getDataWatcher();
			return new NametagData(
				id,
				nameTag.getEntityId(),
				nameTag.getUniqueId(),
				entityDatawatcher.clone(),
				interactionEntityId,
				interaction.getUniqueId(),
				PacketPlayOutEntityMetadataHandle.createForSpawn(
					interactionEntityId,
					InteractionHandle.fromBukkit(interaction).getDataWatcher()
				),
				new HashSet<>(),
				new VisibilityState(),
				new ModifiedNameCache()
			);
		}
	}

	private static class VirtualNametags {
		public static final Set<UUID> allowedPlayers = new HashSet<>();
		private static final ConcurrentHashMap<UUID, NametagData> nametagDataMap = new ConcurrentHashMap<>();
		private static final ConcurrentHashMap<Integer, UUID> entityIdToUUID = new ConcurrentHashMap<>();
		private static final float NON_DAMAGED_VIEW_RANGE = 3.5f / 64;

		public static NametagData getOrCreateData(LivingEntity entity) {
			entityIdToUUID.put(entity.getEntityId(), entity.getUniqueId());
			return nametagDataMap.computeIfAbsent(entity.getUniqueId(), key -> generateNametagData(entity));
		}

		private static NametagData generateNametagData(LivingEntity entity) {
			float viewRange = entity.isCustomNameVisible() ? 1 : NON_DAMAGED_VIEW_RANGE;
			World world = entity.getWorld();
			TextDisplay nameTag = (TextDisplay) NmsUtils.getVersionAdapter().spawnWorldlessEntity(EntityType.TEXT_DISPLAY, world);
			nameTag.setAlignment(TextDisplay.TextAlignment.CENTER);
			nameTag.text(entity.name());
			nameTag.setInterpolationDuration(0);
			nameTag.setInterpolationDelay(-1);
			nameTag.setBillboard(Billboard.CENTER);
			nameTag.setViewRange(viewRange);
			nameTag.setLineWidth(6767);
			nameTag.setDefaultBackground(false);
			nameTag.setBackgroundColor(Color.fromARGB(0x00000000));
			nameTag.setShadowed(true);

			Interaction interaction = (Interaction) NmsUtils.getVersionAdapter().spawnWorldlessEntity(EntityType.INTERACTION, world);
			interaction.setInteractionHeight(0.34f);
			interaction.setInteractionWidth(0);
			interaction.setResponsive(false);
			interaction.setPose(Pose.SNIFFING);

			return NametagData.of(entity.getEntityId(), nameTag, interaction);
		}

		@Nullable
		private static NametagData getNametagData(UUID entityUUID) {
			return nametagDataMap.get(entityUUID);
		}

		@Nullable
		public static Pair<UUID, NametagData> dataByEntityId(int entityId) {
			@Nullable
			UUID uuid = entityIdToUUID.get(entityId);
			if (uuid == null) {
				return null;
			}
			NametagData data = getNametagData(uuid);
			if (data == null) {
				return null;
			}
			return new Pair<>(uuid, data);
		}

		public static boolean containsForPlayer(UUID playerUuid, UUID entityUUID) {
			NametagData data = nametagDataMap.get(entityUUID);
			return data != null && data.visibleToPlayers.contains(playerUuid);
		}

		public static void removeEntity(UUID entityUUID) {
			@Nullable
			NametagData data = nametagDataMap.remove(entityUUID);
			if (data == null) {
				return;
			}
			entityIdToUUID.remove(data.ownerId);
		}

		public static void removeEntityFromPlayer(UUID playerUuid, UUID entityUUID) {
			@Nullable
			NametagData entityData = nametagDataMap.get(entityUUID);
			if (entityData == null) {
				return;
			}
			entityData.visibleToPlayers.remove(playerUuid);
			// Cleanup entity data when the fake player mob exits the view of all players and eventually unloads
			if (entityData.visibleToPlayers.isEmpty()) {
				removeEntity(entityUUID);
			}
		}


		public static void updateNametag(LivingEntity entity, boolean damaged) {
			@Nullable
			NametagData data = getNametagData(entity.getUniqueId());
			if (data == null) {
				return;
			}
			data.visibilityState.mDamaged |= damaged;

			if (data.visibilityState.mHidden) {
				data.textDataWatcher.set(DATA_VIEW_RANGE, 0.0f);
			} else if (data.visibilityState.mDamaged) {
				data.textDataWatcher.set(DATA_VIEW_RANGE, 1.0f);
			} else {
				data.textDataWatcher.set(DATA_VIEW_RANGE, NON_DAMAGED_VIEW_RANGE);
			}

			for (UUID uuid : data.visibleToPlayers) {
				@Nullable
				Player player = Bukkit.getPlayer(uuid);
				if (player == null) {
					continue;
				}

				DataWatcher dataWatcher = data.textDataWatcher.clone();
				MobHealthMode mode = DamageDisplayUtils.mobHealthMode(player);
				dataWatcher.set(DATA_TEXT, data.nameCache.getName(entity.getHealth(), mode, () ->
					DamageDisplayUtils.getModifiedName(entity, mode)
				));
				PacketPlayOutEntityMetadataHandle packet = PacketPlayOutEntityMetadataHandle.createForChanges(data.textId, dataWatcher);

				PacketUtils.sendPacketNoFilters(player, packet);
			}
		}

		private static boolean playerCanSee(Player player) {
			return allowedPlayers.contains(player.getUniqueId());
		}

		public static boolean shouldSpawnNametag(Player player, Entity entity) {
			if (!EntityUtils.isHostileMob(entity) || EntityUtils.isVirtualMob(entity) || !(entity instanceof LivingEntity le)) {
				return false;
			}
			// Invisibility effect may not have set invisible bit
			if (!le.isInvisible() && !le.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
				return true;
			}
			if (le.getScoreboardTags().contains(DisplayBoss.identityTag)) {
				return true;
			}
			if (GlowingManager.isGlowingForPlayer(le, player)) {
				return true;
			}
			// if no entity equipment, dont show
			@Nullable
			EntityEquipment equipment = le.getEquipment();
			if (equipment == null) {
				return false;
			}
			for (EquipmentSlot slot : EquipmentSlot.values()) {
				if (!ItemUtils.isNullOrAir(equipment.getItem(slot))) {
					return true;
				}
			}
			return false;
		}
	}

	private static class FakePlayers {
		public static final Set<UUID> allowedPlayers = new HashSet<>();
		private static final ConcurrentHashMap<UUID, EntityData> entityDataMap = new ConcurrentHashMap<>();
		private static final ConcurrentHashMap<Integer, UUID> entityIdToUUID = new ConcurrentHashMap<>();

		public static void removeEntityFromPlayer(UUID playerUuid, UUID entityUUID) {
			@Nullable
			EntityData entityData = entityDataMap.get(entityUUID);
			if (entityData == null) {
				return;
			}
			entityData.visibleToPlayers.remove(playerUuid);
			// Cleanup entity data when the fake player mob exits the view of all players and eventually unloads
			if (entityData.visibleToPlayers.isEmpty()) {
				removeEntity(entityUUID);
			}
		}

		public static void removeEntity(UUID entityUUID) {
			@Nullable
			EntityData data = entityDataMap.remove(entityUUID);
			if (data == null) {
				return;
			}
			entityIdToUUID.remove(data.ownerId);
		}

		public static boolean containsForPlayer(UUID playerUuid, UUID entityUUID) {
			EntityData data = entityDataMap.get(entityUUID);
			return data != null && data.visibleToPlayers.contains(playerUuid);
		}

		public static void removePlayer(UUID playerUuid) {
			entityDataMap.entrySet().removeIf(entry -> {
				EntityData data = entry.getValue();
				data.visibleToPlayers.remove(playerUuid);
				return data.visibleToPlayers.isEmpty();
			});
		}

		@Nullable
		private static Pair<UUID, EntityData> dataByEntityId(int entityId) {
			@Nullable
			UUID uuid = entityIdToUUID.get(entityId);
			if (uuid == null) {
				return null;
			}
			EntityData data = getEntityData(uuid);
			if (data == null) {
				return null;
			}
			return new Pair<>(uuid, data);
		}

		public static @Nullable EntityData getOrCreateEntityData(LivingEntity entity) {
			entityIdToUUID.put(entity.getEntityId(), entity.getUniqueId());
			return entityDataMap.computeIfAbsent(entity.getUniqueId(), key -> generateEntityData(entity));
		}

		public static void updateEntityData(LivingEntity entity, @Nullable SkinData newSkin) {
			entityDataMap.compute(entity.getUniqueId(), (id, oldData) -> {
				var data = oldData;
				if (data == null) {
					data = generateEntityData(entity);
					if (data == null) {
						// Someone likely tried updating a non-fake-player
						IllegalArgumentException ex = new IllegalArgumentException("Entity %s is not a fake player!".formatted(MessagingUtils.plainText(entity.name())));
						MMLog.severe("Failed to generate data when updating a fake player skin/name: ", ex);
						return null;
					}
				}
				final FakePlayerBoss.Parameters parameters = BossParameters.getParameters(entity, FakePlayerBoss.identityTag, new FakePlayerBoss.Parameters());

				return new EntityData(
					data.ownerId,
					data.fakeName,
					newSkin == null ? data.entitySkin : newSkin,
					parameters,
					data.visibleToPlayers
				);
			});
		}


		private static @Nullable EntityData generateEntityData(LivingEntity entity) {
			EntityData internal = null;
			if (ScoreboardUtils.checkTag(entity, FakePlayerBoss.identityTag)) {
				// we have to parse parameters here, because this technically gets called BEFORE entityAddToWorldEvent - who thought this was a good idea?
				final FakePlayerBoss.Parameters parameters = BossParameters.getParameters(entity, FakePlayerBoss.identityTag, new FakePlayerBoss.Parameters());
				final SkinData skinData = parameters.SKIN_NAME;
				internal = EntityData.of(entity.getEntityId(), skinData, parameters);
			} else if (NPCS_ENABLED && WHITELISTED_ENTITIES.contains(entity.getType()) && entity.customName() != null) {
				final SkinData skinData = PlayerSkinManager.fetchSkin(entity);
				internal = EntityData.of(entity.getEntityId(), skinData, new FakePlayerBoss.Parameters());
			}
			return internal;

		}

		private static @Nullable EntityData getEntityData(UUID entityUUID) {
			return entityDataMap.get(entityUUID);
		}

		private static boolean playerCanSee(Player player) {
			return allowedPlayers.contains(player.getUniqueId());
		}
	}

	private static final WrappedDataValue ENABLE_SECOND_SKIN_LAYER = new WrappedDataValue(17, Registry.get(Byte.class), (byte) (0x01 | 0x02 | 0x04 | 0x08 | 0x10 | 0x20 | 0x40));
	public static final String FAKE_PLAYERS_PERMISSION = "monumenta.fakeplayers";
	public static final String VIRTUAL_NAMETAG_PERMISSION = "monumenta.virtualnametags";

	@Override
	public void onPacketSending(PacketEvent event) {
		Player player = event.getPlayer();
		// we want to replace the entity type with a player
		// surely nothing will go wrong
		PacketContainer packet = event.getPacket();
		PacketType packetType = event.getPacketType();
		if (packetType.equals(Server.SPAWN_ENTITY)) {
			handleSpawnEntityPacket(event, packet, player);
		} else if (packetType.equals(Server.ENTITY_DESTROY)) {
			handleEntityDestroyPacket(event, packet, player);
		} else if (packetType.equals(Server.ENTITY_METADATA)) {
			rewriteFakePlayerMetadata(event, packet, player);
		} else if (packetType.equals(Server.ENTITY_EQUIPMENT)) {
			handleEntityEquipmentPacket(event, packet, player);
		} else if (packetType.equals(Server.SCOREBOARD_TEAM)) {
			handleTeamPacket(event, packet, player);
		} else if (packetType.equals(Server.MOUNT)) {
			handlePassengerPacket(event, packet, player);
		}
	}

	public void handleSpawnEntityPacket(PacketEvent event, PacketContainer packet, Player player) {
		Entity entity = packet.getEntityModifier(event).readSafely(0);
		if (!(entity instanceof LivingEntity le)) {
			return;
		}
		boolean fakePlayer = false;
		if (FakePlayers.playerCanSee(player)) {
			@Nullable EntityData entityData = FakePlayers.getOrCreateEntityData(le);
			if (entityData != null) {
				fakePlayer = true;
				entityData.visibleToPlayers.add(player.getUniqueId());
				// this must be sent before the fake player spawns in
				event.setPacket(PacketContainer.fromPacket(getSpawnPlayerPacket(entity).getRaw()));
				sendPlayerInfoPacket(player, entity, entityData);
				if (!GlowingManager.isCustomGlowingForPlayer(entity, player)) {
					sendTeamPacket(player, entity, entityData.fakeName);
				}
			}
		}
		if (VirtualNametags.playerCanSee(player)
			&& VirtualNametags.shouldSpawnNametag(player, entity)
			&& (DamageDisplayUtils.mobHealthMode(player) != MobHealthMode.HIDDEN || fakePlayer)
		) {
			// TODO: when moving away from protocollib or when they fix this, change to bundle packet
			NametagData nametagData = VirtualNametags.getOrCreateData(le);
			nametagData.visibleToPlayers.add(player.getUniqueId());
			Bukkit.getScheduler().runTask(Plugin.getInstance(), () -> {
				sendSpawnNametagPacket(player, le, nametagData);
				sendPassengerPacket(player, entity, nametagData);
			});
			if (!fakePlayer && !GlowingManager.isCustomGlowingForPlayer(entity, player)) {
				sendTeamPacket(player, entity, entity.getUniqueId().toString());
			}
		}
	}

	private static void sendPassengerPacket(Player player, Entity entity, NametagData data) {
		PacketHandle interaction = getMountPacket(entity.getEntityId(), entity.getPassengers(), data.interactionId);
		PacketHandle textDisplay = getMountPacket(data.interactionId, List.of(), data.textId);
		PacketUtils.sendPacketNoFilters(player, ClientboundBundlePacketHandle.createNew(List.of(
			interaction.getRaw(),
			textDisplay.getRaw()
		)));
	}

	private static PacketHandle getMountPacket(int entityId, List<Entity> currentPassengers, int passengerId) {
		if (!currentPassengers.isEmpty()) {
			int[] arr = new int[currentPassengers.size() + 1];
			for (int i = 0; i < currentPassengers.size(); i++) {
				arr[i] = currentPassengers.get(i).getEntityId();
			}
			arr[currentPassengers.size()] = passengerId;
			return PacketPlayOutMountHandle.createNew(entityId, arr);
		} else {
			return PacketPlayOutMountHandle.createNew(entityId, new int[]{passengerId});
		}

	}

	private static void handleEntityEquipmentPacket(PacketEvent event, PacketContainer packet, Player player) {
		Entity entity = packet.getEntityModifier(event).readSafely(0);
		if (entity == null || !FakePlayers.containsForPlayer(player.getUniqueId(), entity.getUniqueId())) {
			return;
		}
		EntityData data = FakePlayers.getEntityData(entity.getUniqueId());
		if (data == null || data.params.SHOW_ARMOR) {
			return;
		}
		List<Pair<EnumWrappers.ItemSlot, ItemStack>> items = packet.getSlotStackPairLists().readSafely(0);
		if (items == null) {
			return;
		}
		for (Pair<EnumWrappers.ItemSlot, ItemStack> pair : items) {
			EnumWrappers.ItemSlot itemSlot = pair.getFirst();
			// don't hide mainhand or offhand
			if (itemSlot.equals(EnumWrappers.ItemSlot.MAINHAND) || itemSlot.equals(EnumWrappers.ItemSlot.OFFHAND)) {
				continue;
			}
			pair.setSecond(new ItemStack(Material.AIR));
		}
		packet.getSlotStackPairLists().writeSafely(0, items);
	}

	private static PacketHandle getSpawnPlayerPacket(Entity entity) {
		// create actual player
		// https://minecraft.wiki/w/Java_Edition_protocol/Packets?oldid=2773257#Spawn_Entity
		PacketPlayOutSpawnEntityLivingHandle playerHandle = PacketPlayOutSpawnEntityLivingHandle.createNew();
		playerHandle.setEntityId(entity.getEntityId());
		playerHandle.setEntityUUID(entity.getUniqueId());
		Location loc = entity.getLocation();
		playerHandle.setPosX(loc.getX());
		playerHandle.setPosY(loc.getY());
		playerHandle.setPosZ(loc.getZ());
		playerHandle.setPitch(loc.getPitch());
		playerHandle.setYaw(loc.getYaw());
		playerHandle.setHeadYaw(entity.getYaw());
		Vector velocity = entity.getVelocity();
		playerHandle.setMotX(velocity.getX());
		playerHandle.setMotY(velocity.getY());
		playerHandle.setMotZ(velocity.getZ());
		playerHandle.setCommonEntityType(CommonEntityType.PLAYER);
		return playerHandle;
	}

	private static void sendSpawnNametagPacket(Player player, LivingEntity entity, NametagData data) {
		double x = entity.getX();
		double y = entity.getY() + entity.getHeight() + 0.325;
		double z = entity.getZ();

		PacketPlayOutSpawnEntityHandle interactionHandle = PacketPlayOutSpawnEntityHandle.createNew();
		interactionHandle.setEntityId(data.interactionId);
		interactionHandle.setEntityUUID(data.interactionUUID);
		interactionHandle.setPosX(x);
		interactionHandle.setPosY(y);
		interactionHandle.setPosZ(z);
		interactionHandle.setCommonEntityType(CommonEntityType.byEntityType(EntityType.INTERACTION));

		PacketPlayOutSpawnEntityHandle textHandle = PacketPlayOutSpawnEntityHandle.createNew();
		textHandle.setEntityId(data.textId);
		textHandle.setEntityUUID(data.textUUID);
		textHandle.setPosX(x);
		textHandle.setPosY(y);
		textHandle.setPosZ(z);
		textHandle.setCommonEntityType(CommonEntityType.byEntityType(EntityType.TEXT_DISPLAY));

		DataWatcher dataWatcher = data.textDataWatcher.clone();

		MobHealthMode mode = DamageDisplayUtils.mobHealthMode(player);
		dataWatcher.set(DATA_TEXT, data.nameCache.getName(entity.getHealth(), mode, () ->
			DamageDisplayUtils.getModifiedName(entity, mode)
		));
		PacketPlayOutEntityMetadataHandle textMetaHandle = PacketPlayOutEntityMetadataHandle.createForSpawn(data.textId, dataWatcher);

		ClientboundBundlePacketHandle bundle = ClientboundBundlePacketHandle.createNew(List.of(
			interactionHandle.getRaw(),
			data.interactionMetaPacket.getRaw(),
			textHandle.getRaw(),
			textMetaHandle.getRaw()
		));
		PacketUtils.sendPacketNoFilters(player, bundle);
	}

	@SuppressWarnings("EnumOrdinal")
	private static void rewriteFakePlayerMetadata(PacketEvent event, PacketContainer packet, Player player) {
		Entity entity = packet.getEntityModifier(event).readSafely(0);
		if (entity == null || !FakePlayers.containsForPlayer(player.getUniqueId(), entity.getUniqueId())) {
			return;
		}

		// remove entities that conflict with https://minecraft.wiki/w/Java_Edition_protocol/Entity_metadata?oldid=2769478#Player
		StructureModifier<List<WrappedDataValue>> watchableAccessor = packet.getDataValueCollectionModifier();
		List<WrappedDataValue> metaItems = watchableAccessor.readSafely(0);
		if (metaItems == null || metaItems.isEmpty()) {
			return;
		}

		ListIterator<WrappedDataValue> metaIterator = metaItems.listIterator();
		while (metaIterator.hasNext()) {
			WrappedDataValue metadataItem = metaIterator.next();
			// hardcoded player exceptions
			int index = metadataItem.getIndex();
			Object value = metadataItem.getValue();
			// death pose
			if (index == 6 && value instanceof Enum<?> pose && pose.ordinal() == Pose.DYING.ordinal()) {
				metaIterator.remove();
				continue;
			}
			// Additional hearts
			if (index == 15 && !(value instanceof Float)) {
				metaIterator.remove();
				continue;
			}
			// Score
			if (index == 16 && !(value instanceof Integer)) {
				metaIterator.remove();
				continue;
			}
			// we override this value (skin data)
			if (index == 17) {
				metaIterator.remove();
				continue;
			}
			// mainhand/offhand
			if (index == 18 && !(value instanceof Byte)) {
				metaIterator.remove();
				continue;
			}
			// parrot shoulder nbt
			if ((index == 19 || index == 20) && !(value instanceof NbtCompound)) {
				metaIterator.remove();
				continue;
			}
			if (index > 20) {
				metaIterator.remove();
				continue;
			}
		}
		// set second skin layer to show
		metaIterator.add(ENABLE_SECOND_SKIN_LAYER);
		watchableAccessor.writeSafely(0, metaItems);
		event.setPacket(packet);
	}

	private static void sendPlayerInfoPacket(Player recievingPlayer, Entity entity, EntityData entityData) {
		// create player info packet
		// https://minecraft.wiki/w/Java_Edition_protocol/Packets?oldid=2773257#Player_Info_Update
		PacketContainer playerInfoPacket = new PacketContainer(Server.PLAYER_INFO);
		playerInfoPacket.getModifier().writeDefaults();
		ClientboundPlayerInfoUpdatePacketHandle playerInfoHandle = ClientboundPlayerInfoUpdatePacketHandle.createHandle(playerInfoPacket.getHandle());
		playerInfoHandle.setAction(EnumPlayerInfoActionHandle.ADD_PLAYER);
		// setting the fake player's name to the recievingPlayer's name makes the nametag completely invisible
		// setting the fake player's name to an empty string will show a nametag but it is very subtle (Wynncraft)
		// but we can set this string to anything, as long as it is within the 16 character limit
		GameProfileHandle playerData = GameProfileHandle.createNew(entity.getUniqueId(), entityData.fakeName);
		// use player's current skin
		// playerData.setAllProperties(GameProfileHandle.getForPlayer(recievingPlayer));
		SkinData textureData;
		if (entityData.entitySkin != null) {
			textureData = entityData.entitySkin;
		} else {
			textureData = PlayerSkinManager.fetchSkin(entity);
		}
		PropertyHandle propertyData = PropertyHandle.createNew("textures", textureData.texture(), textureData.signature());
		playerData.putProperty("textures", propertyData);
		playerInfoHandle.setPlayers(List.of(PlayerInfoDataHandle.createNew(playerInfoHandle, playerData, 0, GameMode.ADVENTURE, ChatText.fromMessage(""), false)));
		PacketUtils.sendPacket(recievingPlayer, playerInfoPacket);
	}

	private static void handleEntityDestroyPacket(PacketEvent event, PacketContainer packet, Player player) {
		// https://minecraft.wiki/w/Java_Edition_protocol/Packets?oldid=2773257#Remove_Entities
		PacketPlayOutEntityDestroyHandle entityHandle = PacketPlayOutEntityDestroyHandle.createHandle(packet.getHandle());
		int[] entityIds = entityHandle.getEntityIds();
		// we don't cancel this event, since we want these entities to also be removed on the client

		// Lookup to see if one of the entity ids has a uuid match
		List<UUID> fakePlayerUUIDs = new ArrayList<>(8);
		List<Integer> newIds = new ArrayList<>(Arrays.stream(entityIds).boxed().toList());
		for (int entityId : entityIds) {
			@Nullable
			Pair<UUID, NametagData> nametag = VirtualNametags.dataByEntityId(entityId);
			if (nametag != null) {
				UUID uuid = nametag.getFirst();
				NametagData data = nametag.getSecond();

				newIds.add(data.textId);
				newIds.add(data.interactionId);
				Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
					VirtualNametags.removeEntityFromPlayer(player.getUniqueId(), uuid);
				}, 1);
			}

			@Nullable
			Pair<UUID, EntityData> fakePlayer = FakePlayers.dataByEntityId(entityId);
			if (fakePlayer != null && fakePlayer.getSecond().visibleToPlayers.contains(player.getUniqueId())) {
				UUID uuid = fakePlayer.getFirst();
				fakePlayerUUIDs.add(uuid);

				Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
					FakePlayers.removeEntityFromPlayer(player.getUniqueId(), uuid);
				}, 1);
			}
		}
		if (!fakePlayerUUIDs.isEmpty()) {
			// https://minecraft.wiki/w/Java_Edition_protocol/Packets?oldid=2773257#Player_Info_Remove
			sendPlayerInfoRemovePacket(player, fakePlayerUUIDs);
		}
		if (entityIds.length != newIds.size()) {
			int[] newEntityIds = newIds.stream().mapToInt(i -> i).toArray();
			entityHandle.setMultipleEntityIds(newEntityIds);
		}
		event.setPacket(PacketContainer.fromPacket(entityHandle.getRaw()));
	}

	private static void sendPlayerInfoRemovePacket(Player player, List<UUID> uuids) {
		PacketContainer playerInfoPacket = new PacketContainer(Server.PLAYER_INFO_REMOVE);
		playerInfoPacket.getModifier().writeDefaults();
		// I tried to use BKCommonLib here but it failed to write a list of uuids for some reason
		playerInfoPacket.getLists(Converters.passthrough(UUID.class)).writeSafely(0, uuids);
		PacketUtils.sendPacket(player, playerInfoPacket);
	}

	private static void handleTeamPacket(PacketEvent event, PacketContainer packet, Player player) {
		// https://minecraft.wiki/w/Java_Edition_protocol/Packets#Update_Teams
		var handleOriginal = PacketPlayOutScoreboardTeamHandle.createHandle(packet.getHandle());
		int method = handleOriginal.getMethod();
		if (method == PacketPlayOutScoreboardTeamHandle.METHOD_REMOVE || method == PacketPlayOutScoreboardTeamHandle.METHOD_CHANGE) {
			return;
		}
		Collection<String> names = handleOriginal.getPlayers();
		List<String> newNames = new ArrayList<>(names);
		List<String> altNames = new ArrayList<>();
		ListIterator<String> namesIterator = newNames.listIterator();

		String originalName = handleOriginal.getName();
		boolean hasPlayerVersion = ScoreboardUtils.teamHasPlayerVersion(originalName);
		boolean changed = false;
		while (namesIterator.hasNext()) {
			String name = namesIterator.next();
			if (!name.contains("-")) {
				// It's not a uuid
				continue;
			}
			// if found, change it
			UUID uuid;
			try {
				uuid = UUID.fromString(name);
			} catch (IllegalArgumentException e) {
				MMLog.severe("Did not catch non-uuid in CursedListener teams packet handler", e);
				continue;
			}
			UUID playerUUID = player.getUniqueId();
			@Nullable
			EntityData fakePlayer = FakePlayers.getEntityData(uuid);
			// Shown as a fake player to this player
			@Nullable
			NametagData nametag = VirtualNametags.getNametagData(uuid);

			boolean showsVirtualNametag = nametag != null && nametag.visibleToPlayers.contains(playerUUID);

			if (fakePlayer != null && fakePlayer.visibleToPlayers.contains(playerUUID)) {
				changed = true;
				namesIterator.remove();
				String newName = fakePlayer.fakeName;
				if (showsVirtualNametag && hasPlayerVersion) {
					altNames.add(newName);
				} else {
					namesIterator.add(newName);
				}
			} else if (showsVirtualNametag) {
				changed = true;
				altNames.add(name);
				namesIterator.remove();
			}
		}
		if (changed) {
			handleOriginal.setPlayers(newNames);
			event.setPacket(PacketContainer.fromPacket(handleOriginal.getRaw()));
		}

		if (!altNames.isEmpty() && method != PacketPlayOutScoreboardTeamHandle.METHOD_ADD && hasPlayerVersion) {
			var handleAlt = PacketPlayOutScoreboardTeamHandle.createNew();
			handleAlt.setMethod(handleOriginal.getMethod());
			handleAlt.setName(ScoreboardUtils.toPlayerTeam(originalName));
			handleAlt.setPlayers(altNames);
			PacketUtils.sendPacketNoFilters(player, handleAlt);
		}
	}

	private static void handlePassengerPacket(PacketEvent event, PacketContainer packet, Player player) {
		PacketPlayOutMountHandle handle = PacketPlayOutMountHandle.createHandle(packet.getHandle());
		@Nullable
		Pair<UUID, NametagData> nametag = VirtualNametags.dataByEntityId(handle.getEntityId());
		if (nametag == null) {
			return;
		}
		NametagData data = nametag.getSecond();
		if (!data.visibleToPlayers.contains(player.getUniqueId())) {
			return;
		}
		handle.addMountedEntityId(data.interactionId);
		event.setPacket(PacketContainer.fromPacket(handle.getRaw()));
	}

	// The join packet is sent before the spawn packet :p
	private static void sendTeamPacket(Player player, Entity entity, String newName) {
		Team team = ScoreboardUtils.getEntityTeam(entity);
		if (team != null) {
			String teamName = team.getName();
			PacketPlayOutScoreboardTeamHandle leave = PacketPlayOutScoreboardTeamHandle.createNew();
			leave.setName(teamName);
			leave.setMethod(PacketPlayOutScoreboardTeamHandle.METHOD_LEAVE);
			leave.setPlayers(List.of(entity.getUniqueId().toString()));

			PacketPlayOutScoreboardTeamHandle join = PacketPlayOutScoreboardTeamHandle.createNew();
			String newTeamName = teamName;
			if (ScoreboardUtils.teamHasPlayerVersion(teamName)) {
				newTeamName = ScoreboardUtils.toPlayerTeam(teamName);
			}
			join.setName(newTeamName);
			join.setMethod(PacketPlayOutScoreboardTeamHandle.METHOD_JOIN);
			join.setPlayers(List.of(newName));
			PacketUtils.sendPacketNoFilters(player, ClientboundBundlePacketHandle.createNew(List.of(
				leave.getRaw(),
				join.getRaw()
			)));
		}
	}


	public static void joinPlayer(Player player) {
		if (player.hasPermission(FAKE_PLAYERS_PERMISSION)) {
			FakePlayers.allowedPlayers.add(player.getUniqueId());
		}
		if (player.hasPermission(VIRTUAL_NAMETAG_PERMISSION)) {
			VirtualNametags.allowedPlayers.add(player.getUniqueId());
		}
	}

	/**
	 * Remove cached Fake Player entity ids and uuids on logout
	 * To prevent the server for leaking memory
	 *
	 * @param player - the player to remove data for
	 */
	public static void leavePlayer(Player player) {
		UUID uuid = player.getUniqueId();
		FakePlayers.allowedPlayers.remove(uuid);
		VirtualNametags.allowedPlayers.remove(uuid);
		FakePlayers.removePlayer(uuid);
	}

	/**
	 * Remove cached fake player entity
	 *
	 * @param entityUUID - UUID of the player to remove data for
	 * @param ticks      - Ticks to wait until actually removing the data
	 */
	public static void scheduleRemove(UUID entityUUID, int ticks) {
		Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> FakePlayers.removeEntity(entityUUID), ticks);
	}

	/**
	 * Updates the fake player for Skin changes, entity must be hidden to have the changes show
	 * Note: if the fake player is hidden or unloaded after this method call, this skin change will be lost.
	 * This exists soley because bosstags are annoying
	 *
	 * @param entity  the fake player entity
	 * @param newSkin the new skin
	 */
	public static void updateFakePlayer(LivingEntity entity, @Nullable SkinData newSkin) {
		FakePlayers.updateEntityData(entity, newSkin);
	}

	/**
	 * Sends a metadata packet to change the virtual name packet to these players.
	 * Used because I'm not going to double protocollib the packet
	 *
	 * @param entity  the fake player who owns this name
	 * @param damaged whether this is due to damage being dealt
	 */
	public static void sendNameUpdate(LivingEntity entity, boolean damaged) {
		VirtualNametags.updateNametag(entity, damaged);
	}

	/**
	 * Returns whether this entity has a virtual nametag to the viewer
	 *
	 * @param viewer the player looking at the entity
	 * @param entity the entity being looked at
	 * @return whether it has shown a virtual nametag to this player for this entity
	 */
	public static boolean showsVirtualNametag(Player viewer, Entity entity) {
		UUID viewerUUID = viewer.getUniqueId();
		return VirtualNametags.containsForPlayer(viewerUUID, entity.getUniqueId())
			|| FakePlayers.containsForPlayer(viewerUUID, entity.getUniqueId());
	}

	/**
	 * Hides the virtual nametag from entity if possible
	 *
	 * @param entity - the entity to remove the nametag from
	 */
	public static void hideNametag(Entity entity) {
		if (!(entity instanceof LivingEntity le)) {
			return;
		}
		@Nullable
		NametagData data = VirtualNametags.getNametagData(entity.getUniqueId());
		if (data == null) {
			return;
		}
		data.visibilityState.mHidden = true;
		sendNameUpdate(le, false);
	}

	/**
	 * Shows the virtual nametag from entity if possible to all players tracking the entity
	 *
	 * @param entity - the entity to remove the nametag from
	 */
	public static void showNametag(Entity entity) {
		if (!(entity instanceof LivingEntity le)) {
			return;
		}
		UUID uuid = entity.getUniqueId();
		@Nullable
		NametagData data = VirtualNametags.getNametagData(uuid);
		if (data != null) {
			data.visibilityState.mHidden = false;
			sendNameUpdate(le, false);
			return;
		}

		data = VirtualNametags.getOrCreateData(le);
		for (Player player : le.getTrackedBy()) {
			// copied from handleSpawnEntityPacket
			boolean fakePlayer = FakePlayers.containsForPlayer(player.getUniqueId(), uuid);
			if (!VirtualNametags.playerCanSee(player)
				|| (DamageDisplayUtils.mobHealthMode(player) == MobHealthMode.HIDDEN && !fakePlayer)
			) {
				continue;
			}
			data.visibleToPlayers.add(player.getUniqueId());
			sendSpawnNametagPacket(player, le, data);
			sendPassengerPacket(player, entity, data);
			if (!fakePlayer && !GlowingManager.isCustomGlowingForPlayer(entity, player)) {
				sendTeamPacket(player, entity, uuid.toString());
			}
		}
	}
}
