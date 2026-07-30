package com.playmonumenta.plugins.protocollib;

import com.bergerkiller.generated.net.minecraft.network.protocol.game.ClientboundBundlePacketHandle;
import com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutScoreboardTeamHandle;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.utils.PacketUtils;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutScoreboardTeamHandle.METHOD_JOIN;
import static com.bergerkiller.generated.net.minecraft.network.protocol.game.PacketPlayOutScoreboardTeamHandle.METHOD_LEAVE;
import static com.playmonumenta.plugins.tracking.TrackingManager.UNPUSHABLE_TEAM;
import static com.playmonumenta.plugins.utils.ScoreboardUtils.PLAYER_PREFIX;
import static com.playmonumenta.plugins.utils.ScoreboardUtils.UNPUSHABLE_PREFIX;

public class VirtualTeamManager extends PacketAdapter {
	public static final String PLAYER_TOKEN = PLAYER_PREFIX.substring(0, PLAYER_PREFIX.length() - 1);
	public static final String UNPUSHABLE_TOKEN = UNPUSHABLE_PREFIX.substring(0, UNPUSHABLE_PREFIX.length() - 1);

	public record TeamInfo(@Nullable NamedTextColor color, boolean hideNametag, boolean unpushable) {
		private static final TeamInfo DEFAULT = new TeamInfo(null, false, false);

		public TeamInfo withColor(@Nullable NamedTextColor to) {
			if (Objects.equals(to, color)) {
				return this;
			}
			return new TeamInfo(to, hideNametag, unpushable);
		}

		public TeamInfo withNametagHidden(boolean to) {
			if (to == hideNametag) {
				return this;
			}
			return new TeamInfo(color, to, unpushable);
		}

		public TeamInfo withUnpushable(boolean to) {
			if (unpushable == to) {
				return this;
			}
			return new TeamInfo(color, to, unpushable);
		}

		public static TeamInfo fromTeam(@Nullable Team team) {
			if (team == null) {
				return DEFAULT;
			}

			@Nullable
			NamedTextColor color = team.hasColor() ? NamedTextColor.nearestTo(team.color()) : null;
			boolean unpushable = team.getOption(Team.Option.COLLISION_RULE) == Team.OptionStatus.NEVER;
			boolean hideNametag = team.getOption(Team.Option.NAME_TAG_VISIBILITY) == Team.OptionStatus.NEVER;

			return new TeamInfo(color, hideNametag, unpushable);
		}

		@Override
		public @NotNull String toString() {
			if (color != null) {
				return (hideNametag ? PLAYER_PREFIX : "") +
					(unpushable ? UNPUSHABLE_PREFIX : "") +
					color;
			} else if (unpushable) {
				return (hideNametag ? PLAYER_PREFIX : "") + UNPUSHABLE_TEAM;
			}
			return (hideNametag ? PLAYER_PREFIX : "") + "white";
		}
	}

	public enum TeamPriority {
		GLOWING_MANAGER,
		CURSED_ADAPTER,
	}

	// the assumption here is that the thing that calls these methods removes the team infos properly
	private static class TeamMap {
		private final Map<String, EnumMap<TeamPriority, TeamInfo>> mScoreHolderMap = new HashMap<>(20);

		@Nullable
		public TeamInfo get(String scoreHolderName) {
			EnumMap<TeamPriority, TeamInfo> map = mScoreHolderMap.get(scoreHolderName);
			if (map == null) {
				return null;
			}
			Collection<TeamInfo> values = map.values();
			if (values.isEmpty()) {
				return null;
			}

			// good thing n < 10
			@Nullable
			TeamInfo ans = null;
			for (TeamInfo teamInfo : values) {
				ans = teamInfo;
			}
			return ans;
		}

		@Nullable
		public Map.Entry<TeamPriority, TeamInfo> getEntry(String scoreHolderName) {
			EnumMap<TeamPriority, TeamInfo> map = mScoreHolderMap.get(scoreHolderName);
			if (map == null) {
				return null;
			}
			Set<Map.Entry<TeamPriority, TeamInfo>> entries = map.entrySet();
			if (entries.isEmpty()) {
				return null;
			}
			// good thing n < 10
			@Nullable
			Map.Entry<TeamPriority, TeamInfo> ans = null;
			for (Map.Entry<TeamPriority, TeamInfo> entry : entries) {
				ans = entry;
			}
			return ans;
		}

