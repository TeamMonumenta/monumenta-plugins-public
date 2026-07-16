package com.playmonumenta.plugins.cosmetics.skills;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.playmonumenta.plugins.cosmetics.Cosmetic;
import com.playmonumenta.plugins.cosmetics.CosmeticsManager;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.AceArtilleryCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.AmalgamatedNightmaresCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.ArcaneAmalgamCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.ArcaneArtilleryCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.ArcaneBezoarCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.ArcaneElixirCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.ArcanePotionsCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.ArcaneTinctureCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.ArcaneVolatileReactionCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.GruesomeEchoesCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.LiferootTonicCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.SunriseBrewCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.apothecary.ArcanePanaceaCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.apothecary.ArcaneRemedyCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.apothecary.ArcaneTransmutationCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.apothecary.PrestigiousRemedyCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.apothecary.RitualRingCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.harbinger.ArcaneEnhancementsCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.harbinger.ArcaneScorchedEarthCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.harbinger.ArcaneTabooCS;
import com.playmonumenta.plugins.cosmetics.skills.alchemist.harbinger.PrestigiousEsotericCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.AnathemaCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.AwakeningCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.BloodbathCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.BloodyRetaliationCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.ContortingBoltCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.DarkPunishmentCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.EnbyRainCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.ForceFieldCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.PsychicConnectionCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.PurgingPyreCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.RebirthCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.SoulStrainCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.TouchOfEntropyCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.UsurpersGazeCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.VitalityExtractionCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.paladin.HypnoticChantCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.paladin.ImpalingDistortionCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.paladin.PrestigiousInfusionCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.paladin.RipplingBeamCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.seraph.PrestigiousBeamCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.seraph.SpectralSerpentCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.seraph.TelekinesisCS;
import com.playmonumenta.plugins.cosmetics.skills.cleric.seraph.VigilantMothdragonCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.AroShockCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.DarkSparkCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.DivergentCausalityCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.GraspOfWinterCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.IngressCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.RenascenceCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.SanguineAegisCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.SeverCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.SmolderingSpinesCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.TransfiguredSpikeCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.TwistedLanceCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.VolcanicBurstCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.VoodooBurstCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.arcanist.BirthOfANewWorldCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.arcanist.CacophonyCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.arcanist.PrestigiousMoonbladeCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.arcanist.ScissionCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.elementalist.FracturedSoulCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.elementalist.IncarnationOfTheFalseSunCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.elementalist.PrestigiousStarfallCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.elementalist.RealityRipCS;
import com.playmonumenta.plugins.cosmetics.skills.mage.elementalist.SaltTheEarthCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.AstralWeaverCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.DecapitationCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.GalacticCloakCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.LightspeedCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.SolarChainsCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.StarShurikenCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.StarburstCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.StarstruckCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.SupernovaShieldCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.TranscCombosCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.TransgenderCombosCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.VorpalVinelashCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.WindStepCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.assassin.AstralObfuscationCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.assassin.GalacticRainCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.assassin.PrestigiousBlitzCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.assassin.SolarEruptionCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.swordsage.CosmicCleaveCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.swordsage.PrestigiousRondeCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.swordsage.StarfireSpinCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.swordsage.StellarDanceCS;
import com.playmonumenta.plugins.cosmetics.skills.rogue.swordsage.TwistedRitualCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.BiotechnologicalMalwareInstallerCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.ChargeEngineCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.EverseeingEyeCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.FirewallCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.FissionGrenadeCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.GravitationalDestabilizer3000CS;
import com.playmonumenta.plugins.cosmetics.skills.scout.HeatseekerMarkVICS;
import com.playmonumenta.plugins.cosmetics.skills.scout.MandibleOfTheBeastCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.MountedArtilleryCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.RocketRainCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.TwistedCompanionCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.hunter.AetherCannonCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.hunter.FireworkStrikeCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.hunter.HunterExoskeletonCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.hunter.HyperchargedRailgunCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.hunter.PanBombCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.hunter.PrestigiousLockdownCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.hunter.SemiAutomaticMissileLauncherCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.ranger.ButterflyEffectCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.ranger.CopperGeargrinderCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.ranger.PrestigiousManeuverCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.ranger.RangerExoskeletonCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.ranger.TheDisintegratinatorCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.ranger.TurboJetpackCS;
import com.playmonumenta.plugins.cosmetics.skills.scout.ranger.VerdantRazorCS;
import com.playmonumenta.plugins.cosmetics.skills.shaman.AbyssalEffigyCS;
import com.playmonumenta.plugins.cosmetics.skills.shaman.ChromaCascadeCS;
import com.playmonumenta.plugins.cosmetics.skills.shaman.GayTotemCS;
import com.playmonumenta.plugins.cosmetics.skills.shaman.HauntedScarecrowCS;
import com.playmonumenta.plugins.cosmetics.skills.shaman.ProfaneChainsCS;
import com.playmonumenta.plugins.cosmetics.skills.shaman.SummoningRiteCS;
import com.playmonumenta.plugins.cosmetics.skills.shaman.hexbreaker.PrestigiousDevastationCS;
import com.playmonumenta.plugins.cosmetics.skills.shaman.soothsayer.PrestigiousTotemCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.AvalanchexCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.BountifulHarvestCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.BurstingRootsCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.DruidicHexCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.FloralFlurryCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.InfernalFlamesCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.LesbianClawsCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.NaturesGiftCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.NecromantiaCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.ProwlersRoarCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.ScorchingSigilCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.UntamedResilienceCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.VampiricDrainCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.reaper.BadMojoCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.reaper.DemonHeartCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.reaper.PrestigiousBondsCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.reaper.StrawEffigyCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.reaper.StringofThornsCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.tenebrist.FaespiritsCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.tenebrist.MudandMireCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.tenebrist.PrestigiousShadesCS;
import com.playmonumenta.plugins.cosmetics.skills.warlock.tenebrist.VerdantApparitionCS;
import com.playmonumenta.plugins.cosmetics.skills.warrior.BrambleShellCS;
import com.playmonumenta.plugins.cosmetics.skills.warrior.ColossalBruteCS;
import com.playmonumenta.plugins.cosmetics.skills.warrior.OldShieldWallCS;
import com.playmonumenta.plugins.cosmetics.skills.warrior.berserker.GloryExecutionCS;
import com.playmonumenta.plugins.cosmetics.skills.warrior.berserker.PrestigiousSlamCS;
import com.playmonumenta.plugins.cosmetics.skills.warrior.berserker.SoulBurstCS;
import com.playmonumenta.plugins.cosmetics.skills.warrior.guardian.BiLineCS;
import com.playmonumenta.plugins.cosmetics.skills.warrior.guardian.EssenceBurstCS;
import com.playmonumenta.plugins.cosmetics.skills.warrior.guardian.PrestigiousShieldCS;
import java.util.List;
import java.util.function.Supplier;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public class CosmeticSkills {

	private static final ImmutableList<Supplier<CosmeticSkill>> COSMETIC_SKILLS = ImmutableList.<Supplier<CosmeticSkill>>of(
		//Alchemist
		SunriseBrewCS::new,
		GruesomeEchoesCS::new,
		RitualRingCS::new,
		PrestigiousEsotericCS::new,
		PrestigiousRemedyCS::new,
		LiferootTonicCS::new,
		AceArtilleryCS::new,
		AmalgamatedNightmaresCS::new,

		//Arcane Alchemist
		ArcanePotionsCS::new,
		ArcanePanaceaCS::new,
		ArcaneTinctureCS::new,
		ArcaneScorchedEarthCS::new,
		ArcaneRemedyCS::new,
		ArcaneTransmutationCS::new,
		ArcaneBezoarCS::new,
		ArcaneAmalgamCS::new,
		ArcaneTabooCS::new,
		ArcaneArtilleryCS::new,
		ArcaneElixirCS::new,
		ArcaneEnhancementsCS::new,
		ArcaneVolatileReactionCS::new,

		//Cleric
		DarkPunishmentCS::new,
		TouchOfEntropyCS::new,
		BloodyRetaliationCS::new,
		PrestigiousInfusionCS::new,
		PrestigiousBeamCS::new,
		RebirthCS::new,
		EnbyRainCS::new,
		UsurpersGazeCS::new,

		//Awakened Cleric
		AwakeningCS::new,
		SoulStrainCS::new,
		VitalityExtractionCS::new,
		BloodbathCS::new,
		PurgingPyreCS::new,
		ContortingBoltCS::new,
		PsychicConnectionCS::new,
		ForceFieldCS::new,
		AnathemaCS::new,
		RipplingBeamCS::new,
		HypnoticChantCS::new,
		ImpalingDistortionCS::new,
		TelekinesisCS::new,
		SpectralSerpentCS::new,
		VigilantMothdragonCS::new,

		//Mage
		VolcanicBurstCS::new,
		TwistedLanceCS::new,
		SanguineAegisCS::new,
		PrestigiousMoonbladeCS::new,
		PrestigiousStarfallCS::new,
		VoodooBurstCS::new,
		AroShockCS::new,
		RealityRipCS::new,

		//Dissonant Conductor Mage
		SmolderingSpinesCS::new,
		DarkSparkCS::new,
		IngressCS::new,
		GraspOfWinterCS::new,
		RenascenceCS::new,
		TransfiguredSpikeCS::new,
		SeverCS::new,
		DivergentCausalityCS::new,
		ScissionCS::new,
		CacophonyCS::new,
		BirthOfANewWorldCS::new,
		IncarnationOfTheFalseSunCS::new,
		SaltTheEarthCS::new,
		FracturedSoulCS::new,

		//Rogue
		WindStepCS::new,
		TranscCombosCS::new,
		TransgenderCombosCS::new,
		DecapitationCS::new,
		PrestigiousRondeCS::new,
		PrestigiousBlitzCS::new,
		VorpalVinelashCS::new,
		TwistedRitualCS::new,

		//Astral Rogue
		StarfireSpinCS::new,
		StarstruckCS::new,
		StarburstCS::new,
		StarShurikenCS::new,
		GalacticCloakCS::new,
		SupernovaShieldCS::new,
		LightspeedCS::new,
		SolarChainsCS::new,
		AstralWeaverCS::new,
		StellarDanceCS::new,
		CosmicCleaveCS::new,
		GalacticRainCS::new,
		AstralObfuscationCS::new,
		SolarEruptionCS::new,

		//Scout
		FireworkStrikeCS::new,
		TwistedCompanionCS::new,
		EverseeingEyeCS::new,
		PrestigiousManeuverCS::new,
		ButterflyEffectCS::new,
		PrestigiousLockdownCS::new,
		PanBombCS::new,
		VerdantRazorCS::new,
		MandibleOfTheBeastCS::new,

		//Mechanized Scout
		RocketRainCS::new,
		HeatseekerMarkVICS::new,
		BiotechnologicalMalwareInstallerCS::new,
		GravitationalDestabilizer3000CS::new,
		MountedArtilleryCS::new,
		FissionGrenadeCS::new,
		ChargeEngineCS::new,
		FirewallCS::new,
		HunterExoskeletonCS::new,
		AetherCannonCS::new,
		SemiAutomaticMissileLauncherCS::new,
		HyperchargedRailgunCS::new,
		RangerExoskeletonCS::new,
		TheDisintegratinatorCS::new,
		CopperGeargrinderCS::new,
		TurboJetpackCS::new,

		//Shaman
		ChromaCascadeCS::new,
		HauntedScarecrowCS::new,
		SummoningRiteCS::new,
		PrestigiousTotemCS::new,
		PrestigiousDevastationCS::new,
		AbyssalEffigyCS::new,
		GayTotemCS::new,
		ProfaneChainsCS::new,

		//Warlock
		AvalanchexCS::new,
		InfernalFlamesCS::new,
		VampiricDrainCS::new,
		PrestigiousBondsCS::new,
		PrestigiousShadesCS::new,
		NecromantiaCS::new,
		LesbianClawsCS::new,
		DemonHeartCS::new,

		//Jungleborn Warlock
		DruidicHexCS::new,
		ScorchingSigilCS::new,
		BurstingRootsCS::new,
		ProwlersRoarCS::new,
		BountifulHarvestCS::new,
		FloralFlurryCS::new,
		UntamedResilienceCS::new,
		NaturesGiftCS::new,
		BadMojoCS::new,
		StrawEffigyCS::new,
		StringofThornsCS::new,
		VerdantApparitionCS::new,
		FaespiritsCS::new,
		MudandMireCS::new,

		//Warrior
		BrambleShellCS::new,
		ColossalBruteCS::new,
		GloryExecutionCS::new,
		PrestigiousSlamCS::new,
		PrestigiousShieldCS::new,
		EssenceBurstCS::new,
		BiLineCS::new,
		SoulBurstCS::new,
		OldShieldWallCS::new
	);

	private static final ImmutableMap<String, Supplier<CosmeticSkill>> COSMETIC_SKILLS_BY_NAME = COSMETIC_SKILLS.stream()
		.collect(ImmutableMap.toImmutableMap(skill -> skill.get().getName(), skill -> skill));

	/* Notes for implementing more Cosmetic Skills
	 * 0. 基础 If the ability is not skinned, add a default CS class!
	 * 0.b 效果 A default CS should store all effects to be skinned.
	 * 0.c 变量 Add skin checker and mCosmetic field in the ability
	 * 1. 新类 Create new class in correct package, extending the base CS.
	 * 2. 重载 Override effect methods for new skin.
	 * 3. 属性 Override getCosmetic() and getDisplayItem() for correct cosmetic display.
	 * 4. 注册 Put a new entry here.
	 */

	public static List<Supplier<CosmeticSkill>> getCosmeticSkills() {
		return COSMETIC_SKILLS;
	}

	public static @Nullable Cosmetic getCosmeticByName(String name) {
		CosmeticSkill cs = getCosmeticSkill(name);
		return cs != null ? cs.getCosmetic() : null;
	}

	public static @Nullable CosmeticSkill getCosmeticSkill(String name) {
		Supplier<CosmeticSkill> cosmeticSkill = COSMETIC_SKILLS_BY_NAME.get(name);
		return cosmeticSkill == null ? null : cosmeticSkill.get();
	}

	// the cast is actually checked with baseCosmetic.getClass().isAssignableFrom
	@SuppressWarnings("unchecked")
	public static <T extends CosmeticSkill> T getPlayerCosmeticSkill(@Nullable Player player, T baseCosmetic) {
		String name = CosmeticsManager.getInstance().getSkillCosmeticName(player, baseCosmetic.getAbility());
		CosmeticSkill cosmeticSkill = getCosmeticSkill(name);
		return cosmeticSkill != null && baseCosmetic.getClass().isAssignableFrom(cosmeticSkill.getClass()) ? (T) cosmeticSkill : baseCosmetic;
	}

	public static Material getDisplayItem(String cosmeticSkillName) {
		CosmeticSkill cosmeticSkill = getCosmeticSkill(cosmeticSkillName);
		if (cosmeticSkill != null) {
			return cosmeticSkill.getDisplayItem();
		} else {
			return Material.BLAZE_POWDER;
		}
	}

	public static String[] getNames() {
		return COSMETIC_SKILLS_BY_NAME.keySet().toArray(String[]::new);
	}
}
