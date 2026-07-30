package com.playmonumenta.plugins;

import com.google.common.base.Preconditions;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.playmonumenta.plugins.abilities.AbilityHotbar;
import com.playmonumenta.plugins.abilities.AbilityManager;
import com.playmonumenta.plugins.bosses.BossManager;
import com.playmonumenta.plugins.bosses.TemporaryBlockChangeManager;
import com.playmonumenta.plugins.bosses.bosses.bluestrike.BlueStrikeDaggerCraftingBoss;
import com.playmonumenta.plugins.bosses.bosses.sirius.SiriusNPCBoss;
import com.playmonumenta.plugins.bosses.spells.SpellDetectionCircle;
import com.playmonumenta.plugins.chunk.ChunkManager;
import com.playmonumenta.plugins.classes.PlayerClass;
import com.playmonumenta.plugins.commands.*;
import com.playmonumenta.plugins.commands.experiencinator.ExperiencinatorCommand;
import com.playmonumenta.plugins.cosmetics.CosmeticsCommand;
import com.playmonumenta.plugins.cosmetics.CosmeticsManager;
import com.playmonumenta.plugins.cosmetics.VanityManager;
import com.playmonumenta.plugins.custominventories.CustomInventoryCommands;
import com.playmonumenta.plugins.delves.DelvesCommands;
import com.playmonumenta.plugins.delves.DelvesManager;
import com.playmonumenta.plugins.depths.DepthsCommand;
import com.playmonumenta.plugins.depths.DepthsListener;
import com.playmonumenta.plugins.depths.DepthsManager;
import com.playmonumenta.plugins.depths.DepthsSkillsAPI;
import com.playmonumenta.plugins.depths.DepthsUtils;
import com.playmonumenta.plugins.depths.charmfactory.CharmEffects;
import com.playmonumenta.plugins.depths.guis.DepthsGUICommands;
import com.playmonumenta.plugins.discoveries.DiscoveryManager;
import com.playmonumenta.plugins.effects.EffectManager;
import com.playmonumenta.plugins.explosions.ExplosionManager;
import com.playmonumenta.plugins.fishing.FishingCombatManager;
import com.playmonumenta.plugins.fishing.FishingManager;
import com.playmonumenta.plugins.gallery.GalleryCommands;
import com.playmonumenta.plugins.gallery.GalleryManager;
import com.playmonumenta.plugins.guis.lib.FloweyGuiListener;
import com.playmonumenta.plugins.hexfall.HexfallListener;
import com.playmonumenta.plugins.hunts.HuntsCommand;
import com.playmonumenta.plugins.hunts.HuntsManager;
import com.playmonumenta.plugins.infinitytower.TowerCommands;
import com.playmonumenta.plugins.infinitytower.TowerManager;
import com.playmonumenta.plugins.integrations.ChestSortIntegration;
import com.playmonumenta.plugins.integrations.CoreProtectIntegration;
import com.playmonumenta.plugins.integrations.LibraryOfSoulsIntegration;
import com.playmonumenta.plugins.integrations.MonumentaNetworkChatIntegration;
import com.playmonumenta.plugins.integrations.MonumentaNetworkRelayIntegration;
import com.playmonumenta.plugins.integrations.MonumentaRedisSyncIntegration;
import com.playmonumenta.plugins.integrations.PlaceholderAPIIntegration;
import com.playmonumenta.plugins.integrations.PremiumVanishIntegration;
import com.playmonumenta.plugins.integrations.TABIntegration;
import com.playmonumenta.plugins.integrations.luckperms.GuildPlotUtils;
import com.playmonumenta.plugins.integrations.luckperms.LuckPermsIntegration;
import com.playmonumenta.plugins.integrations.luckperms.LuckPermsIntegration.GroupChildrenAndMembers;
import com.playmonumenta.plugins.integrations.luckperms.listeners.GuildPermissions;
import com.playmonumenta.plugins.integrations.luckperms.listeners.Lockdown;
import com.playmonumenta.plugins.integrations.monumentanetworkrelay.BroadcastedEvents;
import com.playmonumenta.plugins.inventories.AnvilFixInInventory;
import com.playmonumenta.plugins.inventories.CharmBagManager;
import com.playmonumenta.plugins.inventories.CustomContainerItemManager;
import com.playmonumenta.plugins.inventories.LootChestsInInventory;
import com.playmonumenta.plugins.inventories.PlayerInventoryView;
import com.playmonumenta.plugins.inventories.SharedVaultManager;
import com.playmonumenta.plugins.inventories.ShulkerInventoryManager;
import com.playmonumenta.plugins.inventories.WalletManager;
import com.playmonumenta.plugins.itemstats.ItemStatManager;
import com.playmonumenta.plugins.itemstats.abilities.CharmManager;
import com.playmonumenta.plugins.itemstats.infusions.StatTrackManager;
import com.playmonumenta.plugins.itemupdater.ItemUpdateManager;
import com.playmonumenta.plugins.listeners.*;
import com.playmonumenta.plugins.mail.MailMan;
import com.playmonumenta.plugins.managers.DataCollectionManager;
import com.playmonumenta.plugins.managers.DaylightManager;
import com.playmonumenta.plugins.managers.DoubleJumpManager;
import com.playmonumenta.plugins.managers.LoadoutManager;
import com.playmonumenta.plugins.managers.LootboxManager;
import com.playmonumenta.plugins.managers.PlayerSkinManager;
import com.playmonumenta.plugins.managers.PlayerTitleManager;
import com.playmonumenta.plugins.managers.PlaylistManager;
import com.playmonumenta.plugins.managers.SmartFurnaceManager;
import com.playmonumenta.plugins.managers.TimeWarpManager;
import com.playmonumenta.plugins.managers.UsernameManager;
import com.playmonumenta.plugins.managers.travelanchor.TravelAnchorCommands;
import com.playmonumenta.plugins.managers.travelanchor.TravelAnchorManager;
import com.playmonumenta.plugins.market.MarketCommands;
import com.playmonumenta.plugins.market.MarketListener;
import com.playmonumenta.plugins.market.MarketManager;
import com.playmonumenta.plugins.minigames.chess.ChessManager;
import com.playmonumenta.plugins.minigames.pzero.PzeroManager;
import com.playmonumenta.plugins.mmquest.commands.MMQuest;
import com.playmonumenta.plugins.network.ClientModHandler;
import com.playmonumenta.plugins.network.HttpManager;
import com.playmonumenta.plugins.nodeplanner.NodePlanner;
import com.playmonumenta.plugins.overrides.ItemOverrides;
import com.playmonumenta.plugins.parrots.ParrotManager;
import com.playmonumenta.plugins.particle.ParticleManager;
import com.playmonumenta.plugins.player.PlayerSaturationTracker;
import com.playmonumenta.plugins.player.activity.ActivityManager;
import com.playmonumenta.plugins.plots.AnimalLimits;
import com.playmonumenta.plugins.plots.PlotCommand;
import com.playmonumenta.plugins.plots.PlotManager;
import com.playmonumenta.plugins.plots.ShopManager;
import com.playmonumenta.plugins.poi.POICommands;
import com.playmonumenta.plugins.poi.POIManager;
import com.playmonumenta.plugins.portals.PortalManager;
import com.playmonumenta.plugins.potion.PotionManager;
import com.playmonumenta.plugins.protocollib.CursedListener;
import com.playmonumenta.plugins.protocollib.ProtocolLibIntegration;
import com.playmonumenta.plugins.rush.RushCommands;
import com.playmonumenta.plugins.rush.RushManager;
import com.playmonumenta.plugins.seasonalevents.SeasonalEventCommand;
import com.playmonumenta.plugins.seasonalevents.SeasonalEventListener;
import com.playmonumenta.plugins.seasonalevents.SeasonalEventManager;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import com.playmonumenta.plugins.server.reset.DailyReset;
import com.playmonumenta.plugins.social.BlockCommand;
import com.playmonumenta.plugins.social.FriendCommand;
import com.playmonumenta.plugins.social.SocialManager;
import com.playmonumenta.plugins.spawners.SpawnerVisualisation;
import com.playmonumenta.plugins.timers.CooldownTimers;
import com.playmonumenta.plugins.timers.ProjectileEffectTimers;
import com.playmonumenta.plugins.timers.ShowMarkerTimer;
import com.playmonumenta.plugins.tracking.TrackingManager;
import com.playmonumenta.plugins.utils.FileUtils;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.plugins.utils.MetadataUtils;
import com.playmonumenta.plugins.utils.NmsUtils;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import com.playmonumenta.plugins.utils.SignUtils;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitWorker;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.jetbrains.annotations.Nullable;

