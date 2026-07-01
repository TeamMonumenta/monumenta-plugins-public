package com.playmonumenta.plugins.guis;

import com.google.common.collect.ImmutableSet;
import com.playmonumenta.plugins.Constants.Keybind;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.AbilityTrigger;
import com.playmonumenta.plugins.classes.PlayerClass;
import com.playmonumenta.plugins.classes.PlayerSpec;
import com.playmonumenta.plugins.cosmetics.Cosmetic;
import com.playmonumenta.plugins.cosmetics.CosmeticType;
import com.playmonumenta.plugins.cosmetics.VanityManager;
import com.playmonumenta.plugins.depths.DepthsTree;
import com.playmonumenta.plugins.listeners.IchorListener;
import com.playmonumenta.plugins.managers.LoadoutManager;
import com.playmonumenta.plugins.parrots.ParrotManager;
import com.playmonumenta.plugins.utils.*;
import de.tr7zw.nbtapi.NBT;
import de.tr7zw.nbtapi.iface.ReadableNBT;
import java.util.*;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.Nullable;

public class LoadoutManagerGui extends NjolGui {

	private static final int LOADOUTS_START = 9;
	private static final int MAX_LOADOUTS_PER_PAGE = 5 * 9;
	private static final int MAX_PAGES = 3;
	private static final String ARMORY_ZENITH_UPGRADE_TAG = "ArmoryZenithUpgrade";
	private final Player mTarget;
	LoadoutManager.LoadoutData mLoadoutData;

	private @Nullable LoadoutManager.Loadout mRearrangingLoadout;
	private @Nullable LoadoutManager.Loadout mSelectedLoadout;
	private @Nullable LoadoutManager.Loadout mDeletedLoadout;
	private int mPage = 0;

	public LoadoutManagerGui(Player player) {
		this(player, player);
	}

	public LoadoutManagerGui(Player sender, Player target) {
		super(sender, 6 * 9, Component.text(LoadoutManager.LOADOUT_MANAGER_NAME, NamedTextColor.WHITE, TextDecoration.BOLD));
		mTarget = target;
		mLoadoutData = Plugin.getInstance().mLoadoutManager.getData(target);
	}

