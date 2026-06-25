package com.playmonumenta.plugins.integrations.luckperms;

import com.playmonumenta.plugins.Plugin;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.luckperms.api.model.data.NodeMap;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.luckperms.api.node.types.InheritanceNode;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.Nullable;

public enum GuildAccessLevel {
	FOUNDER("founder", "founder", "Founder", 500),
	MANAGER("manager", "manager", "Manager", 400),
	MEMBER("member", "member", "Member", 300),
	GUEST("guest", "guest", "Guest", 200),
	PUBLIC("none", "kick", "Not in Guild", 100),
	BLOCKED("blocked", "block", "Blocked", 10000),
	;

	public final String mId;
	public final String mArgument;
	public final String mLabel;
	public final int mWeight;

	GuildAccessLevel(String id, String argument, String label, int weight) {
		mId = id;
		mArgument = argument;
		mLabel = label;
		mWeight = weight;
	}

	public static GuildAccessLevel byGroup(Group group) {
		return byGroup(group.getName());
	}

	public static GuildAccessLevel byGroup(String group) {
		String[] idParts = group.split("\\.");
		if (idParts.length == 0) {
			return PUBLIC;
		}
		if (idParts.length > 2 && "invite".equals(idParts[idParts.length - 2])) {
			return PUBLIC;
		}
		return byId(idParts[idParts.length - 1]);
	}

	public static GuildAccessLevel byId(String id) {
		for (GuildAccessLevel level : values()) {
			if (level.mId.equals(id)) {
				return level;
			}
		}
		return PUBLIC;
	}

	public String groupNameFromRoot(Group guildRoot) {
		return groupNameFromRoot(guildRoot.getName());
	}

	public String groupNameFromRoot(String guildRoot) {
		return guildRoot + "." + mId;
	}

	public @Nullable Group getLoadedGroupFromRoot(Group guildRoot) {
		return getLoadedGroupFromRoot(guildRoot.getName());
	}

	public @Nullable Group getLoadedGroupFromRoot(String guildRoot) {
		return LuckPermsIntegration.getGroup(groupNameFromRoot(guildRoot));
	}

	public CompletableFuture<Optional<Group>> loadGroupFromRoot(Group guildRoot) {
		return loadGroupFromRoot(guildRoot.getName());
	}

	public CompletableFuture<Optional<Group>> loadGroupFromRoot(String guildRoot) {
		return LuckPermsIntegration.loadGroup(groupNameFromRoot(guildRoot));
	}

	/**
	 * Updates the access level of a player for a guild
	 *
	 * @param target      The player whose access level is being updated
	 * @param guild       The guild for which that player's access level is being updated
	 * @param targetLevel The desired access level for that player in that guild
	 * @return A future for the User object for the target user
	 */
	public static CompletableFuture<User> setAccessLevel(User target, Group guild, GuildAccessLevel targetLevel) {
		CompletableFuture<User> future = new CompletableFuture<>();

		Group root = LuckPermsIntegration.getGuildRoot(guild);
		if (root == null) {
			future.completeExceptionally(new Exception("Provided group is not a valid guild!"));
			return future;
		}
		String rootIdWithSeparator = root.getName() + ".";

		Bukkit.getScheduler().runTaskAsynchronously(Plugin.getInstance(), () -> {
			try {
				NodeMap targetData = target.data();
				for (Node node : targetData.toCollection()) {
					if (!(node instanceof InheritanceNode inheritanceNode)) {
						continue;
					}

					if (inheritanceNode.getGroupName().startsWith(rootIdWithSeparator)) {
						GuildAccessLevel foundAccessLevel = byGroup(inheritanceNode.getGroupName());
						if (!PUBLIC.equals(foundAccessLevel)) {
							targetData.remove(inheritanceNode);
							for (GuildPermission guildPermission : GuildPermission.values()) {
								guildPermission.setExplicitPermission(guild, target, null).join();
							}
						}
					}
				}

				if (PUBLIC.equals(targetLevel)) {
					LuckPermsIntegration.pushUserUpdate(target);
					future.complete(target);
					return;
				}

				Group targetGroup = targetLevel.loadGroupFromRoot(guild).join().orElse(null);
				if (targetGroup == null) {
					throw new Exception("Could not get " + targetLevel.mId + " for guild " + guild.getName());
				}
				targetData.add(InheritanceNode.builder().group(targetGroup).build());
				LuckPermsIntegration.pushUserUpdate(target);
				future.complete(target);
			} catch (Throwable ex) {
				future.completeExceptionally(ex);
			}
		});

		return future;
	}
}