public class Plugin extends JavaPlugin {
	public static final boolean IS_PLAY_SERVER;
	public static final boolean ENABLE_TIME_WARP;

	static {
		/*
		 * Reads the environment variable MONUMENTA_IS_PLAY to determine if this is the build or play server
		 * If environment variable is not set or 0, build server. If set and nonzero, play server.
		 * This is stored into the scoreboard '$IsPlay const' in the onEnable() event
		 */
		String envIsPlay = System.getenv("MONUMENTA_IS_PLAY");
		if (envIsPlay == null || envIsPlay.isEmpty()) {
			IS_PLAY_SERVER = false;
		} else {
			boolean val;
			try {
				val = Integer.parseInt(envIsPlay) != 0;
			} catch (Exception ex) {
				val = false;
			}
			IS_PLAY_SERVER = val;
		}

		/*
		 * Reads the environment variable MONUMENTA_ENABLE_TIME_WARP to determine if /timewarp is allowed
		 * If environment variable is not set or 0, disabled. If set and nonzero, enabled.
		 */
		String envEnableTimeWarp = System.getenv("MONUMENTA_ENABLE_TIME_WARP");
		if (envEnableTimeWarp == null || envEnableTimeWarp.isEmpty()) {
			ENABLE_TIME_WARP = false;
		} else {
			boolean val;
			try {
				val = Integer.parseInt(envEnableTimeWarp) != 0;
			} catch (Exception ex) {
				val = false;
			}
			ENABLE_TIME_WARP = val;
		}
	}

	public CooldownTimers mTimers;
	public ProjectileEffectTimers mProjectileEffectTimers;

