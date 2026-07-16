package com.playmonumenta.plugins.abilities;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.abilities.mage.elementalist.ElementalSpiritFire;
import com.playmonumenta.plugins.abilities.mage.elementalist.ElementalSpiritIce;
import com.playmonumenta.plugins.classes.PlayerClass;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.PlayerUtils;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import com.playmonumenta.plugins.utils.StringUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import static com.playmonumenta.plugins.utils.DescriptionUtils.ALCHEMIST_ARROW;
import static com.playmonumenta.plugins.utils.DescriptionUtils.BLACK;
import static com.playmonumenta.plugins.utils.DescriptionUtils.CLERIC_ARROW;
import static com.playmonumenta.plugins.utils.DescriptionUtils.DARK_GREY;
import static com.playmonumenta.plugins.utils.DescriptionUtils.DISABLED;
import static com.playmonumenta.plugins.utils.DescriptionUtils.GREY;
import static com.playmonumenta.plugins.utils.DescriptionUtils.INDENT;
import static com.playmonumenta.plugins.utils.DescriptionUtils.MAGE_ARROW;
import static com.playmonumenta.plugins.utils.DescriptionUtils.RED;
import static com.playmonumenta.plugins.utils.DescriptionUtils.REGION_ISLES;
import static com.playmonumenta.plugins.utils.DescriptionUtils.REGION_RING;
import static com.playmonumenta.plugins.utils.DescriptionUtils.REGION_VALLEY;
import static com.playmonumenta.plugins.utils.DescriptionUtils.ROGUE_ARROW;
import static com.playmonumenta.plugins.utils.DescriptionUtils.SCOUT_ARROW;
import static com.playmonumenta.plugins.utils.DescriptionUtils.SHAMAN_ARROW;
import static com.playmonumenta.plugins.utils.DescriptionUtils.TRIGGER_LABEL;
import static com.playmonumenta.plugins.utils.DescriptionUtils.TRIGGER_TEXT;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WARLOCK_ARROW;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WARRIOR_ARROW;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WHITE;

@SuppressWarnings("PMD.TooManyStaticImports")
public class FormattedDescriptionBuilder<T extends Ability> implements MultiLineDescription<T> {
	private static final List<Style> ARROW_COLORS = List.of(ALCHEMIST_ARROW, CLERIC_ARROW, MAGE_ARROW, ROGUE_ARROW, SCOUT_ARROW, SHAMAN_ARROW, WARLOCK_ARROW, WARRIOR_ARROW);

	protected final Supplier<AbilityInfo<T>> mInfo;
	private final List<DescriptionLine<T>> mDescriptions;
	private final int mDescriptionLevel;

	private @Nullable Style mArrowColor;
	private int mPadding;
	private LineFlag mDashedLineType;
	private Style mDashedLineColor;

	// For FDB, treat each DescriptionLine in the list as its own line (usually)!
	// Some lines will have flags too for things that need to be calculated at runtime.
	public enum LineFlag {
		DASHED_LINE,
		DIAMOND_LINE,
		DOTTED_LINE,

		// In the future will maybe make CENTER_ALIGN or RIGHT_ALIGN flags, maybe a COLLAPSIBLE one
		NO_PADDING,
		CENTER_ALIGN,
		SMALL_CAPS
	}

	// For tracking description info per line
	private record DescriptionLine<T extends Ability>(Description<T> description, EnumSet<LineFlag> flags) {
		boolean has(LineFlag flag) {
			return flags.contains(flag);
		}
	}

	private record ComponentLine(Component component, EnumSet<LineFlag> flags) {
		static final EnumSet<LineFlag> HORIZONTAL_LINE_FLAGS =
			EnumSet.of(LineFlag.DASHED_LINE, LineFlag.DIAMOND_LINE, LineFlag.DOTTED_LINE);

		boolean isHorizontalLine() {
			return !Collections.disjoint(flags, HORIZONTAL_LINE_FLAGS);
		}

		boolean has(LineFlag flag) {
			return flags.contains(flag);
		}
	}

	public FormattedDescriptionBuilder() {
		this(() -> null);
	}

	public FormattedDescriptionBuilder(Supplier<AbilityInfo<T>> info) {
		this(info, 0);
	}

	public FormattedDescriptionBuilder(Supplier<AbilityInfo<T>> info, int level) {
		mInfo = info;
		mDescriptions = new ArrayList<>();
		mDescriptionLevel = level;

		mArrowColor = null;
		mPadding = 8;
		mDashedLineType = LineFlag.DIAMOND_LINE;
		mDashedLineColor = BLACK;
	}

	public FormattedDescriptionBuilder<T> arrowColor(@Nullable Style color) {
		mArrowColor = color;
		return this;
	}

	public FormattedDescriptionBuilder<T> padding(int padding) {
		mPadding = padding;
		return this;
	}

