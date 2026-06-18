package com.playmonumenta.plugins.bosses.bosses;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.SpellManager;
import com.playmonumenta.plugins.bosses.parameters.BossParam;
import com.playmonumenta.plugins.bosses.spells.Spell;
import com.playmonumenta.plugins.effects.PercentSpeed;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class UseItemBoss extends BossAbilityGroup {
	public static final String identityTag = "boss_use_item";
	private static final String SLOW_SOURCE = "UseItemBossSlow";

	public static class Parameters extends BossParameters {
		@BossParam(help = "Which hand is used")
		public Hand HAND = Hand.MAINHAND;

		@BossParam(help = "How much slowness to apply when using the item")
		public double SLOW = 0.5;
	}

	public enum Hand {
		MAINHAND(0),
		OFFHAND(1),
		;
		private final int mBitValue;

		Hand(int bitValue) {
			mBitValue = bitValue;
		}

		public int getBitValue() {
			return mBitValue;
		}
	}

	private final Parameters mParameters = new Parameters();

	public UseItemBoss(Plugin plugin, LivingEntity boss) {
		super(plugin, identityTag, boss);
		BossParameters.getParameters(boss, identityTag, mParameters);

		super.constructBoss(SpellManager.EMPTY, List.of(new Spell() {
			private final List<Player> mPlayersSeen = new ArrayList<>();
			@Override
			public void run() {
				Set<Player> trackedBy = boss.getTrackedBy();
				mPlayersSeen.forEach(trackedBy::remove);
				for (Player player : trackedBy) {
					sendMetadataPacket(player, boss.getEntityId(), true);
					mPlayersSeen.add(player);
				}
			}

			@Override
			public int cooldownTicks() {
				return 0;
			}
		}), 50, null, 0);

		plugin.mEffectManager.addEffect(boss, SLOW_SOURCE, new PercentSpeed(999999999, -mParameters.SLOW, SLOW_SOURCE));
	}

	@Override
	public void unload(UnloadReason reason) {
		super.unload(reason);
		if (!reason.entityStillValid()) {
			return;
		}
		for (Player player : mBoss.getTrackedBy()) {
			sendMetadataPacket(player, mBoss.getEntityId(), false);
		}
		mPlugin.mEffectManager.clearEffects(mBoss, SLOW_SOURCE);
	}

	private void sendMetadataPacket(Player receivingPlayer, int id, boolean using) {
		PacketContainer playerMetadataPacket = new PacketContainer(PacketType.Play.Server.ENTITY_METADATA);

		int handBit = 2 * mParameters.HAND.getBitValue();
		int usingBit = using ? 1 : 0;
		WrappedDataValue animationValue = new WrappedDataValue(8, WrappedDataWatcher.Registry.get(Byte.class, false), (byte) (handBit + usingBit));

		playerMetadataPacket.getIntegers().write(0, id);
		playerMetadataPacket.getDataValueCollectionModifier().write(0, List.of(animationValue));

		ProtocolLibrary.getProtocolManager().sendServerPacket(receivingPlayer, playerMetadataPacket, false);
	}

}
