package com.playmonumenta.plugins.abilities.mage;

import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.cosmetics.skills.CosmeticSkills;
import com.playmonumenta.plugins.cosmetics.skills.mage.ElementalArrowsCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.SpellshockCS;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.events.DamageEvent.DamageType;
import com.playmonumenta.plugins.itemstats.ItemStatManager;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.itemstats.enchantments.Chaotic;
import com.playmonumenta.plugins.itemstats.enchantments.Duelist;
import com.playmonumenta.plugins.itemstats.enchantments.HexEater;
import com.playmonumenta.plugins.itemstats.enchantments.PointBlank;
import com.playmonumenta.plugins.itemstats.enchantments.Slayer;
import com.playmonumenta.plugins.itemstats.enchantments.Smite;
import com.playmonumenta.plugins.itemstats.enchantments.Sniper;
import com.playmonumenta.plugins.itemstats.enums.AttributeType;
import com.playmonumenta.plugins.itemstats.enums.EnchantmentType;
import com.playmonumenta.plugins.itemstats.enums.Operation;
import com.playmonumenta.plugins.itemstats.enums.Slot;
import com.playmonumenta.plugins.listeners.DamageListener;
import com.playmonumenta.plugins.utils.DamageUtils;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.Hitbox;
import com.playmonumenta.plugins.utils.ItemStatUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Blaze;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Stray;
import org.bukkit.entity.Trident;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.cooldown;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;
import static com.playmonumenta.plugins.utils.DescriptionUtils.UNDERLINED;


public class ElementalArrows extends Ability {
	public static final String NAME = "Elemental Arrows";
	public static final ClassAbility ABILITY = ClassAbility.ELEMENTAL_ARROWS;
	public static final ClassAbility ABILITY_FIRE = ClassAbility.ELEMENTAL_ARROWS_FIRE;
	public static final ClassAbility ABILITY_ICE = ClassAbility.ELEMENTAL_ARROWS_ICE;

	public static final double AOE_DAMAGE_MULTIPLIER = 0.2;
	public static final double ENHANCED_DAMAGE_MULTIPLIER = 0.5;
	public static final int ELEMENTAL_ARROWS_BONUS_DAMAGE = 8;
	public static final int ELEMENTAL_ARROWS_DURATION = 20 * 6;
	public static final double ELEMENTAL_ARROWS_RADIUS = 3.0;
	public static final double SLOW_AMPLIFIER = 0.2;
	public static final int ENHANCED_ARROW_COOLDOWN = 8 * Constants.TICKS_PER_SECOND;
	public static final int ENHANCED_ARROW_STUN_DURATION = Constants.TICKS_PER_SECOND;
	public static final String FIRE_ARROW_METAKEY = "ElementalArrowsFireArrow";
	public static final String ICE_ARROW_METAKEY = "ElementalArrowsIceArrow";
	public static final String THUNDER_ARROW_METAKEY = "ElementalArrowsThunderArrow";

	public static final String CHARM_DAMAGE = "Elemental Arrows Damage";
	public static final String CHARM_AREA_DAMAGE = "Elemental Arrows Area Damage";
	public static final String CHARM_DURATION = "Elemental Arrows Duration";
	public static final String CHARM_STUN_DURATION = "Elemental Arrows Stun Duration";
	public static final String CHARM_SLOWNESS = "Elemental Arrows Slowness Amplifier";
	public static final String CHARM_RANGE = "Elemental Arrows Range";
	public static final String CHARM_THUNDER_COOLDOWN = "Elemental Arrows Thunder Arrow Cooldown";

	public static final AbilityInfo<ElementalArrows> INFO =
		new AbilityInfo<>(ElementalArrows.class, NAME, ElementalArrows::new)
			.linkedSpell(ABILITY)
			.scoreboardId("Elemental")
			.shorthandName("EA")
			.descriptions(getDescription1(), getDescription2(), getDescriptionEnhancement())
			.simpleDescription("Shoot fire and ice projectiles that deal magic damage.")
			.cooldown(0, 0, ENHANCED_ARROW_COOLDOWN, CHARM_THUNDER_COOLDOWN)
			.displayItem(Material.SPECTRAL_ARROW);

