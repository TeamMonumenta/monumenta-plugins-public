package com.playmonumenta.plugins.bosses;

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent;
import com.destroystokyo.paper.event.entity.EntityPathfindEvent;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.bosses.*;
import com.playmonumenta.plugins.bosses.bosses.abilities.AbilityMarkerEntityBoss;
import com.playmonumenta.plugins.bosses.bosses.abilities.AlchemicalAberrationBoss;
import com.playmonumenta.plugins.bosses.bosses.abilities.DummyDecoyBoss;
import com.playmonumenta.plugins.bosses.bosses.abilities.HuntingCompanionBoss;
import com.playmonumenta.plugins.bosses.bosses.abilities.PartingShotDummyBoss;
import com.playmonumenta.plugins.bosses.bosses.abilities.PhantomForceBoss;
import com.playmonumenta.plugins.bosses.bosses.abilities.RestlessSoulsBoss;
import com.playmonumenta.plugins.bosses.bosses.aurora.Aurora;
import com.playmonumenta.plugins.bosses.bosses.bluestrike.BlueStrikeDaggerCraftingBoss;
import com.playmonumenta.plugins.bosses.bosses.bluestrike.BlueStrikeTargetNPCBoss;
import com.playmonumenta.plugins.bosses.bosses.bluestrike.BlueStrikeTurretBoss;
import com.playmonumenta.plugins.bosses.bosses.bluestrike.DropShardBoss;
import com.playmonumenta.plugins.bosses.bosses.bluestrike.LavaCannonBoss;
import com.playmonumenta.plugins.bosses.bosses.bluestrike.Samwell;
import com.playmonumenta.plugins.bosses.bosses.exalted.ExaltedCAxtal;
import com.playmonumenta.plugins.bosses.bosses.exalted.FlamingHavocBoss;
import com.playmonumenta.plugins.bosses.bosses.gray.GrayBookSummoner;
import com.playmonumenta.plugins.bosses.bosses.gray.GrayDemonSummoner;
import com.playmonumenta.plugins.bosses.bosses.gray.GrayGolemSummoner;
import com.playmonumenta.plugins.bosses.bosses.gray.GrayScarabSummoner;
import com.playmonumenta.plugins.bosses.bosses.gray.GraySummoned;
import com.playmonumenta.plugins.bosses.bosses.hexfall.BlueDamageIncreaseBoss;
import com.playmonumenta.plugins.bosses.bosses.hexfall.HarrakfarGodOfLife;
import com.playmonumenta.plugins.bosses.bosses.hexfall.HyceneaRageOfTheWolf;
import com.playmonumenta.plugins.bosses.bosses.hexfall.Ruten;
import com.playmonumenta.plugins.bosses.bosses.hexfall.TotemPlatformBoss;
import com.playmonumenta.plugins.bosses.bosses.hexfall.VoodooTotemBoss;
import com.playmonumenta.plugins.bosses.bosses.intruder.FacelessOneBoss;
import com.playmonumenta.plugins.bosses.bosses.intruder.IntruderBoss;
import com.playmonumenta.plugins.bosses.bosses.intruder.SourcelessGazeBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichAlchBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichClericBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichConquestBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichCurseBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichDemiseBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichJudgementBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichKeyGlowBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichMageBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichRogueBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichScoutBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichShamanBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichShieldBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichStrifeBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichWarlockBoss;
import com.playmonumenta.plugins.bosses.bosses.lich.LichWarriorBoss;
import com.playmonumenta.plugins.bosses.bosses.sirius.Sirius;
import com.playmonumenta.plugins.bosses.bosses.sirius.SiriusGhostBoss;
import com.playmonumenta.plugins.bosses.bosses.sirius.SiriusJumpBoss;
import com.playmonumenta.plugins.bosses.bosses.sirius.SiriusMeleeBoss;
import com.playmonumenta.plugins.bosses.bosses.sirius.SiriusMob;
import com.playmonumenta.plugins.bosses.bosses.sirius.SiriusNPCBoss;
import com.playmonumenta.plugins.bosses.events.SpellCastEvent;
import com.playmonumenta.plugins.chunk.ChunkFullLoadEvent;
import com.playmonumenta.plugins.chunk.ChunkPartialUnloadEvent;
import com.playmonumenta.plugins.commands.ShowMyDpsCommand;
import com.playmonumenta.plugins.delves.mobabilities.ArcanicBoss;
import com.playmonumenta.plugins.delves.mobabilities.DreadfulSummonBoss;
import com.playmonumenta.plugins.delves.mobabilities.SpectralSummonBoss;
import com.playmonumenta.plugins.delves.mobabilities.StatMultiplierBoss;
import com.playmonumenta.plugins.delves.mobabilities.TwistedMiniBoss;
import com.playmonumenta.plugins.depths.bosses.Broodmother;
import com.playmonumenta.plugins.depths.bosses.Callicarpa;
import com.playmonumenta.plugins.depths.bosses.Davey;
import com.playmonumenta.plugins.depths.bosses.Hedera;
import com.playmonumenta.plugins.depths.bosses.Nucleus;
import com.playmonumenta.plugins.depths.bosses.Vesperidys;
import com.playmonumenta.plugins.depths.bosses.vesperidys.VesperidysBlockPlacerBoss;
import com.playmonumenta.plugins.depths.bosses.vesperidys.VesperidysVoidCrystalDawn;
import com.playmonumenta.plugins.depths.bosses.vesperidys.VesperidysVoidCrystalEarth;
import com.playmonumenta.plugins.depths.bosses.vesperidys.VesperidysVoidCrystalFlame;
import com.playmonumenta.plugins.depths.bosses.vesperidys.VesperidysVoidCrystalFrost;
import com.playmonumenta.plugins.depths.bosses.vesperidys.VesperidysVoidCrystalShadow;
import com.playmonumenta.plugins.depths.bosses.vesperidys.VesperidysVoidCrystalSteel;
import com.playmonumenta.plugins.depths.bosses.vesperidys.VesperidysVoidCrystalWind;
import com.playmonumenta.plugins.events.CustomEffectApplyEvent;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.events.EntityGlowEvent;
import com.playmonumenta.plugins.events.HemorrhageEvent;
import com.playmonumenta.plugins.gallery.bosses.GalleryMobRisingBoss;
import com.playmonumenta.plugins.gallery.bosses.GallerySummonMobBoss;
import com.playmonumenta.plugins.hunts.bosses.AlocAcoc;
import com.playmonumenta.plugins.hunts.bosses.CoreElemental;
import com.playmonumenta.plugins.hunts.bosses.ExperimentSeventyOne;
import com.playmonumenta.plugins.hunts.bosses.SporousAmalgam;
import com.playmonumenta.plugins.hunts.bosses.SteelWingHawk;
import com.playmonumenta.plugins.hunts.bosses.TheImpenetrable;
import com.playmonumenta.plugins.hunts.bosses.Uamiel;
import com.playmonumenta.plugins.parrots.RainbowParrot;
import com.playmonumenta.plugins.rush.RushDownMobBoss;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.InventoryUtils;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.plugins.utils.MessagingUtils;
import com.playmonumenta.plugins.utils.SerializationUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.Vex;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.entity.LingeringPotionSplashEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.entity.SlimeSplitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.projectiles.ProjectileSource;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.jetbrains.annotations.Nullable;

public class BossManager implements Listener {

	/********************************************************************************
	 * Classes/Interfaces
	 *******************************************************************************/

	@FunctionalInterface
	public interface StatelessBossConstructor {
		@Nullable
		BossAbilityGroup construct(Plugin plugin, LivingEntity entity) throws Exception;
	}

	@FunctionalInterface
	public interface StatefulBossConstructor {
		@Nullable
		BossAbilityGroup construct(Plugin plugin, LivingEntity entity, Location spawnLoc, Location endLoc);
	}

	@FunctionalInterface
	public interface BossDeserializer {
		@Nullable
		BossAbilityGroup deserialize(Plugin plugin, LivingEntity entity) throws Exception;
	}

	/********************************************************************************
	 * Static Fields
	 *******************************************************************************/

	/*
	 * Holds a static reference to the most recently instantiated boss manager
	 */
	private static @MonotonicNonNull BossManager INSTANCE = null;

	private static final Map<String, StatelessBossConstructor> mStatelessBosses = new HashMap<>();
	private static final Map<String, StatefulBossConstructor> mStatefulBosses = new HashMap<>();
	private static final Map<String, BossDeserializer> mBossDeserializers = new HashMap<>();
	public static final Map<String, BossParameters> mBossParameters = new HashMap<>();

