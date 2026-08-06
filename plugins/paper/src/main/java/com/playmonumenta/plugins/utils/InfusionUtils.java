package com.playmonumenta.plugins.utils;

import com.playmonumenta.plugins.itemstats.enums.InfusionType;
import com.playmonumenta.plugins.itemstats.enums.Region;
import com.playmonumenta.plugins.itemupdater.ItemUpdateHelper;
import com.playmonumenta.plugins.listeners.AuditListener;
import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.exceptions.WrapperCommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public class InfusionUtils {
	public static final String PULSATING_GOLD = "epic:r1/items/currency/pulsating_gold";
	public static final String PULSATING_EMERALD = "epic:r2/items/currency/pulsating_emerald";
	public static final String PULSATING_DIAMOND = "epic:r3/items/currency/pulsating_diamond";

	public enum ExperienceEquivalence {
		LEVEL_1(1, 40, ExperienceUtils.LEVEL_40, "epic:items/currency/lesser_infusion_crystal"),
		LEVEL_2(2, 50, ExperienceUtils.LEVEL_50, "epic:items/currency/intermediate_infusion_crystal"),
		LEVEL_3(3, 60, ExperienceUtils.LEVEL_60, "epic:items/currency/greater_infusion_crystal"),
		LEVEL_4(4, 70, ExperienceUtils.LEVEL_70, "epic:items/currency/refined_infusion_crystal");

		private final int mInfusionLevel;
		private final int mExperienceLevel;
		private final int mExperience;
		private final String mEquivalentCrystal;

		ExperienceEquivalence(int infusionLevel, int experienceLevel, int experience, String infusionCrystalPath) {
			mInfusionLevel = infusionLevel;
			mExperienceLevel = experienceLevel;
			mExperience = experience;
			mEquivalentCrystal = infusionCrystalPath;
		}

		public static int getExpCost(int infusionLevel) {
			for (ExperienceEquivalence expEquiv : values()) {
				if (infusionLevel == expEquiv.mInfusionLevel) {
					return expEquiv.mExperience;
				}
			}
			return -1;
		}

		public static int getLevelCost(int infusionLevel) {
			for (ExperienceEquivalence expEquiv : values()) {
				if (infusionLevel == expEquiv.mInfusionLevel) {
					return expEquiv.mExperienceLevel;
				}
			}
			return -1;
		}

		public static String getCrystal(int infusionLevel) {
			for (ExperienceEquivalence expEquiv : values()) {
				if (infusionLevel == expEquiv.mInfusionLevel) {
					return expEquiv.mEquivalentCrystal;
				}
			}
			return "";
		}
	}

	public enum InfusionSelection {
		VITALITY("vitality", InfusionType.VITALITY, TextColor.fromHexString("#FF8C00"), Material.ORANGE_STAINED_GLASS_PANE),
		TENACITY("tenacity", InfusionType.TENACITY, TextColor.fromCSSHexString("#A9A9A9"), Material.BLACK_STAINED_GLASS_PANE),
		VIGOR("vigor", InfusionType.VIGOR, TextColor.fromHexString("#FF0000"), Material.RED_STAINED_GLASS_PANE),
		FOCUS("focus", InfusionType.FOCUS, TextColor.fromHexString("#FFFF00"), Material.YELLOW_STAINED_GLASS_PANE),
		PERSPICACITY("perspicacity", InfusionType.PERSPICACITY, TextColor.fromHexString("#6666FF"), Material.LIGHT_BLUE_STAINED_GLASS_PANE),
		ACUMEN("acumen", InfusionType.ACUMEN, TextColor.fromHexString("#32CD32"), Material.LIME_STAINED_GLASS_PANE),
		REFUND("refund", null, NamedTextColor.WHITE, Material.GRINDSTONE);

		private final String mLabel;
		private final @Nullable InfusionType mInfusionType;
		private final TextColor mColor;
		private final Material mMaterial;

		InfusionSelection(String label, @Nullable InfusionType infusionType, TextColor color, Material material) {
			mLabel = label;
			mInfusionType = infusionType;
			mColor = color;
			mMaterial = material;
		}

		public static InfusionSelection getByType(InfusionType infusionType) {
			for (InfusionSelection infusionSelection : values()) {
				if (infusionSelection.mInfusionType == infusionType) {
					return infusionSelection;
				}
			}
			return REFUND;
		}

		public String getLabel() {
			return mLabel;
		}

		public String getCapitalizedLabel() {
			return StringUtils.capitalizeWords(mLabel);
		}

		public @Nullable InfusionType getInfusionType() {
			return mInfusionType;
		}

		public TextColor getColor() {
			return mColor;
		}

		public Material getMaterial() {
			return mMaterial;
		}
	}

	public static void refundInfusion(ItemStack item, Player player) throws WrapperCommandSyntaxException {
		Region region = ItemStatUtils.getRegion(item);
		int refundMaterials = 0;

		//Calculate refund amount
		// First level is free and we calculate based on the level below current.
		int infuseLevel = getInfuseLevel(item) - 1;
		int costMult = getCostMultiplierWithCheck(item);
		while (infuseLevel > 0) {
			refundMaterials += (costMult * (int) Math.pow(2, infuseLevel - 1)) * item.getAmount();
			infuseLevel--;
		}

		int level = getInfuseLevel(item);
		if (level < 1 || level > 4) {
			throw CommandAPI.failWithString("Invalid item. Item must be infused!");
		}
		UUID infuser = null;

		//Remove the infusion enchants from the item
		for (InfusionSelection sel : InfusionSelection.values()) {
			InfusionType infusionType = sel.getInfusionType();
			if (infusionType != null) {
				ItemStatUtils.removeInfusion(item, infusionType, false);
				infuser = ItemStatUtils.getInfuser(item, infusionType);
			}
		}
		if (infuser == null) {
			infuser = player.getUniqueId();
		}

		ItemUpdateHelper.generateItemStats(item);
		if (refundMaterials > 0 && region != null) {
			giveMaterials(player, region, refundMaterials);
		}

		giveInfusionCrystalsUpTo(level, player, infuser);

		AuditListener.logPlayer("[Infusion] Refund - player=" + player.getName() + ", item='" + ItemUtils.getPlainName(item) + "', from level=" + level + ", stack size=" + item.getAmount()
			+ ", refunded material count=" + refundMaterials);

		if (!ItemStatUtils.checkOwnership(player, item)) {
			AuditListener.logPlayer("[Ownership Tracker] Player " + player.getName() + " changed an item ('" + ItemUtils.getPlainName(item) + "') that was not Owned by them.");
		}
	}

	private static void giveMaterials(Player player, Region region, int refundMaterials) throws WrapperCommandSyntaxException {
		ItemStack stack;
		if (region.equals(Region.VALLEY)) {
			stack = InventoryUtils.getItemFromLootTable(player, NamespacedKeyUtils.fromString(PULSATING_GOLD));
		} else if (region.equals(Region.ISLES)) {
			stack = InventoryUtils.getItemFromLootTable(player, NamespacedKeyUtils.fromString(PULSATING_EMERALD));
		} else if (region.equals(Region.RING)) {
			stack = InventoryUtils.getItemFromLootTable(player, NamespacedKeyUtils.fromString(PULSATING_DIAMOND));
		} else {
			throw CommandAPI.failWithString("Item must have a Region tag!");
		}
		if (stack != null) {
			stack.setAmount(refundMaterials);
			InventoryUtils.giveItem(player, stack);
			return;
		}
		throw CommandAPI.failWithString("ERROR while refunding infusion (failed to get loot table). Please contact a moderator if you see this message!");
	}

	public static int calcInfuseCost(ItemStack item) throws WrapperCommandSyntaxException {
		// First level is free
		int infuseLvl = getInfuseLevel(item);
		int cost = getCostMultiplierWithCheck(item);
		// Special case for first level
		if (infuseLvl == 0) {
			cost = 0;
		} else if (infuseLvl <= 3) {
			cost *= (int) Math.pow(2, infuseLvl - 1);
		} else {
			throw CommandAPI.failWithString("Items may only be infused 4 times!");
		}
		return cost;
	}

	public static int getInfuseLevel(ItemStack item) {
		return ItemStatUtils.getInfusionLevel(item, InfusionType.ACUMEN) + ItemStatUtils.getInfusionLevel(item, InfusionType.FOCUS)
			+ ItemStatUtils.getInfusionLevel(item, InfusionType.PERSPICACITY) + ItemStatUtils.getInfusionLevel(item, InfusionType.TENACITY)
			+ ItemStatUtils.getInfusionLevel(item, InfusionType.VIGOR) + ItemStatUtils.getInfusionLevel(item, InfusionType.VITALITY);
	}

	private static int getCostMultiplierWithCheck(ItemStack item) throws WrapperCommandSyntaxException {
		int mult = getCostMultiplier(item);
		if (mult < 0) {
			throw CommandAPI.failWithString("Invalid item tier. Only Common and higher tiered items are able to be infused!");
		}
		return mult;
	}

	/**
	 * Gets the infusion cost multiplier for the given item, or -1 if the item is not of a tier that can be infused.
	 */
	public static int getCostMultiplier(ItemStack item) {
		if (ItemStatUtils.getRegion(item) == Region.RING) {
			return 3;
		}

		return switch (ItemStatUtils.getTier(item)) {
			case COMMON, UNCOMMON, UNIQUE, EVENT, RARE, PATRON -> 2;
			case ARTIFACT -> 3;
			case EPIC -> 6;
			default -> -1;
		};
	}

	public static InfusionSelection getCurrentInfusion(ItemStack item) {

		if (ItemStatUtils.getInfusionLevel(item, InfusionType.ACUMEN) > 0) {
			return InfusionSelection.ACUMEN;
		}

		if (ItemStatUtils.getInfusionLevel(item, InfusionType.FOCUS) > 0) {
			return InfusionSelection.FOCUS;
		}

		if (ItemStatUtils.getInfusionLevel(item, InfusionType.PERSPICACITY) > 0) {
			return InfusionSelection.PERSPICACITY;
		}

		if (ItemStatUtils.getInfusionLevel(item, InfusionType.TENACITY) > 0) {
			return InfusionSelection.TENACITY;
		}

		if (ItemStatUtils.getInfusionLevel(item, InfusionType.VIGOR) > 0) {
			return InfusionSelection.VIGOR;
		}

		if (ItemStatUtils.getInfusionLevel(item, InfusionType.VITALITY) > 0) {
			return InfusionSelection.VITALITY;
		}

		return InfusionSelection.REFUND;
	}

	public static void infuseItem(Player player, ItemStack item, InfusionSelection selection) {
		if (!getCurrentInfusion(item).equals(selection) && getInfuseLevel(item) > 0) {
			return;
		}

		InfusionType infusionType = selection.getInfusionType();
		if (infusionType == null) {
			return;
		}

		int prevLvl = ItemStatUtils.getInfusionLevel(item, infusionType);
		ItemStatUtils.addInfusion(item, infusionType, prevLvl + 1, player.getUniqueId());
	}


	public static boolean isInfusionable(ItemStack item) {
		if (item == null) {
			return false;
		}

		if (item.getAmount() != 1) {
			return false;
		}

		Region region = ItemStatUtils.getRegion(item);
		if (region != Region.VALLEY && region != Region.ISLES && region != Region.RING) {
			return false;
		}

		switch (ItemStatUtils.getTier(item)) {
			case COMMON:
			case UNCOMMON:
			case UNIQUE:
			case EVENT:
			case RARE:
			case PATRON:
			case ARTIFACT:
			case EPIC:
			case LEGENDARY:
				break;
			default:
				return false;
		}

		return true;
	}

	public static boolean tryToPayInfusion(Player player, ItemStack item, InfusionType infusionType) {
		//currency
		ItemStack currency = null;
		if (ItemStatUtils.getRegion(item) == Region.RING) {
			currency = InventoryUtils.getItemFromLootTable(player, NamespacedKeyUtils.fromString(PULSATING_DIAMOND));
		} else if (ItemStatUtils.getRegion(item) == Region.ISLES) {
			currency = InventoryUtils.getItemFromLootTable(player, NamespacedKeyUtils.fromString(PULSATING_EMERALD));
		} else if (ItemStatUtils.getRegion(item) == Region.VALLEY) {
			currency = InventoryUtils.getItemFromLootTable(player, NamespacedKeyUtils.fromString(PULSATING_GOLD));
		}

		if (currency == null) {
			//something went wrong
			return false;
		}

		try {
			currency.setAmount(calcInfuseCost(item));
		} catch (WrapperCommandSyntaxException e) {
			return false;
		}

		int newLevel = getInfuseLevel(item) + 1;

		return tryBuyInfusionWithCrystalsThenLevels(newLevel, List.of(currency), player, item, infusionType);
	}

	public static void giveInfusionCrystalsUpTo(int maxTier, Player player, UUID infuser) {
		if (maxTier == 4) {
			giveCrystal(player, infuser, ExperienceEquivalence.getCrystal(4));
		}
		if (maxTier >= 3) {
			giveCrystal(player, infuser, ExperienceEquivalence.getCrystal(3));
		}
		if (maxTier >= 2) {
			giveCrystal(player, infuser, ExperienceEquivalence.getCrystal(2));
		}
		giveCrystal(player, infuser, ExperienceEquivalence.getCrystal(1));
	}

	private static void giveCrystal(Player player, UUID infuser, String crystalPath) {
		ItemStack crystal = InventoryUtils.getItemFromLootTable(player, NamespacedKeyUtils.fromString(crystalPath));
		ItemStatUtils.addInfusion(crystal, InfusionType.SOULBOUND, 1, infuser);
		InventoryUtils.giveItem(player, crystal);
	}

	// Attempts to use crystal first, then using experience if that fails
	// Uses standardized experience costs of 40 levels, 50 levels, 60 levels, 70 levels
	// Returns true if the player can successfully buy the infusion
	// infusionLevel should be the level that the item is being infused to, not the current level
	public static boolean tryBuyInfusionWithCrystalsThenLevels(int infusionLevel, List<ItemStack> mats, Player player, ItemStack item, InfusionType infusionType) {
		if (player.getGameMode() == GameMode.CREATIVE) {
			AuditListener.log("[Infusion / Delve Infusion] Player " + player.getName() + " infused an item while in creative mode! item='" + ItemUtils.getPlainName(item) + "', infusion type=" + infusionType
				+ "', new level=" + infusionLevel + ", stack size=" + item.getAmount() + ", normal material cost=" + matsToAuditString(mats) + ", normal XP cost=" + ExperienceEquivalence.getExpCost(infusionLevel));
			if (!ItemStatUtils.checkOwnership(player, item)) {
				AuditListener.logPlayer("[Ownership Tracker] Player " + player.getName() + " changed an item ('" + ItemUtils.getPlainName(item) + "') that was not Owned by them.");
			}
			return true;
		}

		ItemStack crystal = InventoryUtils.getItemFromLootTable(player, NamespacedKeyUtils.fromString(ExperienceEquivalence.getCrystal(infusionLevel)));
		if (crystal == null) {
			//something went wrong
			return false;
		}
		ItemStatUtils.addInfusion(crystal, InfusionType.SOULBOUND, 1, player.getUniqueId()); // Make sure the crystals we try to pay with are Soulbound

		String auditString = "[Infusion / Delve Infusion] Item infused - player=" + player.getName() + ", item='" + ItemUtils.getPlainName(item) + "', infusion type=" + infusionType
			+ "', new level=" + infusionLevel + ", stack size=" + item.getAmount() + ", material cost=";
		ArrayList<ItemStack> materialsPlusCrystal = new ArrayList<>(mats);
		materialsPlusCrystal.add(crystal);
		if (!WalletUtils.tryToPayFromInventoryAndWallet(player, materialsPlusCrystal)) { // try to pay with crystal first, if not then use xp
			int playerXP = ExperienceUtils.getTotalExperience(player);
			int xpCost = ExperienceEquivalence.getExpCost(infusionLevel);
			if (playerXP < xpCost || xpCost < 0) {
				return false;
			}

			if (!WalletUtils.tryToPayFromInventoryAndWallet(player, mats)) {
				return false;
			}

			ExperienceUtils.setTotalExperience(player, playerXP - xpCost);
			auditString += matsToAuditString(mats) + ", XP cost=" + xpCost;
		} else {
			auditString += matsToAuditString(materialsPlusCrystal);
		}

		AuditListener.logPlayer(auditString);
		if (!ItemStatUtils.checkOwnership(player, item)) {
			AuditListener.logPlayer("[Ownership Tracker] Player " + player.getName() + " changed an item ('" + ItemUtils.getPlainName(item) + "') that was not Owned by them.");
		}

		return true;
	}

	private static String matsToAuditString(List<ItemStack> mats) {
		return mats.stream().filter(it -> it != null && it.getAmount() > 0)
			.map(it -> "'" + ItemUtils.getPlainName(it) + ":" + it.getAmount() + "'")
			.collect(Collectors.joining(","));
	}
}