	private final int mDuration;
	private final double mSlowAmplifier;
	private final double mAOEMultiplier;
	private final double mRadius;
	private final int mStunDuration;

	private double mLastDamage = 0;
	public boolean mSpellshockEnhanced = false;
	private final ElementalArrowsCS mCosmetic;

	public ElementalArrows(Plugin plugin, Player player) {
		super(plugin, player, INFO);
		mDuration = CharmManager.getDuration(mPlayer, CHARM_DURATION, ELEMENTAL_ARROWS_DURATION);
		mSlowAmplifier = SLOW_AMPLIFIER + CharmManager.getLevelPercentDecimal(mPlayer, CHARM_SLOWNESS);
		mAOEMultiplier = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_AREA_DAMAGE, AOE_DAMAGE_MULTIPLIER);
		mRadius = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_RANGE, ELEMENTAL_ARROWS_RADIUS);
		mStunDuration = CharmManager.getDuration(mPlayer, CHARM_STUN_DURATION, ENHANCED_ARROW_STUN_DURATION);
		mCosmetic = CosmeticSkills.getPlayerCosmeticSkill(player, new ElementalArrowsCS());
	}

	@Override
	public boolean onDamage(DamageEvent event, LivingEntity enemy) {
		if (!(event.getDamager() instanceof Projectile proj)
			|| !EntityUtils.isAbilityTriggeringProjectile(proj, true)
			|| event.getType() != DamageType.PROJECTILE) {
			return false;
		}
		ItemStatManager.PlayerItemStats playerItemStats = DamageListener.getProjectileItemStats(proj);
		if (playerItemStats == null) {
			return false;
		}

		boolean thunder = proj.hasMetadata(THUNDER_ARROW_METAKEY);
		if (proj.hasMetadata(FIRE_ARROW_METAKEY)) {
			applyArrowEffects(event, proj, enemy, thunder, ABILITY_FIRE, playerItemStats, Stray.class, (entity) -> {
				EntityUtils.applyFire(mPlugin, mDuration, entity, mPlayer, playerItemStats);
				mCosmetic.fireEffect(mPlayer, enemy, isLevelTwo(), mRadius);
			});
		} else if (proj.hasMetadata(ICE_ARROW_METAKEY)) {
			applyArrowEffects(event, proj, enemy, thunder, ABILITY_ICE, playerItemStats, Blaze.class, (entity) -> {
				EntityUtils.applySlow(mPlugin, mDuration, mSlowAmplifier, entity);
				mCosmetic.iceEffect(mPlayer, enemy, isLevelTwo(), mRadius);
			});
		}
		return false; // creates new damage instances, but of a type it doesn't handle again
	}

	private void applyArrowEffects(DamageEvent event, Projectile proj, LivingEntity enemy, boolean thunder, ClassAbility ability, ItemStatManager.PlayerItemStats playerItemStats, Class<? extends Entity> bonusEntity, Consumer<LivingEntity> effectAction) {
		double baseDamage = playerItemStats.getMainhandAddStats().get(AttributeType.PROJECTILE_DAMAGE_ADD.getItemStat());
		@Nullable
		ItemStack arrowItem = proj instanceof AbstractArrow arrow ? arrow.getItemStack() : null;
		if (arrowItem != null) {
			baseDamage *= 1 + ItemStatUtils.getAttributeAmount(arrowItem, AttributeType.PROJECTILE_DAMAGE_MULTIPLY, Operation.MULTIPLY, Slot.PROJECTILE);
		}

		double targetDamage = CharmManager.calculateFlatAndPercentValue(mPlayer, CHARM_DAMAGE, baseDamage);
		if (bonusEntity.isInstance(enemy)) {
			targetDamage += ELEMENTAL_ARROWS_BONUS_DAMAGE;
		}
		// PB / Sniper
		targetDamage += PointBlank.apply(mPlayer, enemy, playerItemStats.getItemStats().get(EnchantmentType.POINT_BLANK));
		targetDamage += Sniper.apply(mPlayer, enemy, playerItemStats.getItemStats().get(EnchantmentType.SNIPER));

		// Spec Enchants (only tridents)
		if (event.getDamager() instanceof Trident) {
			targetDamage += Smite.calculateSmiteDamage(true, mPlayer, playerItemStats.getItemStats().get(EnchantmentType.SMITE), enemy);
			targetDamage += Slayer.calculateSlayerDamage(true, mPlayer, playerItemStats.getItemStats().get(EnchantmentType.SLAYER), enemy);
			targetDamage += Duelist.calculateDuelistDamage(true, mPlayer, playerItemStats.getItemStats().get(EnchantmentType.DUELIST), enemy);
		}

		// Hex / Chaos
		targetDamage += HexEater.calculateHexDamage(mPlugin, true, mPlayer, playerItemStats.getItemStats().get(EnchantmentType.HEX_EATER), enemy);
		targetDamage += Chaotic.calculateChaoticDamage(true, mPlayer, playerItemStats.getItemStats().get(EnchantmentType.CHAOTIC), enemy);

		if (thunder) {
			targetDamage *= 1 + ENHANCED_DAMAGE_MULTIPLIER;
		}

		mLastDamage = targetDamage;

		if (thunder) {
			effectAction = effectAction.andThen(entity -> EntityUtils.applyStun(mPlugin, mStunDuration, entity));
			mCosmetic.thunderEffect(mPlayer, enemy, isLevelTwo(), mRadius);
			if (mSpellshockEnhanced) {
				SpellshockCS spellShockCosmetic = CosmeticSkills.getPlayerCosmeticSkill(mPlayer, new SpellshockCS());
				double spellShockLightningDamage = CharmManager.calculateFlatAndPercentValue(mPlayer, Spellshock.CHARM_ENHANCE_LIGHTNING_DAMAGE, Spellshock.ENHANCE_LIGHTNING_DAMAGE);
				double spellShockLightningRange = CharmManager.calculateFlatAndPercentValue(mPlayer, Spellshock.CHARM_ENHANCE_LIGHTNING_RANGE, Spellshock.ENHANCE_LIGHTNING_RANGE);

				Spellshock.spellShockThunder(mPlayer, enemy, spellShockLightningRange, spellShockLightningDamage, Spellshock.ENHANCE_THUNDER, spellShockCosmetic);
			}
		}
		effectAction.accept(enemy);
		//Jank fix - run the effect twice, before and after the damage
		//For some reason, dealing the damage makes the fire clear later in the tick
		//Should be ran beforehand as well so the effects can trigger stuff like Choler
		Consumer<LivingEntity> finalEffectAction = effectAction;
		Bukkit.getScheduler().runTask(mPlugin, () -> finalEffectAction.accept(enemy));

		event.setBaseDamage(0);
		DamageUtils.damage(mPlayer, enemy, new DamageEvent.Metadata(DamageType.MAGIC, ability, playerItemStats, NAME), targetDamage, false, true, false);

		double areaDamage = baseDamage * mAOEMultiplier;
		if (thunder) {
			areaDamage *= 1 + ENHANCED_DAMAGE_MULTIPLIER;
		}

		if (isLevelTwo()) {
			Hitbox hitbox = new Hitbox.SphereHitbox(LocationUtils.getHalfHeightLocation(enemy), mRadius);
			for (LivingEntity mob : hitbox.getHitMobs(enemy)) {
				effectAction.accept(mob);
				DamageUtils.damage(mPlayer, mob, new DamageEvent.Metadata(DamageType.MAGIC, ability, playerItemStats), areaDamage, true, true, false);
			}
		}
	}

	public double getLastDamage() {
		return mLastDamage;
	}

	public static boolean isElementalArrowDamage(DamageEvent event) {
		// Use the "boss spell name" as marker if it's the main projectile damage or AoE damage
		return (event.getAbility() == ClassAbility.ELEMENTAL_ARROWS_FIRE || event.getAbility() == ClassAbility.ELEMENTAL_ARROWS_ICE)
			&& event.getBossSpellName() != null;
	}

	@Override
	public boolean playerShotProjectileEvent(Projectile projectile) {
		if (EntityUtils.isAbilityTriggeringProjectile(projectile, true)) {
			boolean thunderApplied = false;
			if (isEnhanced() && !isOnCooldown()) {
				projectile.setMetadata(THUNDER_ARROW_METAKEY, new FixedMetadataValue(mPlugin, 0));
				mCosmetic.thunderProjectile(mPlayer, projectile, mPlugin);
				thunderApplied = true;
				putOnCooldown();
			}

			if (mPlayer.isSneaking()) {
				projectile.setMetadata(ICE_ARROW_METAKEY, new FixedMetadataValue(mPlugin, 0));
				projectile.setFireTicks(0);
				if (!thunderApplied) {
					mCosmetic.iceProjectile(mPlayer, projectile, mPlugin);
				}
			} else {
				projectile.setMetadata(FIRE_ARROW_METAKEY, new FixedMetadataValue(mPlugin, 0));
				projectile.setFireTicks(ELEMENTAL_ARROWS_DURATION);
				if (!thunderApplied) {
					mCosmetic.fireProjectile(mPlayer, projectile, mPlugin);
				}
			}
		}
		return true;
	}

	private static Description<ElementalArrows> getDescription1() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 1)
			.addDashedLine()
			.addLine("Your critical projectiles deal magic damage (s)")
			.addLine("instead of projectile damage (p).")
			.addLine()
			.addLine("While not sneaking, they are imbued with *Fire*").styles(DescriptionUtils.MAGE_FIRE)
			.addLine("and ignite mobs, dealing bonus damage to Strays.")
			.addLine()
			.addStat("Effect: Fire for %t")
				.statValues(stat(a -> a.mDuration, ELEMENTAL_ARROWS_DURATION))
			.addStat("Bonus Damage: +%d (s) (to Strays)")
				.statValues(stat(ELEMENTAL_ARROWS_BONUS_DAMAGE))
			.addLine()
			.addLine("While sneaking, they are imbued with *Ice* instead").styles(DescriptionUtils.MAGE_ICE)
			.addLine("and slow mobs, dealing bonus damage to Blazes.")
			.addLine()
			.addStat("Effect: %p Slowness for %t")
				.statValues(stat(a -> a.mSlowAmplifier, SLOW_AMPLIFIER), stat(a -> a.mDuration, ELEMENTAL_ARROWS_DURATION))
			.addStat("Bonus Damage: +%d (s) (to Blazes)")
				.statValues(stat(ELEMENTAL_ARROWS_BONUS_DAMAGE))
			.addLine()
			.addLine("*Elemental Arrows* cannot apply *Spellshock*'s *Static*.").styles(UNDERLINED, UNDERLINED, Spellshock.STATIC_COLOR)
			.addDashedLine();
	}

	private static Description<ElementalArrows> getDescription2() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 2)
			.addDashedLine()
			.addLine("*Elemental Arrows* now apply their effects").styles(UNDERLINED)
			.addLine("and deal a portion of their damage to other")
			.addLine("nearby mobs on impact.")
			.addLine()
			.addStat("Area Damage: %p (s) of original")
				.statValues(stat(a -> a.mAOEMultiplier, AOE_DAMAGE_MULTIPLIER))
			.addStat("Radius: %r")
				.statValues(stat(a -> a.mRadius, ELEMENTAL_ARROWS_RADIUS))
			.addDashedLine();
	}

	private static Description<ElementalArrows> getDescriptionEnhancement() {
		return new FormattedDescriptionBuilder<>(() -> INFO, 3)
			.addDashedLine()
			.addLine("Periodically, your next *Elemental Arrow*").styles(UNDERLINED)
			.addLine("is infused with *Thunder*, dealing increased").styles(DescriptionUtils.MAGE_THUNDER)
			.addLine("damage and stunning mobs it hits.")
			.addLine()
			.addStat("Damage Boost: +%p (s)")
				.statValues(stat(ENHANCED_DAMAGE_MULTIPLIER))
			.addStat("Effect: Stun for %t")
				.statValues(stat(a -> a.mStunDuration, ENHANCED_ARROW_STUN_DURATION))
			.addStat("Cooldown: %t")
				.statValues(cooldown(ENHANCED_ARROW_COOLDOWN))
			.addDashedLine();
	}
}
