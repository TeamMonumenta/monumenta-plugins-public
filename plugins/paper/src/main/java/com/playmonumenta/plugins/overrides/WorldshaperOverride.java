package com.playmonumenta.plugins.overrides;

import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.effects.ItemCooldown;
import com.playmonumenta.plugins.integrations.CoreProtectIntegration;
import com.playmonumenta.plugins.itemstats.enums.InfusionType;
import com.playmonumenta.plugins.itemstats.enums.Tier;
import com.playmonumenta.plugins.itemstats.infusions.StatTrackManager;
import com.playmonumenta.plugins.itemupdater.ItemUpdateHelper;
import com.playmonumenta.plugins.listeners.IndigoListener;
import com.playmonumenta.plugins.listeners.RepairExplosionsListener;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.protocollib.FirmamentLagFix;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import com.playmonumenta.plugins.utils.BlockUtils;
import com.playmonumenta.plugins.utils.InventoryUtils;
import com.playmonumenta.plugins.utils.ItemStatUtils;
import com.playmonumenta.plugins.utils.ItemUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import com.playmonumenta.plugins.utils.ZoneUtils;
import de.tr7zw.nbtapi.NBT;
import de.tr7zw.nbtapi.iface.ReadWriteNBT;
import de.tr7zw.nbtapi.iface.ReadableNBT;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.Tag;
import org.bukkit.TreeType;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.ShulkerBox;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.block.data.type.Wall;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockDataMeta;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.Nullable;

public class WorldshaperOverride {
	private static final String WORLDSHAPER_PERM = "monumenta.worldshaper";
	public static final String COOLDOWN_SOURCE = "CDWorldshaperLoom";
	public static final Material COOLDOWN_ITEM = Material.LOOM;

	private static final String ITEM_NAME = "Worldshaper's Loom";
	private static final String MODE_KEY = "WorldshapersLoomSelectedMode";

