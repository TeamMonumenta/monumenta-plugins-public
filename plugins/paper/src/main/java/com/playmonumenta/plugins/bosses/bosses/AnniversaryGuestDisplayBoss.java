package com.playmonumenta.plugins.bosses.bosses;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.parameters.BossParam;
import com.playmonumenta.plugins.integrations.MonumentaRedisSyncIntegration;
import com.playmonumenta.plugins.utils.MMLog;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedDeque;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import static com.playmonumenta.plugins.Constants.Tags.REMOVE_ON_UNLOAD;

public class AnniversaryGuestDisplayBoss extends BossAbilityGroup {
	public static final String identityTag = "boss_anniversary_guest_display";
	public static final String DISPLAY_SCOREBOARD_TAG = "anniversary_guest_display";
	public static final int LEADERBOARD_BATCH_SIZE = 32;

	public static class Parameters extends BossParameters {
		@BossParam(help = "Y Offset")
		public double Y_OFFSET = 0;
		@BossParam(help = "X Offset")
		public double X_OFFSET = 0;
		@BossParam(help = "Z Offset")
		public double Z_OFFSET = 0;
		@BossParam(help = "Rotation in Degrees")
		public double ROTATION = 0.0;
		@BossParam(help = "Scale")
		public double SCALE = 1.0;
		@BossParam(help = "Height")
		public double HEIGHT = 5.0;
		@BossParam(help = "Name Spawn Ticks")
		public int NAME_SPAWN_TICKS = 5;
		@BossParam(help = "Name Duration Ticks")
		public int NAME_DURATION_TICKS = 100;
		@BossParam(help = "Name Scale Duration Ticks")
		public int NAME_SCALE_TICKS = 5;
	}

	// Queue of names to display in order; at the end of the leaderboard, continues from the beginning
	private final ConcurrentLinkedDeque<UpcomingGuestEntry> mUpcomingEntries = new ConcurrentLinkedDeque<>();
	// Display entities that are currently in motion
	private final Set<GuestEntry> mCurrentlyDisplayed = new HashSet<>();
	private final BukkitRunnable mDisplayRunnable;
	// Leaderboard-fetching stuff
	private int mLeaderboardIndex = 0;
	private @Nullable CompletableFuture<Map<String, Integer>> mLeaderboardFuture = null;

	public AnniversaryGuestDisplayBoss(Plugin plugin, LivingEntity boss) {
		super(plugin, identityTag, boss);
		Parameters p = BossParameters.getParameters(boss, identityTag, new Parameters());
		double deltaY = p.HEIGHT / p.NAME_DURATION_TICKS;

		fetchNextLeaderboardBatch();
		mDisplayRunnable = new BukkitRunnable() {
			@Override
			public void run() {
				mCurrentlyDisplayed.removeIf(GuestEntry::tickAndReturnIfDone);

				if (!mUpcomingEntries.isEmpty() && Bukkit.getCurrentTick() % p.NAME_SPAWN_TICKS == 0) {
					mCurrentlyDisplayed.add(new GuestEntry(mBoss, p, deltaY, mUpcomingEntries.removeFirst()));
					fetchNextLeaderboardBatch();
				}
			}
		};
		mDisplayRunnable.runTaskTimer(plugin, 0L, 1L);
	}

	@Override
	public void unload() {
		super.unload();
		mDisplayRunnable.cancel();
		// This is more to remove them than to tick them
		mCurrentlyDisplayed.removeIf(GuestEntry::tickAndReturnIfDone);
	}

