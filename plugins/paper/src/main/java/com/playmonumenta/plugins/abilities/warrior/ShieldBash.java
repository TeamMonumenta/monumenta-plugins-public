package com.playmonumenta.plugins.abilities.warrior;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.AbilityTrigger;
import com.playmonumenta.plugins.abilities.AbilityTriggerInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.warrior.ShieldBashCS;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.events.DamageEvent.DamageType;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.plugins.utils.DamageUtils;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.Hitbox;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.MovementUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.UPGRADED_BY_L2;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.cooldown;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.perRegion;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;


public class ShieldBash extends Ability {

	private static final double[] SHIELD_BASH_DAMAGE_L1 = {6, 9, 12};
	private static final double[] SHIELD_BASH_DAMAGE_L2 = {8, 12, 16};
	private static final int SHIELD_BASH_STUN = 20;
	private static final int SHIELD_BASH_COOLDOWN_L1 = 20 * 10;
	private static final int SHIELD_BASH_COOLDOWN_L2 = 20 * 8;
	private static final int SHIELD_BASH_RADIUS = 3;
	private static final int SHIELD_BASH_RANGE = 4;
	private static final int ENHANCEMENT_BLOCKING_DURATION = 20;
	private static final double ENHANCEMENT_CDR = 0.5;

	public static final String CHARM_DAMAGE = "Shield Bash Damage";
	public static final String CHARM_DURATION = "Shield Bash Duration";
	public static final String CHARM_COOLDOWN = "Shield Bash Cooldown";
	public static final String CHARM_KNOCKBACK = "Shield Bash Knockback";
	public static final String CHARM_RADIUS = "Shield Bash Radius";
	public static final String CHARM_RANGE = "Shield Bash Range";
	public static final String CHARM_PARRY_DURATION = "Shield Bash Parry Duration";
	public static final String CHARM_CDR = "Shield Bash Cooldown Reduction";

	public static final AbilityInfo<ShieldBash> INFO =
		new AbilityInfo<>(ShieldBash.class, "Shield Bash", ShieldBash::new)
			.linkedSpell(ClassAbility.SHIELD_BASH)
			.scoreboardId("ShieldBash")
			.shorthandName("SB")
			.descriptions(getDescription1(), getDescription2(), getDescriptionEnhancement())
			.extraDescription(getExtraDescription())
			.simpleDescription("Bash mobs with your shield, taunting them.")
			.cooldown(SHIELD_BASH_COOLDOWN_L1, SHIELD_BASH_COOLDOWN_L2, CHARM_COOLDOWN)
			.addTrigger(new AbilityTriggerInfo<>("bash", "bash", ShieldBash::cast,
				new AbilityTrigger(AbilityTrigger.Key.RIGHT_CLICK).sneaking(false),
				AbilityTriggerInfo.TriggerRestriction.HOLDING_SHIELD
			))
			.displayItem(Material.IRON_DOOR);

	private final double mRange;
	private final double mRadius;
	private final double mDamage;
	private final double mKnockback;
	private final int mStunDuration;
	private final int mParryDuration;
	private final double mCDR;

	private boolean mIsEnhancementUsed = true;
	private @Nullable CounterStrike mCounterStrike;

	private final ShieldBashCS mCosmetic;