	public static boolean placeBlock(Plugin plugin, Player player, ItemStack item) {
		if (!isWorldshaperItem(item)) {
			// Somehow triggered when it wasn't the right item - shouldn't prevent the event to be safe - hopefully other shulkers with lore won't get placed
			// Check permission to enable placing shulkers, just so this can be turned off via perms if needed
			return player.hasPermission(Constants.Permissions.CAN_PLACE_SHULKER);
		}
		if (!player.hasPermission(WORLDSHAPER_PERM)) {
			player.sendMessage(Component.text("You don't have permission to use this item. Please ask a moderator to fix this.", NamedTextColor.RED));
			return false;
		}
		if (plugin.mEffectManager.hasEffect(player, COOLDOWN_SOURCE)) {
			player.sendMessage(Component.text("Your " + ItemUtils.getPlainName(item) + " is still on cooldown!", TextColor.fromHexString("#D02E28")));
			return false;
		}

		if (ZoneUtils.hasZoneProperty(player, ZoneUtils.ZoneProperty.ADVENTURE_MODE)) {
			return false;
		}

		if (ScoreboardUtils.getScoreboardValue(player, "SKTH").orElse(0) <= 0) {
			// Requirements for using Worldshaper's Loom is SKT savage.
			player.sendMessage(Component.text("You need to have cleared Silver Knight's Tomb Savage in order to use this item!", NamedTextColor.RED));
			return false;
		}

		if (Plugin.getInstance().mHuntsManager.checkPreSpawnProtection(player, player.getLocation().getBlock())) {
			return false;
		}

		if (ServerProperties.getShardName().contains("indigo")
		    || ServerProperties.getShardName().startsWith("dev")) {
			IndigoListener.revokeBlocklessEligibility(player, "Worldshaper's loom used");
		}

		// A list of locations we want to place the block in the world.
		List<Location> blockPlacePattern = new ArrayList<>();
		int cooldown = 0;

		Mode mode = getMode(item);
		Predicate<Material> occludingException = null;

		if (mode == Mode.DYNAMIC) {
			float pitch = player.getLocation().getPitch();
			boolean onSolidBlock = player.getLocation().clone().add(0, -1, 0).getBlock().isSolid();

			if (pitch >= 45 && pitch <= 90) {
				mode = onSolidBlock ? Mode.BRIDGE : Mode.FLOOR;
			} else if (pitch >= -45 && pitch <= 45) {
				mode = Mode.WALL;
			} else if (pitch >= -90 && pitch <= -45) {
				mode = onSolidBlock ? Mode.STAIRS : Mode.FLOOR;
			}
		}
		if (mode == Mode.BRIDGE) {
			cooldown = 2 * 20;

			Location origin;

			origin = player.getLocation().clone().add(0, -1, 0);

			if (!origin.getBlock().isSolid()) {
				player.sendMessage(Component.text("Bridge Mode can only be used while on a solid block!", TextColor.fromHexString("#D02E28")));
				return false;
			}

			// 337.5 to 360 or 0 to 22.5 is positive Z
			// 22.5 to 67.5 is negative X and positive Z
			// 67.5 to 112.5 is negative X... and so on.
			float playerYaw = player.getLocation().getYaw();

			// For whatever reason it gives a negative value... yaw.
			if (playerYaw < 0) {
				playerYaw += 360;
			}

			// So, 22.5 to 157.5 for negative X. 202.5 to 337.5 for positive X.
			int xIterAdd = (playerYaw >= 22.5 && playerYaw <= 157.5) ? -1 : ((playerYaw >= 202.5 && playerYaw <= 337.5) ? 1 : 0);

			// For Z, 67.5 to 112.5 or 247.5 to 292.5 for 0, 112.5 to 247.5 for -1, default 1.
			int zIterAdd = ((playerYaw >= 67.5 && playerYaw <= 112.5) || (playerYaw >= 247.5 && playerYaw <= 292.5)) ? 0 : ((playerYaw >= 112.5 && playerYaw <= 247.5) ? -1 : 1);

			// If there is a complaint about how readable that code was, the response is "yes".

			origin.add(xIterAdd, 0, zIterAdd);

			for (int i = 0; i < 6; i++) {
				if (ItemUtils.NO_PASSTHROUGH.contains(origin.getBlock().getType())) {
					break;
				}

				blockPlacePattern.add(origin.clone());
				origin.add(xIterAdd, 0, zIterAdd);
			}
		} else if (mode == Mode.WALL) {
			cooldown = 5 * 20;

			Block block = player.getTargetBlock(null, 3);

			Location origin = block.getLocation();
			origin.setY(player.getLocation().getY() + 1);

			float playerYaw = player.getLocation().getYaw();

			// For whatever reason it gives a negative value... yaw.
			if (playerYaw < 0) {
				playerYaw += 360;
			}

			// Rotation modes:
			// 0 - Along X-axis
			// 1 - Along a diagonal
			// 2 - Along Z-axis
			// 3 - Along the other diagonal
			int rotation = (int) ((playerYaw + 22.5) / 45) % 4;

			if (rotation == 0 || rotation == 2) {
				occludingException = Tag.WALLS::isTagged;
			}

			switch (rotation) {
				case 0:
					for (int x = -1; x <= 1; x++) {
						for (int y = -1; y <= 1; y++) {
							blockPlacePattern.add(origin.clone().add(x, y, 0));
						}
					}
					break;
				case 1:
					for (int y = -1; y <= 1; y++) {
						for (int xz = -1; xz <= 1; xz++) {
							blockPlacePattern.add(origin.clone().add(xz, y, xz));
						}
					}
					break;
				case 2:
					for (int y = -1; y <= 1; y++) {
						for (int z = -1; z <= 1; z++) {
							blockPlacePattern.add(origin.clone().add(0, y, z));
						}
					}
					break;
				case 3:
					for (int y = -1; y <= 1; y++) {
						for (int xz = -1; xz <= 1; xz++) {
							blockPlacePattern.add(origin.clone().add(xz, y, -xz));
						}
					}
					break;
				default:
					return false;
			}


		} else if (mode == Mode.FLOOR) {
			cooldown = 5 * 20;

			Location origin = player.getLocation();

			for (int x = -1; x <= 1; x++) {
				for (int z = -1; z <= 1; z++) {
					blockPlacePattern.add(origin.clone().add(x, -1, z));
				}
			}
		} else if (mode == Mode.STAIRS) {
			cooldown = 4 * 20;

			Location origin;

			origin = player.getLocation().clone().add(0, -1, 0);

			if (!origin.getBlock().isSolid()) {
				player.sendMessage(Component.text("Stairs Mode can only be used while on a solid block!", TextColor.fromHexString("#D02E28")));
				return false;
			}

			// 337.5 to 360 or 0 to 22.5 is positive Z
			// 22.5 to 67.5 is negative X and positive Z
			// 67.5 to 112.5 is negative X... and so on.
			float playerYaw = player.getLocation().getYaw();

			// For whatever reason it gives a negative value... yaw.
			if (playerYaw < 0) {
				playerYaw += 360;
			}

			// So, 22.5 to 157.5 for negative X. 202.5 to 337.5 for positive X.
			int xIterAdd = (playerYaw >= 22.5 && playerYaw <= 157.5) ? -1 : ((playerYaw >= 202.5 && playerYaw <= 337.5) ? 1 : 0);

			// For Z, 67.5 to 112.5 or 247.5 to 292.5 for 0, 112.5 to 247.5 for -1, default 1.
			int zIterAdd = ((playerYaw >= 67.5 && playerYaw <= 112.5) || (playerYaw >= 247.5 && playerYaw <= 292.5)) ? 0 : ((playerYaw >= 112.5 && playerYaw <= 247.5) ? -1 : 1);

			// If there is a complaint about how readable that code was, the response is "yes".
			origin.add(xIterAdd, 1, zIterAdd);

			if (xIterAdd == 0 || zIterAdd == 0) {
				occludingException = Tag.STAIRS::isTagged;
			}

			for (int i = 0; i < 6; i++) {
				if (ItemUtils.NO_PASSTHROUGH.contains(origin.getBlock().getType())) {
					break;
				}

				blockPlacePattern.add(origin.clone());
				origin.add(xIterAdd, 1, zIterAdd);
			}
		}

		int blocksPlaced = 0;
		World world = player.getWorld();
		for (Location location : blockPlacePattern) {
			if (location.getBlock().isSolid() || ItemUtils.INTERACTABLE_BLOCKS.contains(location.getBlock().getType()) || !ZoneUtils.playerCanMineBlock(player, location) || ZoneUtils.hasZoneProperty(location, ZoneUtils.ZoneProperty.NO_QUICK_BUILDING)) {
				continue;
			}

			if (LocationUtils.blocksIntersectEntity(world, List.of(location),
				hitbox -> hitbox.getHitEntities(e -> e instanceof LivingEntity && !e.isInvulnerable() && e != player))) {
				continue;
			}

			List<BlockState> blockList = new ArrayList<>(List.of(location.getBlock().getState()));
			StructureGrowEvent structureGrowEvent = new StructureGrowEvent(location, TreeType.TREE, true, player, blockList);
			Bukkit.getPluginManager().callEvent(structureGrowEvent);
			if (structureGrowEvent.isCancelled() || blockList.isEmpty()) {
				break;
			} else {
				if (placeOneBlock(player, item, location, occludingException)) {
					blocksPlaced++;
				} else {
					if (blocksPlaced == 0) {
						player.sendMessage(Component.text("There are no valid blocks to place in the shulker!", NamedTextColor.RED));
					} else {
						player.sendMessage(Component.text("There were not enough valid blocks to place in the shulker!", NamedTextColor.RED));
					}
					break;
				}
			}
		}

		if (blocksPlaced > 0) {
			// Ensure only put on cooldown if blocks are placed.
			plugin.mEffectManager.addEffect(player, COOLDOWN_SOURCE, new ItemCooldown(cooldown, item, COOLDOWN_ITEM, plugin));

			// update stat track
			StatTrackManager.getInstance().incrementStatImmediately(item, player, InfusionType.STAT_TRACK_BLOCKS, blocksPlaced);
		}
		return false;
	}

