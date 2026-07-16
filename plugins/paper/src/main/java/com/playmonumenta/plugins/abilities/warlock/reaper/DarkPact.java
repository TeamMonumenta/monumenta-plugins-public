package com.playmonumenta.plugins.abilities.warlock.reaper;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.AbilityTrigger;
import com.playmonumenta.plugins.abilities.AbilityTriggerInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.abilities.KillTriggeredAbilityTracker;
import com.playmonumenta.plugins.abilities.KillTriggeredAbilityTracker.KillTriggeredAbility;
import com.playmonumenta.plugins.abilities.warlock.SoulRend;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.warlock.reaper.DarkPactCS;
import com.playmonumenta.plugins.effects.Aesthetics;
import com.playmonumenta.plugins.effects.Effect;
import com.playmonumenta.plugins.effects.PercentDamageDealt;
import com.playmonumenta.plugins.effects.PercentHeal;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.events.DamageEvent.DamageType;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.network.ClientModHandler;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.plugins.utils.AbsorptionUtils;
import com.playmonumenta.plugins.utils.DamageUtils;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.Hitbox;
import com.playmonumenta.plugins.utils.ItemUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import java.util.NavigableSet;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDeathEvent;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.Constants.TICKS_PER_SECOND;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.INVERT_CHARM_COLOR;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.UPGRADED_BY_L2;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.cooldown;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.perLevel;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.perRegion;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.INDENT;
import static com.playmonumenta.plugins.utils.DescriptionUtils.RED;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;

public class DarkPact extends Ability implements KillTriggeredAbility {
	public static final String PERCENT_HEAL_EFFECT_NAME = "DarkPactPercentHealEffect";
	private static final int PERCENT_HEAL = -1;
	private static final String AESTHETICS_EFFECT_NAME = "DarkPactAestheticsEffect";
	private static final String PERCENT_DAMAGE_DEALT_EFFECT_NAME = "DarkPactPercentDamageDealtEffect";
	private static final int DURATION = TICKS_PER_SECOND * 7;
	private static final int DURATION_INCREASE_ON_KILL = TICKS_PER_SECOND;
	private static final double PERCENT_DAMAGE_DEALT_1 = 0.50;
	private static final double PERCENT_DAMAGE_DEALT_2 = 0.75;
	private static final int ABSORPTION_ON_KILL = 1;
	private static final int MAX_ABSORPTION = 6;
	private static final int COOLDOWN = TICKS_PER_SECOND * 14;
	private static final double EXTENDED_ANTIHEAL = -2.0 / 3.0;
	private static final int CANCEL_WINDOW = TICKS_PER_SECOND * 7;
	private static final int BOSS_DAMAGE_THRESHOLD_R2 = 200;
	private static final int BOSS_DAMAGE_THRESHOLD_R3 = 300;

	public static final String CHARM_COOLDOWN = "Dark Pact Cooldown";
	public static final String CHARM_DAMAGE = "Dark Pact Melee Damage";
	public static final String CHARM_REFRESH = "Dark Pact Refresh";
	public static final String CHARM_CAP = "Dark Pact Absorption Health Cap";
	public static final String CHARM_DURATION = "Dark Pact Buff Duration";
	public static final String CHARM_ABSORPTION = "Dark Pact Absorption Health Per Kill";
	public static final String CHARM_RETRIGGER_TIMER = "Dark Pact Deactivation Restriction Duration";

	public static final String CHARM_ARTIFACT_DPACT_DAMAGE_ON_END = "Dark Pact Damage Per Absorption On Deactivation";
	public static final String CHARM_ARTIFACT_DPACT_AOE_RADIUS = "Dark Pact Deactivation Damage Radius";

	public static final Style PACT_COLOR = Style.style(TextColor.color(0x8C1C67));

	public static final AbilityInfo<DarkPact> INFO =
		new AbilityInfo<>(DarkPact.class, "Dark Pact", DarkPact::new)
			.linkedSpell(ClassAbility.DARK_PACT)
			.scoreboardId("DarkPact")
			.shorthandName("DaP")
			.descriptions(getDescription1(), getDescription2())
			.extraDescription(getExtraDescription())
			.simpleDescription("Deal extra melee damage and gain absorption per kill at the cost of not being able to heal for a short period of time.")
			.cooldown(COOLDOWN, CHARM_COOLDOWN)
			.addTrigger(new AbilityTriggerInfo<>("cast", "cast", DarkPact::cast, new AbilityTrigger(AbilityTrigger.Key.DROP).sneaking(false),
				AbilityTriggerInfo.HOLDING_SCYTHE_RESTRICTION))
			.displayItem(Material.SOUL_SAND)
			.priorityAmount(950); // multiplicative damage before additive

