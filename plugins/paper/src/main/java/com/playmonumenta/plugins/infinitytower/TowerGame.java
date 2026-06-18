package com.playmonumenta.plugins.infinitytower;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.BossManager;
import com.playmonumenta.plugins.bosses.bosses.BossAbilityGroup;
import com.playmonumenta.plugins.infinitytower.guis.TowerGuiBuyMob;
import com.playmonumenta.plugins.infinitytower.mobs.TowerMobInfo;
import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.FastUtils;
import com.playmonumenta.plugins.utils.InventoryUtils;
import com.playmonumenta.plugins.utils.MessagingUtils;
import com.playmonumenta.plugins.utils.NmsUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Particle.DustOptions;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;


public class TowerGame {

	private static final int COOLDOWN_TURNS = 90;
	//in sec

	public int mPlayerLevel = 1;
	//player level is cap of how many mob the player can have and what item show in the gui

	public int mRoll = 0;
	//mRoll is used so even if the player open the gui multiple times its always keep the same item

	public boolean mFreeRoll = true;

	public int mCurrentFloor;

	public TowerPlayer mPlayer;
	// constructor stops game if null
	protected TowerTeam mFloorTeam;
	// constructor stops game if null
	protected TowerFloor mFloor;
	//keep track of the starting point of the floor.

	public final List<LivingEntity> mPlayerMobs;
	public final List<LivingEntity> mFloorMobs;

	private @Nullable BukkitRunnable mCountDown;
	private @Nullable BukkitRunnable mAesthetics;

	private boolean mIsGameEnded = false;
	private boolean mIsTurnEnded = false;
	private boolean mPlayerLose = false;

	protected final int mId;

	@SuppressWarnings("NullAway.Init")
	public TowerGame(int idGame, Player player) {
		mId = idGame;
		mPlayer = new TowerPlayer(player);
		mPlayerMobs = new ArrayList<>();
		mFloorMobs = new ArrayList<>();
		mCurrentFloor = 0;

		TowerFloor floor = TowerFileUtils.getTowerFloor(this, mCurrentFloor);
		if (floor == null) {
			//no file?
			//make a log and stop the game.
			TowerFileUtils.severe("mFloor == null, no file loaded? stopping the game.");

			forceStopGame();
			return;
		}
		mFloor = floor;

		TowerTeam floorTeam = TowerFileUtils.getFloorTeam(mCurrentFloor);
		if (floorTeam == null) {
			//no file?
			//make a log and stop the game.
			TowerFileUtils.severe("mFloorTeam == null, no file loaded? stopping the game.");

			forceStopGame();
			return;
		}
		mFloorTeam = floorTeam;

		ItemStack stack = InventoryUtils.getItemFromLootTable(mPlayer.mPlayer, TowerConstants.BOOK_LOOT_TABLE_KEY);
		if (stack == null) {
			TowerFileUtils.severe("Failed to load loottable");
			forceStopGame();
			return;
		}
		boolean dropBook = true;

		for (ItemStack itemStack : mPlayer.mPlayer.getInventory()) {
			if (itemStack != null && itemStack.isSimilar(stack)) {
				dropBook = false;
				break;
			}
		}

		if (dropBook) {
			TowerGameUtils.sendMessage(mPlayer.mPlayer, "Take the book to play!");
			Item item = mPlayer.mPlayer.getWorld().dropItemNaturally(new Location(mPlayer.mPlayer.getWorld(), mFloor.mVector.getX() + (((float) mFloor.mXSize) / 4), mFloor.mVector.getY() + 5, mFloor.mVector.getZ() + ((float) mFloor.mZSize) / 2), stack);
			item.setCanMobPickup(false);
			item.setGlowing(true);
		} else {
			TowerGameUtils.sendMessage(mPlayer.mPlayer, "You can use the Blitz Master Guide in your inventory to play");
		}

	}

	public void setFloor(TowerFloor floor) {
		clearMobs();
		mFloor = floor;
		mPlayer.mPlayer.teleport(new Location(mPlayer.mPlayer.getWorld(), mFloor.mVector.getX(), mFloor.mVector.getY(), mFloor.mVector.getZ()));
	}

	public boolean isGameEnded() {
		//return wherever the game is ended or not
		return mIsGameEnded;
	}

	public boolean isTurnEnded() {
		return mIsTurnEnded;
	}

	public boolean didPlayerWin() {
		for (LivingEntity mob : new ArrayList<>(mFloorMobs)) {
			if (!mob.isDead()) {
				return false;
			}
		}
		return true;
	}

	public boolean didPlayerLose() {
		for (LivingEntity mob : new ArrayList<>(mPlayerMobs)) {
			if (!mob.isDead()) {
				return false;
			}
		}
		return true;
	}

