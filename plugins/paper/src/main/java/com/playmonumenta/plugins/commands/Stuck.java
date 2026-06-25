package com.playmonumenta.plugins.commands;

import com.playmonumenta.common.LocUtil;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.integrations.luckperms.GuildPlotUtils;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.CommandPermission;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class Stuck {
	public static String COMMAND = "stuck";

	public static final Set<String> ALLOWED_SHARDS = Set.of(
		"dev1",
		"playerplots",
		"plots",
		"guildplots"
	);

	public static void register() {
		CommandPermission perms = CommandPermission.fromString("monumenta.stuck");

		new CommandAPICommand(COMMAND)
			.withPermission(perms)
			.executesPlayer((player, args) -> {
				if (!ALLOWED_SHARDS.contains(ServerProperties.getShardName())) {
					player.sendMessage(Component.text("Stuck is not available on this shard, contact a moderator to be unstuck.", NamedTextColor.RED)
						.decoration(TextDecoration.ITALIC, false));
					return;
				}
				player.sendMessage(Component.text("Teleporting in 10 seconds, please stand still!", NamedTextColor.RED)
					.decoration(TextDecoration.ITALIC, false));
				new BukkitRunnable() {
					int mTime = 10;
					final Player mTarget = player;
					final Location mStartLoc = player.getLocation();

					@Override
					public void run() {
						if (mTarget == null || !mTarget.isOnline()) {
							this.cancel();
							return;
						}
						if (LocUtil.notWithinRangeAnyWorld(mTarget.getLocation(), mStartLoc, 2)) {
							mTarget.sendMessage(Component.text("You've moved too far from your original location! Please try again.", NamedTextColor.RED)
								.decoration(TextDecoration.ITALIC, false));
							this.cancel();
							return;
						}
						switch (mTime) {
							case 5:
							case 3:
							case 2:
							case 1:
								mTarget.sendMessage(Component.text("Teleporting in " + mTime + " seconds, please stand still!", NamedTextColor.RED)
									.decoration(TextDecoration.ITALIC, false));
								break;
							case 0:
								World world = mTarget.getWorld();
								if (GuildPlotUtils.isGuildPlot(world)) {
									mTarget.teleport(world.getSpawnLocation());
									GuildPlotUtils.sendGuildPlotHub(mTarget, false);
								} else {
									mTarget.teleport(world.getSpawnLocation(), PlayerTeleportEvent.TeleportCause.COMMAND);
								}
								this.cancel();
								return;
							default:
								// Wait
						}
						mTime--;
					}
				}.runTaskTimer(Plugin.getInstance(), 20, 20);
			})
			.register();
	}
}