		public void put(String scoreHolderName, TeamPriority priority, TeamInfo info) {
			mScoreHolderMap.computeIfAbsent(scoreHolderName, k ->
				new EnumMap<>(TeamPriority.class)
			).put(priority, info);
		}

		@Nullable
		public TeamInfo remove(String scoreHolderName, TeamPriority priority) {
			EnumMap<TeamPriority, TeamInfo> map = mScoreHolderMap.get(scoreHolderName);
			if (map == null) {
				return null;
			}
			return map.remove(priority);
		}
	}

	private static final HashMap<UUID, TeamMap> virtualTeamMap = new HashMap<>(10);

	public VirtualTeamManager(Plugin plugin) {
		super(plugin, ListenerPriority.HIGHEST, PacketType.Play.Server.SCOREBOARD_TEAM);
	}

	private static TeamMap getOrCreateData(Player player) {
		return virtualTeamMap.computeIfAbsent(player.getUniqueId(), k -> new TeamMap());
	}

	@Nullable
	private static TeamMap getData(Player player) {
		return virtualTeamMap.get(player.getUniqueId());
	}

	public static void removeDataSilent(Player player) {
		virtualTeamMap.remove(player.getUniqueId());
	}

	@Override
	public void onPacketSending(PacketEvent event) {
		PacketContainer packet = event.getPacket();
		Player player = event.getPlayer();

		TeamMap data = getData(player);
		if (data == null) {
			return;
		}
		var handle = PacketPlayOutScoreboardTeamHandle.createHandle(packet.getHandle());
		int method = handle.getMethod();
		if (method != METHOD_JOIN && method != METHOD_LEAVE) {
			return;
		}

		String teamName = handle.getName();
		@Nullable
		Team existingTeam = ScoreboardUtils.getExistingTeam(teamName);
		Collection<String> players = handle.getPlayers();
		List<String> newPlayers = new ArrayList<>(players.size());
		// map of team name to scoreHolderName
		Multimap<String, String> altTeams = HashMultimap.create(3, 4);

		for (String scoreHolderName : players) {
			if (scoreHolderName.contains("-")) {
				UUID uuid = UUID.fromString(scoreHolderName);
				@Nullable
				String newName = CursedListener.fakePlayerName(player, uuid);
				if (newName != null) {
					scoreHolderName = newName;
				}
			}
			Map.Entry<TeamPriority, TeamInfo> entry = data.getEntry(scoreHolderName);

			if (entry == null) {
				newPlayers.add(scoreHolderName);
				continue;
			}
			// unfortunate spaghetti code I will have to just accept
			if (entry.getKey() == TeamPriority.CURSED_ADAPTER) {
				entry.setValue(TeamInfo.fromTeam(existingTeam).withNametagHidden(true));
			}

			altTeams.put(entry.getValue().toString(), scoreHolderName);
		}
		if (newPlayers.isEmpty()) {
			event.setCancelled(true);
		} else {
			handle.setPlayers(newPlayers);
			event.setPacket(PacketContainer.fromPacket(handle.getRaw()));
		}

		for (String team : altTeams.keySet()) {
			Collection<String> scoreHolders = altTeams.get(team);
			var altHandle = PacketPlayOutScoreboardTeamHandle.createNew();
			altHandle.setName(team);
			altHandle.setMethod(method);
			altHandle.setPlayers(scoreHolders);
			PacketUtils.sendPacketNoFilters(player, altHandle);
		}
	}

	/**
	 * Send a team packet to the player if necessary
	 *
	 * @param player   the player to update
	 * @param entity   the entity to update
	 * @param teamFunc the modifications to apply to the team
	 */
	public static void updateVirtualTeam(Player player, Entity entity, TeamPriority priority, Function<TeamInfo, TeamInfo> teamFunc) {
		TeamMap data = getOrCreateData(player);
		if (data == null) {
			return;
		}
		String scoreHolderName = ScoreboardUtils.getPacketScoreHolderName(entity);
		Map.Entry<TeamPriority, TeamInfo> existing = data.getEntry(scoreHolderName);
		// don't override virtual team of higher priority
		if (existing != null && existing.getKey().compareTo(priority) < 0) {
			return;
		}
		Team entityTeam = ScoreboardUtils.getEntityTeam(entity);
		TeamInfo currentTeam = existing == null ? TeamInfo.fromTeam(entityTeam) : existing.getValue();
		TeamInfo newTeam = teamFunc.apply(currentTeam);
		if (newTeam.equals(currentTeam)) {
			return;
		}

		List<Object> packets = new ArrayList<>(2);
		boolean sendLeave = existing != null || entityTeam != null;
		if (sendLeave) {
			var leave = PacketPlayOutScoreboardTeamHandle.createNew();
			leave.setName(currentTeam.toString());
			leave.setMethod(METHOD_LEAVE);
			// Remove the ENTITY!
			leave.setPlayers(List.of(scoreHolderName));
			packets.add(leave.getRaw());
		}

		var join = PacketPlayOutScoreboardTeamHandle.createNew();
		join.setName(newTeam.toString());
		join.setMethod(METHOD_JOIN);
		join.setPlayers(List.of(scoreHolderName));
		data.put(scoreHolderName, priority, newTeam);
		packets.add(join.getRaw());

		PacketUtils.sendPacketNoFilters(player, sendLeave ? ClientboundBundlePacketHandle.createNew(packets) : join);
	}

