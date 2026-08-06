package com.playmonumenta.plugins.abilities.rogue;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.AbilityTrigger;
import com.playmonumenta.plugins.abilities.AbilityTriggerInfo;
import com.playmonumenta.plugins.abilities.AbilityWithDuration;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.rogue.SmokescreenCS;
import com.playmonumenta.plugins.effects.Blindness;
import com.playmonumenta.plugins.effects.EffectManager;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.itemstats.ItemStatManager;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.network.ClientModHandler;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.plugins.utils.DamageUtils;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.Hitbox;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrowableProjectile;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.UPGRADED_BY_L2;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.cooldown;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;

public class Smokescreen extends Ability implements AbilityWithDuration {

	private static final int SMOKESCREEN_RANGE = 6;
	private static final int SMOKESCREEN_RANGE_2 = 8;
	private static final int SMOKESCREEN_EFFECT_DURATION = 4 * 20;
	private static final double SMOKESCREEN_SLOWNESS_AMPLIFIER = 0.2;
	private static final double WEAKEN_EFFECT_1 = 0.2;
	private static final double WEAKEN_EFFECT_2 = 0.3;
	private static final int COOLDOWN_1 = 20 * 20;
	private static final int COOLDOWN_2 = 20 * 16;
	private static final int ENHANCEMENT_SMOKECLOUD_DURATION = 8 * 20;
	private static final int BLIND_DURATION = 20;
	private static final double VELOCITY = 0.85;
	private static final double ENHANCEMENT_DAMAGE = 12;

	public static final String CHARM_SLOW = "Smokescreen Slowness Amplifier";
	public static final String CHARM_WEAKEN = "Smokescreen Weakness Amplifier";
	public static final String CHARM_COOLDOWN = "Smokescreen Cooldown";
	public static final String CHARM_RANGE = "Smokescreen Range";
	public static final String CHARM_ENHANCEMENT_DURATION = "Smokescreen Pool Duration";
	public static final String CHARM_EFFECT_DURATION = "Smokescreen Effect Duration";
	public static final String CHARM_BLIND_DURATION = "Smokescreen Blind Duration";
	public static final String CHARM_DAMAGE = "Smokescreen Enhancement Damage";

	public static final AbilityInfo<Smokescreen> INFO =
		new AbilityInfo<>(Smokescreen.class, "Smokescreen", Smokescreen::new)
			.linkedSpell(ClassAbility.SMOKESCREEN)
			.scoreboardId("SmokeScreen")
			.shorthandName("Smk")
			.descriptions(getDescription1(), getDescription2(), getDescriptionEnhancement())
			.extraDescription(getExtraDescription())
			.simpleDescription("Blind, weaken, and slow mobs in an area.")
			.cooldown(COOLDOWN_1, COOLDOWN_2, CHARM_COOLDOWN)
			.addTrigger(new AbilityTriggerInfo<>("cast", "cast", Smokescreen::cast, new AbilityTrigger(AbilityTrigger.Key.SWAP).sneaking(true),
				AbilityTriggerInfo.HOLDING_TWO_SWORDS_RESTRICTION))
			.displayItem(Material.DEAD_TUBE_CORAL);

	private final double mWeakenEffect;
	private final double mSlownessEffect;
	private final int mPoolDuration;
	private final int mEffectDuration;
	private final double mRadius;
	private final double mDamage;
	private final int mBlindDuration;

	private final SmokescreenCS mCosmetic;

	private final Map<Projectile, ItemStatManager.PlayerItemStats> mPlayerItemStatsMap = new WeakHashMap<>();
	private int mCurrDuration = -1;

