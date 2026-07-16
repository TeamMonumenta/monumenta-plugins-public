package com.playmonumenta.plugins.abilities.mage;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.AbilityTrigger;
import com.playmonumenta.plugins.abilities.AbilityTriggerInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.abilities.MultipleChargeAbility;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.mage.MagmaShieldCS;
import com.playmonumenta.plugins.effects.PercentAbilityDamageReceived;
import com.playmonumenta.plugins.effects.PercentDamageReceived;
import com.playmonumenta.plugins.events.DamageEvent.DamageType;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.itemstats.attributes.SpellPower;
import com.playmonumenta.plugins.itemstats.enchantments.Inferno;
import com.playmonumenta.plugins.utils.DamageUtils;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.Hitbox;
import com.playmonumenta.plugins.utils.LocationUtils;
import com.playmonumenta.plugins.utils.MovementUtils;
import java.util.EnumSet;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.UPGRADED_BY_ENHANCE;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.StatFlag.UPGRADED_BY_L2;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.cooldown;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;

public class MagmaShield extends MultipleChargeAbility {

	public static final String NAME = "Magma Shield";

	public static final int DAMAGE_1 = 6;
	public static final int DAMAGE_2 = 12;
	public static final int DAMAGE_ENHANCE = 3;
	private static final int HEIGHT = 6;
	private static final int RADIUS = 7;
	public static final int FIRE_TICKS = 6 * 20;
	public static final float KNOCKBACK = 0.5f;
	// 70° on each side of look direction for XZ-plane (flattened Y),
	// so 140° angle of effect
	private static final int ANGLE = 70;
	public static final int COOLDOWN_TICKS = 12 * 20;
	public static final int ENHANCEMENT_COOLDOWN = 8 * 20;
	public static final float ENHANCEMENT_FIRE_DAMAGE_BONUS = 0.5f;
	public static final float ENHANCEMENT_FIRE_ABILITY_DAMAGE_BONUS = 0.2f;
	public static final String ENHANCEMENT_FIRE_DAMAGE_BONUS_EFFECT_NAME = "MagmaShieldFireDamageBonus";
	public static final String ENHANCEMENT_INFERNO_DAMAGE_BONUS_EFFECT_NAME = "MagmaShieldInfernoDamageBonus";
	public static final String ENHANCEMENT_FIRE_ABILITY_DAMAGE_BONUS_EFFECT_NAME = "MagmaShieldFireAbilityDamageBonus";
	public static final int ENHANCEMENT_BONUS_DURATION = 6 * 20;

	public static final String CHARM_DAMAGE = "Magma Shield Damage";
	public static final String CHARM_RANGE = "Magma Shield Range";
	public static final String CHARM_COOLDOWN = "Magma Shield Cooldown";
	public static final String CHARM_DURATION = "Magma Shield Fire Duration";
	public static final String CHARM_KNOCKBACK = "Magma Shield Knockback";
	public static final String CHARM_CONE = "Magma Shield Cone";
	public static final String CHARM_FIRE_BONUS = "Magma Shield Fire Damage Bonus";
	public static final String CHARM_ABILITY_BONUS = "Magma Shield Fire Ability Damage Bonus";
	public static final String CHARM_DAMAGE_BONUS_DURATION = "Magma Shield Damage Bonus Duration";
	public static final String CHARM_ENHANCE_DAMAGE = "Magma Shield Enhancement Damage Bonus";
	public static final String CHARM_CHARGES = "Magma Shield Charges";