	static {
		/* Stateless bosses are those that have no end location set where a redstone block would be spawned when they die */
		registerStatelessBoss(AbilityMarkerEntityBoss.identityTag, AbilityMarkerEntityBoss::new);
		registerStatelessBoss(AlchemicalAberrationBoss.identityTag, AlchemicalAberrationBoss::new);
		registerStatelessBoss(AnniversaryGuestDisplayBoss.identityTag, AnniversaryGuestDisplayBoss::new, new AnniversaryGuestDisplayBoss.Parameters());
		registerStatelessBoss(AntiCrammingBoss.identityTag, AntiCrammingBoss::new);
		registerStatelessBoss(AntiMeleeBoss.identityTag, AntiMeleeBoss::new, new AntiMeleeBoss.Parameters());
		registerStatelessBoss(AntiRangeBoss.identityTag, AntiRangeBoss::new, new AntiRangeBoss.Parameters());
		registerStatelessBoss(AntiSuffocationBoss.identityTag, AntiSuffocationBoss::new);
		registerStatelessBoss(ArcanicBoss.identityTag, ArcanicBoss::new, new ArcanicBoss.Parameters());
		registerStatelessBoss(AuraEffectBoss.identityTag, AuraEffectBoss::new, new AuraEffectBoss.Parameters());
		registerStatelessBoss(AvengerBoss.identityTag, AvengerBoss::new, new AvengerBoss.Parameters());
		registerStatelessBoss(BarrierBoss.identityTag, BarrierBoss::new, new BarrierBoss.Parameters());
		registerStatelessBoss(BeamBoss.identityTag, BeamBoss::new, new BeamBoss.Parameters());
		registerStatelessBoss(BefuddleBoss.identityTag, BefuddleBoss::new, new BefuddleBoss.Parameters());
		registerStatelessBoss(BerserkerBoss.identityTag, BerserkerBoss::new);
		registerStatelessBoss(BlastResistBoss.identityTag, BlastResistBoss::new);
		registerStatelessBoss(BlockBreakBoss.identityTag, BlockBreakBoss::new, new BlockBreakBoss.Parameters());
		registerStatelessBoss(BlockLockBoss.identityTag, BlockLockBoss::new, new BlockLockBoss.Parameters());
		registerStatelessBoss(BlockPlacerBoss.identityTag, BlockPlacerBoss::new, new BlockPlacerBoss.Parameters());
		registerStatelessBoss(BlueAirBoss.identityTag, BlueAirBoss::new);
		registerStatelessBoss(BlueDamageIncreaseBoss.identityTag, BlueDamageIncreaseBoss::new);
		registerStatelessBoss(BlueEarthBoss.identityTag, BlueEarthBoss::new);
		registerStatelessBoss(BlueFireBoss.identityTag, BlueFireBoss::new);
		registerStatelessBoss(BlueStrikeDaggerCraftingBoss.identityTag, BlueStrikeDaggerCraftingBoss::construct);
		registerStatelessBoss(BlueStrikeTargetNPCBoss.identityTag, BlueStrikeTargetNPCBoss::new);
		registerStatelessBoss(BlueStrikeTurretBoss.identityTag, BlueStrikeTurretBoss::new);
		registerStatelessBoss(BlueWaterBoss.identityTag, BlueWaterBoss::new);
		registerStatelessBoss(BombTossBoss.identityTag, BombTossBoss::new);
		registerStatelessBoss(BombTossNoBlockBreakBoss.identityTag, BombTossNoBlockBreakBoss::new);
		registerStatelessBoss(BrownMagnetSwapBoss.identityTag, BrownMagnetSwapBoss::new, new BrownMagnetSwapBoss.Parameters());
		registerStatelessBoss(BrownNegativeBoss.identityTag, BrownNegativeBoss::new, new BrownNegativeBoss.Parameters());
		registerStatelessBoss(BrownPositiveBoss.identityTag, BrownPositiveBoss::new, new BrownPositiveBoss.Parameters());
		registerStatelessBoss(BulletHellBoss.identityTag, BulletHellBoss::new, new BulletHellBoss.Parameters());
		registerStatelessBoss(BulletHellSurvivalBoss.identityTag, BulletHellSurvivalBoss::new, new BulletHellSurvivalBoss.Parameters());
		registerStatelessBoss(BurrowBoss.identityTag, BurrowBoss::new, new BurrowBoss.Parameters());
		registerStatelessBoss(CancelDamageBoss.identityTag, CancelDamageBoss::new);
		registerStatelessBoss(ChargeManagerBoss.identityTag, ChargeManagerBoss::new, new ChargeManagerBoss.Parameters());
		registerStatelessBoss(ChargerBoss.identityTag, ChargerBoss::new, new ChargerBoss.Parameters());
		registerStatelessBoss(ChestLockBoss.identityTag, ChestLockBoss::new, new ChestLockBoss.Parameters());
		registerStatelessBoss(CommanderBoss.identityTag, CommanderBoss::new, new CommanderBoss.Parameters());
		registerStatelessBoss(CoordinatedAttackBoss.identityTag, CoordinatedAttackBoss::new, new CoordinatedAttackBoss.Parameters());
		registerStatelessBoss(CoordinatedAttackOnDeathBoss.identityTag, CoordinatedAttackOnDeathBoss::new, new CoordinatedAttackOnDeathBoss.Parameters());
		registerStatelessBoss(CorruptInfestedBoss.identityTag, CorruptInfestedBoss::new);
		registerStatelessBoss(CreipergeuseBoss.identityTag, CreipergeuseBoss::new, new CreipergeuseBoss.Parameters());
		registerStatelessBoss(CrowdControlImmunityBoss.identityTag, CrowdControlImmunityBoss::new);
		registerStatelessBoss(CrowdControlResistanceBoss.identityTag, CrowdControlResistanceBoss::new, new CrowdControlResistanceBoss.Parameters());
		registerStatelessBoss(CustomGlowingBoss.identityTag, CustomGlowingBoss::new, new CustomGlowingBoss.Parameters());
		registerStatelessBoss(CyanSummonBoss.identityTag, CyanSummonBoss::new);
		registerStatelessBoss(DamageCapBoss.identityTag, DamageCapBoss::new, new DamageCapBoss.Parameters());
		registerStatelessBoss(DamageReducedBoss.identityTag, DamageReducedBoss::new);
		registerStatelessBoss(DamageTransferBoss.identityTag, DamageTransferBoss::new, new DamageTransferBoss.Parameters());
		registerStatelessBoss(DashBoss.identityTag, DashBoss::new, new DashBoss.Parameters());
		registerStatelessBoss(DeathSummonBoss.identityTag, DeathSummonBoss::new, new DeathSummonBoss.Parameters());
		registerStatelessBoss(DebuffHitBoss.identityTag, DebuffHitBoss::new);
		registerStatelessBoss(DelveScalingBoss.identityTag, DelveScalingBoss::new, new DelveScalingBoss.Parameters());
		registerStatelessBoss(DescriptionBoss.identityTag, DescriptionBoss::new, new DescriptionBoss.Parameters());
		registerStatelessBoss(DevourBoss.identityTag, DevourBoss::new, new DevourBoss.Parameters());
		registerStatelessBoss(DieIfAloneBoss.identityTag, DieIfAloneBoss::new, new DieIfAloneBoss.Parameters());
		registerStatelessBoss(DieSlowlyBoss.identityTag, DieSlowlyBoss::new, new DieSlowlyBoss.Parameters());
		registerStatelessBoss(DisplayBoss.identityTag, DisplayBoss::new, new DisplayBoss.Parameters());
		registerStatelessBoss(DistanceCloserBoss.identityTag, DistanceCloserBoss::new);
		registerStatelessBoss(DodgeBoss.identityTag, DodgeBoss::new, new DodgeBoss.Parameters());
		registerStatelessBoss(DreadfulSummonBoss.identityTag, DreadfulSummonBoss::new, new DreadfulSummonBoss.Parameters());
		registerStatelessBoss(DreadlingBoss.identityTag, DreadlingBoss::new);
		registerStatelessBoss(DreadnaughtParticleBoss.identityTag, DreadnaughtParticleBoss::new);
		registerStatelessBoss(DropShardBoss.identityTag, DropShardBoss::new);
		registerStatelessBoss(DummyDecoyBoss.identityTag, DummyDecoyBoss::new);
		registerStatelessBoss(EarthshakeBoss.identityTag, EarthshakeBoss::new, new EarthshakeBoss.Parameters());
		registerStatelessBoss(EffectOnKillBoss.identityTag, EffectOnKillBoss::new, new EffectOnKillBoss.Parameters());
		registerStatelessBoss(EruptionBoss.identityTag, EruptionBoss::new, new EruptionBoss.Parameters());
		registerStatelessBoss(ExplosionBoss.identityTag, ExplosionBoss::new, new ExplosionBoss.Parameters());
		registerStatelessBoss(FacelessOneBoss.identityTag, FacelessOneBoss::new);
		registerStatelessBoss(FacingBoss.identityTag, FacingBoss::new, new FacingBoss.Parameters());
		registerStatelessBoss(FakePlayerBoss.identityTag, FakePlayerBoss::new, new FakePlayerBoss.Parameters());
		registerStatelessBoss(FalseSpiritPortal.identityTag, FalseSpiritPortal::new);
		registerStatelessBoss(FestiveTesseractSnowmanBoss.identityTag, FestiveTesseractSnowmanBoss::new);
		registerStatelessBoss(FestiveTessUpgradeSnowmenBoss.identityTag, FestiveTessUpgradeSnowmenBoss::new, new FestiveTessUpgradeSnowmenBoss.Parameters());
		registerStatelessBoss(FireballBoss.identityTag, FireballBoss::new);
		registerStatelessBoss(FireBombTossBoss.identityTag, FireBombTossBoss::new, new FireBombTossBoss.Parameters());
		registerStatelessBoss(FireResistantBoss.identityTag, FireResistantBoss::new);
		registerStatelessBoss(FlameTrailBoss.identityTag, FlameTrailBoss::new, new FlameTrailBoss.Parameters());
		registerStatelessBoss(FlamingHavocBoss.identityTag, FlamingHavocBoss::new);
		registerStatelessBoss(FlareBoss.identityTag, FlareBoss::new, new FlareBoss.Parameters());
		registerStatelessBoss(FloatBoss.identityTag, FloatBoss::new);
		registerStatelessBoss(FlowerPlaceBoss.identityTag, FlowerPlaceBoss::new, new FlowerPlaceBoss.Parameters());
		registerStatelessBoss(FocusFireBoss.identityTag, FocusFireBoss::new);
		registerStatelessBoss(ForceBoss.identityTag, ForceBoss::new, new ForceBoss.Parameters());
		registerStatelessBoss(FriendlyBoss.identityTag, FriendlyBoss::new, new FriendlyBoss.Parameters());
		registerStatelessBoss(FrostGiantIcicle.identityTag, FrostGiantIcicle::new);
		registerStatelessBoss(GalleryMobRisingBoss.identityTag, GalleryMobRisingBoss::new, new GalleryMobRisingBoss.Parameters());
		registerStatelessBoss(GallerySummonMobBoss.identityTag, GallerySummonMobBoss::new, new GallerySummonMobBoss.Parameters());
		registerStatelessBoss(GenericBoss.identityTag, GenericBoss::new, new GenericBoss.Parameters());
		registerStatelessBoss(GenericTargetBoss.identityTag, GenericTargetBoss::new, new GenericTargetBoss.Parameters());
		registerStatelessBoss(GrayBookSummoner.identityTag, GrayBookSummoner::new);
		registerStatelessBoss(GrayDemonSummoner.identityTag, GrayDemonSummoner::new);
		registerStatelessBoss(GrayGolemSummoner.identityTag, GrayGolemSummoner::new);
		registerStatelessBoss(GrayScarabSummoner.identityTag, GrayScarabSummoner::new);
		registerStatelessBoss(GraySummoned.identityTag, GraySummoned::new);
		registerStatelessBoss(GrenadeLauncherBoss.identityTag, GrenadeLauncherBoss::new, new GrenadeLauncherBoss.Parameters());
		registerStatelessBoss(GroundSeekerBoss.identityTag, GroundSeekerBoss::new, new GroundSeekerBoss.Parameters());
		registerStatelessBoss(GuildDisplayBoss.identityTag, GuildDisplayBoss::new, new GuildDisplayBoss.Parameters());
		registerStatelessBoss(HalloweenCreeperBoss.identityTag, HalloweenCreeperBoss::new);
		registerStatelessBoss(HandSwapBoss.identityTag, HandSwapBoss::new, new HandSwapBoss.Parameters());
		registerStatelessBoss(HarrakfarGodOfLife.identityTag, HarrakfarGodOfLife::new, new HarrakfarGodOfLife.Parameters());
		registerStatelessBoss(HexfallFloramancerBoss.identityTag, HexfallFloramancerBoss::new, new HexfallFloramancerBoss.Parameters());
		registerStatelessBoss(HexfallRespawnBoss.identityTag, HexfallRespawnBoss::new, new HexfallRespawnBoss.Parameters());
		registerStatelessBoss(HiddenBoss.identityTag, HiddenBoss::new, new HiddenBoss.Parameters());
		registerStatelessBoss(HostileBoss.identityTag, HostileBoss::new, new HostileBoss.Parameters());
		registerStatelessBoss(HungerCloudBoss.identityTag, HungerCloudBoss::new);
		registerStatelessBoss(HuntingCompanionBoss.identityTag, HuntingCompanionBoss::new);
		registerStatelessBoss(IceBreakBoss.identityTag, IceBreakBoss::new);
		registerStatelessBoss(IdolatryBoss.identityTag, IdolatryBoss::new, new IdolatryBoss.Parameters());
		registerStatelessBoss(ImmortalElementalKaulBoss.identityTag, ImmortalElementalKaulBoss::new);
		registerStatelessBoss(ImmortalMountBoss.identityTag, ImmortalMountBoss::new, new ImmortalMountBoss.Parameters());
		registerStatelessBoss(ImmortalPassengerBoss.identityTag, ImmortalPassengerBoss::new, new ImmortalPassengerBoss.Parameters());
		registerStatelessBoss(InfestedBoss.identityTag, InfestedBoss::new);
		registerStatelessBoss(InvisibleBoss.identityTag, InvisibleBoss::new);
		registerStatelessBoss(JumpBoss.identityTag, JumpBoss::new, new JumpBoss.Parameters());
		registerStatelessBoss(JumpCritBoss.identityTag, JumpCritBoss::new, new JumpCritBoss.Parameters());
		registerStatelessBoss(KamikazeBoss.identityTag, KamikazeBoss::new, new KamikazeBoss.Parameters());
		registerStatelessBoss(LacerateBoss.identityTag, LacerateBoss::new, new LacerateBoss.Parameters());
		registerStatelessBoss(LandSlowBoss.identityTag, LandSlowBoss::new, new LandSlowBoss.Parameters());
		registerStatelessBoss(LaserBoss.identityTag, LaserBoss::new, new LaserBoss.Parameters());
		registerStatelessBoss(LavaCannonBoss.identityTag, LavaCannonBoss::construct);
		registerStatelessBoss(LeapBoss.identityTag, LeapBoss::new);
		registerStatelessBoss(LichAlchBoss.identityTag, LichAlchBoss::new);
		registerStatelessBoss(LichClericBoss.identityTag, LichClericBoss::new);
		registerStatelessBoss(LichConquestBoss.identityTag, LichConquestBoss::new);
		registerStatelessBoss(LichCurseBoss.identityTag, LichCurseBoss::new);
		registerStatelessBoss(LichDemiseBoss.identityTag, LichDemiseBoss::new);
		registerStatelessBoss(LichJudgementBoss.identityTag, LichJudgementBoss::new);
		registerStatelessBoss(LichKeyGlowBoss.identityTag, LichKeyGlowBoss::new);
		registerStatelessBoss(LichMageBoss.identityTag, LichMageBoss::new);
		registerStatelessBoss(LichRogueBoss.identityTag, LichRogueBoss::new);
		registerStatelessBoss(LichScoutBoss.identityTag, LichScoutBoss::new);
		registerStatelessBoss(LichShamanBoss.identityTag, LichShamanBoss::new);
		registerStatelessBoss(LichShieldBoss.identityTag, LichShieldBoss::new);
		registerStatelessBoss(LichStrifeBoss.identityTag, LichStrifeBoss::new);
		registerStatelessBoss(LichWarlockBoss.identityTag, LichWarlockBoss::new);
		registerStatelessBoss(LichWarriorBoss.identityTag, LichWarriorBoss::new);
		registerStatelessBoss(LimitedLifespanBoss.identityTag, LimitedLifespanBoss::new, new LimitedLifespanBoss.Parameters());
		registerStatelessBoss(LivingBladeBoss.identityTag, LivingBladeBoss::new);
		registerStatelessBoss(LucidRendBoss.identityTag, LucidRendBoss::new, new LucidRendBoss.Parameters());
		registerStatelessBoss(MageCosmicMoonbladeBoss.identityTag, MageCosmicMoonbladeBoss::new, new MageCosmicMoonbladeBoss.Parameters());
		registerStatelessBoss(MessageBoss.identityTag, MessageBoss::new, new MessageBoss.Parameters());
		registerStatelessBoss(MistMob.identityTag, MistMob::new);
		registerStatelessBoss(MobRisingBoss.identityTag, MobRisingBoss::new, new MobRisingBoss.Parameters());
		registerStatelessBoss(MusicBoss.identityTag, MusicBoss::new, new MusicBoss.Parameters());
		registerStatelessBoss(NoAbilityDamageBoss.identityTag, NoAbilityDamageBoss::new);
		registerStatelessBoss(NoExperienceBoss.identityTag, NoExperienceBoss::new);
		registerStatelessBoss(NoFlameArrowsBoss.identityTag, NoFlameArrowsBoss::new);
		registerStatelessBoss(NoGlowingBoss.identityTag, NoGlowingBoss::new);
		registerStatelessBoss(NoProjectileLaunchBoss.identityTag, NoProjectileLaunchBoss::new);
		registerStatelessBoss(NoSlownessArrowsBoss.identityTag, NoSlownessArrowsBoss::new);
		registerStatelessBoss(NovaBoss.identityTag, NovaBoss::new, new NovaBoss.Parameters());
		registerStatelessBoss(NoWitheringBoss.identityTag, NoWitheringBoss::new);
		registerStatelessBoss(OmenBoss.identityTag, OmenBoss::new, new OmenBoss.Parameters());
		registerStatelessBoss(OnHitBoss.identityTag, OnHitBoss::new, new OnHitBoss.Parameters());
		registerStatelessBoss(ParadoxSwapBoss.identityTag, ParadoxSwapBoss::new);
		registerStatelessBoss(ParticleRingBoss.identityTag, ParticleRingBoss::new, new ParticleRingBoss.Parameters());
		registerStatelessBoss(PartingShotDummyBoss.identityTag, PartingShotDummyBoss::new);
		registerStatelessBoss(PassiveBoss.identityTag, PassiveBoss::new);
		registerStatelessBoss(PhalanxBoss.identityTag, PhalanxBoss::new, new PhalanxBoss.Parameters());
		registerStatelessBoss(PhantomForceBoss.identityTag, PhantomForceBoss::new);
		registerStatelessBoss(PhasesManagerBoss.identityTag, PhasesManagerBoss::new, new PhasesManagerBoss.Parameters());
		registerStatelessBoss(PiglinBoss.identityTag, PiglinBoss::new, new PiglinBoss.Parameters());
		registerStatelessBoss(PlayerDamageOnlyBoss.identityTag, PlayerDamageOnlyBoss::new);
		registerStatelessBoss(PlayerHallucinationBoss.identityTag, PlayerHallucinationBoss::new);
		registerStatelessBoss(PlayerScalingBoss.identityTag, PlayerScalingBoss::new, new PlayerScalingBoss.Parameters());
		registerStatelessBoss(PlayerTargetBoss.identityTag, PlayerTargetBoss::new);
		registerStatelessBoss(PotionThrowBoss.identityTag, PotionThrowBoss::new, new PotionThrowBoss.Parameters());
		registerStatelessBoss(PounceBoss.identityTag, PounceBoss::new, new PounceBoss.Parameters());
		registerStatelessBoss(PrimordialElementalKaulBoss.identityTag, PrimordialElementalKaulBoss::new);
		registerStatelessBoss(ProjectileBoss.identityTag, ProjectileBoss::new, new ProjectileBoss.Parameters());
		registerStatelessBoss(ProjectileDeflectionBoss.identityTag, ProjectileDeflectionBoss::new);
		registerStatelessBoss(ProjectileEntityBoss.identityTag, ProjectileEntityBoss::new, new ProjectileEntityBoss.Parameters());
		registerStatelessBoss(ProsecutorJudgementChainBoss.identityTag, ProsecutorJudgementChainBoss::new, new ProsecutorJudgementChainBoss.Parameters());
		registerStatelessBoss(PunchResistBoss.identityTag, PunchResistBoss::new);
		registerStatelessBoss(RageBoss.identityTag, RageBoss::new, new RageBoss.Parameters());
		registerStatelessBoss(RainbowParrot.identityTag, RainbowParrot::new);
		registerStatelessBoss(RamBoss.identityTag, RamBoss::new, new RamBoss.Parameters());
		registerStatelessBoss(RebornBoss.identityTag, RebornBoss::new, new RebornBoss.Parameters());
		registerStatelessBoss(RedstoneBoss.identityTag, RedstoneBoss::new, new RedstoneBoss.Parameters());
		registerStatelessBoss(RegenerationPercentBoss.identityTag, RegenerationPercentBoss::new, new RegenerationPercentBoss.Parameters());
		registerStatelessBoss(RejuvenationBoss.identityTag, RejuvenationBoss::new, new RejuvenationBoss.Parameters());
		registerStatelessBoss(ReplaceVexBoss.identityTag, ReplaceVexBoss::new, new ReplaceVexBoss.Parameters());
		registerStatelessBoss(ResistanceBoss.identityTag, ResistanceBoss::new, new ResistanceBoss.Parameters());
		registerStatelessBoss(RestlessSoulsBoss.identityTag, RestlessSoulsBoss::new);
		registerStatelessBoss(RiftBoss.identityTag, RiftBoss::new, new RiftBoss.Parameters());
		registerStatelessBoss(RiptideBoss.identityTag, RiptideBoss::new, new RiptideBoss.Parameters());
		registerStatelessBoss(RunAwayBoss.identityTag, RunAwayBoss::new);
		registerStatelessBoss(RushDownMobBoss.identityTag, RushDownMobBoss::new);
		registerStatelessBoss(ScoutVolleyBoss.identityTag, ScoutVolleyBoss::new, new ScoutVolleyBoss.Parameters());
		registerStatelessBoss(ShadeParticleBoss.identityTag, ShadeParticleBoss::new);
		registerStatelessBoss(ShadePossessedBoss.identityTag, ShadePossessedBoss::new);
		registerStatelessBoss(ShadowTrailBoss.identityTag, ShadowTrailBoss::new);
		registerStatelessBoss(ShatterBoss.identityTag, ShatterBoss::new, new ShatterBoss.Parameters());
		registerStatelessBoss(ShieldStunBoss.identityTag, ShieldStunBoss::new, new ShieldStunBoss.Parameters());
		registerStatelessBoss(ShieldSwitchBoss.identityTag, ShieldSwitchBoss::new, new ShieldSwitchBoss.Parameters());
		registerStatelessBoss(ShiftingBoss.identityTag, ShiftingBoss::new);
		registerStatelessBoss(ShockwaveBoss.identityTag, ShockwaveBoss::new, new ShockwaveBoss.Parameters());
		registerStatelessBoss(SiriusGhostBoss.identityTag, SiriusGhostBoss::new);
		registerStatelessBoss(SiriusJumpBoss.identityTag, SiriusJumpBoss::new);
		registerStatelessBoss(SiriusMeleeBoss.identityTag, SiriusMeleeBoss::new);
		registerStatelessBoss(SiriusMob.identityTag, SiriusMob::new);
		registerStatelessBoss(SiriusNPCBoss.identityTag, SiriusNPCBoss::construct);
		registerStatelessBoss(SizeChangerBoss.identityTag, SizeChangerBoss::new, new SizeChangerBoss.Parameters());
		registerStatelessBoss(SizeDeathBoss.identityTag, SizeDeathBoss::new, new SizeDeathBoss.Parameters());
		registerStatelessBoss(SlamAttackBoss.identityTag, SlamAttackBoss::new, new SlamAttackBoss.Parameters());
		registerStatelessBoss(SlashAttackBoss.identityTag, SlashAttackBoss::new, new SlashAttackBoss.Parameters());
		registerStatelessBoss(SneakBoss.identityTag, SneakBoss::new);
		registerStatelessBoss(SnowballDamageBoss.identityTag, SnowballDamageBoss::new, new SnowballDamageBoss.Parameters());
		registerStatelessBoss(SoulLinkBoss.identityTag, SoulLinkBoss::new, new SoulLinkBoss.Parameters());
		registerStatelessBoss(SoundBoss.identityTag, SoundBoss::new, new SoundBoss.Parameters());
		registerStatelessBoss(SourcelessGazeBoss.identityTag, SourcelessGazeBoss::new, new SourcelessGazeBoss.Parameters());
		registerStatelessBoss(SpawnerMimicBoss.identityTag, SpawnerMimicBoss::new, new SpawnerMimicBoss.Parameters());
		registerStatelessBoss(SpawnMobsBoss.identityTag, SpawnMobsBoss::new, new SpawnMobsBoss.Parameters());
		registerStatelessBoss(SpecterParticleBoss.identityTag, SpecterParticleBoss::new);
		registerStatelessBoss(SpectralSummonBoss.identityTag, SpectralSummonBoss::new, new SpectralSummonBoss.Parameters());
		registerStatelessBoss(SpinBoss.identityTag, SpinBoss::new, new SpinBoss.Parameters());
		registerStatelessBoss(SpiritArcheryTargetBoss.identityTag, SpiritArcheryTargetBoss::new);
		registerStatelessBoss(StarfallBoss.identityTag, StarfallBoss::new, new StarfallBoss.Parameters());
		registerStatelessBoss(StatMultiplierBoss.identityTag, StatMultiplierBoss::new, new StatMultiplierBoss.Parameters());
		registerStatelessBoss(StealthBoss.identityTag, StealthBoss::new, new StealthBoss.Parameters());
		registerStatelessBoss(SummonOnExplosionBoss.identityTag, SummonOnExplosionBoss::new, new SummonOnExplosionBoss.Parameters());
		registerStatelessBoss(SurgeBoss.identityTag, SurgeBoss::new, new SurgeBoss.Parameters());
		registerStatelessBoss(SwapOnDismountBoss.identityTag, SwapOnDismountBoss::new);
		registerStatelessBoss(SwingBoss.identityTag, SwingBoss::new, new SwingBoss.Parameters());
		registerStatelessBoss(SwingHandBoss.identityTag, SwingHandBoss::new, new SwingHandBoss.Parameters());
		registerStatelessBoss(SystemMonitorDisplayBoss.identityTag, SystemMonitorDisplayBoss::new, new SystemMonitorDisplayBoss.Parameters());
		registerStatelessBoss(TagScalingBoss.identityTag, TagScalingBoss::new, new TagScalingBoss.Parameters());
		registerStatelessBoss(TemporalShieldBoss.identityTag, TemporalShieldBoss::new);
		registerStatelessBoss(TextDisplayBoss.identityTag, TextDisplayBoss::new, new TextDisplayBoss.Parameters());
		registerStatelessBoss(TffBookSummonBoss.identityTag, TffBookSummonBoss::new);
		registerStatelessBoss(ThrowSummonBoss.identityTag, ThrowSummonBoss::new, new ThrowSummonBoss.Parameters());
		registerStatelessBoss(TinyBombTossBoss.identityTag, TinyBombTossBoss::new);
		registerStatelessBoss(TotemPlatformBoss.identityTag, TotemPlatformBoss::new, new TotemPlatformBoss.Parameters());
		registerStatelessBoss(ToughBoss.identityTag, ToughBoss::new, new ToughBoss.Parameters());
		registerStatelessBoss(TpBehindBoss.identityTag, TpBehindBoss::new, new TpBehindBoss.Parameters());
		registerStatelessBoss(TpSwapBoss.identityTag, TpSwapBoss::new, new TpSwapBoss.Parameters());
		registerStatelessBoss(TrainingDummyBoss.identityTag, TrainingDummyBoss::new, new TrainingDummyBoss.Parameters());
		registerStatelessBoss(TsunamiChargerBoss.identityTag, TsunamiChargerBoss::new);
		registerStatelessBoss(TwistedMiniBoss.identityTag, TwistedMiniBoss::new);
		registerStatelessBoss(UnseenBoss.identityTag, UnseenBoss::new, new UnseenBoss.Parameters());
		registerStatelessBoss(UnstableBoss.identityTag, UnstableBoss::new, new UnstableBoss.Parameters());
		registerStatelessBoss(UnyieldingBoss.identityTag, UnyieldingBoss::new, new UnyieldingBoss.Parameters());
		registerStatelessBoss(UseItemBoss.identityTag, UseItemBoss::new);
		registerStatelessBoss(VanguardChallengeBoss.identityTag, VanguardChallengeBoss::new, new VanguardChallengeBoss.Parameters());
		registerStatelessBoss(VesperidysBlockPlacerBoss.identityTag, VesperidysBlockPlacerBoss::construct);
		registerStatelessBoss(VesperidysVoidCrystalDawn.identityTag, VesperidysVoidCrystalDawn::construct);
		registerStatelessBoss(VesperidysVoidCrystalEarth.identityTag, VesperidysVoidCrystalEarth::construct);
		registerStatelessBoss(VesperidysVoidCrystalFlame.identityTag, VesperidysVoidCrystalFlame::construct);
		registerStatelessBoss(VesperidysVoidCrystalFrost.identityTag, VesperidysVoidCrystalFrost::construct);
		registerStatelessBoss(VesperidysVoidCrystalShadow.identityTag, VesperidysVoidCrystalShadow::construct);
		registerStatelessBoss(VesperidysVoidCrystalSteel.identityTag, VesperidysVoidCrystalSteel::construct);
		registerStatelessBoss(VesperidysVoidCrystalWind.identityTag, VesperidysVoidCrystalWind::construct);
		registerStatelessBoss(VindictiveBoss.identityTag, VindictiveBoss::new, new VindictiveBoss.Parameters());
		registerStatelessBoss(VolatileBoss.identityTag, VolatileBoss::new);
		registerStatelessBoss(VoodooTotemBoss.identityTag, VoodooTotemBoss::new, new VoodooTotemBoss.Parameters());
		registerStatelessBoss(WarlockAmpHexBoss.identityTag, WarlockAmpHexBoss::new, new WarlockAmpHexBoss.Parameters());
		registerStatelessBoss(WarriorShieldWallBoss.identityTag, WarriorShieldWallBoss::new, new WarriorShieldWallBoss.Parameters());
		registerStatelessBoss(WeaponSwitchBoss.identityTag, WeaponSwitchBoss::new);
		registerStatelessBoss(WingedBoss.identityTag, WingedBoss::new, new WingedBoss.Parameters());
		registerStatelessBoss(WinterSnowmanEventBoss.identityTag, WinterSnowmanEventBoss::new);
		registerStatelessBoss(WormBoss.identityTag, WormBoss::new, new WormBoss.Parameters());
		registerStatelessBoss(WrathBoss.identityTag, WrathBoss::new, new WrathBoss.Parameters());
		registerStatelessBoss(ZoneBoss.identityTag, ZoneBoss::new, new ZoneBoss.Parameters());

		/* Stateful bosses have a remembered spawn location and end location where a redstone block is set when they die */
		registerStatefulBoss(AlocAcoc.identityTag, AlocAcoc::new);
		registerStatefulBoss(Aurora.identityTag, Aurora::new);
		registerStatefulBoss(Azacor.identityTag, Azacor::new);
		registerStatefulBoss(BeastOfTheBlackFlame.identityTag, BeastOfTheBlackFlame::new);
		registerStatefulBoss(Broodmother.identityTag, Broodmother::new);
		registerStatefulBoss(Callicarpa.identityTag, Callicarpa::new);
		registerStatefulBoss(CAxtal.identityTag, CAxtal::new);
		registerStatefulBoss(CoreElemental.identityTag, CoreElemental::new);
		registerStatefulBoss(CrownbearerBoss.identityTag, CrownbearerBoss::new);
		registerStatefulBoss(CShura.identityTag, CShura::new);
		registerStatefulBoss(Davey.identityTag, Davey::new);
		registerStatefulBoss(ExaltedCAxtal.identityTag, ExaltedCAxtal::new);
		registerStatefulBoss(ExperimentSeventyOne.identityTag, ExperimentSeventyOne::new);
		registerStatefulBoss(FalseSpirit.identityTag, FalseSpirit::new);
		registerStatefulBoss(FrostGiant.identityTag, FrostGiant::new);
		registerStatefulBoss(Ghalkor.identityTag, Ghalkor::new);
		registerStatefulBoss(HeadlessHorsemanBoss.identityTag, HeadlessHorsemanBoss::new);
		registerStatefulBoss(Hedera.identityTag, Hedera::new);
		registerStatefulBoss(HyceneaRageOfTheWolf.identityTag, HyceneaRageOfTheWolf::new);
		registerStatefulBoss(ImperialConstruct.identityTag, ImperialConstruct::new);
		registerStatefulBoss(IntruderBoss.identityTag, IntruderBoss::new);
		registerStatefulBoss(Kaul.identityTag, Kaul::new);
		registerStatefulBoss(Lich.identityTag, Lich::new);
		registerStatefulBoss(Masked.identityTag, Masked::new);
		registerStatefulBoss(MimicQueen.identityTag, MimicQueen::new);
		registerStatefulBoss(Nucleus.identityTag, Nucleus::new);
		registerStatefulBoss(OldLabsBoss.identityTag, OldLabsBoss::new);
		registerStatefulBoss(Orangyboi.identityTag, Orangyboi::new);
		registerStatefulBoss(PortalBoss.identityTag, PortalBoss::new);
		registerStatefulBoss(RabbitGodBoss.identityTag, RabbitGodBoss::new);
		registerStatefulBoss(RKitxet.identityTag, RKitxet::new);
		registerStatefulBoss(Ruten.identityTag, Ruten::new);
		registerStatefulBoss(SalieriTheSwordsage.identityTag, SalieriTheSwordsage::new);
		registerStatefulBoss(Samwell.identityTag, Samwell::new);
		registerStatefulBoss(Sirius.identityTag, Sirius::new);
		registerStatefulBoss(SnowSpirit.identityTag, SnowSpirit::new);
		registerStatefulBoss(SporousAmalgam.identityTag, SporousAmalgam::new);
		registerStatefulBoss(SteelWingHawk.identityTag, SteelWingHawk::new);
		registerStatefulBoss(Svalgot.identityTag, Svalgot::new);
		registerStatefulBoss(SwordsageRichter.identityTag, SwordsageRichter::new);
		registerStatefulBoss(TCalin.identityTag, TCalin::new);
		registerStatefulBoss(TealQuestBoss.identityTag, TealQuestBoss::new);
		registerStatefulBoss(TealSpirit.identityTag, TealSpirit::new);
		registerStatefulBoss(TheImpenetrable.identityTag, TheImpenetrable::new);
		registerStatefulBoss(Uamiel.identityTag, Uamiel::new);
		registerStatefulBoss(Varcosa.identityTag, Varcosa::new);
		registerStatefulBoss(VarcosaLingeringWillBoss.identityTag, VarcosaLingeringWillBoss::new);
		registerStatefulBoss(VarcosasLastBreathBoss.identityTag, VarcosasLastBreathBoss::new);
		registerStatefulBoss(VarcosaSummonerBoss.identityTag, VarcosaSummonerBoss::new);
		registerStatefulBoss(VerdantMinibossBoss.identityTag, VerdantMinibossBoss::new);
		registerStatefulBoss(Vesperidys.identityTag, Vesperidys::new);
		registerStatefulBoss(Virius.identityTag, Virius::new);
		registerStatefulBoss(Xenotopsis.identityTag, Xenotopsis::new);
	}

