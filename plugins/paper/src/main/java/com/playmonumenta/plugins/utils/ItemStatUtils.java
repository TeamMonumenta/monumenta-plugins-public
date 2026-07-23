package com.playmonumenta.plugins.utils;

import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.classes.PlayerClass;
import com.playmonumenta.plugins.effects.AbsorptionSickness;
import com.playmonumenta.plugins.effects.Effect;
import com.playmonumenta.plugins.effects.HealingSickness;
import com.playmonumenta.plugins.events.EffectTypeApplyFromPotionEvent;
import com.playmonumenta.plugins.integrations.luckperms.GuildPermission;
import com.playmonumenta.plugins.integrations.luckperms.LuckPermsIntegration;
import com.playmonumenta.plugins.itemstats.EffectType;
import com.playmonumenta.plugins.itemstats.ItemStat;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.itemstats.enums.AttributeType;
import com.playmonumenta.plugins.itemstats.enums.EnchantmentType;
import com.playmonumenta.plugins.itemstats.enums.InfusionType;
import com.playmonumenta.plugins.itemstats.enums.Location;
import com.playmonumenta.plugins.itemstats.enums.Masterwork;
import com.playmonumenta.plugins.itemstats.enums.Operation;
import com.playmonumenta.plugins.itemstats.enums.Region;
import com.playmonumenta.plugins.itemstats.enums.Slot;
import com.playmonumenta.plugins.itemstats.enums.Tier;
import com.playmonumenta.plugins.itemstats.infusions.Quench;
import com.playmonumenta.plugins.itemupdater.ItemUpdateHelper;
import com.playmonumenta.plugins.listeners.QuiverListener;
import de.tr7zw.nbtapi.NBT;
import de.tr7zw.nbtapi.iface.ReadWriteNBT;
import de.tr7zw.nbtapi.iface.ReadWriteNBTCompoundList;
import de.tr7zw.nbtapi.iface.ReadWriteNBTList;
import de.tr7zw.nbtapi.iface.ReadableNBT;
import de.tr7zw.nbtapi.iface.ReadableNBTList;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableSet;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.luckperms.api.model.group.Group;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.Nullable;

public class ItemStatUtils {

	public static final String MONUMENTA_DUMMY_TOUGHNESS_ATTRIBUTE_NAME = "MMDummy";
	public static final String MONUMENTA_KEY = "Monumenta";
	public static final String NAME_KEY = "MMName";
	public static final String LORE_KEY = "MMLore";
	public static final String LEGACY_LORE_KEY = "Lore";
	public static final String STOCK_KEY = "Stock";
	public static final String PLAYER_MODIFIED_KEY = "PlayerModified";
	public static final String ASSIGNED_WORLD_KEY = "AssignedWorld";
	public static final String LEVEL_KEY = "Level";
	public static final String INFUSER_KEY = "Infuser";
	public static final String INFUSER_NPC_KEY = "InfuserNpc";
	public static final String ATTRIBUTE_NAME_KEY = "AttributeName";
	public static final String CHARM_KEY = "MMCharmText";
	public static final String LEGACY_CHARM_KEY = "CharmText";
	public static final String CHARM_POWER_KEY = "CharmPower";
	public static final String FISH_QUALITY_KEY = "FishQuality";
	public static final String AMOUNT_KEY = "Amount";
	public static final String EFFECT_TYPE_KEY = "EffectType";
	public static final String EFFECT_DURATION_KEY = "EffectDuration";
	public static final String EFFECT_STRENGTH_KEY = "EffectStrength";
	public static final String EFFECT_ENCHANT_KEY = "EffectEnchant";
	public static final String DIRTY_KEY = "Dirty";
	public static final String SHULKER_SLOTS_KEY = "ShulkerSlots";
	public static final String CUSTOM_INVENTORY_TYPES_LIMIT_KEY = "CustomInventoryTypesLimit";
	public static final String CUSTOM_INVENTORY_TOTAL_ITEMS_LIMIT_KEY = "CustomInventoryTotalItemsLimit";
	public static final String CUSTOM_INVENTORY_ITEMS_PER_TYPE_LIMIT_KEY = "CustomInventoryItemsPerTypeLimit";
	public static final String IS_QUIVER_KEY = "IsQuiver";
	public static final String QUIVER_ARROW_TRANSFORM_MODE_KEY = "ArrowTransformMode";
	public static final String AMMUNITION_PREFERRED_ARROW_NAME_KEY = "PreferredArrowName";
	public static final String CHARGES_KEY = "Charges";
	public static final String ITEMS_KEY = "Items";
	public static final String VANITY_ITEMS_KEY = "VanityItems";
	public static final String PLAYER_CUSTOM_NAME_KEY = "PlayerCustomName";
	public static final String CUSTOM_SKIN_KEY = "CustomSkin";
	// These two govern cooldowns for the warning messages:
	public static final String ABSORPTION_SICKNESS_COOLDOWN_KEY = "AbsorptionSicknessWarningSent";
	public static final String HEALING_SICKNESS_COOLDOWN_KEY = "HealingSicknessWarningSent";
	// This prevents healsickness from being applied more than once on one tick, prevents the warning from being sent
	public static final String HEALING_SICKNESS_THIS_TICK_KEY = "HealingSicknessAppliedThisTick";

	public static final Component DUMMY_LORE_TO_REMOVE = Component.text("DUMMY LORE TO REMOVE", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false);

	public static final int SICKNESS_WARNING_COOLDOWN = 4 * Constants.TICKS_PER_SECOND;

	public static @Nullable ReadWriteNBT getMonumenta(@Nullable ReadWriteNBT nbt) {
		if (nbt == null) {
			return null;
		}
		return nbt.getCompound(MONUMENTA_KEY);
	}

	public static @Nullable ReadableNBT getMonumenta(@Nullable ReadableNBT nbt) {
		if (nbt == null) {
			return null;
		}
		return nbt.getCompound(MONUMENTA_KEY);
	}

	public static ReadWriteNBT getOrCreateMonumenta(ReadWriteNBT nbt) {
		return nbt.getOrCreateCompound(MONUMENTA_KEY);
	}

	public static @Nullable ReadWriteNBT getStockFromMonumenta(@Nullable ReadWriteNBT monumenta) {
		if (monumenta == null) {
			return null;
		}
		return monumenta.getCompound(STOCK_KEY);
	}

	public static @Nullable ReadableNBT getStockFromMonumenta(@Nullable ReadableNBT monumenta) {
		if (monumenta == null) {
			return null;
		}
		return monumenta.getCompound(STOCK_KEY);
	}

	public static ReadWriteNBT getOrCreateStockFromMonumenta(ReadWriteNBT monumenta) {
		return monumenta.getOrCreateCompound(STOCK_KEY);
	}

	public static @Nullable ReadWriteNBT getStock(@Nullable ReadWriteNBT nbt) {
		return getStockFromMonumenta(getMonumenta(nbt));
	}

	public static @Nullable ReadableNBT getStock(@Nullable ReadableNBT nbt) {
		return getStockFromMonumenta(getMonumenta(nbt));
	}

