package com.playmonumenta.plugins.cosmetics.skills.scout.hunter;

import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;

public class HunterExoskeletonCS extends DeadeyeCS {

	public static final String NAME = "Hunter Exoskeleton";

	public static final String EXOSKELETON_TAG = "HunterExoskeleton";

	@Override
	public Material getDisplayItem() {
		return Material.PISTON;
	}

	@Override
	public @Nullable String getName() {
		return NAME;
	}
}
