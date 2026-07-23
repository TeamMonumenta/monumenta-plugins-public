package com.playmonumenta.plugins.utils;

import com.playmonumenta.plugins.bosses.bosses.FakePlayerBoss;
import com.playmonumenta.plugins.tracking.TrackingManager;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.Nullable;

public class ScoreboardUtils {
	private static final Set<NamedTextColor> NAMED_TEXT_COLORS = new HashSet<>(16);
	public static final Map<String, NamedTextColor> NAMED_TEXT_COLOR_MAP = new HashMap<>(16);
	public static final Set<String> NON_PLAYER_TEAMS = new HashSet<>(32);

	public static final String PLAYER_PREFIX = "player_";
	public static final String UNPUSHABLE_PREFIX = "unpushable_";

	static {
		NAMED_TEXT_COLORS.add(NamedTextColor.BLACK);
		NAMED_TEXT_COLORS.add(NamedTextColor.DARK_BLUE);
		NAMED_TEXT_COLORS.add(NamedTextColor.DARK_GREEN);
		NAMED_TEXT_COLORS.add(NamedTextColor.DARK_AQUA);
		NAMED_TEXT_COLORS.add(NamedTextColor.DARK_RED);
		NAMED_TEXT_COLORS.add(NamedTextColor.DARK_PURPLE);
		NAMED_TEXT_COLORS.add(NamedTextColor.GOLD);
		NAMED_TEXT_COLORS.add(NamedTextColor.GRAY);
		NAMED_TEXT_COLORS.add(NamedTextColor.DARK_GRAY);
		NAMED_TEXT_COLORS.add(NamedTextColor.BLUE);
		NAMED_TEXT_COLORS.add(NamedTextColor.GREEN);
		NAMED_TEXT_COLORS.add(NamedTextColor.AQUA);
		NAMED_TEXT_COLORS.add(NamedTextColor.RED);
		NAMED_TEXT_COLORS.add(NamedTextColor.LIGHT_PURPLE);
		NAMED_TEXT_COLORS.add(NamedTextColor.YELLOW);
		NAMED_TEXT_COLORS.add(NamedTextColor.WHITE);

		for (NamedTextColor color : NAMED_TEXT_COLORS) {
			String name = color.toString();
			NAMED_TEXT_COLOR_MAP.put(name, color);
			NON_PLAYER_TEAMS.add(name);
			NON_PLAYER_TEAMS.add(UNPUSHABLE_PREFIX + name);
		}
	}

	// Used to be in functions
	public static void createGlobalTeams() {
		for (NamedTextColor color : NAMED_TEXT_COLORS) {
			String name = color.toString();
			getExistingTeamOrCreate(name, team -> {
				team.color(color);
				team.displayName(Component.text(name, color));
			});

			getExistingTeamOrCreate(UNPUSHABLE_PREFIX + name, team -> {
				team.color(color);
				team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
			});

			getExistingTeamOrCreate(PLAYER_PREFIX + name, team -> {
				team.color(color);
				team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
			});

			getExistingTeamOrCreate(PLAYER_PREFIX + UNPUSHABLE_PREFIX + name, team -> {
				team.color(color);
				team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
				team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
			});
		}
		getExistingTeamOrCreate(TrackingManager.UNPUSHABLE_TEAM, team -> {
			team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
		});

		getExistingTeamOrCreate(PLAYER_PREFIX + TrackingManager.UNPUSHABLE_TEAM, team -> {
			team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
			team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
		});

		// ???
		getExistingTeamOrCreate("Vanished", team -> {
			team.displayName(Component.text("Vanished"));
			team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
		});
	}

	public static OptionalInt getScoreboardValue(String scoreHolder, Objective objective) {
		Score score = objective.getScore(scoreHolder);
		if (score.isScoreSet()) {
			return OptionalInt.of(score.getScore());
		}
		return OptionalInt.empty();
	}

	public static OptionalInt getScoreboardValue(String scoreHolder, String objectiveName) {
		OptionalInt scoreValue = OptionalInt.empty();
		Objective objective = Bukkit.getScoreboardManager().getMainScoreboard().getObjective(objectiveName);
		if (objective != null) {
			return getScoreboardValue(scoreHolder, objective);
		}

		return scoreValue;
	}

	public static OptionalInt getScoreboardValue(Entity entity, Objective objective) {
		return getScoreboardValue(getScoreHolderName(entity), objective);
	}

	public static OptionalInt getScoreboardValue(Entity entity, String objectiveName) {
		return getScoreboardValue(getScoreHolderName(entity), objectiveName);
	}

	public static String getScoreHolderName(Entity entity) {
		if (entity instanceof Player) {
			return entity.getName();
		} else {
			return entity.getUniqueId().toString();
		}
	}

	public static String getPacketScoreHolderName(Entity entity) {
		if (entity instanceof Player) {
			return entity.getName();
		} else if (FakePlayerBoss.is(entity)) {
			return FakePlayerBoss.convertIdToFakeName(entity.getEntityId());
		} else {
			return entity.getUniqueId().toString();
		}
	}

	public static void setScoreboardValue(String entryName, String objectiveName, int value) {
		Objective objective = Bukkit.getScoreboardManager().getMainScoreboard().getObjective(objectiveName);
		if (objective != null) {
			Score score = objective.getScore(entryName);
			score.setScore(value);
		}
	}

