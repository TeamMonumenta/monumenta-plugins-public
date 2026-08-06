package com.playmonumenta.plugins.utils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.playmonumenta.plugins.adapters.VersionAdapter;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import com.playmonumenta.structures.StructuresPlugin;
import com.playmonumenta.structures.managers.RespawningStructure;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.OptionalDouble;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import org.apache.commons.math3.util.Pair;
import org.bukkit.Chunk;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.BlockIterator;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class LocationUtils {
	public static Vector getVectorTo(Location to, Location from) {
		Vector vFrom = from.toVector();
		Vector vTo = to.toVector();
		return vTo.subtract(vFrom);
	}

	public static Vector getDirectionTo(Location to, Location from) {
		Vector vFrom = from.toVector();
		Vector vTo = to.toVector();
		Vector diff = vTo.subtract(vFrom);
		Vector normalized = diff.normalize();
		if (!Double.isFinite(normalized.getX())) {
			return new Vector(0, 1, 0);
		}
		return normalized;
	}

	public static Vector getHorizontalDirectionTo(Location to, Location from) {
		Vector vFrom = from.toVector();
		Vector vTo = to.toVector();
		Vector diff = vTo.subtract(vFrom);
		diff.setY(0);
		Vector normalized = diff.normalize();
		if (!Double.isFinite(normalized.getX())) {
			return new Vector(1, 0, 0);
		}
		return normalized;
	}

	public static Location getEntityCenter(Entity e) {
		return e.getLocation().add(0, e.getHeight() / 2, 0);
	}

	@Deprecated
	public static boolean isLosBlockingBlock(Material mat) {
		return BlockUtils.isLosBlockingBlock(mat);
	}

	@Deprecated
	public static boolean isPathBlockingBlock(Material mat) {
		return BlockUtils.isPathBlockingBlock(mat);
	}

	@Deprecated
	public static boolean isWaterlogged(Block block) {
		return BlockUtils.isWaterlogged(block);
	}

	@Deprecated
	public static boolean containsWater(Block block) {
		return BlockUtils.containsWater(block);
	}

	@Deprecated
	public static boolean isRail(Block block) {
		return BlockUtils.isRail(block);
	}

	public static boolean isValidMinecartLocation(Location loc) {
		Block block = loc.getBlock();
		if (BlockUtils.isRail(block)) {
			return true;
		}

		block = loc.subtract(0, 1, 0).getBlock();
		if (BlockUtils.isRail(block)) {
			return true;
		}

		/*
		 * Check up to 50 blocks underneath the location. Stop when
		 * a non-air block is hit. If it's a rail, this is allowed, otherwise it's not
		 */
		loc = loc.clone();
		for (int i = loc.getBlockY(); i > Math.max(0, loc.getBlockY() - 50); i--) {
			loc.setY(i);
			block = loc.getBlock();
			if (BlockUtils.isRail(block)) {
				return true;
			} else if (!block.isEmpty()) {
				return false;
			}
		}

		return false;
	}

	public static boolean isLocationInWater(Location loc) {
		Block block = loc.getBlock();
		return block.getType() == Material.WATER || BlockUtils.containsWater(block);
	}

	public static boolean isAirborne(Entity entity) {
		return !entity.isOnGround() && !isLocationInWater(entity.getLocation()) && !(entity.getLocation().getBlock().getType() == Material.LAVA);
	}

	public static boolean isValidBoatLocation(Location loc) {
		/*
		 * Check up to 50 blocks underneath the location.
		 * Stop when a non-air block is hit (except for the first).
		 * If it's a liquid or ice, this is allowed, otherwise it's not.
		 */
		loc = loc.clone();
		if (ZoneUtils.hasZoneProperty(loc, ZoneUtils.ZoneProperty.LAND_BOAT_POSSIBLE)) {
			return true;
		}
		for (int i = 0; i < 50; i++) {
			Block block = loc.getBlock();
			if (block.isLiquid()
				|| BlockUtils.containsWater(block)
				|| block.getType() == Material.ICE
				|| block.getType() == Material.BLUE_ICE
				|| block.getType() == Material.PACKED_ICE
				|| block.getType() == Material.FROSTED_ICE) {
				return true;
			} else if (i > 0 && !block.isEmpty()) {
				return false;
			}
			loc.subtract(0, 1, 0);
			if (loc.getY() < 0) {
				break;
			}
		}

		return false;
	}

	public static boolean hasLineOfSight(Entity from, Entity to) {
		return hasLineOfSight((from instanceof LivingEntity ? ((LivingEntity) from).getEyeLocation() : from.getLocation()),
			(to instanceof LivingEntity ? ((LivingEntity) to).getEyeLocation() : to.getLocation()));
	}

	public static boolean hasLineOfSight(Location fromLocation, Location toLocation) {
		if (!fromLocation.getWorld().equals(toLocation.getWorld())) {
			return false;
		}
		int range = (int) fromLocation.distance(toLocation) + 1;
		Vector direction = toLocation.toVector().subtract(fromLocation.toVector()).normalize();
		if (!Double.isFinite(direction.getX())) {
			return true;
		}

		try {
			BlockIterator bi = new BlockIterator(fromLocation.getWorld(), fromLocation.toVector(), direction, 0, range);

			while (bi.hasNext()) {
				Block b = bi.next();

				// If block is occluding (shouldn't include transparent blocks, liquids etc.),
				// line of sight is broken, return false
				if (BlockUtils.isLosBlockingBlock(b.getType())) {
					return false;
				}
			}
		} catch (IllegalStateException e) {
			// Thrown sometimes when chunks aren't loaded at exactly the right time
			return false;
		}

		return true;
	}

	public static boolean hasNearbyBlock(Location center, int radius, Material material) {
		return hasNearbyBlock(center, radius, List.of(material));
	}

	public static boolean hasNearbyBlock(Location center, int radius, List<Material> materials) {
		int cx = center.getBlockX();
		int cy = center.getBlockY();
		int cz = center.getBlockZ();
		World world = center.getWorld();

		for (int x = cx - radius; x <= cx + radius; x++) {
			for (int z = cz - radius; z <= cz + radius; z++) {
				for (int y = (cy - radius); y <= (cy + radius); y++) {
					if (materials.contains(world.getType(x, y, z))) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/**
	 * Search a cuboid around a Location and return the first Location found with a block matching one of the given Materials
	 * Currently unused. If you wish to use this, upgrade the search to the more efficient version in getNearestDryBlock.
	 */
	public static @Nullable Location getNearestBlock(Location center, int radius, Material... materials) {
		int cx = center.getBlockX();
		int cy = center.getBlockY();
		int cz = center.getBlockZ();
		World world = center.getWorld();
		Location nearest = null;
		double nearestDistance = Double.MAX_VALUE;

		for (double x = cx - radius; x <= cx + radius; x++) {
			for (double z = cz - radius; z <= cz + radius; z++) {
				for (double y = (cy - radius); y <= (cy + radius); y++) {
					Location loc = new Location(world, x, y, z);
					double distance = Math.sqrt(((cx - x) * (cx - x)) + ((cz - z) * (cz - z)) + ((cy - y) * (cy - y)));
					if (distance < nearestDistance) {
						for (Material material : materials) {
							if (loc.getBlock().getType() == material) {
								nearest = loc;
								nearestDistance = distance;
								break;
							}
						}
					}
				}
			}
		}
		return nearest;
	}

	/**
	 * Helper method for getNearestDryBlock.
	 */
	private static @Nullable Pair<Location, Double> checkNearestDryBlock(World world, double x, double y, double z, double cx, double cy, double cz, double nearestDistanceSquared, boolean needLoS) {
		Location loc = new Location(world, x, y, z);
		Location centerLoc = new Location(world, cx, cy, cz);
		double distanceSquared = ((cx - x) * (cx - x)) + ((cz - z) * (cz - z)) + ((cy - y) * (cy - y));
		Block block = loc.getBlock();
		if (distanceSquared < nearestDistanceSquared
			&& !BlockUtils.containsWater(block)
			&& !BlockUtils.isWaterlogged(block)
			&& !block.getType().equals(Material.LAVA)
			&& loc.getBlock().isPassable()
			&& (!needLoS || hasLineOfSight(centerLoc, loc))) {
			return new Pair<>(loc, distanceSquared);
		} else {
			return null;
		}
	}

	public static @Nullable Location getNearestDryBlock(Location center, int maxRadius) {
		return getNearestDryBlock(center, maxRadius, false);
	}

	/**
	 * Search a cuboid around a Location and return the first Location which is not submerged. If there is no unsubmerged Location, returns null.
	 *
	 * @return Nearest unsubmerged Location. <code>null</code> if no nearby Locations are unsubmerged.
	 */
	public static @Nullable Location getNearestDryBlock(Location center, int maxRadius, boolean needLoS) {
		int cx = center.getBlockX();
		int cy = center.getBlockY();
		int cz = center.getBlockZ();
		World world = center.getWorld();
		Location nearest = null;
		double nearestDistanceSquared = Double.MAX_VALUE;
		@Nullable Pair<Location, Double> nearestDryLocationAndDistancePair;


		// The code here is very aesthetically displeasing.
		// It checks every block around, in an iterative process, going from the smallest radius to the largest.
		// At each radius, it checks a "shell", which is the surface of a cube.
		// If it is possible to make the check into a function instead of just copy-pasting the code 3 times, that would be nice.
		// Hello from the future; I've made it into a function, but is that really any better?
		for (int radius = 1; radius <= maxRadius; radius++) {
			for (double x = cx - radius; x <= cx + radius; x = x + 2 * radius) {
				for (double z = cz - radius; z <= cz + radius; z++) {
					for (double y = (cy - radius); y <= (cy + radius); y++) {
						nearestDryLocationAndDistancePair = checkNearestDryBlock(world, x, y, z, cx, cy, cz, nearestDistanceSquared, needLoS);
						if (nearestDryLocationAndDistancePair != null) {
							nearest = nearestDryLocationAndDistancePair.getKey();
							nearestDistanceSquared = nearestDryLocationAndDistancePair.getValue();
						}
					}
				}
			}
			for (double z = cz - radius; z <= cz + radius; z = z + 2 * radius) {
				for (double x = cx - (radius - 1); x <= cx + (radius - 1); x++) {
					for (double y = (cy - radius); y <= (cy + radius); y++) {
						nearestDryLocationAndDistancePair = checkNearestDryBlock(world, x, y, z, cx, cy, cz, nearestDistanceSquared, needLoS);
						if (nearestDryLocationAndDistancePair != null) {
							nearest = nearestDryLocationAndDistancePair.getKey();
							nearestDistanceSquared = nearestDryLocationAndDistancePair.getValue();
						}
					}
				}
			}
			for (double y = cy - radius; y <= cy + radius; y = y + 2 * radius) {
				for (double x = cx - (radius - 1); x <= cx + (radius - 1); x++) {
					for (double z = cz - (radius - 1); z <= cz + (radius - 1); z++) {
						nearestDryLocationAndDistancePair = checkNearestDryBlock(world, x, y, z, cx, cy, cz, nearestDistanceSquared, needLoS);
						if (nearestDryLocationAndDistancePair != null) {
							nearest = nearestDryLocationAndDistancePair.getKey();
							nearestDistanceSquared = nearestDryLocationAndDistancePair.getValue();
						}
					}
				}
			}
			if (nearest != null) {
				// If you found a location, cap the radius early
				maxRadius = Math.min(maxRadius, (int) Math.ceil(nearestDistanceSquared));
			}
		}
		return nearest;
	}


	// Search a cuboid around a Location and return a List of all Chests inside the area
	public static List<Chest> getNearbyChests(Location center, int radius) {
		int cx = center.getBlockX();
		int cy = center.getBlockY();
		int cz = center.getBlockZ();
		World world = center.getWorld();
		List<Chest> chests = new ArrayList<>();

		for (int x = cx - radius; x <= cx + radius; x++) {
			for (int z = cz - radius; z <= cz + radius; z++) {
				for (int y = (cy - radius); y < (cy + radius); y++) {
					Location loc = new Location(world, x, y + 2, z);
					if (loc.getBlock().getState() instanceof Chest) {
						chests.add((Chest) loc.getBlock().getState());
					}
				}
			}
		}
		return chests;
	}

	public static String locationToString(Location loc) {
		JsonObject locObj = new JsonObject();
		locObj.addProperty("x", loc.getX());
		locObj.addProperty("y", loc.getY());
		locObj.addProperty("z", loc.getZ());
		locObj.addProperty("yaw", loc.getYaw());
		locObj.addProperty("pitch", loc.getPitch());
		return locObj.toString();
	}

	public static Location locationFromString(World world, String locStr) throws Exception {
		Gson gson = new Gson();
		JsonObject obj = gson.fromJson(locStr, JsonObject.class);
		return new Location(world, obj.get("x").getAsDouble(), obj.get("y").getAsDouble(), obj.get("z").getAsDouble(),
			obj.get("yaw").getAsFloat(), obj.get("pitch").getAsFloat());
	}

	/**
	 * Determines if a location "loc" collides with the given Block "block"
	 *
	 * @param loc the given location
	 * @return true if the location is inside the hitbox of the block, false if not
	 */
	public static boolean collidesWithSolid(Location loc) {
		return collidesWithBlocks(BoundingBox.of(loc, 0.001, 0.001, 0.001), loc.getWorld());
	}

	public static List<Block> getNearbyBlocks(Block start, int radius) {
		List<Block> blocks = new ArrayList<>();
		for (double x = start.getLocation().getX() - radius; x <= start.getLocation().getX() + radius; x++) {
			for (double y = start.getLocation().getY() - radius; y <= start.getLocation().getY() + radius; y++) {
				for (double z = start.getLocation().getZ() - radius; z <= start.getLocation().getZ() + radius; z++) {
					Location loc = new Location(start.getWorld(), x, y, z);
					blocks.add(loc.getBlock());
				}
			}
		}
		return blocks;
	}

	// Returns all block locations the bounding box touches.
	// Eg for a player, this could be as little as 2 or as many as 12 full blocks,
	// depending on how offset their bounding box's location is
	public static List<Location> getLocationsTouching(BoundingBox boundingBox, World world) {
		List<Location> locationsTouching = new ArrayList<>();
		int startX = (int) Math.floor(boundingBox.getMinX());
		int endX = (int) Math.ceil(boundingBox.getMaxX());
		int startY = (int) Math.floor(boundingBox.getMinY());
		int endY = (int) Math.ceil(boundingBox.getMaxY());
		int startZ = (int) Math.floor(boundingBox.getMinZ());
		int endZ = (int) Math.ceil(boundingBox.getMaxZ());
		for (int x = startX; x < endX; x++) {
			for (int y = startY; y < endY; y++) {
				for (int z = startZ; z < endZ; z++) {
					locationsTouching.add(new Location(world, x, y, z));
				}
			}
		}
		return locationsTouching;
	}

	/**
	 * Tests if a given bounding box collides with any blocks.
	 *
	 * @param boundingBox The box to check
	 * @param world       The world to check in
	 * @return Whether the box collides with any blocks or is in unloaded chunks
	 */
	public static boolean collidesWithBlocks(BoundingBox boundingBox, World world) {
		return collidesWithBlocks(boundingBox, world, true);
	}

	public static boolean collidesWithBlocks(BoundingBox boundingBox, World world, boolean loadChunks) {
		return NmsUtils.getVersionAdapter().hasCollisionWithBlocks(world, boundingBox, loadChunks);
	}

	/**
	 * Moved a {@link BoundingBox} along a straight path for the given max distance or until it collides with a block.
	 *
	 * @param world             World to travel in
	 * @param movingBoundingBox The bounding box to move and check collisions with. Is uses as starting location, and it will hold the final location after the method returns.
	 * @param maxDistance       Maximum travel distance
	 * @param vector            Direction of travel, does not need to be normalized
	 * @param increment         Step size of travel. Should be smaller than the smallest dimension of the bounding box to prevent travelling through walls.
	 * @return Whether travel was stopped by a block before the maximum distance has been reached
	 */

	public static boolean travelTillObstructed(
		World world,
		BoundingBox movingBoundingBox,
		double maxDistance,
		Vector vector,
		double increment
	) {
		return travelTillObstructed(world, movingBoundingBox, maxDistance, vector, increment, true, null, -1, -1);
	}

	/**
	 * Moved a {@link BoundingBox} along a straight path for the given max distance or until it collides with a block.
	 *
	 * @param world             World to travel in
	 * @param movingBoundingBox The bounding box to move and check collisions with. Is uses as starting location, and it will hold the final location after the method returns.
	 * @param maxDistance       Maximum travel distance
	 * @param vector            Direction of travel, does not need to be normalized
	 * @param increment         Step size of travel. Should be smaller than the smallest dimension of the bounding box to prevent travelling through walls.
	 * @param wiggleY           Whether to allow a bit of vertical wiggle room for the box while traveling to be able to scale over/under obstacles up to 1 block in size
	 * @param travelAction      Action to execute every {@code actionFrequency} steps, may be null. Will get the center of the bounding box as argument.
	 * @param actionFrequency   How often to execute {@code travelAction}, in steps
	 * @param actionChance      Reciprocal random chance to perform the action (for a given n, the chance is 1/n)
	 * @return Whether travel was stopped by a block before the maximum distance has been reached
	 */
	public static boolean travelTillObstructed(
		World world,
		BoundingBox movingBoundingBox,
		double maxDistance,
		Vector vector,
		double increment,
		boolean wiggleY,
		@Nullable TravelAction travelAction,
		int actionFrequency,
		int actionChance
	) {
		Vector start = movingBoundingBox.getCenter(); // For checking if exceeded maxDistance
		Vector vectorIncrement = vector.clone().normalize().multiply(increment);
		int frequencyTracker = actionFrequency; // For deciding whether to run travelAction for this interval

		// this box always moves along a straight line, even if wiggle room is enabled
		BoundingBox testBox = movingBoundingBox.clone();

		double maxIterations = maxDistance / increment * 1.1;
		for (int i = 0; i < maxIterations; i++) {
			testBox.shift(vectorIncrement);
			Vector testBoxCentre = testBox.getCenter();

			if (!testBox.getMin().toLocation(world).isChunkLoaded() || !testBox.getMax().toLocation(world).isChunkLoaded()) {
				// don't travel into unloaded chunks
				return true;
			}

			if (start.distanceSquared(testBoxCentre) > maxDistance * maxDistance) {
				// Gone too far
				return false;
			}

			if (collidesWithBlocks(testBox, world, false)) {
				// Collision on path
				// If wiggleY is enabled, look for a free spot up to half of the bounding box height below or above the blocked location
				if (wiggleY) {
					boolean blocked = true;
					BoundingBox wiggleBox = testBox.clone();
					double step = 0.1;
					int steps = (int) (wiggleBox.getHeight() / step);
					wiggleBox.shift(0, -wiggleBox.getHeight() / 2 + step / 2, 0);
					for (int dy = 0; dy < steps; dy++) {
						// Scan along the y-axis, from -height/2+step/2 to +height/2-step/2, to find the lowest available space.
						if (!collidesWithBlocks(wiggleBox, world, false)) {
							blocked = false;
							break;
						}
						wiggleBox.shift(0, step, 0);
					}
					if (blocked) {
						return true;
					}
					movingBoundingBox.copy(wiggleBox);
				} else {
					return true;
				}
			} else {
				movingBoundingBox.copy(testBox);
			}

			// The central location of the bounding box is valid;
			// it was not reverse shifted. Run travelAction if frequency is right
			if (travelAction != null) {
				if (frequencyTracker >= actionFrequency) {
					actionFrequency = 1;

					if (actionChance <= 1 || FastUtils.RANDOM.nextInt(actionChance) == 0) {
						travelAction.run(testBoxCentre.toLocation(world));
					}
				} else {
					actionFrequency++;
				}
			}
		}

		// Neither went too far nor got obstructed (this should not happen)
		return false;
	}

	public static void travelTillMaxDistance(
		World world,
		BoundingBox movingBoundingBox,
		double maxDistance,
		Vector vector,
		double increment,
		@Nullable TravelAction travelAction,
		int actionFrequency,
		int actionChance
	) {
		Vector start = movingBoundingBox.getCenter(); // For checking if exceeded maxDistance
		Vector vectorIncrement = vector.clone().normalize().multiply(increment);
		int frequencyTracker = actionFrequency; // For deciding whether to run travelAction for this interval

		// this box always moves along a straight line, even if wiggle room is enabled
		BoundingBox testBox = movingBoundingBox.clone();

		double maxIterations = maxDistance / increment * 1.1;
		for (int i = 0; i < maxIterations; i++) {
			testBox.shift(vectorIncrement);
			Vector testBoxCentre = testBox.getCenter();

			if (start.distanceSquared(testBoxCentre) > maxDistance * maxDistance) {
				// Gone too far
				return;
			}
			movingBoundingBox.copy(testBox);

			// The central location of the bounding box is valid;
			// it was not reverse shifted. Run travelAction if frequency is right
			if (travelAction != null) {
				if (frequencyTracker >= actionFrequency) {
					actionFrequency = 1;

					if (actionChance <= 1 || FastUtils.RANDOM.nextInt(actionChance) == 0) {
						travelAction.run(testBoxCentre.toLocation(world));
					}
				} else {
					actionFrequency++;
				}
			}
		}
	}

	/**
	 * Perform the check associated with <code>blinkCollisionTeleport</code>. Does <bold>not</bold> perform the teleportation!
	 * The teleport will not occur if it would send the blinkee backwards. Collision checks for the space between
	 * the blinkee and the target location are not performed as long as there is space at the destination.
	 * <p>
	 * @return The location that the entity teleports to. <code>null</code> if there should be no teleport.
	 */
	public static @Nullable Location blinkTeleportDestination(Entity blinkee, Vector target) {
		World world = blinkee.getWorld();
		Location from = blinkee.getLocation();
		Location dest = new Location(world, target.getX(), target.getY(), target.getZ(), from.getYaw(), from.getPitch());
		Vector requestedPositionDelta = target.clone().subtract(from.toVector());
		double travelledDistance = target.distance(from.toVector());

		if (travelledDistance == 0.0) {
			// Teleport in place; nothing to do
			return null;
		}

		double reverseDeltaDistance = 1.0 / 16.0;
		Vector reverseDeltaPosition = requestedPositionDelta.clone().normalize().multiply(-reverseDeltaDistance);

		VersionAdapter versionAdapter = NmsUtils.getVersionAdapter();
		BoundingBox bb = blinkee.getBoundingBox().clone().shift(requestedPositionDelta);
		while (versionAdapter.hasCollision(world, bb)) {
			// Back up until no collision is found, or teleport is in place/backwards
			travelledDistance -= reverseDeltaDistance;
			if (travelledDistance <= 0.0) {
				return null;
			}
			dest.add(reverseDeltaPosition);
			bb.shift(reverseDeltaPosition);
		}

		return dest;
	}

	/**
	 * Teleport from blinkee's original location to destination, moving backwards slightly until there is no collision.
	 * The teleport will not occur if it would send the blinkee backwards. Collision checks for the space between
	 * the blinkee and the target location are not performed as long as there is space at the destination.
	 * <p>
	 * @return true on successful teleport
	 */
	public static boolean blinkCollisionTeleport(Entity blinkee, Vector target) {
		Location dest = blinkTeleportDestination(blinkee, target);
		if (dest == null) {
			// No teleport
			return false;
		} else {
			blinkee.teleport(dest);
			return true;
		}
	}

	// Adds part or all of y height above feet location, based on multiplier. Player height 1.8, player sneaking height 1.5
	public static Location getHeightLocation(Entity entity, double heightMultiplier) {
		return entity.getLocation().add(0, entity.getHeight() * heightMultiplier, 0);
	}

	public static Location getHalfHeightLocation(Entity entity) {
		return getHeightLocation(entity, 0.5);
	}

	// Player eye height 1.62 when not sneaking
	public static Location getHalfEyeLocation(LivingEntity entity) {
		return entity.getLocation().add(0, entity.getEyeHeight() / 2, 0);
	}

	public static Location getLocationCentre(Block block) {
		return getLocationCentre(block.getLocation());
	}

	public static Location getLocationCentre(Location location) {
		return location.add(0.5, 0.5, 0.5);
	}

	// Fills blocks between two locations with a specific material. Locations are inclusive (will place a block at both start and end)
	public static void fillBlocks(Location pos1, Location pos2, Material mat) {
		if (!pos1.getWorld().equals(pos2.getWorld())) {
			// Can't fill blocks between two different worlds
			MMLog.severe("Attempted to fill blocks between " + pos1 + " and " + pos2 + " which are in different worlds");
			return;
		}
		World world = pos1.getWorld();
		Location min = new Location(world,
			Math.min(pos1.getX(), pos2.getX()),
			Math.min(pos1.getY(), pos2.getY()),
			Math.min(pos1.getZ(), pos2.getZ()));
		Location max = new Location(world,
			Math.max(pos1.getX(), pos2.getX()),
			Math.max(pos1.getY(), pos2.getY()),
			Math.max(pos1.getZ(), pos2.getZ()));
		Location temp = min.clone();
		for (int dx = 0; dx <= (max.getBlockX() - min.getBlockX()); dx++) {
			for (int dy = 0; dy <= (max.getBlockY() - min.getBlockY()); dy++) {
				for (int dz = 0; dz <= (max.getBlockZ() - min.getBlockZ()); dz++) {
					temp.setX(min.getBlockX() + dx);
					temp.setY(min.getBlockY() + dy);
					temp.setZ(min.getBlockZ() + dz);
					temp.getBlock().setType(mat);
				}
			}
		}
	}

	public static List<Chunk> getSurroundingChunks(Block block, int radius) {
		ArrayList<Chunk> chunkList = new ArrayList<>();
		Location location = block.getLocation();
		// 16 block offset guarantees we get an adjacent chunk
		for (int x = -radius; x <= radius; x += 16) {
			for (int z = -radius; z <= radius; z += 16) {
				Location offsetLocation = location.clone().add(x, 0, z);
				if (offsetLocation.isChunkLoaded()) {
					chunkList.add(block.getRelative(x, 0, z).getChunk());
				}
			}
		}
		return chunkList;
	}

	public static boolean blocksAreWithinRadius(Block block1, Block block2, int radius) {
		return block1.getLocation().distanceSquared(block2.getLocation()) <= radius * radius;
	}

	// TODO use Consumer?
	@FunctionalInterface
	public interface TravelAction {
		/**
		 * Depending on accompanying actionFrequency & actionChance,
		 * gets called along valid Location intervals while travelling
		 *
		 * @param location Valid Location interval to run your code off
		 */
		void run(Location location);
	}

	private static final EnumSet<Biome> SNOWY_BIOMES = EnumSet.of(
		Biome.DEEP_FROZEN_OCEAN,
		Biome.FROZEN_OCEAN,
		Biome.FROZEN_RIVER,
		Biome.ICE_SPIKES,
		Biome.SNOWY_BEACH,
		Biome.SNOWY_TAIGA,
		Biome.SNOWY_PLAINS,
		Biome.SNOWY_SLOPES,
		Biome.FROZEN_PEAKS,
		Biome.JAGGED_PEAKS,
		Biome.OLD_GROWTH_PINE_TAIGA,
		Biome.OLD_GROWTH_SPRUCE_TAIGA,
		Biome.TAIGA
	);

	public static boolean isInSnowyBiome(Location loc) {
		Biome biome = loc.getBlock().getBiome();
		return SNOWY_BIOMES.contains(biome) || (biome == Biome.CUSTOM && ServerProperties.getShardName().equals("lightgray"));
	}

	public static double xzDistance(Location loc1, Location loc2) {
		Location flat1 = loc1.clone();
		flat1.setY(loc2.getY());
		return flat1.distance(loc2);
	}

	// Whether loc is safe to use for world/block/distance operations. Prefer this over calling
	// isWorldLoaded() + isChunkLoaded() directly -- the order matters and is easy to get wrong.
	public static boolean isLoaded(@Nullable Location loc) {
		return loc != null && loc.isWorldLoaded() && loc.isChunkLoaded();
	}

	// Null-safe world equality. Returns false for null or unloaded-world locations.
	public static boolean sameWorld(@Nullable Location a, @Nullable Location b) {
		if (a == null || b == null || !a.isWorldLoaded() || !b.isWorldLoaded()) {
			return false;
		}
		return a.getWorld().equals(b.getWorld());
	}

	// Whether two locations are within radius of each other. Null, unloaded, or cross-world
	// locations return false. Use the 4-arg overload to override that default.
	public static boolean withinRange(@Nullable Location a, @Nullable Location b, double radius) {
		return withinRange(a, b, radius, false);
	}

	// Whether two locations are within radius of each other. defaultIfInvalid is returned for
	// null, unloaded, or cross-world locations.
	public static boolean withinRange(@Nullable Location a, @Nullable Location b, double radius, boolean defaultIfInvalid) {
		if (a == null || b == null || !sameWorld(a, b)) {
			return defaultIfInvalid;
		}
		return a.distanceSquared(b) <= radius * radius;
	}

	// Squared distance between two locations, or empty when null/unloaded/cross-world.
	// ONLY USE THIS IF withinRange() ABSOLUTELY WILL NOT WORK
	public static OptionalDouble safeDistanceSquared(@Nullable Location a, @Nullable Location b) {
		if (a == null || b == null || !sameWorld(a, b)) {
			return OptionalDouble.empty();
		}
		return OptionalDouble.of(a.distanceSquared(b));
	}

	public static Location randomLocationInDonut(Location center, double minRadius, double maxRadius) {
		double theta = FastUtils.randomDoubleInRange(0, 2 * Math.PI);
		double r = Math.sqrt(FastUtils.randomDoubleInRange(minRadius / maxRadius, 1)) * maxRadius;
		return center.clone().add(r * FastUtils.cos(theta), 0, r * FastUtils.sin(theta));
	}

	public static Location randomLocationInCircle(Location center, double radius) {
		double theta = FastUtils.randomDoubleInRange(0, 2 * Math.PI);
		double r = Math.sqrt(FastUtils.RANDOM.nextDouble()) * radius;
		return center.clone().add(r * FastUtils.cos(theta), 0, r * FastUtils.sin(theta));
	}

	public static Location randomLocationInPrism(Location center, double xLengthHalf, double yLengthHalf, double zLengthHalf) {
		return new Location(
			center.getWorld(),
			FastUtils.randomDoubleInRange(center.x() - xLengthHalf, center.x() + xLengthHalf),
			FastUtils.randomDoubleInRange(center.y() - yLengthHalf, center.y() + yLengthHalf),
			FastUtils.randomDoubleInRange(center.z() - zLengthHalf, center.z() + zLengthHalf)
		);
	}

	public static Location randomSafeLocationInCircle(Location center, double radius, Predicate<Location> safePredicate) {
		Location loc = randomLocationInCircle(center, radius);
		if (safePredicate.test(loc)) {
			return loc;
		}
		for (int safety = 0; safety < 20; safety++) {
			Location possibleLoc = getNearbySafeLocation(loc, location ->
				safePredicate.test(location) && location.distance(center) <= radius);
			if (safePredicate.test(possibleLoc)) {
				return possibleLoc;
			}
			loc = randomLocationInCircle(center, radius);
		}
		return loc;
	}

	public static Location randomSafeLocationInDonut(Location center, double minRadius, double maxRadius, Predicate<Location> safePredicate) {
		Location loc = randomLocationInDonut(center, minRadius, maxRadius);
		if (safePredicate.test(loc)) {
			return loc;
		}
		for (int safety = 0; safety < 20; safety++) {
			Location possibleLoc = getNearbySafeLocation(loc, location -> {
				double distance = location.distance(center);
				return safePredicate.test(location) && distance <= maxRadius && distance >= minRadius;
			});
			if (safePredicate.test(possibleLoc)) {
				return possibleLoc;
			}
			loc = randomLocationInDonut(center, minRadius, maxRadius);
		}
		return loc;
	}

	/*
	 * This is probably really inefficient
	 * If there are no safe blocks within 10 blocks, fallbacks to original location
	 */
	public static Location getNearbySafeLocation(Location loc, Predicate<Location> safePredicate) {
		for (int safety = 1; safety < 5; safety++) {
			Location testLoc1 = loc.clone().add(-safety - 1, 0, 0);
			Location testLoc2 = loc.clone().add(-safety - 1, 0, safety * 2);
			for (int x = 0; x <= safety * 2; x += 2) {
				if (safePredicate.test(testLoc1.add(1, 0, 0))) {
					return testLoc1;
				}
				if (safePredicate.test(testLoc2.add(1, 0, 0))) {
					return testLoc2;
				}
			}
			testLoc1 = loc.clone().add(0, 0, -safety);
			testLoc2 = loc.clone().add(safety * 2, 0, -safety);

			for (int z = 1; z < safety * 2; z += 2) {
				if (safePredicate.test(testLoc1.add(0, 0, 1))) {
					return testLoc1;
				}
				if (safePredicate.test(testLoc2.add(0, 0, 1))) {
					return testLoc2;
				}
			}
		}
		// Fallback
		return loc;
	}


	public static Location fallToGround(Location loc, double minHeight) {
		return fallToGround(loc, minHeight, true);
	}

	public static Location fallToGround(Location loc, double minHeight, boolean ignoreLiquids) {
		Location clone = loc.clone();

		// This is basically an infinite loop that happens to have an emergency exit if it never reaches the minHeight somehow.
		for (int i = 0; i < 1000; i++) {
			// If below minHeight, go up to it
			if (clone.getY() <= minHeight) {
				clone.setY(minHeight);
				return clone;
			}

			Block block = clone.getBlock();
			if (block.isSolid()) {
				// If inside a block, go to the top of the block
				clone.setY(Math.max(block.getBoundingBox().getMaxY(), minHeight));
				return clone;
			} else if (!ignoreLiquids && BlockUtils.isLiquid(block)) {
				clone.setY(Math.max(block.getY() + 1, minHeight));
				return clone;
			} else {
				// If not inside a block, go one block down and try again
				Block below = block.getRelative(BlockFace.DOWN);
				clone.setY(below.getY() + 0.5);
			}
		}
		throw new RuntimeException("fallToGround failed to reach minHeight=" + minHeight + " after 1000 iterations starting from " + loc.toString());
	}

	public static Location emergeFromGround(Location loc, double maxHeight) {
		Location clone = loc.clone();
		for (int i = 0; i < 1000; i++) {
			Block block = clone.getBlock();
			if (!block.isSolid()) {
				clone.setY(block.getY());
				return clone;
			}
			double newY = block.getBoundingBox().getMaxY();
			if (newY < clone.getY()) {
				clone.setY(newY);
				return clone;
			}
			if (newY >= maxHeight) {
				clone.setY(maxHeight + 0.01);
				return clone;
			}
			clone.setY(newY + 0.5);
		}
		throw new RuntimeException("emergeFromGround failed to reach maxHeight=" + maxHeight + " after 1000 iterations starting from " + loc.toString());
	}

	public static Location mapToGround(Location startLocation, int maxVerticalRange) {
		// Start at the bottom and move up
		for (int i = 0; i < maxVerticalRange * 2; i++) {
			Location testLocation = startLocation.clone().add(0, i, 0);
			if (!testLocation.getBlock().isSolid()) {
				return testLocation;
			}
		}
		return startLocation;
	}

	public static double distanceToGround(Location loc, double minHeight, double maxDistance, boolean ignoreLiquids) {
		Vector toGround = getVectorTo(loc, fallToGround(loc, minHeight, ignoreLiquids));
		if (toGround.getY() > maxDistance || toGround.getY() < 0) {
			return 0;
		} else {
			return toGround.getY();
		}
	}

	public static double distanceToGround(Location loc, double minHeight, double maxDistance) {
		Vector toGround = getVectorTo(loc, fallToGround(loc, minHeight));
		if (toGround.getY() > maxDistance || toGround.getY() < 0) {
			return 0;
		} else {
			return toGround.getY();
		}
	}

	public static double distanceToGround(Location loc, double minHeight) {
		Vector toGround = getVectorTo(loc, fallToGround(loc, minHeight));
		if (toGround.getY() < 0) {
			return 0;
		} else {
			return toGround.getY();
		}
	}

	public static boolean isInPoI(Location location) {
		StructuresPlugin structuresPlugin = StructuresPlugin.getInstance();
		if (structuresPlugin.mRespawnManager != null) {
			List<RespawningStructure> structures = structuresPlugin.mRespawnManager.getStructures(location.toVector(), false);
			for (RespawningStructure structure : structures) {
				if (structure.isWithin(location)) {
					return true;
				}
			}
		}
		return false;
	}

	public static @Nullable String getPoiNameFromLocation(Location location) {
		StructuresPlugin structuresPlugin = StructuresPlugin.getInstance();
		if (structuresPlugin.mRespawnManager != null) {
			List<RespawningStructure> structures = structuresPlugin.mRespawnManager.getStructures(location.toVector(), false);
			for (RespawningStructure structure : structures) {
				return (String) structure.getConfig().get("name");
			}
		}
		return null;
	}

	public static boolean blocksIntersectPlayer(@Nullable Player excludedPlayer, World world, List<Location> locs) {
		return blocksIntersectEntity(world, locs, hitbox -> hitbox.getHitPlayers(excludedPlayer, true));
	}

	public static boolean blocksIntersectEntity(World world, List<Location> locs, Function<Hitbox, List<? extends Entity>> entityGetter) {
		Hitbox hitbox = null;
		for (Location loc : locs) {
			Hitbox hb = new Hitbox.AABBHitbox(world, BoundingBox.of(loc.getBlock()));
			hitbox = hitbox == null ? hb : hitbox.union(hb);
		}
		return hitbox != null && !entityGetter.apply(hitbox).isEmpty();
	}

	public static Location rayTraceToBlock(Player player, double maxDist) {
		return rayTraceToBlock(player, maxDist, null);
	}

	public static Location rayTraceToBlock(Player player, double maxDist, @Nullable Consumer<Location> onHitBlock) {
		Location startLoc = player.getEyeLocation();
		Vector dir = startLoc.getDirection();
		return rayTraceToBlock(startLoc, dir, maxDist, onHitBlock);
	}

	public static Location rayTraceToBlock(Location startLoc, Vector dir, double maxDist, @Nullable Consumer<Location> onHitBlock) {
		World world = startLoc.getWorld();
		RayTraceResult result = world.rayTraceBlocks(startLoc, dir, maxDist, FluidCollisionMode.NEVER, true);
		if (result == null) {
			return startLoc.clone().add(dir.multiply(maxDist));
		} else {
			Location hitLoc = result.getHitPosition().toLocation(world);
			if (onHitBlock != null) {
				onHitBlock.accept(hitLoc);
			}
			return hitLoc;
		}
	}

	/**
	 * Vary a location by some uniform +/- variance along all three axes.
	 *
	 * @param loc the starting location
	 * @param var will vary the location by -var to +var in each axis
	 * @return the new location
	 */
	public static Location varyInUniform(Location loc, double var) {
		return varyInUniform(loc, var, var, var);
	}

	/**
	 * Vary a location by some uniform +/- variance along all three axes.
	 *
	 * @param loc  the starting location
	 * @param xVar x-axis variance
	 * @param yVar y-axis variance
	 * @param zVar z-axis variance
	 * @return the new location
	 */
	public static Location varyInUniform(Location loc, double xVar, double yVar, double zVar) {
		return loc.clone().add(new Vector(FastUtils.randomDoubleInRange(-xVar, xVar), FastUtils.randomDoubleInRange(-yVar, yVar), FastUtils.randomDoubleInRange(-zVar, zVar)));
	}

	public static Location varyInCircle(Location loc, double radius) {
		double r = Math.sqrt(FastUtils.RANDOM.nextDouble());
		double theta = FastUtils.randomDoubleInRange(0, 360);
		return loc.clone().add(new Vector(radius * r * FastUtils.cosDeg(theta), 0, radius * r * FastUtils.sinDeg(theta)));
	}

	/**
	 * Calculate the length of a ray from point `point` to the surface of sphere (`center` : `radius`).
	 * NOTE: point's direction is taken as the direction vector
	 * @param center The center of the circle
	 * @param point The point from which the ray will emerge
	 * @param radius The radius of the circle
	 * @return The length of the ray
	 */
	public static double rayLengthToSphereSurface(Location center, Location point, double radius) {
		return rayLengthToSphereSurface(center.toVector(), point.toVector(), point.getDirection(), radius);
	}

	/**
	 * Calculate the length of a ray from point `point` to the surface of sphere (`center` : `radius`).
	 * NOTE: point's direction is taken as the direction vector
	 *
	 * @param center    The center of the circle
	 * @param point     The point from which the ray will emerge
	 * @param direction The direction from {@code point}
	 * @param radius    The radius of the circle
	 * @return The length of the ray
	 */
	public static double rayLengthToSphereSurface(Vector center, Vector point, Vector direction, double radius) {
		Vector p = point.clone().subtract(center);
		var pd = p.dot(direction);

		double ans = -pd + Math.sqrt(pd * pd - p.lengthSquared() + radius * radius);
		return Double.isFinite(ans) ? ans : 0.05;
	}
}
