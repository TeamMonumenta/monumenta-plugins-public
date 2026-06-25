package com.playmonumenta.plugins.integrations.luckperms.listeners;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.integrations.luckperms.LuckPermsIntegration;
import com.playmonumenta.plugins.integrations.luckperms.OffDutyCommand;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentSkipListSet;
import net.luckperms.api.event.EventBus;
import net.luckperms.api.event.node.NodeAddEvent;
import net.luckperms.api.event.node.NodeRemoveEvent;
import net.luckperms.api.event.sync.PostSyncEvent;
import net.luckperms.api.event.user.UserLoadEvent;
import net.luckperms.api.model.PermissionHolder;
import net.luckperms.api.model.data.NodeMap;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.luckperms.api.node.types.InheritanceNode;
import net.luckperms.api.node.types.PermissionNode;
import net.luckperms.api.query.QueryOptions;
import org.bukkit.Bukkit;

import static com.playmonumenta.plugins.integrations.luckperms.LuckPermsIntegration.getLoadedUsers;

public class UnsetOffDuty {
	private static final String MOD_GROUP_NAME = "mod";

	private static final Set<UUID> mLocalModPlusUsers = new ConcurrentSkipListSet<>();

	@SuppressWarnings("resource")
	public static void registerLuckPermsEvents(Plugin plugin, EventBus eventBus) {
		// Permissions updated from this shard
		eventBus.subscribe(plugin, NodeAddEvent.class, UnsetOffDuty::nodeAddEvent);
		eventBus.subscribe(plugin, NodeRemoveEvent.class, UnsetOffDuty::nodeRemoveEvent);

		// Permissions updated from other shard
		eventBus.subscribe(plugin, PostSyncEvent.class, UnsetOffDuty::postSyncEvent);
		eventBus.subscribe(plugin, UserLoadEvent.class, UnsetOffDuty::userLoadEvent);
	}

	public static void nodeAddEvent(NodeAddEvent event) {
		PermissionHolder holder = event.getTarget();
		if (
			!(holder instanceof User user) ||
			mLocalModPlusUsers.contains(user.getUniqueId())
		) {
			return;
		}

		Node node = event.getNode();
		if (!(node instanceof InheritanceNode)) {
			return;
		}

		if (isModerator(user)) {
			mLocalModPlusUsers.add(user.getUniqueId());
		}
	}

	public static void nodeRemoveEvent(NodeRemoveEvent event) {
		PermissionHolder holder = event.getTarget();
		if (
			!(holder instanceof User user) ||
			!mLocalModPlusUsers.contains(user.getUniqueId())
		) {
			return;
		}

		Node node = event.getNode();
		if (!(node instanceof InheritanceNode)) {
			return;
		}

		if (!isModerator(user)) {
			unsetOffDuty(user);
			mLocalModPlusUsers.remove(user.getUniqueId());
		}
	}

	public static void postSyncEvent(PostSyncEvent event) {
		anyPostSyncEvent();
	}

	public static void userLoadEvent(UserLoadEvent event) {
		anyPostSyncEvent();
	}

	public static void anyPostSyncEvent() {
		for (User user : getLoadedUsers()) {
			if (mLocalModPlusUsers.contains(user.getUniqueId())) {
				// User was locally registered as a moderator
				if (!isModerator(user)) {
					unsetOffDuty(user);
					mLocalModPlusUsers.remove(user.getUniqueId());
				}
			} else {
				// User was not locally registered as a moderator
				if (isModerator(user)) {
					mLocalModPlusUsers.add(user.getUniqueId());
				}
			}
		}
	}

	private static boolean isModerator(User user) {
		return user
			.getInheritedGroups(QueryOptions.nonContextual()).stream()
			.anyMatch(group -> MOD_GROUP_NAME.equals(group.getName()));
	}

	private static void unsetOffDuty(User user) {
		Bukkit.getScheduler().runTaskAsynchronously(Plugin.getInstance(), () -> {
			NodeMap userData = user.data();
			Node permEnabledNode = PermissionNode.builder().permission(OffDutyCommand.ON_DUTY_PERM_STRING).build();
			Node permDisabledNode = permEnabledNode.toBuilder().value(false).build();
			userData.remove(permEnabledNode);
			userData.remove(permDisabledNode);
			LuckPermsIntegration.pushUserUpdate(user);
		});
	}
}