	public JunkItemListener mJunkItemsListener;
	public ItemDropListener mItemDropListener;
	public BlockInteractionsListener mBlockInteractionsListener;
	private @Nullable HttpManager mHttpManager = null;
	public TrackingManager mTrackingManager;
	public PotionManager mPotionManager;
	public ActivityManager mActivityManager;
	public AbilityManager mAbilityManager;
	public ShulkerInventoryManager mShulkerInventoryManager;
	public BossManager mBossManager;
	public EffectManager mEffectManager;
	public ParrotManager mParrotManager;
	public ItemStatManager mItemStatManager;
	public ChessManager mChessManager;
	public TowerManager mTowerManager;
	public SignUtils mSignUtils;
	public CharmManager mCharmManager;
	public ItemOverrides mItemOverrides;
	public CosmeticsManager mCosmeticsManager;
	public VanityManager mVanityManager;
	public LoadoutManager mLoadoutManager;
	public DoubleJumpManager mDoubleJumpManager;
	public PlaylistManager mPlaylistManager;
	public PlacedBlocksListener mPlacedBlocksListener;
	public DataCollectionManager mDataCollectionManager;
	public PzeroManager mPzeroManager;
	public ShulkerEquipmentListener mShulkerEquipmentListener;
	public PlayerListener mPlayerListener;
	public GrapplingListener mGrapplingListener;
	public @Nullable AuditListener mAuditListener = null;
	public HuntsManager mHuntsManager;
	public BalanceModeManager mBalanceModeManager;
	public @Nullable ProtocolLibIntegration mProtocolLibIntegration = null;
	public LootingLimiter mLootingLimiter;
	public PlayerSkinManager mPlayerSkinManager;

	// INSTANCE is set if the plugin is properly enabled
	@Nullable
	private static Plugin INSTANCE;

	public static Plugin getInstance() {
		Preconditions.checkState(INSTANCE != null, "instance not initialized yet");
		return INSTANCE;
	}

	@SuppressWarnings("NullAway.Init")
	public Plugin() {
	}

