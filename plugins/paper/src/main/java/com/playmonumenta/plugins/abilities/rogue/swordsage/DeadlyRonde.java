package com.playmonumenta.plugins.abilities.rogue.swordsage;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.AbilityWithChargesOrStacks;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.rogue.swordsage.DeadlyRondeCS;
import com.playmonumenta.plugins.effects.PercentSpeed;
import com.playmonumenta.plugins.events.AbilityCastEvent;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.events.DamageEvent.DamageType;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.network.ClientModHandler;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.plugins.utils.DamageUtils;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.Hitbox;
import com.playmonumenta.plugins.utils.InventoryUtils;
import com.playmonumenta.plugins.utils.MovementUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.INVERT_CHARM_COLOR;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.UPGRADED_BY_L2;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.perRegion;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WHITE;

public class DeadlyRonde extends Ability implements AbilityWithChargesOrStacks {

	private static final double[] RONDE_1_DAMAGE = {4, 6};
	private static final double[] RONDE_2_DAMAGE = {6, 8};
	private static final int RONDE_1_MAX_STACKS = 2;
	private static final int RONDE_2_MAX_STACKS = 3;
	private static final double RONDE_SPEED_BONUS = 0.2;
	private static final int RONDE_DECAY_TIMER = 4 * 20;
	private static final double RONDE_RADIUS = 4.5;
	private static final double RONDE_ANGLE = 35;
	private static final float RONDE_KNOCKBACK_SPEED = 0.14f;
	private static final float RONDE_KNOCKBACK_VERTICAL = 0.5f;
	private static final double RONDE_ATTACK_SPEED_SCALING_PORTION = 1;
	private static final int RONDE_STACKS_REQ = 1;
	private static final int RONDE_SLASHES = 1;
	private static final int RONDE_SLASH_INTERVAL = 3;

	public static final String CHARM_DAMAGE = "Deadly Ronde Damage";
	public static final String CHARM_RADIUS = "Deadly Ronde Radius";
	public static final String CHARM_ANGLE = "Deadly Ronde Angle";
	public static final String CHARM_KNOCKBACK = "Deadly Ronde Knockback";
	public static final String CHARM_STACKS = "Deadly Ronde Max Stacks";
	public static final String CHARM_STACK_GAIN = "Deadly Ronde Stacks Per Ability";
	public static final String CHARM_SPEED = "Deadly Ronde Speed Amplifier";
	public static final String CHARM_DECAY_TIME = "Deadly Ronde Stack Decay Time";
	public static final String CHARM_STACKS_REQ = "Deadly Ronde Stack Requirement";
	public static final String CHARM_ATTACK_SPEED_SCALING_PORTION = "Deadly Ronde Attack Speed Scaling";
	public static final String CHARM_SLASHES = "Deadly Ronde Slashes";
	public static final String CHARM_SLASH_INTERVAL = "Deadly Ronde Slashes Interval";

	public static final AbilityInfo<DeadlyRonde> INFO =
		new AbilityInfo<>(DeadlyRonde.class, "Deadly Ronde", DeadlyRonde::new)
			.linkedSpell(ClassAbility.DEADLY_RONDE)
			.scoreboardId("DeadlyRonde")
			.shorthandName("DR")
			.descriptions(getDescription1(), getDescription2())
			.extraDescription(getExtraDescription())
			.simpleDescription("Damage nearby mobs when striking after casting an ability.")
			.displayItem(Material.BLAZE_ROD);

	private @Nullable BukkitRunnable mActiveRunnable = null;
	private int mRondeStacks = 0;
	private int mTimeUntilDecay = -1;

	private final double mRadius;
	private final double mAngle;
	private final double mDamage;
	private final float mKnockback;
	private final float mKnockbackVertical;
	private final int mMaxStacks;
	private final int mStackGain;
	private final double mSpeed;
	private final int mDecayTime;
	private final int mStacksReq;
	private final double mAttackSpeedScalingPortion;
	private final int mSlashes;
	private final int mSlashInterval;
	private final DeadlyRondeCS mCosmetic;

