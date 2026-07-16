package com.playmonumenta.plugins.utils;

import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.abilities.Ability;
import com.playmonumenta.plugins.abilities.Description;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.effects.Bleed;
import com.playmonumenta.plugins.effects.Frozen;
import com.playmonumenta.plugins.effects.Paralyze;
import java.util.List;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.LineFlag.CENTER_ALIGN;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.LineFlag.SMALL_CAPS;
import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.StatValue.stat;

public class DescriptionUtils {
	/**
	 * Commonly used styles amongst all descriptions. Consistent color palette is important!
	 */
	public static final Style WHITE = Style.style(TextColor.color(0xF2F0EF));
	public static final Style LIGHT_GREY = Style.style(TextColor.color(0xC9C9C9));
	public static final Style GREY = Style.style(TextColor.color(0x999999));
	public static final Style DARK_GREY = Style.style(TextColor.color(0x424242));
	public static final Style BLACK = Style.style(TextColor.color(0x303030));
	public static final Style RED = Style.style(TextColor.color(0xFF5050));
	public static final Style GOLD = Style.style(TextColor.color(0xFFAA00));
	public static final Style GREEN = Style.style(TextColor.color(0x40FF40));

	public static final Style UNDERLINED = Style.style(TextDecoration.UNDERLINED);
	public static final Style DISABLED = DARK_GREY.decorate(TextDecoration.STRIKETHROUGH);
	public static final Style OBFUSCATED = DARK_GREY.decorate(TextDecoration.OBFUSCATED);

	public static final Style TRIGGER_LABEL = Style.style(TextColor.color(0xEDA73D));
	public static final Style TRIGGER_TEXT = Style.style(TextColor.color(0xFFDC73));
	public static final Style REQUIREMENT_LABEL = Style.style(TextColor.color(0x39B445));
	public static final Style REQUIREMENT_TEXT = Style.style(TextColor.color(0x7BD182));

	public static final Style ACTION_DENIED = Style.style(TextColor.color(0xB22222));
	public static final Style ACTION_SELECT = Style.style(TextColor.color(0xFFFF55));
	public static final Style ACTION_COMPLETED = Style.style(TextColor.color(0x8FFF40));

	public static final Style REGION_VALLEY = Style.style(TextColor.color(0xFFE299));
	public static final Style REGION_ISLES = Style.style(TextColor.color(0x99F6FF));
	public static final Style REGION_RING = Style.style(TextColor.color(0xFF99CC));

	public static final Style ALCHEMIST_ARROW = Style.style(TextColor.color(0x5D8514));
	public static final Style ALCHEMIST_LORE = Style.style(TextColor.color(0xBDDE7A), TextDecoration.ITALIC);
	public static final Style CLERIC_ARROW = Style.style(TextColor.color(0xA27B0F));
	public static final Style CLERIC_LORE = Style.style(TextColor.color(0xE6C58A), TextDecoration.ITALIC);
	public static final Style MAGE_ARROW = Style.style(TextColor.color(0x571A79));
	public static final Style MAGE_LORE = Style.style(TextColor.color(0xB790DE), TextDecoration.ITALIC);
	public static final Style ROGUE_ARROW = Style.style(TextColor.color(0x2C2642));
	public static final Style ROGUE_LORE = Style.style(TextColor.color(0xACA4B3), TextDecoration.ITALIC);
	public static final Style SCOUT_ARROW = Style.style(TextColor.color(0x246082));
	public static final Style SCOUT_LORE = Style.style(TextColor.color(0xA3D6F3), TextDecoration.ITALIC);
	public static final Style SHAMAN_ARROW = Style.style(TextColor.color(0x0A410E));
	public static final Style SHAMAN_LORE = Style.style(TextColor.color(0x8BD98B), TextDecoration.ITALIC);
	public static final Style WARLOCK_ARROW = Style.style(TextColor.color(0x7B1D4F));
	public static final Style WARLOCK_LORE = Style.style(TextColor.color(0xE6A1C3), TextDecoration.ITALIC);
	public static final Style WARRIOR_ARROW = Style.style(TextColor.color(0x76100B));
	public static final Style WARRIOR_LORE = Style.style(TextColor.color(0xE08787), TextDecoration.ITALIC);

	public static final Style ALCHEMIST_BRUTAL = Style.style(TextColor.color(0xC697E6));
	public static final Style ALCHEMIST_GRUESOME = Style.style(TextColor.color(0x94E622));
	public static final Style CLERIC_HERETIC = Style.style(TextColor.color(0xAD2E00));
	public static final Style MAGE_ARCANE = Style.style(TextColor.color(0xB548E8));
	public static final Style MAGE_FIRE = Style.style(TextColor.color(0xE26928));
	public static final Style MAGE_ICE = Style.style(TextColor.color(0x7CEBFF));
	public static final Style MAGE_THUNDER = Style.style(TextColor.color(0xF0D330));
	public static final Style ROGUE_STEALTH = Style.style(TextColor.color(0x68388C));
	public static final Style SHAMAN_TOTEM = Style.style(TextColor.color(0xC6927));