	@Override
	public void onLoad() {
		MMLog.init(getName());
		com.playmonumenta.common.MMLogPaper.registerCommand(MMLog.getLog());

		NmsUtils.loadVersionAdapter(this.getServer().getClass(), getLogger());
		/*
		 * CommandAPI commands which register directly and are usable in functions
		 *
		 * These need to register immediately on load to prevent function loading errors
		 */
		TitleUtilsCommand.register();
		AbsorptionCommand.register();
		AdminNotify.register();
		AttributeModifierCommand.register();
		AuditLogCommand.register();
		BlockCommand.register();
		BlueStrikeDaggerCraftingBoss.register();
		BoatUtilsCommand.register();
		BossDebug.register();
		BossFight.register();
		Bounce.register();
		ChargeUpBarCommand.register(this);
		CharmsCommand.register();
		ClaimRaffle.register(this);
		ClearPortals.register();
		CompareScoresCommand.register();
		ConfirmationGUICommand.register();
		CooldownsCommand.register(this);
		CopyBlightArenaCommand.register();
		CoreProtectLogCommand.register();
		CosmeticsCommand.register(this);
		CustomEffect.register();
		CustomInventoryCommands.register(this);
		DailiesGuiCommand.register();
		DateVersionCommand.register();
		DeathMsg.register();
		DebugInfo.register(this);
		DelvesCommands.register(this);
		DiscoveryCommand.register();
		DungeonAccessCommand.register();
		DungeonsGuiCommand.register();
		Effect.register(this);
		Eggify.register();
		EventCommand.register();
		ExperiencinatorCommand.register();
		ForceCastSpell.register();
		FriendCommand.register();
		GenerateCharms.register();
		GenerateItems.register();
		GetScoreCommand.register();
		GiveSoulbound.register();
		GlowingCommand.register();
		GraveCommand.register();
		HasBadWordCommand.register();
		JingleBells.register();
		KillAtCursorCommand.register();
		Launch.register();
		LecternListener.registerCommand();
		LoadoutManagerCommand.register();
		MailMan.registerCommands();
		MarketCommands.register();
		MMLogCommand.register();
		MMQuest.register(this);
		MonumentaReload.register(this);
		MonumentaTrigger.register();
		NameMCVerify.register(this);
		NBTGlowingCommand.register();
		if (!IS_PLAY_SERVER) {
			NodePlanner.registerCommands();
			BalanceModeManager.register();
		}
		POICommands.register();
		PointToLocCommand.register(this);
		PartialParticleCommand.register();
		ParticleUtilsCommand.register();
		ParticlesCommand.register();
		PersistentDataCommand.register();
		PickLevelAfterAnvils.register();
		Ping.register();
		PlayerCommand.register(this);
		PlayerItemStatsGUICommand.register(this);
		Portal1.register();
		Portal2.register();
		PZeroCommand.register();
		ReAsyncCommand.register(this);
		RedeemVoteRewards.register(this);
		RefreshClass.register(this);
		RegisterTorch.register();
		RemotePunchCommand.register();
		RemoveTags.register();
		RenameItemCommand.register();
		RepairItemCommand.register();
		ReportCommand.register();
		ResetClass.register();
		RestartEmptyCommand.register(this);
		RocketJump.register();
		GUITextures.register();
		RunWithPlaceholdersCommand.register();
		ScanChests.register();
		SeasonalEventCommand.register();
		SendBlockCrackCommand.register();
		SetActivity.register(this);
		SetMasterwork.register();
		SpecialLoreCommand.register();
		ItemOwnershipCommand.register();
		SkillDescription.register(this);
		SkillSummary.register(this);
		ShardSorterCommand.register();
		TargetedLightning.register();
		SimulateLoot.register(this);
		SpawnerCountCommand.register();
		Spawn.register();
		SpawnPointReset.register();
		SpellDetectionCircle.registerCommand(this);
		StatTrackItem.register();
		Stuck.register();
		TeleportAsync.register();
		TeleportByScore.register();
		TellMiniMessage.register();
		TimeWarpCommand.register();
		DataCollectionCommand.register();
		ToggleSwap.register();
		ToggleTrail.register();
		TravelAnchorCommands.register();
		UnsignBook.register();
		UpTimeCommand.register();
		UpdateChestItems.register();
		UpdateHeldItem.register();
		UpdateLocationCommand.register();
		UpdatePlainName.register();
		UpdateStrikeChests.register();
		UsernameManager.register();
		ViewActivity.register();
		VirtualFirmament.register();
		WalletCommand.register();
		CharmBagCommand.register();
		WeaponDash.register();
		WorldNameCommand.register();
		BlockDisplayCommand.register();
		AddSpawnerEffectMarkersCommand.register();
		SiriusNPCBoss.register();
		EffectListCommand.register();
		ScanMobsCommand.register();
		WhatTableCommand.register();
		StatTrackAdd.register();
		PlaySoundsCommand.register();
		CloseInventoryCommand.register();
		HuntsCommand.register(this);
		FunctionCooldownCommand.register();
		RotateCommand.register();
		DamageTraceCommand.register();
		ShowMyDpsCommand.register();
		RedisItemDebugCommand.register();

		try {
			mHttpManager = new HttpManager(this);
		} catch (IOException err) {
			MMLog.severe("HTTP manager failed to start", err);
		}

		ServerProperties.load(this, null);

		/* If this is the plots shard, register /plotaccess functions and enable functionality */
		if (ServerProperties.getShardName().equals("plots")
			|| ServerProperties.getShardName().equals("mobs")
			|| ServerProperties.getShardName().equals("dev1")
			|| ServerProperties.getShardName().equals("dev2")) {
			ShopManager.registerCommands();
		}

		/* Plot commands are valid on all shards */
		PlotCommand.register();

		// Some of these commands need ServerProperties to be loaded
		// in order to know whether this is build shard
		ItemStatCommands.registerAttrCommand();
		ItemStatCommands.registerCharmCommand();
		ItemStatCommands.registerColorCommand();
		ItemStatCommands.registerConsumeCommand();
		ItemStatCommands.registerDelveInfusionTypeCommand();
		ItemStatCommands.registerEnchCommand();
		ItemStatCommands.registerFishCommand();
		ItemStatCommands.registerInfoCommand();
		ItemStatCommands.registerLoreCommand();
		ItemStatCommands.registerNameCommand();
		ItemStatCommands.registerRemoveCommand();
		ItemStatCommands.registerCopyCommand();
		PlayerSkinManagerCommand.register(this);
		CursedListener.register();

		mJunkItemsListener = new JunkItemListener();
		mItemDropListener = new ItemDropListener();
		mBlockInteractionsListener = new BlockInteractionsListener();
	}