	public void playerLoseTurn() {
		//set scoreboard for result
		TowerGameUtils.sendMessage(mPlayer.mPlayer, "You lose at round: " + (mCurrentFloor + 1));
		mPlayerLose = true;
		stop();
	}

	public void playerWinTurn() {

		//move to the "next" floor
		mCurrentFloor++;
		mRoll++;
		//refresh the roll for the shop mobs gui

		mFreeRoll = mCurrentFloor < 5;

		TowerGameUtils.sendMessage(mPlayer.mPlayer, "You are now at round: " + (mCurrentFloor + 1));
		TowerGameUtils.addGold(mPlayer.mPlayer, TowerConstants.getGoldWin(mCurrentFloor));
		if (mCurrentFloor > mFloor.mMax) {
			//we need to change the floor
			TowerFloor nextFloor = TowerFileUtils.getTowerFloor(this, mCurrentFloor);
			if (nextFloor == null) {
				//no floor usable ->stop the player
				stop();
				return;
			}
			mFloor = nextFloor;
		}

		TowerTeam nextFloorTeam = TowerFileUtils.getFloorTeam(mCurrentFloor);
		if (nextFloorTeam == null) {
			//we reach the end of the game GG
			stop();
			return;
		}
		mFloorTeam = nextFloorTeam;

		//the player choose to continue the game
		TowerGameUtils.sendMessage(mPlayer.mPlayer, "Going to start next round!");
		mPlayer.mPlayer.removeScoreboardTag(TowerConstants.TAG_IN_BATTLE);
		mPlayer.mPlayer.addScoreboardTag(TowerConstants.TAG_BETWEEN_BATTLE);
		mPlayer.mPlayer.addScoreboardTag(TowerConstants.TAG_BOOK);
		//now the player is in the right floor
		//start the 60s count down

		launchCooldown();

	}

	private void endTurnAesthetic(List<LivingEntity> mobs, boolean playerWin) {
		for (LivingEntity mob : new ArrayList<>(mobs)) {
			mob.setInvulnerable(true);
		}
		mAesthetics = new BukkitRunnable() {
			int mTimer = 0;
			@Nullable List<LivingEntity> mMobAbilities = new ArrayList<>(mobs);

			final List<LivingEntity> mMobs = new ArrayList<>(mobs);
			final boolean mPlayerWin = playerWin;
			final BossManager mBossManager = BossManager.getInstance();

			@Override
			public void run() {

				if (mMobAbilities != null && !mMobAbilities.isEmpty()) {
					for (LivingEntity mob : new ArrayList<>(mMobAbilities)) {
						try {
							if (mob.isValid() && !mob.isDead()) {
								mBossManager.unload(mob, false, BossAbilityGroup.UnloadReason.ABILITY_REMOVE);
								mMobAbilities.remove(mob);
							} else {
								mMobAbilities.remove(mob);
							}
						} catch (Exception e) {
							//sometimes we have a ConcurrentModificationException
							TowerFileUtils.warning("Exception while unloading a Boss", e);
						}
					}

					if (mMobAbilities.isEmpty()) {
						mMobAbilities = null;
					}
				}

				for (LivingEntity mob : mMobs) {
					if (mob.isOnGround() && FastUtils.RANDOM.nextDouble() > 0.2) {
						mob.setVelocity(new Vector(0, FastUtils.RANDOM.nextDouble(), 0));
					}
				}

				if (mTimer >= 20 * 5) {
					cancel();
					return;
				}

				mTimer++;
			}

			@Override
			public synchronized void cancel() throws IllegalStateException {
				super.cancel();
				mIsTurnEnded = false;
				clearMobs();
				if (!mIsGameEnded) {
					if (mPlayerWin) {
						playerWinTurn();
					} else {
						playerLoseTurn();
					}
				}


			}

		};

		mAesthetics.runTaskTimer(Plugin.getInstance(), 0, 1);

	}

	public void startTurn() {
		if (mCountDown != null) {
			mCountDown.cancel();
		}

		if (mIsGameEnded) {
			return;
		}

		mPlayer.mPlayer.removeScoreboardTag(TowerConstants.TAG_BETWEEN_BATTLE);
		mPlayer.mPlayer.removeScoreboardTag(TowerConstants.TAG_BOOK);
		mPlayer.mPlayer.addScoreboardTag(TowerConstants.TAG_IN_BATTLE);

		mPlayer.mTeam.summonAll(this, mPlayerMobs, true);
		mFloorTeam.summonAll(this, mFloorMobs, false);

		if (mPlayerMobs.isEmpty()) {
			endTurnAesthetic(mFloorMobs, false);
		}
	}


	public void buyMobs() {
		new TowerGuiBuyMob(mPlayer.mPlayer, this).openInventory(mPlayer.mPlayer, Plugin.getInstance());
	}