	public static final String INDENT = " ".repeat(4);

	// Blocks of text for different traits to be used to build extra descriptions
	public static final FormattedDescriptionBuilder<Ability> NO_EXTRA_DESCRIPTION = new FormattedDescriptionBuilder<>()
		.addDashedLine()
		.addLine("*No extra information to display.*").styles(DARK_GREY.decorate(TextDecoration.ITALIC)).flags(CENTER_ALIGN)
		.addDashedLine();
	public static final Description<Ability> REGION_SCALED_DESC = new FormattedDescriptionBuilder<>()
		.addIf((a, p) -> p == null || PlayerUtils.hasUnlockedIsles(p) || PlayerUtils.hasUnlockedRing(p), desc -> desc
			.addLine("*Region Scaled*").styles(REGION_VALLEY).flags(SMALL_CAPS)
			.addLine("Damage values will change depending")
			.addLine("on the region you're currently in."));
	public static final Description<Ability> APPLIES_ASPECTS_DESC = new FormattedDescriptionBuilder<>()
		.addLine("*Applies Aspects*").styles(Style.style(TextColor.color(0xE6CAD8))).flags(SMALL_CAPS)
		.addLine("Damage dealt applies certain enchants.")
		.addLine("*(Fire, Ice, Thunder, and Wind Aspect,*").styles(DARK_GREY)
		.addLine("*Decay, Bleeding, and Impact)*").styles(DARK_GREY);
	public static final Description<Ability> EXTRA_TRIGGERS_DESC = new FormattedDescriptionBuilder<>()
		.addLine("*Extra Triggers*").styles(Style.style(TextColor.color(0xBEE6BE))).flags(SMALL_CAPS)
		.addLine("Additional triggers can be customized")
		.addLine("in the ability trigger menu.");
	public static final Description<Ability> STAGGER_DESC = new FormattedDescriptionBuilder<>()
		.addLine("*Stagger*").styles(Style.style(TextColor.color(0xDE9687))).flags(SMALL_CAPS)
		.addLine("Staggered mobs cannot attack and")
		.addLine("their spells will be delayed.");
	public static final Description<Ability> BLIND_DESC = new FormattedDescriptionBuilder<>()
		.addLine("*Blind*").styles(Style.style(TextColor.color(0xDED89B))).flags(SMALL_CAPS)
		.addLine("Blinded mobs cannot attack, but")
		.addLine("can still cast spells.");
	public static final Description<Ability> FROZEN_DESC = new FormattedDescriptionBuilder<>()
		.addLine("*Frozen*").styles(Frozen.FROZEN_COLOR).flags(SMALL_CAPS)
		.addLine("Frozen mobs cannot attack or cast")
		.addLine("spells, and cannot be moved.");
	public static final Description<Ability> PARALYZE_DESC = new FormattedDescriptionBuilder<>()
		.addLine("*Paralyze*").styles(Style.style(TextColor.color(0xDED89B))).flags(SMALL_CAPS)
		.addLine("Every *1s*, paralyzed mobs have a").styles(WHITE)
		.addLine("%p chance to be rooted for *1s*.").statValues(stat(Paralyze.CHANCE)).styles(WHITE);
	public static final Description<Ability> BLEED_DESC = new FormattedDescriptionBuilder<>()
		.addLine("*Bleed*").styles(Style.style(TextColor.color(0xCC5C6F))).flags(SMALL_CAPS)
		.addLine("Inflicts %p *Weakness* per stack.").styles(WHITE).statValues(stat(Bleed.STACK_WEAKEN))
		.addLine("At %d stacks, deals %p max HP damage").statValues(stat(Bleed.HEMORRHAGE_STACKS), stat(Bleed.HEMORRHAGE_DAMAGE_PERCENT))
		.addLine("and %p *Weakness* for %t.").styles(WHITE).statValues(stat(Bleed.HEMORRHAGE_WEAKEN), stat(Bleed.HEMORRHAGE_DURATION))
		.addLine("(Reduced effectiveness on bosses)");

	/**
	 * Gets the longest width of a line in this component, in Minecraft font pixels.
	 * Not related to string length; this represents how wide the text will appear on your screen.
	 * Does not account for extra width caused by bolded characters.
	 * @param components the components to find the longest width of
	 * @return the width of the longest line in this component
	 */
	public static int getLongestWidth(List<Component> components) {
		return components.stream().mapToInt(DescriptionUtils::getPixelWidth).max().orElse(0);
	}

