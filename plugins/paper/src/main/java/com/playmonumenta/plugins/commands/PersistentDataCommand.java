package com.playmonumenta.plugins.commands;

import com.playmonumenta.plugins.Constants;
import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.Argument;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.GreedyStringArgument;
import dev.jorel.commandapi.arguments.LiteralArgument;
import dev.jorel.commandapi.arguments.MultiLiteralArgument;
import dev.jorel.commandapi.arguments.NamespacedKeyArgument;
import dev.jorel.commandapi.arguments.StringArgument;
import dev.jorel.commandapi.exceptions.WrapperCommandSyntaxException;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.Objects;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.generator.WorldInfo;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

public class PersistentDataCommand {

	public static void register() {
		Argument<String> worldArgument = new StringArgument("world")
			.replaceSuggestions(ArgumentSuggestions.stringCollection(info -> Bukkit.getWorlds().stream().map(WorldInfo::getName).toList()));
		Argument<NamespacedKey> keyArgumentSuggestFromCurrentWorld = new NamespacedKeyArgument("key")
			.replaceSuggestions(ArgumentSuggestions.stringCollection(
					info -> {
						if (info.sender() instanceof Player player) {
							return suggestions(player.getWorld());
						} else {
							return Collections.emptyList();
						}
					}
				));
		Argument<NamespacedKey> keyArgumentSuggestFromWorldArgument = new NamespacedKeyArgument("key")
			.replaceSuggestions(ArgumentSuggestions.stringCollection(
				info -> suggestions(Bukkit.getWorld((String) info.previousArgs().getUnchecked("world")))));
		Argument<String> typeArgument = new MultiLiteralArgument("type", Constants.SupportedPersistentDataType.getLowerCaseNames());

		new CommandAPICommand("worldpdc")
			.withPermission("monumenta.command.worldpdc")
				.withSubcommand(
					new CommandAPICommand("get")
						.withArguments(new LiteralArgument("current-world"))
						.withArguments(keyArgumentSuggestFromCurrentWorld)
						.executesPlayer((player, args) -> {
							NamespacedKey key = args.getUnchecked("key");
							return get(player, player.getWorld(), key);
						}))
				.withSubcommand(
					new CommandAPICommand("get")
						.withArguments(worldArgument)
						.withArguments(keyArgumentSuggestFromWorldArgument)
						.executes((sender, args) -> {
							String worldName = args.getUnchecked("world");
							World world = Bukkit.getWorld(worldName);
							if (world == null) {
								throw CommandAPI.failWithString("Unknown world " + worldName);
							}
							NamespacedKey key = args.getUnchecked("key");
							return get(sender, world, key);
						}))

				.withSubcommand(
					new CommandAPICommand("set")
						.withArguments(new LiteralArgument("current-world"))
						.withArguments(keyArgumentSuggestFromCurrentWorld)
						.withArguments(typeArgument)
						.withArguments(new GreedyStringArgument("value"))
						.executesPlayer((player, args) -> {
							NamespacedKey key = args.getUnchecked("key");
							String dataType = args.getUnchecked("type");
							String valueString = args.getUnchecked("value");

							set(player, player.getWorld(), key, dataType, valueString);
						}))
				.withSubcommand(
					new CommandAPICommand("set")
						.withArguments(worldArgument)
						.withArguments(keyArgumentSuggestFromWorldArgument)
						.withArguments()
						.withArguments(new GreedyStringArgument("value"))
						.executes((sender, args) -> {
							String worldName = args.getUnchecked("world");
							World world = Bukkit.getWorld(worldName);
							if (world == null) {
								throw CommandAPI.failWithString("Unknown world " + worldName);
							}
							NamespacedKey key = args.getUnchecked("key");
							String dataType = args.getUnchecked("type");
							String valueString = args.getUnchecked("value");
							set(sender, world, key, dataType, valueString);
						}))
			.register();
	}

	private static Collection<String> suggestions(@Nullable World world) {
		if (world == null) {
			return Collections.emptyList();
		}
		return world.getPersistentDataContainer().getKeys().stream().map(NamespacedKey::asString).toList();
	}

	private static int get(CommandSender sender, World world, NamespacedKey key) throws WrapperCommandSyntaxException {
		if (!world.getPersistentDataContainer().has(key)) {
			throw CommandAPI.failWithString("No such data on this world!");
		}

		for (Constants.SupportedPersistentDataType supportedType : Constants.SupportedPersistentDataType.values()) {
			if (world.getPersistentDataContainer().has(key, supportedType.mPersistentDataType)) {
				Object value = world.getPersistentDataContainer().get(key, supportedType.mPersistentDataType);
				Objects.requireNonNull(value);
				sender.sendMessage(Component.text("Value (" + supportedType.name().toLowerCase(Locale.ROOT) + "): " + value));
				return switch (value) {
					case String s -> s.length();
					case Number n -> n.intValue();
					default -> 0; // will never happen, all supported pd types are String or extend Number
				};
			}
		}
		throw CommandAPI.failWithString("Data was in an unsupported type");
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void set(CommandSender sender, World world, NamespacedKey key, String dataType, String valueString) throws WrapperCommandSyntaxException {
		Constants.SupportedPersistentDataType type;
		try {
			type = Constants.SupportedPersistentDataType.valueOf(dataType.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw CommandAPI.failWithString("Invalid data type " + dataType);
		}

		try {
			Object value = type.mParser.apply(valueString);
			world.getPersistentDataContainer().set(key, (PersistentDataType) type.mPersistentDataType, value);
			sender.sendMessage(Component.text("Data updated."));
		} catch (NumberFormatException e) {
			throw CommandAPI.failWithString(valueString + " cannot be parsed as a " + type.name().toLowerCase(Locale.ROOT));
		}
	}

}
