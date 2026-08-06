package com.playmonumenta.plugins.itemstats.enchantments;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.bosses.PunchResistBoss;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.itemstats.Enchantment;
import com.playmonumenta.plugins.itemstats.enums.EnchantmentType;
import com.playmonumenta.plugins.itemstats.enums.Slot;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.MovementUtils;
import com.playmonumenta.plugins.utils.NmsUtils;
import java.util.EnumSet;
import java.util.OptionalDouble;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Villager;
import org.bukkit.util.Vector;

public class Harpoon implements Enchantment {
	private static final float KB_VEL_BASE = 0.4f;
	private static final float KB_VEL_PER_LEVEL = 0.4f;

	@Override
	public String getName() {
		return "Harpoon";
	}

	@Override
	public EnchantmentType getEnchantmentType() {
		return EnchantmentType.HARPOON;
	}

	@Override
	public EnumSet<Slot> getSlots() {
		return EnumSet.of(Slot.MAINHAND, Slot.PROJECTILE);
	}

	@Override
	public void onDamage(Plugin plugin, Player player, double value, DamageEvent event, LivingEntity enemy) {
		if (event.getDamager() instanceof Projectile projectile && projectile.getShooter() instanceof LivingEntity shooter) {
			applyHarpoon(plugin, value, event.getDamagee(), shooter);
		}
	}

	public static void applyHarpoon(Plugin plugin, double level, Entity entity, LivingEntity shooter) {
		if (level < 1) {
			return;
		}
		if (!(entity instanceof LivingEntity enemy)
			|| enemy instanceof Villager
			|| enemy instanceof ArmorStand
			|| enemy instanceof Player
			|| enemy.getScoreboardTags().contains(PunchResistBoss.identityTag)) {
			return;
		}
		com.playmonumenta.scriptedquests.Plugin scriptedQuestsPlugin = com.playmonumenta.scriptedquests.Plugin.getInstance();
		if (scriptedQuestsPlugin != null && scriptedQuestsPlugin.mNpcManager.isQuestNPC(entity)) {
			return;
		}

		double kbr = EntityUtils.getAttributeOrDefault(enemy, Attribute.GENERIC_KNOCKBACK_RESISTANCE, 0);
		double mult = 1 - kbr;
		if (mult <= 0) {
			return;
		}
		if (EntityUtils.isBoss(entity)) {
			mult /= 2;
		}
		double maxSpeed = mult * (KB_VEL_BASE + KB_VEL_PER_LEVEL * level) * (enemy.isInWater() ? 2.31 : 1);
		double maxSpeedSquare = maxSpeed * maxSpeed;
		Location target = shooter.getLocation();
		target.add(target.getDirection().multiply(new Vector(1, 0.1, 1)).normalize().multiply(1.68));

		OptionalDouble distSquare = LocationUtils.safeDistanceSquared(entity.getLocation(), target);
		if (distSquare.isEmpty()) {
			return;
		}

		int ticks = (int) Math.min(Math.sqrt(distSquare.getAsDouble()) + 6, 47);
		Vector velocity = EntityUtils.getRawLaunchVelocity(enemy, target, ticks);

		if (enemy instanceof Creeper) {
			velocity.multiply(0.9);
		}
		if (velocity.getY() < 0.1) {
			velocity.setY(0.1);
		}
		if (velocity.lengthSquared() > maxSpeedSquare) {
			velocity.normalize().multiply(maxSpeed);
		}
		if (!enemy.isInWater()) {
			NmsUtils.getVersionAdapter().setNotOnGround(enemy);
		}
		if (enemy instanceof Mob mob) {
			mob.getPathfinder().stopPathfinding();
		}

		final Vector pull = velocity.clone();
		Bukkit.getScheduler().runTask(plugin, () -> MovementUtils.knockAwayDirection(pull, enemy, (float) kbr, false, false));
	}
}
