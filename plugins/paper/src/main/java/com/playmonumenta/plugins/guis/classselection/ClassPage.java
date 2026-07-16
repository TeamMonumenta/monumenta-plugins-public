package com.playmonumenta.plugins.guis.classselection;

import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.PlayerClass;
import com.playmonumenta.plugins.classes.PlayerSpec;
import com.playmonumenta.plugins.guis.AbilityTriggersGui;
import com.playmonumenta.plugins.integrations.MonumentaNetworkRelayIntegration;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.GUIUtils;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.inventory.ItemStack;

import static com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder.LineFlag.DOTTED_LINE;
import static com.playmonumenta.plugins.utils.DescriptionUtils.ACTION_COMPLETED;
import static com.playmonumenta.plugins.utils.DescriptionUtils.ACTION_SELECT;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WHITE;

public class ClassPage extends Page {
	public ClassPage(ClassSelectionGui gui) {
		super(gui);
	}

	@Override
	protected void setup() {
		// Set gui identifier
		setGuiIdentifier("gui_class_1");

		// Get the current class, if they have one.
		final var playerClass = PlayerClass.getPlayerClass(mGui.mPlayerToView);

		int classIndex = 0;
		// If classless, show all as the items. otherwise, barrier the choices but keep names
		for (PlayerClass oneClass : PlayerClass.CLASS_DISPLAY_ORDER) {
			setClassIcon(
				2 + Math.floorDiv(classIndex, 4),
				1 + Math.floorMod(classIndex, 4) * 2,
				oneClass,
				playerClass != PlayerClass.NONE && playerClass != oneClass,
				playerClass == oneClass
			);

			classIndex++;
		}

		List<Component> mainMenuDescription = new FormattedDescriptionBuilder<>()
			.addDashedLine()
			.addLine("Choose a class and assign your")
			.addLine("*Skill Points* here.").styles(ClassSelectionGui.SKILL_POINT_COLOR)
			.addLine()
			.addLine("You can reset your class and")
			.addLine("reassign your points at any time,")
			.addLine("at no cost.")
			.addDashedLine()
			.getLines();
		Component mainMenuName = DescriptionUtils.centeredComponent(mainMenuDescription, Component.text("Main Menu", WHITE.decorate(TextDecoration.BOLD)));
		ItemStack mainMenuItem = GUIUtils.createBasicItem(Material.SCUTE, 1, mainMenuName, mainMenuDescription, true);

		GUIUtils.setGuiNbtTag(mainMenuItem, "texture", "class_select_main_menu", mGui.mGuiTextures);
		setHeaderIcon(mainMenuItem);

		// If read-only, stop here, you can't reset class/spec or change triggers
		if (mGui.mReadOnly) {
			return;
		}

		if (mGui.hasClass()) {
			List<Component> resetDescription = new FormattedDescriptionBuilder<>().dashedLineType(DOTTED_LINE)
				.addDashedLine()
				.addLine("Reset your class and all assigned")
				.addLine("points, allowing you to pick a")
				.addLine("different class.")
				.addDashedLine()
				.addAction("Click to reset your class.", ACTION_SELECT)
				.getLines();
			Component resetName = DescriptionUtils.centeredComponent(resetDescription, Component.text("Reset Class", WHITE.decorate(TextDecoration.BOLD)));
			ItemStack resetItem = GUIUtils.createBasicItem(Material.CYAN_BED, 1, resetName, resetDescription, true);
			GUIUtils.setGuiNbtTag(
				resetItem,
				"texture",
				"class_select_reset_class",
				mGui.mGuiTextures
			);
			if (playerClass != PlayerClass.NONE) {
				GUIUtils.setGuiNbtTag(resetItem, "Class", playerClass.className(), mGui.mGuiTextures);
			}
			mGui.setItem(5, 2, resetItem)
				.onClick(event -> {
					if (event.isShiftClick()) {
						return;
					}
					AbilityUtils.resetClass(mGui.mPlayer);
					mGui.updateYellowTessCooldown();
					mGui.update();
				});

			// Possibly create reset spec item
			final var spec = PlayerSpec.getPlayerSpec(mGui.mPlayer);
			if (mGui.hasSpec()) {
				List<Component> specResetDescription = new FormattedDescriptionBuilder<>().dashedLineType(DOTTED_LINE)
					.addDashedLine()
					.addLine("Reset your class specialization, allowing")
					.addLine("you to pick a different one.")
					.addDashedLine()
					.addAction("Click to reset your specialization.", ACTION_SELECT)
					.getLines();
				Component specResetName = DescriptionUtils.centeredComponent(specResetDescription, Component.text("Reset Specialization", WHITE.decorate(TextDecoration.BOLD)));
				ItemStack specResetItem = GUIUtils.createBasicItem(Material.RED_BANNER, 1, specResetName, specResetDescription, true);
				GUIUtils.setGuiNbtTag(specResetItem, "texture", "cross_gui_reset_spec", mGui.mGuiTextures);
				if (playerClass != PlayerClass.NONE) {
					GUIUtils.setGuiNbtTag(
						specResetItem,
						"Spec",
						spec.specName(),
						mGui.mGuiTextures
					);
				}
				mGui.setItem(5, 4, specResetItem)
					.onClick(event -> {
						if (event.isShiftClick()) {
							return;
						}
						AbilityUtils.resetSpec(mGui.mPlayer);
						mGui.updateYellowTessCooldown();
						mGui.update();
					});
			}

			List<Component> triggersDescription = new FormattedDescriptionBuilder<>().dashedLineType(DOTTED_LINE)
				.addDashedLine()
				.addLine("View and change which keybinds")
				.addLine("are used to cast abilities.")
				.addDashedLine()
				.addAction("Click to view ability triggers.", ACTION_SELECT)
				.getLines();
			Component triggersName = DescriptionUtils.centeredComponent(triggersDescription, Component.text("Change Ability Triggers", WHITE.decorate(TextDecoration.BOLD)));
			ItemStack triggersItem = GUIUtils.createBasicItem(Material.JIGSAW, 1, triggersName, triggersDescription, true);
			GUIUtils.setGuiNbtTag(triggersItem, "texture", "class_select_trigger", mGui.mGuiTextures);
			mGui.setItem(5, 6, triggersItem)
				.onClick(event -> {
					if (event.isShiftClick()) {
						return;
					}

					mGui.mPlayer.playSound(mGui.mPlayer, Sound.BLOCK_TRIAL_SPAWNER_EJECT_ITEM, SoundCategory.PLAYERS, 1f, 1f);
					mGui.mPlayer.playSound(mGui.mPlayer, Sound.BLOCK_BAMBOO_WOOD_BUTTON_CLICK_ON, SoundCategory.PLAYERS, 1f, 1f);

					new AbilityTriggersGui(mGui.mPlayer, true).open();
				});
		}
	}