	private final KillTriggeredAbilityTracker mTracker;

	private final double mPercentDamageDealt;
	private final int mDuration;
	private final int mDurationIncreaseOnKill;
	private final double mAbsorption;
	private final double mMaxAbsorption;
	private final double mDamageOnDeactivation;
	private final int mRestrictionDuration;
	private final double mDeactivationDamageRadius;

	private boolean mActive = false;
	private int mStartingTick = 0;
	private double mAddedAbsorption = 0;

	private final DarkPactCS mCosmetic;

	public DarkPact(Plugin plugin, Player player) {
		super(plugin, player, INFO);
		mPercentDamageDealt = CharmManager.getLevelPercentDecimal(player, CHARM_DAMAGE) + (isLevelOne() ? PERCENT_DAMAGE_DEALT_1 : PERCENT_DAMAGE_DEALT_2);
		mDuration = CharmManager.getDuration(mPlayer, CHARM_DURATION, DURATION);
		mDurationIncreaseOnKill = CharmManager.getDuration(mPlayer, CHARM_REFRESH, DURATION_INCREASE_ON_KILL);
		mAbsorption = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_ABSORPTION, ABSORPTION_ON_KILL);
		mMaxAbsorption = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_CAP, MAX_ABSORPTION);
		mRestrictionDuration = CharmManager.getDuration(mPlayer, CHARM_RETRIGGER_TIMER, CANCEL_WINDOW);
		mDamageOnDeactivation = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_ARTIFACT_DPACT_DAMAGE_ON_END, 0);
		mDeactivationDamageRadius = CharmManager.getRadius(mPlayer, CHARM_ARTIFACT_DPACT_AOE_RADIUS, 0);
		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new DarkPactCS());
		mTracker = new KillTriggeredAbilityTracker(player, this, BOSS_DAMAGE_THRESHOLD_R2, BOSS_DAMAGE_THRESHOLD_R2, BOSS_DAMAGE_THRESHOLD_R3);
	}

	public boolean cast() {
		if (mPlugin.mEffectManager.hasEffect(mPlayer, PERCENT_DAMAGE_DEALT_EFFECT_NAME) && Bukkit.getServer().getCurrentTick() - mStartingTick >= mRestrictionDuration) {
			mActive = false;
			ClientModHandler.updateAbility(mPlayer, this);

			mPlugin.mEffectManager.clearEffects(mPlayer, PERCENT_DAMAGE_DEALT_EFFECT_NAME);
			mPlugin.mEffectManager.clearEffects(mPlayer, PERCENT_HEAL_EFFECT_NAME);
			mPlugin.mEffectManager.clearEffects(mPlayer, AESTHETICS_EFFECT_NAME);

			darkPactBomb();

			return true;
		}

		if (isOnCooldown()) {
			return false;
		}

		mAddedAbsorption = 0;

		World world = mPlayer.getWorld();
		mCosmetic.onCast(mPlayer, world, mPlayer.getLocation());

		mActive = true;
		ClientModHandler.updateAbility(mPlayer, this);
		mStartingTick = Bukkit.getServer().getCurrentTick();

		mPlugin.mEffectManager.addEffect(mPlayer, PERCENT_DAMAGE_DEALT_EFFECT_NAME,
			new PercentDamageDealt(mDuration, mPercentDamageDealt)
				.predicate((entity, enemy) -> entity instanceof Player player && ItemUtils.isHoe(player.getInventory().getItemInMainHand()))
				.damageTypes(DamageType.getAllMeleeTypes()).deleteOnAbilityUpdate(true));
		mPlugin.mEffectManager.addEffect(mPlayer, PERCENT_HEAL_EFFECT_NAME, new PercentHeal(mDuration, PERCENT_HEAL)
			.deleteOnAbilityUpdate(true));
		mPlugin.mEffectManager.addEffect(mPlayer, PERCENT_HEAL_EFFECT_NAME, new PercentHeal(mDuration, EXTENDED_ANTIHEAL)
			.deleteOnAbilityUpdate(true));
		mPlugin.mEffectManager.addEffect(mPlayer, AESTHETICS_EFFECT_NAME, new Aesthetics(mDuration,
			(entity, fourHertz, twoHertz, oneHertz) -> mCosmetic.tick(mPlayer, fourHertz, twoHertz, oneHertz),
			(entity) -> mCosmetic.loseEffect(mPlayer)).deleteOnAbilityUpdate(true));

		putOnCooldown();
		return true;
	}

	@Override
	public void entityDeathEvent(EntityDeathEvent event, boolean shouldGenDrops) {
		Effect aestheticsEffect = mPlugin.mEffectManager.getActiveEffect(mPlayer, AESTHETICS_EFFECT_NAME);
		if (aestheticsEffect != null) {
			updateAbsorption(aestheticsEffect, true);
			mCosmetic.onKill(mPlayer, event.getEntity());
		}

		Effect percentDamageEffect = mPlugin.mEffectManager.getActiveEffect(mPlayer, PERCENT_DAMAGE_DEALT_EFFECT_NAME);
		if (percentDamageEffect != null) {
			percentDamageEffect.setDuration(percentDamageEffect.getDuration() + mDurationIncreaseOnKill);
		}
		NavigableSet<Effect> antiHealEffects = mPlugin.mEffectManager.getEffects(mPlayer, PERCENT_HEAL_EFFECT_NAME);
		if (antiHealEffects != null) {
			// extend the non -100% healing effect
			Effect extendedAntiheal = antiHealEffects.first();
			extendedAntiheal.setDuration(extendedAntiheal.getDuration() + mDurationIncreaseOnKill);
		}
	}

	@Override
	public boolean onDamageDelayed(final DamageEvent event, final LivingEntity enemy) {
		if (event.getType().equals(DamageType.TRUE)) {
			return false; // don't count true damage
		}

		mTracker.updateDamageDealtToBosses(event);
		return false;
	}

	@Override
	public void triggerOnKill(LivingEntity mob) {
		if (mob.getScoreboardTags().contains(AbilityUtils.IGNORE_TAG)) {
			return;
		}
		Effect aestheticsEffect = mPlugin.mEffectManager.getActiveEffect(mPlayer, AESTHETICS_EFFECT_NAME);
		if (aestheticsEffect == null) {
			return;
		}
		updateAbsorption(aestheticsEffect, false);
	}

	public void updateAbsorption(Effect aestheticsEffect, boolean extendAbsorptionDuration) {
		double absorptionAdded = AbsorptionUtils.addAbsorption(mPlayer, mAbsorption, mMaxAbsorption, aestheticsEffect.getDuration());
		trackAddedAbsorption(absorptionAdded);
		if (extendAbsorptionDuration) {
			aestheticsEffect.setDuration(aestheticsEffect.getDuration() + mDurationIncreaseOnKill);
		} else {
			aestheticsEffect.setDuration(aestheticsEffect.getDuration());
		}
	}

	public void trackAddedAbsorption(double absorption) {
		mAddedAbsorption += absorption;
	}

	public void darkPactBomb() {
		if (mDamageOnDeactivation > 0) {
			mCosmetic.deactivationDamageApplied(mPlayer, mPlayer.getWorld(), mPlayer.getLocation(), mDeactivationDamageRadius);
			Hitbox hitbox = new Hitbox.SphereHitbox(LocationUtils.getHalfHeightLocation(mPlayer), mDeactivationDamageRadius);
			for (LivingEntity le : hitbox.getHitMobs()) {
				DamageUtils.damage(mPlayer, le, DamageType.MELEE_SKILL, mDamageOnDeactivation * mAddedAbsorption, ClassAbility.DARK_PACT, true, false);
				mCosmetic.deactivationDamageAppliedPerMob(mPlayer, le);
			}
		}
	}

	@Override
	public void periodicTrigger(boolean twoHertz, boolean oneSecond, int ticks) {
		boolean wasActive = mActive;
		mActive = mPlugin.mEffectManager.hasEffect(mPlayer, PERCENT_DAMAGE_DEALT_EFFECT_NAME);
		if (wasActive != mActive) {
			ClientModHandler.updateAbility(mPlayer, this);
			darkPactBomb();
		}
	}

	@Override
	public @Nullable String getMode() {
		return mActive ? "active" : null;
	}

	private static Description<DarkPact> getDescription1() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 1)
			.addTrigger()
			.addDashedLine()
			.addLine("Enter a *Dark Pact* that grants increased").styles(PACT_COLOR)
			.addLine("melee damage but prevents you from healing.")
			.addLine()
			.addStat("Effect: +%p Melee Damage")
				.statValues(stat(a -> a.mPercentDamageDealt, PERCENT_DAMAGE_DEALT_1, UPGRADED_BY_L2))
			.addStat("Effect: *-100% Healing*").styles(RED)
			.addLine(INDENT + "(after %t, becomes -66% Healing)")
				.statValues(stat(DURATION))
			.addStat("Duration: %t")
				.statValues(stat(a -> a.mDuration, DURATION))
			.addStat("Cooldown: %t")
				.statValues(cooldown(COOLDOWN))
			.addLine()
			.addLine("Killing a mob or dealing %d damage to a boss")
				.statValues(perRegion(BOSS_DAMAGE_THRESHOLD_R2, BOSS_DAMAGE_THRESHOLD_R3))
			.addLine("grants you absorption. Additionally, killing a mob")
			.addLine("extends the duration of the *Pact*.").styles(PACT_COLOR)
			.addLine()
			.addStat("Effect: +%d Absorption per kill (max +%d)")
				.statValues(stat(a -> a.mAbsorption, ABSORPTION_ON_KILL), stat(a -> a.mMaxAbsorption, MAX_ABSORPTION))
			.addStat("Duration Increase: +%t per kill")
				.statValues(stat(a -> a.mDurationIncreaseOnKill, DURATION_INCREASE_ON_KILL))
			.addLine()
			.addLine("You may recast *Dark Pact* after %t to").styles(UNDERLINED)
				.statValues(stat(a -> a.mRestrictionDuration, CANCEL_WINDOW, INVERT_CHARM_COLOR))
			.addLine("cancel the pact early.")
			.addDashedLine();
	}

	private static Description<DarkPact> getDescription2() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 2)
			.addDashedLine()
			.addLine("Increase *Dark Pact*'s damage boost.").styles(UNDERLINED)
			.addLine()
			.addStatComparison("Effect: +%p1 -> +%p2 Melee Damage")
				.statValues(stat(PERCENT_DAMAGE_DEALT_1), stat(a -> a.mPercentDamageDealt, PERCENT_DAMAGE_DEALT_2))
			.addLine()
			.addLine("*Soul Rend* can now heal you for a reduced").styles(UNDERLINED)
			.addLine("amount while the *Pact* is active.").styles(PACT_COLOR)
			.addLine()
			.addOtherAbility(() -> SoulRend.INFO, SoulRend.class,
				desc -> desc.addStat("Healing: %d HP")
					.statValues(perLevel(a -> a.mDarkPactHeal, SoulRend.DARK_PACT_HEAL_1, SoulRend.DARK_PACT_HEAL_2)))
			.addDashedLine();
	}

	private static Description<Ability> getExtraDescription() {
		return new FormattedDescriptionBuilder<>()
			.addDashedLine()
			.add(DescriptionUtils.REGION_SCALED_DESC)
			.addDashedLine();
	}

	@Override
	public @Nullable Component getHotbarMessage() {
		ClassAbility classAbility = INFO.getLinkedSpell();
		int remainingCooldown = classAbility == null ? 0 : mPlugin.mTimers.getCooldown(mPlayer.getUniqueId(), classAbility);
		TextColor color = INFO.getActionBarColor();
		String name = INFO.getHotbarName();


		// String output.
		Component output = Component.text("[", NamedTextColor.YELLOW)
			.append(Component.text(name != null ? name : "Error", !mActive ? NamedTextColor.GRAY : color))
			.append(Component.text("]", NamedTextColor.YELLOW));

		output = output.append(Component.text(": ", NamedTextColor.WHITE));

		int elapsedTicks = (Bukkit.getServer().getCurrentTick() - mStartingTick);
		int ticksRemaining = mRestrictionDuration - elapsedTicks;
		if (mActive && ticksRemaining > 0) {
			int secondsRoundedUp = (int) Math.ceil(ticksRemaining / 20.0);
			output = output.append(Component.text("\uD83D\uDD12 " + secondsRoundedUp + "s", NamedTextColor.DARK_RED));
		} else if (remainingCooldown > 0) {
			output = output.append(Component.text(((int) Math.ceil(remainingCooldown / 20.0)) + "s", NamedTextColor.GRAY));
		} else {
			output = output.append(Component.text("✓", NamedTextColor.GREEN, TextDecoration.BOLD));
		}

		return output;
	}
}