	public static final AbilityInfo<MagmaShield> INFO =
		new AbilityInfo<>(MagmaShield.class, NAME, MagmaShield::new)
			.linkedSpell(ClassAbility.MAGMA_SHIELD)
			.scoreboardId("Magma")
			.shorthandName("MS")
			.descriptions(getDescription1(), getDescription2(), getDescriptionEnhancement())
			.simpleDescription("Damage and ignite mobs in a cone.")
			.quest216Message("-------m-------r-------")
			.cooldown(COOLDOWN_TICKS, COOLDOWN_TICKS, ENHANCEMENT_COOLDOWN, CHARM_COOLDOWN)
			.addTrigger(new AbilityTriggerInfo<>("cast", "cast", MagmaShield::cast, new AbilityTrigger(AbilityTrigger.Key.RIGHT_CLICK).sneaking(true),
				AbilityTriggerInfo.HOLDING_MAGIC_WAND_RESTRICTION))
			.displayItem(Material.MAGMA_CREAM);

	private final double mLevelDamage;
	private final double mEnhancementDamageBonus;
	private final double mRadius;
	private final int mFireDuration;
	private final double mFireBonusDamage;
	private final double mFireAbilityBonusDamage;
	private final int mEnhancementDuration;

	private final MagmaShieldCS mCosmetic;

