package com.playmonumenta.plugins.cosmetics.skills.scout.ranger;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.utils.DisplayEntityUtils;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.NmsUtils;
import java.util.Objects;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class RangerExoskeletonCS extends ElusiveCS {

	public static final String NAME = "Ranger Exoskeleton";

	private @Nullable ItemDisplay mExoskeleton = null;

	@Override
	public Material getDisplayItem() {
		return Material.PISTON;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}

	@Override
	public void stacks(Player player, int stacks) {
		stacks = Math.min(stacks, 4);
		if (mExoskeleton != null) {
			mExoskeleton.setItemStack(DisplayEntityUtils.generateRPItem(Material.COPPER_BLOCK, "Ranger Exoskeleton " + stacks));
		}
	}

	@Override
	public void periodicTrigger(Player player) {
		// Spawn display if not existent
		if (mExoskeleton != null && mExoskeleton.isValid()) {
			return;
		}
		Location loc = player.getLocation();

		mExoskeleton = loc.getWorld().spawn(loc, ItemDisplay.class);
		mExoskeleton.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.GROUND);
		mExoskeleton.setItemStack(DisplayEntityUtils.generateRPItem(Material.COPPER_BLOCK, "Ranger Exoskeleton 0"));
		mExoskeleton.setTeleportDuration(1);
		EntityUtils.setRemoveEntityOnUnload(mExoskeleton);
		player.addPassenger(mExoskeleton);

		new BukkitRunnable() {
			@Override
			public void run() {
				if (mExoskeleton == null || !player.isOnline() || !player.isValid()) {
					invalidate();
					cancel();
					return;
				}
				Vector dir = NmsUtils.getVersionAdapter().getActualDirection(player);
				Location l = player.getLocation().setDirection(dir);
				Objects.requireNonNull(mExoskeleton).setRotation(l.getYaw(), 0);
			}
		}.runTaskTimer(Plugin.getInstance(), 0, 1);
	}

	@Override
	public void invalidate() {
		if (mExoskeleton != null && mExoskeleton.isValid()) {
			mExoskeleton.remove();
		}
	}
}
