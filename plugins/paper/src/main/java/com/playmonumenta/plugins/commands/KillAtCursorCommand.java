package com.playmonumenta.plugins.commands;

import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.managers.GlowingManager;
import com.playmonumenta.plugins.managers.GlowingManager.ActiveGlowingEffect;
import com.playmonumenta.plugins.particle.PPCircle;
import com.playmonumenta.plugins.particle.ParticleCategory;
import com.playmonumenta.plugins.utils.LocationUtils;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.CommandPermission;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class KillAtCursorCommand {
	private static final int PRIME_DURATION = 10 * Constants.TICKS_PER_SECOND;
	private static final String COMMAND = "killatcursor";
	private static final Map<UUID, PrimedKill> playerKillMap = new HashMap<>();

	private record PrimedKill(UUID enemyUUID, int primedTick, @Nullable ActiveGlowingEffect glowingEffect) {
	}

	public static void register() {
		new CommandAPICommand(COMMAND)
			.withPermission(CommandPermission.OP)
			.withSubcommand(new CommandAPICommand("doit")
				.executesPlayer((sender, args) -> {
					UUID playerUUID = sender.getUniqueId();
					removeExpiredKill(playerUUID);
					@Nullable
					PrimedKill primedKill = playerKillMap.remove(playerUUID);
					if (primedKill == null) {
						sender.sendMessage(Component.text("You haven't primed your kill command!", NamedTextColor.RED));
						return;
					}
					@Nullable
					Entity entity = Bukkit.getEntity(primedKill.enemyUUID);
					if (entity == null || !entity.isValid()) {
						sender.sendMessage(Component.text("Target is no longer valid!", NamedTextColor.RED));
						return;
					}
					for (Player player : sender.getWorld().getPlayers()) {
						GameMode gameMode = player.getGameMode();
						if (gameMode == GameMode.CREATIVE || gameMode == GameMode.SPECTATOR) {
							player.sendMessage(Component.empty()
								.append(sender.name().hoverEvent(sender))
								.append(Component.text(" killed ", NamedTextColor.RED))
								.append(entity.name().hoverEvent(entity))
							);
						}
					}

					if (entity instanceof Damageable damageable) {
						damageable.setHealth(0);
					} else {
						entity.remove();
					}
				}))
			.withSubcommand(new CommandAPICommand("cancel")
				.executesPlayer((sender, args) -> {
					removeExisting(sender);
					sender.sendMessage(Component.text("Unprimed kill command.", NamedTextColor.AQUA));
				}))
			.executesPlayer((sender, args) -> {
				removeExisting(sender);

				UUID playerUUID = sender.getUniqueId();
				Location eyeLocation = sender.getEyeLocation();
				Vector dir = eyeLocation.getDirection();
				ArrayList<Entity> entities = new ArrayList<>(eyeLocation.getWorld().getNearbyEntities(eyeLocation, 16, 16, 16, Entity::isValid));
				entities.removeIf(e -> e instanceof Player
					|| LocationUtils.getHalfHeightLocation(e).subtract(eyeLocation).toVector().angle(dir) > 1.1
				);
				if (entities.isEmpty()) {
					sender.sendMessage(Component.text("No entities in range!", NamedTextColor.RED));
					return;
				}
				entities.sort(Comparator.comparingDouble(e -> {
					Location loc = LocationUtils.getHalfHeightLocation(e);
					Location displacement = loc.subtract(eyeLocation);
					return displacement.lengthSquared() + displacement.toVector().crossProduct(dir).lengthSquared();
				}));
				Entity first = entities.getFirst();
				if (GlowingManager.isGlowingForPlayer(first, sender)) {
					new PPCircle(Particle.FIREWORKS_SPARK, LocationUtils.getHalfHeightLocation(first), first.getWidth())
						.countPerMeter(4)
						.spawnForPlayer(ParticleCategory.OWN_EMOJI, sender);
				}
				ActiveGlowingEffect effect = GlowingManager.startGlowing(first, NamedTextColor.RED, PRIME_DURATION, 1);
				sender.sendMessage(Component.empty()
					.append(Component.text("» ", NamedTextColor.RED))
					.append(Component.text("Kill "))
					.append(first.name().hoverEvent(first))
					.append(Component.text("? "))
					.append(Component.text("[Do it!]", NamedTextColor.LIGHT_PURPLE)
						.hoverEvent(Component.text("Do it!"))
						.clickEvent(ClickEvent.runCommand("/%s doit".formatted(COMMAND))))
					.append(Component.space())
					.append(Component.text("[Nevermind]", NamedTextColor.LIGHT_PURPLE)
						.hoverEvent(Component.text("Nevermind"))
						.clickEvent(ClickEvent.runCommand("/%s cancel".formatted(COMMAND))))
				);
				playerKillMap.put(playerUUID, new PrimedKill(first.getUniqueId(), Bukkit.getCurrentTick(), effect));
			})
			.register();
	}

	private static void removeExpiredKill(UUID playerUUID) {
		playerKillMap.computeIfPresent(playerUUID, (uuid, primedKill) ->
			primedKill.primedTick + PRIME_DURATION < Bukkit.getCurrentTick() ? null : primedKill
		);
	}

	private static void removeExisting(Player sender) {
		UUID playerUUID = sender.getUniqueId();
		@Nullable
		PrimedKill primedKill = playerKillMap.remove(playerUUID);
		if (primedKill == null) {
			return;
		}
		Entity entity = Bukkit.getEntity(primedKill.enemyUUID);
		if (entity == null) {
			return;
		}
		if (primedKill.glowingEffect == null) {
			return;
		}
		GlowingManager.clear(primedKill.glowingEffect);
	}
}
