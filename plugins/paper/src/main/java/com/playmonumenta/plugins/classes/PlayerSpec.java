package com.playmonumenta.plugins.classes;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.AbilityManager;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.abilities.alchemist.apothecary.Panacea;
import com.playmonumenta.plugins.abilities.alchemist.apothecary.TransmutationRing;
import com.playmonumenta.plugins.abilities.alchemist.apothecary.WardingRemedy;
import com.playmonumenta.plugins.abilities.alchemist.harbinger.EsotericEnhancements;
import com.playmonumenta.plugins.abilities.alchemist.harbinger.ScorchedEarth;
import com.playmonumenta.plugins.abilities.alchemist.harbinger.Taboo;
import com.playmonumenta.plugins.abilities.cleric.paladin.ChoirBells;
import com.playmonumenta.plugins.abilities.cleric.paladin.HolyJavelin;
import com.playmonumenta.plugins.abilities.cleric.paladin.LuminousInfusion;
import com.playmonumenta.plugins.abilities.cleric.paladin.Unwavering;
import com.playmonumenta.plugins.abilities.cleric.seraph.EtherealAscension;
import com.playmonumenta.plugins.abilities.cleric.seraph.HallowedBeam;
import com.playmonumenta.plugins.abilities.cleric.seraph.KeeperVirtue;
import com.playmonumenta.plugins.abilities.cleric.seraph.Rejuvenation;
import com.playmonumenta.plugins.abilities.mage.arcanist.AstralOmen;
import com.playmonumenta.plugins.abilities.mage.arcanist.CosmicMoonblade;
import com.playmonumenta.plugins.abilities.mage.arcanist.SagesInsight;
import com.playmonumenta.plugins.abilities.mage.elementalist.Blizzard;
import com.playmonumenta.plugins.abilities.mage.elementalist.ElementalSpiritFire;
import com.playmonumenta.plugins.abilities.mage.elementalist.Starfall;
import com.playmonumenta.plugins.abilities.rogue.assassin.BodkinBlitz;
import com.playmonumenta.plugins.abilities.rogue.assassin.CloakAndDagger;
import com.playmonumenta.plugins.abilities.rogue.assassin.CoupDeGrace;
import com.playmonumenta.plugins.abilities.rogue.swordsage.BladeDance;
import com.playmonumenta.plugins.abilities.rogue.swordsage.DeadlyRonde;
import com.playmonumenta.plugins.abilities.rogue.swordsage.WindWalk;
import com.playmonumenta.plugins.abilities.scout.hunter.Deadeye;
import com.playmonumenta.plugins.abilities.scout.hunter.Lockdown;
import com.playmonumenta.plugins.abilities.scout.hunter.PredatorStrike;
import com.playmonumenta.plugins.abilities.scout.hunter.QuiverStorm;
import com.playmonumenta.plugins.abilities.scout.ranger.Elusive;
import com.playmonumenta.plugins.abilities.scout.ranger.GaleShot;
import com.playmonumenta.plugins.abilities.scout.ranger.RendingRazor;
import com.playmonumenta.plugins.abilities.scout.ranger.TacticalManeuver;
import com.playmonumenta.plugins.abilities.shaman.hexbreaker.DecayedTotem;
import com.playmonumenta.plugins.abilities.shaman.hexbreaker.Devastation;
import com.playmonumenta.plugins.abilities.shaman.hexbreaker.SpiritcatcherOrbs;
import com.playmonumenta.plugins.abilities.shaman.soothsayer.SpiritualCombos;
import com.playmonumenta.plugins.abilities.shaman.soothsayer.TotemicConsecration;
import com.playmonumenta.plugins.abilities.shaman.soothsayer.WhirlwindTotem;
import com.playmonumenta.plugins.abilities.warlock.reaper.DarkPact;
import com.playmonumenta.plugins.abilities.warlock.reaper.JudgementChain;
import com.playmonumenta.plugins.abilities.warlock.reaper.VoodooBonds;
import com.playmonumenta.plugins.abilities.warlock.tenebrist.HauntingShades;
import com.playmonumenta.plugins.abilities.warlock.tenebrist.RestlessSouls;
import com.playmonumenta.plugins.abilities.warlock.tenebrist.WitheringGaze;
import com.playmonumenta.plugins.abilities.warrior.berserker.Bloodlust;
import com.playmonumenta.plugins.abilities.warrior.berserker.GloriousBattle;
import com.playmonumenta.plugins.abilities.warrior.berserker.MeteorSlam;
import com.playmonumenta.plugins.abilities.warrior.berserker.Rampage;
import com.playmonumenta.plugins.abilities.warrior.guardian.Bodyguard;
import com.playmonumenta.plugins.abilities.warrior.guardian.Challenge;
import com.playmonumenta.plugins.abilities.warrior.guardian.Endurance;
import com.playmonumenta.plugins.abilities.warrior.guardian.ShieldWall;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.scriptedquests.utils.ScoreboardUtils;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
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
 * Represents a selectable specialization for a player
 *
 * @see PlayerClass
 */
