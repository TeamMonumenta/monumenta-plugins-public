package com.playmonumenta.plugins.utils;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.playmonumenta.plugins.Plugin;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import org.joml.AxisAngle4f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class DisplayEntityUtils {

	public static BukkitTask groundBlockQuake(Location center, double radius, List<Material> possibleMaterials) {
		return groundBlockQuake(center, radius, possibleMaterials, 0.06);
	}

	public static BukkitTask groundBlockQuake(Location center, double radius, List<Material> possibleMaterials, double blockDensity) {
		BukkitRunnable runnable = new BukkitRunnable() {
			int mTicks = 0;
			final Map<Integer, ArrayList<Location>> mLocationDelays = new HashMap<>();

			@Override
			public void run() {
				for (int currRadius = 1; currRadius <= radius; currRadius++) {
					for (int blockCounter = 0; blockCounter < currRadius * 2 * Math.PI * blockDensity; blockCounter++) {
						int appearDelay = FastUtils.randomIntInRange(0, 3) * 2 + currRadius;
						double theta = FastUtils.randomDoubleInRange(0, Math.PI * 2);
						double finalRadius = currRadius + FastUtils.randomDoubleInRange(-0.5, 0.5);
						Location finalBlockLocation = center.clone().add(FastUtils.cos(theta) * finalRadius, 0, FastUtils.sin(theta) * finalRadius).toCenterLocation().add(0, -1.4, 0).setDirection(new Vector(1, 0, 0));
						ArrayList<Location> blocksThisTick = mLocationDelays.computeIfAbsent(appearDelay, key -> new ArrayList<>());
						if (!blocksThisTick.contains(finalBlockLocation)) {
							blocksThisTick.add(finalBlockLocation);
						}
					}
				}

				if (mLocationDelays.containsKey(mTicks)) {
					mLocationDelays.get(mTicks).forEach(l -> {
						FallingBlock fallingBlock = center.getWorld().spawn(l, FallingBlock.class);
						fallingBlock.setBlockData(FastUtils.getRandomElement(possibleMaterials).createBlockData());
						fallingBlock.setCancelDrop(true);
						EntityUtils.setRemoveEntityOnUnload(fallingBlock);
						EntityUtils.disableBlockPlacement(fallingBlock);

						double maxHeight = FastUtils.randomDoubleInRange(0.6, 0.9);
						fallingBlock.setVelocity(new Vector(0, maxHeight / 5, 0));

						Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), fallingBlock::remove, (long) (maxHeight * 12));
					});
				}

				mTicks++;
				if (mTicks > (radius + 1) * 2 + 8) {
					this.cancel();
				}
			}
		};
		return runnable.runTaskTimer(Plugin.getInstance(), 0, 1);
	}

	public static List<BlockDisplay> turnBlockCuboidIntoBlockDisplays(Location corner1, Location corner2) {
		return turnBlockCuboidIntoBlockDisplays(corner1, corner2, false);
	}

	public static List<BlockDisplay> turnBlockCuboidIntoBlockDisplays(Location corner1, Location corner2, boolean ignoreBarriersBedrock) {
		List<BlockDisplay> blockDisplays = new ArrayList<>();

		int minX = Math.min(corner1.getBlockX(), corner2.getBlockX());
		int maxX = Math.max(corner1.getBlockX(), corner2.getBlockX());
		int minY = Math.min(corner1.getBlockY(), corner2.getBlockY());
		int maxY = Math.max(corner1.getBlockY(), corner2.getBlockY());
		int minZ = Math.min(corner1.getBlockZ(), corner2.getBlockZ());
		int maxZ = Math.max(corner1.getBlockZ(), corner2.getBlockZ());

		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					Location blockLoc = corner1.clone().set(x, y, z);

					if (ignoreBarriersBedrock && (blockLoc.getBlock().getType() == Material.BARRIER || blockLoc.getBlock().getType() == Material.BEDROCK)) {
						continue;
					}

					BlockDisplay display = turnBlockIntoBlockDisplay(blockLoc);
					if (display != null) {
						blockDisplays.add(display);
					}
				}
			}
		}

		return blockDisplays;
	}

	public static void turnBlockDisplayCuboidIntoBlocks(Location corner1, Location corner2) {
		int minX = Math.min(corner1.getBlockX(), corner2.getBlockX());
		int maxX = Math.max(corner1.getBlockX(), corner2.getBlockX());
		int minY = Math.min(corner1.getBlockY(), corner2.getBlockY());
		int maxY = Math.max(corner1.getBlockY(), corner2.getBlockY());
		int minZ = Math.min(corner1.getBlockZ(), corner2.getBlockZ());
		int maxZ = Math.max(corner1.getBlockZ(), corner2.getBlockZ());

		new Hitbox.AABBHitbox(corner1.getWorld(), BoundingBox.of(corner1.getBlock(), corner2.getBlock()).expand(2))
			.getHitEntitiesByClass(BlockDisplay.class)
			.stream().filter(display -> {
				Location loc = display.getLocation();
				double x = loc.getBlockX();
				double y = loc.getBlockY();
				double z = loc.getBlockZ();
				return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
			})
			.forEach(DisplayEntityUtils::turnBlockDisplayIntoBlock);
	}

	public static @Nullable BlockDisplay turnBlockIntoBlockDisplay(Location loc) {
		Location blockLoc = loc.clone().set(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
		Entity entity = blockLoc.getWorld().spawnEntity(blockLoc, EntityType.BLOCK_DISPLAY);

		if (entity instanceof BlockDisplay display) {
			display.setBlock(blockLoc.getBlock().getBlockData());
			blockLoc.getBlock().setBlockData(Material.AIR.createBlockData());
			return display;
		}
		return null;
	}

	public static void turnBlockDisplaysIntoBlocks(List<BlockDisplay> displays) {
		for (BlockDisplay blockDisplay : displays) {
			turnBlockDisplayIntoBlock(blockDisplay);
		}
	}

	public static void turnBlockDisplayIntoBlock(BlockDisplay blockDisplay) {
		blockDisplay.getLocation().getBlock().setBlockData(blockDisplay.getBlock());
		blockDisplay.remove();
	}

	public static void translate(BlockDisplay blockDisplay, float x, float y, float z, int duration) {
		blockDisplay.setInterpolationDelay(-1);
		blockDisplay.setInterpolationDuration(duration);
		blockDisplay.setTransformation(new Transformation(new Vector3f(x, y, z), new Quaternionf(), new Vector3f(1, 1, 1), new Quaternionf()));
	}

	public static void translate(List<BlockDisplay> blockDisplays, float x, float y, float z, int duration) {
		blockDisplays.forEach(display -> translate(display, x, y, z, duration));
	}

	public static @Nullable Display spawnCopyOfDisplay(Display display, Location loc) {
		if (display instanceof BlockDisplay blockDisplay) {
			return spawnCopyOfBlockDisplay(blockDisplay, loc);
		}
		if (display instanceof TextDisplay textDisplay) {
			return spawnCopyOfTextDisplay(textDisplay, loc);
		}
		if (display instanceof ItemDisplay itemDisplay) {
			return spawnCopyOfItemDisplay(itemDisplay, loc);
		}
		return null;
	}

	public static @Nullable BlockDisplay spawnCopyOfBlockDisplay(BlockDisplay display, Location loc) {
		Entity e = display.getWorld().spawnEntity(loc, EntityType.BLOCK_DISPLAY);
		if (e instanceof BlockDisplay blockDisplayCopy) {
			blockDisplayCopy.setBlock(display.getBlock());
			Transformation original = display.getTransformation();
			blockDisplayCopy.setTransformation(new Transformation(
				new Vector3f(original.getTranslation()),
				new Quaternionf(original.getLeftRotation()),
				new Vector3f(original.getScale()),
				new Quaternionf(original.getRightRotation())));
			blockDisplayCopy.setBrightness(display.getBrightness());
			blockDisplayCopy.setBillboard(display.getBillboard());
			blockDisplayCopy.setDisplayHeight(display.getDisplayHeight());
			blockDisplayCopy.setDisplayWidth(display.getDisplayWidth());
			return blockDisplayCopy;
		}
		return null;
	}

	public static @Nullable TextDisplay spawnCopyOfTextDisplay(TextDisplay display, Location loc) {
		Entity e = display.getWorld().spawnEntity(loc, EntityType.TEXT_DISPLAY);
		if (e instanceof TextDisplay textDisplayCopy) {
			textDisplayCopy.text(display.text());
			Transformation original = display.getTransformation();
			textDisplayCopy.setTransformation(new Transformation(
				new Vector3f(original.getTranslation()),
				new Quaternionf(original.getLeftRotation()),
				new Vector3f(original.getScale()),
				new Quaternionf(original.getRightRotation())));
			textDisplayCopy.setAlignment(display.getAlignment());
			textDisplayCopy.setTextOpacity(display.getTextOpacity());
			textDisplayCopy.setDisplayHeight(display.getDisplayHeight());
			textDisplayCopy.setDisplayWidth(display.getDisplayWidth());
			textDisplayCopy.setDefaultBackground(display.isDefaultBackground());
			textDisplayCopy.setLineWidth(display.getLineWidth());
			textDisplayCopy.setSeeThrough(display.isSeeThrough());
			textDisplayCopy.setShadowed(display.isShadowed());
			textDisplayCopy.setBrightness(display.getBrightness());
			textDisplayCopy.setBillboard(display.getBillboard());
			return textDisplayCopy;
		}
		return null;
	}

	public static @Nullable ItemDisplay spawnCopyOfItemDisplay(ItemDisplay display, Location loc) {
		Entity e = display.getWorld().spawnEntity(loc, EntityType.ITEM_DISPLAY);
		if (e instanceof ItemDisplay itemDisplayCopy) {
			itemDisplayCopy.setItemStack(display.getItemStack());
			Transformation original = display.getTransformation();
			itemDisplayCopy.setTransformation(new Transformation(
				new Vector3f(original.getTranslation()),
				new Quaternionf(original.getLeftRotation()),
				new Vector3f(original.getScale()),
				new Quaternionf(original.getRightRotation())));
			itemDisplayCopy.setDisplayHeight(display.getDisplayHeight());
			itemDisplayCopy.setDisplayWidth(display.getDisplayWidth());
			itemDisplayCopy.setBrightness(display.getBrightness());
			itemDisplayCopy.setBillboard(display.getBillboard());
			return itemDisplayCopy;
		}
		return null;
	}

	public static Transformation getTranslation(float x, float y, float z) {
		return new Transformation(new Vector3f(x, y, z), new Quaternionf(), new Vector3f(1), new Quaternionf());
	}

	public static Transformation getScale(float x, float y, float z) {
		return new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(x, y, z), new Quaternionf());
	}

	public static Transformation getScale(float d) {
		return new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(d), new Quaternionf());
	}

	public static Matrix4f quaternionToMatrix4(Quaternionf quaternion) {
		float x = quaternion.x;
		float y = quaternion.y;
		float z = quaternion.z;
		float w = quaternion.w;
		float x2 = x + x;
		float y2 = y + y;
		float z2 = z + z;

		return new Matrix4f(
			1 - y * y2 - z * z2, y * x2 + w * z2, z * x2 - w * y2, 0,
			y * x2 - w * z2, 1 - x * x2 - z * z2, z * y2 + w * x2, 0,
			z * x2 + w * y2, z * y2 - w * x2, 1 - x * x2 - y * y2, 0,
			0, 0, 0, 1
		);
	}

	public static Vector getTranslationVector(Matrix4f matrix) {
		return new Vector(matrix.m30(), matrix.m31(), matrix.m32());
	}

	public static Matrix4f transformationToMatrix4(Transformation transformation) {
		return new Matrix4f()
			.translate(transformation.getTranslation())
			.mul(quaternionToMatrix4(transformation.getLeftRotation()))
			.scale(transformation.getScale())
			.mul(quaternionToMatrix4(transformation.getRightRotation()));
	}

	public static @Nullable ItemDisplay spawnItemDisplayWithBase64Head(Location loc, String base64) {
		Entity e = loc.getWorld().spawnEntity(loc, EntityType.ITEM_DISPLAY);
		if (e instanceof ItemDisplay itemDisplay) {
			SkullMeta meta = (SkullMeta) Bukkit.getItemFactory().getItemMeta(Material.PLAYER_HEAD);
			PlayerProfile headProfile = Bukkit.createProfile(UUID.fromString("4caebc47-f172-4e32-af6a-01bd00b61b5f"));
			headProfile.setProperty(new ProfileProperty("textures", base64));
			meta.setPlayerProfile(headProfile);
			ItemStack item = new ItemStack(Material.PLAYER_HEAD);
			item.setItemMeta(meta);
			itemDisplay.setItemStack(item);
			return itemDisplay;
		}
		return null;
	}

	public static class DisplayAnimation {
		private final ArrayList<Matrix4f> mFrames = new ArrayList<>();
		private final ArrayList<Integer> mDurations = new ArrayList<>();
		private ArrayList<Display> mDisplays = new ArrayList<>();
		private @Nullable Matrix4f mCancelFrame;
		// Safe to set these to 0 - if they are ever used they will be specified
		private int mCancelDuration = 0;
		private int mCancelDelay = 0;
		private boolean mRemoveDisplaysAfterwards = false;
		private boolean mCancel = false;


		public DisplayAnimation(Display display) {
			mDisplays.add(display);
		}

		public DisplayAnimation(List<Display> displays) {
			mDisplays.addAll(displays);
		}

		public DisplayAnimation addKeyframe(Transformation frame, int duration) {
			mFrames.add(transformationToMatrix4(frame));
			mDurations.add(duration);
			return this;
		}

		public DisplayAnimation addKeyframe(Matrix4f frame, int duration) {
			mFrames.add(frame);
			mDurations.add(duration);
			return this;
		}

		public DisplayAnimation addDelay(int amount) {
			mFrames.add(null);
			mDurations.add(amount);
			return this;
		}

		public DisplayAnimation addCancelFrame(Transformation frame, int duration) {
			mCancelFrame = transformationToMatrix4(frame);
			mCancelDuration = duration;
			return this;
		}

		public DisplayAnimation addCancelFrame(Matrix4f frame, int duration) {
			mCancelFrame = frame;
			mCancelDuration = duration;
			return this;
		}

		public DisplayAnimation addCancelDelay(int amount) {
			mCancelDelay = amount;
			return this;
		}

		public DisplayAnimation removeDisplaysAfterwards() {
			mRemoveDisplaysAfterwards = true;
			return this;
		}

		public DisplayAnimation cancel() {
			mCancel = true;
			return this;
		}

		public void play() {
			playInternal(0);
		}

		private void playInternal(int currentFrame) {
			if (currentFrame != 0) {
				Matrix4f previousFrame = mFrames.get(currentFrame - 1);
				if (previousFrame != null) {
					Vector translation = getTranslationVector(previousFrame);
					if (translation.lengthSquared() > 0.0001) {
						ArrayList<Display> teleportedDisplays = new ArrayList<>();
						mDisplays.forEach(display -> {
							teleportedDisplays.add(spawnCopyOfDisplay(display, display.getLocation().add(translation)));
							display.remove();

						});
						mDisplays = teleportedDisplays;
					}
				}
			}

			if (mCancel) {
				Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
					if (mCancelFrame != null) {
						mDisplays.forEach(display -> {
							display.setInterpolationDelay(-1);
							display.setInterpolationDuration(mCancelDuration);
							display.setTransformationMatrix(mCancelFrame);
						});
					}
					mCancel = false;
					Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> playInternal(mFrames.size()), mCancelDuration + mCancelDelay);
				}, 1);
				return;
			}

			if (currentFrame >= mFrames.size()) {
				if (mRemoveDisplaysAfterwards) {
					mDisplays.forEach(Entity::remove);
				}
				return;
			}

			Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> {
				Matrix4f frame = mFrames.get(currentFrame);
				if (frame != null) {
					mDisplays.forEach(display -> {
						display.setInterpolationDelay(-1);
						display.setInterpolationDuration(mDurations.get(currentFrame));
						display.setTransformationMatrix(frame);
					});
				}
				Bukkit.getScheduler().runTaskLater(Plugin.getInstance(), () -> playInternal(currentFrame + 1), mDurations.get(currentFrame));
			}, 1);
		}
	}

	/**
	 * Generates an item stack for itemdisplays that will show the rp texture
	 *
	 * @param baseItem base item in the rp
	 * @param itemName item name in the rp
	 * @return Item stack with correctly edited meta
	 */
	public static ItemStack generateRPItem(Material baseItem, String itemName) {
		ItemStack stack = new ItemStack(baseItem);
		ItemMeta meta = stack.getItemMeta();
		meta.displayName(Component.text(itemName));
		stack.setItemMeta(meta);
		ItemUtils.setPlainTag(stack);
		return stack;
	}

	public static void rotateAroundDisplayLocation(Display display, double radius, int ticksPerRotation) {
		rotateAroundLocation(display, radius, ticksPerRotation, new Vector3f(0, 1, 0), new Vector3f(1, 0, 0), ticksPerRotation);
	}

	public static void rotateAroundLocation(Display display, double radius, int ticksPerRotation, Vector3f leftAxis, Vector3f rightAxis, int duration) {
		display.setInterpolationDuration(2);

		new BukkitRunnable() {
			int mTicks = 0;
			float mAngle = 0;
			final float mIncriment = (float) ((Math.PI * 2) / ticksPerRotation);

			@Override
			public void run() {
				rotateAround(display, radius, mAngle, leftAxis, rightAxis);
				if (mTicks >= duration) {
					this.cancel();
				}
				mAngle += mIncriment;
				mTicks++;
			}
		}.runTaskTimer(Plugin.getInstance(), 0, 1);
	}

	public static void rotateAroundEntityLocation(Entity entity, Display display, double radius, int ticksPerRotation) {
		rotateAroundEntityLocation(entity, display, radius, ticksPerRotation, new Vector3f(0, 1, 0), new Vector3f(1, 0, 0), ticksPerRotation);
	}

	public static void rotateAroundEntityLocation(Entity entity, Display display, double radius, int ticksPerRotation, Vector3f leftAxis, Vector3f rightAxis, int duration) {
		display.setInterpolationDuration(2);

		new BukkitRunnable() {
			int mTicks = 0;
			float mAngle = 0;
			final float mIncriment = (float) ((Math.PI * 2) / ticksPerRotation);

			@Override
			public void run() {
				display.teleport(entity.getLocation().setDirection(new Vector(1, 0, 0)));
				rotateAround(display, radius, mAngle, leftAxis, rightAxis);
				if (mTicks >= duration) {
					this.cancel();
				}
				mAngle += mIncriment;
				mTicks++;
			}
		}.runTaskTimer(Plugin.getInstance(), 0, 1);
	}

	private static void rotateAround(Display display, double radius, float angle, Vector3f leftAxis, Vector3f rightAxis) {
		display.setTransformation(new Transformation(
			new Vector3f((float) (radius * Math.cos(angle)), 0, (float) (radius * Math.sin(angle))),
			new AxisAngle4f(angle, leftAxis.x, leftAxis.y, leftAxis.z),
			display.getTransformation().getScale(),
			new AxisAngle4f(angle, rightAxis.x, rightAxis.y, rightAxis.z)));
		display.setInterpolationDelay(-1);
	}

	/**
	 * Only works for cubes and will make item displays vertical and point towards it. By default, rotates it for weapons
	 *
	 * @param display  display to be rotated
	 * @param vec      vector direction the display should be rotated.
	 *                 For looking at a loc get the vector between the two locs
	 * @param duration duration of the interpolation
	 */
	public static void rotateToPointAtLoc(Display display, Vector vec, int duration) {
		rotateToPointAtLoc(display, vec, duration, -3 * Math.PI / 4.0f);
	}


	public static Transformation rotateToPointAtLoc(Display display, Vector vec, double angleOffset) {
		Transformation trans = display.getTransformation();
		return rotateToPointAtLoc(display, vec, angleOffset, trans.getScale());
	}

	public static Transformation rotateToPointAtLoc(Display display, Vector vec, double angleOffset, Vector3f scale) {
		Transformation trans = display.getTransformation();
		return new Transformation(trans.getTranslation(), new AxisAngle4f((float) -Math.atan2(vec.getZ(), vec.getX()), 0, 1, 0), scale, new AxisAngle4f((float) (Math.asin(vec.getY()) + angleOffset), 0, 0, 1));
	}


	/**
	 * Only works for cubes and will make item displays vertical and point towards it.
	 *
	 * @param display     display to be rotated
	 * @param vec         vector direction the display should be rotated.
	 *                    For looking at a loc get the vector between the two locs
	 * @param duration    duration of the interpolation
	 * @param angleOffset the angle in radians to rotate it in additions. Cross bows would be -π/4, armor would be -π/2,
	 *                    and weapons would be -3π/4
	 */
	public static void rotateToPointAtLoc(Display display, Vector vec, int duration, double angleOffset) {
		Transformation trans = display.getTransformation();
		rotateToPointAtLoc(display, vec, duration, angleOffset, trans.getScale());
	}

	public static void rotateToPointAtLoc(Display display, Vector vec, int duration, double angleOffset, Vector3f scale) {
		vec.normalize();
		display.setTransformation(rotateToPointAtLoc(display, vec, angleOffset, scale));
		display.setInterpolationDuration(duration);
		display.setInterpolationDelay(-1);
	}

	// Ignore deprecation; API subject to change, but no replacement is provided at this time
	// This is the only way I could silence IntelliJ and the reviewdog about Bukkit's decisions
	public static void setTextDisplayBackgroundColor(TextDisplay textDisplay, Color backgroundColor) {
		textDisplay.setBackgroundColor(backgroundColor);
	}

	@FunctionalInterface
	public interface DisguisedProjectileEffect {
		void run(Location loc, int tick);
	}

	public static void disguiseProjectile(Projectile proj, ItemStack item, Vector3f scale, Vector3f translation, Quaternionf rotation, DisguisedProjectileEffect effect) {
		proj.setVisibleByDefault(false);

		ItemDisplay display = proj.getWorld().spawn(proj.getLocation(), ItemDisplay.class);
		display.setItemStack(item);
		EntityUtils.setRemoveEntityOnUnload(display);
		Transformation transform = display.getTransformation();
		transform.getScale().set(scale);
		transform.getTranslation().set(translation);
		transform.getLeftRotation().set(rotation);
		display.setTransformation(transform);
		display.setTeleportDuration(1);
		new BukkitRunnable() {
			int mTicks = 0;

			@Override
			public void run() {
				if (!proj.isValid() || !LocationUtils.isLoaded(proj.getLocation())) {
					display.remove();
					cancel();
				} else {
					Location l = proj.getLocation();
					if (proj.getVelocity().length() > 0 && !proj.isOnGround()) {
						l.setDirection(proj.getVelocity());
						effect.run(l, mTicks);
					} else {
						l.setDirection(display.getLocation().getDirection());
					}
					display.teleport(l);
				}
				mTicks++;
			}
		}.runTaskTimer(Plugin.getInstance(), 0, 1);
	}
}
