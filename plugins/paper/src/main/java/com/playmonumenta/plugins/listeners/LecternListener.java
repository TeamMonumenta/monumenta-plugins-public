package com.playmonumenta.plugins.listeners;

import com.playmonumenta.plugins.utils.InventoryUtils;
import com.playmonumenta.plugins.utils.ItemUtils;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.LootTableArgument;
import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Lectern;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public class LecternListener implements Listener {
	/*
		This listener replaces the old mech for taking books from lecterns.
		It works by setting the lectern's book to a non-book item whose name
		is a loot table key for the book to be given. Beacons are used here
		because they are a banned item, so even if this listener somehow fails,
		players will never obtain the renamed item.
	 */

	public static Material SPECIAL_ITEM = Material.BEACON;
	public static String MESSAGE_BOOK = "You've taken a copy of the book from the lectern.";
	public static String MESSAGE_SOMETHING = "You've taken... something... from the lectern."; // not a book?
	public static String MESSAGE_ERROR = "This lectern was not able to give a book. Please report this!";

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void playerInteractWithBlockEvent(PlayerInteractEvent event) {
		if (event.getClickedBlock() == null
			|| event.getAction() != Action.RIGHT_CLICK_BLOCK
			|| !(event.getClickedBlock().getState() instanceof Lectern lectern)
			|| event.getPlayer().getInventory().getItemInMainHand().getType() == Material.DEBUG_STICK) {
			return;
		}
		ItemStack book = lectern.getInventory().getItem(0);
		if (book == null || book.getType() != SPECIAL_ITEM) {
			return;
		}
		event.setCancelled(true);
		Player player = event.getPlayer();
		String lootTableKeyStr = ItemUtils.getPlainName(book);
		NamespacedKey lootTableKey = NamespacedKey.fromString(lootTableKeyStr);
		if (lootTableKey == null) {
			player.sendMessage(Component.text(MESSAGE_ERROR, NamedTextColor.RED));
			return;
		}
		ItemStack item = InventoryUtils.getItemFromLootTable(player.getLocation(), lootTableKey);
		if (item == null || item.isEmpty()) {
			player.sendMessage(Component.text(MESSAGE_ERROR, NamedTextColor.RED));
			return;
		}
		player.sendMessage(Component.text(item.getType() == Material.WRITTEN_BOOK ? MESSAGE_BOOK : MESSAGE_SOMETHING,
			NamedTextColor.GREEN));
		InventoryUtils.giveItem(player, item);
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void breakBlock(BlockBreakEvent event) {
		if (event.getPlayer().getGameMode() != GameMode.CREATIVE
			&& event.getBlock().getState(false) instanceof Lectern l
			&& l.getInventory().contains(SPECIAL_ITEM)) {
			event.setCancelled(true);
		}
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void explodeBlock(BlockExplodeEvent event) {
		if (event.getBlock().getState(false) instanceof Lectern l
			&& l.getInventory().contains(SPECIAL_ITEM)) {
			event.setCancelled(true);
		}
	}

	public static void registerCommand() {
		LootTableArgument tableArgument = new LootTableArgument("loot_table");

		new CommandAPICommand("lectern")
			.withPermission("monumenta.command.lectern")
			.withSubcommands(
				new CommandAPICommand("clear")
					.executesPlayer((player, args) -> {
						runCommand(player, true, null);
					}),
				new CommandAPICommand("set")
					.withArguments(tableArgument)
					.executesPlayer((player, args) -> {
						runCommand(player, false,
							Objects.requireNonNull(args.getByArgument(tableArgument)).getKey().toString());
					})
			)
			.register();
	}

	private static void runCommand(Player player, boolean clear, @Nullable String key) {
		Lectern lectern = findLectern(player);
		if (lectern == null) {
			player.sendMessage(Component.text("You are not standing on a lectern!", NamedTextColor.RED));
			return;
		}
		ItemStack stack;
		if (clear) {
			stack = new ItemStack(Material.AIR);
		} else {
			stack = new ItemStack(SPECIAL_ITEM);
			ItemUtils.setPlainName(stack, key);
		}
		lectern.getInventory().setItem(0, stack);
		lectern.setBlockData(lectern.getBlockData());
		lectern.update();
		if (clear || key == null) {
			player.sendMessage(Component.text("Lectern cleared."));
		} else {
			ItemStack preview = InventoryUtils.getItemFromLootTable(player.getLocation(), NamespacedKey.fromString(key));
			NamedTextColor color = preview == null ? NamedTextColor.YELLOW : NamedTextColor.GREEN;
			Component component = Component.text("Lectern set to loot table ", color)
				.append(Component.text(key, NamedTextColor.WHITE))
				.append(Component.text(", ", color));
			if (preview == null) {
				component = component.append(
					Component.text("however, it does not contain any items.", color)
				);
			} else {
				String name = ItemUtils.getPlainNameIfExists(preview);
				if (name == null) {
					name = "unnamed " + preview.getType() + ".";
				} else {
					name = preview.getType() + " named \"" + name + "\"";
				}
				component = component.append(
					Component.text("containing " + name + ".", color)
				);
			}
			player.sendMessage(component);
		}
		player.sendMessage(Component.text("Due to technical reasons (spigot api ☹), you still need to " +
			"debug-stick this to have has_book=true. Sorry...", NamedTextColor.YELLOW));
	}

	private static @Nullable Lectern findLectern(Player player) {
		Location loc = player.getLocation();
		if (loc.getBlock().getState(false) instanceof Lectern l) {
			return l;
		}
		loc.add(0, -1, 0);
		if (loc.getBlock().getState(false) instanceof Lectern l) {
			return l;
		}
		return null;
	}
}