	public FormattedDescriptionBuilder<T> dashedLineType(LineFlag flag) {
		mDashedLineType = flag;
		return this;
	}

	public FormattedDescriptionBuilder<T> dashedLineColor(Style color) {
		mDashedLineColor = color;
		return this;
	}

	public FormattedDescriptionBuilder<T> cloneSettings() {
		return new FormattedDescriptionBuilder<>(mInfo, mDescriptionLevel)
			.arrowColor(mArrowColor)
			.padding(mPadding)
			.dashedLineType(mDashedLineType)
			.dashedLineColor(mDashedLineColor);
	}

	// Internal method; should typically not be used
	public FormattedDescriptionBuilder<T> add(Description<T> description, LineFlag... flags) {
		if (description instanceof FormattedDescriptionBuilder<T> fdb) {
			mDescriptions.addAll(fdb.mDescriptions);
		} else {
			EnumSet<LineFlag> flagSet = EnumSet.noneOf(LineFlag.class);
			flagSet.addAll(Arrays.asList(flags));
			mDescriptions.add(new DescriptionLine<>(description, flagSet));
		}
		return this;
	}

	public FormattedDescriptionBuilder<T> add(Description<T> description, EnumSet<LineFlag> flags) {
		if (description instanceof FormattedDescriptionBuilder<T> fdb) {
			mDescriptions.addAll(fdb.mDescriptions);
		} else {
			mDescriptions.add(new DescriptionLine<>(description, flags));
		}
		return this;
	}

	/**
	 * Represents the value of a stat on a particular ability.
	 * Supports a base value and a getter to get the charm-affected, real value on the ability.
	 */
	public static class StatValue<S extends Ability> {
		private final BiFunction<S, Player, ? extends Number> mRealValue;
		private final BiFunction<S, Player, ? extends Number> mBaseValue;
		private final EnumSet<StatFlag> mFlags = EnumSet.noneOf(StatFlag.class);

		public enum StatFlag {
			// mutually exclusive, controlling level behavior
			UPGRADED_BY_L2,
			UPGRADED_BY_ENHANCE,
			UPGRADED_BY_BOTH,
			DISABLE,

			INVERT_CHARM_COLOR,
			REGION_SCALED
		}

		/**
		 * Used on abilities that repeat the same stat across multiple levels. i.e. 6 -> 12 damage.
		 * Helps define formatting behavior (i.e. which level to display charm bonus, which level to strike out)
		 */
		public enum LevelBehavior {
			ENABLED(a -> false, a -> true), // never greyed out; always shows charm bonus
			DISABLED(a -> true, a -> false), // always greyed out, never shows charm bonus

			// value changes between Level 1 and 2
			LEVEL_1(Ability::isLevelTwo, Ability::isLevelOne),
			LEVEL_2(a -> false, Ability::isLevelTwo),

			// value changes between Level 1, 2, and Enhancement
			NOT_ENHANCED_1(a -> a.isEnhanced() || a.isLevelTwo(), a -> !a.isEnhanced() && a.isLevelOne()),
			NOT_ENHANCED_2(a -> a.isEnhanced() && a.isLevelTwo(), a -> !a.isEnhanced() && a.isLevelTwo()),
			ENHANCED(a -> false, Ability::isEnhanced),

			// value changes between Level 1 and Enhancement only
			NOT_ENHANCED_1_EXCLUSIVE(Ability::isEnhanced, a -> !a.isEnhanced());

			private final Predicate<Ability> mDisableCondition;
			private final Predicate<Ability> mCharmBonusCondition;

			LevelBehavior(Predicate<Ability> disableCondition, Predicate<Ability> charmBonusCondition) {
				mDisableCondition = disableCondition;
				mCharmBonusCondition = charmBonusCondition;
			}
		}

		public StatValue(BiFunction<S, Player, ? extends Number> baseValue) {
			this(baseValue, baseValue);
		}

		public StatValue(BiFunction<S, Player, ? extends Number> realValue, BiFunction<S, Player, ? extends Number> baseValue) {
			mRealValue = realValue;
			mBaseValue = baseValue;
		}

		public StatValue<S> addFlags(StatFlag... flags) {
			mFlags.addAll(Arrays.asList(flags));
			return this;
		}

		public StatValue<S> addFlags(EnumSet<StatFlag> flags) {
			mFlags.addAll(flags);
			return this;
		}

		// Static factory methods for abilities to use
		public static <S extends Ability> StatValue<S> stat(Number baseValue, StatFlag... flags) {
			return new StatValue<S>((a, p) -> baseValue).addFlags(flags);
		}

		public static <S extends Ability> StatValue<S> stat(BiFunction<S, Player, ? extends Number> baseValueGetter, StatFlag... flags) {
			return new StatValue<>(baseValueGetter).addFlags(flags);
		}