	/**
	 * Fetches the next batch of leaderboard entries (guest list)
	 */
	private void fetchNextLeaderboardBatch() {
		if (mLeaderboardFuture != null || mUpcomingEntries.size() >= LEADERBOARD_BATCH_SIZE) {
			return;
		}

		mLeaderboardFuture = MonumentaRedisSyncIntegration.getLeaderboard(
			"AnniversaryGuest", mLeaderboardIndex, mLeaderboardIndex + LEADERBOARD_BATCH_SIZE - 1, true);
		mLeaderboardIndex += LEADERBOARD_BATCH_SIZE;
		mLeaderboardFuture.whenComplete((entries, exception) -> {
			if (exception != null) {
				MMLog.warning("Got exception fetching AnniversaryGuest leaderboard for display entity boss:", exception);
				mLeaderboardFuture = null;
				return;
			}

			if (entries.size() < LEADERBOARD_BATCH_SIZE) {
				// Reached the end of the list, start from the beginning
				mLeaderboardIndex = 0;
				mLeaderboardFuture = null;
				return;
			}

			for (Map.Entry<String, Integer> entry : entries.entrySet()) {
				mUpcomingEntries.add(new UpcomingGuestEntry(entry.getValue(), entry.getKey()));
			}
			mLeaderboardFuture = null;
		});
	}

	record UpcomingGuestEntry(int mSignatureNumber, String mName) {
	}

	@SuppressWarnings("ClassCanBeRecord")
	private static final class GuestEntry {
		private final UUID mBossId;
		private final Parameters mP;
		private final double mDeltaY;
		private final UUID mEntityId;

		GuestEntry(LivingEntity boss, Parameters p, double deltaY, UpcomingGuestEntry entryDetails) {
			mBossId = boss.getUniqueId();
			mP = p;
			mDeltaY = deltaY;
			Location spawnLoc = boss.getLocation().clone();
			spawnLoc.add(p.X_OFFSET, p.Y_OFFSET, p.Z_OFFSET);
			spawnLoc.setYaw((float) p.ROTATION);
			mEntityId = spawnLoc.getWorld().spawn(spawnLoc, TextDisplay.class, (display) -> {
				display.addScoreboardTag(REMOVE_ON_UNLOAD);
				display.addScoreboardTag(DISPLAY_SCOREBOARD_TAG);

				Transformation defaultTransform = display.getTransformation();
				display.setTransformation(new Transformation(
					defaultTransform.getTranslation(),
					defaultTransform.getLeftRotation(),
					new Vector3f(0.0f),
					defaultTransform.getRightRotation()
				));

				display.setAlignment(TextDisplay.TextAlignment.LEFT);
				display.setBackgroundColor(Color.fromARGB(0));
				display.setDisplayWidth(32.0f);
				display.text(Component.text(String.format("#%d: %s", entryDetails.mSignatureNumber, entryDetails.mName), NamedTextColor.GOLD));
			}).getUniqueId();
		}

		/**
		 * Ticks the guest entry display entity if loaded
		 * @return true if the entity should no longer be tracked, whether completed or unloaded
		 */
		boolean tickAndReturnIfDone() {
			if (!(Bukkit.getEntity(mEntityId) instanceof TextDisplay display) || !display.isValid()) {
				// Display entity has unloaded or been killed
				return true;
			}
			Location loc = display.getLocation();
			if (!loc.isWorldLoaded() || !loc.isChunkLoaded()) {
				// Unloaded; nothing to do but abort
				return true;
			}

			if (!(Bukkit.getEntity(mBossId) instanceof LivingEntity boss) || !boss.isValid()) {
				// Controller boss is unloaded or has been killed
				display.remove();
				return true;
			}

			int ticks = display.getTicksLived();

			loc.add(0.0, mDeltaY, 0.0);
			display.teleport(loc);

			int scaleDownStartTick = mP.NAME_DURATION_TICKS - mP.NAME_SCALE_TICKS;
			int scaleUpTick = Math.min(ticks, mP.NAME_SCALE_TICKS);
			int scaleDownTick = Math.clamp(scaleDownStartTick - ticks, 0, mP.NAME_SCALE_TICKS);
			int scaleTick = Math.min(scaleUpTick, scaleDownTick);
			float scale = (float) mP.SCALE * scaleTick / mP.NAME_SCALE_TICKS;
			Transformation oldTransform = display.getTransformation();
			display.setTransformation(new Transformation(
				oldTransform.getTranslation(),
				oldTransform.getLeftRotation(),
				new Vector3f(scale),
				oldTransform.getRightRotation()
			));

			if (ticks >= mP.NAME_DURATION_TICKS) {
				// Entry has been completed and should be despawned
				display.remove();
				return true;
			}

			// Entry is still active
			return false;
		}
	}
}
