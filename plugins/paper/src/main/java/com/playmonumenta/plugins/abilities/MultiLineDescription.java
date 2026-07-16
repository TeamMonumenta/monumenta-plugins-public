package com.playmonumenta.plugins.abilities;

import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public interface MultiLineDescription<T extends Ability> extends Description<T> {
	default List<Component> getLines() {
		return getLines(null, null);
	}

	default List<Component> getLines(@Nullable Player player) {
		return getLines(null, player);
	}

	List<Component> getLines(@Nullable T ability, @Nullable Player player);
}
