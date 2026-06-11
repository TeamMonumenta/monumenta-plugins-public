package com.playmonumenta.plugins.itemstats.attributes;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.cleric.SanctifiedArmor;
import com.playmonumenta.plugins.bosses.bosses.HostileBoss;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.events.DamageEvent.DamageType;
import com.playmonumenta.plugins.itemstats.Attribute;
import com.playmonumenta.plugins.itemstats.enums.AttributeType;
import com.playmonumenta.plugins.listeners.StasisListener;
import com.playmonumenta.plugins.utils.DamageUtils;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.Nullable;

public class ThornsDamage implements Attribute {

	@Override
	public String getName() {
		return "Thorns Damage";
	}

	@Override
	public AttributeType getAttributeType() {
		return AttributeType.THORNS;
	}

	/**
	 * @see SanctifiedArmor#onHurt(DamageEvent, Entity, LivingEntity)
	 * @param plugin  monumenta plugin
	 * @param player  the Player receiving damage
	 * @param value   the value of ItemStat possessed by the Player
	 * @param event   the associated DamageEvent
	 * @param damager the Entity directly dealing damage
	 * @param source  the LivingEntity directly or indirectly dealing damage
	 */
	@Override
	public void onHurtDelayed(Plugin plugin, Player player, double value, DamageEvent event, @Nullable Entity damager, @Nullable LivingEntity source) {
		//Only deal damage if damager is alive and damage is not from an ability.
		//Damage will be 0.0 if used in the wrong slot, but attribute will still be called. Cancel the damage effect if this is the case as well.
		if (StasisListener.isInStasis(player) || value <= 0 || source == null || event.isBlocked() || event.getFinalDamage(true) <= 0) {
			return;
		}
		DamageType type = event.getType();
		if (type == DamageType.MELEE) {
			// Potential edge case that would get through is a mob with boss_hostile and a melee type spell
			// but better to have this than ignore boss_hostile mobs completely (since they do not do DamageCause.ENTITY_ATTACK)
			if (!(event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK || source.getScoreboardTags().contains(HostileBoss.identityTag))) {
				return;
			}
		} else if (type == DamageType.PROJECTILE) {
			if (!(damager instanceof Projectile)) {
				return;
			}
		} else {
			return;
		}

		DamageUtils.damage(player, source, DamageType.THORNS, value, null, true, true);
	}
}
