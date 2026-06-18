package com.playmonumenta.plugins.managers;

import com.playmonumenta.plugins.Constants;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import com.playmonumenta.plugins.utils.DateUtils;
import com.playmonumenta.plugins.utils.MMLog;
import com.playmonumenta.scriptedquests.utils.WorldRegexMatcher;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.jetbrains.annotations.Nullable;

public class DaylightManager implements Listener {
	private @Nullable WorldRegexMatcher mWorldRegexMatcher;

	public DaylightManager(Plugin plugin) {
		Map<String, Integer> daylightCycles = ServerProperties.getWorldDaylightCycles();

		// Remove invalid regexes
		Iterator<String> iter = daylightCycles.keySet().iterator();
		while (iter.hasNext()) {
			String next = iter.next();
			try {
				Pattern.compile(next);
			} catch (PatternSyntaxException e) {
				MMLog.warning("Invalid world name regex in DaylightManager: " + next, e);
				iter.remove();
			}
		}

		try {
			mWorldRegexMatcher = new WorldRegexMatcher(daylightCycles.keySet());
		} catch (Exception e) {
			MMLog.severe("Failed to build WorldRegexMatcher for DaylightManager", e);
			mWorldRegexMatcher = null;
		}

		if (mWorldRegexMatcher != null && !daylightCycles.isEmpty()) {
			for (Map.Entry<String, Integer> entry : daylightCycles.entrySet()) {
				String regex = entry.getKey();
				int dayLength = entry.getValue();
				if (dayLength <= 0) {
					continue;
				}
				plugin.getServer().getScheduler().scheduleSyncRepeatingTask(plugin, new Runnable() {
					// Time = 18000 (midnight) at XX:00
					double mTime = ((double) ((DateUtils.getMinute() * Constants.TICKS_PER_MINUTE + DateUtils.getSecond() * Constants.TICKS_PER_SECOND) * Constants.TWENTY_MINUTES) / dayLength + 18000) % Constants.TWENTY_MINUTES;
					final double mIncrement = (double) Constants.TWENTY_MINUTES / dayLength;

					@Override
					public void run() {
						if (mWorldRegexMatcher != null) {
							for (String match : mWorldRegexMatcher.getAllWorldMatches(regex)) {
								World world = Bukkit.getWorld(match);
								if (world != null) {
									world.setTime((long) mTime);
								}
							}
							mTime = (mTime + mIncrement) % Constants.TWENTY_MINUTES;
						}
					}
				}, 0L, 1L);
			}
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void worldLoadEvent(WorldLoadEvent event) {
		WorldRegexMatcher matcher = mWorldRegexMatcher;
		if (matcher != null) {
			matcher.onLoadWorld(event.getWorld());
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void worldUnloadEvent(WorldUnloadEvent event) {
		WorldRegexMatcher matcher = mWorldRegexMatcher;
		if (matcher != null) {
			matcher.onUnloadWorld(event.getWorld());
		}
	}
}
