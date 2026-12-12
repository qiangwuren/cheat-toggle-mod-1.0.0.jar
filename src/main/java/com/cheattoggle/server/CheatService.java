package com.cheattoggle.server;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.Difficulty;

/**
 * 与指令解析无关的世界操作。
 *
 * <p>所有方法都只做一件事，便于单独测试与复用；成功提示由指令层负责。</p>
 */
public final class CheatService {
	private CheatService() {
	}

	/**
	 * 开启 / 关闭作弊并立即生效，无需退出世界。
	 *
	 * <p>26.4 的权限由 {@code MinecraftServer#getProfilePermissions} 实时计算，
	 * 单人游戏下直接读取世界数据中的 {@code allowCommands} 标志。因此写入世界数据后，
	 * 重新下发权限并重建指令树即可完成热切换。</p>
	 */
	public static void setCheats(MinecraftServer server, boolean enable) {
		server.getWorldData().setAllowCommands(enable);
		refreshPermissions(server);
		save(server);
	}

	/**
	 * 修改世界难度；极限模式下通过临时清除 hardcore 标志绕过强制 HARD 的限制。
	 */
	public static void setDifficulty(MinecraftServer server, Difficulty difficulty) {
		WorldSettingsAccess.withHardcoreDisabled(server, () -> server.setDifficulty(difficulty, true));
		save(server);
	}

	private static void refreshPermissions(MinecraftServer server) {
		PlayerList playerList = server.getPlayerList();

		for (ServerPlayer player : playerList.getPlayers()) {
			playerList.sendPlayerPermissionLevel(player);
			server.getCommands().sendCommands(player);
		}
	}

	private static void save(MinecraftServer server) {
		server.saveAllChunks(true, false, true);
	}
}