		public static <S extends Ability> StatValue<S> stat(Function<S, ? extends Number> realValue, Number baseValue, StatFlag... flags) {
			return new StatValue<S>((a, p) -> realValue.apply(a), (a, p) -> baseValue).addFlags(flags);
		}

		public static <S extends Ability> StatValue<S> stat(BiFunction<S, Player, ? extends Number> realValueGetter, BiFunction<S, Player, ? extends Number> baseValueGetter, StatFlag... flags) {
			return new StatValue<>(realValueGetter, baseValueGetter).addFlags(flags);
		}

		public static <S extends Ability> StatValue<S> perRegion(double[] regionalValues, StatFlag... flags) {
			if (regionalValues.length == 2) {
				return perRegion(regionalValues[0], regionalValues[1], flags);
			} else if (regionalValues.length == 3) {
				return perRegion(regionalValues[0], regionalValues[1], regionalValues[2], flags);
			} else {
				throw new IllegalArgumentException("perRegion array should only have 2 or 3 values!");
			}
		}

		public static <S extends Ability> StatValue<S> perRegion(Function<S, ? extends Number> realValue, double[] regionalValues, StatFlag... flags) {
			if (regionalValues.length == 2) {
				return perRegion(realValue, regionalValues[0], regionalValues[1], flags);
			} else if (regionalValues.length == 3) {
				return perRegion(realValue, regionalValues[0], regionalValues[1], regionalValues[2], flags);
			} else {
				throw new IllegalArgumentException("perRegion array should only have 2 or 3 values!");
			}
		}

		public static <S extends Ability> StatValue<S> perRegion(Number region1, Number region2, StatFlag... flags) {
			return new StatValue<S>((a, p) -> AbilityUtils.getRegionScaled(p, region1, region2)).addFlags(StatFlag.REGION_SCALED).addFlags(flags);
		}

		public static <S extends Ability> StatValue<S> perRegion(Number region1, Number region2, Number region3, StatFlag... flags) {
			return new StatValue<S>((a, p) -> AbilityUtils.getRegionScaled(p, region1, region2, region3)).addFlags(StatFlag.REGION_SCALED).addFlags(flags);
		}

		public static <S extends Ability> StatValue<S> perRegion(Function<S, ? extends Number> realValue, Number region1, Number region2, StatFlag... flags) {
			return new StatValue<S>((a, p) -> realValue.apply(a), (a, p) -> AbilityUtils.getRegionScaled(p, region1, region2)).addFlags(StatFlag.REGION_SCALED).addFlags(flags);
		}

		public static <S extends Ability> StatValue<S> perRegion(Function<S, ? extends Number> realValue, Number region1, Number region2, Number region3, StatFlag... flags) {
			return new StatValue<S>((a, p) -> realValue.apply(a), (a, p) -> AbilityUtils.getRegionScaled(p, region1, region2, region3)).addFlags(StatFlag.REGION_SCALED).addFlags(flags);
		}

		public static <S extends Ability> StatValue<S> perLevel(Number level1, Number level2, StatFlag... flags) {
			return new StatValue<S>((a, p) -> (a == null || a.isLevelOne()) ? level1 : level2).addFlags(flags);
		}

		public static <S extends Ability> StatValue<S> perLevel(Function<S, ? extends Number> realValue, Number level1, Number level2, StatFlag... flags) {
			return new StatValue<S>((a, p) -> realValue.apply(a), (a, p) -> (a == null || a.isLevelOne()) ? level1 : level2).addFlags(flags);
		}

		public static <S extends Ability> StatValue<S> cooldown(int baseValue, StatFlag... flags) {
			EnumSet<StatFlag> newFlags = EnumSet.of(StatFlag.INVERT_CHARM_COLOR);
			newFlags.addAll(List.of(flags));
			return new StatValue<S>((a, p) -> a.getCharmCooldown(baseValue), (a, p) -> baseValue).addFlags(newFlags);
		}

		public static <S extends Ability> StatValue<S> scoreboard(String objective, StatFlag... flags) {
			return new StatValue<S>((a, p) -> ScoreboardUtils.getScoreboardValue(p, objective).orElse(0)).addFlags(flags);
		}