	public static boolean placeOneBlock(Player player, ItemStack worldShaper, Location location, @Nullable Predicate<Material> occludingException) {
		BlockStateMeta shulkerMeta = (BlockStateMeta) worldShaper.getItemMeta();
		ShulkerBox shulkerBox = (ShulkerBox) shulkerMeta.getBlockState();
		Inventory shulkerInventory = shulkerBox.getInventory();
		Mode mode = getMode(worldShaper);

		BlockFace facing = BlockUtils.getCardinalBlockFace(player);
		Block block = location.getBlock();
		BlockState replacedState = block.getState();
		BlockData replacedBlockData = replacedState.getBlockData();
		Block placedAgainst = location.clone().add(facing.getDirection()).getBlock();

		for (int i = 0; i < 27; i++) {
			ItemStack currentItem = shulkerInventory.getItem(i);
			if (currentItem == null) {
				continue;
			}

			Material type = currentItem.getType();
			if (
					type.isAir() ||
					ItemUtils.isShulkerBox(type) ||
					ItemUtils.PROTECTED_BLOCKS.contains(type) ||
					(!type.isOccluding() && !ItemUtils.GOOD_OCCLUDERS.contains(type) && !(occludingException != null && occludingException.test(type))) ||
					(currentItem.getItemMeta().hasLore() && !WaterloggedOverride.mayPlaceWaterloggable(currentItem))
			) {
				// Air breaks it, skip over it. Also, the banned items break it, skip over those.
				continue;
			}

			ItemMeta meta = currentItem.getItemMeta();
			if (currentItem.getType().isBlock() && (meta == null || meta instanceof BlockDataMeta)) {
				BlockData blockData;
				if (meta instanceof BlockDataMeta blockMeta && blockMeta.hasBlockData()) {
					// Use block data from meta if the meta has some already
					blockData = blockMeta.getBlockData(currentItem.getType());
				} else {
					// Else, create new block data
					blockData = currentItem.getType().createBlockData();
				}

				if (blockData instanceof Leaves leaves) {
					leaves.setPersistent(true);
				}

				if (mode == Mode.STAIRS && blockData instanceof Stairs stairs) {
					stairs.setFacing(facing);
				}

				if (mode == Mode.WALL && blockData instanceof Wall wall) {
					for (BlockFace face : List.of(BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST)) {
						// Since the walls are placed from the bottom up, all but the top row will be updated to TALL
						wall.setHeight(face, face == facing || face == facing.getOppositeFace() ? Wall.Height.NONE : Wall.Height.LOW);
					}
					wall.setUp(false);
				}

				// Need to temporarily place the block to proceed; can undo afterward
				block.setBlockData(blockData, false);
				BlockPlaceEvent thisBlockEvent = new BlockPlaceEvent(block, replacedState, placedAgainst, currentItem, player, true, EquipmentSlot.HAND);

				// Safety
				if (!Plugin.getInstance().mItemOverrides.blockPlaceInteraction(Plugin.getInstance(), player, currentItem, thisBlockEvent)) {
					block.setBlockData(replacedBlockData, false);
					return false;
				}

				// Log for overworld replacements
				Bukkit.getPluginManager().callEvent(thisBlockEvent);
				if (thisBlockEvent.isCancelled()) {
					block.setBlockData(replacedBlockData, false);
				} else {
					// Update physics
					block.setBlockData(Material.AIR.createBlockData(), false);
					block.setBlockData(blockData, true);

					RepairExplosionsListener.getInstance()
						.playerReplacedBlockViaPlugin(player, block);

					// Effects
					new PartialParticle(Particle.SMOKE_NORMAL, location, 10, 0.15, 0.15, 0.15).spawnAsPlayerActive(player);
					location.getWorld().playSound(player.getLocation(), Sound.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 1f, 0.75f);

					// Log the placement of the block
					CoreProtectIntegration.logPlacement(player, thisBlockEvent.getBlock()
						.getLocation(), blockData.getMaterial(), blockData);

					// Update loot limiter
					if (ServerProperties.lootingLimiterEnabled()) {
						Plugin.getInstance().mPlacedBlocksListener.placeBlock(player, block);
					}

					// Update the Shulker's inventory
					shulkerInventory.setItem(i, currentItem.subtract());
					shulkerMeta.setBlockState(shulkerBox);
					worldShaper.setItemMeta(shulkerMeta);

					//Stat tracking for firmament
					StatTrackManager.getInstance()
						.incrementStatImmediately(worldShaper, player, InfusionType.STAT_TRACK_BLOCKS, 1);

					// Prevent sending block update packets for neighbors of the placed block
					FirmamentLagFix.firmamentUsed(block);

					// Force update physics on the placed block
					Bukkit.getScheduler().runTask(Plugin.getInstance(), () -> {
						BlockState state = thisBlockEvent.getBlock().getState();
						if (state.getBlockData().equals(blockData)) {
							thisBlockEvent.getBlock().setType(Material.AIR, false);
							state.update(true, true);
						}
					});

					// Block was placed
					return true;
				}
			}
		}

		return false;
	}