public enum PlayerSpec {
	/**
	 * A sentinel value representing the lack of a specialization. This may occur when a player simply does not have a
	 * specialization.
	 * <p>
	 * Unless you are sure an instance of {@code PlayerSpec} is never {@code NONE}, use one of the functional wrappers
	 * like {@link PlayerSpec#map(Function)}.
	 * </p>
	 */
	NONE(null, "No Spec", NamedTextColor.WHITE, Material.BARRIER, List.of(), 0) {
		@Override
		public <T> Optional<T> map(Function<PlayerSpec, T> mapper) {
			return Optional.empty();
		}

		@Override
		public void ifPresent(Consumer<PlayerSpec> effect) {
		}

		@Override
		public PlayerSpec assertPresent() {
			throw new IllegalStateException("Specialization not present");
		}

		@Override
		public List<Component> getDescription(Player player) {
			throw new UnsupportedOperationException("can't call PlayerSpec#getDescription() on PlayerSpec.NONE");
		}
	},
	ARCANIST(
		"Quest103i",
		"Arcanist",
		TextColor.fromHexString("#5d0d80"),
		Material.DRAGON_BREATH,
		List.of(AstralOmen.INFO, CosmicMoonblade.INFO, SagesInsight.INFO),
		1
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>()
				.addDashedLine()
				.addLine("*Arcanists utilize arcane magic to*").styles(MAGE_LORE).flags(CENTER_ALIGN)
				.addLine("*accelerate their spell combos, dealing*").styles(MAGE_LORE).flags(CENTER_ALIGN)
				.addLine("*devastating area damage to anything*").styles(MAGE_LORE).flags(CENTER_ALIGN)
				.addLine("*that gets in their way.*").styles(MAGE_LORE).flags(CENTER_ALIGN)
				.addLine("(Burst Damage, Cooldown Reduction)").flags(CENTER_ALIGN)
				.addDashedLine()
				.getLines();
		}
	},
	ELEMENTALIST(
		"Quest103b",
		"Elementalist",
		TextColor.fromHexString("#5d0d80"),
		Material.BLAZE_POWDER,
		List.of(Blizzard.INFO, ElementalSpiritFire.INFO, Starfall.INFO),
		2
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>()
				.addDashedLine()
				.addLine("*Elementalists wield the power of the*").styles(MAGE_LORE).flags(CENTER_ALIGN)
				.addLine("*elements, controlling large zones and*").styles(MAGE_LORE).flags(CENTER_ALIGN)
				.addLine("*dealing huge bursts of area damage.*").styles(MAGE_LORE).flags(CENTER_ALIGN)
				.addLine("(Area Damage, Crowd Control)").flags(CENTER_ALIGN)
				.addDashedLine()
				.getLines();
		}
	},
	BERSERKER(
		"Quest103a",
		"Berserker",
		TextColor.fromHexString("#80160e"),
		Material.WITHER_SKELETON_SKULL,
		Bloodlust.INFO,
		List.of(GloriousBattle.INFO, MeteorSlam.INFO, Rampage.INFO),
		3
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Bloodlust.INFO)
				.addDashedLine()
				.addLine("*Berserkers are relentless fighters, capable*").styles(WARRIOR_LORE).flags(CENTER_ALIGN)
				.addLine("*of closing the distance and getting up close*").styles(WARRIOR_LORE).flags(CENTER_ALIGN)
				.addLine("*and personal with overwhelming attacks.*").styles(WARRIOR_LORE).flags(CENTER_ALIGN)
				.addLine("(Bruiser, Mobility, Self Healing)").flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Bloodlust (Spec. Passive):*").styles(Style.style(PlayerClass.WARRIOR.color()))
				.add(Bloodlust.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Bloodlust.class), player);
		}
	},
	GUARDIAN(
		"Quest103h",
		"Guardian",
		TextColor.fromHexString("#80160e"),
		Material.SHIELD,
		List.of(Bodyguard.INFO, Challenge.INFO, ShieldWall.INFO),
		4
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Endurance.INFO)
				.addDashedLine()
				.addLine("*Guardians are known for their resilience,*").styles(WARRIOR_LORE).flags(CENTER_ALIGN)
				.addLine("*acting as a shield for allies and a*").styles(WARRIOR_LORE).flags(CENTER_ALIGN)
				.addLine("*fortress that will withstand any foe.*").styles(WARRIOR_LORE).flags(CENTER_ALIGN)
				.addLine("(Tank, Absorption)").flags(CENTER_ALIGN)
				.addLine()
				.addLine("*" + Endurance.NAME + " (Spec. Passive):*").styles(Style.style(PlayerClass.WARRIOR.color()))
				.add(Endurance.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Endurance.class), player);
		}
	},
	PALADIN(
		"Quest103d",
		"Paladin",
		TextColor.fromHexString("#805b0d"),
		Material.GHAST_TEAR,
		Unwavering.INFO,
		List.of(HolyJavelin.INFO, ChoirBells.INFO, LuminousInfusion.INFO),
		5
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Unwavering.INFO)
				.addDashedLine()
				.addLine("*Paladins are forefront fighters, charging*").styles(CLERIC_LORE).flags(CENTER_ALIGN)
				.addLine("*into battle and vanquishing Heretics with*").styles(CLERIC_LORE).flags(CENTER_ALIGN)
				.addLine("*heavy attacks in quick succession.*").styles(CLERIC_LORE).flags(CENTER_ALIGN)
				.addLine("(DPS, Crowd Control, Bruiser)").flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Unwavering (Spec. Passive):*").styles(Style.style(PlayerClass.CLERIC.color()))
				.add(Unwavering.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Unwavering.class), player);
		}
	},
	SERAPH(
		"Quest103k",
		"Seraph",
		TextColor.fromHexString("#805b0d"),
		Material.OCHRE_FROGLIGHT,
		Rejuvenation.INFO,
		List.of(EtherealAscension.INFO, HallowedBeam.INFO, KeeperVirtue.INFO),
		6
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Rejuvenation.INFO)
				.addDashedLine()
				.addLine("*Seraphim are devout casters,*").styles(CLERIC_LORE).flags(CENTER_ALIGN)
				.addLine("*aiding allies and smiting enemies*").styles(CLERIC_LORE).flags(CENTER_ALIGN)
				.addLine("*with divinity from above.*").styles(CLERIC_LORE).flags(CENTER_ALIGN)
				.addLine("(Long Range, Support, Healing)").flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Rejuvenation (Spec. Passive):*").styles(Style.style(PlayerClass.CLERIC.color()))
				.add(Rejuvenation.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Rejuvenation.class), player);
		}
	},
	SWORDSAGE(
		"Quest103c",
		"Swordsage",
		TextColor.fromHexString("#494C51"),
		Material.IRON_HELMET,
		List.of(BladeDance.INFO, DeadlyRonde.INFO, WindWalk.INFO),
		7
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>()
				.addDashedLine()
				.addLine("*Swordsages dance gracefully in the*").styles(ROGUE_LORE).flags(CENTER_ALIGN)
				.addLine("*heart of battle, using dextrous movement*").styles(ROGUE_LORE).flags(CENTER_ALIGN)
				.addLine("*and slashing strikes to duel large*").styles(ROGUE_LORE).flags(CENTER_ALIGN)
				.addLine("*crowds of enemies at once.*").styles(ROGUE_LORE).flags(CENTER_ALIGN)
				.addLine("(Area Damage, Crowd Control, Mobility)").flags(CENTER_ALIGN)
				.addDashedLine()
				.getLines();
		}
	},
	ASSASSIN(
		"Quest103j",
		"Assassin",
		TextColor.fromHexString("#494C51"),
		Material.WITHER_ROSE,
		List.of(BodkinBlitz.INFO, CloakAndDagger.INFO, CoupDeGrace.INFO),
		8
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>()
				.addDashedLine()
				.addLine("*Assassins stay hidden in the shadows,*").styles(ROGUE_LORE).flags(CENTER_ALIGN)
				.addLine("*evading enemies and dealing fatal burst*").styles(ROGUE_LORE).flags(CENTER_ALIGN)
				.addLine("*damage with their precise strikes.*").styles(ROGUE_LORE).flags(CENTER_ALIGN)
				.addLine("(Burst Damage, Stealth)").flags(CENTER_ALIGN)
				.addDashedLine()
				.getLines();
		}
	},
	HARBINGER(
		"Quest103m",
		"Harbinger",
		TextColor.fromHexString("#50800e"),
		Material.DEAD_BUSH,
		List.of(Taboo.INFO, ScorchedEarth.INFO, EsotericEnhancements.INFO),
		9
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>()
				.addDashedLine()
				.addLine("*Harbingers administer vile concoctions*").styles(ALCHEMIST_LORE).flags(CENTER_ALIGN)
				.addLine("*on both enemies and themselves,*").styles(ALCHEMIST_LORE).flags(CENTER_ALIGN)
				.addLine("*debilitating and destroying their*").styles(ALCHEMIST_LORE).flags(CENTER_ALIGN)
				.addLine("*foes by any means necessary.*").styles(ALCHEMIST_LORE).flags(CENTER_ALIGN)
				.addLine("(AoE, High Damage, Health Drain)").flags(CENTER_ALIGN)
				.addDashedLine()
				.getLines();
		}
	},
	APOTHECARY(
		"Quest103f",
		"Apothecary",
		TextColor.fromHexString("#50800e"),
		Material.BLUE_ORCHID,
		List.of(Panacea.INFO, TransmutationRing.INFO, WardingRemedy.INFO),
		10
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>()
				.addDashedLine()
				.addLine("*Apothecaries are forefront casters,*").styles(ALCHEMIST_LORE).flags(CENTER_ALIGN)
				.addLine("*supporting allies and crippling foes*").styles(ALCHEMIST_LORE).flags(CENTER_ALIGN)
				.addLine("*with their many ailments and cures.*").styles(ALCHEMIST_LORE).flags(CENTER_ALIGN)
				.addLine("(Support, Absorption)").flags(CENTER_ALIGN)
				.addDashedLine()
				.getLines();
		}
	},
	RANGER(
		"Quest103e",
		"Ranger",
		TextColor.fromHexString("#1b5b80"),
		Material.WHEAT,
		Elusive.INFO,
		List.of(GaleShot.INFO, RendingRazor.INFO, TacticalManeuver.INFO),
		11
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Elusive.INFO)
				.addDashedLine()
				.addLine("*Rangers are swift on their feet,*").styles(SCOUT_LORE).flags(CENTER_ALIGN)
				.addLine("*using swift strikes and ranged tactics*").styles(SCOUT_LORE).flags(CENTER_ALIGN)
				.addLine("*in order to outspeed any foe.*").styles(SCOUT_LORE).flags(CENTER_ALIGN)
				.addLine("(DPS, Mobility)").flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Elusive (Spec. Passive):*").styles(Style.style(PlayerClass.SCOUT.color()))
				.add(Elusive.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Elusive.class), player);
		}
	},
	HUNTER(
		"Quest103l",
		"Hunter",
		TextColor.fromHexString("#1b5b80"),
		Material.LEATHER,
		Deadeye.INFO,
		List.of(Lockdown.INFO, QuiverStorm.INFO, PredatorStrike.INFO),
		12
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>(() -> Deadeye.INFO)
				.addDashedLine()
				.addLine("*Hunters stay at range, armed with an*").styles(SCOUT_LORE).flags(CENTER_ALIGN)
				.addLine("*arsenal of tools to handle enemies*").styles(SCOUT_LORE).flags(CENTER_ALIGN)
				.addLine("*before they get within arm's reach.*").styles(SCOUT_LORE).flags(CENTER_ALIGN)
				.addLine("(Long-Range, Burst Damage)").flags(CENTER_ALIGN)
				.addLine()
				.addLine("*Deadeye (Spec. Passive):*").styles(Style.style(PlayerClass.SCOUT.color()))
				.add(Deadeye.getDescription())
				.addDashedLine()
				.getLines(AbilityManager.getManager().getPlayerAbilityIgnoringSilence(player, Deadeye.class), player);
		}
	},
	REAPER(
		"Quest103n",
		"Reaper",
		TextColor.fromHexString("#8c1553"),
		Material.WITHER_SKELETON_SKULL,
		List.of(DarkPact.INFO, JudgementChain.INFO, VoodooBonds.INFO),
		13
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>()
				.addDashedLine()
				.addLine("*Reapers are no strangers to dark magic,*").styles(WARLOCK_LORE).flags(CENTER_ALIGN)
				.addLine("*cursing both themselves and their enemies*").styles(WARLOCK_LORE).flags(CENTER_ALIGN)
				.addLine("*to control and destroy any foe.*").styles(WARLOCK_LORE).flags(CENTER_ALIGN)
				.addLine("(DPS, Bruiser, Self Debuff)").flags(CENTER_ALIGN)
				.addDashedLine()
				.getLines();
		}
	},
	TENEBRIST(
		"Quest103g",
		"Tenebrist",
		TextColor.fromHexString("#8c1553"),
		Material.CRIMSON_NYLIUM,
		List.of(HauntingShades.INFO, RestlessSouls.INFO, WitheringGaze.INFO),
		14
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>()
				.addDashedLine()
				.addLine("*Tenebrists wield umbral magic, calling*").styles(WARLOCK_LORE).flags(CENTER_ALIGN)
				.addLine("*forth shades and souls to curse and*").styles(WARLOCK_LORE).flags(CENTER_ALIGN)
				.addLine("*ail hordes of enemies.*").styles(WARLOCK_LORE).flags(CENTER_ALIGN)
				.addLine("(Area Damage, Crowd Control, Debuffs)").flags(CENTER_ALIGN)
				.addDashedLine()
				.getLines();
		}
	},
	SOOTHSAYER(
		"Quest103o",
		"Soothsayer",
		TextColor.fromHexString("#056615"),
		Material.OAK_SAPLING,
		List.of(SpiritualCombos.INFO, WhirlwindTotem.INFO, TotemicConsecration.INFO),
		15
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>()
				.addDashedLine()
				.addLine("*Soothsayers channel the spiritual forces,*").styles(SHAMAN_LORE).flags(CENTER_ALIGN)
				.addLine("*empowering allies and keeping hordes of*").styles(SHAMAN_LORE).flags(CENTER_ALIGN)
				.addLine("*enemies at bay.*").styles(SHAMAN_LORE).flags(CENTER_ALIGN)
				.addLine("(Support, Cooldown Reduction)").flags(CENTER_ALIGN)
				.addDashedLine()
				.getLines();
		}
	},
	HEXBREAKER(
		"Quest103p",
		"Hexbreaker",
		TextColor.fromHexString("#056615"),
		Material.MAGMA_BLOCK,
		List.of(SpiritcatcherOrbs.INFO, DecayedTotem.INFO, Devastation.INFO),
		16
	) {
		@Override
		public List<Component> getDescription(Player player) {
			return new FormattedDescriptionBuilder<>()
				.addDashedLine()
				.addLine("*Hexbreakers deal in omens and rituals,*").styles(SHAMAN_LORE).flags(CENTER_ALIGN)
				.addLine("*sacrificing their totems to deal potent*").styles(SHAMAN_LORE).flags(CENTER_ALIGN)
				.addLine("*area damage to those who oppose them.*").styles(SHAMAN_LORE).flags(CENTER_ALIGN)
				.addLine("(Burst Damage, Crowd Control)").flags(CENTER_ALIGN)
				.addDashedLine()
				.getLines();
		}
	};

	@Nullable
	private final String mQuestScoreName;
	private final String mSpecName;
	private final TextColor mSpecColor;
	private final Material mDisplayItem;
	@Nullable
	private final AbilityInfo<?> mPassive;
	private final List<AbilityInfo<?>> mAbilities;
	private final int mSpecId;

	PlayerSpec(@Nullable String quest, String name, TextColor color, Material displayItem,
			   @Nullable AbilityInfo<?> passive, List<AbilityInfo<?>> mAbilities, int specId) {
		this.mQuestScoreName = quest;
		this.mSpecName = name;
		this.mSpecColor = color;
		this.mDisplayItem = displayItem;
		this.mPassive = passive;
		this.mAbilities = mAbilities;
		this.mSpecId = specId;
	}

	PlayerSpec(@Nullable String quest, String name, TextColor color, Material displayItem,
			   List<AbilityInfo<?>> mAbilities, int specId) {
		this(quest, name, color, displayItem, null, mAbilities, specId);
	}

	public String questScoreName() {
		return Objects.requireNonNull(mQuestScoreName);
	}

	public String specName() {
		return mSpecName;
	}

	public TextColor color() {
		return mSpecColor;
	}

	public Material displayItem() {
		return mDisplayItem;
	}

	public @Nullable AbilityInfo<?> passive() {
		return mPassive;
	}

	public List<AbilityInfo<?>> abilities() {
		return mAbilities;
	}

	public int specId() {
		return mSpecId;
	}

	/**
	 * Performs a functional map, treating {@link PlayerSpec#NONE} as an empty optional.
	 *
	 * @param mapper The mapping function.
	 * @param <T>    The optional result type.
	 * @return The optional result.
	 */
	public <T> Optional<T> map(Function<PlayerSpec, T> mapper) {
		return Optional.of(mapper.apply(this));
	}

	/**
	 * Performs some side effects if class is present.
	 *
	 * @param effect The effect to be executed.
	 */
	public void ifPresent(Consumer<PlayerSpec> effect) {
		effect.accept(this);
	}

	/**
	 * Throws an exception if specialization is {@code NONE}.
	 *
	 * @return {@code this}
	 */
	public PlayerSpec assertPresent() {
		return this;
	}

	/**
	 * Looks up class by score.
	 *
	 * @param value The scoreboard value.
	 * @return The corresponding class, or {@link PlayerSpec#NONE} if not present.
	 */
	public static PlayerSpec getById(int value) {
		return find(x -> x.specId() == value);
	}

	/**
	 * Looks up class by name.
	 *
	 * @param name The class value.
	 * @return The corresponding class, or {@link PlayerClass#NONE} if not present.
	 */
	@NotNull
	public static PlayerSpec getByName(String name) {
		return find(x -> x.specName().equals(name));
	}

	/**
	 * Looks up class with a predicate.
	 *
	 * @param predicate The predicate to execute on each player class.
	 * @return The first match, or {@link PlayerSpec#NONE} if no matches were found.
	 */
	public static PlayerSpec find(Predicate<PlayerSpec> predicate) {
		for (PlayerSpec value : values()) {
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
	 * @return The player's class or {@link PlayerSpec#NONE} if they have no class or if their specialization does not
	 * match their class.
	 */
	public static PlayerSpec getPlayerSpec(Player player) {
		final var res = getById(ScoreboardUtils.getScoreboardValue(player, AbilityUtils.SCOREBOARD_SPEC_NAME));

		if (res == NONE) {
			return NONE;
		}

		if (!PlayerClass.getPlayerClass(player).specs().contains(res)) {
			MMLog.warning(String.format("Specialization of player '%s' does not match their class", player.getName()));
			return NONE;
		}

		return res;
	}

	/**
	 * Sets the class of a player.
	 *
	 * @param player The target player.
	 */
	public void setSpecForPlayer(Player player) {
		ScoreboardUtils.setScoreboardValue(player, AbilityUtils.SCOREBOARD_SPEC_NAME, mSpecId);
	}

	JsonObject toJson() {
		JsonArray abilities = new JsonArray();
		for (AbilityInfo<?> ability : mAbilities) {
			if (ability != null) {
				abilities.add(ability.toJson());
			}
		}

		JsonObject info = new JsonObject();
		info.addProperty("specId", mSpecId);
		if (mSpecName != null) {
			info.addProperty("specName", mSpecName);
		}
		if (mPassive != null) {
			info.add("specPassive", mPassive.toJson());
		}

		if (mQuestScoreName != null) {
			info.addProperty("specQuestScore", mQuestScoreName);
		}

		info.add("specSkills", abilities);
		return info;
	}

	public boolean canPlayerUseSpec(Player player) {
		if (mQuestScoreName == null) {
			return true;
		}

		if (AbilityUtils.getEffectiveSpecs(player)) {
			return true;
		}

		return ScoreboardUtils.getScoreboardValue(player, mQuestScoreName) >= 100;
	}

	public abstract List<Component> getDescription(Player player);
}