	public static void setScoreboardValue(Entity entity, String objectiveName, int value) {
		setScoreboardValue(getScoreHolderName(entity), objectiveName, value);
	}

	public static void resetScoreboardValue(String entryName, String objectiveName) {
		Objective objective = Bukkit.getScoreboardManager().getMainScoreboard().getObjective(objectiveName);
		if (objective != null) {
			Score score = objective.getScore(entryName);
			score.resetScore();
		}
	}

	public static void resetScoreboardValue(Entity entity, String objectiveName) {
		resetScoreboardValue(getScoreHolderName(entity), objectiveName);
	}

	public static boolean toggleBinaryScoreboard(Player player, String scoreboard) {
		return toggleBinaryScoreboard(player, scoreboard, 0);
	}

	public static boolean toggleBinaryScoreboard(Player player, String scoreboard, int defaultValue) {
		boolean trueBefore = getScoreboardValue(player, scoreboard).orElse(defaultValue) == 1;
		if (trueBefore) {
			setScoreboardValue(player, scoreboard, 0);
		} else {
			setScoreboardValue(player, scoreboard, 1);
		}
		return !trueBefore;
	}

	public static boolean checkTag(
		Entity entity,
		String tag
	) {
		return entity.getScoreboardTags().contains(tag);
	}

	/**
	 * "Toggles" a tag between being present and being absent
	 *
	 * @return Whether the tag is present after toggling it
	 */
	public static boolean toggleTag(Entity player, String tag) {
		boolean removed = player.getScoreboardTags().remove(tag);
		if (!removed) {
			player.getScoreboardTags().add(tag);
		}
		return !removed;
	}

	public static Team createTeam(String teamName) {
		return Bukkit.getScoreboardManager().getMainScoreboard().registerNewTeam(teamName);
	}

	public static Team createTeam(String teamName, NamedTextColor color) {
		Team team = createTeam(teamName);
		team.color(color);
		return team;
	}

	public static @Nullable Team getExistingTeam(String teamName) {
		return Bukkit.getScoreboardManager().getMainScoreboard().getTeam(teamName);
	}

	public static Team getExistingTeamOrCreate(String teamName) {
		Team team = getExistingTeam(teamName);
		if (team == null) {
			team = createTeam(teamName);
		}
		return team;
	}

	public static Team getExistingTeamOrCreate(String teamName, Consumer<Team> consumer) {
		Team team = getExistingTeam(teamName);
		if (team == null) {
			team = createTeam(teamName);
		}
		consumer.accept(team);
		return team;
	}

	public static Team getExistingTeamOrCreate(String teamName, NamedTextColor color) {
		return getExistingTeamOrCreate(teamName, team -> team.color(color));
	}

	public static @Nullable Team getEntityTeam(Entity entity) {
		return Bukkit.getScoreboardManager().getMainScoreboard().getEntityTeam(entity);
	}

	public static void addEntityToTeam(Entity entity, String teamName) {
		Team team = getExistingTeamOrCreate(teamName);
		team.addEntry(getScoreHolderName(entity));
	}

	public static Team addEntityToTeam(Entity entity, String teamName, NamedTextColor color) {
		Team team = getExistingTeamOrCreate(teamName, color);
		team.addEntry(getScoreHolderName(entity));
		return team;
	}

	public static void modifyTeamColor(String teamName, NamedTextColor color) {
		Team team = getExistingTeam(teamName);
		if (team != null) {
			team.color(color);
		}
	}

	public static void emptyTeam(String teamName) {
		Team team = getExistingTeam(teamName);
		if (team == null) {
			return;
		}
		Set<String> entries = new HashSet<>(team.getEntries());
		for (String entry : entries) {
			team.removeEntry(entry);
		}
	}

	public static int addScore(Entity entity, String objectiveName, int add) {
		int amount = getScoreboardValue(entity, objectiveName).orElse(0);
		int newAmount = amount + add;
		setScoreboardValue(entity, objectiveName, newAmount);
		return newAmount;
	}

	public static Objective createObjective(String name, Component displayName) {
		return Bukkit.getScoreboardManager().getMainScoreboard().registerNewObjective(name, Criteria.DUMMY, displayName);
	}

	public static Objective createObjectiveOnTempScoreboard(String name, Component displayName) {
		return Bukkit.getScoreboardManager().getNewScoreboard().registerNewObjective(name, Criteria.DUMMY, displayName);
	}

	public static void removeScoreboard(String name) {
		Objective objective = Bukkit.getScoreboardManager().getMainScoreboard().getObjective(name);
		if (objective != null) {
			objective.unregister();
		}
	}

	public static void removeEntityToTeam(LivingEntity entity, String teamName) {
		Team team = getExistingTeamOrCreate(teamName);
		team.removeEntry(getScoreHolderName(entity));
	}

	public static String toPlayerTeam(String team) {
		if (team.startsWith(PLAYER_PREFIX)) {
			return team;
		}
		if (team.equals(TrackingManager.UNPUSHABLE_TEAM)) {
			return PLAYER_PREFIX + TrackingManager.UNPUSHABLE_TEAM;
		}
		return PLAYER_PREFIX + team;
	}

	public static boolean teamHasPlayerVersion(String teamName) {
		return NON_PLAYER_TEAMS.contains(teamName) || teamName.equals(TrackingManager.UNPUSHABLE_TEAM);
	}
}