	private static void registerStatelessBoss(String identityTag, StatelessBossConstructor constructor) {
		registerStatelessBoss(identityTag, constructor, constructor::construct);
	}

	private static void registerStatelessBoss(String identityTag, StatelessBossConstructor constructor, BossDeserializer deserializer) {
		registerStatelessBoss(identityTag, constructor, deserializer, null);
	}

	private static void registerStatelessBoss(String identityTag, StatelessBossConstructor constructor, @Nullable BossParameters parameters) {
		registerStatelessBoss(identityTag, constructor, constructor::construct, parameters);
	}

	private static void registerStatelessBoss(String identityTag, StatelessBossConstructor constructor, BossDeserializer deserializer, @Nullable BossParameters parameters) {
		mStatelessBosses.put(identityTag, constructor);
		mBossDeserializers.put(identityTag, deserializer);
		if (parameters != null) {
			mBossParameters.put(identityTag, parameters);
		}
	}

	private static void registerStatefulBoss(String identityTag, StatefulBossConstructor constructor) {
		registerStatefulBoss(identityTag, constructor, (plugin, boss) -> SerializationUtils.statefulBossDeserializer(boss, identityTag, (startLoc, endLoc) -> constructor.construct(plugin, boss, startLoc, endLoc)));
	}

	private static void registerStatefulBoss(String identityTag, StatefulBossConstructor constructor, BossDeserializer deserializer) {
		mStatefulBosses.put(identityTag, constructor);
		mBossDeserializers.put(identityTag, deserializer);
	}