		/**
		 * <p>Creates a Component containing the numerical value of the stat, alongside any bonus from charms.
		 * Only displays charm bonus when the ability is at the corresponding level.
		 * The number format depends on the content of the placeholder string in the description.
		 * The placeholder string has format "%[formatOption]".</p>
		 *
		 * <p>formatOption: required. Determines how the stat value is represented.
		 * <ul>
		 * <li>%d = decimal, i.e. 2.5 (default)</li>
		 * <li>%p = percentage, i.e. 20%</li>
		 * <li>%r = radius/range, i.e. 2.5 Blocks</li>
		 * <li>%t = time, i.e. 2.5s </li>
		 * </ul></p>
		 *
		 * @param ability the ability this stat value is for
		 * @see FormattedDescriptionBuilder#statValues(StatValue[])
		 * @return a Component rendering a stat value with strikeout and/or charm bonus
		 */
		public Component get(@Nullable S ability, @Nullable Player player, String placeholder, int descriptionLevel) {
			boolean hasSign = false;
			if (placeholder.charAt(0) == '+') {
				hasSign = true;
				placeholder = placeholder.substring(1);
			}

			char formatOption = placeholder.charAt(1);
			Function<Double, String> valueFormat = switch (formatOption) {
				case 'r' -> value -> StringUtils.to2DP(value) + " Blocks";
				case 'p' -> StringUtils::multiplierToPercentageWithSign;
				case 't' -> value -> StringUtils.ticksToSeconds(value) + "s";
				default -> StringUtils::to2DP; // case 'd'
			};

			LevelBehavior level = getLevelBehavior(descriptionLevel);
			boolean invertColor = mFlags.contains(StatFlag.INVERT_CHARM_COLOR);
			boolean regionScaled = mFlags.contains(StatFlag.REGION_SCALED);

			Component output = Component.text((hasSign ? "+" : "") + valueFormat.apply(mBaseValue.apply(ability, player).doubleValue()));

			// Only give region-scaled values a region-corresponding color if the player has R2/R3 unlocked
			if (regionScaled && player != null && (PlayerUtils.hasUnlockedIsles(player) || PlayerUtils.hasUnlockedRing(player))) {
				Style regionStyle = switch (ServerProperties.getRegion(player)) {
					case ISLES -> REGION_ISLES;
					case RING -> REGION_RING;
					default -> REGION_VALLEY;
				};
				output = output.style(regionStyle);
			}
			if (ability == null) {
				if (level == LevelBehavior.DISABLED) {
					return output.style(DISABLED);
				}
				return output;
			} else if (level.mDisableCondition.test(ability)) {
				return output.style(DISABLED);
			} else if (level.mCharmBonusCondition.test(ability)) {
				double diff = mRealValue.apply(ability, player).doubleValue() - mBaseValue.apply(ability, player).doubleValue();
				if (Math.abs(diff) > 0.001) {
					boolean positive = diff >= 0;
					String sign = positive ? "+" : "";
					TextColor color = CharmManager.getCharmEffectColor(positive, invertColor, false); // Don't use pink in the skill descriptions

					if (formatOption == 'r') {
						output = Component.text((hasSign ? "+" : "") + StringUtils.to2DP(mBaseValue.apply(ability, player).doubleValue()))
							.append(Component.text(" (" + sign + StringUtils.to2DP(diff) + ") ", color))
							.append(Component.text("Blocks"));
					} else {
						output = output.append(Component.text(" (" + sign + valueFormat.apply(diff) + ")", color));
					}
				}
				return output;
			} else {
				return output;
			}
		}

		private LevelBehavior getLevelBehavior(int descriptionLevel) {
			LevelBehavior level;
			if (mFlags.contains(StatFlag.DISABLE)) {
				level = LevelBehavior.DISABLED;
			} else {
				level = switch (descriptionLevel) {
					case 1 -> {
						if (mFlags.contains(StatFlag.UPGRADED_BY_L2)) {
							yield LevelBehavior.LEVEL_1;
						}
						if (mFlags.contains(StatFlag.UPGRADED_BY_ENHANCE)) {
							yield LevelBehavior.NOT_ENHANCED_1_EXCLUSIVE;
						}
						if (mFlags.contains(StatFlag.UPGRADED_BY_BOTH)) {
							yield LevelBehavior.NOT_ENHANCED_1;
						}
						yield LevelBehavior.ENABLED;
					}
					case 2 -> {
						if (mFlags.contains(StatFlag.UPGRADED_BY_ENHANCE)) {
							yield LevelBehavior.NOT_ENHANCED_2;
						}
						yield LevelBehavior.LEVEL_2;
					}
					case 3 -> LevelBehavior.ENHANCED;
					default -> LevelBehavior.ENABLED;
				};
			}
			return level;
		}
	}

	/**
	 * Inserts a width-adaptive dashed line.
	 * Will be replaced with the correct width at the final getLines() method.
	 * @see FormattedDescriptionBuilder#getLines(Ability, Player)
	 */
	public FormattedDescriptionBuilder<T> addDashedLine() {
		return add((a, p) -> Component.space(), mDashedLineType);
	}

	public FormattedDescriptionBuilder<T> addLine() {
		return add((a, p) -> Component.space());
	}

