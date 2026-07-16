package com.playmonumenta.plugins.classes;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.AbilityManager;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.abilities.alchemist.AlchemicalArtillery;
import com.playmonumenta.plugins.abilities.alchemist.AlchemistPotions;
import com.playmonumenta.plugins.abilities.alchemist.Bezoar;
import com.playmonumenta.plugins.abilities.alchemist.BrutalAlchemy;
import com.playmonumenta.plugins.abilities.alchemist.EnergizingElixir;
import com.playmonumenta.plugins.abilities.alchemist.GruesomeAlchemy;
import com.playmonumenta.plugins.abilities.alchemist.IronTincture;
import com.playmonumenta.plugins.abilities.alchemist.UnstableAmalgam;
import com.playmonumenta.plugins.abilities.alchemist.VolatileReaction;
import com.playmonumenta.plugins.abilities.alchemist.apothecary.Panacea;
import com.playmonumenta.plugins.abilities.alchemist.apothecary.TransmutationRing;
import com.playmonumenta.plugins.abilities.alchemist.apothecary.WardingRemedy;
import com.playmonumenta.plugins.abilities.alchemist.harbinger.ScorchedEarth;
import com.playmonumenta.plugins.abilities.alchemist.harbinger.Taboo;
import com.playmonumenta.plugins.abilities.cleric.CelestialBlessing;
import com.playmonumenta.plugins.abilities.cleric.CleansingRain;
import com.playmonumenta.plugins.abilities.cleric.Crusade;
import com.playmonumenta.plugins.abilities.cleric.DivineJustice;
import com.playmonumenta.plugins.abilities.cleric.HandOfLight;
import com.playmonumenta.plugins.abilities.cleric.HeavenlyBoon;
import com.playmonumenta.plugins.abilities.cleric.Illuminate;
import com.playmonumenta.plugins.abilities.cleric.SanctifiedArmor;
import com.playmonumenta.plugins.abilities.cleric.TouchOfRadiance;
import com.playmonumenta.plugins.abilities.cleric.paladin.ChoirBells;
import com.playmonumenta.plugins.abilities.cleric.paladin.HolyJavelin;
import com.playmonumenta.plugins.abilities.cleric.paladin.LuminousInfusion;
import com.playmonumenta.plugins.abilities.cleric.seraph.EtherealAscension;
import com.playmonumenta.plugins.abilities.cleric.seraph.HallowedBeam;
import com.playmonumenta.plugins.abilities.cleric.seraph.KeeperVirtue;
import com.playmonumenta.plugins.abilities.mage.ArcaneStrike;
import com.playmonumenta.plugins.abilities.mage.Channeling;
import com.playmonumenta.plugins.abilities.mage.ElementalArrows;
import com.playmonumenta.plugins.abilities.mage.FrostNova;
import com.playmonumenta.plugins.abilities.mage.MagmaShield;
import com.playmonumenta.plugins.abilities.mage.ManaLance;
import com.playmonumenta.plugins.abilities.mage.PrismaticShield;
import com.playmonumenta.plugins.abilities.mage.Spellshock;
import com.playmonumenta.plugins.abilities.mage.ThunderStep;
import com.playmonumenta.plugins.abilities.mage.arcanist.CosmicMoonblade;
import com.playmonumenta.plugins.abilities.mage.elementalist.Blizzard;
import com.playmonumenta.plugins.abilities.mage.elementalist.Starfall;
import com.playmonumenta.plugins.abilities.rogue.AdvancingShadows;
import com.playmonumenta.plugins.abilities.rogue.ByMyBlade;
import com.playmonumenta.plugins.abilities.rogue.DaggerThrow;
import com.playmonumenta.plugins.abilities.rogue.Dethroner;
import com.playmonumenta.plugins.abilities.rogue.Dodging;
import com.playmonumenta.plugins.abilities.rogue.EscapeDeath;
import com.playmonumenta.plugins.abilities.rogue.Skirmisher;
import com.playmonumenta.plugins.abilities.rogue.Smokescreen;
import com.playmonumenta.plugins.abilities.rogue.ViciousCombos;
import com.playmonumenta.plugins.abilities.rogue.assassin.BodkinBlitz;
import com.playmonumenta.plugins.abilities.rogue.assassin.CloakAndDagger;
import com.playmonumenta.plugins.abilities.rogue.swordsage.BladeDance;
import com.playmonumenta.plugins.abilities.rogue.swordsage.WindWalk;
import com.playmonumenta.plugins.abilities.scout.Fleetfooted;
import com.playmonumenta.plugins.abilities.scout.HuntingCompanion;
import com.playmonumenta.plugins.abilities.scout.PartingShot;
import com.playmonumenta.plugins.abilities.scout.Sharpshooter;
import com.playmonumenta.plugins.abilities.scout.ShrapnelBomb;
import com.playmonumenta.plugins.abilities.scout.SteelTrap;
import com.playmonumenta.plugins.abilities.scout.Swiftness;
import com.playmonumenta.plugins.abilities.scout.Volley;
import com.playmonumenta.plugins.abilities.scout.WindBomb;
import com.playmonumenta.plugins.abilities.scout.hunter.Lockdown;
import com.playmonumenta.plugins.abilities.scout.hunter.PredatorStrike;
import com.playmonumenta.plugins.abilities.scout.ranger.GaleShot;
import com.playmonumenta.plugins.abilities.scout.ranger.RendingRazor;
import com.playmonumenta.plugins.abilities.scout.ranger.TacticalManeuver;
import com.playmonumenta.plugins.abilities.shaman.ChainLightning;
import com.playmonumenta.plugins.abilities.shaman.CleansingTotem;
import com.playmonumenta.plugins.abilities.shaman.EarthenTremor;
import com.playmonumenta.plugins.abilities.shaman.FlameTotem;
import com.playmonumenta.plugins.abilities.shaman.IgnitionDrive;
import com.playmonumenta.plugins.abilities.shaman.InterconnectedHavoc;
import com.playmonumenta.plugins.abilities.shaman.LightningTotem;
import com.playmonumenta.plugins.abilities.shaman.Spiritualism;
import com.playmonumenta.plugins.abilities.shaman.TotemicProjection;
import com.playmonumenta.plugins.abilities.shaman.hexbreaker.DecayedTotem;
import com.playmonumenta.plugins.abilities.shaman.hexbreaker.Devastation;
import com.playmonumenta.plugins.abilities.shaman.hexbreaker.SpiritcatcherOrbs;
import com.playmonumenta.plugins.abilities.shaman.soothsayer.SpiritualCombos;
import com.playmonumenta.plugins.abilities.shaman.soothsayer.TotemicConsecration;
import com.playmonumenta.plugins.abilities.shaman.soothsayer.WhirlwindTotem;
import com.playmonumenta.plugins.abilities.warlock.AmplifyingHex;
import com.playmonumenta.plugins.abilities.warlock.CholericFlames;
import com.playmonumenta.plugins.abilities.warlock.Culling;
import com.playmonumenta.plugins.abilities.warlock.CursedWound;
import com.playmonumenta.plugins.abilities.warlock.GraspingClaws;
import com.playmonumenta.plugins.abilities.warlock.MelancholicLament;
import com.playmonumenta.plugins.abilities.warlock.PhlegmaticResolve;
import com.playmonumenta.plugins.abilities.warlock.SanguineHarvest;
import com.playmonumenta.plugins.abilities.warlock.SoulRend;
import com.playmonumenta.plugins.abilities.warlock.reaper.DarkPact;
import com.playmonumenta.plugins.abilities.warlock.reaper.JudgementChain;
import com.playmonumenta.plugins.abilities.warlock.reaper.VoodooBonds;
import com.playmonumenta.plugins.abilities.warlock.tenebrist.HauntingShades;
import com.playmonumenta.plugins.abilities.warlock.tenebrist.WitheringGaze;
import com.playmonumenta.plugins.abilities.warrior.BruteForce;
import com.playmonumenta.plugins.abilities.warrior.CounterStrike;
import com.playmonumenta.plugins.abilities.warrior.DefensiveLine;
import com.playmonumenta.plugins.abilities.warrior.Formidable;
import com.playmonumenta.plugins.abilities.warrior.Frenzy;
import com.playmonumenta.plugins.abilities.warrior.Riposte;
import com.playmonumenta.plugins.abilities.warrior.ShieldBash;
import com.playmonumenta.plugins.abilities.warrior.Toughness;
import com.playmonumenta.plugins.abilities.warrior.WeaponMastery;
import com.playmonumenta.plugins.abilities.warrior.berserker.Bloodlust;
import com.playmonumenta.plugins.abilities.warrior.berserker.GloriousBattle;
import com.playmonumenta.plugins.abilities.warrior.berserker.MeteorSlam;
import com.playmonumenta.plugins.abilities.warrior.berserker.Rampage;
import com.playmonumenta.plugins.abilities.warrior.guardian.Bodyguard;
import com.playmonumenta.plugins.abilities.warrior.guardian.Challenge;
import com.playmonumenta.plugins.abilities.warrior.guardian.ShieldWall;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.scriptedquests.utils.ScoreboardUtils;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.LineFlag.CENTER_ALIGN;
import static com.playmonumenta.plugins.utils.DescriptionUtils.ALCHEMIST_LORE;
import static com.playmonumenta.plugins.utils.DescriptionUtils.CLERIC_LORE;
import static com.playmonumenta.plugins.utils.DescriptionUtils.MAGE_LORE;
import static com.playmonumenta.plugins.utils.DescriptionUtils.ROGUE_LORE;
import static com.playmonumenta.plugins.utils.DescriptionUtils.SCOUT_LORE;
import static com.playmonumenta.plugins.utils.DescriptionUtils.SHAMAN_LORE;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WARLOCK_LORE;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WARRIOR_LORE;