	public ShieldBash(Plugin plugin, Player player) {
		super(plugin, player, INFO);
		mRange = CharmManager.getRadius(mPlayer, CHARM_RANGE, SHIELD_BASH_RANGE);
		mRadius = CharmManager.getRadius(mPlayer, CHARM_RADIUS, SHIELD_BASH_RADIUS);
		mDamage = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_DAMAGE,
			AbilityUtils.getRegionScaled(player, isLevelOne() ? SHIELD_BASH_DAMAGE_L1 : SHIELD_BASH_DAMAGE_L2));
		mStunDuration = CharmManager.getDuration(mPlayer, CHARM_DURATION, SHIELD_BASH_STUN);
		mParryDuration = CharmManager.getDuration(mPlayer, CHARM_PARRY_DURATION, ENHANCEMENT_BLOCKING_DURATION);
		mCDR = ENHANCEMENT_CDR + CharmManager.getLevelPercentDecimal(mPlayer, CHARM_CDR);
		mKnockback = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_KNOCKBACK, 0.35f);
		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new ShieldBashCS());

		Bukkit.getScheduler().runTask(plugin, () -> mCounterStrike = plugin.mAbilityManager.getPlayerAbilityIgnoringSilence(player, CounterStrike.class));
	}

	public boolean cast() {
		if (isOnCooldown()) {
			return false;
		}

		LivingEntity mob = EntityUtils.getHostileEntityAtCursor(mPlayer, mRange);
		if (mob == null) {
			return false;
		}

		Location mobLoc = mob.getEyeLocation();
		Location eyeLoc = mPlayer.getEyeLocation();
		World world = eyeLoc.getWorld();
		mCosmetic.onCast(mPlayer, world, eyeLoc, mobLoc);

		bash(mob, true);

		Hitbox hitbox = new Hitbox.SphereHitbox(LocationUtils.getHalfHeightLocation(mob), mRadius);
		for (LivingEntity le : hitbox.getHitMobs(mob)) {
			mCosmetic.onHitSurroundingMobs(mPlayer, world, eyeLoc, le.getEyeLocation());
			bash(le, false);
		}

		if (isEnhanced()) {
			mIsEnhancementUsed = false;
		}
		putOnCooldown();
		return true;
	}

	@Override
	public void onHurt(DamageEvent event, @Nullable Entity damager, @Nullable LivingEntity source) {
		// If:
		// isEnhanced,
		// Player has blocked within the parry
		// Event has been successfully blockedbyshield
		// And ShieldBash is on CD...
		if (isEnhanced() && !mIsEnhancementUsed && event.isBlockedByShield() && isOnCooldown() && mPlayer.getHandRaisedTime() < mParryDuration) {
			mPlugin.mTimers.updateCooldownPercent(mPlayer, ClassAbility.SHIELD_BASH, mCDR);
			mCosmetic.onParry(mPlayer.getWorld(), mPlayer.getLocation());

			mIsEnhancementUsed = true;
		}
	}

	private void bash(LivingEntity le, boolean isTarget) {
		DamageUtils.damage(mPlayer, le, DamageType.MELEE_SKILL, mDamage, ClassAbility.SHIELD_BASH, true, false);
		if (mKnockback != 0) {
			MovementUtils.knockAway(mPlayer, le, (float) mKnockback);
		}

		if (isLevelTwo() || isTarget) {
			if (EntityUtils.isBoss(le) || EntityUtils.isElite(le)) {
				EntityUtils.applySlow(mPlugin, mStunDuration, .99, le);
			} else {
				EntityUtils.applyStun(mPlugin, mStunDuration, le);
			}
		}

		if (le instanceof Mob mob) {
			if (mCounterStrike != null) {
				mCounterStrike.onTaunt(mob);
			}

			new BukkitRunnable() {
				int mT = 0;

				@Override
				public void run() {
					if (mob.isDead() || !mob.isValid() || ((isLevelTwo() || isTarget) && mT > mStunDuration * 2)) {
						this.cancel();
					} else if (!EntityUtils.isStunned(mob)) {
						EntityUtils.applyTaunt(mob, mPlayer, false);
						this.cancel();
					}

					mT++;
				}
			}.runTaskTimer(mPlugin, 0, 1);
		}
	}

	private static Description<ShieldBash> getDescription1() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 1)
			.addTrigger()
			.addDashedLine()
			.addLine("Stun a target mob in front of you.")
			.addLine("The target mob and nearby mobs are")
			.addLine("also damaged and taunted.")
			.addLine("(Elites/Bosses are rooted instead)")
			.addLine()
			.addStat("Effect: Stun for %t (on target mob)")
			.statValues(stat(a -> a.mStunDuration, SHIELD_BASH_STUN))
			.addStat("Damage: %d (m)")
			.statValues(perRegion(a -> a.mDamage, SHIELD_BASH_DAMAGE_L1, UPGRADED_BY_L2))
			.addStat("Radius: %r")
			.statValues(stat(a -> a.mRadius, SHIELD_BASH_RADIUS))
			.addStat("Range: %r")
			.statValues(stat(a -> a.mRange, SHIELD_BASH_RANGE))
			.addStat("Cooldown: %t")
			.statValues(cooldown(SHIELD_BASH_COOLDOWN_L1, UPGRADED_BY_L2))
			.addDashedLine();
	}

	private static Description<ShieldBash> getDescription2() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 2)
			.addDashedLine()
			.addLine("Increase *Shield Bash*'s damage and").styles(UNDERLINED)
			.addLine("reduce its cooldown.")
			.addLine()
			.addLine("*Shield Bash* now stuns all mobs").styles(UNDERLINED)
			.addLine("near the target mob.")
			.addLine()
			.addStatComparison("Damage: %d -> %d (m)")
				.statValues(perRegion(SHIELD_BASH_DAMAGE_L1),
					perRegion(a -> a.mDamage, SHIELD_BASH_DAMAGE_L2))
			.addStatComparison("Cooldown: %t -> %t")
			.statValues(cooldown(SHIELD_BASH_COOLDOWN_L1), cooldown(SHIELD_BASH_COOLDOWN_L2))
			.addDashedLine();
	}

	private static Description<ShieldBash> getDescriptionEnhancement() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 3)
			.addDashedLine()
			.addLine("Blocking an attack within %t of")
			.statValues(stat(a -> a.mParryDuration, ENHANCEMENT_BLOCKING_DURATION))
			.addLine("raising your shield reduces")
			.addLine("*Shield Bash*'s cooldown.").styles(UNDERLINED)
			.addLine()
			.addStat("Cooldown Reduction: %p")
			.statValues(stat(a -> a.mCDR, ENHANCEMENT_CDR))
			.addDashedLine();
	}

	private static Description<Ability> getExtraDescription() {
		return new FormattedDescriptionBuilder<>()
			.addDashedLine()
			.add(DescriptionUtils.REGION_SCALED_DESC)
			.addDashedLine();
	}
}