	public FormattedDescriptionBuilder<T> addLine(String string) {
		return add((a, p) -> {
			Component line = Component.text(string, GREY);

			if (!(string.startsWith("*") && string.endsWith("*"))) {
				line = line.replaceText(builder -> {
					// Style any StatValues in normal text lines as WHITE
					builder.match("(?<!\\()[+-]?%[dprt]\\w*(?![^()]*\\))");
					builder.replacement((matchResult, b) -> b.style(WHITE));
				}).replaceText(builder -> {
					// Parentheticals should be DARK_GREY
					builder.match("\\(.*?\\)");
					builder.replacement((matchResult, b) -> b.style(DARK_GREY));
				});
			}

			return line;
		});
	}

	public FormattedDescriptionBuilder<T> addListItem(String str) {
		return add((a, p) -> {
			Component value = Component.text(str, WHITE);

			value = applyParentheticalStyle(value);

			return Component.text(INDENT + "• ", DARK_GREY).append(value);
		});
	}

	public FormattedDescriptionBuilder<T> addStat(String str) {
		return add((a, p) -> {
			String[] nameAndValue = str.split(":", 2);

			Component label = Component.text(nameAndValue[0] + ":", GREY);
			Component value = Component.text(nameAndValue.length > 1 ? nameAndValue[1] : "", WHITE);

			value = applyPrepositionStyle(value);
			value = applyParentheticalStyle(value);

			return Component.text("▶ ", getArrowColor()).append(label).append(value);
		});
	}

	public FormattedDescriptionBuilder<T> addStatComparison(String string) {
		return add((a, p) -> {
			// All strings should have structure: "label: oldValue -> newValue"
			String[] parts = string.split(":|->");
			Component label = Component.text(parts[0] + ": ", GREY);
			Component oldValue = Component.text(parts[1].trim(), DISABLED);
			Component arrow = Component.text(" →", GREY);
			Component newValue = Component.text(parts[2], WHITE);

			oldValue = oldValue.replaceText(builder -> {
				// We want 2 -> 4 Blocks, not 2 Blocks -> 4 Blocks!
				builder.match("%r");
				builder.replacement((matchResult, b) -> b.content("%d"));
			}).replaceText(builder -> {
				// Add a text flag so that the later .statValues() call knows to disable stats to the left of the arrow
				builder.match("\\+?%[dprt]\\w*");
				builder.replacement((matchResult, b) -> b.content(matchResult.group() + "DISABLE"));
			});

			newValue = applyPrepositionStyle(newValue);
			newValue = applyParentheticalStyle(newValue);

			return Component.text("▶ ", getArrowColor()).append(label).append(oldValue).append(arrow).append(newValue);
		});
	}

	public FormattedDescriptionBuilder<T> addIf(BiPredicate<T, Player> condition, UnaryOperator<FormattedDescriptionBuilder<T>> descApplier) {
		FormattedDescriptionBuilder<T> otherDescription = descApplier.apply(cloneSettings());

		for (DescriptionLine<T> line : otherDescription.mDescriptions) {
			Description<T> conditionalLine = (a, p) -> condition.test(a, p) ? line.description().get(a, p) : Component.empty();
			add(conditionalLine, line.flags());
		}
		return this;
	}

	public FormattedDescriptionBuilder<T> addIfElse(BiPredicate<T, Player> condition, UnaryOperator<FormattedDescriptionBuilder<T>> descIfTrue, UnaryOperator<FormattedDescriptionBuilder<T>> descIfFalse) {
		FormattedDescriptionBuilder<T> trueDescription = descIfTrue.apply(cloneSettings());
		FormattedDescriptionBuilder<T> falseDescription = descIfFalse.apply(cloneSettings());

		for (DescriptionLine<T> line : trueDescription.mDescriptions) {
			Description<T> conditionalLine = (a, p) -> condition.test(a, p) ? line.description().get(a, p) : Component.empty();
			add(conditionalLine, line.flags());
		}
		for (DescriptionLine<T> line : falseDescription.mDescriptions) {
			Description<T> conditionalLine = (a, p) -> condition.test(a, p) ? Component.empty() : line.description().get(a, p);
			add(conditionalLine, line.flags());
		}
		return this;
	}

	public <S extends Ability> FormattedDescriptionBuilder<T> addOtherAbility(Supplier<AbilityInfo<S>> otherInfo, Class<S> otherClass, UnaryOperator<FormattedDescriptionBuilder<S>> descApplier) {
		FormattedDescriptionBuilder<S> otherDescription = descApplier.apply(new FormattedDescriptionBuilder<>(otherInfo, mDescriptionLevel).arrowColor(mArrowColor));

		// Need to convert all Description<S> into Description<T>, then add them all to our mDescriptions
		for (DescriptionLine<S> line : otherDescription.mDescriptions) {
			Description<S> otherLineDescription = line.description();
			Description<T> convertedDescription = (a, p) -> otherLineDescription.get(Plugin.getInstance().mAbilityManager.getPlayerAbilityIgnoringSilence(p, otherClass), p);
			add(convertedDescription, line.flags());
		}
		return this;
	}

