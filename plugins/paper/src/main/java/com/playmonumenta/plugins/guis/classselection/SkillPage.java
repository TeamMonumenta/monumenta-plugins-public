package com.playmonumenta.plugins.guis.classselection;

import com.playmonumenta.plugins.abilities.AbilityInfo;
import com.playmonumenta.plugins.abilities.FormattedDescriptionBuilder;
import com.playmonumenta.plugins.classes.PlayerClass;
import com.playmonumenta.plugins.classes.PlayerSpec;
import com.playmonumenta.plugins.integrations.MonumentaNetworkRelayIntegration;
import com.playmonumenta.plugins.utils.AbilityUtils;
import com.playmonumenta.plugins.utils.DescriptionUtils;
import com.playmonumenta.plugins.utils.GUIUtils;
import com.playmonumenta.plugins.utils.PlayerUtils;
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
import static com.playmonumenta.plugins.utils.DescriptionUtils.LIGHT_GREY;
import static com.playmonumenta.plugins.utils.DescriptionUtils.WHITE;

public class SkillPage extends Page {
	protected final PlayerClass mClass;

	public SkillPage(ClassSelectionGui gui, PlayerClass displayedClass) {
		super(gui);
		mClass = displayedClass;
	}

	@Override
	protected void setup() {
		boolean hasRingAccess = PlayerUtils.hasUnlockedRing(mGui.mPlayerToView);

		// Make abilities
		int skillIndex = 0;
		for (AbilityInfo<?> ability : mClass.abilities()) {
			int row = Math.floorDiv(skillIndex, 2) + 1;
			int column;
			if (Math.floorMod(skillIndex, 2) == 0) {
				column = hasRingAccess ? 0 : 1;
			} else {
				column = 5;
			}

			mGui.setAbilityIcon(row, column, mClass, null, ability);
			mGui.setLevelIcon(row, column + 1, mClass, null, ability, 1);
			mGui.setLevelIcon(row, column + 2, mClass, null, ability, 2);
			if (hasRingAccess) {
				mGui.setEnhanceIcon(row, column + 3, mClass, ability);
			}

			if (ability.hasAltDescription(mGui.mPlayerToView) && mGui.mViewAltDescriptions) {
				mGui.addAltDescriptionAlert(skillIndex, true);
			}

			skillIndex++;
		}

		// Specs
		if (mGui.hasEffectiveSpecsUnlocked()) {
			addSpecItem(2, mClass.specOne());
			addSpecItem(6, mClass.specTwo());
		}

		// Summary
		List<Component> description = mClass.getDescription(mGui.mPlayerToView);

		Component name = DescriptionUtils.centeredComponent(description, Component.text(mClass.className(), mClass.color(), TextDecoration.BOLD));

		setHeaderIcon(GUIUtils.createBasicItem(mClass.displayItem(), 1, name, description, true));

		// Back button
		if (!mGui.mReadOnly) {
			List<Component> backDescription = new FormattedDescriptionBuilder<>().dashedLineType(DOTTED_LINE)
				.addDashedLine()
				.addAction("Click to go back.", ACTION_SELECT)
				.getLines();
			Component backName = DescriptionUtils.centeredComponent(backDescription, Component.text("Return", LIGHT_GREY.decorate(TextDecoration.BOLD)));
			ItemStack backButton = GUIUtils.createBasicItem(Material.ARROW, 1, backName, backDescription, true);
			GUIUtils.setGuiNbtTag(backButton, "texture", "skill_select_back", mGui.mGuiTextures);
			setBackIcon(backButton).onClick(event -> {
				if (event.isShiftClick()) {
					return;
				}
				mGui.mPage = new ClassPage(mGui);
				mGui.update();

				mGui.mPlayer.playSound(mGui.mPlayer, Sound.BLOCK_BAMBOO_WOOD_BUTTON_CLICK_ON, SoundCategory.PLAYERS, 1f, 1f);
			});
		}

		// Set gui identifier
		setGuiIdentifier(hasRingAccess ? "gui_class_2_2" : "gui_class_2_1");

		// Possibly create reset spec item
		if (mGui.mReadOnly) {
			return;
		}
		boolean isSpecOne = mGui.isClass(mClass, mClass.specOne());
		boolean isSpecTwo = mGui.isClass(mClass, mClass.specTwo());
		if (isSpecOne || isSpecTwo) {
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
			GUIUtils.setGuiNbtTag(
				specResetItem,
				"Spec",
				(isSpecOne ? mClass.specOne() : mClass.specTwo()).specName(),
				mGui.mGuiTextures
			);
			mGui.setItem(BOTTOM, 4, specResetItem)
				.onClick(event -> {
					if (event.isShiftClick()) {
						return;
					}
					AbilityUtils.resetSpec(mGui.mPlayer);
					mGui.updateYellowTessCooldown();
					mGui.update();
				});
		}
	}

	protected void addSpecItem(
		int column,
		PlayerSpec spec
	) {
		if (!mGui.hasEffectiveSpecsUnlocked() && !mGui.hasSpecUnlocked(spec)) {
			// Not unlocked
			ItemStack specItem = GUIUtils.createBasicItem(
				Material.BARRIER,
				"Unknown",
				mClass.color(),
				false,
				"You haven't unlocked this specialization yet.",
				NamedTextColor.WHITE
			);
			mGui.setItem(BOTTOM, column, specItem);
			return;
		}

		boolean isClass = mGui.isClass(mClass, null);
		boolean hasSpec = mGui.hasSpec();
		boolean isSpec = mGui.isClass(mClass, spec);
		boolean otherSpec = hasSpec && !isSpec;

		List<Component> description = spec.getDescription(mGui.mPlayerToView);

		// Unlocked and possibly using this spec
		String text;
		Style style;
		if (isSpec) {
			text = "Click to view your skills!";
			style = ACTION_COMPLETED;
		} else if (isClass && !hasSpec && !mGui.mReadOnly) {
			text = "Click to choose %s!".formatted(spec.specName());
			style = ACTION_SELECT;
		} else {
			text = "Click to view %s's skills!".formatted(spec.specName());
			style = ACTION_SELECT;
		}
		description.add(DescriptionUtils.centeredComponent(description, Component.text(text, style)));

		Component name = DescriptionUtils.centeredComponent(description, Component.text(spec.specName(), mClass.color(), TextDecoration.BOLD));

		ItemStack specItem = GUIUtils.createBasicItem(
			otherSpec ? Material.BARRIER : spec.displayItem(), 1,
			name, description, true
		);

		mGui.setItem(BOTTOM, column, specItem)
			.onClick(event -> {
				if (event.isShiftClick()) {
					return;
				}
				if (mGui.isClassLocked(mClass)) {
					mGui.update();
					return;
				}
				if (mGui.isClass(mClass, null) && !mGui.hasSpec() && !mGui.mReadOnly) {
					spec.setSpecForPlayer(mGui.mPlayer);
					mGui.updatePlayerAbilities();
					MonumentaNetworkRelayIntegration.refreshPlayer(mGui.mPlayer);

					mGui.mPlayer.playSound(mGui.mPlayer, Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.PLAYERS, 0.7f, 1.4f);
					mGui.mPlayer.playSound(mGui.mPlayer, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 1f, 1f);
				} else {
					mGui.mPlayer.playSound(mGui.mPlayer, Sound.BLOCK_BAMBOO_WOOD_BUTTON_CLICK_ON, SoundCategory.PLAYERS, 1f, 1f);
				}
				mGui.mPage = new SpecPage(mGui, mClass, spec);
				mGui.update();
			});
	}

}