	public static int getPixelWidth(Component component) {
		int width = 0;
		for (Component subComponent : MessagingUtils.recursiveComponents(component)) {
			boolean bold = subComponent.hasDecoration(TextDecoration.BOLD);

			if (subComponent instanceof TextComponent text) {
				if (subComponent.font() != null && Key.key("minecraft:include/default").equals(subComponent.font())) {
					width += text.content().length();
				} else {
					width += getPixelWidth(text.content(), bold);
				}
			}
		}
		return width;
	}

	/**
	 * Calculates the horizontal length a string will take up in Minecraft font pixels.
	 * Not related to string length; this represents how wide the text will appear on your screen.
	 * @param string the string to calculate the pixel width of
	 * @return the horizontal visual width of the string
	 */
	public static int getPixelWidth(String string) {
		return getPixelWidth(string, false);
	}

	/**
	 * Calculates the horizontal length a string will take up in Minecraft font pixels.
	 * Not related to string length; this represents how wide the text will appear on your screen.
	 * @param string the string to calculate the pixel width of
	 * @param bold whether the string is bolded or not (makes characters wider)
	 * @return the horizontal visual width of the string
	 */
	public static int getPixelWidth(String string, boolean bold) {
		// For the sake of determining line width, we need to replace keybinds ("key.swapOffhand") because they'll
		// make things inaccurate. We can't get the client's keybinds, so just use the default
		string = string.replaceAll(Constants.Keybind.ATTACK.asKeybind(), "Left Button")
			.replaceAll(Constants.Keybind.USE.asKeybind(), "Right Button")
			.replaceAll(Constants.Keybind.SWAP_OFFHAND.asKeybind(), "F")
			.replaceAll(Constants.Keybind.DROP.asKeybind(), "Q");

		int pixelWidth = 0;
		for (int i = 0; i < string.length(); i++) {
			char character = string.charAt(i);
			pixelWidth += switch (character) {
				case '\n' -> 0;
				case '.', ',', ':', '\'', 'i', '!', '·' -> 2;
				case 'l', '•' -> 3;
				case ' ', '(', ')', '[', ']', 't', 'I', 'ɪ' -> 4;
				case 'f', 'k' -> 5;
				case '▶', '–' -> 7;
				case '→' -> 8;
				default -> 6;
			};

			if (bold) {
				pixelWidth++;
			}
		}
		return pixelWidth;
	}

	/** Surrounds a component with spaces so that it is center aligned within a larger container.
	 * NOTE: If the component has a mixture of bolded and unbolded text, the alignment won't be accurate. Use the other
	 * @see DescriptionUtils#centeredComponent(int, Component, int)
	 * @param container the tooltip to center align the component within
	 * @param component the component to center align
	 * @return A component that appears center aligned in the tooltip.
	 */
	public static Component centeredComponent(List<Component> container, Component component) {
		return centeredComponent(getLongestWidth(container), component);
	}

	/** Surrounds a component with spaces so that it is center aligned within a larger container.
	 * NOTE: If the component has a mixture of bolded and unbolded text, the alignment won't be accurate. Use the other
	 * @see DescriptionUtils#centeredComponent(int, Component, int)
	 * @param outerWidth the width of the tooltip
	 * @param component the component to center align
	 * @return A component that appears center aligned in the tooltip.
	 */
	public static Component centeredComponent(int outerWidth, Component component) {
		return centeredComponent(outerWidth, component, getPixelWidth(component));
	}

	/** Surrounds a component with spaces so that it is center aligned within a larger container.
	 * Use this method if the component has a mixture of bolded and unbolded text, and calculate the pixel width
	 * of the component beforehand before passing it in.
	 * @see DescriptionUtils#centeredComponent(int, Component, int)
	 * @param outerWidth the width of the tooltip
	 * @param component the component to center align
	 * @return A component that appears center aligned in the tooltip.
	 */
	public static Component centeredComponent(int outerWidth, Component component, int innerWidth) {
		int pixelsToFill = (outerWidth - innerWidth) / 2;
		Component spaces = Component.text(" ".repeat(pixelsToFill)).font(Key.key("minecraft:include/default")).decoration(TextDecoration.BOLD, false);
		return spaces.append(Component.empty().font(Key.key("minecraft:default")).append(component)).append(spaces);
	}

	/** Creates a component used to indicate interactable actions the player can do by clicking on the item in a GUI.
	 * @param text the text to display
	 * @param style the style to use on the text
	 */
	public static Component actionLine(String text, Style style) {
		return Component.text("|| ", BLACK).append(Component.text(text, style));
	}

	public static Component actionLine(Component component) {
		return Component.text("|| ", BLACK).append(component);
	}
}
