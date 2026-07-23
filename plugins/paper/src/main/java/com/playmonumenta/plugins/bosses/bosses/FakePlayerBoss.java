package com.playmonumenta.plugins.bosses.bosses;

import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.bosses.SpellManager;
import com.playmonumenta.plugins.bosses.parameters.BossParam;
import com.playmonumenta.plugins.bosses.spells.SpellRunAction;
import com.playmonumenta.plugins.managers.PlayerSkinManager;
import com.playmonumenta.plugins.utils.NmsUtils;
import com.playmonumenta.plugins.utils.ScoreboardUtils;
import java.util.List;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

// Fake players are forced to count for Duelist ("humanlike")
public class FakePlayerBoss extends BossAbilityGroup {
	public static final String identityTag = "boss_player";
	private static final String DEFAULT_TEAM = ScoreboardUtils.PLAYER_PREFIX + NamedTextColor.WHITE;

	public static class Parameters extends BossParameters {
		@BossParam(help = "friendly name of the skin to apply like 'villager174'")
		public PlayerSkinManager.SkinData SKIN_NAME = PlayerSkinManager.fetchFallbackSkin();
		@BossParam(help = "display armor if set to true")
		public boolean SHOW_ARMOR = true;
		@BossParam(help = "override PEB, for what? ask USB idk")
		public boolean OVERRIDE_PEB = false;
	}

	public FakePlayerBoss(Plugin plugin, LivingEntity boss) {
		super(plugin, identityTag, boss);

		if (ScoreboardUtils.getEntityTeam(boss) == null) {
			// backed by ScoreboardUtils#createGlobalTeams()
			ScoreboardUtils.addEntityToTeam(boss, DEFAULT_TEAM);
		}

		super.constructBoss(SpellManager.EMPTY, List.of(new SpellRunAction(() -> {
			boss.setRotation(NmsUtils.getVersionAdapter().getHeadYaw(boss), boss.getPitch());
		})), 0, null, 0, 1);
	}

	public static boolean is(Entity entity) {
		return entity.getScoreboardTags().contains(identityTag);
	}

	public static String convertIdToFakeName(int entityId) {
		return "|npc_" + Integer.toString(entityId, 36);
	}
}
