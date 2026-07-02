package com.playmonumenta.plugins.effects;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.itemstats.ItemStat;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public class InnateEnchantEffect extends Effect {
	public static final String effectID = "InnateEnchantEffect";
	private final @Nullable ItemStat mItemStat;
	private final double mLevel;
	private final Plugin mPlugin;

	public InnateEnchantEffect(int duration, @Nullable ItemStat itemStat, double level, boolean hidden) {
		super(duration, effectID);
		this.displays(!hidden);
		mItemStat = itemStat;
		mLevel = level;
		mPlugin = Plugin.getInstance();
	}

	public @Nullable ItemStat getItemStat() {
		return mItemStat;
	}

	@Override
	public void entityGainEffect(Entity entity) {
		if (entity instanceof Player player) {
			mPlugin.mItemStatManager.updateStats(player);
		}
	}

	@Override
	public void entityLoseEffect(Entity entity) {
		if (entity instanceof Player player) {
			mPlugin.mItemStatManager.updateStats(player);
		}
	}

	// Lazy implementation
	@Override
	public boolean isBuff() {
		return mLevel > 0;
	}

	@Override
	public double getMagnitude() {
		return mLevel;
	}

	@Override
	public boolean shouldDeleteOnDeath() {
		return true;
	}

	@Override
	public @Nullable Component getSpecificDisplay() {
		return Component.text(((mLevel > 0) ? "+" : "") + mLevel + " " + getDisplayedName(), NamedTextColor.GREEN);
	}

	@Override
	public @Nullable String getDisplayedName() {
		return (mItemStat == null ? "" : mItemStat.getName()) + " Level" + (mLevel == 1 ? "" : "s");
	}

	@Override
	public String toString() {
		return String.format(
			"%s | duration:%s levels:%s",
			getClass().getName(),
			getDuration(),
			getMagnitude()
		);
	}
}