/**
 * Represents a selectable class for a player.
 *
 * @see PlayerSpec
 */
public enum PlayerClass {
	/**
	 * A sentinel value representing the lack of a class. This may occur when a player simply does not have a class.
	 * <p>
	 * Unless you are sure an instance of {@code PlayerClass} is never {@code NONE}, use one of the functional
	 * wrappers like {@link PlayerClass#map(Function)}.
	 * </p>
	 */
	NONE(
		"No Class",
		NamedTextColor.WHITE,
		Material.BARRIER,
		null,
		List.of(), List.of(), PlayerSpec.NONE, PlayerSpec.NONE, 0
	) {
		@Override
		public <T> Optional<T> map(Function<PlayerClass, T> mapper) {
			return Optional.empty();
		}

		@Override
		public void ifPresent(Consumer<PlayerClass> effect) {
		}

		@Override
		public PlayerClass assertPresent() {
			throw new IllegalStateException("Class not present");
		}

		@Override
		public List<Component> getDescription(Player player) {
			throw new UnsupportedOperationException("can't call PlayerClass#getDescription() on PlayerClass.NONE");
		}
	},
	MAGE(
		"Mage",
		TextColor.fromHexString("#A129D3"),
		Material.BLAZE_ROD,
		Channeling.INFO,
		List.of(
			ArcaneStrike.INFO,
			ElementalArrows.INFO,
			FrostNova.INFO,
			MagmaShield.INFO,
			ManaLance.INFO,
			Spellshock.INFO,
			ThunderStep.INFO,
			PrismaticShield.INFO
		),
		List.of(
			CosmicMoonblade.INFO,

			Blizzard.INFO,
			Starfall.INFO,

			FrostNova.INFO,
			MagmaShield.INFO, // after blizzard
			ManaLance.INFO,
			ThunderStep.INFO
		),
		PlayerSpec.ARCANIST,
		PlayerSpec.ELEMENTALIST,
		1
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Channeling.INFO)
				.addDashedLine()
				.addLine("*Mages are masters of area damage*").styles(MAGE_LORE).flags(CENTER_ALIGN)
				.addLine("*and use wands to assail their foes.*").styles(MAGE_LORE).flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Channeling (Class Passive):*").styles(Style.style(mClassColor))
				.add(Channeling.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Channeling.class), player);
		}
	},
	WARRIOR(
		"Warrior",
		TextColor.fromHexString("#D32818"),
		Material.STONE_AXE,
		Formidable.INFO,
		List.of(
			BruteForce.INFO,
			CounterStrike.INFO,
			DefensiveLine.INFO,
			Frenzy.INFO,
			Riposte.INFO,
			ShieldBash.INFO,
			Toughness.INFO,
			WeaponMastery.INFO
		),
		List.of(
			GloriousBattle.INFO,
			MeteorSlam.INFO,
			Rampage.INFO,
			Bloodlust.INFO,

			Bodyguard.INFO,
			Challenge.INFO,
			ShieldWall.INFO,

			DefensiveLine.INFO,
			ShieldBash.INFO
		),
		PlayerSpec.BERSERKER,
		PlayerSpec.GUARDIAN,
		2
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Formidable.INFO)
				.addDashedLine()
				.addLine("*Warriors favor melee combat and*").styles(WARRIOR_LORE).flags(CENTER_ALIGN)
				.addLine("*can deal and tank heavy damage.*").styles(WARRIOR_LORE).flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Formidable (Class Passive):*").styles(Style.style(mClassColor))
				.add(Formidable.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Formidable.class), player);
		}
	},
	CLERIC(
		"Cleric",
		TextColor.fromHexString("#FFC644"),
		Material.POPPY,
		Crusade.INFO,
		List.of(
			CelestialBlessing.INFO,
			CleansingRain.INFO,
			DivineJustice.INFO,
			HandOfLight.INFO,
			HeavenlyBoon.INFO,
			TouchOfRadiance.INFO,
			Illuminate.INFO,
			SanctifiedArmor.INFO
		),
		List.of(
			ChoirBells.INFO,
			HolyJavelin.INFO,
			LuminousInfusion.INFO,

			EtherealAscension.INFO,
			HallowedBeam.INFO,
			KeeperVirtue.INFO,

			CelestialBlessing.INFO,
			CleansingRain.INFO,
			DivineJustice.INFO,
			HandOfLight.INFO, // after cleansing rain
			TouchOfRadiance.INFO,
			Illuminate.INFO
		),
		PlayerSpec.PALADIN,
		PlayerSpec.SERAPH,
		3
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Crusade.INFO)
				.addDashedLine()
				.addLine("*Clerics support their allies and*").styles(CLERIC_LORE).flags(CENTER_ALIGN)
				.addLine("*specialize in fighting Heretics.*").styles(CLERIC_LORE).flags(CENTER_ALIGN)
				.addLine("(Heretics are Undead and Humanoid mobs)").flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Crusade (Class Passive):*").styles(Style.style(mClassColor))
				.add(Crusade.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Crusade.class), player);
		}
	},
	ROGUE(
		"Rogue",
		TextColor.fromHexString("#36393D"),
		Material.STONE_SWORD,
		Dethroner.INFO,
		List.of(
			AdvancingShadows.INFO,
			ByMyBlade.INFO,
			DaggerThrow.INFO,
			Dodging.INFO,
			EscapeDeath.INFO,
			Skirmisher.INFO,
			Smokescreen.INFO,
			ViciousCombos.INFO
		),
		List.of(
			BladeDance.INFO,
			WindWalk.INFO,

			CloakAndDagger.INFO,

			AdvancingShadows.INFO, // after blade dance
			DaggerThrow.INFO, // after cloak & dagger
			Smokescreen.INFO,
			EscapeDeath.INFO,

			BodkinBlitz.INFO // after smoke screen
		),
		PlayerSpec.SWORDSAGE,
		PlayerSpec.ASSASSIN,
		4
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Dethroner.INFO)
				.addDashedLine()
				.addLine("*Rogues excel in one-on-one battles*").styles(ROGUE_LORE).flags(CENTER_ALIGN)
				.addLine("*and can easily bring down Elites.*").styles(ROGUE_LORE).flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Dethroner (Class Passive):*").styles(Style.style(mClassColor))
				.add(Dethroner.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Dethroner.class), player);
		}
	},
	ALCHEMIST(
		"Alchemist",
		TextColor.fromHexString("#81D434"),
		Material.POTION,
		AlchemistPotions.INFO,
		List.of(
			GruesomeAlchemy.INFO,
			BrutalAlchemy.INFO,
			IronTincture.INFO,
			AlchemicalArtillery.INFO,
			VolatileReaction.INFO,
			UnstableAmalgam.INFO,
			EnergizingElixir.INFO,
			Bezoar.INFO
		),
		List.of(
			Taboo.INFO,
			ScorchedEarth.INFO,
			VolatileReaction.INFO,

			Panacea.INFO,
			TransmutationRing.INFO,
			WardingRemedy.INFO,

			AlchemistPotions.INFO,
			IronTincture.INFO,
			AlchemicalArtillery.INFO, // after Taboo
			UnstableAmalgam.INFO,
			EnergizingElixir.INFO
		),
		PlayerSpec.HARBINGER,
		PlayerSpec.APOTHECARY,
		5
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> AlchemistPotions.INFO)
				.addDashedLine()
				.addLine("*Alchemists employ magic potions to*").styles(ALCHEMIST_LORE).flags(CENTER_ALIGN)
				.addLine("*weaken and destroy their enemies.*").styles(ALCHEMIST_LORE).flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Alchemist Potions (Class Passive):*").styles(Style.style(mClassColor))
				.add(AlchemistPotions.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, AlchemistPotions.class), player);
		}
	},
	SCOUT(
		"Scout",
		TextColor.fromHexString("#59B4EB"),
		Material.BOW,
		Fleetfooted.INFO,
		List.of(
			Volley.INFO,
			HuntingCompanion.INFO,
			SteelTrap.INFO,
			WindBomb.INFO,
			Sharpshooter.INFO,
			ShrapnelBomb.INFO,
			Swiftness.INFO,
			PartingShot.INFO
		),
		List.of(
			Swiftness.INFO,
			WindBomb.INFO,
			ShrapnelBomb.INFO,
			SteelTrap.INFO,

			Lockdown.INFO,
			GaleShot.INFO,
			PredatorStrike.INFO,

			TacticalManeuver.INFO,
			RendingRazor.INFO,
			HuntingCompanion.INFO
		),
		PlayerSpec.RANGER,
		PlayerSpec.HUNTER,
		6
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Fleetfooted.INFO)
				.addDashedLine()
				.addLine("*Scouts are agile masters of*").styles(SCOUT_LORE).flags(CENTER_ALIGN)
				.addLine("*archery and exploration.*").styles(SCOUT_LORE).flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Fleetfooted (Class Passive):*").styles(Style.style(mClassColor))
				.add(Fleetfooted.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Fleetfooted.class), player);
		}
	},
	WARLOCK(
		"Warlock",
		TextColor.fromHexString("#F0489E"),
		Material.STONE_HOE,
		// Warlock is gated behind a quest...

		Culling.INFO,
		List.of(
			AmplifyingHex.INFO,
			PhlegmaticResolve.INFO,
			CholericFlames.INFO,
			CursedWound.INFO,
			MelancholicLament.INFO,
			GraspingClaws.INFO,
			SanguineHarvest.INFO,
			SoulRend.INFO
		),
		List.of(
			DarkPact.INFO,
			JudgementChain.INFO, // after dark pact
			VoodooBonds.INFO,

			HauntingShades.INFO,
			WitheringGaze.INFO,

			AmplifyingHex.INFO,
			CholericFlames.INFO,
			GraspingClaws.INFO,
			MelancholicLament.INFO,
			SanguineHarvest.INFO
		),
		PlayerSpec.REAPER,
		PlayerSpec.TENEBRIST,
		7
	) {
		@Override
		public boolean canPlayerUseClass(Player player) {
			// player can use  this if fast track (getEffectiveSpecs checks this condition)
			return AbilityUtils.getEffectiveSpecs(player) ||
				ScoreboardUtils.getScoreboardValue(player, "Quest13") >= 1;
		}

		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Culling.INFO)
				.addDashedLine()
				.addLine("*Warlocks wield scythes and dark magic*").styles(WARLOCK_LORE).flags(CENTER_ALIGN)
				.addLine("*to bring suffering to their enemies.*").styles(WARLOCK_LORE).flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Culling (Class Passive):*").styles(Style.style(mClassColor))
				.add(Culling.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Culling.class), player);
		}
	},
	SHAMAN(
		"Shaman",
		TextColor.fromHexString("#009900"),
		Material.TOTEM_OF_UNDYING,
		TotemicProjection.INFO,
		List.of(
			CleansingTotem.INFO,
			Spiritualism.INFO,
			FlameTotem.INFO,
			InterconnectedHavoc.INFO,
			LightningTotem.INFO,
			ChainLightning.INFO,
			EarthenTremor.INFO,
			IgnitionDrive.INFO
		),
		List.of(
			InterconnectedHavoc.INFO,
			CleansingTotem.INFO,
			TotemicProjection.INFO,

			LightningTotem.INFO,
			WhirlwindTotem.INFO,
			TotemicConsecration.INFO,
			ChainLightning.INFO,
			SpiritualCombos.INFO,

			DecayedTotem.INFO,
			Devastation.INFO,
			SpiritcatcherOrbs.INFO,

			FlameTotem.INFO,
			EarthenTremor.INFO,
			IgnitionDrive.INFO
		),
		PlayerSpec.SOOTHSAYER,
		PlayerSpec.HEXBREAKER,
		8
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> TotemicProjection.INFO)
				.addDashedLine()
				.addLine("*Shamans use their totems to control*").styles(SHAMAN_LORE).flags(CENTER_ALIGN)
				.addLine("*and defend strategic locations.*").styles(SHAMAN_LORE).flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Totemic Projection (Class Passive):*").styles(Style.style(mClassColor))
				.add(TotemicProjection.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, TotemicProjection.class),
					player);
		}
	};

	/**
	 * The order to display classes in various UI elements. This does not contain {@link PlayerClass#NONE}.
	 */
	public static final List<PlayerClass> CLASS_DISPLAY_ORDER = List.of(ALCHEMIST, CLERIC, MAGE, ROGUE, SCOUT, SHAMAN,
		WARLOCK, WARRIOR);

	/**
	 * The global trigger order for ability triggers. Priorities are from highest to lowest.
	 */
	public static final List<AbilityInfo<?>> TRIGGER_ORDER = CLASS_DISPLAY_ORDER.stream()
		.flatMap(c -> c.triggerOrder().stream())
		.collect(ImmutableList.toImmutableList());

	/**
	 * A list of all abilities for every class.
	 */
	public static final List<AbilityInfo<?>> CLASS_ABILITIES = CLASS_DISPLAY_ORDER.stream()
		.flatMap(c -> Stream.concat(
			c.abilities().stream(),
			Stream.of(c.passive())
		))
		.toList();

	/**
	 * The order to display specializations in various UI elements. This does not contain {@link PlayerClass#NONE}.
	 * <p>
	 * NOTE: Ideally this should be in {@link PlayerSpec}, but is here in order to prevent possible classloading
	 * issues with statics.
	 * </p>
	 */
	public static final List<PlayerSpec> SPEC_DISPLAY_ORDER = CLASS_DISPLAY_ORDER
		.stream()
		.flatMap(x -> x.specs().stream())
		.toList();

	/**
	 * A list of all abilities for every specialization.
	 */
	public static final List<AbilityInfo<?>> SPEC_ABILITIES = SPEC_DISPLAY_ORDER.stream()
		.flatMap(c -> Stream.concat(
			c.abilities().stream(),
			Optional.ofNullable(c.passive()).stream()
		))
		.toList();

	/**
	 * A list of all abilities for every class & specialization.
	 */
	public static final List<AbilityInfo<?>> ALL_ABILITIES = Stream.of(CLASS_ABILITIES, SPEC_ABILITIES)
		.flatMap(Collection::stream)
		.toList();


	static {
		final var missingInTriggerOrder = ALL_ABILITIES
			.stream()
			.filter(a -> !a.getTriggers().isEmpty() && !TRIGGER_ORDER.contains(a))
			.toList();

		if (!missingInTriggerOrder.isEmpty()) {
			throw new IllegalStateException("Abilities with triggers are missing in trigger order:  " + missingInTriggerOrder);
		}
	}

	private final String mClassName;
	protected final TextColor mClassColor;
	private final Material mDisplayItem;

	@Nullable
	private final AbilityInfo<?> mPassive;

	private final PlayerSpec mSpecOne;
	private final PlayerSpec mSpecTwo;
	private final List<AbilityInfo<?>> mAbilities;

	private final List<AbilityInfo<?>> mTriggerOrder;

	private final int mClassId;

	PlayerClass(String className, TextColor classColor, Material displayItem,
				@Nullable AbilityInfo<?> passive,
				List<AbilityInfo<?>> abilities, List<AbilityInfo<?>> triggerOrder, PlayerSpec mSpecOne,
				PlayerSpec mSpecTwo, int classId) {
		this.mClassName = className;
		this.mClassColor = classColor;
		this.mDisplayItem = displayItem;
		this.mPassive = passive;
		this.mSpecOne = mSpecOne;
		this.mSpecTwo = mSpecTwo;
		this.mAbilities = abilities;
		this.mTriggerOrder = triggerOrder;
		this.mClassId = classId;
	}

	public String className() {
		return mClassName;
	}

	public TextColor color() {
		return mClassColor;
	}

	public Material displayItem() {
		return mDisplayItem;
	}

	public AbilityInfo<?> passive() {
		Preconditions.checkArgument(this != NONE);
		return Objects.requireNonNull(mPassive);
	}

	public PlayerSpec specOne() {
		return mSpecOne;
	}

	public PlayerSpec specTwo() {
		return mSpecTwo;
	}

	public List<AbilityInfo<?>> abilities() {
		return mAbilities;
	}

	public List<AbilityInfo<?>> triggerOrder() {
		return mTriggerOrder;
	}

	public int classId() {
		return mClassId;
	}

	/**
	 * Obtains the specializations as an immutable list.
	 *
	 * @return The specializations, with {@code mSpecOne} being then first element.
	 */
	public List<PlayerSpec> specs() {
		return List.of(mSpecOne, mSpecTwo);
	}

	/**
	 * Obtains the specializations as an immutable list.
	 *
	 * @return The specializations, with {@code mSpecOne} being the first element.
	 */
	public List<AbilityInfo<?>> specAbilities() {
		return specs().stream().flatMap(x -> x.abilities().stream()).toList();
	}

	/**
	 * Performs a functional map, treating {@link PlayerClass#NONE} as an empty optional.
	 *
	 * @param mapper The mapping function.
	 * @param <T>    The optional result type.
	 * @return The optional result.
	 */
	public <T> Optional<T> map(Function<PlayerClass, T> mapper) {
		return Optional.of(mapper.apply(this));
	}

	/**
	 * Performs some side effects if class is present.
	 *
	 * @param effect The effect to be executed.
	 */
	public void ifPresent(Consumer<PlayerClass> effect) {
		effect.accept(this);
	}

	/**
	 * Throws an exception if class is {@code NONE}.
	 *
	 * @return {@code this}
	 */
	public PlayerClass assertPresent() {
		return this;
	}

	/**
	 * Looks up class by score.
	 *
	 * @param value The scoreboard value.
	 * @return The corresponding class, or {@link PlayerClass#NONE} if not present.
	 */

	public static PlayerClass getById(int value) {
		return find(x -> x.classId() == value);
	}

	/**
	 * Looks up class by name.
	 *
	 * @param name The class value.
	 * @return The corresponding class, or {@link PlayerClass#NONE} if not present.
	 */

	public static PlayerClass getByName(String name) {
		return find(x -> x.className().equals(name));
	}

	/**
	 * Looks up class with a predicate.
	 *
	 * @param predicate The predicate to execute on each player class.
	 * @return The first match, or {@link PlayerClass#NONE} if no matches were found.
	 */

	public static PlayerClass find(Predicate<PlayerClass> predicate) {
		for (PlayerClass value : values()) {
			if (predicate.test(value)) {
				return value;
			}

		}
		return NONE;
	}

	/**
	 * Obtains the class of a player.
	 *
	 * @param player The player to look up the class for.
	 * @return The player's class or {@link PlayerClass#NONE} if they have no class.
	 */
	public static PlayerClass getPlayerClass(Player player) {
		return getById(ScoreboardUtils.getScoreboardValue(player, AbilityUtils.SCOREBOARD_CLASS_NAME));
	}

	/**
	 * Sets the class of a player.
	 *
	 * @param player The target player.
	 */
	public void setClassForPlayer(Player player) {
		ScoreboardUtils.setScoreboardValue(player, AbilityUtils.SCOREBOARD_CLASS_NAME, mClassId);
	}

	public boolean canPlayerUseClass(Player player) {
		return true;
	}

	private JsonObject toJson() {
		final var res = new JsonObject();

		JsonArray abilities = new JsonArray();
		for (AbilityInfo<?> ability : mAbilities) {
			if (ability != null) {
				abilities.add(ability.toJson());
			}
		}

		JsonArray specs = new JsonArray();
		specs.add(mSpecOne.toJson());
		specs.add(mSpecTwo.toJson());

		res.addProperty("classId", mClassId);
		res.addProperty("className", mClassName);
		// can't be null because this != NONE
		res.add("classPassive", Objects.requireNonNull(passive()).toJson());
		res.add("skills", abilities);
		res.add("specs", specs);

		return res;
	}

	public static JsonElement dumpJson() {
		return new Gson().toJsonTree(Map.of("classes", CLASS_DISPLAY_ORDER.stream().map(PlayerClass::toJson).toList()));
	}

	public abstract List<Component> getDescription(Player player);
}