	public static boolean changeMode(ItemStack item, Player player) {
		if (!isWorldshaperItem(item)) {
			//Somehow triggered when it wasn't the right item - shouldn't prevent the event to be safe
			return false;
		}

		boolean reverse = player.isSneaking();

		if (ScoreboardUtils.getScoreboardValue(player, "SKTH").orElse(0) <= 0) {
			// Requirements for using Worldshaper's Loom is SKT savage.
			player.sendMessage(Component.text("You need to have cleared Silver Knight's Tomb Savage in order to use this item!", NamedTextColor.RED));
			return false;
		}

		NBT.modify(item, nbt -> {
			ReadWriteNBT playerModified = ItemStatUtils.addPlayerModified(nbt);
			int currentMode = getModeIndex(playerModified);
			int newMode = Math.floorMod(currentMode + (reverse ? -1 : 1), Mode.values().length);
			playerModified.setInteger(MODE_KEY, newMode);
			Mode mode = Mode.values()[newMode];
			player.sendMessage(mode.mMessage);
			player.playSound(player.getLocation(), Sound.BLOCK_SHULKER_BOX_OPEN, SoundCategory.BLOCKS, 1, mode.mPitch);
		});

		ItemUpdateHelper.generateItemStats(item);
		return true;
	}

	public static boolean isWorldshaperItem(ItemStack item) {
		return item != null &&
		       InventoryUtils.testForItemWithName(item, ITEM_NAME, true) &&
		       ItemStatUtils.getTier(item).equals(Tier.EPIC) &&
		       ItemUtils.isShulkerBox(item.getType());
	}

	public static Mode getMode(ItemStack item) {
		return Mode.values()[getModeIndex(item)];
	}

	public static int getModeIndex(ItemStack itemStack) {
		return NBT.get(itemStack, nbt -> {
			return getModeIndex(ItemStatUtils.getPlayerModified(nbt));
		});
	}

	public static int getModeIndex(@Nullable ReadableNBT playerModified) {
		return playerModified != null ? playerModified.getOrDefault(MODE_KEY, 0) : 0;
	}

	public enum Mode {
		BRIDGE("Bridge", NamedTextColor.GREEN, 1.0f),
		STAIRS("Stairs", NamedTextColor.LIGHT_PURPLE, 0.9f),
		WALL("Wall", NamedTextColor.AQUA, 1.1f),
		FLOOR("Floor", NamedTextColor.GOLD, 1.2f),
		DYNAMIC("Dynamic", NamedTextColor.DARK_PURPLE, 1.3f);

		public final Component mMessage;
		private final float mPitch;

		Mode(String name, TextColor color, float pitch) {
			mMessage = Component.text("Selected Mode: ").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)
				.append(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
			mPitch = pitch;
		}
	}
}