	private void setClassIcon(
		int row,
		int column,
		PlayerClass classToItemize,
		boolean otherChosen,
		boolean chosen
	) {
		if (mGui.isClassLocked(classToItemize)) {
			mGui.setItem(
				row,
				column,
				GUIUtils.createBasicItem(
					Material.BARRIER,
					classToItemize.className(),
					classToItemize.color(),
					true,
					"You don't have the requirements to choose this class.",
					NamedTextColor.RED
				)
			);
			return;
		}

		List<Component> description = classToItemize.getDescription(mGui.mPlayerToView);

		String text;
		Style style;
		if (chosen) {
			text = "Click to view your skills!";
			style = ACTION_COMPLETED;
		} else if (otherChosen || mGui.mReadOnly) {
			text = "Click to view %s's skills!".formatted(classToItemize.className());
			style = ACTION_SELECT;
		} else {
			text = "Click to choose %s!".formatted(classToItemize.className());
			style = ACTION_SELECT;
		}

		description.add(DescriptionUtils.centeredComponent(description, Component.text(text, style)));

		Component name = DescriptionUtils.centeredComponent(description, Component.text(classToItemize.className(), classToItemize.color(), TextDecoration.BOLD));

		ItemStack classItem = GUIUtils.createBasicItem(
			otherChosen ? Material.BARRIER : classToItemize.displayItem(), 1,
			name, description, true);

		mGui.setItem(
				row,
				column,
				classItem
			)
			.onClick(event -> {
				if (event.isShiftClick()) {
					return;
				}
				if (mGui.isClassLocked(classToItemize)) {
					mGui.update();
					return;
				}
				if (!mGui.hasClass() && !mGui.mReadOnly) {
					classToItemize.setClassForPlayer(mGui.mPlayer);
					mGui.updatePlayerAbilities();
					MonumentaNetworkRelayIntegration.refreshPlayer(mGui.mPlayer);

					mGui.mPlayer.playSound(mGui.mPlayer, Sound.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, SoundCategory.PLAYERS, 0.5f, 1.5f);
					mGui.mPlayer.playSound(mGui.mPlayer, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 1f, 0.5f);
				} else {
					mGui.mPlayer.playSound(mGui.mPlayer, Sound.BLOCK_BAMBOO_WOOD_BUTTON_CLICK_ON, SoundCategory.PLAYERS, 1f, 1f);
				}
				mGui.mPage = new SkillPage(mGui, classToItemize);
				mGui.update();
			});
	}
}
