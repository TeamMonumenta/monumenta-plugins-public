package com.playmonumenta.plugins.abilities.rogue;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.AbilityTrigger;
import com.playmonumenta.plugins.abilities.AbilityTriggerInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.rogue.AdvancingShadowsCS;
import com.playmonumenta.plugins.effects.PercentDamageDealt;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.managers.GlowingManager;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.MessagingUtils;
import com.playmonumenta.plugins.utils.MovementUtils;
import com.playmonumenta.plugins.utils.PlayerUtils;
import com.playmonumenta.plugins.utils.ZoneUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.UPGRADED_BY_L2;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.cooldown;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;

public class AdvancingShadows extends Ability {

	private static final int ADVANCING_SHADOWS_RANGE_1 = 11;
	private static final int ADVANCING_SHADOWS_RANGE_2 = 16;
	private static final float ADVANCING_SHADOWS_AOE_KNOCKBACK_SPEED = 0.5f;
	private static final float ADVANCING_SHADOWS_AOE_KNOCKBACK_RANGE = 4;
	private static final double ADVANCING_SHADOWS_OFFSET = 2.7;
	private static final int DURATION = 5 * 20;
	private static final double DAMAGE_BONUS_1 = 0.3;
	private static final double DAMAGE_BONUS_2 = 0.4;
	private static final double ENHANCEMENT_MULTIPLIER = 0.5;
	private static final int ADVANCING_SHADOWS_COOLDOWN = 20 * 20;
	private static final int ENHANCEMENT_KILL_REQUIREMENT_TIME = 20;
	private static final int ENHANCEMENT_CHAIN_DURATION = 20 * 4;

	public static final String CHARM_DAMAGE = "Advancing Shadows Damage Multiplier";
	public static final String CHARM_DURATION = "Advancing Shadows Duration";
	public static final String CHARM_COOLDOWN = "Advancing Shadows Cooldown";
	public static final String CHARM_RANGE = "Advancing Shadows Range";
	public static final String CHARM_KNOCKBACK = "Advancing Shadows Knockback";
	public static final String CHARM_KNOCKBACK_RADIUS = "Advancing Shadows Knockback Radius";
	public static final String CHARM_ENHANCEMENT_TIMER = "Advancing Shadows Recast Timer";
	public static final String CHARM_KILL_TIMER = "Advancing Shadows Kill Timer";
	public static final String CHARM_ENHANCEMENT_MULTIPLIER = "Advancing Shadows Recast Multiplier";

	private static final String PERCENT_DAMAGE_DEALT_EFFECT_NAME = "AdvancingShadowsPercentDamageDealtEffect";

	public static final AbilityInfo<AdvancingShadows> INFO =
		new AbilityInfo<>(AdvancingShadows.class, "Advancing Shadows", AdvancingShadows::new)
			.linkedSpell(ClassAbility.ADVANCING_SHADOWS)
			.scoreboardId("AdvancingShadows")
			.shorthandName("AS")
			.descriptions(getDescription1(), getDescription2(), getDescriptionEnhancement())
			.simpleDescription("Teleport to a mob and gain a damage bonus.")
			.cooldown(ADVANCING_SHADOWS_COOLDOWN, CHARM_COOLDOWN)
			.addTrigger(new AbilityTriggerInfo<>("cast", "cast", AdvancingShadows::cast, new AbilityTrigger(AbilityTrigger.Key.RIGHT_CLICK).sneaking(false),
				AbilityTriggerInfo.HOLDING_TWO_SWORDS_RESTRICTION))
			.displayItem(Material.ENDER_EYE);

	private final double mPercentDamageDealt;
	private final int mDuration;
	private final double mActivationRange;
	private final int mRecastTimer;
	private final double mKnockbackRadius;
	private final float mKnockback;
	private final double mEnhancementMultiplier;
	private final int mEnhancementKillTimer;

	private int mEnhancementKillTick = -999;
	private int mEnhancementChain;
	private boolean mCanRecast = false;

	private final AdvancingShadowsCS mCosmetic;