	public MagmaShield(Plugin plugin, Player player) {
		super(plugin, player, INFO);

		// Should function so that having extra charges without the enhancement is possible but kinda useless.
		mMaxCharges = (isEnhanced() ? 2 : 1) + (int) CharmManager.getLevel(player, CHARM_CHARGES);
		mCharges = getChargesOffCooldown();

		mLevelDamage = CharmManager.calculateFlatAndPercentValue(player, CHARM_DAMAGE, isLevelOne() ? DAMAGE_1 : DAMAGE_2);
		mEnhancementDamageBonus = isEnhanced() ? CharmManager.calculateFlatAndPercentValue(player, CHARM_ENHANCE_DAMAGE, DAMAGE_ENHANCE) : 0;
		mRadius = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_RANGE, RADIUS);
		mFireDuration = CharmManager.getDuration(mPlayer, CHARM_DURATION, FIRE_TICKS);
		mFireBonusDamage = ENHANCEMENT_FIRE_DAMAGE_BONUS + CharmManager.getLevelPercentDecimal(mPlayer, CHARM_FIRE_BONUS);
		mFireAbilityBonusDamage = ENHANCEMENT_FIRE_ABILITY_DAMAGE_BONUS + CharmManager.getLevelPercentDecimal(mPlayer, CHARM_ABILITY_BONUS);
		mEnhancementDuration = CharmManager.getDuration(mPlayer, CHARM_DAMAGE_BONUS_DURATION, ENHANCEMENT_BONUS_DURATION);

		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new MagmaShieldCS());
	}

	public boolean cast() {
		int consumedCharges = consumeAllCharge();
		if (consumedCharges == 0) {
			return false;
		}

		double damage = SpellPower.getSpellDamage(mPlugin, mPlayer, mLevelDamage + mEnhancementDamageBonus * (consumedCharges - 1));
		double angle = Math.min(CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_CONE, ANGLE), 180);
		Hitbox hitbox = Hitbox.approximateCylinderSegment(
			LocationUtils.getHalfHeightLocation(mPlayer).add(0, -HEIGHT, 0), 2 * HEIGHT, mRadius, Math.toRadians(angle));

		for (LivingEntity target : hitbox.getHitMobs()) {
			EntityUtils.applyFire(mPlugin, mFireDuration, target, mPlayer);
			DamageUtils.damage(mPlayer, target, DamageType.MAGIC, damage, mInfo.getLinkedSpell(), true, false);
			MovementUtils.knockAway(mPlayer, target, (float) CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_KNOCKBACK, KNOCKBACK), true);
			if (isEnhanced() && consumedCharges > 1) {
				mPlugin.mEffectManager.addEffect(target, ENHANCEMENT_FIRE_DAMAGE_BONUS_EFFECT_NAME,
					new PercentDamageReceived(mEnhancementDuration, mFireBonusDamage * (consumedCharges - 1), EnumSet.of(DamageType.FIRE)));
				mPlugin.mEffectManager.addEffect(target, ENHANCEMENT_INFERNO_DAMAGE_BONUS_EFFECT_NAME,
					new PercentAbilityDamageReceived(mEnhancementDuration, mFireBonusDamage * (consumedCharges - 1), EnumSet.of(ClassAbility.INFERNO)));
				mPlugin.mEffectManager.addEffect(target, ENHANCEMENT_FIRE_ABILITY_DAMAGE_BONUS_EFFECT_NAME,
					new PercentAbilityDamageReceived(mEnhancementDuration, mFireAbilityBonusDamage * (consumedCharges - 1),
						EnumSet.of(ClassAbility.MAGMA_SHIELD, ClassAbility.ELEMENTAL_ARROWS_FIRE, ClassAbility.ELEMENTAL_SPIRIT_FIRE,
							ClassAbility.STARFALL, ClassAbility.CHOLERIC_FLAMES, ClassAbility.FLAME_TOTEM)));
			}
		}

		mCosmetic.magmaEffects(mPlayer.getWorld(), mPlayer, mRadius, angle);

		return true;
	}

	private static Description<MagmaShield> getDescription1() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 1)
			.addTrigger()
			.addDashedLine()
			.addLine("Deal *Fire* damage, ignite, and").styles(DescriptionUtils.MAGE_FIRE)
			.addLine("knock back mobs in front of you.")
			.addLine()
			.addStat("Damage: %d (s)")
				.statValues(stat(a -> a.mLevelDamage, DAMAGE_1, UPGRADED_BY_L2))
			.addStat("Effect: Fire for %t")
				.statValues(stat(a -> a.mFireDuration, FIRE_TICKS))
			.addStat("Radius: %r (Cone-Shaped)")
				.statValues(stat(a -> a.mRadius, RADIUS))
			.addStat("Cooldown: %t")
				.statValues(cooldown(COOLDOWN_TICKS, UPGRADED_BY_ENHANCE))
			.addDashedLine();
	}

	private static Description<MagmaShield> getDescription2() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 2)
			.addDashedLine()
			.addLine("Increase *Magma Shield*'s damage.").styles(UNDERLINED)
			.addLine()
			.addStatComparison("Damage: %d -> %d (s)")
				.statValues(stat(DAMAGE_1), stat(a -> a.mLevelDamage, DAMAGE_2))
			.addDashedLine();
	}

	private static Description<MagmaShield> getDescriptionEnhancement() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 3)
			.addDashedLine()
			.addLine("*Magma Shield* gains an additional charge").styles(UNDERLINED)
			.addLine("and its cooldown is reduced.")
			.addLine()
			.addLine("All charges are consumed at once. For each")
			.addLine("extra charge consumed, *Magma Shield* deals").styles(UNDERLINED)
			.addLine("increased damage and makes mobs take more")
			.addLine("fire, *Inferno*, and *Fire* ability damage.").styles(Inferno.INFERNO_COLOR, DescriptionUtils.MAGE_FIRE)
			.addLine()
			.addStat("Bonus Damage: +%d (s) (per extra charge)")
				.statValues(stat(a -> a.mEnhancementDamageBonus, DAMAGE_ENHANCE))
			.addStat("Effect: +%p Fire/Inferno Damage for %t")
				.statValues(stat(a -> a.mFireBonusDamage, ENHANCEMENT_FIRE_DAMAGE_BONUS), stat(a -> a.mEnhancementDuration, ENHANCEMENT_BONUS_DURATION))
			.addStat("Effect: +%p Fire Ability Damage for %t")
				.statValues(stat(a -> a.mFireAbilityBonusDamage, ENHANCEMENT_FIRE_ABILITY_DAMAGE_BONUS), stat(a -> a.mEnhancementDuration, ENHANCEMENT_BONUS_DURATION))
			.addStatComparison("Charges: %d -> %d")
				.statValues(stat(1), stat(a -> a.mMaxCharges, 2))
			.addStatComparison("Cooldown: %t -> %t (per charge)")
				.statValues(cooldown(COOLDOWN_TICKS), cooldown(ENHANCEMENT_COOLDOWN))
			.addDashedLine();
	}

}
