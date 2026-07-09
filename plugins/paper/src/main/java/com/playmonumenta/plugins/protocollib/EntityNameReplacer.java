package com.playmonumenta.plugins.protocollib;

import com.bergerkiller.bukkit.common.wrappers.ChatText;
import com.bergerkiller.bukkit.common.wrappers.DataWatcher;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutEntityMetadataHandle;
import com.bergerkiller.generated.net.minecraft.network.syncher.DataWatcherHandle;
import com.bergerkiller.generated.net.minecraft.world.entity.EntityHandle;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.utils.NmsUtils;
import java.util.List;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Entity;

/**
 * Replaces entities' names with "Grumm" if they have the tag "boss_upside_down" to cause them to be rendered upside-down, without having to give them that name server-side.
 */
public class EntityNameReplacer extends PacketAdapter {
	public EntityNameReplacer(Plugin plugin) {
		super(plugin, PacketType.Play.Server.ENTITY_METADATA);
	}

	@Override
	public void onPacketSending(PacketEvent event) {
		PacketContainer packet = event.getPacket();
		Entity entity = packet.getEntityModifier(event).read(0);
		if (entity != null) {
			Component name;
			if (isUpsideDown(entity)) {
				name = Component.text("Grumm");

				PacketPlayOutEntityMetadataHandle handle = PacketPlayOutEntityMetadataHandle.createHandle(packet.getHandle());
				List<DataWatcher.PackedItem<Object>> metadataItems = handle.getMetadataItems();
				boolean replaced = false;
				for (int i = 0; i < metadataItems.size(); i++) {
					DataWatcher.PackedItem<Object> metadataItem = metadataItems.get(i);
					if (metadataItem.isForKey(EntityHandle.DATA_CUSTOM_NAME)) {
						metadataItems.set(i, metadataItem.cloneWithValue(Optional.of(NmsUtils.getVersionAdapter().toVanillaChatComponent(name))));
						replaced = true;
						break;
					}
				}
				if (!replaced) {
					// BKCommonLib is a warcrime
					DataWatcher dataWatcher = new DataWatcher();
					dataWatcher.set(EntityHandle.DATA_CUSTOM_NAME, ChatText.fromComponent(NmsUtils.getVersionAdapter().toVanillaChatComponent(name)));
					DataWatcherHandle.ItemHandle backingHandle = dataWatcher.getItem(EntityHandle.DATA_CUSTOM_NAME).getBackingHandle();
					metadataItems.add(new DataWatcher.Item<>(backingHandle).pack());
				}
			}
		}
	}

	public static boolean isUpsideDown(Entity entity) {
		return entity.getScoreboardTags().contains("boss_upside_down");
	}
}