	public static ReadWriteNBT getOrCreateStock(ReadWriteNBT nbt) {
		return getOrCreateStockFromMonumenta(getOrCreateMonumenta(nbt));
	}

	public static void applyCustomEffects(Plugin plugin, LivingEntity entity, ItemStack item) {
		applyCustomEffects(plugin, entity, item, true);
	}

	public static void applyCustomEffects(Plugin plugin, LivingEntity entity, ItemStack item, boolean applySickness) {
		applyCustomEffects(plugin, entity, item, applySickness, 1);
	}

	public static void applyCustomEffects(Plugin plugin, LivingEntity entity, ItemStack item, boolean applySickness, double durationScale) {
		applyCustomEffects(plugin, entity, item, applySickness, durationScale, 0, Map.of());
	}

	public static void applyCustomEffects(Plugin plugin, LivingEntity entity, ItemStack item, boolean applySickness, double durationScale, int durationAdd, Map<String, Double> strengthChanges) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}

		if (!entity.isValid() || (entity instanceof Player player && !player.isOnline())) {
			return;
		}

		// Ensure other effects don't apply
		if (item.getItemMeta() instanceof PotionMeta potionMeta) {
			if (hasConsumeEffect(item)) {
				// If it's a custom potion, remove all effects
				potionMeta.clearCustomEffects();
				potionMeta.setBasePotionType(PotionType.AWKWARD);
			} else {
				// If it's a vanilla potion, remove positive effects (Ensure legacies stay unusable)
				PotionUtils.removePositiveEffects(potionMeta);
				if (PotionUtils.hasPositiveEffects(potionMeta.getBasePotionType().getPotionEffects())) {
					// If base potion is vanilla positive potion, set to AWKWARD, otherwise keep (ensures negative effects remain)
					potionMeta.setBasePotionType(PotionType.AWKWARD);
				}
			}
			item.setItemMeta(potionMeta);
		}

		NBT.get(item, nbt -> {
			ReadableNBTList<ReadWriteNBT> effects = getEffects(nbt);

			if (effects == null || effects.isEmpty()) {
				return;
			}

			for (ReadWriteNBT effect : effects) {
				String type = effect.getString(EFFECT_TYPE_KEY);
				String enchant = effect.getString(EFFECT_ENCHANT_KEY);
				int duration = (int) (effect.getInteger(EFFECT_DURATION_KEY) * durationScale) + durationAdd;
				double strength = effect.getDouble(EFFECT_STRENGTH_KEY) + strengthChanges.getOrDefault(type, 0.0);

				int modifiedDuration = duration;

				EffectType effectType = EffectType.fromType(type);
				if (effectType != null) {
					if (entity instanceof Player player) {
						double quenchScale = Quench.EXCLUDED_EFFECTS.contains(effectType)
							? 1
							: Quench.getDurationScaling(plugin, player);
						modifiedDuration = (int) (modifiedDuration * quenchScale);
						// In the future this event could be used to process Quench and sicknesses to make this code a bit cleaner
						EffectTypeApplyFromPotionEvent event = new EffectTypeApplyFromPotionEvent(player, effectType, strength, modifiedDuration, item);
						Bukkit.getPluginManager().callEvent(event);
						if (event.isCancelled()) {
							break;
						}
						modifiedDuration = event.getDuration();
						strength = event.getStrength();
					}

					if (effectType == EffectType.ABSORPTION
						&& applySickness) {
						if (entity instanceof Player player) {
							NavigableSet<Effect> sicks = plugin.mEffectManager.getEffects(player, AbsorptionSickness.effectID);
							// Absorption Sickness fully disables the application of absorption effects
							if (sicks == null) {
								EffectType.applyEffect(effectType, entity, modifiedDuration, strength, null, applySickness);
								continue;
							}
							if (MetadataUtils.checkOnceInRecentTicks(plugin, player, ABSORPTION_SICKNESS_COOLDOWN_KEY, SICKNESS_WARNING_COOLDOWN)) {
								player.sendMessage(
									Component.text("Your absorption shield warps and shimmers! You ", NamedTextColor.GRAY)
										.append(Component.text("aren't gaining absorption ", NamedTextColor.RED))
										.append(Component.text("at all.", NamedTextColor.GRAY))
										.appendNewline()
										.append(Component.text("Wait ", NamedTextColor.GRAY))
										.append(Component.text(sicks.last().getDuration() / 20, NamedTextColor.WHITE))
										.append(Component.text(" more seconds before drinking another Absorption potion!", NamedTextColor.GRAY))
								);
							}
						}
					} else if ((effectType == EffectType.INSTANT_HEALTH || effectType == EffectType.CUSTOM_HEALTH_OVER_TIME)
						&& applySickness) {
						if (entity instanceof Player player && MetadataUtils.checkOnceThisTick(plugin, player, HEALING_SICKNESS_THIS_TICK_KEY)) {
							NavigableSet<Effect> sicks = plugin.mEffectManager.getEffects(player, HealingSickness.effectID);
							// Healing Sickness fully disables the application of either effect
							if (sicks == null) {
								EffectType.applyEffect(effectType, entity, modifiedDuration, strength, null, applySickness);
								continue;
							}
							if (MetadataUtils.checkOnceInRecentTicks(plugin, player, HEALING_SICKNESS_COOLDOWN_KEY, SICKNESS_WARNING_COOLDOWN)) {
								player.sendMessage(
									Component.text("You feel ", NamedTextColor.GRAY)
										.append(Component.text("horrible and queasy, ", NamedTextColor.RED))
										.append(Component.text("and you ", NamedTextColor.GRAY))
										.append(Component.text("aren't healing at all...", NamedTextColor.RED))
										.appendNewline()
										.append(Component.text("Wait ", NamedTextColor.GRAY))
										.append(Component.text(sicks.last().getDuration() / 20, NamedTextColor.WHITE))
										.append(Component.text(" more seconds before drinking another Healing potion!", NamedTextColor.GRAY))
								);
							}
						}
					} else if (effectType == EffectType.ENCHANT_EFFECT) {
						ItemStat itemStat = null;
						EnchantmentType enchType = EnchantmentType.getEnchantmentType(enchant);
						if (enchType != null) {
							itemStat = enchType.getItemStat();
						}
						InfusionType infusionType = InfusionType.getInfusionType(enchant);
						if (infusionType != null) {
							itemStat = infusionType.getItemStat();
						}
						if (itemStat == null) {
							continue;
						}
						EffectType.applyEffect(effectType, entity, modifiedDuration, strength, null, applySickness, itemStat);
					} else {
						EffectType.applyEffect(effectType, entity, modifiedDuration, strength, null, applySickness);
					}
				}
			}
		});
	}

	public static boolean hasConsumeEffect(ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return false;
		}

		return NBT.get(item, nbt -> {
			ReadableNBTList<ReadWriteNBT> effects = getEffects(nbt);

			if (effects == null || effects.isEmpty()) {
				return false;
			}

			for (ReadWriteNBT effect : effects) {
				String type = effect.getString(EFFECT_TYPE_KEY);

				EffectType effectType = EffectType.fromType(type);
				if (effectType != null) {
					return true;
				}
			}

			return false;
		});
	}

	public static boolean hasNegativeEffect(ItemStack item, boolean includeClucking) {
		if (item == null || item.getType() == Material.AIR) {
			return false;
		}

		return NBT.get(item, nbt -> {
			ReadableNBTList<ReadWriteNBT> effects = getEffects(nbt);

			if (effects == null || effects.isEmpty()) {
				return false;
			}

			for (ReadWriteNBT effect : effects) {
				String type = effect.getString(EFFECT_TYPE_KEY);

				EffectType effectType = EffectType.fromType(type);
				if (effectType != null && !effectType.isPositive() && (effectType != EffectType.CLUCKING || !includeClucking)) {
					return true;
				}
			}

			return false;
		});
	}

	public static final DecimalFormat NUMBER_FORMATTER = new DecimalFormat("0.###");
	public static final DecimalFormat NUMBER_CHANGE_FORMATTER = new DecimalFormat("+0.###;-0.###");
	public static final DecimalFormat PERCENT_CHANGE_FORMATTER = new DecimalFormat("+0.###%;-0.###%");

	public static void editItemInfo(final ItemStack item, final Region region, final Tier tier, final Masterwork masterwork, final Location location) {
		if (item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT monumenta = nbt.getOrCreateCompound(MONUMENTA_KEY);
			if (region == Region.NONE) {
				monumenta.removeKey(Region.KEY);
			} else {
				monumenta.setString(Region.KEY, region.getName());
			}

			if (tier == Tier.NONE) {
				monumenta.removeKey(Tier.KEY);
			} else {
				monumenta.setString(Tier.KEY, tier.getName());
			}

			if (masterwork == Masterwork.NONE) {
				monumenta.removeKey(Masterwork.KEY);
			} else {
				monumenta.setString(Masterwork.KEY, masterwork.getName());
			}

			if (location == Location.NONE) {
				monumenta.removeKey(Location.KEY);
			} else {
				monumenta.setString(Location.KEY, location.getName());
			}

		});
	}

	public static void addLore(final ItemStack item, final int index, final Component line) {
		if (item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBTList<String> lore = nbt.getOrCreateCompound(MONUMENTA_KEY).getStringList(LORE_KEY);
			String serializedLine = MessagingUtils.toMiniMessage(line);
			if (index < lore.size()) {
				lore.add(index, serializedLine);
			} else {
				lore.add(serializedLine);
			}
		});
	}

	public static void removeLore(final ItemStack item, final int index) {
		if (item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return;
			}
			ReadWriteNBTList<String> lore = monumenta.getStringList(LORE_KEY);
			if (!lore.isEmpty()) {
				if (index < lore.size()) {
					lore.remove(index);
				} else {
					lore.remove(lore.size() - 1);
				}
			}
			if (lore.isEmpty()) {
				monumenta.removeKey(LORE_KEY);
				item.lore(null);
			}
		});
	}

	public static void clearLore(final ItemStack item) {
		NBT.modify(item, nbt -> {
			ReadWriteNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return;
			}
			monumenta.removeKey(LORE_KEY);
		});
		item.lore(null);
	}

	public static Component getName(final ItemStack item) {
		return NBT.get(item, nbt -> {
			return getName(nbt);
		});
	}

	public static Component getName(final ReadableNBT nbt) {
		ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
		if (monumenta == null) {
			return Component.empty();
		}
		return MessagingUtils.fromMiniMessage(monumenta.getString(NAME_KEY));
	}

	public static void setName(final ItemStack item, final Component name) {
		if (ItemUtils.isNullOrAir(item)) {
			return;
		}
		NBT.modify(item, nbt -> {
			setName(nbt, name);
		});
	}

	public static void setName(final ReadWriteNBT nbt, final Component name) {
		ReadWriteNBT monumenta = nbt.getOrCreateCompound(MONUMENTA_KEY);
		monumenta.setString(NAME_KEY, MessagingUtils.toMiniMessage(name));
	}

	public static List<Component> getLore(final ItemStack item) {
		return NBT.get(item, nbt -> {
			return getLore(nbt);
		});
	}

	public static List<Component> getLore(final ReadableNBT nbt) {
		List<Component> lore = new ArrayList<>();
		ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
		if (monumenta == null) {
			return lore;
		}
		for (String serializedLine : monumenta.getStringList(LORE_KEY)) {
			lore.add(MessagingUtils.fromMiniMessage(serializedLine));
		}
		return lore;
	}

	public static List<String> getPlainLore(final ReadableNBT nbt) {
		List<String> plainLore = new ArrayList<>();
		for (Component line : getLore(nbt)) {
			plainLore.add(MessagingUtils.plainText(line));
		}
		return plainLore;
	}

	public static void addCharmEffect(final ItemStack item, final int index, final Component line) {
		if (item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBTList<String> charmLore = nbt.getOrCreateCompound(MONUMENTA_KEY).getStringList(CHARM_KEY);
			String serializedLine = MessagingUtils.toMiniMessage(line);
			if (index < charmLore.size()) {
				charmLore.add(index, serializedLine);
			} else {
				charmLore.add(serializedLine);
			}
		});
	}

	public static void removeCharmEffect(final ItemStack item, final int index) {
		if (item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBTList<String> lore = nbt.getOrCreateCompound(MONUMENTA_KEY).getStringList(CHARM_KEY);
			if (!lore.isEmpty() && index < lore.size()) {
				lore.remove(index);
			} else if (!lore.isEmpty()) {
				lore.remove(lore.size() - 1);
			}
		});
	}

	public static List<Component> getCharmEffects(final ItemStack item) {
		return NBT.get(item, nbt -> {
			return getCharmEffects(nbt);
		});
	}

	public static List<Component> getCharmEffects(final ReadableNBT nbt) {
		List<Component> lore = new ArrayList<>();
		ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
		if (monumenta == null) {
			return lore;
		}
		for (String serializedLine : monumenta.getStringList(CHARM_KEY)) {
			lore.add(MessagingUtils.fromMiniMessage(serializedLine));
		}
		return lore;
	}

	public static List<String> getPlainCharmLore(final ReadableNBT nbt) {
		List<String> plainLore = new ArrayList<>();
		for (Component line : getCharmEffects(nbt)) {
			plainLore.add(MessagingUtils.plainText(line));
		}
		return plainLore;
	}

	public static void setCharmPower(final ItemStack item, final int level) {
		if (item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT monumenta = nbt.getOrCreateCompound(MONUMENTA_KEY);
			monumenta.setInteger(CHARM_POWER_KEY, level);
		});
	}

	public static void removeCharmPower(final ItemStack item) {
		if (item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return;
			}
			monumenta.removeKey(CHARM_POWER_KEY);
		});
	}

	public static void setFishQuality(final ItemStack item, final int level) {
		if (item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT monumenta = nbt.getOrCreateCompound(MONUMENTA_KEY);
			monumenta.setInteger(FISH_QUALITY_KEY, level);
		});
	}

	public static void removeFishQuality(final ItemStack item) {
		if (item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return;
			}
			monumenta.removeKey(FISH_QUALITY_KEY);
		});
	}

	public static int getCharmPower(final @Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return 0;
		}
		return NBT.get(item, nbt -> {
			return getCharmPower(nbt);
		});
	}

	public static int getCharmPower(final ReadableNBT nbt) {
		ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
		if (monumenta == null) {
			return 0;
		}
		return monumenta.getInteger(CHARM_POWER_KEY);
	}

	public static int getFishQuality(final @Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return 0;
		}
		return NBT.get(item, nbt -> {
			return getFishQuality(nbt);
		});
	}

	public static int getFishQuality(final ReadableNBT nbt) {
		ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
		if (monumenta == null) {
			return 0;
		}
		return monumenta.getInteger(FISH_QUALITY_KEY);
	}

	public static @Nullable PlayerClass getCharmClass(@Nullable ItemStack itemStack) {
		if (itemStack == null) {
			return null;
		}
		if (isZenithCharm(itemStack)) {
			return null;
		}
		return NBT.get(itemStack, nbt -> {
			ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return null;
			}
			if (!monumenta.hasTag(CHARM_KEY)) {
				return null;
			}
			return getCharmClass(monumenta.getStringList(CHARM_KEY));
		});
	}

	public static @Nullable PlayerClass getCharmClass(@Nullable ReadableNBTList<String> charmLore) {
		if (charmLore == null) {
			return null;
		}

		for (String line : charmLore) {
			for (PlayerClass playerClass : PlayerClass.CLASS_DISPLAY_ORDER) {
				List<AbilityInfo<?>> abilities = new ArrayList<>();
				abilities.addAll(playerClass.abilities());
				abilities.addAll(playerClass.specOne().abilities());
				abilities.addAll(playerClass.specTwo().abilities());
				abilities.add(playerClass.passive());
				if (playerClass.specOne().passive() != null) {
					abilities.add(playerClass.specOne().passive());
				}
				if (playerClass.specTwo().passive() != null) {
					abilities.add(playerClass.specTwo().passive());
				}

				for (AbilityInfo<?> ability : abilities) {
					if (ability.getDisplayName() != null && line.contains(ability.getDisplayName())) {
						return playerClass;
					}
				}
			}
			// The real ability name is "Alchemist Potions", but charms don't use the "s"
			if (line.contains("Alchemist Potion")) {
				return PlayerClass.ALCHEMIST;
			}
			if (line.contains("Fire Elemental Spirit") || line.contains("Ice Elemental Spirit")) {
				return PlayerClass.MAGE;
			}
		}
		return null;
	}

	public static Component getCharmClassComponent(ReadableNBT nbt) {
		ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
		if (monumenta != null) {
			ReadableNBTList<String> charmLore = monumenta.getStringList(CHARM_KEY);
			PlayerClass playerClass = getCharmClass(charmLore);
			if (playerClass != null) {
				return Component.text(playerClass.className(), playerClass.color()).decoration(TextDecoration.ITALIC, false);
			}
		}
		return Component.text("Generalist", TextColor.fromHexString("#9F8F91"));
	}

	public static void addConsumeEffect(final ItemStack item, final EffectType type, final double strength, final int duration) {
		addConsumeEffect(item, type, strength, duration, null);
	}

	public static void addConsumeEffect(final ItemStack item, final EffectType type, final double strength, final int duration, @Nullable ItemStat enchantEffect) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}

		NBT.modify(item, nbt -> {
			ReadWriteNBTCompoundList effects = getOrCreateStock(nbt).getCompoundList(EffectType.KEY);
			ReadWriteNBT effect = effects.addCompound();
			if (enchantEffect != null) {
				effect.setString(EFFECT_ENCHANT_KEY, enchantEffect.getName().replace(" ", ""));
			}
			effect.setString(EFFECT_TYPE_KEY, type.getType());
			effect.setDouble(EFFECT_STRENGTH_KEY, strength);
			effect.setInteger(EFFECT_DURATION_KEY, duration);
		});

		ItemUpdateHelper.generateItemStats(item);
	}

	public static void removeConsumeEffect(final ItemStack item, final EffectType type) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}
		Boolean success = NBT.modify(item, nbt -> {
			ReadWriteNBTCompoundList effects = getEffects(nbt);
			if (effects == null || effects.isEmpty()) {
				return false;
			}
			int i = 0;
			for (ReadWriteNBT effect : effects) {
				if (type.getType().equals(effect.getString(EFFECT_TYPE_KEY))) {
					effects.remove(i);
					break;
				}
				i++;
			}
			return true;
		});

		if (!success) {
			return;
		}

		ItemUpdateHelper.generateItemStats(item);
	}


	public static void removeConsumeEffect(final ItemStack item, final int i) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}
		Boolean success = NBT.modify(item, nbt -> {
			ReadWriteNBTCompoundList effects = getEffects(nbt);
			if (effects == null || effects.isEmpty()) {
				return false;
			}
			effects.remove(i);
			return true;
		});

		if (!success) {
			return;
		}
		ItemUpdateHelper.generateItemStats(item);
	}

	public static boolean isConsumable(final ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return false;
		}

		return NBT.get(item, nbt -> {
			ReadableNBTList<ReadWriteNBT> effects = getEffects(nbt);
			return effects != null && !effects.isEmpty();
		});
	}

	public static @Nullable ReadWriteNBTCompoundList getEffects(final ReadWriteNBT nbt) {
		ReadWriteNBT stock = getStock(nbt);
		if (stock == null) {
			return null;
		}
		return stock.getCompoundList(EffectType.KEY);
	}

	public static @Nullable ReadableNBTList<ReadWriteNBT> getEffects(final ReadableNBT nbt) {
		ReadableNBT stock = getStock(nbt);
		if (stock == null) {
			return null;
		}
		return stock.getCompoundList(EffectType.KEY);
	}

	public static @Nullable ReadWriteNBT getEnchantments(final ReadWriteNBT nbt) {
		ReadWriteNBT stock = getStock(nbt);
		if (stock == null) {
			return null;
		}
		return stock.getCompound(EnchantmentType.KEY);
	}

	public static @Nullable ReadableNBT getEnchantments(final ReadableNBT nbt) {
		ReadableNBT stock = getStock(nbt);
		if (stock == null) {
			return null;
		}
		return stock.getCompound(EnchantmentType.KEY);
	}

	public static boolean hasEnchantments(final @Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return false;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT enchantments = getEnchantments(nbt);
			return enchantments != null;
		});
	}

	public static int getEnchantmentLevel(final @Nullable ItemStack item, final EnchantmentType type) {
		if (item == null || item.getType() == Material.AIR) {
			return 0;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT enchantments = getEnchantments(nbt);
			return getEnchantmentLevel(enchantments, type);
		});
	}

	public static int getEnchantmentLevel(final @Nullable ReadableNBT enchantments, final EnchantmentType type) {
		if (enchantments == null) {
			return 0;
		}

		ReadableNBT enchantment = enchantments.getCompound(type.getName());
		if (enchantment == null) {
			return 0;
		}

		return enchantment.getInteger(LEVEL_KEY);
	}

	public static void setEnchantments(ReadWriteNBT nbt, @Nullable ReadableNBT enchantments) {
		ReadWriteNBT stock = getOrCreateStock(nbt);
		stock.removeKey(EnchantmentType.KEY);
		if (enchantments != null) {
			ReadWriteNBT newEnchantments = stock.getOrCreateCompound(EnchantmentType.KEY);
			newEnchantments.mergeCompound(enchantments);
		}
	}

	public static void addEnchantment(final @Nullable ItemStack item, final EnchantmentType type, final int level) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT enchantment = getOrCreateStock(nbt).getOrCreateCompound(EnchantmentType.KEY).getOrCreateCompound(type.getName());
			enchantment.setInteger(LEVEL_KEY, level);
		});

		if (type.getEnchantment() != null || type == EnchantmentType.UNBREAKABLE) {
			ItemUpdateHelper.regenerateStats(item);
		}
	}

	public static void removeEnchantment(final @Nullable ItemStack item, final EnchantmentType type) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT enchantments = getEnchantments(nbt);
			if (enchantments == null) {
				return;
			}

			enchantments.removeKey(type.getName());
		});

		if (type.getEnchantment() != null || type == EnchantmentType.UNBREAKABLE) {
			ItemUpdateHelper.regenerateStats(item);
		}
	}

	public static boolean hasEnchantment(@Nullable ItemStack item, EnchantmentType type) {
		return getEnchantmentLevel(item, type) > 0;
	}

	public static boolean hasAssignedWorld(final @Nullable ItemStack item) {
		if (ItemUtils.isNullOrAir(item)) {
			return false;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return false;
			}
			ReadableNBT modified = monumenta.getCompound(PLAYER_MODIFIED_KEY);
			if (modified == null) {
				return false;
			}
			return modified.hasTag(ASSIGNED_WORLD_KEY);
		});
	}

	public static @Nullable String getAssignedWorld(final @Nullable ItemStack item) {
		if (ItemUtils.isNullOrAir(item)) {
			return null;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return null;
			}
			ReadableNBT modified = monumenta.getCompound(PLAYER_MODIFIED_KEY);
			if (modified == null) {
				return null;
			}
			String worldName = modified.getString(ASSIGNED_WORLD_KEY);
			if (worldName == null || worldName.isEmpty()) {
				return null;
			}
			return worldName;
		});
	}

	public static void removeAssignedWorld(final @Nullable ItemStack item) {
		if (ItemUtils.isNullOrAir(item)) {
			return;
		}

		NBT.modify(item, nbt -> {
			ReadWriteNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return;
			}
			ReadWriteNBT modified = monumenta.getCompound(PLAYER_MODIFIED_KEY);
			if (modified == null) {
				return;
			}
			modified.removeKey(ASSIGNED_WORLD_KEY);
			if (modified.getKeys().isEmpty()) {
				monumenta.removeKey(PLAYER_MODIFIED_KEY);
				if (monumenta.getKeys().isEmpty()) {
					nbt.removeKey(MONUMENTA_KEY);
				}
			}
		});
	}

	public static void addAssignedWorld(final @Nullable ItemStack item, String worldName) {
		if (ItemUtils.isNullOrAir(item) || !InventoryUtils.containsSpecialLore(item)) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT modified = addPlayerModified(nbt);
			modified.setString(ASSIGNED_WORLD_KEY, worldName);
		});
	}

	public static boolean checkAssignedWorld(final @Nullable ItemStack item, String worldName) {
		if (ItemUtils.isNullOrAir(item)) {
			return true;
		}

		String itemWorldName = getAssignedWorld(item);
		if (itemWorldName == null) {
			return true;
		}

		return itemWorldName.equals(worldName);
	}

	public static boolean hasPlayerModified(final @Nullable ItemStack item) {
		if (ItemUtils.isNullOrAir(item)) {
			return false;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return false;
			}
			return monumenta.hasTag(PLAYER_MODIFIED_KEY);
		});
	}

	public static @Nullable ReadWriteNBT getPlayerModified(final ReadWriteNBT nbt) {
		ReadWriteNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
		if (monumenta == null) {
			ReadWriteNBT tag = nbt.getCompound("tag");
			if (tag != null) {
				return getPlayerModified(tag);
			}
			return null;
		}
		return monumenta.getCompound(PLAYER_MODIFIED_KEY);
	}

	public static @Nullable ReadableNBT getPlayerModified(final ReadableNBT nbt) {
		ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
		if (monumenta == null) {
			ReadableNBT tag = nbt.getCompound("tag");
			if (tag != null) {
				return getPlayerModified(tag);
			}
			return null;
		}
		return monumenta.getCompound(PLAYER_MODIFIED_KEY);
	}

	public static void removePlayerModified(final ReadWriteNBT nbt) {
		ReadWriteNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
		if (monumenta == null) {
			return;
		}
		monumenta.removeKey(PLAYER_MODIFIED_KEY);
		if (monumenta.getKeys().isEmpty()) {
			nbt.removeKey(MONUMENTA_KEY);
		}
	}

	public static ReadWriteNBT addPlayerModified(final ReadWriteNBT nbt) {
		return nbt.getOrCreateCompound(MONUMENTA_KEY).getOrCreateCompound(PLAYER_MODIFIED_KEY);
	}

	public static @Nullable ItemStack copyPlayerModified(final @Nullable ItemStack item, @Nullable ItemStack newItem) {
		if (ItemUtils.isNullOrAir(item) || newItem == null || newItem.getType() == Material.AIR) {
			return null;
		}

		ReadableNBT itemNBT = NBT.readNbt(item);
		ReadableNBT playerModified = getPlayerModified(itemNBT);
		if (playerModified == null) {
			return newItem;
		}

		NBT.modify(newItem, nbt -> {
			addPlayerModified(nbt).mergeCompound(playerModified);
		});

		ItemUpdateHelper.generateItemStats(newItem);
		return newItem;
	}

	public static @Nullable String getPlayerCustomName(final @Nullable ItemStack item) {
		if (ItemUtils.isNullOrAir(item)) {
			return null;
		}

		return NBT.get(item, nbt -> {
			ReadableNBT playerModified = getPlayerModified(nbt);
			if (playerModified != null) {
				return playerModified.getString(PLAYER_CUSTOM_NAME_KEY);
			}
			return null;
		});
	}

	public static @Nullable ReadWriteNBT getInfusions(final ReadWriteNBT nbt) {
		ReadWriteNBT modified = getPlayerModified(nbt);
		if (modified == null) {
			return null;
		}
		return modified.getCompound(InfusionType.KEY);
	}

	public static @Nullable ReadableNBT getInfusions(final ReadableNBT nbt) {
		ReadableNBT modified = getPlayerModified(nbt);
		if (modified == null) {
			return null;
		}
		return modified.getCompound(InfusionType.KEY);
	}

	public static int getInfusionLevel(final @Nullable ItemStack item, final @Nullable InfusionType type) {
		if (item == null || item.getType() == Material.AIR) {
			return 0;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT infusions = getInfusions(nbt);
			return getInfusionLevel(infusions, type);
		});
	}

	public static int getInfusionLevel(final @Nullable ReadableNBT infusions, final @Nullable InfusionType type) {
		if (type == null) {
			return 0;
		}
		if (infusions == null || type.getName() == null) {
			return 0;
		}

		ReadableNBT infusion = infusions.getCompound(type.getName());
		if (infusion == null) {
			return 0;
		}

		return infusion.getInteger(LEVEL_KEY);
	}

	public static @Nullable UUID getInfuser(final @Nullable ItemStack item, final @Nullable InfusionType type) {
		if (ItemUtils.isNullOrAir(item) || type == null || type.getName() == null) {
			return null;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT infusions = getInfusions(nbt);
			if (infusions == null) {
				return null;
			}
			ReadableNBT infusion = infusions.getCompound(type.getName());
			if (infusion == null) {
				return null;
			}
			String uuid = infusion.getString(INFUSER_KEY);
			if (uuid == null || uuid.isEmpty()) {
				return null;
			}
			try {
				return UUID.fromString(uuid);
			} catch (IllegalArgumentException e) { // bad item format
				return null;
			}
		});
	}

	public static @Nullable String getInfuserNpc(final @Nullable ItemStack item, final @Nullable InfusionType type) {
		if (ItemUtils.isNullOrAir(item) || type == null || type.getName() == null) {
			return null;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT infusions = getInfusions(nbt);
			if (infusions == null) {
				return null;
			}
			ReadableNBT infusion = infusions.getCompound(type.getName());
			if (infusion == null) {
				return null;
			}
			String npcName = infusion.getString(INFUSER_NPC_KEY);
			if (npcName == null || npcName.isEmpty()) {
				return null;
			}
			return npcName;
		});
	}

	public static void setInfusions(ReadWriteNBT nbt, @Nullable ReadableNBT infusions) {
		ReadWriteNBT stock = addPlayerModified(nbt);
		stock.removeKey(InfusionType.KEY);
		if (infusions != null) {
			ReadWriteNBT newInfusions = stock.getOrCreateCompound(InfusionType.KEY);
			newInfusions.mergeCompound(infusions);
		}
	}

	public static void addInfusion(final @Nullable ItemStack item, final InfusionType type, final int level, final UUID infuser) {
		addInfusion(item, type, level, infuser, true);
	}

	public static void addInfusion(final @Nullable ItemStack item, final InfusionType type, final int level, final UUID infuser, boolean updateItem) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT infusion = addPlayerModified(nbt).getOrCreateCompound(InfusionType.KEY).getOrCreateCompound(type.getName());
			infusion.setInteger(LEVEL_KEY, level);
			infusion.setString(INFUSER_KEY, infuser.toString());
		});
		if (updateItem) {
			ItemUpdateHelper.generateItemStats(item);
		}
	}

	public static void addInfusion(final @Nullable ItemStack item, final InfusionType type, final int level, final String npcName, boolean updateItem) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT infusion = addPlayerModified(nbt).getOrCreateCompound(InfusionType.KEY).getOrCreateCompound(type.getName());
			infusion.setInteger(LEVEL_KEY, level);
			infusion.setString(INFUSER_NPC_KEY, npcName);
		});
		if (updateItem) {
			ItemUpdateHelper.generateItemStats(item);
		}
	}

	public static void removeInfusion(final ItemStack item, final InfusionType type) {
		removeInfusion(item, type, true);
	}

	public static void removeInfusion(final @Nullable ItemStack item, final InfusionType type, boolean updateItem) {
		if (item == null || item.getType() == Material.AIR || type == null) {
			return;
		}
		boolean success = NBT.modify(item, nbt -> {
			ReadWriteNBT infusions = getInfusions(nbt);
			if (infusions == null) {
				return false;
			}
			infusions.removeKey(type.getName());
			return true;
		});
		if (success && updateItem) {
			ItemUpdateHelper.generateItemStats(item);
		}
	}

	public static boolean hasInfusion(@Nullable ItemStack item, InfusionType type) {
		return getInfusionLevel(item, type) > 0;
	}

	public static boolean hasNonCopyableInfusion(@Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return false;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT infusions = getInfusions(nbt);
			if (infusions == null) {
				return false;
			}
			int possibleProblems = infusions.getKeys().size();

			if (getInfusionLevel(infusions, InfusionType.SOULBOUND) > 0) {
				possibleProblems--;
			}

			return possibleProblems > 0;
		});
	}

	public static boolean checkOwnership(Player player, ItemStack item) {
		if (!hasInfusion(item, InfusionType.OWNED)) {
			return true;
		}
		String infuserGuild = getInfuserNpc(item, InfusionType.OWNED);
		UUID infuserPlayer = getInfuser(item, InfusionType.OWNED);
		if (infuserGuild != null && infuserGuild.contains("guild#")) { // guild case, check permissions
			Long guildPlotId = Long.parseLong(infuserGuild.substring(6));
			Group guild = LuckPermsIntegration.getLoadedGuildByPlotId(guildPlotId);
			return guild == null || GuildPermission.GUILD_OWNED_INFUSION.hasAccess(guild, player);
		} else {
			return infuserPlayer != null && infuserPlayer.equals(player.getUniqueId()); // player case
		}
	}

	public static boolean isOwnable(ItemStack item) {
		if (item == null) {
			return false;
		}

		if (item.getAmount() != 1) {
			return false;
		}

		switch (getTier(item)) {
			case ZENITH_CHARM:
			case CURRENCY:
			case EVENT_CURRENCY:
				return false;
			case SHULKER_BOX:
			case QUEST_COMPASS:
				return true;
			default:
				break;
		}

		Region region = getRegion(item);
		return region == Region.VALLEY || region == Region.ISLES || region == Region.RING;
	}

	public static @Nullable ReadWriteNBTCompoundList getAttributes(final ReadWriteNBT nbt) {
		ReadWriteNBT stock = getStock(nbt);
		if (stock == null) {
			return null;
		}
		return stock.getCompoundList(AttributeType.KEY);
	}

	public static @Nullable ReadableNBTList<ReadWriteNBT> getAttributes(final ReadableNBT nbt) {
		ReadableNBT stock = getStock(nbt);
		if (stock == null) {
			return null;
		}
		return stock.getCompoundList(AttributeType.KEY);
	}

	public static boolean hasAttributeInSlot(final @Nullable ItemStack item, final Slot slot) {
		if (item == null || item.getType() == Material.AIR) {
			return false;
		}
		return NBT.get(item, nbt -> {
			ReadableNBTList<ReadWriteNBT> attributes = getAttributes(nbt);
			if (attributes == null) {
				return false;
			}
			for (ReadableNBT attribute : attributes) {
				if (attribute.getString(Slot.KEY).equals(slot.getName())) {
					return true;
				}
			}
			return false;
		});
	}

	public static double getAttributeAmount(final @Nullable ReadableNBTList<ReadWriteNBT> attributes, final AttributeType type, final Operation operation, final Slot slot) {
		if (attributes == null) {
			return 0;
		}

		for (ReadableNBT attribute : attributes) {
			if (attribute.getString(ATTRIBUTE_NAME_KEY).equals(type.getName()) && attribute.getString(Operation.KEY).equals(operation.getName()) && attribute.getString(Slot.KEY).equals(slot.getName())) {
				return attribute.getDouble(AMOUNT_KEY);
			}
		}

		return 0;
	}

	public static double getAttributeAmount(final @Nullable ItemStack item, final AttributeType type, final Operation operation, final Slot slot) {
		if (item == null || item.getType() == Material.AIR) {
			return 0;
		}
		return NBT.get(item, nbt -> {
			ReadableNBTList<ReadWriteNBT> compound = getAttributes(nbt);

			return getAttributeAmount(compound, type, operation, slot);
		});
	}

	public static void setAttributes(ReadWriteNBT nbt, @Nullable ReadableNBTList<ReadWriteNBT> attributes) {
		ReadWriteNBT stock = getOrCreateStock(nbt);
		ReadWriteNBTCompoundList newAttributes = stock.getCompoundList(AttributeType.KEY);
		newAttributes.clear();
		if (attributes != null) {
			for (ReadWriteNBT attr : attributes) {
				newAttributes.addCompound().mergeCompound(attr);
			}
		}
	}

	public static void addAttribute(final ItemStack item, final AttributeType type, final double amount, final Operation operation, final Slot slot) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}

		NBT.modify(item, nbt -> {
			ReadWriteNBTCompoundList attributes = getOrCreateStock(nbt).getCompoundList(AttributeType.KEY);
			// remove previous attribute before adding
			attributes.removeIf((attribute) ->
				attribute.getString(ATTRIBUTE_NAME_KEY).equals(type.getName()) && attribute.getString(Operation.KEY).equals(operation.getName()) && attribute.getString(Slot.KEY).equals(slot.getName()));
			ReadWriteNBT attribute = attributes.addCompound();
			attribute.setString(ATTRIBUTE_NAME_KEY, type.getName());
			attribute.setString(Operation.KEY, operation.getName());
			attribute.setDouble(AMOUNT_KEY, amount);
			attribute.setString(Slot.KEY, slot.getName());
		});

		EquipmentSlot equipmentSlot = slot.getEquipmentSlot();
		if (type.getAttribute() != null && equipmentSlot != null) {
			ItemUpdateHelper.regenerateStats(item);
		}
	}

	public static void removeAttribute(final ItemStack item, final AttributeType type, final Operation operation, final Slot slot) {
		if (item.getType() == Material.AIR) {
			return;
		}
		boolean success = NBT.modify(item, nbt -> {
			ReadWriteNBTCompoundList attributes = getAttributes(nbt);

			if (attributes == null) {
				return false;
			}

			attributes.removeIf((attribute) ->
				attribute.getString(ATTRIBUTE_NAME_KEY).equals(type.getName()) && attribute.getString(Operation.KEY).equals(operation.getName()) && attribute.getString(Slot.KEY).equals(slot.getName()));
			return true;
		});

		if (!success) {
			return;
		}

		EquipmentSlot equipmentSlot = slot.getEquipmentSlot();
		if (type.getAttribute() != null && equipmentSlot != null) {
			ItemUpdateHelper.regenerateStats(item);
		}
	}

	public static Region getRegion(final @Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return Region.NONE;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return ItemUtils.isShulkerBox(item.getType()) ? Region.SHULKER_BOX : Region.NONE;
			}

			String regionString = monumenta.getString(Region.KEY);
			if (regionString != null && !regionString.isEmpty()) {
				return Region.getRegion(regionString);
			}

			if (ItemUtils.isShulkerBox(item.getType())) {
				return Region.SHULKER_BOX;
			}

			return Region.NONE;
		});
	}

	public static Tier getTier(final @Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return Tier.NONE;
		}
		Tier tier = NBT.get(item, nbt -> {
			return getTier(nbt);
		});
		return tier == Tier.NONE && ItemUtils.isShulkerBox(item.getType()) ? Tier.SHULKER_BOX : tier;
	}

	public static Tier getTier(final ReadableNBT nbt) {
		ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
		if (monumenta == null) {
			return Tier.NONE;
		}

		String tierString = monumenta.getString(Tier.KEY);
		if (tierString != null && !tierString.isEmpty()) {
			return Tier.getTier(tierString);
		}

		return Tier.NONE;
	}

	public static Masterwork getMasterwork(final @Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return Masterwork.NONE;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return Masterwork.NONE;
			}

			if (getRegion(item) != Region.RING) {
				return Masterwork.NONE;
			}

			String tierString = monumenta.getString(Masterwork.KEY);
			if (tierString != null && !tierString.isEmpty()) {
				return Masterwork.getMasterwork(tierString);
			}

			return Masterwork.NONE;
		});
	}

	public static Location getLocation(final @Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return Location.NONE;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return Location.NONE;
			}

			String locationString = monumenta.getString(Location.KEY);
			if (locationString != null && !locationString.isEmpty()) {
				return Location.getLocation(locationString);
			}

			return Location.NONE;
		});
	}

	public static boolean isDirty(final @Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return false;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return false;
			}

			return monumenta.hasTag(DIRTY_KEY);
		});
	}

	public static void removeDirty(final @Nullable ItemStack item) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT monumenta = nbt.getCompound(MONUMENTA_KEY);
			if (monumenta == null) {
				return;
			}

			monumenta.removeKey(DIRTY_KEY);
			if (monumenta.getKeys().isEmpty()) {
				nbt.removeKey(MONUMENTA_KEY);
			}
		});
	}

	@SuppressWarnings("PointlessNullCheck")
	public static void cleanIfNecessary(final @Nullable ItemStack item) {
		if (item != null && isDirty(item)) {
			ItemUpdateHelper.generateItemStats(item);
			removeDirty(item);
		}
	}

	public static int getShulkerSlots(ItemStack item) {
		return NBT.get(item, nbt -> {
			return nbt.resolveOrDefault(MONUMENTA_KEY + "." + STOCK_KEY + "." + SHULKER_SLOTS_KEY, 27);
		});
	}

	public static int getCustomInventoryItemTypesLimit(ItemStack item) {
		return NBT.get(item, nbt -> {
			return nbt.resolveOrDefault(MONUMENTA_KEY + "." + STOCK_KEY + "." + CUSTOM_INVENTORY_TYPES_LIMIT_KEY, 0);
		});
	}

	public static int getCustomInventoryItemsPerTypeLimit(ItemStack item) {
		return NBT.get(item, nbt -> {
			return nbt.resolveOrDefault(MONUMENTA_KEY + "." + STOCK_KEY + "." + CUSTOM_INVENTORY_ITEMS_PER_TYPE_LIMIT_KEY, 0);
		});
	}

	public static int getCustomInventoryTotalItemsLimit(ItemStack item) {
		return NBT.get(item, nbt -> {
			return nbt.resolveOrDefault(MONUMENTA_KEY + "." + STOCK_KEY + "." + CUSTOM_INVENTORY_TOTAL_ITEMS_LIMIT_KEY, 0);
		});
	}

	/*
	 * Checks if an item is a quiver, i.e. is a tipped arrow with the tag Monumenta.Stock.IsQuiver set to true.
	 */
	public static boolean isQuiver(@Nullable ItemStack item) {
		if (item == null || item.getType() != Material.TIPPED_ARROW) {
			return false;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT stock = getStock(nbt);
			if (stock == null) {
				return false;
			}
			return stock.getBoolean(IS_QUIVER_KEY);
		});
	}

	public static boolean isArrowTransformingQuiver(@Nullable ItemStack item) {
		return isQuiver(item) && "Shaman's Quiver".equals(ItemUtils.getPlainNameIfExists(item));
	}

	public static void setArrowTransformMode(@Nullable ItemStack item, QuiverListener.ArrowTransformMode arrowTransformMode) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			addPlayerModified(nbt).setString(QUIVER_ARROW_TRANSFORM_MODE_KEY, arrowTransformMode.name().toUpperCase(Locale.ROOT));
		});
	}

	public static QuiverListener.ArrowTransformMode getArrowTransformMode(ItemStack item) {
		return NBT.get(item, nbt -> {
			return nbt.resolveOrDefault(MONUMENTA_KEY + "." + PLAYER_MODIFIED_KEY + "." + QUIVER_ARROW_TRANSFORM_MODE_KEY, QuiverListener.ArrowTransformMode.NONE);
		});
	}

	public static void setQuiverArrowPreference(@Nullable ItemStack item, @Nullable ItemStack preferredArrow) {
		if (ItemUtils.isNullOrAir(item) || !hasInfusion(item, InfusionType.AMMUNITION)) {
			return;
		}
		NBT.modify(item, nbt -> {
			ReadWriteNBT infusion = addPlayerModified(nbt)
				.getOrCreateCompound(InfusionType.KEY)
				.getOrCreateCompound(InfusionType.AMMUNITION.getName());
			if (ItemUtils.isNullOrAir(preferredArrow)) {
				infusion.removeKey(AMMUNITION_PREFERRED_ARROW_NAME_KEY);
				return;
			}
			String preferenceName = ItemUtils.getPlainNameOrDefault(preferredArrow);
			if (preferenceName == null || preferenceName.isBlank()) {
				infusion.removeKey(AMMUNITION_PREFERRED_ARROW_NAME_KEY);
				return;
			}
			infusion.setString(AMMUNITION_PREFERRED_ARROW_NAME_KEY, preferenceName);
		});
	}

	public static @Nullable String getQuiverArrowPreferenceName(@Nullable ItemStack item) {
		if (ItemUtils.isNullOrAir(item)) {
			return null;
		}
		return NBT.get(item, nbt -> {
			ReadableNBT infusions = getInfusions(nbt);
			if (infusions == null) {
				return null;
			}
			ReadableNBT infusion = infusions.getCompound(InfusionType.AMMUNITION.getName());
			if (infusion == null) {
				return null;
			}
			String stored = infusion.getString(AMMUNITION_PREFERRED_ARROW_NAME_KEY);
			return stored == null || stored.isBlank() ? null : stored;
		});
	}

	public static boolean isUpgradedLimeTesseract(@Nullable ItemStack item) {
		return item != null
			&& item.getType() == Material.LIME_STAINED_GLASS
			&& "Tesseract of Knowledge (u)".equals(ItemUtils.getPlainNameIfExists(item));
	}

	public static int getCharges(ItemStack item) {
		return NBT.get(item, nbt -> {
			return nbt.resolveOrDefault(MONUMENTA_KEY + "." + PLAYER_MODIFIED_KEY + "." + CHARGES_KEY, 0);
		});
	}

	public static void setCharges(@Nullable ItemStack item, int charges) {
		if (item == null || item.getType() == Material.AIR) {
			return;
		}
		NBT.modify(item, nbt -> {
			addPlayerModified(nbt).setInteger(CHARGES_KEY, charges);
		});
	}

	public static boolean isMaterial(@Nullable ItemStack item) {
		return item != null && getEnchantmentLevel(item, EnchantmentType.MATERIAL) > 0;
	}

	public static @Nullable CharmManager.CharmType getCharmType(@Nullable ItemStack item) {
		if (item == null) {
			return null;
		}
		for (CharmManager.CharmType charmType : CharmManager.CharmType.values()) {
			if (charmType.isCharm(item)) {
				return charmType;
			}
		}
		return null;
	}

	public static boolean isCharm(@Nullable ItemStack item) {
		Tier tier = getTier(item);
		return isCharm(tier);
	}

	public static boolean isCharm(final ReadableNBT nbt) {
		Tier tier = getTier(nbt);
		return isCharm(tier);
	}

	public static boolean isCharm(Tier tier) {
		return isNormalCharm(tier) || isZenithCharm(tier);
	}

	public static boolean isNormalCharm(Tier tier) {
		return tier == Tier.CHARM || tier == Tier.RARE_CHARM || tier == Tier.ARTIFACT_CHARM || tier == Tier.EPIC_CHARM || tier == Tier.LEGACY_CHARM;
	}

	public static boolean isNormalCharm(@Nullable ItemStack item) {
		Tier tier = getTier(item);
		return isNormalCharm(tier);
	}

	public static boolean isZenithCharm(Tier tier) {
		return tier == Tier.ZENITH_CHARM;
	}

	public static boolean isZenithCharm(@Nullable ItemStack item) {
		Tier tier = getTier(item);
		return isZenithCharm(tier);
	}

	public static boolean isFish(Tier tier) {
		return tier == Tier.FISH;
	}

	public static boolean isFish(@Nullable ItemStack item) {
		Tier tier = getTier(item);
		return isFish(tier);
	}

	// Returns true if the item has mainhand attack damage OR doesn't have mainhand projectile damage (i.e. any ranged weapon that is not also a melee weapon)
	public static boolean isNotExclusivelyRanged(@Nullable ItemStack item) {
		return item != null && !ItemUtils.isArrow(item) && !ItemUtils.isAlchemistItem(item) && (getAttributeAmount(item, AttributeType.ATTACK_DAMAGE_ADD, Operation.ADD, Slot.MAINHAND) > 0 || getAttributeAmount(item, AttributeType.PROJECTILE_DAMAGE_ADD, Operation.ADD, Slot.MAINHAND) == 0);
	}

	// returns if an item list exists (accepts read only and read/write)
	public static boolean hasItemList(ReadableNBT nbt) {
		ReadableNBT playerModified = getPlayerModified(nbt);
		if (playerModified == null) {
			return false;
		}
		return playerModified.getCompoundList(ITEMS_KEY) != null;
	}

	// get item list (read/write)
	public static ReadWriteNBTCompoundList getItemList(ReadWriteNBT nbt) {
		return addPlayerModified(nbt).getCompoundList(ITEMS_KEY);
	}

	// get item list (read only)
	public static @Nullable ReadableNBTList<ReadWriteNBT> getItemList(ReadableNBT nbt) {
		ReadableNBT playerModified = getPlayerModified(nbt);
		if (playerModified == null) {
			return null;
		}
		return playerModified.getCompoundList(ITEMS_KEY);
	}
}
