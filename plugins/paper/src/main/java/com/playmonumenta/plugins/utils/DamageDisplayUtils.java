package com.playmonumenta.plugins.utils;

import com.bergerkiller.bukkit.common.wrappers.ChatText;
import com.playmonumenta.plugins.Plugin;
import com.playmonumenta.plugins.classes.ClassAbility;
import com.playmonumenta.plugins.displays.VirtualDisplay;
import com.playmonumenta.plugins.events.DamageEvent;
import com.playmonumenta.plugins.events.DamageEvent.DamageType;
import com.playmonumenta.plugins.server.properties.ServerProperties;
import it.unimi.dsi.fastutil.Pair;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class DamageDisplayUtils {
	private static final DecimalFormat DAMAGE_FORMAT_LOW = new DecimalFormat("#.#");
	private static final DecimalFormat DAMAGE_FORMAT_HIGH = new DecimalFormat("###,###");
	private static final double DAMAGE_THRESHOLD = 35;
	private static final double[] DAMAGE_THRESHOLD_LOG = {
		Math.log1p(DAMAGE_THRESHOLD),
		Math.log1p(DAMAGE_THRESHOLD * 2),
		Math.log1p(DAMAGE_THRESHOLD * 3),
	};
	private static final char[] SI_SYMBOLS = {'k', 'M', 'G', 'T', 'P'};

	private static final Color FULL_COLOR = Color.LIME;
	private static final Color MID_COLOR = Color.fromRGB(0xffaa00);
	private static final Color EMPTY_COLOR = Color.RED;

	public static final String SHOW_SPLASH_SCORE = "DamageSplash";
	public static final String NAMETAG_SHOW_HEALTH = "MobHealthInName";
	public static final String SHOW_SPLASH_PERM = "monumenta.damagesplash";
	public static final String HEALTH_DISPLAY_PERM = "monumenta.mobhealthdisplay";

	private static final Map<Player, DamageInfo> damageInTick = new HashMap<>();

	private static double count = 0;

	private enum Source {
		// Damage Types
		MELEE(DamageType.MELEE, TextColor.color(0xffc8d8), NamedTextColor.RED),
		PROJECTILE(DamageType.PROJECTILE, TextColor.color(0xb6f6f6), NamedTextColor.DARK_AQUA),
		MAGIC(DamageType.MAGIC, TextColor.color(0xf9c3ff), NamedTextColor.DARK_PURPLE),
		OTHER(DamageType.OTHER, TextColor.color(0xf2f0ef), NamedTextColor.WHITE),
		THORNS(DamageType.THORNS, TextColor.color(0xbaffba), NamedTextColor.DARK_GREEN),
		FIRE(DamageType.FIRE, NamedTextColor.GOLD, TextColor.color(0xe15c00)),
		AILMENT(DamageType.AILMENT, NamedTextColor.DARK_GRAY, NamedTextColor.DARK_GRAY),
		// Class Abilities
		ERUPTION(DamageType.BLAST, TextColor.color(0xfca554), NamedTextColor.GOLD),
		QUAKE_MELEE(DamageType.MELEE, OTHER.mColor, OTHER.mIconColor),
		QUAKE_PROJ(DamageType.PROJECTILE, OTHER.mColor, OTHER.mIconColor),
		REFLECTION("\uD83D\uDEE1", OTHER.mColor, OTHER.mIconColor),
		BLEEDING("❣", TextColor.color(0xff5581), TextColor.color(0xdd184b)),
		;

		private final String mIcon;
		private final TextColor mColor;
		private final TextColor mIconColor;

		Source(String icon, TextColor color, TextColor iconColor) {
			this.mIcon = icon;
			this.mColor = color;
			this.mIconColor = iconColor;
		}

		Source(DamageType type, TextColor color, TextColor iconColor) {
			this(type.getIcon(), color, iconColor);
		}

		public static Source fromEvent(DamageEvent event) {
			return switch (event.getAbility()) {
				case ClassAbility.ERUPTION -> ERUPTION;
				case ClassAbility.QUAKE_MELEE -> QUAKE_MELEE;
				case ClassAbility.QUAKE_PROJ -> QUAKE_PROJ;
				case ClassAbility.INFERNO -> FIRE;
				case ClassAbility.TRIVIUM -> MAGIC;
				case ClassAbility.REFLECTION -> REFLECTION;
				case ClassAbility.BLEEDING -> BLEEDING;
				case null, default -> switch (event.getType()) {
					case DamageType.MELEE_SKILL,
					     DamageType.MELEE_ENCH,
					     DamageType.MELEE -> MELEE;
					case DamageType.PROJECTILE_SKILL,
					     DamageType.PROJECTILE_ENCH,
					     DamageType.PROJECTILE -> PROJECTILE;
					case DamageType.MAGIC -> MAGIC;
					case DamageType.THORNS -> THORNS;
					case DamageType.FIRE -> FIRE;
					case DamageType.AILMENT -> AILMENT;
					case DamageType.UNSCALABLE_SKILL,
					     DamageType.UNSCALABLE_ENCH,
					     DamageType.UNSCALABLE,
					     DamageType.TRUE,
					     DamageType.OTHER,
					     DamageType.BLAST,
					     DamageType.FALL -> OTHER;
				};
			};
		}
	}

	private static class DamageInfo {
		private static final EnumSet<ClassAbility> REPETITIVE_DOT_ABILITIES = EnumSet.of(
			ClassAbility.HUNTING_COMPANION,
			ClassAbility.SCORCHED_EARTH,
			ClassAbility.BRUTAL_ALCHEMY,
			ClassAbility.VOLATILE_REACTION_DOT,
			ClassAbility.ELEMENTAL_SPIRIT_ICE,
			ClassAbility.FLAME_TOTEM,
			ClassAbility.INTERCONNECTED_HAVOC,
			ClassAbility.SPIRITUAL_COMBOS,
			ClassAbility.DECAYED_TOTEM,
			ClassAbility.SPIRITCATCHER_ORBS,
			ClassAbility.ILLUMINATE_DOT,
			ClassAbility.CURSED_WOUND_DOT,
			ClassAbility.WITHERING_GAZE,
			ClassAbility.QUIVER_STORM,
			ClassAbility.SPELLSHOCK_ARCANE
		);

		// [Damagee: <Non-Dot Damage, Dot Damage>]
		private final Map<LivingEntity, Pair<Map<Source, Double>, Map<Source, Double>>> mDamageEventMap = new HashMap<>();

		public void add(DamageEvent event) {
			double damage = event.getFinalDamage(true);
			if (damage < 0.1 || event.isExecution()) {
				return;
			}
			boolean isDoT = isLikelyDoT(event);
			var pair = mDamageEventMap.computeIfAbsent(event.getDamagee(), k ->
				Pair.of(new EnumMap<>(Source.class), new EnumMap<>(Source.class))
			);
			Map<Source, Double> map = isDoT ? pair.second() : pair.first();
			map.compute(Source.fromEvent(event), (k, v) -> {
				if (v == null) {
					return damage;
				}
				return v + damage;
			});
		}

		private static boolean isLikelyDoT(DamageEvent event) {
			DamageType type = event.getType();
			if (type == DamageType.AILMENT || type == DamageType.FIRE) {
				return true;
			}
			ClassAbility ca = event.getAbility();
			return event.getDamage() < 0.5 || REPETITIVE_DOT_ABILITIES.contains(ca);
		}

		public void wrapUp(Player player, boolean compact) {
			mDamageEventMap.forEach((damagee, pair) -> {
				if (!player.getWorld().equals(damagee.getWorld())) {
					return;
				}
				int region = ServerProperties.getRegionNumber(player);
				compileSplash(player, damagee, false, compact, region, pair.first());
				compileSplash(player, damagee, true, compact, region, pair.second());
			});
			mDamageEventMap.clear();
		}

		private static void compileSplash(Player player, LivingEntity damagee, boolean isDoT, boolean compact, int region, Map<Source, Double> damageMap) {
			if (damageMap.isEmpty()) {
				return;
			}
			double totalDamage = 0;
			List<Component> splashComponents = new ArrayList<>();
			if (compact) {
				for (var entry : damageMap.entrySet()) {
					totalDamage += entry.getValue();
				}
				splashComponents.add(getSplashComponent(formatSplashNumber(totalDamage), NamedTextColor.RED, "", NamedTextColor.RED));
			} else {
				for (var entry : damageMap.entrySet()) {
					Source source = entry.getKey();
					double damage = entry.getValue();
					splashComponents.add(getSplashComponent(formatSplashNumber(damage), source.mColor, source.mIcon, source.mIconColor));
					totalDamage += damage;
				}
			}

			double damageThresholdLog = DAMAGE_THRESHOLD_LOG[region - 1];
			double damageThreshold = DAMAGE_THRESHOLD * region;

			float linearRatio = (float) (totalDamage / damageThreshold);
			float ratio = (float) (linearRatio > 1 ? Math.log1p(totalDamage) / damageThresholdLog : Math.sqrt(linearRatio));

			Component splashText = Component.join(JoinConfiguration.separator(Component.text("  ")), splashComponents)
				.decoration(TextDecoration.BOLD, linearRatio > 1.25);

			showSplash(player, damagee, isDoT, ratio, splashText);
		}
	}

	public static void onDamage(DamageEvent event) {
		LivingEntity damagee = event.getDamagee();
		if (!EntityUtils.isHostileMob(damagee)) {
			return;
		}
		if (!(event.getSource() instanceof Player player)) {
			return;
		}

		Plugin plugin = Plugin.getInstance();
		int splashMode = splashMode(player);
		if (splashMode > 0) {
			damageInTick.computeIfAbsent(player, k -> new DamageInfo()).add(event);
		}

		String splashMeta = "Splash" + player.getName();
		if (MetadataUtils.checkOnceThisTick(plugin, damagee, splashMeta)) {
			Bukkit.getScheduler().runTask(plugin, () -> {
				if (splashMode <= 0) {
					return;
				}
				@Nullable
				DamageInfo damageInfo = damageInTick.remove(player);
				if (damageInfo == null) {
					// God knows how this happens
					return;
				}
				damageInfo.wrapUp(player, splashMode == 1);
				MetadataUtils.removeMetadata(damagee, splashMeta);
			});
		}
	}

	public static void onHeal(EntityRegainHealthEvent event) {
		if (!(event.getEntity() instanceof LivingEntity le)
			|| event.getEntity() instanceof Player
			|| !EntityUtils.isHostileMob(le)
		) {
			return;
		}
		for (Player player : le.getTrackedBy()) {
			if (splashMode(player) <= 0) {
				continue;
			}
			double heal = event.getAmount();
			showSplash(player, le, heal < 8, (float) Math.log1p(heal) / 3, Component.text(formatSplashNumber(heal) + " ❤", NamedTextColor.GREEN));
		}
	}

	private static void showSplash(Player player, LivingEntity damagee, boolean isDoT, float ratio, Component splashText) {
		int duration = isDoT ? 16 : 25;
		float initialScale = isDoT ? 1.1f : ratio + 0.5f;

		double cappedHeight = Math.min(damagee.getHeight(), 2);
		Location heightLoc = damagee.getLocation().add(0, cappedHeight / 2, 0);
		Location eyeLocation = player.getEyeLocation();
		Vector dir = LocationUtils.getDirectionTo(eyeLocation, heightLoc);
		double width = damagee.getWidth();
		double offsetHorizontal = FastUtils.cos(count) * 0.6;
		if (isDoT) {
			offsetHorizontal += FastUtils.randomSign() * 0.8;
		}
		double sin = FastUtils.sin(count * 0.6667);
		double randomVertical = sin * 0.2 + Math.signum(sin) * (1 - Math.min(1, ratio)) * 0.25;
		double offsetVertical = 0.1 + cappedHeight * randomVertical;
		count += initialScale;

		Location loc = heightLoc.clone()
			.add(dir.clone().rotateAroundY(offsetHorizontal).multiply(width / 2 + 0.8))
			.add(0, offsetVertical, 0);

		new VirtualDisplay<>(TextDisplay.class, textDisplay -> {
			textDisplay.setAlignment(TextDisplay.TextAlignment.CENTER);
			textDisplay.text(splashText);
			textDisplay.setBillboard(Display.Billboard.CENTER);
			textDisplay.setDefaultBackground(false);
			textDisplay.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
			textDisplay.setShadowed(true);
			textDisplay.setBrightness(new Display.Brightness(13, 13));
			if (isDoT) {
				textDisplay.setTextOpacity((byte) 192);
			}
			textDisplay.setTransformation(new Transformation(
				new Vector3f(),
				new Quaternionf(),
				new Vector3f(initialScale),
				new Quaternionf()
			));
		})
			.delay(duration - 5)
			.frame(5, textDisplay -> {
				textDisplay.setTransformation(new Transformation(
					new Vector3f(),
					new Quaternionf(),
					new Vector3f(),
					new Quaternionf()
				));
			})
			.play(player, loc);
	}

	private static String formatSplashNumber(double damage) {
		DecimalFormat formatter = damage < 10 ? DAMAGE_FORMAT_LOW : DAMAGE_FORMAT_HIGH;
		return formatter.format(damage);
	}

	public static String compactFormat(double num) {
		double current = num;
		if (current < 1000) {
			return "%.0f".formatted(current);
		}
		for (char symbol : SI_SYMBOLS) {
			current /= 1000;
			if (current < 1000) {
				return "%.1f%s".formatted(current, symbol);
			}
		}
		return "A really fat hp bar";
	}

	private static Component getSplashComponent(String damageText, TextColor color, String symbol, TextColor symbolColor) {
		Component splashText = Component.text(damageText, color);
		if (!symbol.isEmpty()) {
			splashText = splashText.append(Component.text(" " + symbol, symbolColor));
		}
		return splashText;
	}

	// For use in packets only!
	public static ChatText getModifiedName(LivingEntity entity, MobHealthMode mode, boolean invulnerable) {
		if (mode == MobHealthMode.HIDDEN || EntityUtils.isTrainingDummy(entity)) {
			return ChatText.fromComponent(NmsUtils.getVersionAdapter().toVanillaChatComponent(entity.name()));
		}
		double hp = Math.ceil(entity.getHealth());
		double maxHp = Math.ceil(EntityUtils.getMaxHealth(entity));
		Style style = invulnerable ?
			Style.style(NamedTextColor.AQUA, TextDecoration.BOLD) :
			Style.style(TextColor.color(getColor(hp, maxHp).asRGB()));

		Component healthInfo = Component.text("«").style(Style.style()
				.color(NamedTextColor.GRAY)
				.decoration(TextDecoration.BOLD, false)
				.decoration(TextDecoration.ITALIC, false)
				.decoration(TextDecoration.OBFUSCATED, false)
			).append(Component.text(DAMAGE_FORMAT_HIGH.format(hp), style))
			.append(Component.text("/"))
			.append(Component.text(DAMAGE_FORMAT_HIGH.format(maxHp), style))
			.append(Component.text("»"));

		return mode == MobHealthMode.NO_NAME ?
			ChatText.fromComponent(NmsUtils.getVersionAdapter().toVanillaChatComponent(getTag(entity, healthInfo))) :
			ChatText.fromComponent(NmsUtils.getVersionAdapter().appendEntityName(entity, Component.text("\n").append(healthInfo)));
	}

	private static Component getTag(LivingEntity entity, Component healthInfo) {
		if (EntityUtils.isBoss(entity)) {
			return Component.text("ʙᴏss", NamedTextColor.DARK_RED)
				.appendNewline()
				.append(healthInfo);
		}
		if (EntityUtils.isElite(entity)) {
			return Component.text("ᴇʟɪᴛᴇ", NamedTextColor.GOLD)
				.appendNewline()
				.append(healthInfo);
		}
		return healthInfo;
	}

	public static int splashMode(Player player) {
		if (!player.hasPermission(SHOW_SPLASH_PERM)) {
			return 0;
		}
		return ScoreboardUtils.getScoreboardValue(player, SHOW_SPLASH_SCORE).orElse(0);
	}

	public enum MobHealthMode {
		HIDDEN,
		FULL,
		NO_NAME,
		;
	}

	public static MobHealthMode mobHealthMode(Player player) {
		if (!player.hasPermission(HEALTH_DISPLAY_PERM)) {
			return MobHealthMode.HIDDEN;
		}
		int score = ScoreboardUtils.getScoreboardValue(player, NAMETAG_SHOW_HEALTH).orElse(0);
		MobHealthMode[] values = MobHealthMode.values();
		return values[Math.clamp(score, 0, values.length - 1)];
	}

	private static Color getColor(double hp, double maxHp) {
		if (hp <= 0.001) {
			return Color.MAROON;
		}
		double ratio = hp / maxHp;
		if (ratio >= 0.5) {
			return ParticleUtils.getTransition(MID_COLOR, FULL_COLOR, (ratio - 0.5) * 2);
		} else {
			return ParticleUtils.getTransition(EMPTY_COLOR, MID_COLOR, ratio * 2);
		}
	}
}
