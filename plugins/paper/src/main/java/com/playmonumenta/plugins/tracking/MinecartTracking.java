package com.playmonumenta.plugins.tracking;

import com.playmonumenta.common.LocUtil;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.WeakHashMap;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.entity.minecart.HopperMinecart;
import org.bukkit.entity.minecart.PoweredMinecart;
import org.bukkit.entity.minecart.StorageMinecart;
import org.bukkit.inventory.ItemStack;

public class MinecartTracking implements EntityTracking {
	private final Set<Minecart> mEntities = Collections.newSetFromMap(new WeakHashMap<>());
	private int mTicks = 0;

	@Override
	public void addEntity(Entity entity) {
		mEntities.add((Minecart) entity);
	}

	@Override
	public void removeEntity(Entity entity) {
		mEntities.remove(entity);
	}

	@Override
	public void update(int ticks) {
		Iterator<Minecart> minecartIter = mEntities.iterator();
		while (minecartIter.hasNext()) {
			Minecart minecart = minecartIter.next();
			if (minecart != null && minecart.isValid() && LocUtil.isLoaded(minecart.getLocation())) {
				if (!LocationUtils.isValidMinecartLocation(minecart.getLocation())) {
					if (minecart instanceof ExplosiveMinecart) {
						minecart.getWorld().dropItem(minecart.getLocation(), new ItemStack(Material.TNT_MINECART));
					} else if (minecart instanceof HopperMinecart) {
						minecart.getWorld().dropItem(minecart.getLocation(), new ItemStack(Material.HOPPER_MINECART));
					} else if (minecart instanceof StorageMinecart) {
						minecart.getWorld().dropItem(minecart.getLocation(), new ItemStack(Material.CHEST_MINECART));
					} else if (minecart instanceof PoweredMinecart) {
						minecart.getWorld().dropItem(minecart.getLocation(), new ItemStack(Material.FURNACE_MINECART));
					} else {
						minecart.getWorld().dropItem(minecart.getLocation(), new ItemStack(Material.MINECART));
					}
					minecartIter.remove();
					minecart.remove();
				} else {
					// Very infrequently check if the minecart is still actually there
					mTicks++;
					if (mTicks > 306) {
						mTicks = 0;
						if (!EntityUtils.isStillLoaded(minecart)) {
							minecartIter.remove();
						}
					}
				}
			} else {
				minecartIter.remove();
			}
		}
	}

	public void clearWorld(World world) {
		mEntities.removeIf(minecart -> minecart == null || world.equals(minecart.getWorld()));
	}

	@Override
	public void unloadTrackedEntities() {
		mEntities.clear();
	}
}
