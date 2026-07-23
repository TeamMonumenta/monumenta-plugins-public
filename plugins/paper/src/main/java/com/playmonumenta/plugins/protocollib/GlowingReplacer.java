package com.playmonumenta.plugins.protocollib;

import com.bergerkiller.bukkit.common.wrappers.DataWatcher;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutEntityMetadataHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutScoreboardTeamHandle;
import com.bergerkiller.generated.net.minecraft.world.entity.EntityHandle;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.comphenix.protocol.wrappers.WrappedWatchableObject;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.commands.GlowingCommand;
import com.playmonumenta.plugins.managers.GlowingManager;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

/**
 * Packet listener for selectively disabling the glowing effect
 */
public class GlowingReplacer extends PacketAdapter implements Listener {

	private static final byte GLOWING_BIT = 0b01000000;

	public GlowingReplacer(Plugin plugin) {
		super(plugin, ListenerPriority.NORMAL,
			PacketType.Play.Server.ENTITY_METADATA, PacketType.Play.Server.SCOREBOARD_TEAM);
		Bukkit.getPluginManager().registerEvents(this, plugin);
	}

	@Override
	public void onPacketSending(PacketEvent event) {

		PacketContainer packet = event.getPacket();
		Player player = event.getPlayer();

		if (packet.getType().equals(PacketType.Play.Server.ENTITY_METADATA)) {

			// Entity flags is a byte and is at index 0, see https://wiki.vg/Entity_metadata#Entity
			PacketPlayOutEntityMetadataHandle handle = PacketPlayOutEntityMetadataHandle.createHandle(packet.getHandle());
			if (handle.getMetadataItems().isEmpty()) {
				// No glowing bit is set, so there's nothing to do
				return;
			}
			DataWatcher.PackedItem<Object> firstPackedItem = handle.getMetadataItems().getFirst();
			if (
				firstPackedItem == null ||
					!firstPackedItem.isForKey(EntityHandle.DATA_FLAGS) ||
					!(firstPackedItem.value() instanceof Byte data) ||
					(data & GLOWING_BIT) == 0
			) {
				// No glowing bit is set, so there's nothing to do
				return;
			}

			int playerSettings = ScoreboardUtils.getScoreboardValue(player, GlowingCommand.SCOREBOARD_OBJECTIVE).orElse(0);

			// Check if glowing is disabled for the entity's type.
			if (playerSettings != 0xFFFFFFFF) { // If all glowing is disabled, this check can be skipped.
				Entity entity = packet.getEntityModifier(event).read(0); // NB: this is the first int, not (just) the first entity in the packet.
				if (entity == null || (GlowingCommand.isGlowingEnabled(player, playerSettings, entity) && GlowingManager.isGlowingForPlayer(entity, player))) {
					// If glowing is enabled then there's nothing to do
					return;
				}
			}

			// Finally, unset the glowing bits
			// We need to clone the packet to not affect other players (as the packet is shared between players)
			try {
				packet = packet.deepClone();
			} catch (RuntimeException e) {
				// sometimes, cloning just fails for some reason?
				if (e.getMessage() != null && e.getMessage().startsWith("Unable to clone")) {
					MMLog.warning("Failed to clone packet of type " + packet.getType());
					return;
				}
				throw e;
			}
			handle = PacketPlayOutEntityMetadataHandle.createHandle(packet.getHandle());
			handle.getMetadataItems().set(0, firstPackedItem.cloneWithValue((byte) (data & ~GLOWING_BIT)));
			event.setPacket(packet);

		} else { // SCOREBOARD_TEAM

			// On vanilla team updates, remove any entities with virtual glowing colors from the packet
			PacketPlayOutScoreboardTeamHandle handle = PacketPlayOutScoreboardTeamHandle.createHandle(packet.getHandle());
			List<String> toRemove = new ArrayList<>();
			for (String entry : handle.getPlayers()) {
				if (GlowingManager.getTeamForPlayer(entry, player) != null) {
					toRemove.add(entry);
				}
			}

			if (!toRemove.isEmpty()) {
				ArrayList<String> entries = new ArrayList<>(handle.getPlayers());
				entries.removeAll(toRemove);
				handle.setPlayers(entries);
				if (entries.isEmpty()) {
					event.setCancelled(true);
				}
			}

		}
	}

	public static void resendEntityMetadataFlags(Entity entity, Player player) {
		final PacketContainer packet = new PacketContainer(PacketType.Play.Server.ENTITY_METADATA);
		final WrappedDataWatcher dataWatcher = WrappedDataWatcher.getEntityWatcher(entity);
		final List<WrappedWatchableObject> dataWatcherObjects = dataWatcher.getWatchableObjects();
		if (dataWatcherObjects.isEmpty()) {
			return;
		}
		final WrappedWatchableObject firstWatchedObject = dataWatcherObjects.getFirst();
		if (
			firstWatchedObject.getIndex() != 0 ||
			!(firstWatchedObject.getValue() instanceof Byte)
		) {
			return;
		}
		packet.getIntegers().write(0, entity.getEntityId());
		WrappedDataWatcher.Serializer byteSerializer = WrappedDataWatcher.Registry.get(Byte.class);
		packet.getDataValueCollectionModifier().write(0, List.of(new WrappedDataValue(0, byteSerializer, firstWatchedObject.getValue())));
		ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet, true);
	}
}