	public AdvancingShadows(Plugin plugin, Player player) {
		super(plugin, player, INFO);
		mPercentDamageDealt = CharmManager.getLevelPercentDecimal(player, CHARM_DAMAGE) + (isLevelOne() ? DAMAGE_BONUS_1 : DAMAGE_BONUS_2);
		mDuration = CharmManager.getDuration(player, CHARM_DURATION, DURATION);
		mActivationRange = CharmManager.calculateFlatAndPercentValue(player, CHARM_RANGE, (isLevelOne() ? ADVANCING_SHADOWS_RANGE_1 : ADVANCING_SHADOWS_RANGE_2));
		mRecastTimer = CharmManager.getDuration(player, CHARM_ENHANCEMENT_TIMER, ENHANCEMENT_CHAIN_DURATION);
		mEnhancementKillTimer = CharmManager.getDuration(player, CHARM_KILL_TIMER, ENHANCEMENT_KILL_REQUIREMENT_TIME);
		mKnockbackRadius = CharmManager.getRadius(player, CHARM_KNOCKBACK_RADIUS, ADVANCING_SHADOWS_AOE_KNOCKBACK_RANGE);
		mKnockback = (float) CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_KNOCKBACK, ADVANCING_SHADOWS_AOE_KNOCKBACK_SPEED);
		mEnhancementMultiplier = CharmManager.getLevelPercentDecimal(mPlayer, CHARM_ENHANCEMENT_MULTIPLIER) + ENHANCEMENT_MULTIPLIER;

		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new AdvancingShadowsCS());
		mEnhancementChain = 0;
	}

	public boolean cast() {
		// Enhancement: If mCanRecast is true (which shows that targeted mob died in 1s), allow recast of AS for next 3 seconds.
		if (isOnCooldown() && !(isEnhanced() && mCanRecast && mEnhancementKillTick + mRecastTimer >= Bukkit.getCurrentTick())) {
			return false;
		}

		LivingEntity entity = EntityUtils.getHostileEntityAtCursor(mPlayer, mActivationRange);

		if (entity == null) {
			return false;
		}

		if (isEnhanced() && (mEnhancementKillTick + mRecastTimer < Bukkit.getCurrentTick())) {
			// Lose Kill chain if last kill tick was over 80 ticks ago.
			mEnhancementChain = 0;
		}

		mCanRecast = false;

		double origDistance = mPlayer.getLocation().distance(entity.getLocation());
		if (origDistance > mActivationRange) {
			return false;
		}
		Vector dir = LocationUtils.getDirectionTo(entity.getLocation(), mPlayer.getLocation());
		World world = mPlayer.getWorld();
		Location loc = mPlayer.getLocation();

		int i = 0;
		while (loc.distance(entity.getLocation()) > ADVANCING_SHADOWS_OFFSET) {
			i++;
			loc.add(dir.clone().multiply(0.3333));
			mCosmetic.tpTrail(mPlayer, loc, i);
			if (loc.distance(entity.getLocation()) < ADVANCING_SHADOWS_OFFSET) {
				double multiplier = ADVANCING_SHADOWS_OFFSET - loc.distance(entity.getLocation());
				loc.subtract(dir.clone().multiply(multiplier));
				break;
			}
		}
		loc.add(0, 1, 0);

		// Just in case the player's teleportation loc is in a block.
		int count = 0;
		while (count < 5 && (!loc.isChunkLoaded() || loc.getBlock().getType().isSolid())) {
			count++;
			loc.subtract(dir.clone().multiply(1.15));
		}

		// If still solid, something is wrong.
		if (!loc.isChunkLoaded() || loc.getBlock().getType().isSolid()) {
			mCosmetic.tpSoundFail(world, mPlayer);
			return false;
		}

		// Prevent the player from teleporting over void
		if (loc.getY() < 8) {
			boolean safe = false;
			for (int y = 0; y < loc.getY() - 1; y++) {
				Location tempLoc = loc.clone();
				tempLoc.setY(y);
				if (!tempLoc.isChunkLoaded()) {
					continue;
				}
				if (!tempLoc.getBlock().isPassable()) {
					safe = true;
					break;
				}
			}

			// Maybe void - not worth it
			if (!safe) {
				mCosmetic.tpSoundFail(world, mPlayer);
				return false;
			}

			// Don't teleport players below y = 1.1 to avoid clipping into oblivion
			loc.setY(Math.max(1.1, loc.getY()));
		}

		// Extra safeguard to prevent bizarro teleports
		if (mPlayer.getLocation().distance(loc) > mActivationRange) {
			mCosmetic.tpSoundFail(world, mPlayer);
			return false;
		}

		if (loc.distance(entity.getLocation()) <= origDistance && !ZoneUtils.hasZoneProperty(loc, ZoneUtils.ZoneProperty.NO_MOBILITY_ABILITIES) && !ZoneUtils.hasZoneProperty(mPlayer.getLocation(), ZoneUtils.ZoneProperty.NO_MOBILITY_ABILITIES)) {
			PlayerUtils.playerTeleport(mPlayer, loc);
		}

		if (mEnhancementChain == 0) {
			mPlugin.mEffectManager.addEffect(mPlayer, PERCENT_DAMAGE_DEALT_EFFECT_NAME,
				new PercentDamageDealt(mDuration, mPercentDamageDealt).damageTypes(DamageEvent.DamageType.getAllMeleeTypes())
					.deleteOnAbilityUpdate(true));
		} else {
			mPlugin.mEffectManager.addEffect(mPlayer, PERCENT_DAMAGE_DEALT_EFFECT_NAME,
				new PercentDamageDealt(mDuration, mPercentDamageDealt * mEnhancementMultiplier)
					.damageTypes(DamageEvent.DamageType.getAllMeleeTypes()).deleteOnAbilityUpdate(true));
		}
		if (isLevelTwo()) {
			for (LivingEntity mob : EntityUtils.getNearbyMobs(entity.getLocation(),
				mKnockbackRadius, mPlayer)) {
				if (mob != entity) {
					MovementUtils.knockAway(entity, mob, mKnockback, true);
				}
			}
		}

		if (isEnhanced()) {
			GlowingManager.ActiveGlowingEffect glowingEffect = GlowingManager.startGlowing(entity, NamedTextColor.BLACK, mEnhancementKillTimer, GlowingManager.PLAYER_ABILITY_PRIORITY);

			cancelOnDeath(new BukkitRunnable() {
				int mT = 0;

				@Override
				public void run() {
					if (mT > mEnhancementKillTimer) {
						mEnhancementChain = 0;
						if (glowingEffect != null) {
							glowingEffect.clear();
						}

						cancel();
						return;
					} else if (entity.isDead() || !entity.isValid()) {
						mCosmetic.tpChain(world, mPlayer);

						mCanRecast = true;
						mEnhancementKillTick = Bukkit.getCurrentTick();
						mEnhancementChain++;

						MessagingUtils.sendActionBarMessage(mPlayer, "Advancing Shadows Chain: " + mEnhancementChain);
						cancel();
						return;
					}

					mT++;
				}
			}.runTaskTimer(mPlugin, 0, 1));
		}

		mCosmetic.tpParticle(mPlayer, entity);
		mCosmetic.tpSound(world, mPlayer);

		if (mEnhancementChain == 0) {
			putOnCooldown();
		}
		return true;
	}

	@Override
	public @Nullable Component getHotbarMessage() {
		ClassAbility classAbility = INFO.getLinkedSpell();
		int remainingCooldown = classAbility == null ? 0 : mPlugin.mTimers.getCooldown(mPlayer.getUniqueId(), classAbility);
		TextColor color = INFO.getActionBarColor();
		String name = INFO.getHotbarName();

		// String output.
		Component output = Component.text("[", NamedTextColor.YELLOW)
			.append(Component.text(name != null ? name : "Error", color))
			.append(Component.text("]", NamedTextColor.YELLOW))
			.append(Component.text(": ", NamedTextColor.WHITE));

		if (isEnhanced() && mCanRecast && mEnhancementKillTick + mRecastTimer >= Bukkit.getCurrentTick()) {
			output = output.append(Component.text("✓", NamedTextColor.GOLD, TextDecoration.BOLD));
		} else if (remainingCooldown > 0) {
			output = output.append(Component.text(((int) Math.ceil(remainingCooldown / 20.0)) + "s", NamedTextColor.GRAY));
		} else {
			output = output.append(Component.text("✓", NamedTextColor.GREEN, TextDecoration.BOLD));
		}
		return output;
	}

	private static Description<AdvancingShadows> getDescription1() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 1)
			.addTrigger()
			.addDashedLine()
			.addLine("Teleport to a target mob in front of you")
			.addLine("and gain increased melee damage.")
			.addLine()
			.addStat("Effect: +%p Melee Damage for %t")
				.statValues(stat(a -> a.mPercentDamageDealt, DAMAGE_BONUS_1, UPGRADED_BY_L2), stat(a -> a.mDuration, DURATION))
			.addStat("Range: %r")
				.statValues(stat(a -> a.mActivationRange, ADVANCING_SHADOWS_RANGE_1, UPGRADED_BY_L2))
			.addStat("Cooldown: %t")
				.statValues(cooldown(ADVANCING_SHADOWS_COOLDOWN))
			.addDashedLine();
	}

	private static Description<AdvancingShadows> getDescription2() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 2)
			.addDashedLine()
			.addLine("Increase *Advancing Shadows*'s damage").styles(UNDERLINED)
			.addLine("boost and its teleport range.")
			.addLine()
			.addLine("Knock away all other mobs near")
			.addLine("the target mob when you teleport.")
			.addLine()
			.addStatComparison("Effect: +%p -> +%p Melee Damage")
				.statValues(stat(DAMAGE_BONUS_1), stat(a -> a.mPercentDamageDealt, DAMAGE_BONUS_2))
			.addStatComparison("Range: %r -> %r")
				.statValues(stat(ADVANCING_SHADOWS_RANGE_1), stat(a -> a.mActivationRange, ADVANCING_SHADOWS_RANGE_2))
			.addStat("Knockback Radius: %r")
				.statValues(stat(a -> a.mKnockbackRadius, ADVANCING_SHADOWS_AOE_KNOCKBACK_RANGE))
			.addDashedLine();
	}

	private static Description<AdvancingShadows> getDescriptionEnhancement() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 3)
			.addDashedLine()
			.addLine("If the mob you teleported to dies within %t,")
				.statValues(stat(a -> a.mEnhancementKillTimer, ENHANCEMENT_KILL_REQUIREMENT_TIME))
			.addLine("you can recast *Advancing Shadows* in the").styles(UNDERLINED)
			.addLine("next %t to teleport to another mob.")
				.statValues(stat(a -> a.mRecastTimer, ENHANCEMENT_CHAIN_DURATION))
			.addLine()
			.addLine("Recasts provide %p of the damage boost")
				.statValues(stat(a -> a.mEnhancementMultiplier, ENHANCEMENT_MULTIPLIER))
			.addLine("and do not trigger *Deadly Ronde*.").styles(UNDERLINED)
			.addDashedLine();
	}
}
