package com.playmonumenta.plugins.abilities.rogue.swordsage;

import com.playmonumenta.common.LocUtil;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.AbilityTrigger;
import com.playmonumenta.plugins.abilities.AbilityTriggerInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.abilities.MultipleChargeAbility;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.rogue.swordsage.WindWalkCS;
import com.playmonumenta.plugins.effects.PercentDamageReceived;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.utils.BlockUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.Hitbox;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.PlayerUtils;
import com.playmonumenta.plugins.utils.PotionUtils;
import com.playmonumenta.plugins.utils.ZoneUtils;
import com.playmonumenta.plugins.utils.ZoneUtils.ZoneProperty;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.UPGRADED_BY_L2;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.cooldown;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;

public class WindWalk extends MultipleChargeAbility {

	private static final int WIND_WALK_1_COOLDOWN = 25 * 20;
	private static final int WIND_WALK_2_COOLDOWN = 20 * 20;
	private static final int WIND_WALK_MAX_CHARGES = 2;
	private static final int WIND_WALK_DURATION = 20 * 2;
	private static final double WIND_WALK_RADIUS = 2;
	private static final double WIND_WALK_Y_VELOCITY = 0.2;
	private static final double WIND_WALK_Y_VELOCITY_MULTIPLIER = 0.16;
	private static final double WIND_WALK_VELOCITY_BONUS = 1.4;
	private static final int WIND_WALK_CDR = 20 * 4;
	private static final String WIND_WALK_VULN_SOURCE = "WindWalkVuln";
	private static final String WIND_WALK_VULN_AESTHETICS_SOURCE = "WindWalkVulnAesthetics";

	public static final String CHARM_COOLDOWN = "Wind Walk Cooldown";
	public static final String CHARM_CHARGE = "Wind Walk Charge";
	public static final String CHARM_COOLDOWN_REDUCTION = "Wind Walk Cooldown Reduction";
	public static final String CHARM_DURATION = "Wind Walk Debuff Duration";
	public static final String CHARM_ARTIFACT_VULNERABILITY = "Wind Walk Vulnerability Amplifier";
	public static final String CHARM_ARTIFACT_VULNERABILITY_DURATION = "Wind Walk Vulnerability Duration";

	public static final AbilityInfo<WindWalk> INFO =
		new AbilityInfo<>(WindWalk.class, "Wind Walk", WindWalk::new)
			.linkedSpell(ClassAbility.WIND_WALK)
			.scoreboardId("WindWalk")
			.shorthandName("WW")
			.descriptions(getDescription1(), getDescription2())
			.simpleDescription("Dash forwards, stunning and levitating mobs along the path.")
			.cooldown(WIND_WALK_1_COOLDOWN, WIND_WALK_2_COOLDOWN, CHARM_COOLDOWN)
			.addTrigger(new AbilityTriggerInfo<>("cast", "cast", WindWalk::cast, new AbilityTrigger(AbilityTrigger.Key.SWAP).sneaking(false),
				AbilityTriggerInfo.HOLDING_TWO_SWORDS_RESTRICTION))
			.displayItem(Material.QUARTZ);

	private final Set<Entity> mMobsHit = new HashSet<>();
	private final int mDuration;
	private final int mCDR;
	private final double mVulnerability;
	private final int mVulnerabilityDuration;
	private final WindWalkCS mCosmetic;

	private int mLastCastTicks = 0;

