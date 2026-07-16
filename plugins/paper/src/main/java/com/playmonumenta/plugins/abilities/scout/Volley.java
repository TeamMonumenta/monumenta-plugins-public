package com.playmonumenta.plugins.abilities.scout;

import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.abilities.MultipleChargeAbility;
import com.playmonumenta.plugins.abilities.scout.hunter.QuiverStorm;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.scout.VolleyCS;
import com.playmonumenta.plugins.effects.Effect;
import com.playmonumenta.plugins.effects.EffectManager;
import com.playmonumenta.plugins.effects.MultishotEffect;
import com.playmonumenta.plugins.effects.PercentDamageDealt;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.itemstats.enchantments.Grappling;
import com.playmonumenta.plugins.network.ClientModHandler;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.ItemUtils;
import com.playmonumenta.plugins.utils.MetadataUtils;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.AbstractArrow.PickupStatus;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrowableProjectile;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.ProjectileLaunchEvent;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.UPGRADED_BY_L2;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.cooldown;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WHITE;

public class Volley extends MultipleChargeAbility {
	public static final String VOLLEY_METADATA = "VolleyThisTick";
	private static final String VOLLEY_ENHANCEMENT_FIRST_MULTISHOT = "Volley Enhancement First Multishot Effect";
	private static final String VOLLEY_ENHANCEMENT_SUBSEQUENT_MULTISHOT = "Volley Enhancement Subsequent Multishot Effect";

	private static final int VOLLEY_COOLDOWN = 10 * Constants.TICKS_PER_SECOND;
	private static final int VOLLEY_CHARGES = 2;
	private static final int VOLLEY_1_ARROW_COUNT = 5;
	private static final int VOLLEY_2_ARROW_COUNT = 9;
	private static final double VOLLEY_1_DAMAGE_PERCENT = 1.0;
	private static final double VOLLEY_2_DAMAGE_PERCENT = 1.2;
	private static final double VOLLEY_1_DAMAGE_FLAT = 6;
	private static final double VOLLEY_2_DAMAGE_FLAT = 8;
	private static final int MULTISHOT_BUFF = 1;
	private static final int MULTISHOT_DURATION = 3 * 20;
	private static final double ENHANCEMENT_DAMAGE = 0.15;

	public Set<Projectile> mVolley;
	private final Map<LivingEntity, Integer> mVolleyHitMap;

	public static final String CHARM_COOLDOWN = "Volley Cooldown";
	public static final String CHARM_ARROWS = "Volley Arrows";
	public static final String CHARM_DAMAGE = "Volley Damage";
	public static final String CHARM_PIERCING = "Volley Piercing";
	public static final String CHARM_CHARGES = "Volley Charges";
	public static final String CHARM_MULTISHOT_LEVEL = "Volley Multishot Level";
	public static final String CHARM_MULTISHOT_DURATION = "Volley Multishot Duration";
	public static final String CHARM_ENHANCEMENT_DAMAGE = "Volley Enhancement Damage Multiplier";

	public static final AbilityInfo<Volley> INFO =
		new AbilityInfo<>(Volley.class, "Volley", Volley::new)
			.linkedSpell(ClassAbility.VOLLEY)
			.scoreboardId("Volley")
			.shorthandName("Vly")
			.descriptions(getDescription1(), getDescription2(), getDescriptionEnhancement())
			.simpleDescription("Fire a volley of projectiles in front of you.")
			.cooldown(VOLLEY_COOLDOWN, CHARM_COOLDOWN)
			.displayItem(Material.ARROW)
			.priorityAmount(900); // cancels damage events of volley arrows, so needs to run before other abilities

	private final int mArrows;
	private final double mPercentDamage;
	private final double mFlatDamage;
	private final int mMultishotLevel;
	private final int mMultiShotDuration;
	private final double mEnhancementDamage;
	private final VolleyCS mCosmetic;

	private int mVolleyTime;

