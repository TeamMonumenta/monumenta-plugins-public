package com.playmonumenta.plugins.itemstats.enchantments;

import com.playmonumenta.common.LocUtil;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.events.DamageEvent.DamageType;
import com.playmonumenta.plugins.itemstats.Enchantment;
import com.playmonumenta.plugins.itemstats.enums.EnchantmentType;
import com.playmonumenta.plugins.itemstats.enums.Slot;
import com.playmonumenta.plugins.itemstats.enums.StatPriority;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.Hitbox;
import java.util.EnumSet;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Technique implements Enchantment {
	private static final double DAMAGE_PER_LEVEL = 0.1;
	private static final double DISTANCE = 2.7;
	private static final EnumSet<DamageType> AFFECTED_TYPES = DamageType.getAllProjectileAndMagicTypes();

	static {
		AFFECTED_TYPES.add(DamageType.MELEE_SKILL);
	}

	public static boolean withinDistance(@NotNull Player player, @Nullable LivingEntity source) {
		if (source == null || !LocUtil.sameWorld(player.getLocation(), source.getLocation())) {
			return false;
		}
		Hitbox sphereBox = new Hitbox.SphereHitbox(player.getEyeLocation(), DISTANCE);
		return sphereBox.intersects(source.getBoundingBox());
	}

	@Override
	public void onDamage(Plugin plugin, Player player, double level, DamageEvent event, LivingEntity enemy) {
		DamageType type = event.getType();
		if (AFFECTED_TYPES.contains(type) && withinDistance(player, enemy)) {
			double bonus = DAMAGE_PER_LEVEL * level;
			event.updateGearDamageWithMultiplier(1 + bonus, AFFECTED_TYPES);

			player.playSound(player.getLocation(), Sound.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 0.5f, 1f);
			player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 0.9f, 0.8f);

			double widthDelta = PartialParticle.getWidthDelta(enemy);
			double heightDelta = PartialParticle.getHeightDelta(enemy);
			new PartialParticle(Particle.SWEEP_ATTACK, enemy.getEyeLocation(), 3, widthDelta * 1.5, heightDelta, widthDelta * 1.5).spawnAsPlayerActive(player);
			new PartialParticle(Particle.REDSTONE, enemy.getEyeLocation(), 6, widthDelta * 1.5, heightDelta, widthDelta * 1.5, new Particle.DustOptions(Color.fromRGB(252, 80, 80), 1.1f)).spawnAsPlayerActive(player);
		}
	}

	@Override
	public EnchantmentType getEnchantmentType() {
		return EnchantmentType.TECHNIQUE;
	}

	@Override
	public String getName() {
		return "Technique";
	}

	@Override
	public EnumSet<Slot> getSlots() {
		return EnumSet.of(Slot.MAINHAND, Slot.OFFHAND, Slot.HEAD, Slot.CHEST, Slot.LEGS, Slot.FEET, Slot.PROJECTILE);
	}

	@Override
	public StatPriority getPriorityAmount() {
		return StatPriority.DAMAGE_MULTIPLY;
	}
}