	public static final double DEFAULT_MAXIMUM_ENTITY_DEATH_RANGE = 12.0;
	public static final double DEFAULT_MAXIMUM_PLAYER_DEATH_RANGE = 75.0;
	public static final double DEFAULT_MAXIMUM_ENTITY_HURT_RANGE = 16.0;

	/********************************************************************************
	 * Member Variables
	 *******************************************************************************/
	private final Plugin mPlugin;
	private final Map<UUID, Boss> mBosses;
	private boolean mNearbyEntityDeathEnabled = false;
	private boolean mNearbyBlockBreakEnabled = false;
	private boolean mNearbyBlockPlaceEnabled = false;
	private boolean mNearbyPlayerDeathEnabled = false;
	private boolean mNearbyEntityHurtEnabled = false;
	private double mMaximumEntityDeathRange = DEFAULT_MAXIMUM_ENTITY_DEATH_RANGE;
	private double mMaximumPlayerDeathRange = DEFAULT_MAXIMUM_PLAYER_DEATH_RANGE;
	private double mMaximumEntityHurtRange = DEFAULT_MAXIMUM_ENTITY_HURT_RANGE;

	public BossManager(Plugin plugin) {
		INSTANCE = this;
		mPlugin = plugin;
		mBosses = new HashMap<>();

		/* When starting up, look for bosses in all current world entities */
		for (World world : Bukkit.getWorlds()) {
			for (Entity entity : world.getEntities()) {
				if (!(entity instanceof LivingEntity)) {
					continue;
				}

				processEntity((LivingEntity) entity);
			}
		}

	}