	public FormattedDescriptionBuilder<T> addCharmEffects(Player player) {
		AbilityInfo<T> ability = mInfo.get();
		if (ability == null) {
			return this;
		}
		String abilityName = ability.getDisplayName();
		if (abilityName == null) {
			return this;
		}

		if (!PlayerUtils.hasUnlockedRing(player)) {
			return this;
		}

		boolean charmsEnabled = ServerProperties.getAbilityEnhancementsEnabled(player);

		HashSet<Map.Entry<String, Double>> charmEffects = new HashSet<>(CharmManager.getInstance().getSummaryOfAllAttributes(player, CharmManager.CharmType.NORMAL).entrySet());
		charmEffects.removeIf(entry -> {
			if (ability == ElementalSpiritFire.INFO) {
				// Because it has "Fire/Ice Elemental Spirit X" charm effects
				return !entry.getKey().contains("Elemental Spirit");
			} else {
				return !entry.getKey().contains(abilityName);
			}
		});

		// let's sort them in terms of their order of definition
		List<String> effectOrder = Plugin.getInstance().mCharmManager.mCharmEffectList;
		List<Map.Entry<String, Double>> sortedEffects = charmEffects.stream()
			.sorted(Comparator.comparingInt(entry -> effectOrder.indexOf(CharmManager.getPlainEffectName(entry.getKey()))))
			.toList();

		if (sortedEffects.isEmpty()) {
			addStat("Charm Effects: *None*").styles(DARK_GREY);
		} else {
			if (charmsEnabled) {
				addStat("Charm Effects:");
			} else {
				addStat("Charm Effects: *Disabled*").styles(RED);
			}
			for (Map.Entry<String, Double> entry : sortedEffects) {
				String effectName = CharmManager.getPlainEffectName(entry.getKey());
				double value = entry.getValue();

				Style style = charmsEnabled ? Style.style(CharmManager.getCharmEffectColor(value > 0, effectName)) : DISABLED;
				String effectString = (value > 0 ? "+" : "") + StringUtils.to2DP(value) + (entry.getKey().contains("%") ? "% " : " ") + effectName;
				addListItem("*" + effectString + "*").styles(style);
			}
		}

		return this;
	}

	public FormattedDescriptionBuilder<T> flags(LineFlag... flags) {
		if (mDescriptions.isEmpty()) {
			throw new IllegalStateException("No descriptions to apply flags to!");
		}

		DescriptionLine<T> previousLine = mDescriptions.removeLast();
		return add(previousLine.description(), flags);
	}

	/**
	 * Replaces instances of {%d, %p, %t, ...} in the mostly recently added line with the real stat values.
	 * @param statValues the list of stat values to insert into the component
	 * @see StatValue#get(Ability, Player, String, int)
	 * @return this FormattedDescriptionBuilder, with stat values inserted into the last added line
	 */
	@SafeVarargs
	public final FormattedDescriptionBuilder<T> statValues(StatValue<T>... statValues) {
		if (mDescriptions.isEmpty()) {
			throw new IllegalStateException("No descriptions to apply stat values to!");
		}

		DescriptionLine<T> previousLine = mDescriptions.removeLast();
		return add((a, p) -> {
			Component component = previousLine.description().get();

			for (StatValue<T> statValue : statValues) {
				component = component.replaceText(builder -> {
					builder.match("(\\+?%[dprt])\\w*");
					builder.once();
					builder.replacement((matchResult, b) -> {
						if (matchResult.group().contains("DISABLE")) {
							statValue.addFlags(StatValue.StatFlag.DISABLE);
						}
						return statValue.get(a, p, matchResult.group(1), mDescriptionLevel);
					});
				});
			}

			return component;
		}, previousLine.flags());
	}

	public FormattedDescriptionBuilder<T> styles(Style... styles) {
		return styles(Arrays.stream(styles).toList());
	}

	/**
	 * Applies styles to sections of the component bounded by asterisks.
	 * The number of styles should correspond to the number of asterisk-bounded sections in the component.
	 * i.e. "Increase *Mana Lance*'s damage."
	 * @param styles the list of styles to apply to sections bounded by asterisks.
	 * @return a Component with styles applied
	 */
	public FormattedDescriptionBuilder<T> styles(List<Style> styles) {
		if (mDescriptions.isEmpty()) {
			throw new IllegalStateException("No descriptions to apply styles to!");
		}

		DescriptionLine<T> previousLine = mDescriptions.removeLast();
		return add((a, p) -> {
			Component component = previousLine.description().get();
			for (Style style : styles) {
				component = component.replaceText(builder -> {
					builder.match("\\*(.*?)\\*");
					builder.once();
					builder.replacement((matchResult, b) -> b.content(matchResult.group(1)).style(style));
				});
			}
			return component;
		}, previousLine.flags());
	}

