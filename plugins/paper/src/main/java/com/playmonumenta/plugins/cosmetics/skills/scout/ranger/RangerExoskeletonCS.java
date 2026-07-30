package com.playmonumenta.plugins.cosmetics.skills.scout.ranger;

import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;

public class RangerExoskeletonCS extends ElusiveCS {

	public static final String NAME = "Ranger Exoskeleton";

	public static final String EXOSKELETON_TAG = "RangerExoskeleton";

	@Override
	public Material getDisplayItem() {
		return Material.PISTON;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}
}
