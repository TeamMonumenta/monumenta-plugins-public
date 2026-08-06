package com.playmonumenta.plugins.delves.abilities;

import com.playmonumenta.plugins.particle.PartialParticle;
import com.playmonumenta.plugins.utils.EntityUtils;
import com.playmonumenta.plugins.utils.LocationUtils;
import java.util.ArrayList;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Slime;

public class Infantilize {

	public static Component[] rankDescription(int level) {
		return new Component[]{
			Component.text("Turn all applicable mobs (eg. Zombies, Husks, Turtles) into babies"),
			Component.text("For slimes, decrease their size by 1 instead")
		};
	}

	public static void applyModifiers(LivingEntity mob, int level) {
		if (level == 0) {
			return;
		}
		ArrayList<LivingEntity> entities = new ArrayList<>();
		EntityUtils.getStackedMobsAbove(mob, entities);
		for (LivingEntity entity : entities) {
			if (entity instanceof Ageable ageable) {
				ageable.setBaby();
				double width = entity.getWidth();
				Location loc = LocationUtils.getHalfHeightLocation(entity);
				World world = entity.getWorld();
				world.playSound(loc, Sound.ENTITY_PANDA_SNEEZE, SoundCategory.HOSTILE, 0.6f, 0.8f);
				world.playSound(loc, Sound.ENTITY_PANDA_AMBIENT, SoundCategory.HOSTILE, 1.0f, 1.0f, 12);
				world.playSound(loc, Sound.ENTITY_PANDA_AMBIENT, SoundCategory.HOSTILE, 0.9f, 0.8f, 10);

				new PartialParticle(Particle.VILLAGER_HAPPY, loc, 20)
					.delta(width / 3, 0.5, width / 3)
					.extra(0.1)
					.spawnAsEntityActive(entity);
			}
			if (entity instanceof Slime slime) {
				slime.setSize(Math.max(0, slime.getSize() - 2));
			}
		}
	}
}
