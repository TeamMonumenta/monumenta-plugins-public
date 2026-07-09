package com.playmonumenta.plugins.displays;

import com.bergerkiller.bukkit.common.entity.CommonEntityType;
import com.bergerkiller.bukkit.common.wrappers.DataWatcher;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.ClientboundBundlePacketHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutEntityDestroyHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutEntityMetadataHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutSpawnEntityHandle;
import com.bergerkiller.generated.net.minecraft.world.entity.DisplayHandle;
import com.comphenix.protocol.events.PacketContainer;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.particle.ParticleCategory;
import com.playmonumenta.plugins.particle.ParticleManager;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.plugins.utils.NmsUtils;
import com.playmonumenta.plugins.utils.PacketUtils;
import com.playmonumenta.plugins.utils.PlayerUtils;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class VirtualDisplay<T extends Display> {
	private final Plugin mPlugin;
	// <Duration, Action>
	private final ArrayList<IntObjectPair<Consumer<T>>> mFrames;
	private Consumer<T> mInit;
	private final Class<T> mClazz;

	public VirtualDisplay(Class<T> clazz, Consumer<T> init) {
		mPlugin = Plugin.getInstance();
		mFrames = new ArrayList<>();
		mInit = init;
		mClazz = clazz;
	}

	public VirtualDisplay<T> delay(int duration) {
		mFrames.add(IntObjectPair.of(duration, ignored -> {
		}));
		return this;
	}

	public VirtualDisplay<T> init(Consumer<T> action) {
		mInit = action;
		return this;
	}

	public VirtualDisplay<T> frame(int duration, Consumer<T> action) {
		mFrames.add(IntObjectPair.of(duration, action.andThen(display -> {
			display.setInterpolationDuration(duration);
			display.setInterpolationDelay(-1);
		})));
		return this;
	}

	public VirtualDisplay<T> frame(int duration, int interpolationDuration, Consumer<T> action) {
		mFrames.add(IntObjectPair.of(duration, action.andThen(display -> {
			display.setInterpolationDuration(interpolationDuration);
			display.setInterpolationDelay(-1);
		})));
		return this;
	}

	public VirtualDisplay<T> play(ParticleCategory category, Location loc) {
		List<Player> players = new ArrayList<>();
		for (Player player : PlayerUtils.playersInRange(loc, 128, true, true)) {
			if (ParticleManager.getParticleMultiplier(player, category) > 0) {
				players.add(player);
			}
		}
		return play(players, loc);
	}

	public VirtualDisplay<T> play(Player player, Location loc) {
		return play(List.of(player), loc);
	}

	@SuppressWarnings("unchecked")
	public VirtualDisplay<T> play(Collection<Player> players, Location loc) {
		World world = loc.getWorld();
		Entity entity = NmsUtils.getVersionAdapter().spawnWorldlessEntity(mClazz, world);
		if (!mClazz.isInstance(entity)) {
			throw new IllegalArgumentException("What? expected entity of type %s, got %s".formatted(mClazz.getSimpleName(), entity.getClass().getSimpleName()));
		}
		T display = (T) entity;
		if (mFrames.isEmpty()) {
			MMLog.severe("Empty Virtual Display animation!", new IllegalArgumentException());
			return this;
		}
		PacketPlayOutSpawnEntityHandle spawnPacket = PacketPlayOutSpawnEntityHandle.createNew();
		spawnPacket.setCommonEntityType(CommonEntityType.byEntity(entity));
		spawnPacket.setEntityId(display.getEntityId());
		spawnPacket.setEntityUUID(display.getUniqueId());
		spawnPacket.setPosX(loc.x());
		spawnPacket.setPosY(loc.y());
		spawnPacket.setPosZ(loc.z());
		spawnPacket.setMotX(0);
		spawnPacket.setMotY(0);
		spawnPacket.setMotZ(0);
		spawnPacket.setYaw(loc.getYaw());
		spawnPacket.setPitch(loc.getPitch());

		mInit.accept(display);
		DataWatcher dataWatcher = DisplayHandle.TextDisplayHandle.fromBukkit(display).getDataWatcher();
		PacketPlayOutEntityMetadataHandle metadataPacket = PacketPlayOutEntityMetadataHandle.createForSpawn(
			display.getEntityId(),
			dataWatcher
		);

		for (Player player : players) {
			PacketUtils.sendPacketNoFilters(player, ClientboundBundlePacketHandle.createNew(List.of(
				spawnPacket.getRaw(),
				metadataPacket.getRaw()
			)));
		}

		// after each iteration, should be the time that those frames take to finish
		int workingDelay = 0;
		for (IntObjectPair<Consumer<T>> frame : mFrames) {
			frame.second().accept(display);
			PacketPlayOutEntityMetadataHandle frameMetadata = PacketPlayOutEntityMetadataHandle.createForChanges(
				display.getEntityId(),
				dataWatcher
			);

			Bukkit.getScheduler().runTaskLater(mPlugin, () -> {
				for (Player player : players) {
					if (!player.isOnline() || !player.getWorld().equals(world)) {
						return;
					}
					PacketUtils.sendPacketNoFilters(player, frameMetadata);
				}
			}, workingDelay);

			workingDelay += frame.firstInt();
		}

		PacketContainer destroyPacket = PacketContainer.fromPacket(
			PacketPlayOutEntityDestroyHandle.createNewSingle(display.getEntityId()).getRaw()
		);
		for (Player player : players) {
			Bukkit.getScheduler().runTaskLater(mPlugin, () -> PacketUtils.sendPacketNoFilters(player, destroyPacket), workingDelay);
		}

		return this;
	}
}