	/**
	 * Same as above but for use right after spawn instead
	 *
	 * @param player   the player to update
	 * @param entity   the entity to update
	 * @param teamFunc the modifications to apply to the team
	 */
	public static void onSpawnUpdateVirtualTeam(Player player, Entity entity, Function<TeamInfo, TeamInfo> teamFunc) {
		TeamMap data = getOrCreateData(player);
		if (data == null) {
			return;
		}
		String newScoreHolder = ScoreboardUtils.getPacketScoreHolderName(entity);
		@Nullable
		Map.Entry<TeamPriority, TeamInfo> existing = data.getEntry(newScoreHolder);
		// don't override virtual team of higher priority
		if (existing != null && existing.getKey().compareTo(TeamPriority.CURSED_ADAPTER) < 0) {
			return;
		}
		// fake players' uuid have to be removed from team
		String oldScoreHolder = ScoreboardUtils.getScoreHolderName(entity);

		Team currentTeam = ScoreboardUtils.getEntityTeam(entity);
		TeamInfo virtualCurrentTeam = TeamInfo.fromTeam(currentTeam);
		TeamInfo newTeam = teamFunc.apply(virtualCurrentTeam);

		var join = PacketPlayOutScoreboardTeamHandle.createNew();
		join.setName(newTeam.toString());
		join.setMethod(METHOD_JOIN);
		join.setPlayers(List.of(newScoreHolder));
		data.put(newScoreHolder, TeamPriority.CURSED_ADAPTER, newTeam);

		if (currentTeam == null) {
			PacketUtils.sendPacketNoFilters(player, join);
			return;
		}

		var leave = PacketPlayOutScoreboardTeamHandle.createNew();
		leave.setName(currentTeam.getName());
		leave.setMethod(METHOD_LEAVE);
		leave.setPlayers(List.of(oldScoreHolder));

		PacketUtils.sendPacketNoFilters(player, ClientboundBundlePacketHandle.createNew(List.of(
			leave.getRaw(),
			join.getRaw()
		)));
	}

	public static void leaveVirtualTeam(Player player, Entity entity, TeamPriority priority) {
		TeamMap data = getData(player);
		if (data == null) {
			return;
		}
		String scoreHolderName = ScoreboardUtils.getPacketScoreHolderName(entity);
		@Nullable
		VirtualTeamManager.TeamInfo leftTeam = data.remove(scoreHolderName, priority);
		if (leftTeam == null) {
			return;
		}
		var leave = PacketPlayOutScoreboardTeamHandle.createNew();
		leave.setName(leftTeam.toString());
		leave.setMethod(METHOD_LEAVE);
		leave.setPlayers(List.of(scoreHolderName));

		@Nullable
		TeamInfo newVirtualTeam = data.get(scoreHolderName);
		@Nullable
		Team team = ScoreboardUtils.getEntityTeam(entity);
		String newTeamName;

		if (newVirtualTeam != null) {
			newTeamName = newVirtualTeam.toString();
		} else if (team != null) {
			newTeamName = team.getName();
		} else {
			PacketUtils.sendPacketNoFilters(player, leave);
			return;
		}
		var join = PacketPlayOutScoreboardTeamHandle.createNew();
		join.setName(newTeamName);
		join.setMethod(METHOD_JOIN);
		join.setPlayers(List.of(scoreHolderName));

		PacketUtils.sendPacketNoFilters(player, ClientboundBundlePacketHandle.createNew(List.of(
			leave.getRaw(),
			join.getRaw()
		)));
	}
}
