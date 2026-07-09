package com.playmonumenta.plugins.utils;

import com.bergerkiller.generated.net.minecraft.network.protocol.PacketHandle;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import org.bukkit.entity.Player;

public class PacketUtils {
	public static void sendPacketNoFilters(Player receiver, PacketContainer packet) {
		try {
			ProtocolLibrary.getProtocolManager().sendServerPacket(receiver, packet, false);
		} catch (Exception e) {
			MMLog.severe("Caught exception when sending packet: ", e);
		}
	}

	public static void sendPacketNoFilters(Player receiver, PacketHandle packet) {
		sendPacketNoFilters(receiver, PacketContainer.fromPacket(packet.getRaw()));
	}

	public static void sendPacket(Player receiver, PacketContainer packet) {
		try {
			ProtocolLibrary.getProtocolManager().sendServerPacket(receiver, packet, true);
		} catch (Exception e) {
			MMLog.severe("Caught exception when sending packet: ", e);
		}
	}

	public static void sendPacket(Player receiver, PacketHandle packet) {
		sendPacket(receiver, PacketContainer.fromPacket(packet.getRaw()));
	}
}