	public boolean canAddWeight(TowerMobInfo info) {
		int size = info.mMobStats.mWeight;
		int currentSize = mPlayer.mTeam.mCurrentSize;
		int maxSize = TowerConstants.STARTING_TEAM_SIZE + (mPlayerLevel > 1 ? (mPlayerLevel - 1) * TowerConstants.LEVEL_UP_TEAM_SIZE_INCREASE : 0);
		return currentSize + size <= maxSize;
	}

	public boolean canAddLimit(TowerMobInfo info) {
		int limit = info.mMobStats.mLimit;
		for (TowerMob mob : mPlayer.mTeam.mMobs) {
			if (mob.isSameBaseMob(info)) {
				limit--;
			}

			if (limit <= 0) {
				return false;
			}
		}

		return true;
	}

	public void addNewMob(TowerMobInfo info) {
		double dx = (mPlayer.mPlayer.getLocation().getX() - mFloor.mVector.getX());
		double dy = (mPlayer.mPlayer.getLocation().getY() - mFloor.mVector.getY()) + 0.1;
		double dz = (mPlayer.mPlayer.getLocation().getZ() - mFloor.mVector.getZ());
		dz = Math.max(0.5, Math.min(dz, mFloor.mZSize - 0.5));
		dx = Math.max(0.5, Math.min(dx, mFloor.mXSize - 0.5));
		dy = Math.max(0.1, dy);
		mPlayer.mTeam.addMob(new TowerMob(info, dx, dy, dz));
	}

	public void removeMob(TowerMob mob) {
		mPlayer.mTeam.remove(mob);
	}

	public void start() {
		NmsUtils.getVersionAdapter().runConsoleCommandSilently("execute as " + mPlayer.mPlayer.getName() + " run function monumenta:mechanisms/music/music_stop_reset");
		mPlayer.mPlayer.teleport(new Location(mPlayer.mPlayer.getWorld(), mFloor.mVector.getX() + 0.5, mFloor.mVector.getY() + 5, mFloor.mVector.getZ() + 0.5));
		launchCooldown();
	}

	public void stop() {
		if (!mIsGameEnded) {
			mIsGameEnded = true;
			mIsTurnEnded = true;
			if (mAesthetics != null) {
				mAesthetics.cancel();
			}
			if (mCountDown != null) {
				mCountDown.cancel();
			}
			clearMobs();
		}
		if (mCurrentFloor > TowerConstants.DESIGNED_FLOORS - 1 && TowerFileUtils.getTowerFloor(this, mCurrentFloor) != null) {
			Collection<ArmorStand> armorStand = mPlayer.mPlayer.getWorld().getNearbyEntitiesByType(ArmorStand.class, mPlayer.mPlayer.getLocation(), 150, 150, 150);
			armorStand.removeIf(armor -> !armor.getScoreboardTags().contains(TowerConstants.TAG_FIREWORK_ARMORSTAND));
			if (mPlayerLose) {
				TowerGameUtils.sendMessage(mPlayer.mPlayer, "Congratulations on defeating Plunderer's Blitz!");
				//if mCurrentFloor == 50 -> player lose at round 51 -> his team will not be saved
				if (mCurrentFloor != 50) {
					TowerGameUtils.sendMessage(mPlayer.mPlayer, "Your team will now defend round " + mCurrentFloor);
				}
			} else {
				//the player has reached the final round
				TowerGameUtils.sendMessage(mPlayer.mPlayer, "Congratulations on defeating Plunderer's Blitz!");
				TowerGameUtils.sendMessage(mPlayer.mPlayer, "Your team will now defend round " + (mCurrentFloor + 1));
			}
			new BukkitRunnable() {
				int mTimes = 0;

				@Override
				public void run() {

					if (mTimes >= 5) {
						cancel();
						if (TowerFileUtils.getFloorTeam(mCurrentFloor) == null) {
							TowerFileUtils.convertPlayerTeamLocation(TowerGame.this);
							TowerFileUtils.savePlayerTeam(mPlayer.mTeam, mCurrentFloor);
						} else if (mCurrentFloor > TowerConstants.DESIGNED_FLOORS + 1) {
							TowerFileUtils.convertPlayerTeamLocation(TowerGame.this);
							TowerFileUtils.savePlayerTeam(mPlayer.mTeam, mCurrentFloor - 1);
						}
						TowerGameUtils.giveLoot(TowerGame.this);
						clearPlayer(mPlayer.mPlayer);
						forceStopGame();
					}

					for (ArmorStand armor : armorStand) {
						TowerGameUtils.launchFirework(armor.getLocation());
					}
					mTimes++;
				}
			}.runTaskTimer(Plugin.getInstance(), 0, 20);

		} else {
			TowerGameUtils.giveLoot(this);
			clearPlayer(mPlayer.mPlayer);
			forceStopGame();
		}
	}