	//  Logic that is performed upon enabling the plugin.
	@Override
	public void onEnable() {
		INSTANCE = this;

		TimeWarpManager.load();

		/*
		 * Set the score '$IsPlay const' to indicate whether this is the build (0) or play (1) server
		 * This is sourced from the environment variable MONUMENTA_IS_PLAY in the static init section at load time
		 * This is used by mechanisms to test if this is the build server or the play server, like:
		 * /execute if score $IsPlay const matches 1 run ...
		 */
		Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
		Objective obj = scoreboard.getObjective("const");
		if (obj == null) {
			obj = scoreboard.registerNewObjective("const", Criteria.DUMMY, Component.text("const"));
		}
		obj.getScore("$IsPlay").setScore(IS_PLAY_SERVER ? 1 : 0);
		MMLog.info("Setting $IsPlay const = " + (IS_PLAY_SERVER ? 1 : 0) + " (" + (IS_PLAY_SERVER ? "play" : "build") + " server)");

		ScoreboardUtils.createGlobalTeams();

		PluginManager manager = getServer().getPluginManager();
		mPlayerSkinManager = new PlayerSkinManager(this);

		if (mHttpManager != null) {
			mHttpManager.start();
		}

		mItemOverrides = new ItemOverrides();

		//  Initialize Variables.
		mTimers = new CooldownTimers(this);

		mProjectileEffectTimers = new ProjectileEffectTimers();

		mPotionManager = new PotionManager();
		mTrackingManager = new TrackingManager(this);
		mAbilityManager = new AbilityManager(this);
		mShulkerInventoryManager = new ShulkerInventoryManager(this);
		mBossManager = new BossManager(this);
		mEffectManager = new EffectManager(this);
		mParrotManager = new ParrotManager(this);
		mItemStatManager = new ItemStatManager(this);
		mChessManager = new ChessManager(this);
		mSignUtils = new SignUtils(this);
		mTowerManager = new TowerManager(this);
		mCosmeticsManager = CosmeticsManager.getInstance();
		SeasonalEventManager.enable();
		mActivityManager = new ActivityManager(this);
		mVanityManager = new VanityManager();
		mLoadoutManager = new LoadoutManager();
		mDoubleJumpManager = new DoubleJumpManager();
		mPlaylistManager = new PlaylistManager();
		mDataCollectionManager = new DataCollectionManager();
		mPzeroManager = new PzeroManager();
		mShulkerEquipmentListener = new ShulkerEquipmentListener(this);
		mPlayerListener = new PlayerListener(this);
		mGrapplingListener = new GrapplingListener();
		mHuntsManager = new HuntsManager(this);
		mBalanceModeManager = new BalanceModeManager();
		mPlacedBlocksListener = new PlacedBlocksListener();
		mLootingLimiter = new LootingLimiter();


		new ClientModHandler(this);
		mCharmManager = CharmManager.getInstance();
		new AbilityHotbar(this);

		PlayerSaturationTracker.startTracking(this);

		DailyReset.startTimer(this);

		SpawnerCommand.register();

		RushCommands.register();

		//  Load info.
		reloadMonumentaConfig(null);

		MarketManager.reloadConfig();

		// Chunk loading/unloading helper
		manager.registerEvents(new ChunkManager(this), this);

		// These are both a command and an event listener
		manager.registerEvents(new Spectate(this), this);
		manager.registerEvents(new SpectateBot(this), this);

		/* If this is the plots shard, register /plotaccess functions and enable functionality */
		if (ServerProperties.getShardName().equals("plots")
			|| ServerProperties.getShardName().equals("mobs")
			|| ServerProperties.getShardName().equals("dev1")
			|| ServerProperties.getShardName().equals("dev2")) {
			manager.registerEvents(new ShopManager(), this);
		}

		if (ServerProperties.getShardName().contains("valley")
			|| ServerProperties.getShardName().contains("dev")) {

			//minigames can only be on devshard or valley
			TowerCommands.register(this);
			manager.registerEvents(mChessManager, this);
			manager.registerEvents(mTowerManager, this);
		}

		if (ServerProperties.getShardName().contains("valley")
			|| ServerProperties.getShardName().contains("isles")
			|| ServerProperties.getShardName().contains("dev")) {
			manager.registerEvents(new StructureConqueredListener(this), this);
		}

		if (ServerProperties.getShardName().contains("mobs")) {
			TowerCommands.registerDesign(this);
		}

		if (ServerProperties.getAuditMessagesEnabled()) {
			mAuditListener = new AuditListener();
			manager.registerEvents(mAuditListener, this);
		}
		if (!IS_PLAY_SERVER) {
			manager.registerEvents(NodePlanner.getInstance(), this);
		}
		Location spawn = Bukkit.getWorlds().getFirst().getSpawnLocation();
		manager.registerEvents(new AnimalLimits(), this);
		manager.registerEvents(new ExceptionListener(), this);
		manager.registerEvents(mPlayerListener, this);
		manager.registerEvents(new UsernameManager(), this);
		manager.registerEvents(new SocialManager(), this);
		manager.registerEvents(new PlotManager(), this);
		manager.registerEvents(new MobListener(this), this);
		manager.registerEvents(new EntityListener(this, mAbilityManager), this);
		manager.registerEvents(new VehicleListener(this), this);
		manager.registerEvents(new WorldListener(this), this);
		manager.registerEvents(new ShulkerShortcutListener(this), this);
		manager.registerEvents(mShulkerEquipmentListener, this);
		manager.registerEvents(SmartFurnaceManager.getInstance(), this);
		manager.registerEvents(TravelAnchorManager.getInstance(), this);
		manager.registerEvents(new ExplosionManager(), this);
		manager.registerEvents(new LootboxManager(this), this);
		manager.registerEvents(new PortableEnderListener(), this);
		manager.registerEvents(new PotionConsumeListener(this), this);
		manager.registerEvents(new ZoneListener(), this);
		manager.registerEvents(new TridentListener(), this);
		manager.registerEvents(new CrossbowListener(this), this);
		manager.registerEvents(new FishListener(), this);
		manager.registerEvents(mJunkItemsListener, this);
		manager.registerEvents(mItemDropListener, this);
		manager.registerEvents(mBlockInteractionsListener, this);
		manager.registerEvents(mBossManager, this);
		manager.registerEvents(mEffectManager, this);
		manager.registerEvents(mParrotManager, this);
		manager.registerEvents(new DelvesManager(), this);
		manager.registerEvents(new SpawnerListener(this), this);
		manager.registerEvents(new PlayerInventoryView(), this);
		manager.registerEvents(new AnvilFixInInventory(this), this);
		manager.registerEvents(new LootChestsInInventory(), this);
		manager.registerEvents(new ArrowListener(this), this);
		manager.registerEvents(new GraveListener(this), this);
		manager.registerEvents(new BrewingListener(), this);
		manager.registerEvents(new ItemUpdateManager(this), this);
		manager.registerEvents(new DamageListener(this), this);
		manager.registerEvents(new DroppedItemReplacementListener(), this);
		manager.registerEvents(new RenameOnPlaceListener(), this);
		manager.registerEvents(mItemStatManager, this);
		manager.registerEvents(new StasisListener(), this);
		manager.registerEvents(new TradeListener(), this);
		manager.registerEvents(new WitchListener(this), this);
		manager.registerEvents(new SeasonalEventListener(), this);
		manager.registerEvents(CosmeticsManager.getInstance(), this);
		manager.registerEvents(LootTableManager.INSTANCE, this);
		manager.registerEvents(new CharmListener(this), this);
		manager.registerEvents(new QuiverListener(), this);
		manager.registerEvents(new ToggleTrail(), this);
		manager.registerEvents(mVanityManager, this);
		manager.registerEvents(mLoadoutManager, this);
		manager.registerEvents(mPlaylistManager, this);
		manager.registerEvents(POIManager.getInstance(), this);
		manager.registerEvents(new BrokenEquipmentListener(), this);
		manager.registerEvents(PortalManager.getInstance(), this);
		manager.registerEvents(new InventoryUpdateListener(), this);
		GuildPlotUtils.initialize(spawn);
		WalletManager.initialize(spawn);
		manager.registerEvents(new WalletManager(), this);
		manager.registerEvents(new CharmBagManager(), this);
		manager.registerEvents(new CustomContainerItemManager(), this);
		manager.registerEvents(StatTrackManager.getInstance(), this);
		manager.registerEvents(new PotionBarrelListener(), this);
		manager.registerEvents(new SharedVaultManager(), this);
		manager.registerEvents(TemporaryBlockChangeManager.INSTANCE, this);
		manager.registerEvents(new TorchListener(), this);
		manager.registerEvents(new MarketListener(), this);
		manager.registerEvents(mPzeroManager, this);
		manager.registerEvents(new GuildPermissions(), this);
		manager.registerEvents(new Lockdown(), this);
		manager.registerEvents(new IchorListener(), this);
		manager.registerEvents(new DiscoveryManager(), this);
		manager.registerEvents(mGrapplingListener, this);
		manager.registerEvents(mHuntsManager, this);
		manager.registerEvents(new CelestialGemListener(), this);
		manager.registerEvents(new UnlockEnchantmentListener(), this);
		manager.registerEvents(new WinterListener(), this);
		new SpawnerVisualisation().register();
		manager.registerEvents(MailMan.getInstance(), this);
		manager.registerEvents(new FloweyGuiListener(), this);
		manager.registerEvents(mHuntsManager, this);
		PlayerTitleManager.getInstance().onEnable(this, manager);
		manager.registerEvents(new PlayerSkinManager(this), this);
		manager.registerEvents(mDoubleJumpManager, this);
		manager.registerEvents(new DaylightManager(this), this);
		manager.registerEvents(new LecternListener(), this);

		if (ServerProperties.getDepthsEnabled()) {
			manager.registerEvents(new DepthsListener(), this);
		}

		if (ServerProperties.getShardName().contains("gallery")
			|| ServerProperties.getShardName().startsWith("dev")) {
			GalleryCommands.register();
			manager.registerEvents(new GalleryManager(), this);
		}

		if (ServerProperties.getShardName().contains("ring")
			|| ServerProperties.getShardName().startsWith("dev")) {
			FishingCombatManager fishingCombatManager = new FishingCombatManager();
			manager.registerEvents(fishingCombatManager, this);
			manager.registerEvents(new FishingManager(fishingCombatManager), this);
		}

		if (ServerProperties.getShardName().contains("hexfall")
			|| ServerProperties.getShardName().startsWith("dev")) {
			manager.registerEvents(new HexfallListener(), this);
		}

		if (ServerProperties.getShardName().contains("indigo")
			|| ServerProperties.getShardName().startsWith("dev")) {
			manager.registerEvents(new IndigoListener(), this);
		}

		if (ServerProperties.getShardName().contains("rush")) {
			manager.registerEvents(new RushManager(), this);
		}

		// Do not track player placed blocks on dev
		// Do not track player placed blocks on any kind of plot, or build shard
		if (IS_PLAY_SERVER
			&& ServerProperties.lootingLimiterEnabled()
			&& !(ServerProperties.getShardName().contains("plot") || ServerProperties.getShardName().contains("build"))) {
			manager.registerEvents(mLootingLimiter, this);
			manager.registerEvents(mPlacedBlocksListener, this);
			PlayerPlacedBlocksCommand.register();
			LootingLimiterCommand.register();
		}

		//TODO Move the logic out of Plugin and into it's own class that derives off Runnable, a Timer class of some type.
		getServer().getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			int mTicks = 0;

			@Override
			public void run() {
				final boolean oneHertz = (mTicks % 20) == 0;
				final boolean twoHertz = (mTicks % 10) == 0;
				final boolean fourHertz = (mTicks % 5) == 0;

				// Every 5 ticks - 4 times a second
				if (fourHertz) {
					// Update ability cooldowns
					try {
						mTimers.updateCooldowns(Constants.QUARTER_TICKS_PER_SECOND);
					} catch (Exception e) {
						MMLog.severe("Failed to update cooldowns", e);
					}

					for (Player player : mTrackingManager.mPlayers.getPlayers()) {
						try {
							mAbilityManager.periodicTrigger(player, twoHertz, oneHertz, mTicks);
						} catch (Exception e) {
							MMLog.severe("Failed to trigger ability tick for player", e);
						}
					}

					try {
						mTrackingManager.update(Constants.QUARTER_TICKS_PER_SECOND);
					} catch (Exception e) {
						MMLog.severe("Failed to update tracking manager", e);
					}
				}

				// Every tick - 20 times a second
				try {
					mTrackingManager.mPlayers.update(1);
				} catch (Exception e) {
					MMLog.severe("Failed to update player list", e);
				}

				// Play particles at tracked projectiles
				try {
					mProjectileEffectTimers.update();
				} catch (Exception e) {
					MMLog.severe("Failed to update projectile effect timers", e);
				}

				// Show marker entities
				try {
					ShowMarkerTimer.update();
				} catch (Exception e) {
					MMLog.severe("Failed to update show marker timer", e);
				}

				// Update everything related to the PZero Minigame
				try {
					mPzeroManager.update(oneHertz, twoHertz, fourHertz);
				} catch (Exception e) {
					MMLog.severe("Failed to update PZero minigame", e);
				}

				// Updates related to discoveries
				try {
					DiscoveryManager.update();
				} catch (Exception e) {
					MMLog.severe("Failed to update discovery manager", e);
				}

				mTicks = (mTicks + 1) % Constants.TICKS_PER_SECOND;
			}
		}, 0L, 1L);

		// Hook into JeffChestSort for custom chest sorting if present
		if (Bukkit.getPluginManager().isPluginEnabled("ChestSort")) {
			manager.registerEvents(new ChestSortIntegration(this), this);
		}

		// Hook into Monumenta Redis Sync for server transfers if available
		if (Bukkit.getPluginManager().isPluginEnabled("MonumentaRedisSync")) {
			manager.registerEvents(new MonumentaRedisSyncIntegration(this), this);
		}

		// Hook into Monumenta Network Relay for message brokering if available
		if (Bukkit.getPluginManager().isPluginEnabled("MonumentaNetworkRelay")) {
			manager.registerEvents(new MonumentaNetworkRelayIntegration(), this);

			//relies on it, so only register if the plugin is available.
			BroadcastedEvents.registerCommand(this);
			manager.registerEvents(new BroadcastedEvents(), this);
			BroadcastedEvents.registerTask(this);
		}

		// Hook into Library of Souls for mob management if available
		if (Bukkit.getPluginManager().isPluginEnabled("LibraryOfSouls")) {
			BossTagCommand.register();
			LibraryOfSoulsIntegration.enable();
		}

		// Enable Monumenta Network Chat integration
		if (Bukkit.getPluginManager().isPluginEnabled("MonumentaNetworkChat")) {
			MonumentaNetworkChatIntegration.onEnable();
		}

		// Provide placeholder API replacements if it is present
		if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
			new PlaceholderAPIIntegration(this).register();
		}

		// Log things in CoreProtect if it is present
		if (Bukkit.getPluginManager().isPluginEnabled("CoreProtect")) {
			CoreProtectIntegration.enable();
		}

		// Register luckperms commands if LuckPerms is present
		if (Bukkit.getPluginManager().isPluginEnabled("LuckPerms")) {
			manager.registerEvents(new LuckPermsIntegration(this), this);
		}

		// Hook into PremiumVanish if present
		if (Bukkit.getPluginManager().isPluginEnabled("PremiumVanish")) {
			PremiumVanishIntegration.enable();
		}

		if (Bukkit.getPluginManager().isPluginEnabled("TAB")) {
			manager.registerEvents(new TABIntegration(), this);
		}

		// Hook into ProtocolLib if present
		if (Bukkit.getPluginManager().isPluginEnabled("ProtocolLib")) {
			// load skins before this
			// new PlayerSkinManager();
			mProtocolLibIntegration = new ProtocolLibIntegration(this);
			if (Bukkit.getPluginManager().isPluginEnabled("PrometheusExporter")) {
				PacketMonitoringCommand.register(this);
			}
		}

		// Register the explosion repair mechanism if BKCommonLib is present
		if (Bukkit.getPluginManager().isPluginEnabled("BKCommonLib")) {
			manager.registerEvents(new RepairExplosionsListener(this), this);
		}

		// Export class/skill info
		String exportedFolder = getDataFolder() + File.separator + "exported" + File.separator;

		try {
			String skillExportPath = exportedFolder + "skills.json";
			FileUtils.writeJson(skillExportPath, PlayerClass.dumpJson());
		} catch (Exception e) {
			MMLog.severe("Failed to export skills", e);
		}

		try {
			String skillExportPath = exportedFolder + "zenith_charm_effects.json";
			FileUtils.writeJson(skillExportPath, CharmEffects.dumpAsJson());
		} catch (Exception e) {
			MMLog.severe("Failed to export zenith charm effects", e);
		}

		if (
			ServerProperties.getShardName().contains("valley") ||
			ServerProperties.getShardName().contains("plots") ||
			ServerProperties.getShardName().contains("dev")
		) {
			try {
				String skillExportPath = exportedFolder + "depths_skills.json";
				FileUtils.writeJson(skillExportPath, DepthsSkillsAPI.dumpFullJson());
				MMLog.info("Depths skills API written successfully.");
			} catch (Exception e) {
				MMLog.severe("Failed to export depths skills.", e);
			} finally {
				// the API generator sets this override to generate descriptions for skills that differ between dd and cz
				// regardless of whether it throws an exception, reset the override so it determines the type from shard name again
				DepthsUtils.setDepthsContentOverride(null);
			}
		}

		Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
			try {
				GroupChildrenAndMembers formerDev = LuckPermsIntegration.getGroupChildrenAndMembers("formerdev", false).join();
				Set<UUID> formerDevUuids = new HashSet<>(formerDev.getMembers(false));
				exportPlayers(exportedFolder + "formerTeamMembers.json", formerDevUuids);

				GroupChildrenAndMembers dev = LuckPermsIntegration.getGroupChildrenAndMembers("dev", false).join();
				GroupChildrenAndMembers devOps = LuckPermsIntegration.getGroupChildrenAndMembers("devops", false).join();
				GroupChildrenAndMembers devLead = LuckPermsIntegration.getGroupChildrenAndMembers("devlead", false).join();
				Set<UUID> devUuids = new HashSet<>(dev.getMembers(false));
				devUuids.addAll(devOps.getMembers(false));
				devUuids.addAll(devLead.getMembers(false));
				exportPlayers(exportedFolder + "teamMembers.json", devUuids);

				GroupChildrenAndMembers moderators = LuckPermsIntegration.getGroupChildrenAndMembers("mod", false).join();
				GroupChildrenAndMembers moderatorLeads = LuckPermsIntegration.getGroupChildrenAndMembers("modlead", false).join();
				Set<UUID> modUuids = new HashSet<>(moderators.getMembers(false));
				modUuids.addAll(moderatorLeads.getMembers(false));
				exportPlayers(exportedFolder + "moderators.json", modUuids);
			} catch (Exception ex) {
				MMLog.warning("Failed to export luckperms members: ", ex);
			}
		});

		/* If this is the depths shard, enable depths manager */
		if (ServerProperties.getDepthsEnabled()) {
			new DepthsManager(this, getDataFolder() + File.separator + "depths");
			DepthsCommand.register(this);
			DepthsGUICommands.register();
		}

		ParticleManager.init();

		Bukkit.getPluginManager().registerEvents(MinigameManager.getInstance(), this);
		MiniGameCommands.register();
	}

	//  Logic that is performed upon disabling the plugin.
	@Override
	// we set INSTANCE to null to find bugs easier
	public void onDisable() {
		INSTANCE = null;
		getServer().getScheduler().cancelTasks(this);
		ParticleManager.shutdown();

		TimeWarpManager.unload();

		if (ServerProperties.getShardName().contains("gallery")) {
			GalleryManager.close(); //TODO - test this
		}

		for (World world : Bukkit.getWorlds()) {
			for (Entity entity : world.getEntities()) {
				for (String tag : entity.getScoreboardTags()) {
					if (tag.contains(DelvesManager.PHANTOM_NAME)) {
						entity.remove();
					}
				}
			}
		}

		MailMan.onDisable();
		TowerManager.unload();
		mChessManager.unloadAll();
		mTrackingManager.unloadTrackedEntities();
		TravelAnchorManager.getInstance().onDisable();
		WorldListener.onDisable();
		if (mHttpManager != null) {
			mHttpManager.stop();
		}
		mBossManager.unloadAll();
		MonumentaNetworkRelayIntegration.disable();
		MetadataUtils.removeAllMetadata(this);
		PlayerTitleManager.getInstance().onDisable();

		// Log any async threads that haven't finished yet; these need to be handled before this point!
		for (BukkitWorker worker : Bukkit.getScheduler().getActiveWorkers()) {
			if (!worker.getOwner().equals(this)) {
				continue;
			}

			Thread thread = worker.getThread();
			StringBuilder builder = new StringBuilder("Unterminated thread stacktrace:");
			for (StackTraceElement traceElement : thread.getStackTrace()) {
				builder.append("\n\tat ").append(traceElement);
			}
			MMLog.severe(builder.toString());
		}
	}

	public @Nullable Player getPlayer(UUID playerID) {
		return getServer().getPlayer(playerID);
	}

	/* Sender will be sent debugging info if non-null */
	public void reloadMonumentaConfig(@Nullable CommandSender sender) {
		ServerProperties.load(this, sender);
	}

	/** @deprecated Use {@link MMLog} static methods instead. */
	@Deprecated
	@Override
	public java.util.logging.Logger getLogger() {
		return super.getLogger();
	}

	private void exportPlayers(String path, Set<UUID> playerUuids) throws IOException {
		JsonArray playerArray = new JsonArray();
		for (UUID playerUuid : playerUuids) {
			String playerName = MonumentaRedisSyncIntegration.cachedUuidToName(playerUuid);
			if (playerName == null) {
				continue;
			}

			JsonObject playerObj = new JsonObject();
			playerObj.addProperty("uuid", playerUuid.toString());
			playerObj.addProperty("name", playerName);
			playerArray.add(playerObj);
		}

		FileUtils.writeJson(path, playerArray);
	}
}