	public DeadlyRonde(Plugin plugin, Player player) {
		super(plugin, player, INFO);

		double rondeDamage = isLevelOne() ? AbilityUtils.getRegionScaled(player, RONDE_1_DAMAGE)
			: AbilityUtils.getRegionScaled(player, RONDE_2_DAMAGE);

		mRadius = CharmManager.getRadius(mPlayer, CHARM_RADIUS, RONDE_RADIUS);
		mAngle = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_ANGLE, RONDE_ANGLE);
		mDamage = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_DAMAGE, rondeDamage);
		mKnockback = (float) CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_KNOCKBACK, RONDE_KNOCKBACK_SPEED);
		mKnockbackVertical = (float) CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_KNOCKBACK, RONDE_KNOCKBACK_VERTICAL);
		mMaxStacks = (isLevelOne() ? RONDE_1_MAX_STACKS : RONDE_2_MAX_STACKS) + (int) CharmManager.getLevel(mPlayer, CHARM_STACKS);
		mSpeed = RONDE_SPEED_BONUS + CharmManager.getLevelPercentDecimal(mPlayer, CHARM_SPEED);
		mDecayTime = CharmManager.getDuration(mPlayer, CHARM_DECAY_TIME, RONDE_DECAY_TIMER);
		mStacksReq = RONDE_STACKS_REQ + (int) CharmManager.getLevel(mPlayer, CHARM_STACKS_REQ);
		mStackGain = 1 + (int) CharmManager.getLevel(mPlayer, CHARM_STACK_GAIN);
		mAttackSpeedScalingPortion = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_ATTACK_SPEED_SCALING_PORTION, RONDE_ATTACK_SPEED_SCALING_PORTION);
		mSlashes = RONDE_SLASHES + (int) CharmManager.getLevel(mPlayer, CHARM_SLASHES);
		mSlashInterval = CharmManager.getDuration(mPlayer, CHARM_SLASH_INTERVAL, RONDE_SLASH_INTERVAL);
		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new DeadlyRondeCS());
	}

	@Override
	public void periodicTrigger(boolean twoHertz, boolean oneSecond, int ticks) {
		if (mRondeStacks > 0) {
			mTimeUntilDecay -= 5;
			if (mTimeUntilDecay <= 0) {
				mRondeStacks--;
				mTimeUntilDecay = mDecayTime;

				showChargesMessage();
				ClientModHandler.updateAbility(mPlayer, this);
			}
		}
	}

	@Override
	public boolean abilityCastEvent(AbilityCastEvent event) {
		/* Re-up the duration every time an ability is cast */
		double speed = RONDE_SPEED_BONUS + CharmManager.getLevelPercentDecimal(mPlayer, CHARM_SPEED);
		if (mTimeUntilDecay != -1) {
			mTimeUntilDecay = mDecayTime;
		}
		if (mActiveRunnable != null) {
			mActiveRunnable.cancel();
		}
		BukkitRunnable bukkitRunnable = new BukkitRunnable() {
			private final int mTimeout = mDecayTime * mMaxStacks;
			int mTicks = 0;

			@Override
			public void run() {
				mTicks++;
				mCosmetic.rondeTickEffect(mPlayer, getCharges(), mTicks);
				mPlugin.mEffectManager.addEffect(mPlayer, "DeadlyRonde",
					new PercentSpeed(6, speed, "DeadlyRondeMod").deleteOnAbilityUpdate(true));
				if (mRondeStacks <= 0) {
					this.cancel();
				}

				//Logged off or something probably
				if (mTicks > mTimeout) {
					this.cancel();
				}
			}
		};
		mActiveRunnable = bukkitRunnable;
		cancelOnDeath(bukkitRunnable.runTaskTimer(mPlugin, 0, 1));

		mTimeUntilDecay = mDecayTime;

		if (mRondeStacks < mMaxStacks) {
			mCosmetic.rondeGainStackEffect(mPlayer, mPlayer.getLocation());
			mRondeStacks += mStackGain;
			if (mRondeStacks > mMaxStacks) {
				mRondeStacks = mMaxStacks;
			}

			ClientModHandler.updateAbility(mPlayer, this);
		}

		showChargesMessage();

		return true;
	}

	@Override
	public boolean onDamage(DamageEvent event, LivingEntity enemy) {
		if (event.getType() == DamageType.MELEE
			&& InventoryUtils.rogueTriggerCheck(mPlugin, mPlayer)
			&& mRondeStacks > 0 && mRondeStacks >= mStacksReq) {
			double cooldownRatio = mPlayer.getCooledAttackStrength(0);
			double damageRatio = (1 - mAttackSpeedScalingPortion) + (mAttackSpeedScalingPortion * cooldownRatio);
			double damage = mDamage * damageRatio;

			doSlash(enemy, damage);
			if (mSlashes > 1) {
				new BukkitRunnable() {
					int mT = 1;

					@Override
					public void run() {
						doSlash(enemy, damage);
						mT++;
						if (mT >= mSlashes) {
							this.cancel();
						}
					}
				}.runTaskTimer(mPlugin, mSlashInterval, mSlashInterval);
			}

			mTimeUntilDecay = mDecayTime;

			mRondeStacks -= mStacksReq;
			showChargesMessage();
			ClientModHandler.updateAbility(mPlayer, this);
			return true; // only trigger once per attack
		}
		return false;
	}

	private void doSlash(LivingEntity enemy, double damage) {
		Hitbox hitbox = Hitbox.approximateCone(mPlayer.getEyeLocation(), mRadius, Math.toRadians(mAngle));

		for (LivingEntity mob : hitbox.getHitMobs()) {
			DamageUtils.damage(mPlayer, mob, DamageType.MELEE_SKILL, damage, mInfo.getLinkedSpell(), true);
			MovementUtils.knockAway(mPlayer, mob, mKnockback, mKnockbackVertical, true);
		}

		World world = mPlayer.getWorld();
		mCosmetic.rondeHitEffect(world, mPlayer, enemy, mRadius, mAngle, isLevelTwo());
	}

	@Override
	public int getCharges() {
		return mRondeStacks;
	}

	@Override
	public int getMaxCharges() {
		return mMaxStacks;
	}

	@Override
	public @Nullable Component getHotbarMessage() {
		TextColor color = INFO.getActionBarColor();
		String name = INFO.getHotbarName();

		int charges = getCharges();
		int maxCharges = getMaxCharges();

		// String output.
		Component output = Component.text("[", NamedTextColor.YELLOW)
			.append(Component.text(name != null ? name : "Error", color))
			.append(Component.text("]", NamedTextColor.YELLOW))
			.append(Component.text(": ", NamedTextColor.WHITE));

		output = output.append(Component.text(charges + "/" + maxCharges, (charges == 0 ? NamedTextColor.GRAY : (charges >= maxCharges ? NamedTextColor.GREEN : NamedTextColor.YELLOW))));

		return output;
	}

	private static Description<DeadlyRonde> getDescription1() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 1)
			.addDashedLine()
			.addLine("Casting an ability grants you %d stack of")
				.statValues(stat(a -> a.mStackGain, 1))
			.addLine("*Deadly Ronde*, which begins to decay after").styles(UNDERLINED)
			.addLine("%t of not gaining any.")
				.statValues(stat(a -> a.mDecayTime, RONDE_DECAY_TIMER))
			.addLine()
			.addLine("While you have at least *1* stack,").styles(WHITE)
			.addLine("gain increased speed.")
			.addLine()
			.addStat("Effect: +%p Speed")
				.statValues(stat(a -> a.mSpeed, RONDE_SPEED_BONUS))
			.addLine()
			.addLine("Attacks spend %d stack to deal bonus").styles(WHITE)
				.statValues(stat(a -> a.mStacksReq, RONDE_STACKS_REQ, INVERT_CHARM_COLOR))
			.addLine("damage to mobs in front of you.")
			.addLine("(Deals less damage if attack isn't charged)")
			.addLine()
			.addStat("Damage: %d (m)")
				.statValues(perRegion(a -> a.mDamage, RONDE_1_DAMAGE, UPGRADED_BY_L2))
			.addStat("Radius: %r (Cone-Shaped)")
				.statValues(stat(a -> a.mRadius, RONDE_RADIUS))
			.addStat("Max Stacks: %d")
				.statValues(stat(a -> a.mMaxStacks, RONDE_1_MAX_STACKS, UPGRADED_BY_L2))
			.addDashedLine();
	}

	private static Description<DeadlyRonde> getDescription2() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 2)
			.addDashedLine()
			.addLine("Increase *Deadly Ronde*'s").styles(UNDERLINED)
			.addLine("damage and maximum stacks.")
			.addLine()
			.addStatComparison("Damage: %d -> %d (m)")
				.statValues(perRegion(RONDE_1_DAMAGE),
					perRegion(a -> a.mDamage, RONDE_2_DAMAGE))
			.addStatComparison("Max Stacks: %d -> %d")
				.statValues(stat(RONDE_1_MAX_STACKS), stat(a -> a.mMaxStacks, RONDE_2_MAX_STACKS))
			.addDashedLine();
	}

	private static Description<Ability> getExtraDescription() {
		return new FormattedDescriptionBuilder<>()
			.addDashedLine()
			.add(DescriptionUtils.REGION_SCALED_DESC)
			.addDashedLine();
	}
}
