package com.playmonumenta.plugins.abilities.rogue.swordsage;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.AbilityTrigger;
import com.playmonumenta.plugins.abilities.AbilityTriggerInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.rogue.swordsage.BladeDanceCS;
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
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.UPGRADED_BY_L2;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.cooldown;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.perRegion;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;


public class BladeDance extends Ability {

	private static final double[] DANCE_1_DAMAGE = {6, 10};
	private static final double[] DANCE_2_DAMAGE = {9, 14};
	private static final double SLOWNESS_AMPLIFIER = 1;
	private static final int SLOW_DURATION_1 = 2 * 20;
	private static final int SLOW_DURATION_2 = (int) (2.5 * 20);
	private static final int DANCE_RADIUS = 5;
	private static final float DANCE_KNOCKBACK_SPEED = 0.2f;
	private static final int INVULN_DURATION = 15;
	private static final int COOLDOWN_1 = 18 * 20;
	private static final int COOLDOWN_2 = 16 * 20;

	public static final String CHARM_DAMAGE = "Blade Dance Damage";
	public static final String CHARM_ROOT = "Blade Dance Root Duration";
	public static final String CHARM_RESIST = "Blade Dance Resistance Duration";
	public static final String CHARM_COOLDOWN = "Blade Dance Cooldown";
	public static final String CHARM_RADIUS = "Blade Dance Radius";

	public static final AbilityInfo<BladeDance> INFO =
		new AbilityInfo<>(BladeDance.class, "Blade Dance", BladeDance::new)
			.linkedSpell(ClassAbility.BLADE_DANCE)
			.scoreboardId("BladeDance")
			.shorthandName("BD")
			.actionBarColor(TextColor.color(150, 0, 0))
			.descriptions(getDescription1(), getDescription2())
			.extraDescription(getExtraDescription())
			.simpleDescription("Damage nearby mobs and become immune to damage for a short time.")
			.cooldown(COOLDOWN_1, COOLDOWN_2, CHARM_COOLDOWN)
			.addTrigger(new AbilityTriggerInfo<>("cast", "cast", BladeDance::cast, new AbilityTrigger(AbilityTrigger.Key.DROP),
				AbilityTriggerInfo.HOLDING_TWO_SWORDS_RESTRICTION))
			.displayItem(Material.STRING);

	private final double mRadius;
	private final double mDamage;
	private final int mSlowDuration;
	private final int mInvulnDuration;
	private boolean mIsActive = false;

	private final BladeDanceCS mCosmetic;

	public BladeDance(Plugin plugin, Player player) {
		super(plugin, player, INFO);

		double danceDamage = isLevelOne() ? AbilityUtils.getRegionScaled(player, DANCE_1_DAMAGE)
			: AbilityUtils.getRegionScaled(player, DANCE_2_DAMAGE);

		mRadius = CharmManager.getRadius(mPlayer, CHARM_RADIUS, DANCE_RADIUS);
		mDamage = CharmManager.calculateFlatAndPercentValue(player, CHARM_DAMAGE, danceDamage);
		mSlowDuration = CharmManager.getDuration(player, CHARM_ROOT, (isLevelOne() ? SLOW_DURATION_1 : SLOW_DURATION_2));
		mInvulnDuration = CharmManager.getDuration(mPlayer, CHARM_RESIST, INVULN_DURATION);
		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new BladeDanceCS());
	}

	public boolean cast() {
		if (isOnCooldown()) {
			return false;
		}

		World world = mPlayer.getWorld();
		mCosmetic.danceStart(mPlayer, world, mPlayer.getLocation());

		mIsActive = true;
		cancelOnDeath(new BukkitRunnable() {
			int mTicks = 0;

			@Override
			public void run() {
				mTicks += 1;
				Location loc = mPlayer.getLocation();

				if (mTicks <= mInvulnDuration) {
					mCosmetic.danceTick(mPlayer, world, loc, mTicks, mInvulnDuration, mRadius);
				}

				if (mTicks == mInvulnDuration) {
					mCosmetic.danceEnd(mPlayer, world, loc, mRadius);

					Hitbox hitbox = new Hitbox.SphereHitbox(LocationUtils.getHalfHeightLocation(mPlayer), mRadius);
					for (LivingEntity mob : hitbox.getHitMobs()) {
						DamageUtils.damage(mPlayer, mob, DamageType.MELEE_SKILL, mDamage, mInfo.getLinkedSpell(), true);
						MovementUtils.knockAway(mPlayer, mob, DANCE_KNOCKBACK_SPEED, true);

						if (!EntityUtils.isBoss(mob)) {
							EntityUtils.applySlow(mPlugin, mSlowDuration, SLOWNESS_AMPLIFIER, mob);
						}

						mCosmetic.danceHit(mPlayer, world, mob, mob.getLocation().add(0, 1, 0));
					}
				} else if (mTicks > mInvulnDuration) {
					mIsActive = false;
					this.cancel();
				}
			}
		}.runTaskTimer(mPlugin, 0, 1));

		putOnCooldown();
		return true;
	}

	@Override
	public void onHurt(DamageEvent event, @Nullable Entity damager, @Nullable LivingEntity source) {
		if (mIsActive && event.getType() != DamageType.TRUE) {
			event.setBaseDamage(0);
			event.setCancelled(true);

			mPlayer.playSound(mPlayer, Sound.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, SoundCategory.PLAYERS, 1f, 1.3f);
		}
	}

	private static Description<BladeDance> getDescription1() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 1)
			.addTrigger()
			.addDashedLine()
			.addLine("Become invulnerable for %t, then")
				.statValues(stat(a -> a.mInvulnDuration, INVULN_DURATION))
			.addLine("deal damage and root nearby mobs.")
			.addLine()
			.addStat("Damage: %d (m)")
				.statValues(perRegion(a -> a.mDamage, DANCE_1_DAMAGE, UPGRADED_BY_L2))
			.addStat("Effect: Root for %t")
				.statValues(stat(a -> a.mSlowDuration, SLOW_DURATION_1, UPGRADED_BY_L2))
			.addStat("Radius: %r")
				.statValues(stat(a -> a.mRadius, DANCE_RADIUS))
			.addStat("Cooldown: %t")
				.statValues(cooldown(COOLDOWN_1, UPGRADED_BY_L2))
			.addDashedLine();
	}

	private static Description<BladeDance> getDescription2() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 2)
			.addDashedLine()
			.addLine("Increase *Blade Dance*'s damage and").styles(UNDERLINED)
			.addLine("root duration, and reduce its cooldown.")
			.addLine()
			.addStatComparison("Damage: %d -> %d (m)")
				.statValues(perRegion(DANCE_1_DAMAGE),
					perRegion(a -> a.mDamage, DANCE_2_DAMAGE))
			.addStatComparison("Effect: %t -> %t Root")
				.statValues(stat(SLOW_DURATION_1), stat(a -> a.mSlowDuration, SLOW_DURATION_2))
			.addStatComparison("Cooldown: %t -> %t")
				.statValues(cooldown(COOLDOWN_1), cooldown(COOLDOWN_2))
			.addDashedLine();
	}

	private static Description<Ability> getExtraDescription() {
		return new FormattedDescriptionBuilder<>()
			.addDashedLine()
			.add(DescriptionUtils.REGION_SCALED_DESC)
			.addDashedLine();
	}
}