	public Volley(Plugin plugin, Player player) {
		super(plugin, player, INFO);
		mArrows = (isLevelOne() ? VOLLEY_1_ARROW_COUNT : VOLLEY_2_ARROW_COUNT) + (int) CharmManager.getLevel(mPlayer, CHARM_ARROWS);
		mPercentDamage = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_DAMAGE, isLevelOne() ? VOLLEY_1_DAMAGE_PERCENT : VOLLEY_2_DAMAGE_PERCENT);
		mFlatDamage = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_DAMAGE, isLevelOne() ? VOLLEY_1_DAMAGE_FLAT : VOLLEY_2_DAMAGE_FLAT);
		mMaxCharges = 2 + (int) CharmManager.getLevel(mPlayer, CHARM_CHARGES);
		mMultishotLevel = MULTISHOT_BUFF + (int) CharmManager.getLevel(mPlayer, CHARM_MULTISHOT_LEVEL);
		mMultiShotDuration = CharmManager.getDuration(mPlayer, CHARM_MULTISHOT_DURATION, MULTISHOT_DURATION);
		mEnhancementDamage = ENHANCEMENT_DAMAGE + CharmManager.getLevelPercentDecimal(mPlayer, CHARM_ENHANCEMENT_DAMAGE);
		mVolley = new HashSet<>();
		mVolleyHitMap = new HashMap<>();
		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new VolleyCS());

		mCharges = getChargesOffCooldown();
		mVolleyTime = Bukkit.getServer().getCurrentTick();
	}

	@Override
	public boolean playerShotProjectileEvent(Projectile projectile) {
		// Multishot pre-req.
		if (!EntityUtils.isAbilityTriggeringProjectile(projectile, false)
			|| projectile.hasMetadata(QuiverStorm.ARROW_METADATA)
			|| Grappling.playerHoldingHook(mPlayer)
		) {
			return true;
		}

		int tick = Bukkit.getServer().getCurrentTick();

		if (!mVolley.contains(projectile)
			&& !isVolleyShot(mPlayer)
		) {
			// Multishot Enhancement is being checked for now!
			Effect firstMultishot = EffectManager.getInstance().getActiveEffect(mPlayer, VOLLEY_ENHANCEMENT_FIRST_MULTISHOT);
			if (firstMultishot instanceof MultishotEffect realFirstMultishot) {
				EffectManager.getInstance().clearEffects(mPlayer, VOLLEY_ENHANCEMENT_FIRST_MULTISHOT);
				// Multishot effect, with correct duration
				Effect realSecondMultishot = new MultishotEffect(mMultiShotDuration, mMultishotLevel).deleteOnAbilityUpdate(true);
				EffectManager.getInstance().addEffect(mPlayer, VOLLEY_ENHANCEMENT_SUBSEQUENT_MULTISHOT, realSecondMultishot);
				Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
					ClientModHandler.updateEffect(mPlayer, realSecondMultishot, VOLLEY_ENHANCEMENT_SUBSEQUENT_MULTISHOT, false);
					ClientModHandler.updateEffect(mPlayer, realFirstMultishot, VOLLEY_ENHANCEMENT_FIRST_MULTISHOT, true);
				}, 1);
				// Enhancement damage buff
				Effect enhanceDamageBuff = new PercentDamageDealt(
					mMultiShotDuration,
					mEnhancementDamage,
					EnumSet.of(DamageEvent.DamageType.PROJECTILE),
					0,
					null,
					PercentDamageDealt.effectID,
					true
				);
				EffectManager.getInstance().addEffect(mPlayer, VOLLEY_ENHANCEMENT_SUBSEQUENT_MULTISHOT, enhanceDamageBuff);
			}
		}

		// Volley pre-req.
		if (!mPlayer.isSneaking()
			|| tick - mVolleyTime < 5
			|| !consumeCharge()
		) {
			return true;
		}

		// Normal Volley is being cast now!
		int fireticks = (projectile instanceof Arrow regularArrow) ? regularArrow.getFireTicks() : 0;
		MetadataUtils.markThisTick(mPlugin, mPlayer, VOLLEY_METADATA);
		mVolleyTime = tick;

		if (isEnhanced()) {
			Effect firstMultishot = new MultishotEffect(getModifiedCooldown(), mMultishotLevel, true).deleteOnAbilityUpdate(true);
			EffectManager.getInstance().addEffect(mPlayer, VOLLEY_ENHANCEMENT_FIRST_MULTISHOT, firstMultishot);
		}

		float arrowSpeed = ItemUtils.getVanillaProjectileSpeed(mPlayer.getInventory().getItemInMainHand());

		List<Projectile> projectiles
			= EntityUtils.spawnVolley(mPlayer, mArrows, arrowSpeed, 8, projectile.getType());
		mCosmetic.volleyEffect(mPlayer, projectiles);

		int piercing = (projectile instanceof AbstractArrow) ? ((AbstractArrow) projectile).getPierceLevel() + (int) CharmManager.getLevel(mPlayer, CHARM_PIERCING) : 0;

		for (Projectile proj : projectiles) {
			mVolley.add(proj);

			if (fireticks > 0) {
				proj.setFireTicks(fireticks);
			}
			AbilityUtils.inheritProjectileStats(mPlayer, proj, projectile);

			if (proj instanceof AbstractArrow arrow) {
				arrow.setPickupStatus(PickupStatus.CREATIVE_ONLY);

				arrow.setCritical(projectile instanceof AbstractArrow projectileArrow && projectileArrow.isCritical());
				if (!(proj instanceof Trident)) {
					arrow.setPierceLevel(piercing);
				}
			} else if (proj instanceof ThrowableProjectile throwable && projectile instanceof ThrowableProjectile oldThrowable) {
				ItemUtils.setSnowballItem(throwable, oldThrowable.getItem());
			}

			ProjectileLaunchEvent event = new ProjectileLaunchEvent(proj);
			Bukkit.getPluginManager().callEvent(event);

			mPlugin.mProjectileEffectTimers.addEntity(proj, mCosmetic.trailParticle());
		}

		// We can't just use arrow.remove() because that cancels the event and refunds the arrow
		AbilityUtils.removeProjectile(projectile);


		updateAbility();
		return true;
	}

	@Override
	public boolean onDamage(DamageEvent event, LivingEntity enemy) {
		Entity proj = event.getDamager();
		if (proj instanceof Projectile) {
			if (mVolley.contains(proj) && notBeenHit(enemy)) {
				event.setBaseDamage(event.getBaseDamage() * mPercentDamage + mFlatDamage);
				event.setAbility(ClassAbility.VOLLEY);

				mCosmetic.volleyHit(mPlayer, enemy);
			}
		}
		return false;
	}

	public static boolean isVolleyShot(Player player) {
		return MetadataUtils.happenedThisTick(player, VOLLEY_METADATA);
	}

	private boolean notBeenHit(LivingEntity enemy) {
		// Basically the same logic as with MetadataUtils.happenedThisTick but with a hashmap in its stead
		if (mVolleyHitMap.get(enemy) != null && mVolleyHitMap.get(enemy) == enemy.getTicksLived()) {
			return false;
		}
		mVolleyHitMap.put(enemy, enemy.getTicksLived());
		return true;
	}

	@Override
	public void periodicTrigger(boolean twoHertz, boolean oneSecond, int ticks) {
		super.manageChargeCooldowns();
		// Garbage Collector at home
		if (oneSecond) {
			mVolley.removeIf(t -> !t.isValid());
			mVolleyHitMap.keySet().removeIf(e -> !e.isValid());
		}
	}

	private static Description<Volley> getDescription1() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 1)
			.addDashedLine()
			.addLine("Firing a projectile while sneaking fires a volley")
			.addLine("of %d projectiles that deal increased damage.")
				.statValues(stat(a -> a.mArrows, VOLLEY_1_ARROW_COUNT, UPGRADED_BY_L2))
			.addLine()
			.addStat("Damage: %d + %p (p) (of weapon damage)")
				.statValues(stat(a -> a.mFlatDamage, VOLLEY_1_DAMAGE_FLAT, UPGRADED_BY_L2), stat(a -> a.mPercentDamage, VOLLEY_1_DAMAGE_PERCENT, UPGRADED_BY_L2))
			.addStat("Charges: %d")
				.statValues(stat(a -> a.mMaxCharges, VOLLEY_CHARGES))
			.addStat("Cooldown: %t (per charge)")
				.statValues(cooldown(VOLLEY_COOLDOWN))
			.addDashedLine();
	}

	private static Description<Volley> getDescription2() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 2)
			.addDashedLine()
			.addLine("Increase *Volley*'s damage and projectile count.").styles(UNDERLINED)
			.addLine()
			.addStatComparison("Damage Boost: %d + %p -> %d + %p (p)")
				.statValues(stat(VOLLEY_1_DAMAGE_FLAT), stat(VOLLEY_1_DAMAGE_PERCENT), stat(a -> a.mFlatDamage, VOLLEY_2_DAMAGE_FLAT), stat(a -> a.mPercentDamage, VOLLEY_2_DAMAGE_PERCENT))
			.addStatComparison("Projectiles: %d -> %d")
				.statValues(stat(VOLLEY_1_ARROW_COUNT), stat(a -> a.mArrows, VOLLEY_2_ARROW_COUNT))
			.addDashedLine();
	}

	private static Description<Volley> getDescriptionEnhancement() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 3)
			.addDashedLine()
			.addLine("Casting *Volley* temporarily empowers your").styles(UNDERLINED)
			.addLine("weapon's projectiles with increased damage")
			.addLine("and *+1* level of Multishot.").styles(WHITE)
			.addLine("(Works with any weapon type)")
			.addLine()
			.addIf((a, p) -> a != null && a.mMultishotLevel != 1,
				desc -> desc.addStat("Multishot Level: +%d")
					.statValues(stat(a -> a.mMultishotLevel, 1)))
			.addStat("Damage Boost: +%p (p)")
				.statValues(stat(a -> a.mEnhancementDamage, ENHANCEMENT_DAMAGE))
			.addStat("Duration: %t")
				.statValues(stat(a -> a.mMultiShotDuration, MULTISHOT_DURATION))
			.addDashedLine();
	}
}