	/********************************************************************************
	 * Event Handlers
	 *******************************************************************************/

	// Creature spawn event is also listened to in order to set up boss data for initial spawn at the moment the mob is summoned,
	// which allows to immediately use the boss after summoning it.
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void creatureSpawnEvent(CreatureSpawnEvent event) {
		processEntity(event.getEntity());
	}

	// Some entities seem to persist despite their chunk being unloaded,
	// so we manually load/unload their boss data when the chunk is loaded/unloaded.

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void chunkFullLoadEvent(ChunkFullLoadEvent event) {
		for (Entity entity : event.getChunk().getEntities()) {
			if (entity instanceof LivingEntity living) {
				processEntity(living);
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void chunkPartialUnloadEvent(ChunkPartialUnloadEvent event) {
		for (Entity entity : event.getEntities()) {
			if (entity instanceof LivingEntity living) {
				unload(living, false, BossAbilityGroup.UnloadReason.ENTITY_UNLOAD);
			}
		}
	}

	// We want to delay this event by one tick at most: since making world modifications inside this event throws a massive error
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void entityAddToWorldEvent(EntityAddToWorldEvent event) {
		Bukkit.getScheduler().runTask(mPlugin, () -> {
			Entity entity = event.getEntity();
			if (entity instanceof LivingEntity living) {
				processEntity(living);
			}
		});
	}

	// This event cannot be delayed at all, otherwise the chunk will get reloaded
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void entityRemoveFromWorldEvent(EntityRemoveFromWorldEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof LivingEntity living) {
			unload(living, false, BossAbilityGroup.UnloadReason.ENTITY_UNLOAD);
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void entityDeathEvent(EntityDeathEvent event) {
		LivingEntity entity = event.getEntity();

		if (mNearbyEntityDeathEnabled) {
			/* For performance reasons this check is only enabled when there is a loaded
			 * boss that is using this feature
			 */
			if (!entity.getScoreboardTags().contains(EntityUtils.IGNORE_DEATH_TRIGGERS_TAG)) {
				for (LivingEntity m : EntityUtils.getNearbyMobs(entity.getLocation(), mMaximumEntityDeathRange)) {
					Boss boss = mBosses.get(m.getUniqueId());
					if (boss != null) {
						boss.nearbyEntityDeath(event);
					}
				}
			}
		}

		Boss boss = mBosses.get(entity.getUniqueId());
		if (boss != null) {
			boss.death(event);
			ShowMyDpsCommand.onDeath(entity);
			if (entity.getHealth() <= 0) {
				unload(boss, false, BossAbilityGroup.UnloadReason.DEATH);
				mBosses.remove(entity.getUniqueId());
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void entityHurtEvent(DamageEvent event) {
		LivingEntity entity = event.getDamagee();

		if (mNearbyEntityHurtEnabled) {
			/* For performance reasons this check is only enabled when there is a loaded
			 * boss that is using this feature
			 */
			for (LivingEntity m : EntityUtils.getNearbyMobs(entity.getLocation(), mMaximumEntityHurtRange)) {
				Boss boss = mBosses.get(m.getUniqueId());
				if (boss != null) {
					boss.nearbyEntityHurt(event);
				}

			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void blockBreakEvent(BlockBreakEvent event) {
		if (mNearbyBlockBreakEnabled) {
			/* For performance reasons this check is only enabled when there is a loaded
			 * boss that is using this feature
			 */
			for (LivingEntity m : EntityUtils.getNearbyMobs(event.getBlock().getLocation(), 62.0)) {
				Boss boss = mBosses.get(m.getUniqueId());
				if (boss != null) {
					boss.nearbyBlockBreak(event);
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void blockPlaceEvent(BlockPlaceEvent event) {
		if (mNearbyBlockPlaceEnabled) {
			/* For performance reasons this check is only enabled when there is a loaded
			 * boss that is using this feature
			 */
			for (LivingEntity m : EntityUtils.getNearbyMobs(event.getBlock().getLocation(), 62.0)) {
				Boss boss = mBosses.get(m.getUniqueId());
				if (boss != null) {
					boss.nearbyBlockPlace(event);
				}
			}
		}
	}

	// EntityExplodeEvent is used by various spells like SpellBlockBreak to conditionally destroy blocks.
	// We don't want those to trigger death events though. So we listen to the ExplosionPrimeEvent event
	// which precedes every real creeper explosion and only handle explosions after a prime event.
	// Handling the death in the prime event itself doesn't quite work, as the creeper is still alive and
	// will explode after the event, damaging any mobs the death handler spawned for example.
	// Delaying by a tick doesn't work either, as the creeper will be discarded just after the explosion.
	private @Nullable UUID mLastPrimedCreeperId = null;

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void explosionPrimeEvent(ExplosionPrimeEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof Creeper creeper) {
			mLastPrimedCreeperId = creeper.getUniqueId();
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void entityExplodeEvent(EntityExplodeEvent event) {
		Entity entity = event.getEntity();
		if (entity.getUniqueId().equals(mLastPrimedCreeperId)) {
			Boss boss = mBosses.remove(entity.getUniqueId());
			if (boss != null) {
				boss.death(null);
				unload(boss, false, BossAbilityGroup.UnloadReason.DEATH);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void projectileLaunchEvent(ProjectileLaunchEvent event) {
		Projectile proj = event.getEntity();
		ProjectileSource shooter = proj.getShooter();
		if (shooter instanceof LivingEntity) {
			Boss boss = mBosses.get(((LivingEntity) shooter).getUniqueId());
			if (boss != null) {
				// May cancel the event
				boss.bossLaunchedProjectile(event);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void projectileHitEvent(ProjectileHitEvent event) {
		Projectile proj = event.getEntity();
		ProjectileSource shooter = proj.getShooter();
		if (shooter instanceof LivingEntity livingShooter) {
			Boss boss = mBosses.get(livingShooter.getUniqueId());
			if (boss != null) {
				boss.bossProjectileHit(event);
			}
		}
		if (event.getHitEntity() != null && event.getHitEntity() instanceof LivingEntity hit) {
			Boss boss = mBosses.get(hit.getUniqueId());
			if (boss != null) {
				boss.bossHitByProjectile(event);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void areaEffectCloudApplyEvent(AreaEffectCloudApplyEvent event) {
		// Make a copy, so it can be iterated while bosses modify the actual list
		for (LivingEntity entity : new ArrayList<>(event.getAffectedEntities())) {
			Boss boss = mBosses.get(entity.getUniqueId());
			if (boss != null) {
				boss.areaEffectAppliedToBoss(event);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void potionSplashEvent(PotionSplashEvent event) {
		// Make a copy, so it can be iterated while bosses modify the actual list
		for (LivingEntity entity : new ArrayList<>(event.getAffectedEntities())) {
			Boss boss = mBosses.get(entity.getUniqueId());
			if (boss != null) {
				boss.splashPotionAppliedToBoss(event);
			}
		}

		if (event.getEntity().getShooter() instanceof LivingEntity le) {
			Boss boss = mBosses.get(le.getUniqueId());
			if (boss != null) {
				boss.bossSplashPotion(event);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void entityPotionEffectEvent(EntityPotionEffectEvent event) {
		Boss boss = mBosses.get(event.getEntity().getUniqueId());
		if (boss != null) {
			boss.entityPotionEffectEvent(event);
		}
	}

	@SuppressWarnings("unchecked")
	public @Nullable <T extends BossAbilityGroup> T getBoss(Entity entity, Class<T> cls) {
		Boss boss = mBosses.get(entity.getUniqueId());
		if (boss != null) {
			for (BossAbilityGroup ability : boss.getAbilities()) {
				if (cls.isInstance(ability)) {
					return (T) ability;
				}
			}
		}

		return null;
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onHurt(DamageEvent event) {
		LivingEntity damagee = event.getDamagee();
		Entity damager = event.getDamager();
		LivingEntity source = event.getSource();

		Boss boss = mBosses.get(damagee.getUniqueId());
		if (boss != null) {
			// May cancel the event
			boss.onHurt(event);
			if (damager != null) {
				boss.onHurtByEntity(event, damager);
				if (source != null) {
					boss.onHurtByEntityWithSource(event, damager, source);
				}
			}
			boss.setLastHitBy(source);
		}

		Entity vehicle = damagee.getVehicle();
		if (vehicle instanceof LivingEntity le) {
			Boss mountBoss = mBosses.get(le.getUniqueId());
			if (mountBoss != null) {
				mountBoss.onPassengerHurt(event);
			}
		}

		for (Entity passenger : damagee.getPassengers()) {
			if (passenger instanceof LivingEntity le) {
				Boss mountBoss = mBosses.get(le.getUniqueId());
				if (mountBoss != null) {
					mountBoss.onMountHurt(event);
				}
			}
		}

		if (boss != null && event.getType() != DamageEvent.DamageType.TRUE) {
			for (BossAbilityGroup ability : boss.getAbilities()) {
				BossBarManager bossBar = ability.getBossBar();
				if (bossBar == null || !bossBar.capsDamage()) {
					continue;
				}
				bossBar.getNextHealthThreshold().ifPresent(nextHpPercent -> {
					// Min 1 to make sure we actually go below the threshold but don't kill the boss
					double setHealth = nextHpPercent * EntityUtils.getMaxHealth(damagee) / 100;
					double health = damagee.getHealth();
					if (health - event.getFinalDamage(false) >= setHealth) {
						return;
					}
					event.setDamageCap(health - setHealth + 1); // Since we are on HIGHEST, hopefully this will affect nothing other than the actual damage done
					MMLog.debug(() -> "Because of remaining BossHealthAction at " + nextHpPercent + "% health on entity " + MessagingUtils.plainText(damagee.name()) + ", reduced damage to " + (health - setHealth + 1) + ".");
				});
			}
		}
	}

	// Must be before player items and abilities, which use priority HIGH
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onDamage(DamageEvent event) {
		LivingEntity damagee = event.getDamagee();
		LivingEntity source = event.getSource();
		if (source != null) {
			Boss boss = mBosses.get(source.getUniqueId());
			if (boss != null) {
				// May cancel the event
				boss.onDamage(event, damagee);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void spellCastEvent(SpellCastEvent event) {
		LivingEntity boss = event.getBoss();
		Boss b = mBosses.get(boss.getUniqueId());
		if (b != null && !EntityUtils.isSilenced(boss)) {
			b.bossCastAbility(event);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void entityPathfindEvent(EntityPathfindEvent event) {
		if (event.getEntity() instanceof Mob entity) {

			Boss boss = mBosses.get(entity.getUniqueId());
			if (boss != null) {
				boss.bossPathfind(event);
			}
		}
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void entityTargetEvent(EntityTargetEvent event) {
		if (event.getEntity() instanceof Mob entity) {

			Boss boss = mBosses.get(entity.getUniqueId());
			if (boss != null) {
				boss.bossChangedTarget(event);
			}
		}
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void slimeSplitEvent(SlimeSplitEvent event) {
		if (event.getEntity().getScoreboardTags().contains("boss_nosplit")) {
			/*
			 * This annoying special-case boss won't work with the normal system because
			 * the Boss that needs to be matched unloads before this event gets called
			 */
			event.setCancelled(true);
		}
	}

	/* Not actually an event handler - must be called by EntityUtils applyStun() */
	/* TODO: Probably make this an actual event? */
	public void entityStunned(Entity entity) {
		Boss boss = mBosses.get(entity.getUniqueId());
		if (boss != null) {
			boss.bossStunned();
		}
	}

	/* Not actually an event handler - must be called by EntityUtils applySilence() */
	/* TODO: Probably make this an actual event? */
	public void entitySilenced(Entity entity) {
		Boss boss = mBosses.get(entity.getUniqueId());
		if (boss != null) {
			boss.bossSilenced();
		}
	}

	public void entityKnockedAway(Entity entity, float speed) {
		Boss boss = mBosses.get(entity.getUniqueId());
		if (boss != null) {
			boss.bossKnockedAway(speed);
		}
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void playerDeathEvent(PlayerDeathEvent event) {
		Player player = event.getEntity();
		if (player.hasMetadata(WinterSnowmanEventBoss.deathMetakey)) {
			Entity snowman = Bukkit.getEntity(UUID.fromString(player.getMetadata(WinterSnowmanEventBoss.deathMetakey).get(0).asString()));
			Component snowmanName = snowman != null ? snowman.customName() : null;
			Component deathMessage = Component.text("")
				.append(Component.selector(player.getName()))
				.append(Component.text(" was snowballed by "))
				.append(snowmanName != null ? snowmanName : Component.text("a snowman"));
			event.deathMessage(deathMessage);
			player.removeMetadata(WinterSnowmanEventBoss.deathMetakey, mPlugin);
		}

		if (mNearbyPlayerDeathEnabled) {
			/* For performance reasons this check is only enabled when there is a loaded
			 * boss that is using this feature
			 */
			for (LivingEntity m : EntityUtils.getNearbyMobs(player.getLocation(), mMaximumPlayerDeathRange)) {
				Boss boss = mBosses.get(m.getUniqueId());
				if (boss != null) {
					boss.nearbyPlayerDeath(event);
				}
			}
		}
	}

	/* Another weird one - used for exorcism potion */
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void lingeringPotionSplashEvent(LingeringPotionSplashEvent event) {
		if (event.getEntityType() == EntityType.SPLASH_POTION) {
			ThrownPotion potEntity = event.getEntity();
			ItemStack potItem = potEntity.getItem();
			if (potItem.getType() == Material.LINGERING_POTION) {
				if (InventoryUtils.testForItemWithLore(potItem, "Exorcism")) {
					AreaEffectCloud cloud = event.getAreaEffectCloud();
					cloud.setMetadata("MonumentaBossesGrayExorcism", new FixedMetadataValue(mPlugin, 1));
					cloud.setRadius(6.5f);
					cloud.setDurationOnUse(0);
					cloud.setRadiusOnUse(0);
					cloud.setRadiusPerTick(-0.004f);
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void playerLeashEntityEvent(PlayerLeashEntityEvent event) {
		if (mBosses.get(event.getEntity().getUniqueId()) != null) {
			event.setCancelled(true);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void customEffectAppliedToBoss(CustomEffectApplyEvent event) {
		Boss boss = mBosses.get(event.getEntity().getUniqueId());

		if (boss != null) {
			boss.customEffectAppliedToBoss(event);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void bossHemorrhaged(HemorrhageEvent event) {
		Boss boss = mBosses.get(event.getMob().getUniqueId());

		if (boss != null) {
			boss.bossHemorrhaged(event);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void bossGlowed(EntityGlowEvent event) {
		Boss boss = mBosses.get(event.getEntity().getUniqueId());
		if (boss != null) {
			boss.bossGlowed(event);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void bossExploded(EntityExplodeEvent event) {
		Boss boss = mBosses.get(event.getEntity().getUniqueId());

		if (boss != null) {
			boss.bossExploded(event);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void bossKnockedBackEntity(EntityKnockbackByEntityEvent event) {
		Boss boss = mBosses.get(event.getHitBy().getUniqueId());
		if (boss != null) {
			boss.bossKnockedBackEntity(event);
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void vexSummoned(CreatureSpawnEvent event) {
		if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.SPELL && event.getEntity() instanceof Vex vex) {
			Mob summoner = vex.getSummoner();
			if (summoner != null) {
				Boss boss = mBosses.get(summoner.getUniqueId());
				if (boss != null) {
					boss.bossSummonedVex(event, vex);
				}
			}
		}
	}

	// Only acts on fire applied by the plugin, called in EntityUtils
	public void bossIgnited(Entity entity, int ticks, @Nullable Entity applier) {
		Boss boss = mBosses.get(entity.getUniqueId());

		if (boss != null) {
			boss.bossIgnited(ticks, applier);
		}
	}

	/********************************************************************************
	 * Static public methods
	 *******************************************************************************/

	public static BossManager getInstance() {
		if (INSTANCE == null) {
			throw new RuntimeException("BossManager used before it was loaded");
		}
		return INSTANCE;
	}

	/********************************************************************************
	 * Public Methods
	 *******************************************************************************/

	public List<BossAbilityGroup> getAbilities(Entity entity) {
		Boss boss = mBosses.get(entity.getUniqueId());
		if (boss != null) {
			return boss.getAbilities();
		}
		return Collections.emptyList();
	}

	/*
	 * Every way to unload a boss needs to bounce through this function to ensure
	 * state is updated correctly!
	 */
	public void unload(Boss boss, boolean shuttingDown, BossAbilityGroup.UnloadReason unloadReason) {
		if (!shuttingDown) {
			checkDisablePerformanceEvents(boss);
		}
		boss.unload(shuttingDown, unloadReason);
	}

	public void unload(LivingEntity entity, boolean shuttingDown, BossAbilityGroup.UnloadReason unloadReason) {
		Boss boss = mBosses.remove(entity.getUniqueId());
		if (boss != null) {
			unload(boss, shuttingDown, unloadReason);
		}
		ShowMyDpsCommand.onUnload(entity);
	}

	public void unloadAll() {
		for (Map.Entry<UUID, Boss> entry : mBosses.entrySet()) {
			unload(entry.getValue(), true, BossAbilityGroup.UnloadReason.SHUTTING_DOWN);
		}
		mBosses.clear();
	}

	public void removeAbility(LivingEntity entity, String identityTag) {
		Boss boss = mBosses.get(entity.getUniqueId());
		if (boss != null) {
			boss.removeAbility(identityTag);
		}
	}

	public void stopTrackingBoss(LivingEntity boss) {
		Boss removedBoss = mBosses.remove(boss.getUniqueId());
		if (removedBoss != null) {
			removedBoss.clearAbilities();
		}
	}

	public static void createBoss(@Nullable CommandSender sender, LivingEntity targetEntity, String requestedTag) throws Exception {
		if (INSTANCE == null) {
			throw new Exception("BossManager is not loaded");
		}

		StatelessBossConstructor stateless = mStatelessBosses.get(requestedTag);
		if (stateless != null) {
			BossAbilityGroup bossAbilityGroup = stateless.construct(INSTANCE.mPlugin, targetEntity);
			if (bossAbilityGroup == null) {
				if (sender != null) {
					sender.sendMessage("Could not give '" + requestedTag + "' to mob!");
				}
				return;
			}
			INSTANCE.createBossInternal(targetEntity, bossAbilityGroup);
			if (sender != null) {
				sender.sendMessage("Successfully gave '" + requestedTag + "' to mob");
			}
		} else {
			if (mStatefulBosses.get(requestedTag) != null) {
				if (sender != null) {
					sender.sendMessage(Component.text("There is a boss with the tag '", NamedTextColor.GOLD)
						.append(Component.text(requestedTag, NamedTextColor.GREEN))
						.append(Component.text("' but it requires positional arguments", NamedTextColor.GOLD)));
					sender.sendMessage(Component.text("Try again with some ending location coordinates", NamedTextColor.GOLD));
				}
			} else {
				if (sender != null) {
					sender.sendMessage(Component.text("No boss found with the tag '" + requestedTag + "'", NamedTextColor.RED));
				}
			}
		}
	}

	public static void createBoss(@Nullable CommandSender sender, LivingEntity targetEntity, String requestedTag, Location endLoc) throws Exception {
		if (INSTANCE == null) {
			throw new Exception("BossManager is not loaded");
		}

		StatefulBossConstructor stateful = mStatefulBosses.get(requestedTag);
		if (stateful != null) {
			BossAbilityGroup bossAbilityGroup = stateful.construct(INSTANCE.mPlugin, targetEntity, targetEntity.getLocation(), endLoc);
			if (bossAbilityGroup == null) {
				if (sender != null) {
					sender.sendMessage("Could not give '" + requestedTag + "' to mob!");
				}
				return;
			}
			INSTANCE.createBossInternal(targetEntity, bossAbilityGroup);
			if (sender != null) {
				sender.sendMessage("Successfully gave '" + requestedTag + "' to mob");
			}
		} else {
			if (mStatelessBosses.get(requestedTag) != null) {
				if (sender != null) {
					sender.sendMessage(Component.text("There is a boss with the tag '", NamedTextColor.GOLD)
						.append(Component.text(requestedTag, NamedTextColor.GREEN))
						.append(Component.text("' but it does not take positional arguments", NamedTextColor.GOLD)));
					sender.sendMessage(Component.text("Try again without the coordinates", NamedTextColor.GOLD));
				}
			} else {
				if (sender != null) {
					sender.sendMessage(Component.text("No boss found with the tag '" + requestedTag + "'", NamedTextColor.RED));
				}
			}
		}
	}

	/* Machine-readable list */
	public static Set<String> listBosses() {
		Set<String> allBossTags = new HashSet<>(mStatelessBosses.keySet());
		allBossTags.addAll(mStatefulBosses.keySet());
		return allBossTags;
	}

	/* Machine-readable list */
	public static Set<String> getStatelessBossNames() {
		return mStatelessBosses.keySet();
	}

	/********************************************************************************
	 * Private Methods
	 *******************************************************************************/

	/*
	 * This function should be called whenever an ability is loaded to enable events
	 * that are more performance sensitive (if applicable)
	 */
	private void checkEnablePerformanceEvents(BossAbilityGroup ability) {
		if (ability.hasNearbyEntityDeathTrigger()) {
			mNearbyEntityDeathEnabled = true;
		}

		if (ability.hasNearbyBlockBreakTrigger()) {
			mNearbyBlockBreakEnabled = true;
		}

		if (ability.hasNearbyBlockPlaceTrigger()) {
			mNearbyBlockPlaceEnabled = true;
		}

		if (ability.hasNearbyPlayerDeathTrigger()) {
			mNearbyPlayerDeathEnabled = true;
		}

		if (ability.hasNearbyEntityHurtTrigger()) {
			mNearbyEntityHurtEnabled = true;
		}

		if (ability.nearbyEntityDeathMaxRange() > mMaximumEntityDeathRange) {
			mMaximumEntityDeathRange = ability.nearbyEntityDeathMaxRange();
		}

		if (ability.maxPlayerDeathRange() > mMaximumPlayerDeathRange) {
			mMaximumPlayerDeathRange = ability.maxPlayerDeathRange();
		}

		if (ability.nearbyEntityHurtMaxRange() > mMaximumEntityHurtRange) {
			mMaximumEntityHurtRange = ability.nearbyEntityHurtMaxRange();
		}
	}

	/*
	 * This function should be called whenever a boss is unloaded to disable events
	 * that are more performance sensitive (if applicable)
	 */
	private void checkDisablePerformanceEvents(Boss boss) {
		if (boss.hasNearbyEntityDeathTrigger()) {
			if (!mNearbyEntityDeathEnabled) {
				MMLog.warning("Unloaded Boss with hasNearbyEntityDeathTrigger but feature was not enabled. Definitely a bug!");
			}

			/*
			 * This boss was at least contributing to keeping this feature enabled
			 *
			 * Need to check all other loaded bosses to see if it still needs to be enabled
			 */
			if (mBosses.values().stream().noneMatch(Boss::hasNearbyEntityDeathTrigger)) {
				mNearbyEntityDeathEnabled = false;
			}
			mMaximumEntityDeathRange = mBosses.values().stream()
				.map(b -> b.getAbilities().stream()
					.map(BossAbilityGroup::nearbyEntityDeathMaxRange)
					.max(java.util.Comparator.naturalOrder())
					.orElse(DEFAULT_MAXIMUM_ENTITY_DEATH_RANGE))
				.max(java.util.Comparator.naturalOrder())
				.orElse(DEFAULT_MAXIMUM_ENTITY_DEATH_RANGE);
		}

		if (boss.hasNearbyBlockBreakTrigger()) {
			if (!mNearbyBlockBreakEnabled) {
				MMLog.warning("Unloaded Boss with hasNearbyBlockBreakTrigger but feature was not enabled. Definitely a bug!");
			}

			/*
			 * This boss was at least contributing to keeping this feature enabled
			 *
			 * Need to check all other loaded bosses to see if it still needs to be enabled
			 */
			if (mBosses.values().stream().noneMatch(Boss::hasNearbyBlockBreakTrigger)) {
				mNearbyBlockBreakEnabled = false;
			}
		}

		if (boss.hasNearbyBlockPlaceTrigger()) {
			if (!mNearbyBlockPlaceEnabled) {
				MMLog.warning("Unloaded Boss with hasNearbyBlockPlaceTrigger but feature was not enabled. Definitely a bug!");
			}

			/*
			 * This boss was at least contributing to keeping this feature enabled
			 *
			 * Need to check all other loaded bosses to see if it still needs to be enabled
			 */
			if (mBosses.values().stream().noneMatch(Boss::hasNearbyBlockPlaceTrigger)) {
				mNearbyBlockPlaceEnabled = false;
			}
		}

		if (boss.hasNearbyPlayerDeathTrigger()) {
			if (!mNearbyPlayerDeathEnabled) {
				MMLog.warning("Unloaded Boss with hasNearbyPlayerDeathTrigger but feature was not enabled. Definitely a bug!");
			}

			/*
			 * This boss was at least contributing to keeping this feature enabled
			 *
			 * Need to check all other loaded bosses to see if it still needs to be enabled
			 */
			if (mBosses.values().stream().noneMatch(Boss::hasNearbyPlayerDeathTrigger)) {
				mNearbyPlayerDeathEnabled = false;
			}
			mMaximumPlayerDeathRange = mBosses.values().stream()
				.map(b -> b.getAbilities().stream()
					.map(BossAbilityGroup::maxPlayerDeathRange)
					.max(java.util.Comparator.naturalOrder())
					.orElse(DEFAULT_MAXIMUM_PLAYER_DEATH_RANGE))
				.max(java.util.Comparator.naturalOrder())
				.orElse(DEFAULT_MAXIMUM_PLAYER_DEATH_RANGE);
		}

		if (boss.hasNearbyEntityHurtTrigger()) {
			if (!mNearbyEntityHurtEnabled) {
				MMLog.warning("Unloaded Boss with hasNearbyEntityHurtTrigger but feature was not enabled. Definitely a bug!");
			}

			/*
			 * This boss was at least contributing to keeping this feature enabled
			 *
			 * Need to check all other loaded bosses to see if it still needs to be enabled
			 */
			if (mBosses.values().stream().noneMatch(Boss::hasNearbyEntityHurtTrigger)) {
				mNearbyEntityHurtEnabled = false;
			}
			mMaximumEntityHurtRange = mBosses.values().stream()
				.map(b -> b.getAbilities().stream()
					.map(BossAbilityGroup::nearbyEntityHurtMaxRange)
					.max(java.util.Comparator.naturalOrder())
					.orElse(DEFAULT_MAXIMUM_ENTITY_HURT_RANGE))
				.max(java.util.Comparator.naturalOrder())
				.orElse(DEFAULT_MAXIMUM_ENTITY_HURT_RANGE);
		}
	}

	public void createBossInternal(LivingEntity targetEntity, BossAbilityGroup ability) {
		/* Set up boss health / armor / etc */
		ability.init();
		/* Save ability data to boss */
		ability.saveData();

		checkEnablePerformanceEvents(ability);

		Boss boss = mBosses.get(targetEntity.getUniqueId());
		if (boss == null) {
			boss = new Boss(mPlugin, ability);
		} else {
			boss.add(ability);
		}

		mBosses.put(targetEntity.getUniqueId(), boss);
	}

	private void processEntity(LivingEntity entity) {
		if (ServerProperties.isBossProcessingDisabled()) {
			// Crash recovery property
			return;
		}

		if (mBosses.containsKey(entity.getUniqueId())) {
			// already loaded
			return;
		}

		Set<String> tags = entity.getScoreboardTags();

		if (!tags.isEmpty()) {
			Boss boss = null;
			/*
			 * Note - it is important to make a copy here to avoid concurrent modification exception
			 * which happens while iterating and the boss constructor changes the tags on the mob
			 */
			for (String tag : new ArrayList<>(tags)) {
				BossDeserializer deserializer = mBossDeserializers.get(tag);
				if (deserializer != null) {
					BossAbilityGroup ability;
					try {
						ability = deserializer.deserialize(mPlugin, entity);
						if (ability == null) {
							continue;
						}
					} catch (Exception ex) {
						MMLog.severe("Failed to load boss!", ex);
						continue;
					}

					checkEnablePerformanceEvents(ability);

					if (boss == null) {
						boss = new Boss(mPlugin, ability);
						mBosses.put(entity.getUniqueId(), boss);
					} else {
						boss.add(ability);
					}
				}
			}
		}
	}

	public void sendBossDebugInfo(CommandSender sender) {
		sender.sendMessage("");
		sender.sendMessage("Total number of loaded bosses: " + mBosses.size());
		sender.sendMessage("mNearbyEntityDeathEnabled: " + mNearbyEntityDeathEnabled);
		sender.sendMessage("mNearbyBlockBreakEnabled: " + mNearbyBlockBreakEnabled);
		sender.sendMessage("mNearbyBlockPlaceEnabled: " + mNearbyBlockPlaceEnabled);
		sender.sendMessage("mNearbyPlayerDeathEnabled: " + mNearbyPlayerDeathEnabled);
		sender.sendMessage("mNearbyEntityHurtEnabled: " + mNearbyEntityHurtEnabled);

		Map<String, Integer> bossCounts = new HashMap<>();
		for (Boss boss : mBosses.values()) {
			String tags = String.join(" ", boss.getIdentityTags());
			Integer count = bossCounts.get(tags);
			if (count == null) {
				count = 1;
			} else {
				count += 1;
			}
			bossCounts.put(tags, count);
		}

		List<Map.Entry<String, Integer>> list = new ArrayList<>(bossCounts.entrySet());
		list.sort(Map.Entry.comparingByValue());

		for (Map.Entry<String, Integer> entry : list) {
			sender.sendMessage("  " + entry.getKey() + ": " + entry.getValue());
		}
	}

	public void manuallyRegisterBoss(LivingEntity entity, BossAbilityGroup ability) {
		checkEnablePerformanceEvents(ability);

		Boss boss = mBosses.get(entity.getUniqueId());
		if (boss == null) {
			boss = new Boss(mPlugin, ability);
			mBosses.put(entity.getUniqueId(), boss);
		} else {
			boss.add(ability);
		}
	}

}
