package com.cheattoggle.server;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.storage.PrimaryLevelData;

import java.lang.reflect.Field;

/**
 * 集中封装对 {@link PrimaryLevelData} 私有 {@code settings} 字段的访问。
 *
 * <p>Minecraft 26.4 没有提供修改 {@code LevelSettings.DifficultySettings.hardcore}
 * 的公开入口：{@code LevelSettings} 是不可变记录，而 {@link PrimaryLevelData}
 * 只暴露 getter。极限模式下 {@code MinecraftServer#setDifficulty} 会把难度强制为
 * {@code HARD}，因此修改难度前需要临时把 hardcore 标志置为 {@code false}，
 * 修改完成后依据「最新」的 settings 恢复该标志（不能回写旧对象，否则会把刚设置的
 * 难度一起还原）。</p>
 */
public final class WorldSettingsAccess {
	private static volatile Field cachedSettingsField;

	private WorldSettingsAccess() {
	}

	/**
	 * 在 hardcore 临时关闭的窗口内执行 {@code action}；结束后恢复原始 hardcore 值。
	 */
	public static void withHardcoreDisabled(MinecraftServer server, Runnable action) {
		PrimaryLevelData worldData = (PrimaryLevelData) server.getWorldData();
		boolean hardcore = worldData.getLevelSettings().difficultySettings().hardcore();

		if (!hardcore) {
			action.run();
			return;
		}

		writeSettings(worldData, copyWithHardcore(worldData.getLevelSettings(), false));
		try {
			action.run();
		} finally {
			// action 可能已修改难度，必须基于最新 settings 恢复 hardcore
			writeSettings(worldData, copyWithHardcore(worldData.getLevelSettings(), hardcore));
		}
	}

	private static LevelSettings copyWithHardcore(LevelSettings settings, boolean hardcore) {
		LevelSettings.DifficultySettings difficulty = settings.difficultySettings();

		return new LevelSettings(
			settings.levelName(),
			settings.gameType(),
			new LevelSettings.DifficultySettings(difficulty.difficulty(), hardcore, difficulty.locked()),
			settings.allowCommands(),
			settings.dataConfiguration()
		);
	}

	private static void writeSettings(PrimaryLevelData worldData, LevelSettings settings) {
		try {
			settingsField().set(worldData, settings);
		} catch (IllegalAccessException exception) {
			throw new IllegalStateException("无法写入 PrimaryLevelData.settings", exception);
		}
	}

	private static Field settingsField() {
		Field field = cachedSettingsField;

		if (field == null) {
			try {
				field = PrimaryLevelData.class.getDeclaredField("settings");
				field.setAccessible(true);
				cachedSettingsField = field;
			} catch (NoSuchFieldException exception) {
				throw new IllegalStateException(
					"Minecraft 26.4 中不存在 PrimaryLevelData.settings 字段，模组需要更新", exception);
			}
		}

		return field;
	}
}