	public FormattedDescriptionBuilder<T> addTrigger() {
		return addTrigger(0);
	}

	public FormattedDescriptionBuilder<T> addTrigger(int index) {
		return addTrigger(index, null);
	}

	public FormattedDescriptionBuilder<T> addTrigger(int index, @Nullable String extraCondition, LineFlag... flags) {
		return add((a, p) -> {
			AbilityTriggerInfo<T> triggerInfo = getTriggerInfo(index, p);
			return triggerInfo == null ? Component.empty() : triggerInfo.getTriggerComponent();
		}).add((a, p) -> {
			AbilityTriggerInfo<T> triggerInfo = getTriggerInfo(index, p);
			return triggerInfo == null ? Component.empty() : triggerInfo.getRequirementComponent(extraCondition);
		}, flags);
	}

	private @Nullable AbilityTriggerInfo<T> getTriggerInfo(int index, @Nullable Player p) {
		AbilityInfo<T> info = mInfo.get();
		if (info == null) {
			return null;
		}
		List<AbilityTriggerInfo<T>> triggers = info.getTriggers();
		if (index > triggers.size()) {
			return null;
		}
		AbilityTriggerInfo<T> triggerInfo = triggers.get(index);
		if (p == null) {
			return triggerInfo;
		} else {
			return triggerInfo.withCustomTrigger(info, p);
		}
	}

	public FormattedDescriptionBuilder<T> addCustomTrigger(String trigger, LineFlag... flags) {
		return add((a, p) -> Component.text("Trigger: ", TRIGGER_LABEL).append(Component.text(trigger, TRIGGER_TEXT)), flags);
	}

	public FormattedDescriptionBuilder<T> addAction(String string, Style style) {
		return add((a, p) -> DescriptionUtils.actionLine(string, style), LineFlag.NO_PADDING);
	}

	public FormattedDescriptionBuilder<T> addAction(Component component) {
		return add((a, p) -> DescriptionUtils.actionLine(component), LineFlag.NO_PADDING);
	}

	@Override
	public List<Component> getLines(@Nullable T ability, @Nullable Player player) {
		List<ComponentLine> lines = new ArrayList<>();
		for (DescriptionLine<T> line : mDescriptions) {
			Component component = line.description().get(ability, player);
			if (component == Component.empty()) {
				continue;
			}

			component = applyDamageTypeIcons(component);
			if (!line.has(LineFlag.NO_PADDING)) {
				component = applyPadding(component);
			}
			if (line.has(LineFlag.SMALL_CAPS)) {
				component = applySmallCaps(component);
			}

			lines.add(new ComponentLine(component, line.flags()));
		}

		// Apply horizontal lines; they will be slightly wider than the actual longest width of the box
		int textWidth = lines.stream().mapToInt(line -> DescriptionUtils.getPixelWidth(line.component())).max().orElse(0);
		List<ComponentLine> step1 = new ArrayList<>();
		for (ComponentLine line : lines) {
			Component component = line.component();
			if (line.isHorizontalLine()) {
				component = applyHorizontalLine(textWidth, line.flags());
			}
			step1.add(new ComponentLine(component, line.flags()));
		}

		// We need to recompute box width since the horizontal lines widened it by a bit. But the width should be final from now on
		int finalWidth = step1.stream().mapToInt(line -> DescriptionUtils.getPixelWidth(line.component())).max().orElse(0);
		List<Component> step2 = new ArrayList<>();
		for (ComponentLine line : step1) {
			Component component = line.component();
			if (line.has(LineFlag.CENTER_ALIGN)) {
				component = applyCenterAlign(finalWidth, component);
			}
			step2.add(component);
		}

		return step2;
	}

	@Override
	public Component get(@Nullable T ability, @Nullable Player player) {
		List<Component> lines = getLines(ability, player);
		Component output = Component.empty();
		for (int i = 0; i < lines.size(); i++) {
			output = output.append(lines.get(i));
			if (i < lines.size() - 1) {
				output = output.appendNewline();
			}
		}
		return output;
	}

	// Private helper methods beyond this point

	/**
	 * Applies consistent styling for stats, such as automatically coloring certain prepositions or parentheticals.
	 * @param component the component to style
	 * @return the styled component
	 */
	private static Component applyPrepositionStyle(Component component) {
		return component.replaceText(builder -> {
			// Prepositions like "for" in "20% Slowness for 5s" should be GREY
			builder.match("\\s(for|every|over|of|per|if|to|\\+)\\s|,");
			builder.replacement((matchResult, b) -> b.style(GREY));
		});
	}