	// Doesn't matter here.
	@SuppressWarnings("EnumOrdinal")
	@Override
	protected void setup() {
		LoadoutManager.Loadout selectedLoadout = mSelectedLoadout;
		if (selectedLoadout == null) {

			// previous page icon
			if (mPage > 0) {
				setItem(0, 0, GUIUtils.createBasicItem(Material.ARROW, "Previous Page", NamedTextColor.WHITE, true,
					""))
					.onLeftClick(() -> {
						mPage--;
						update();
					});
			}

			// undo deletion icon
			if (mDeletedLoadout != null) {
				setItem(0, 3, GUIUtils.createBasicItem(Material.BARRIER, "Undo Deletion", NamedTextColor.YELLOW, true,
					"Restores the most recently deleted loadout. Can only be done as long as this screen is still open and you don't create a new loadout."))
					.onLeftClick(() -> {
						if (mDeletedLoadout != null) {
							mLoadoutData.mLoadouts.add(mDeletedLoadout);
							mDeletedLoadout = null;
							update();
						}
					});
			}

			// info icon
			setItem(4, GUIUtils.createBasicItem(Material.DARK_OAK_SIGN, 1,
				Component.text(LoadoutManager.LOADOUT_MANAGER_NAME + " Info", NamedTextColor.GOLD, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false),
				List.of(
					Component.text("Manage your loadouts here.", NamedTextColor.GRAY),
					Component.text("- Click on an empty spot below", NamedTextColor.GRAY),
					Component.text("to create a new loadout.", NamedTextColor.GRAY),
					Component.text("- ", NamedTextColor.GRAY).append(Component.text("Left-click", NamedTextColor.WHITE)).append(Component.text(" a loadout to edit it.", NamedTextColor.GRAY)),
					Component.text("- ", NamedTextColor.GRAY).append(Component.text("Right-click", NamedTextColor.WHITE)).append(Component.text(" a loadout to swap to it.", NamedTextColor.GRAY)),
					Component.text("- ", NamedTextColor.GRAY).append(Component.text("Shift + Right-click", NamedTextColor.WHITE)).append(Component.text(" to only swap equipment and vanity.", NamedTextColor.GRAY)),
					Component.text("- To rearrange loadouts, press ", NamedTextColor.GRAY)
						.append(Component.keybind("key.swapOffhand", NamedTextColor.WHITE)),
					Component.text("on a loadout, then click on any", NamedTextColor.GRAY),
					Component.text("other tile to move it there.", NamedTextColor.GRAY),
					Component.text(" "),
					Component.text("The " + LoadoutManager.LOADOUT_MANAGER_NAME + " does not store any items itself.", NamedTextColor.GRAY),
					Component.text("Equipping a loadout takes items from your inventory,", NamedTextColor.GRAY),
					Component.text("including items in " + LoadoutManager.STORAGE_SHULKER_NAME + "s,", NamedTextColor.GRAY),
					Component.text("and swaps them with your equipped items.", NamedTextColor.GRAY),
					Component.text("If you have a Remnant of the Rose or are near", NamedTextColor.GRAY),
					Component.text("an Ender Chest, it also takes items from your", NamedTextColor.GRAY),
					Component.text("Ender Chest or " + LoadoutManager.STORAGE_SHULKER_NAME + "s therein.", NamedTextColor.GRAY)
				), true));

			// purchase page icon

			setItem(5, GUIUtils.createBasicItem(Material.MAP, "Available Loadout Pages: " + mLoadoutData.mMaxLoadoutPages,
				NamedTextColor.GOLD, true, """
					Click to buy an additional Page for the cost of 1 Armory Page Upgrader, Purchased at the Portal Rare Trader."""))
				.onLeftClick(() -> {
					if (mLoadoutData.mMaxLoadoutPages >= MAX_PAGES) {
						mPlayer.sendMessage(Component.text("You have already reached the maximum number of loadout pages!", NamedTextColor.RED));
						mPlayer.playSound(mPlayer.getLocation(), Sound.ENTITY_SHULKER_HURT, SoundCategory.PLAYERS, 1, 1);
						return;
					}
					ItemStack cost1 = Arrays.stream(mPlayer.getInventory().getStorageContents()).filter(
						item -> item != null
							&& item.getType() == Material.RAW_IRON
							&& "Armory Page Upgrader".equals(ItemUtils.getPlainNameIfExists(item))
							&& !ItemStatUtils.hasPlayerModified(item)
					).findFirst().orElse(null);
					if (cost1 == null) {
						mPlayer.sendMessage(Component.text("You need an Armory Page Upgrader to purchase a page!", NamedTextColor.RED));
						mPlayer.playSound(mPlayer.getLocation(), Sound.ENTITY_SHULKER_HURT, SoundCategory.PLAYERS, 1, 1);
						return;
					}
					cost1.subtract();
					mLoadoutData.mMaxLoadoutPages++;
					mPlayer.sendMessage(Component.text("Successfully bought a loadout page! Your new loadout page limit is ", NamedTextColor.AQUA)
						.append(Component.text(mLoadoutData.mMaxLoadoutPages, NamedTextColor.GOLD, TextDecoration.BOLD))
						.append(Component.text(" (out of a possible maximum of " + MAX_PAGES + ").", NamedTextColor.AQUA)));
					mPlayer.playSound(mPlayer.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 1, 2);
					update();


				});

			// loadout slots icon: show number purchased, and click to purchase another slot
			setItem(6, GUIUtils.createBasicItem(Material.ARMOR_STAND, "Available Loadout Slots: " + (mLoadoutData.mMaxLoadouts - mLoadoutData.mLoadouts.size()) + "/" + mLoadoutData.mMaxLoadouts,
				NamedTextColor.GOLD, true, """
					Click to buy an additional slot for the cost of:
					- 1 Loadout Lockbox
					- 1 Tesseract of the Elements
					- and 1 C.H.A.R.M. 2000
					Note that only empty, uninfused items in your inventory are taken as payment."""))
				.onLeftClick(() -> {
					if (mLoadoutData.mMaxLoadouts >= MAX_LOADOUTS_PER_PAGE * mLoadoutData.mMaxLoadoutPages) {
						if (mLoadoutData.mMaxLoadouts >= MAX_LOADOUTS_PER_PAGE * MAX_PAGES) {
							mPlayer.sendMessage(Component.text("You have already reached the maximum number of loadout slots!", NamedTextColor.RED));
							mPlayer.playSound(mPlayer.getLocation(), Sound.ENTITY_SHULKER_HURT, SoundCategory.PLAYERS, 1, 1);
							return;
						}
						mPlayer.sendMessage(Component.text("You have already reached the maximum number of loadout slots on this page! Purchase more pages to unlock more slots!", NamedTextColor.RED));
						mPlayer.playSound(mPlayer.getLocation(), Sound.ENTITY_SHULKER_HURT, SoundCategory.PLAYERS, 1, 1);
						return;
					}
					ItemStack cost1 = Arrays.stream(mPlayer.getInventory().getStorageContents()).filter(
						item -> item != null
							&& ItemUtils.isShulkerBox(item.getType())
							&& "Loadout Lockbox".equals(ItemUtils.getPlainNameIfExists(item))
							&& isUnmodifiedShulker(item)
					).findFirst().orElse(null);
					if (cost1 == null) {
						mPlayer.sendMessage(Component.text("You need an empty, unmodified Loadout Lockbox to buy a loadout slot!", NamedTextColor.RED));
						mPlayer.playSound(mPlayer.getLocation(), Sound.ENTITY_SHULKER_HURT, SoundCategory.PLAYERS, 1, 1);
						return;
					}
					ItemStack cost2 = Arrays.stream(mPlayer.getInventory().getStorageContents()).filter(
						item -> item != null
							&& ItemUtils.isShulkerBox(item.getType())
							&& "C.H.A.R.M. 2000".equals(ItemUtils.getPlainNameIfExists(item))
							&& isUnmodifiedShulker(item)
					).findFirst().orElse(null);
					if (cost2 == null) {
						mPlayer.sendMessage(Component.text("You need an empty, unmodified C.H.A.R.M. 2000 to buy a loadout slot!", NamedTextColor.RED));
						mPlayer.playSound(mPlayer.getLocation(), Sound.ENTITY_SHULKER_HURT, SoundCategory.PLAYERS, 1, 1);
						return;
					}
					ItemStack cost3 = Arrays.stream(mPlayer.getInventory().getStorageContents()).filter(
						item -> item != null
							&& item.getType() == Material.YELLOW_STAINED_GLASS
							&& "Tesseract of the Elements".equals(ItemUtils.getPlainNameIfExists(item))
							&& !ItemStatUtils.hasPlayerModified(item)
					).findFirst().orElse(null);
					if (cost3 == null) {
						mPlayer.sendMessage(Component.text("You need an empty, unmodified Tesseract of the Elements to buy a loadout slot!", NamedTextColor.RED));
						mPlayer.playSound(mPlayer.getLocation(), Sound.ENTITY_SHULKER_HURT, SoundCategory.PLAYERS, 1, 1);
						return;
					}
					cost1.subtract();
					cost2.subtract();
					cost3.subtract();
					mLoadoutData.mMaxLoadouts++;
					mPlayer.sendMessage(Component.text("Successfully bought a loadout slot! Your new loadout limit is ", NamedTextColor.AQUA)
						.append(Component.text(mLoadoutData.mMaxLoadouts, NamedTextColor.GOLD, TextDecoration.BOLD))
						.append(Component.text(" (out of a possible maximum of " + MAX_LOADOUTS_PER_PAGE * mLoadoutData.mMaxLoadoutPages + ").", NamedTextColor.AQUA)));
					mPlayer.playSound(mPlayer.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 1, 2);
					update();
				});

			// stash equipment button
			setItem(0, 7, GUIUtils.createBasicItem(Material.CHEST, "Stash/Retrieve Equipment", NamedTextColor.WHITE, true,
				"- Left-click to store your current equipment and charms in any free " + LoadoutManager.STORAGE_SHULKER_NAME + "s.\n" +
					"Use for example to get a clean slate to start a new loadout.\n" +
					"- Shift left-click to only store equipment and not charms.\n" +
					"- Right-click to take all items out of " + LoadoutManager.STORAGE_SHULKER_NAME + "s that are not used in any loadout.\n" +
					"- Swap to search for and retrieve an item."))


				.onClick(event -> {
					if (event.getClick() == ClickType.LEFT || event.getClick() == ClickType.SHIFT_LEFT) {
						LoadoutManager.Loadout loadout = new LoadoutManager.Loadout(-1, "temp");
						loadout.mIncludeClass = false;
						loadout.mIncludeVanity = false;
						loadout.mIncludeCharms = event.getClick() == ClickType.LEFT;
						loadout.mClearEmpty = true;
						Plugin.getInstance().mLoadoutManager.swapTo(mPlayer, loadout, true);
						update();
					} else if (event.getClick() == ClickType.RIGHT) {
						Plugin.getInstance().mLoadoutManager.retrieveUnusedItems(mPlayer);
						close();
					} else if (event.getClick() == ClickType.SWAP_OFFHAND) {
						SignUtils.newMenu(List.of("", "", "~~~~~~~~~~~", "Item Name:"))
							.reopenIfFail(false)
							.response((player, lines) -> {
								String query = (lines[0].trim() + " " + lines[1].trim()).trim();
								if (query.isEmpty()) {
									return false;
								}
								Plugin.getInstance().mLoadoutManager.retrieveItemSearch(mPlayer, query);
								close();
								return true;
							})
							.open(mPlayer);
					}
				});

			// next page icon
			if (mPage < mLoadoutData.mMaxLoadoutPages - 1) {
				setItem(0, 8, GUIUtils.createBasicItem(Material.ARROW, "Next Page", NamedTextColor.WHITE, true,
					""))
					.onLeftClick(() -> {
						mPage++;
						update();
					});
			}

			// loadout list
			index_loop:
			for (int i = MAX_LOADOUTS_PER_PAGE * mPage; i < MAX_LOADOUTS_PER_PAGE * (mPage + 1); i++) {
				for (LoadoutManager.Loadout loadout : mLoadoutData.mLoadouts) {
					if (loadout.mIndex == i) {
						ItemStack icon = ItemUtils.clone(loadout.mDisplayItem);
						ItemUtils.modifyMeta(icon, meta -> {
							meta.displayName(Component.text(loadout.mName, NamedTextColor.GOLD, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
							List<Component> lore = new ArrayList<>();
							Component quickSwapsComponent = loadout.quickSwapsComponent();
							if (quickSwapsComponent != null) {
								lore.add(quickSwapsComponent);
							}
							if (loadout.mIncludeClass) {
								if (!loadout.mUseTree) {
									final var playerClass = loadout.mClass.mClass;
									lore.add(Component.text(playerClass.className() + " (" + loadout.mClass.mSpec.specName() + ")",
											playerClass.map(x -> x.color()).orElse(NamedTextColor.YELLOW), TextDecoration.BOLD)
										.decoration(TextDecoration.ITALIC, false));
								} else {
									int tree = loadout.mDepthsOrZenithTree ? loadout.mZenithTree : loadout.mDepthsTree;
									if (tree <= 0) {
										lore.add(Component.text("No Preference", NamedTextColor.YELLOW, TextDecoration.BOLD)
											.decoration(TextDecoration.ITALIC, false));
									} else {
										DepthsTree depthsTree = DepthsTree.OWNABLE_TREES[tree - 1];
										if (depthsTree == null) {
											lore.add(Component.text("No Preference", NamedTextColor.YELLOW, TextDecoration.BOLD)
												.decoration(TextDecoration.ITALIC, false));
										} else {
											lore.add(depthsTree.getNameComponent()
												.decoration(TextDecoration.ITALIC, false)
												.decoration(TextDecoration.BOLD, true));
										}
									}
								}
							} else {
								lore.add(Component.text("No class", NamedTextColor.GRAY, TextDecoration.ITALIC));
							}
							if (loadout.mIncludeEquipment && !loadout.mEquipment.isEmpty()) {
								lore.add(Component.text("Has equipment", NamedTextColor.WHITE)
									.decoration(TextDecoration.ITALIC, false));
							} else {
								lore.add(Component.text("No equipment", NamedTextColor.GRAY, TextDecoration.ITALIC));
							}
							if (loadout.mIncludeVanity) {
								lore.add(Component.text("Has vanity", NamedTextColor.WHITE)
									.decoration(TextDecoration.ITALIC, false));
							} else {
								lore.add(Component.text("No vanity", NamedTextColor.GRAY, TextDecoration.ITALIC));
							}
							if (loadout.mIncludeCharms) {
								lore.add(Component.text("Has charms", NamedTextColor.WHITE)
									.decoration(TextDecoration.ITALIC, false));
							} else {
								lore.add(Component.text("No charms", NamedTextColor.GRAY, TextDecoration.ITALIC));
							}
							if (!loadout.mUseTree) {
								if (loadout.mIncludeKeybinds) {
									lore.add(Component.text("Has keybinds", NamedTextColor.WHITE)
										.decoration(TextDecoration.ITALIC, false));
								} else {
									lore.add(Component.text("No keybinds", NamedTextColor.GRAY, TextDecoration.ITALIC));
								}
								if (loadout.mIncludeCosmeticSkills) {
									lore.add(Component.text("Has cosmetic skills", NamedTextColor.WHITE)
										.decoration(TextDecoration.ITALIC, false));
								} else {
									lore.add(Component.text("No cosmetic skills", NamedTextColor.GRAY, TextDecoration.ITALIC));
								}
							}
							meta.lore(lore);
							meta.addItemFlags(ItemFlag.values());
						});
						setItem(LOADOUTS_START + (i % MAX_LOADOUTS_PER_PAGE), new NjolGuiItem(icon, false))
							.onLeftClick(() -> {
								mSelectedLoadout = loadout;
								update();
							})
							.onRightClick(() -> {
								if (mTarget != mPlayer) {
									return;
								}
								close();
								Plugin.getInstance().mLoadoutManager.swapTo(mTarget, loadout, true);
							})
							.onClick(event -> {
								if (event.getClick() == ClickType.SWAP_OFFHAND) {
									mRearrangingLoadout = loadout;
								} else if (event.getClick() == ClickType.SHIFT_RIGHT) {
									if (mTarget != mPlayer) {
										return;
									}
									close();
									Plugin.getInstance().mLoadoutManager.swapTo(mTarget, loadout, false);
								}
							});
						continue index_loop;
					}
				}
				int finalI = i;
				setItem(LOADOUTS_START + (i % MAX_LOADOUTS_PER_PAGE), GUIUtils.createBasicItem(Material.BLACK_STAINED_GLASS_PANE, "", NamedTextColor.BLACK, ""))
					.onLeftClick(() -> {
						if (mLoadoutData.mLoadouts.size() >= mLoadoutData.mMaxLoadouts) {
							mPlayer.sendMessage(Component.text("You have reached your maximum number of loadouts! Purchase additional slots to add more loadouts.", NamedTextColor.RED));
							mPlayer.playSound(mPlayer.getLocation(), Sound.ENTITY_SHULKER_HURT, SoundCategory.PLAYERS, 1, 1);
							return;
						}
						close();
						SignUtils.newMenu(List.of("", "", "~~~~~~~~~~~", "Loadout Name"))
							.reopenIfFail(false)
							.response((player, lines) -> {
								String name = (lines[0].trim() + " " + lines[1].trim()).trim();
								if (name.isEmpty()) {
									open();
									return false;
								}
								LoadoutManager.Loadout loadout = new LoadoutManager.Loadout(finalI, name);
								loadout.setFromPlayer(mTarget);
								loadout.mDisplayItem = VanityManager.cleanCopyForDisplay(player.getInventory().getItem(0));
								if (loadout.mDisplayItem == null || loadout.mDisplayItem.getType().isAir()) {
									loadout.mDisplayItem = new ItemStack(Material.ARMOR_STAND);
								}
								loadout.mIncludeVanity = Plugin.getInstance().mVanityManager.getData(player).mLockboxSwapEnabled;
								mLoadoutData.mLoadouts.add(loadout);
								mSelectedLoadout = loadout;
								mDeletedLoadout = null;
								open();
								return true;
							})
							.open(mPlayer);
					});
			}
		} else {
			// ---------- top row: meta ----------
			// back button
			setItem(0, 0, GUIUtils.createBasicItem(Material.ARROW, "Back to Overview", NamedTextColor.WHITE, true, "Go back to the main page"))
				.onLeftClick(() -> {
					mSelectedLoadout = null;
					update();
				});

			// info icon; is also button to change name
			ItemStack loadoutIcon = GUIUtils.createBasicItem(selectedLoadout.mDisplayItem, 1,
				Component.text(selectedLoadout.mName, NamedTextColor.GOLD, TextDecoration.BOLD),
				List.of(
					Component.text("Click to change the name of this loadout.", NamedTextColor.GRAY),
					Component.text("Shift left click an item in your inventory or the class", NamedTextColor.GRAY),
					Component.text("summary item to use it as display icon for this loadout.", NamedTextColor.GRAY)
				), false);
			setItem(0, 4, new NjolGuiItem(loadoutIcon, false))
				.onLeftClick(() -> {
					close();
					String name = selectedLoadout.mName;
					int spaceIndex1 = name.indexOf(' ', name.length() / 2);
					int spaceIndex2 = name.lastIndexOf(' ', name.length() / 2);
					int spaceIndex = spaceIndex2 < 0 || (spaceIndex1 >= 0 && Math.abs(spaceIndex1 - name.length() / 2) < Math.abs(spaceIndex2 - name.length() / 2)) ? spaceIndex1 : spaceIndex2;
					if (spaceIndex < 0) {
						spaceIndex = name.length();
					}
					SignUtils.newMenu(List.of(name.substring(0, spaceIndex).trim(), name.substring(spaceIndex).trim(), "~~~~~~~~~~~", "Loadout Name"))
						.response((player, lines) -> {
							String newName = (lines[0].trim() + " " + lines[1].trim()).trim();
							if (!newName.isEmpty()) {
								selectedLoadout.mName = newName;
							}
							open();
							return true;
						})
						.open(mPlayer);
				});

			// set as quickswap loadout button
			boolean quickSwapSet = !selectedLoadout.mQuickSwaps.isEmpty();
			Component quickSwapsComponent = selectedLoadout.quickSwapsComponent();
			List<Component> quickSwapLore = new ArrayList<>();
			if (quickSwapsComponent != null) {
				quickSwapLore.add(quickSwapsComponent);
			}
			quickSwapLore.addAll(List.of(
				Component.text("The Quick-Swap Loadout can", NamedTextColor.GRAY),
				Component.text("be quickly switched to by", NamedTextColor.GRAY),
				Component.text("pressing ", NamedTextColor.GRAY).append(Component.keybind(Keybind.SWAP_OFFHAND, NamedTextColor.WHITE)).append(Component.text(" or your hotbar buttons on the", NamedTextColor.GRAY)),
				Component.text(LoadoutManager.LOADOUT_MANAGER_NAME + " item in an inventory.", NamedTextColor.GRAY),
				Component.text("If this loadout is already equipped,", NamedTextColor.GRAY),
				Component.text("using the same button will instead", NamedTextColor.GRAY),
				Component.text("restore the previous loadout.", NamedTextColor.GRAY)
			));
			setItem(0, 6, GUIUtils.createBasicItem(quickSwapSet ? Material.GOLDEN_SWORD : Material.STONE_SWORD, 1,
				Component.text(quickSwapSet ? "Is Quick-Swap Loadout" : "Set to Quick-Swap Loadout",
					quickSwapSet ? NamedTextColor.GOLD : NamedTextColor.WHITE, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false),
				quickSwapLore, true))
				.onClick((InventoryClickEvent event) -> {
					Keybind keybind = switch (event.getClick()) {
						case SWAP_OFFHAND -> Keybind.SWAP_OFFHAND;
						case NUMBER_KEY -> Keybind.hotbar(event.getHotbarButton());
						default -> null;
					};
					if (keybind == null) {
						mPlayer.sendActionBar(Component.text("Please press ", NamedTextColor.WHITE)
							.decoration(TextDecoration.ITALIC, false)
							.append(Component.keybind(Keybind.SWAP_OFFHAND))
							.append(Component.text(" or a hotbar key to modify quick swap settings")));
						return;
					}
					if (!selectedLoadout.mQuickSwaps.contains(keybind)) {
						for (LoadoutManager.Loadout loadout : mLoadoutData.mLoadouts) {
							loadout.mQuickSwaps.remove(keybind);
						}
						selectedLoadout.mQuickSwaps.add(keybind);
					} else {
						selectedLoadout.mQuickSwaps.remove(keybind);
					}
					update();
				});

			// delete loadout button
			setItem(0, 8, GUIUtils.createBasicItem(Material.BARRIER, "Delete Loadout", NamedTextColor.RED, true,
				"Deletes this loadout."))
				.onLeftClick(() -> {
					mLoadoutData.mLoadouts.remove(selectedLoadout);
					mDeletedLoadout = selectedLoadout;
					mSelectedLoadout = null;
					update();
				});
			// ===================== FIRST PAGE =====================
			// ---------- First Page: second and third rows: equipment ----------
			// button to include/exclude equipment
			// button to set to current
			// show equipment
			setItem(1, 0, GUIUtils.createBasicItem(selectedLoadout.mIncludeEquipment ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE, 1,
				Component.text("Equipment " + (selectedLoadout.mIncludeEquipment ? "Included" : "Excluded"),
					selectedLoadout.mIncludeEquipment ? NamedTextColor.GREEN : NamedTextColor.RED, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false),
				List.of(
					Component.text("Left-click to toggle whether", NamedTextColor.GRAY),
					Component.text("this loadout swaps your equipment.", NamedTextColor.GRAY),
					Component.text("Right-click to toggle whether", NamedTextColor.GRAY),
					Component.text("empty slots in the loadout are", NamedTextColor.GRAY),
					Component.text("kept as-is or cleared on swapping.", NamedTextColor.GRAY),
					Component.text("Current mode: ", NamedTextColor.GRAY).append(Component.text(selectedLoadout.mClearEmpty ? "clear empty slots" : "keep items in empty slots", NamedTextColor.WHITE))
				), true))
				.onLeftClick(() -> {
					selectedLoadout.mIncludeEquipment = !selectedLoadout.mIncludeEquipment;
					update();
				})
				.onRightClick(() -> {
					selectedLoadout.mClearEmpty = !selectedLoadout.mClearEmpty;
					update();
				});
			if (selectedLoadout.mIncludeEquipment) {
				setItem(1, 1, getPlayerHead(GUIUtils.createBasicItem(Material.PLAYER_HEAD, "Set to current", NamedTextColor.WHITE, true,
					"Click to set this loadout's stored equipment to your current equipment."), mTarget))
					.onLeftClick(() -> {
						selectedLoadout.setEquipmentFromPlayer(mTarget);
						update();
					});

				for (LoadoutManager.LoadoutItem loadoutItem : selectedLoadout.mEquipment) {
					int targetSlot = loadoutItem.mSlot < 9 ? 18 + loadoutItem.mSlot : loadoutItem.mSlot == 40 ? 15 : 11 + 39 - loadoutItem.mSlot;
					ItemStack icon = new ItemStack(loadoutItem.mIdentifier.mType);
					ItemUtils.modifyMeta(icon, meta -> {
						meta.displayName((loadoutItem.mIdentifier.mName != null ? Component.text(loadoutItem.mIdentifier.mName, NamedTextColor.WHITE, TextDecoration.BOLD)
							: Component.translatable(loadoutItem.mIdentifier.mType.translationKey(), NamedTextColor.WHITE, TextDecoration.BOLD)).decoration(TextDecoration.ITALIC, false));
						List<Component> lore = new ArrayList<>();
						if (loadoutItem.mIsExalted) {
							lore.add(Component.text("Exalted version", NamedTextColor.GRAY, TextDecoration.ITALIC));
						}
						lore.add(Component.text("Preferred Infusion: ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)
							.append(loadoutItem.mInfusionType != null ? Component.text(loadoutItem.mInfusionType.getName(), InfusionUtils.InfusionSelection.getByType(loadoutItem.mInfusionType).getColor()) : Component.text("any")));
						if (loadoutItem.mInfusionType != null) {
							lore.add(Component.text("  (right click to clear)", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
						}
						lore.add(Component.text("Preferred Delve Infusion: ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)
							.append(loadoutItem.mDelveInfusionType != null ? Component.text(loadoutItem.mDelveInfusionType.getName(), DelveInfusionUtils.DelveInfusionSelection.getByType(loadoutItem.mDelveInfusionType).getColor()) : Component.text("any")));
						if (loadoutItem.mDelveInfusionType != null) {
							lore.add(Component.text("  (left click to clear)", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
						}
						if (loadoutItem.mIchorInfusionType != null) {
							lore.add(Component.text("Will swap Ichor Imbuement to: ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)
								.append(IchorListener.getCorrespondingDepthsTree(loadoutItem.mIchorInfusionType).getNameComponent()));
							lore.add(Component.text("  (swap hands to clear)", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
						}
						meta.lore(lore);
						meta.addItemFlags(ItemFlag.values());
					});
					setItem(targetSlot, icon)
						.onRightClick(() -> {
							loadoutItem.mInfusionType = null;
							update();
						})
						.onLeftClick(() -> {
							loadoutItem.mDelveInfusionType = null;
							update();
						})
						.onClick((event) -> {
							if (event.getClick() == ClickType.SWAP_OFFHAND) {
								loadoutItem.mIchorInfusionType = null;
								update();
							}
						});
				}

			}


			// ---------- First Page: forth row: vanity ----------
			// button to include/exclude vanity
			// button to set to current
			// show vanity
			setItem(3, 0, GUIUtils.createBasicItem(selectedLoadout.mIncludeVanity ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE,
				"Vanity " + (selectedLoadout.mIncludeVanity ? "Included" : "Excluded"),
				selectedLoadout.mIncludeVanity ? NamedTextColor.GREEN : NamedTextColor.RED, true,
				"Click to toggle whether this loadout swaps your vanity and parrots."))
				.onLeftClick(() -> {
					selectedLoadout.mIncludeVanity = !selectedLoadout.mIncludeVanity;
					update();
				});
			if (selectedLoadout.mIncludeVanity) {
				setItem(3, 1, getPlayerHead(GUIUtils.createBasicItem(Material.PLAYER_HEAD, "Set to current", NamedTextColor.WHITE, true,
					"Click to set this loadout's stored vanity and parrots to your current setup."), mTarget))
					.onLeftClick(() -> {
						selectedLoadout.setVanityFromPlayer(mTarget);
						update();
					});

				for (Map.Entry<EquipmentSlot, ItemStack> entry : selectedLoadout.mVanity.entrySet()) {
					ItemStack icon = ItemUtils.clone(entry.getValue());
					ItemUtils.modifyMeta(icon, meta -> {
						String slot = switch (entry.getKey()) {
							case HEAD -> "Head";
							case CHEST -> "Chest";
							case LEGS -> "Legs";
							case FEET -> "Feet";
							default -> "Offhand";
						};
						meta.lore(List.of(Component.text(slot + " Vanity", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
						if (meta.displayName() != null) {
							meta.displayName(Component.text(MessagingUtils.plainText(meta.displayName()), NamedTextColor.WHITE, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
						}
					});
					setItem(3, 7 - entry.getKey().ordinal(), icon);
				}

				ParrotManager.ParrotVariant leftParrot = ParrotManager.ParrotVariant.getVariantByNumber(selectedLoadout.mLeftParrot);
				if (leftParrot != null) {
					setItem(3, 7, GUIUtils.createBasicItem(leftParrot.getDisplayitem(), leftParrot.getName(), NamedTextColor.WHITE, true, "Left shoulder parrot"));
				}
				ParrotManager.ParrotVariant rightParrot = ParrotManager.ParrotVariant.getVariantByNumber(selectedLoadout.mRightParrot);
				if (rightParrot != null) {
					setItem(3, 8, GUIUtils.createBasicItem(rightParrot.getDisplayitem(), rightParrot.getName(), NamedTextColor.WHITE, true, "Right shoulder parrot"));
				}
			}


			// ---------- First Page: fifth row: charms ----------
			// button to include/exclude charms
			// button to set to current
			// show charms
			setItem(4, 0, GUIUtils.createBasicItem(selectedLoadout.mIncludeCharms ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE, 1,
				Component.text("Charms " + (selectedLoadout.mIncludeCharms ? "Included" : "Excluded"),
					selectedLoadout.mIncludeCharms ? NamedTextColor.GREEN : NamedTextColor.RED, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false),
				mPlayer.getScoreboardTags().contains(ARMORY_ZENITH_UPGRADE_TAG) ?
					List.of(
						Component.text("Left-click to toggle whether", NamedTextColor.GRAY),
						Component.text("this loadout swaps your charms.", NamedTextColor.GRAY),
						Component.text("Right-click to toggle between", NamedTextColor.GRAY),
						Component.text("overworld and Zenith charms.", NamedTextColor.GRAY),
						Component.text("Current mode: ", NamedTextColor.GRAY).append(Component.text(selectedLoadout.mUseZenithCharms ? "zenith" : "overworld", NamedTextColor.WHITE))
					) :
					List.of(
						Component.text("Click to toggle whether this", NamedTextColor.GRAY),
						Component.text("loadout swaps your charms.", NamedTextColor.GRAY)
					), true))
				.onLeftClick(() -> {
					selectedLoadout.mIncludeCharms = !selectedLoadout.mIncludeCharms;
					update();
				})
				.onRightClick(() -> {
					if (mPlayer.getScoreboardTags().contains(ARMORY_ZENITH_UPGRADE_TAG)) {
						selectedLoadout.mUseZenithCharms = !selectedLoadout.mUseZenithCharms;
						update();
					}
				});
			if (selectedLoadout.mIncludeCharms) {
				setItem(4, 1, getPlayerHead(GUIUtils.createBasicItem(Material.PLAYER_HEAD, "Set to current", NamedTextColor.WHITE, true,
					"Click to set this loadout's stored charms to your current setup."), mTarget))
					.onLeftClick(() -> {
						selectedLoadout.setCharmsFromPlayer(mTarget);
						update();
					});

				int i = 0;
				for (ItemUtils.ItemIdentifier charm : selectedLoadout.mUseZenithCharms ? selectedLoadout.mZenithCharms : selectedLoadout.mCharms) {
					setItem(4, 2 + i, GUIUtils.createBasicItem(charm.mType, 1, charm.getDisplayName().color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD), List.of(), true));
					i++;
				}
			}

			// ---------- First Page: sixth row: class ----------
			// button to include/exclude class/zenith tree
			// button to set to current
			// show class
			setItem(5, 0, GUIUtils.createBasicItem(selectedLoadout.mIncludeClass ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE, 1,
				Component.text("Class " + (selectedLoadout.mIncludeCharms ? "Included" : "Excluded"),
					selectedLoadout.mIncludeClass ? NamedTextColor.GREEN : NamedTextColor.RED, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false),
				mPlayer.getScoreboardTags().contains(ARMORY_ZENITH_UPGRADE_TAG) ?
					List.of(
						Component.text("Left-click to toggle whether", NamedTextColor.GRAY),
						Component.text("this loadout swaps your class.", NamedTextColor.GRAY),
						Component.text("Right-click to toggle between", NamedTextColor.GRAY),
						Component.text("overworld class, Depths tree, ", NamedTextColor.GRAY),
						Component.text("and Zenith tree.", NamedTextColor.GRAY),
						Component.text("Current mode: ", NamedTextColor.GRAY).append(Component.text(selectedLoadout.mUseTree ? selectedLoadout.mDepthsOrZenithTree ? "zenith" : "depths" : "overworld", NamedTextColor.WHITE))
					) :
					List.of(
						Component.text("Click to toggle whether this", NamedTextColor.GRAY),
						Component.text("loadout swaps your class.", NamedTextColor.GRAY)
					), true))
				.onLeftClick(() -> {
					selectedLoadout.mIncludeClass = !selectedLoadout.mIncludeClass;
					update();
				})
				.onRightClick(() -> {
					if (mPlayer.getScoreboardTags().contains(ARMORY_ZENITH_UPGRADE_TAG)) {
						if (!selectedLoadout.mUseTree) {
							selectedLoadout.mUseTree = true;
							selectedLoadout.mDepthsOrZenithTree = false;
						} else if (!selectedLoadout.mDepthsOrZenithTree) {
							selectedLoadout.mDepthsOrZenithTree = true;
						} else {
							selectedLoadout.mUseTree = false;
						}
						update();
					}
				});
			if (selectedLoadout.mIncludeClass) {
				setItem(5, 1, getPlayerHead(GUIUtils.createBasicItem(Material.PLAYER_HEAD, "Set to current", NamedTextColor.WHITE, true,
					selectedLoadout.mUseTree ? "Click to set this loadout's stored tree to your current tree preference." : "Click to set this loadout's stored class and abilities to your current class setup."), mTarget))
					.onLeftClick(() -> {
						selectedLoadout.setClassFromPlayer(mTarget);
						update();
					});
				if (selectedLoadout.mUseTree) {
					int tree = selectedLoadout.mDepthsOrZenithTree ? selectedLoadout.mZenithTree : selectedLoadout.mDepthsTree;
					if (tree > 0) {
						DepthsTree depthsTree = DepthsTree.OWNABLE_TREES[tree - 1];
						setItem(5, 2, depthsTree.createItem());
					} else {
						setItem(5, 2, GUIUtils.createBasicItem(Material.WOODEN_SWORD, "No Tree", NamedTextColor.WHITE, true));
					}
				} else {
					PlayerClass playerClass = selectedLoadout.mClass.mClass;
					PlayerSpec spec = selectedLoadout.mClass.mSpec;
					StringBuilder lore = new StringBuilder();
					if (playerClass != PlayerClass.NONE) {
						(spec != PlayerSpec.NONE ? Stream.concat(playerClass.abilities().stream(), spec.abilities().stream()) : playerClass.abilities().stream()).forEach(abilityInfo -> {
							Integer score = selectedLoadout.mClass.mAbilityScores.get(abilityInfo.getScoreboard());
							if (score != null && score > 0) {
								lore.append("\n").append(abilityInfo.getDisplayName()).append(": ").append(score > 2 ? score - 2 + "*" : score);
							}
						});
					}
					setItem(5, 2, GUIUtils.createBasicItem(playerClass == PlayerClass.NONE ? Material.WOODEN_SWORD : playerClass.displayItem(),
						playerClass.className() + " (" + spec.specName() + ")",
						playerClass == PlayerClass.NONE ? NamedTextColor.WHITE : playerClass.color(), true,
						lore.toString().trim()));
				}
			}
			if (!selectedLoadout.mUseTree) {
				// ---------- keybinds ----------
				// button to include/exclude keybinds
				// show keybinds TBD
				setItem(5, 4, GUIUtils.createBasicItem(selectedLoadout.mIncludeKeybinds ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE,
					"Keybinds " + (selectedLoadout.mIncludeKeybinds ? "Included" : "Excluded"),
					selectedLoadout.mIncludeKeybinds ? NamedTextColor.GREEN : NamedTextColor.RED, true,
					"Click to toggle whether this loadout swaps your keybinds."))
					.onLeftClick(() -> {
						selectedLoadout.mIncludeKeybinds = !selectedLoadout.mIncludeKeybinds;
						update();
					});
				if (selectedLoadout.mIncludeKeybinds) {
					StringBuilder lore = new StringBuilder();
					for (LoadoutManager.Loadout.KeybindSwapInfo keybind : selectedLoadout.mKeybinds) {
						if (keybind.keybind().isEnabled()) {
							lore.append(keybind.ability().getDisplayName()).append(" - ").append(keybind.triggerId());
							lore.append(": \n  ");
							lore.append(keybind.keybind().getSneaking() == AbilityTrigger.BinaryOption.TRUE ? "Sneak + " : "");
							lore.append(keybind.keybind().getKey().toString()).append("\n");
						}
					}
					ItemStack keybindDisplayIcon = GUIUtils.createBasicItem(Material.JIGSAW,
						(lore.isEmpty() ? "No Abilities With Triggers" : "Triggers:"), NamedTextColor.WHITE, true,
						lore.toString().trim());
					GUIUtils.setGuiNbtTag(keybindDisplayIcon, "texture", "class_select_trigger", true);
					setItem(5, 5, keybindDisplayIcon);

				}
				// ----------  cosmetic skills ----------
				// button to include/exclude cosmetic skills
				// show cosmetic skills
				setItem(5, 6, GUIUtils.createBasicItem(selectedLoadout.mIncludeCosmeticSkills ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE,
					"Cosmetic Skills " + (selectedLoadout.mIncludeCosmeticSkills ? "Included" : "Excluded"),
					selectedLoadout.mIncludeCosmeticSkills ? NamedTextColor.GREEN : NamedTextColor.RED, true,
					"Click to toggle whether this loadout swaps cosmetic skills."))
					.onLeftClick(() -> {
						selectedLoadout.mIncludeCosmeticSkills = !selectedLoadout.mIncludeCosmeticSkills;
						update();
					});
				if (selectedLoadout.mIncludeCosmeticSkills) {
					StringBuilder lore = new StringBuilder();
					for (Cosmetic cosmetic : selectedLoadout.mCosmeticSkills) {
						lore.append(cosmetic.getName()).append("\n");
					}
					setItem(5, 7, GUIUtils.createBasicItem(CosmeticType.COSMETIC_SKILL.getDisplayItem(null),
						(lore.isEmpty() ? "No Cosmetics Equipped" : "Cosmetic Skills:"), NamedTextColor.WHITE, true,
						lore.toString().trim()));

				}
			}
		}
	}

	@Override
	protected boolean onGuiClick(InventoryClickEvent event) {
		ItemStack currentItem = event.getCurrentItem();
		if (mSelectedLoadout != null && event.getClick() == ClickType.SHIFT_LEFT && event.getSlot() == 47 && mSelectedLoadout.mIncludeClass) {
			mSelectedLoadout.mDisplayItem = VanityManager.cleanCopyForDisplay(currentItem);
			update();
		}
		if (mRearrangingLoadout != null) {
			int pageindex = event.getSlot() - LOADOUTS_START;
			int index = pageindex + mPage * MAX_LOADOUTS_PER_PAGE;

			if (event.getSlot() == 0 && mPage > 0 && currentItem != null && currentItem.getType() == Material.ARROW) {
				mPage--;
				update();
			} else if (event.getSlot() == 8 && mPage < mLoadoutData.mMaxLoadoutPages - 1 && currentItem != null && currentItem.getType() == Material.ARROW) {
				mPage++;
				update();
			}
			if (0 <= pageindex && pageindex < MAX_LOADOUTS_PER_PAGE) {
				if (index == mRearrangingLoadout.mIndex) {
					mRearrangingLoadout = null;
					return false;
				}
				for (LoadoutManager.Loadout loadout : mLoadoutData.mLoadouts) {
					if (loadout.mIndex == index) {
						loadout.mIndex = mRearrangingLoadout.mIndex;
						break;
					}
				}
				mRearrangingLoadout.mIndex = index;
				mRearrangingLoadout = null;
				update();
			}
			return false;
		}
		return true;
	}

	@Override
	protected void onPlayerInventoryClick(InventoryClickEvent event) {
		ItemStack currentItem = event.getCurrentItem();
		if (mSelectedLoadout != null && event.getClick() == ClickType.SHIFT_LEFT && currentItem != null && !currentItem.getType().isAir()) {
			mSelectedLoadout.mDisplayItem = VanityManager.cleanCopyForDisplay(currentItem);
			update();
		}
	}

	private static ItemStack getPlayerHead(ItemStack item, Player player) {
		if (item.getItemMeta() instanceof SkullMeta skullMeta) {
			skullMeta.setOwningPlayer(player);
			item.setItemMeta(skullMeta);
		}
		return item;
	}

	private static final ImmutableSet<String> ALLOWED_PLAYER_MODIFIED_KEYS = ImmutableSet.of(
		ItemStatUtils.CUSTOM_SKIN_KEY, ItemStatUtils.PLAYER_CUSTOM_NAME_KEY, ItemStatUtils.VANITY_ITEMS_KEY,
		ParrotManager.SCOREBOARD_PARROT_LEFT, ParrotManager.SCOREBOARD_PARROT_RIGHT);

	private static boolean isUnmodifiedShulker(ItemStack item) {
		// Must be empty
		if (item.getItemMeta() instanceof BlockStateMeta meta
			&& meta.getBlockState() instanceof ShulkerBox shulkerBox
			&& !Arrays.stream(shulkerBox.getInventory().getContents()).allMatch(ItemUtils::isNullOrAir)) {
			return false;
		}
		// Must not have any player modifications except for name, skin, or stored vanity
		return NBT.get(item, nbt -> {
			ReadableNBT playerModified = ItemStatUtils.getPlayerModified(nbt);
			if (playerModified == null) {
				return true;
			}
			return ALLOWED_PLAYER_MODIFIED_KEYS.containsAll(playerModified.getKeys());
		});
	}

}
