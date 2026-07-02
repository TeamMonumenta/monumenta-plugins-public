package com.playmonumenta.plugins.itemstats.enchantments;

import com.playmonumenta.common.LocUtil;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.itemstats.Enchantment;
import com.playmonumenta.plugins.itemstats.enums.EnchantmentType;
import com.playmonumenta.plugins.itemstats.enums.StatPriority;
import com.playmonumenta.plugins.utils.Hitbox;
import com.playmonumenta.plugins.utils.ItemUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.MetadataUtils;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public class Shielding implements Enchantment {
	public static final double DISABLED_MULTIPLIER = 0.5;
	public static final double DISTANCE = 2.2;
	public static final int DISABLE_DURATION = 5 * 20;
	private static final String DISABLE_METAKEY = "ShieldingDisabled";

	@Override
	public String getName() {
		return "Shielding";
	}

	@Override
	public EnchantmentType getEnchantmentType() {
		return EnchantmentType.SHIELDING;
	}

	@Override
	public StatPriority getPriorityAmount() {
		return StatPriority.DEFENSE_SITUATIONAL;
	}

	public static double applyShielding(DamageEvent event, Plugin plugin, Player player) {
		LivingEntity source = event.getSource();
		if (doesShieldingApply(player, source)) {
			double bonusPerLevel = MetadataUtils.happenedInRecentTicks(player, DISABLE_METAKEY, DISABLE_DURATION) ? DISABLED_MULTIPLIER : 1;
			return plugin.mItemStatManager.getEnchantmentLevel(player, EnchantmentType.SHIELDING) * bonusPerLevel;
		}
		return 0;
	}

	public static boolean doesShieldingApply(Player player, @Nullable LivingEntity source) {
		if (source == null || !LocUtil.sameWorld(player.getLocation(), source.getLocation())) {
			return false;
		}
		Hitbox sphereBox = new Hitbox.SphereHitbox(LocationUtils.getHalfHeightLocation(player), DISTANCE);
		return sphereBox.intersects(source.getBoundingBox());
	}

	public static void disable(Player player) {
		Plugin plugin = Plugin.getInstance();
		if (plugin.mItemStatManager.getEnchantmentLevel(player, EnchantmentType.SHIELDING) > 0 && !MetadataUtils.happenedInRecentTicks(player, DISABLE_METAKEY, DISABLE_DURATION)) {
			player.playSound(player.getLocation(), Sound.ITEM_SHIELD_BREAK, SoundCategory.PLAYERS, 0.75f, 0.5f);
			MetadataUtils.markThisTick(plugin, player, DISABLE_METAKEY);
		}
	}

	@Override
	public void onHurt(Plugin plugin, Player player, double value, DamageEvent event, @Nullable Entity damager, @Nullable LivingEntity source) {
		if (doesShieldingApply(player, source)
			&& event.getType() == DamageEvent.DamageType.MELEE
			&& event.getDamage() > 0
			&& source != null
			&& source.getEquipment() != null
			&& ItemUtils.isAxe(source.getEquipment().getItemInMainHand())
			&& !event.isBlockedByShield()) {
			disable(player);
		}
	}

}