	public void forceStopGame() {
		mIsGameEnded = true;
		if (mCountDown != null) {
			mCountDown.cancel();
		}
		if (mAesthetics != null) {
			mAesthetics.cancel();
		}

		clearMobs();
		TowerGuiBuyMob.unloadGame(this);
		mPlayer.mPlayer.removeScoreboardTag(TowerConstants.TAG_IN_BATTLE);
		mPlayer.mPlayer.removeScoreboardTag(TowerConstants.TAG_BETWEEN_BATTLE);
		mPlayer.mPlayer.removeScoreboardTag(TowerConstants.TAG_BOOK);
		mPlayer.mPlayer.removeScoreboardTag(TowerConstants.PLAYER_TAG);
		UUID uuid = mPlayer.mPlayer.getUniqueId();
		TowerManager.GAMES.remove(uuid);
	}

	public void towerMobsDied(LivingEntity mob) {
		mPlayerMobs.remove(mob);
		mFloorMobs.remove(mob);
		//check who win

		if (mIsGameEnded) {
			return;
		}

		if (mIsTurnEnded) {
			return;
		}

		if (didPlayerLose()) {
			mIsTurnEnded = true;
			endTurnAesthetic(mFloorMobs, false);
			return;
		}

		if (didPlayerWin()) {
			mIsTurnEnded = true;
			endTurnAesthetic(mPlayerMobs, true);
		}


	}

	//---------functions used by the abilities------

	public List<LivingEntity> getPlayerMobs() {
		return new ArrayList<>(mPlayerMobs);
	}

	public List<LivingEntity> getFloorMobs() {
		return new ArrayList<>(mFloorMobs);
	}

	public Location getRandomLocation() {
		int x = FastUtils.RANDOM.nextInt(mFloor.mXSize);
		int z = FastUtils.RANDOM.nextInt(mFloor.mZSize);
		return new Location(mPlayer.mPlayer.getWorld(), mFloor.mVector.getX() + x, mFloor.mVector.getY(), mFloor.mVector.getZ() + z);
	}

	public Boolean isInArena(Location location) {
		return location.getX() <= (mFloor.mVector.getX() + mFloor.mXSize) && location.getZ() <= (mFloor.mVector.getZ() + mFloor.mZSize) && location.getY() >= (mFloor.mVector.getY() - 2) &&
			location.getX() >= mFloor.mVector.getX() && location.getZ() >= mFloor.mVector.getZ();
	}

	//--------------private functions------

	private void clearMobs() {
		for (LivingEntity mob : getPlayerMobs()) {
			mob.remove();
		}

		mPlayerMobs.clear();

		for (LivingEntity mob : getFloorMobs()) {
			mob.remove();
		}

		mFloorMobs.clear();
	}


	private void launchCooldown() {
		mCountDown = new BukkitRunnable() {
			int mTimer = 0;

			final List<LivingEntity> mMobs = new ArrayList<>();

			@Override
			public void run() {
				if (mTimer == 0) {
					for (TowerMob mob : mFloorTeam.mMobs) {
						mob.spawnPuppet(TowerGame.this, mMobs);
					}
				}

				if (mPlayer != null) {
					for (TowerMob playerMob : mPlayer.mTeam.mMobs) {
						new PartialParticle(Particle.REDSTONE, playerMob.getSpawnLocation(TowerGame.this), 80, 0, 0.5, 0, 1, new DustOptions(playerMob.mInfo.mMobRarity.getColor(), 0.5f))
							.spawnAsPlayerActive(mPlayer.mPlayer);
					}
				}


				if (mTimer % 20 == 0) {
					if (mPlayer != null) {
						//send message to player
						MessagingUtils.sendActionBarMessage(mPlayer.mPlayer, "The next round will start in " + (COOLDOWN_TURNS - (mTimer / 20)) + "s", NamedTextColor.WHITE);
					}
				}

				if (mTimer >= COOLDOWN_TURNS * 20) {
					cancel();
					startTurn();
				}

				if (isCancelled()) {
					return;
				}


				mTimer += 10;
			}

			@Override
			public synchronized void cancel() throws IllegalStateException {
				super.cancel();
				for (LivingEntity mob : mMobs) {
					mob.remove();
				}
				mTimer = 0;
			}
		};
		mCountDown.runTaskTimer(Plugin.getInstance(), 10, 10);
	}

	public static void clearPlayer(Player player) {
		player.removeScoreboardTag(TowerConstants.TAG_IN_BATTLE);
		player.removeScoreboardTag(TowerConstants.TAG_BETWEEN_BATTLE);
		player.removeScoreboardTag(TowerConstants.PLAYER_TAG);
		player.removeScoreboardTag(TowerConstants.TAG_BOOK);

	}


}
