package com.playmonumenta.plugins.itemstats.enchantments;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.bosses.PunchResistBoss;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.itemstats.Enchantment;
import com.playmonumenta.plugins.itemstats.ItemStatManager;
import com.playmonumenta.plugins.itemstats.enums.EnchantmentType;
import com.playmonumenta.plugins.itemstats.enums.Slot;
import com.playmonumenta.plugins.listeners.DamageListener;
import com.playmonumenta.plugins.utils.MovementUtils;
import java.util.EnumSet;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.util.Vector;

public class Punch implements Enchantment {
	private static final float KB_VEL_BASE = 0.2f;
	private static final float KB_VEL_PER_LEVEL = 0.6f;
	private static final float VERTICAL_LAUNCH = 0.28f;

	@Override
	public String getName() {
		return "Punch";
	}

	@Override
	public EnchantmentType getEnchantmentType() {
		return EnchantmentType.PUNCH;
	}

	@Override
	public EnumSet<Slot> getSlots() {
		return EnumSet.of(Slot.MAINHAND, Slot.PROJECTILE);
	}

	@Override
	public void onDamageDelayed(Plugin plugin, Player player, double value, DamageEvent event, LivingEntity enemy) {
		if (event.getDamager() instanceof Projectile projectile
			&& (enemy.getNoDamageTicks() == 0 || event.getFinalDamage(true) > 0.01)
		) {
			ItemStatManager.PlayerItemStats playerItemStats = DamageListener.getProjectileItemStats(projectile);
			if (playerItemStats == null) {
				return;
			}
			if (playerItemStats.getItemStats().get(EnchantmentType.HARPOON) > 0) {
				return;
			}
			applyPunch(plugin, value, event.getDamagee(), projectile.getVelocity());
		}
	}

	public static void applyPunch(Plugin plugin, double level, LivingEntity entity, Vector projVelocity) {
		if (level <= 0) {
			return;
		}
		if (entity.isInvulnerable() || entity.getScoreboardTags().contains(PunchResistBoss.identityTag)) {
			return;
		}
		float speed = KB_VEL_BASE + KB_VEL_PER_LEVEL * (float) level;
		// Enemy is punched with fixed Y velocity, in the horizontal direction the arrow was travelling, with fixed speed.
		Vector vector = projVelocity.clone()
			.setY(0);
		if (vector.length() < 0.001) {
			vector = new Vector(0, VERTICAL_LAUNCH, 0);
		} else {
			vector.normalize()
				.multiply(speed)
				.setY(VERTICAL_LAUNCH);
		}
		// TODO: Override the Minecraft Punch behaviour so that it doesn't perform a normal amount of KB via... mixin? Then rewrite this section so that it doesn't delay the KB by one tick
		final Vector dir = vector.clone();
		Bukkit.getScheduler().runTask(plugin, () -> MovementUtils.knockAwayDirection(dir, entity, 0.5f, true, false));
	}
}