	public WindWalk(Plugin plugin, Player player) {
		super(plugin, player, INFO);
		mDuration = CharmManager.getDuration(mPlayer, CHARM_DURATION, WIND_WALK_DURATION);
		mCDR = CharmManager.getDuration(mPlayer, CHARM_COOLDOWN_REDUCTION, WIND_WALK_CDR);
		mMaxCharges = WIND_WALK_MAX_CHARGES + (int) CharmManager.getLevel(player, CHARM_CHARGE);
		mCharges = getChargesOffCooldown();
		mVulnerability = CharmManager.getLevelPercentDecimal(mPlayer, CHARM_ARTIFACT_VULNERABILITY);
		mVulnerabilityDuration = CharmManager.getDuration(mPlayer, CHARM_ARTIFACT_VULNERABILITY_DURATION, 0);
		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new WindWalkCS());
	}

	public boolean cast() {
		if (ZoneUtils.hasZoneProperty(mPlayer, ZoneProperty.NO_MOBILITY_ABILITIES)) {
			return false;
		}

		int ticks = Bukkit.getServer().getCurrentTick();
		// Prevent double casting on accident
		if (ticks - mLastCastTicks <= 5 || !consumeCharge()) {
			return false;
		}
		mLastCastTicks = ticks;

		walk();

		if (isLevelTwo()) {
			mPlugin.mTimers.updateCooldownsExcept(mPlayer, ClassAbility.WIND_WALK, mCDR);
		}
		return true;
	}

	public void walk() {
		Location loc = mPlayer.getLocation();
		World world = mPlayer.getWorld();
		mCosmetic.initialEffects(mPlayer, loc, world);
		Vector direction = loc.getDirection();
		Vector yVelocity = new Vector(0, direction.getY() * WIND_WALK_Y_VELOCITY_MULTIPLIER + WIND_WALK_Y_VELOCITY, 0);
		mPlayer.setVelocity(direction.multiply(WIND_WALK_VELOCITY_BONUS).add(yVelocity));

		mMobsHit.clear();

		cancelOnDeath(new BukkitRunnable() {
			int mTicks = 0;

			@Override
			public void run() {
				if (mPlayer.isDead() || !mPlayer.isOnline() || !LocUtil.isLoaded(mPlayer.getLocation()) || !mPlayer.getWorld().equals(world)) {
					this.cancel();
					return;
				}

				mCosmetic.trailEffect(mPlayer, mTicks);

				Hitbox.AABBHitbox hitbox = new Hitbox.AABBHitbox(world, BoundingBox.of(
					LocationUtils.getHalfHeightLocation(mPlayer),
					WIND_WALK_RADIUS,
					WIND_WALK_RADIUS,
					WIND_WALK_RADIUS
				));
				for (LivingEntity mob : hitbox.getHitMobs()) {
					if (mMobsHit.contains(mob)) {
						continue;
					}
					mMobsHit.add(mob);
					if (!EntityUtils.isBoss(mob)) {
						mCosmetic.enemyStunEffect(mPlayer, mob, world);

						EntityUtils.applyStun(mPlugin, mDuration, mob);

						if (EntityUtils.isElite(mob)) {
							mCosmetic.eliteStunEffect(mPlayer, mob, world);
						} else {
							mCosmetic.nonEliteStunEffect(mPlayer, mob);

							mob.setVelocity(mob.getVelocity().setY(0.5));
							PotionUtils.applyPotion(mPlayer, mob, new PotionEffect(PotionEffectType.LEVITATION, mDuration, 0, true, false));
						}
					}

					if (mVulnerability > 0) {
						// intentionally does not use EntityUtils.applyVulnerability so it can stack with dagger throw vuln
						mPlugin.mEffectManager.addEffect(mob, WIND_WALK_VULN_SOURCE,
							new PercentDamageReceived(mVulnerabilityDuration, mVulnerability));
						mPlugin.mEffectManager.addEffect(mob, WIND_WALK_VULN_AESTHETICS_SOURCE, mCosmetic.getArtifactVulnAesthetics(mVulnerabilityDuration));
					}
				}

				Block block = mPlayer.getLocation().getBlock();
				if (mTicks >= 10 && (
					PlayerUtils.isOnGroundOrMountIsOnGround(mPlayer)
						|| BlockUtils.isWaterlogged(block)
						|| block.getType() == Material.LAVA
						|| BlockUtils.isClimbable(block)
				)) {
					this.cancel();
					return;
				}
				mTicks++;
			}

		}.runTaskTimer(mPlugin, 0, 1));
	}

	@Override
	public void invalidate() {
		mMobsHit.clear();
	}

	private static Description<WindWalk> getDescription1() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 1)
			.addTrigger()
			.addDashedLine()
			.addLine("Dash forwards, stunning and ")
			.addLine("levitating mobs in your path.")
			.addLine("(Elites/Bosses are not levitated)")
			.addLine()
			.addStat("Effect: Stun for %t")
			.statValues(stat(a -> a.mDuration, WIND_WALK_DURATION))
			.addStat("Effect: Levitation 1 for %t")
			.statValues(stat(a -> a.mDuration, WIND_WALK_DURATION))
			.addStat("Charges: %d")
			.statValues(stat(a -> a.mMaxCharges, WIND_WALK_MAX_CHARGES))
			.addStat("Cooldown: %t (per charge)")
			.statValues(cooldown(WIND_WALK_1_COOLDOWN, UPGRADED_BY_L2))
			.addDashedLine();
	}

	private static Description<WindWalk> getDescription2() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 2)
			.addDashedLine()
			.addLine("Reduce *Wind Walk*'s cooldown.").styles(UNDERLINED)
			.addLine()
			.addLine("Casting *Wind Walk* reduces all").styles(UNDERLINED)
			.addLine("your other ability cooldowns.")
			.addLine()
			.addStatComparison("Cooldown: %t -> %t (per charge)")
			.statValues(cooldown(WIND_WALK_1_COOLDOWN), cooldown(WIND_WALK_2_COOLDOWN))
			.addStat("Cooldown Reduction: %t")
			.statValues(stat(a -> a.mCDR, WIND_WALK_CDR))
			.addDashedLine();
	}
}