	public Smokescreen(Plugin plugin, Player player) {
		super(plugin, player, INFO);
		mWeakenEffect = CharmManager.getLevelPercentDecimal(player, CHARM_WEAKEN) + (isLevelOne() ? WEAKEN_EFFECT_1 : WEAKEN_EFFECT_2);
		mSlownessEffect = SMOKESCREEN_SLOWNESS_AMPLIFIER + CharmManager.getLevelPercentDecimal(mPlayer, CHARM_SLOW);
		mPoolDuration = CharmManager.getDuration(mPlayer, CHARM_ENHANCEMENT_DURATION, ENHANCEMENT_SMOKECLOUD_DURATION);
		mEffectDuration = CharmManager.getDuration(mPlayer, CHARM_EFFECT_DURATION, SMOKESCREEN_EFFECT_DURATION);
		mRadius = CharmManager.getRadius(mPlayer, CHARM_RANGE, isLevelOne() ? SMOKESCREEN_RANGE : SMOKESCREEN_RANGE_2);
		mDamage = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_DAMAGE, ENHANCEMENT_DAMAGE);
		mBlindDuration = CharmManager.getDuration(mPlayer, CHARM_BLIND_DURATION, BLIND_DURATION);
		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new SmokescreenCS());
	}

	public boolean cast() {
		if (isOnCooldown()) {
			return false;
		}
		World world = mPlayer.getWorld();

		ThrowableProjectile proj = AbilityUtils.spawnAbilitySnowball(mPlugin, mPlayer, world, VELOCITY, mCosmetic.getProjectileName(), null);
		mPlayerItemStatsMap.put(proj, mPlugin.mItemStatManager.getPlayerItemStatsCopy(mPlayer));
		new BukkitRunnable() {
			int mT = 0;

			@Override
			public void run() {
				// Arbitrary large number, it's better not to tie this to the cooldown in case we make crazy charms
				if (mT > 200) {
					mPlayerItemStatsMap.remove(proj);
					proj.remove();
					this.cancel();
				}

				if (proj.isDead()) {
					ItemStatManager.PlayerItemStats stats = mPlayerItemStatsMap.remove(proj);
					if (stats != null) {
						spawnSmokescreen(proj.getLocation(), world, stats);
					}
					this.cancel();
				}
				mT++;
			}
		}.runTaskTimer(mPlugin, 0, 1);

		putOnCooldown();

		ClientModHandler.updateAbility(mPlayer, this);
		return true;
	}

	@Override
	public void projectileHitEvent(ProjectileHitEvent event, Projectile proj) {
		ItemStatManager.PlayerItemStats playerItemStats = mPlayerItemStatsMap.remove(proj);
		if (playerItemStats != null) {
			spawnSmokescreen(proj.getLocation(), proj.getWorld(), playerItemStats);
			proj.remove();
		}
	}

	private void spawnSmokescreen(Location loc, World world, ItemStatManager.PlayerItemStats stats) {
		if (world != mPlayer.getWorld()) {
			return;
		}
		applyEffects(loc);
		mCosmetic.smokescreenEffects(mPlayer, world, loc, mRadius);

		List<LivingEntity> mobs = new Hitbox.SphereHitbox(loc, mRadius).getHitMobs();
		if (isEnhanced()) {
			residualDebuffs(loc);
			for (LivingEntity mob : mobs) {
				DamageUtils.damage(mPlayer, mob, new DamageEvent.Metadata(DamageEvent.DamageType.MELEE_SKILL, mInfo.getLinkedSpell(), stats), mDamage, true, false, false);
			}
		}
		mobs.forEach(mob -> EffectManager.getInstance().addEffect(mob, "SmokescreenBlind", new Blindness(mBlindDuration)));
	}

	private void residualDebuffs(Location loc) {
		World world = loc.getWorld();
		mCurrDuration = Math.max(mCurrDuration, 0);
		new BukkitRunnable() {
			int mT = 0;

			@Override
			public void run() {
				if (mT > mPoolDuration) {
					this.cancel();
				} else {
					if (mT > 0) {
						mCosmetic.residualEnhanceEffects(mPlayer, world, loc, mRadius);
						applyEffects(loc);
					}
					mT += 20;
					mCurrDuration = Math.max(mCurrDuration, mT);
				}
			}

			@Override
			public synchronized void cancel() {
				super.cancel();
				mCurrDuration = -1;
				ClientModHandler.updateAbility(mPlayer, Smokescreen.this);
			}
		}.runTaskTimer(mPlugin, 0, 20);
	}

	private void applyEffects(Location loc) {
		for (LivingEntity mob : EntityUtils.getNearbyMobs(loc, mRadius)) {
			EntityUtils.applySlow(mPlugin, mEffectDuration, mSlownessEffect, mob);
			EntityUtils.applyWeaken(mPlugin, mEffectDuration, mWeakenEffect, mob);
		}
	}

	@Override
	public int getInitialAbilityDuration() {
		return isEnhanced() ? mPoolDuration : 0;
	}

	@Override
	public int getRemainingAbilityDuration() {
		return this.mCurrDuration >= 0 && isEnhanced() ? getInitialAbilityDuration() - this.mCurrDuration : 0;
	}

	private static Description<Smokescreen> getDescription1() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 1)
			.addTrigger()
			.addDashedLine()
			.addLine("Launch a smoke bomb that afflicts")
			.addLine("mobs with slowness and weakness.")
			.addLine()
			.addStat("Effect: %p Slowness for %t")
				.statValues(stat(a -> a.mSlownessEffect, SMOKESCREEN_SLOWNESS_AMPLIFIER), stat(a -> a.mEffectDuration, SMOKESCREEN_EFFECT_DURATION))
			.addStat("Effect: %p Weakness for %t")
				.statValues(stat(a -> a.mWeakenEffect, WEAKEN_EFFECT_1, UPGRADED_BY_L2), stat(a -> a.mEffectDuration, SMOKESCREEN_EFFECT_DURATION))
			.addStat("Radius: %r")
				.statValues(stat(a -> a.mRadius, SMOKESCREEN_RANGE, UPGRADED_BY_L2))
			.addLine()
			.addLine("Mobs within the impact zone are also")
			.addLine("blinded.")
			.addLine()
			.addStat("Effect: Blindness for %t")
				.statValues(stat(a -> a.mBlindDuration, BLIND_DURATION))
			.addStat("Cooldown: %t")
				.statValues(cooldown(COOLDOWN_1, UPGRADED_BY_L2))
			.addDashedLine();
	}

	private static Description<Smokescreen> getDescription2() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 2)
			.addDashedLine()
			.addLine("Increase *Smokescreen*'s weakness,").styles(UNDERLINED)
			.addLine("increase its radius, and reduce its")
			.addLine("cooldown.")
			.addLine()
			.addStatComparison("Effect: %p -> %p Weakness")
				.statValues(stat(WEAKEN_EFFECT_1), stat(a -> a.mWeakenEffect, WEAKEN_EFFECT_2))
			.addStatComparison("Radius: %r -> %r")
				.statValues(stat(SMOKESCREEN_RANGE), stat(a -> a.mRadius, SMOKESCREEN_RANGE_2))
			.addStatComparison("Cooldown: %t -> %t")
				.statValues(cooldown(COOLDOWN_1), cooldown(COOLDOWN_2))
			.addDashedLine();
	}

	private static Description<Smokescreen> getDescriptionEnhancement() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 3)
			.addDashedLine()
			.addLine("*Smokescreen* deals damage upon impact").styles(UNDERLINED)
			.addLine("and leaves a lingering cloud that")
			.addLine("continuously applies its effects.")
			.addLine("(Does not include Blindness)")
			.addLine()
			.addStat("Damage: %d (m)")
				.statValues(stat(a -> a.mDamage, ENHANCEMENT_DAMAGE))
			.addStat("Cloud Duration: %t")
				.statValues(stat(ENHANCEMENT_SMOKECLOUD_DURATION))
			.addDashedLine();
	}

	private static Description<Ability> getExtraDescription() {
		return new FormattedDescriptionBuilder<>()
			.addDashedLine()
			.add(DescriptionUtils.BLIND_DESC)
			.addDashedLine();
	}
}
