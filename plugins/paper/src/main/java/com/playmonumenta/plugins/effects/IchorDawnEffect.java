package com.playmonumenta.plugins.effects;

import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.listeners.IchorListener;
import com.playmonumenta.plugins.particle.PPCircle;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public class IchorDawnEffect extends Effect {
	public static final String effectID = "IchorDawnEffect";
	private static final String SOURCE_DAWN_HEALING = "IchorDawnHealing";
	private final double mHealing;
	private boolean mWasHit;

	public IchorDawnEffect(Player player, int duration, double healing) {
		super(duration, effectID);
		mHealing = healing;
		mWasHit = false;

		EffectManager.getInstance().clearEffects(player, SOURCE_DAWN_HEALING);
		EffectManager.getInstance().addEffect(player, SOURCE_DAWN_HEALING, new PercentHeal(this.getDuration(), mHealing).displays(false));

		new PPCircle(Particle.REDSTONE, player.getLocation().add(new Vector(0, 2.5, 0)), 1).ringMode(true).count(15).data(new Particle.DustOptions(Color.fromRGB(255, 250, 150), 1.1f)).spawnAsPlayerPassive(player);
		player.playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.PLAYERS, 0.3f, 1.2f);
	}

	@Override
	public void onHurt(LivingEntity entity, DamageEvent event) {
		if (mWasHit || !(entity instanceof Player player)) {
			return;
		}
		mWasHit = true;

		EffectManager.getInstance().clearEffects(player, SOURCE_DAWN_HEALING);
		EffectManager.getInstance().addEffect(player, SOURCE_DAWN_HEALING, new PercentHeal(this.getDuration(), mHealing / 2).displays(false));

		new PPCircle(Particle.REDSTONE, entity.getLocation().add(new Vector(0, 2.5, 0)), 1).ringMode(true).count(15).data(new Particle.DustOptions(Color.fromRGB(204, 200, 120), 1.1f)).spawnAsPlayerPassive(player);
		player.playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.PLAYERS, 0.3f, 0.8f);
	}

	@Override
	public String toString() {
		return String.format("IchorDawnEffect duration:%d", this.getDuration());
	}

	@Override
	public @Nullable String getDisplayedName() {
		return IchorListener.ITEM_NAME + " - Dawnbringer";
	}

	@Override
	public boolean isBuff() {
		return true;
	}
}