	private static Component applyParentheticalStyle(Component component) {
		return component.replaceText(builder -> {
			// Parentheticals in stats "(max 4 mobs)" should be DARK_GREY
			builder.match("\\(.*?\\)");
			builder.replacement((matchResult, b) -> b.style(DARK_GREY));
		});
	}

	private Style getArrowColor() {
		if (mArrowColor != null) {
			return mArrowColor;
		}

		AbilityInfo<T> ability = mInfo.get();

		if (ability == null) {
			return DARK_GREY;
		}

		// Elemental Spirits edge case... because ElementalSpiritsIce isn't technically in Mage's ability list
		if (ability == ElementalSpiritIce.INFO) {
			return MAGE_ARROW;
		}

		for (int i = 0; i < PlayerClass.CLASS_DISPLAY_ORDER.size(); i++) {
			PlayerClass playerClass = PlayerClass.CLASS_DISPLAY_ORDER.get(i);
			if (playerClass.abilities().contains(ability) || playerClass.passive() == ability
				|| playerClass.specOne().abilities().contains(ability) || playerClass.specOne().passive() == ability
				|| playerClass.specTwo().abilities().contains(ability) || playerClass.specTwo().passive() == ability) {
				return ARROW_COLORS.get(i);
			}
		}
		return DARK_GREY;
	}

	/**
	 * Replaces instances of (m), (p), or (s) in the line component with damage type icons.
	 * (m) - Melee
	 * (p) - Projectile
	 * (s) - Magic
	 * @param component the Component to find and replace in
	 * @return a Component with damage type icons added in
	 */
	private static Component applyDamageTypeIcons(Component component) {
		return component.replaceText(builder -> {
			builder.match("\\((m|p|s|h|m\\/p)\\)");
			builder.replacement((matchResult, b) -> {
				Component icon = switch (matchResult.group(1)) {
					case "m" -> Component.text("🗡", TextColor.color(0xFF5555));
					case "p" -> Component.text("🏹", TextColor.color(0x00AAAA));
					case "s" -> Component.text("⭐", TextColor.color(0xAA00AA));
					case "m/p" -> Component.text("🗡", TextColor.color(0xFF5555)) // for Hunting Companion
						.append(Component.text("/", DARK_GREY))
						.append(Component.text("🏹", TextColor.color(0x00AAAA)));
					default -> Component.empty();
				};
				return Component.text("(", DARK_GREY).append(icon).append(Component.text(")", DARK_GREY));
			});
		});
	}

	private Component applyPadding(Component component) {
		if (mPadding > 0) {
			Component spaces = Component.text(" ".repeat(mPadding)).font(Key.key("minecraft:include/default")).decoration(TextDecoration.BOLD, false);
			return spaces.append(Component.empty().font(Key.key("minecraft:default")).append(component)).append(spaces);
		} else {
			return component;
		}
	}

	private Component applySmallCaps(Component component) {
		return component.replaceText(builder -> {
			builder.match("[a-zA-Z]+");
			builder.replacement((matchResult, b) -> {
				String originalText = matchResult.group();
				String smallCapsText = StringUtils.smallCaps(originalText);
				return b.content(smallCapsText);
			});
		});
	}

	/**
	 * Replaces all horizontal line flags with filler lines adapting to the width of the tooltip box.
	 * @param boxWidth the pixel width of the tooltip box
	 * @return a component with horizontal dashed lines filling the box width
	 */
	private Component applyHorizontalLine(int boxWidth, EnumSet<LineFlag> flags) {
		if (flags.contains(LineFlag.DASHED_LINE)) {
			int dashesNeeded = (int) Math.ceil(boxWidth / 8d);
			return Component.text("–".repeat(dashesNeeded), mDashedLineColor.decorate(TextDecoration.BOLD));
		} else if (flags.contains(LineFlag.DOTTED_LINE)) {
			int dashesNeeded = (int) Math.ceil(boxWidth / 3d);
			return Component.text("·".repeat(dashesNeeded), mDashedLineColor.decorate(TextDecoration.BOLD));
		} else if (flags.contains(LineFlag.DIAMOND_LINE)) {
			int pairsNeeded = (int) Math.ceil((boxWidth - 15) / 11d);

			return Component.text("◆", mDashedLineColor)
				.append(Component.text("·" + "–·".repeat(pairsNeeded)).decorate(TextDecoration.BOLD))
				.append(Component.text("◆", mDashedLineColor).decoration(TextDecoration.BOLD, false));
		}

		// should not happen!
		throw new IllegalArgumentException("applyHorizontalLine called without LineFlags!");
	}

	/**
	 * Replaces all horizontal line flags with filler lines adapting to the width of the tooltip box.
	 * @param boxWidth the pixel width of the tooltip box
	 * @return a component with horizontal dashed lines filling the box width
	 */
	private Component applyCenterAlign(int boxWidth, Component component) {
		return DescriptionUtils.centeredComponent(boxWidth, component);
	}
}
