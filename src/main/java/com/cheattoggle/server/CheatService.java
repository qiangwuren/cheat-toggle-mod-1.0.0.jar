package com.cheattoggle.server;

import com.cheattoggle.CheatToggleMod;
import com.cheattoggle.CheatTogglePlatform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.Difficulty;

import java.util.Optional;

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
	 * 单人游戏下直接读取世界数据中的 {@code allowCommands} 标志。集成服务端必须通过
	 * {@code IntegratedServer#setWorldAllowCommands} 修改该标志，它会同时刷新玩家权限
	 * （下发 op-level 事件）并重建指令树。</p>
	 */
	public static void setCheats(MinecraftServer server, boolean enable) {
		applyAllowCommands(server, enable);

		if (enable) {
			ensureCommandPermission(server);
		} else {
			removeHostOperatorEntry(server);
		}

		save(server);
	}

	/**
	 * 修改世界难度；极限模式下通过临时清除 hardcore 标志绕过强制 HARD 的限制。
	 */
	public static void setDifficulty(MinecraftServer server, Difficulty difficulty) {
		WorldSettingsAccess.withHardcoreDisabled(server, () -> server.setDifficulty(difficulty, true));
		save(server);
	}

	private static void applyAllowCommands(MinecraftServer server, boolean enable) {
		if (!CheatTogglePlatform.setWorldAllowCommands(server, enable)) {
			// 通用回退路径（例如没有客户端平台实现的集成服务端）
			server.getWorldData().setAllowCommands(enable);
			refreshPermissions(server);
		}
	}

	/**
	 * 26.4 正常情况下 allowCommands 会让单人主机获得 OWNER；若仍然没有命令权限，
	 * 说明该环境的权限同步没有生效，显式补一个 OWNER 的 op 记录作为兜底。
	 */
	private static void ensureCommandPermission(MinecraftServer server) {
		PlayerList playerList = server.getPlayerList();
		boolean granted = false;

		for (ServerPlayer player : playerList.getPlayers()) {
			if (!player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
				CheatToggleMod.LOGGER.warn(
					"Player {} still has no command permission after enabling cheats (allowCommands={}, singleplayerOwner={}, operator={}); granting operator permission as a fallback",
					player.getGameProfile().name(),
					server.getWorldData().isAllowCommands(),
					server.isSingleplayerOwner(player.nameAndId()),
					playerList.isOp(player.nameAndId()));
				playerList.op(player.nameAndId(), Optional.of(LevelBasedPermissionSet.OWNER), Optional.empty());
				granted = true;
			}
		}

		if (granted) {
			refreshPermissions(server);
		}
	}

	/**
	 * 关闭作弊时移除兜底 op 记录，保证权限不会残留。
	 * 当世界未把当前玩家认定为 singleplayer owner 时，单人在线玩家也需要清理。
	 */
	private static void removeHostOperatorEntry(MinecraftServer server) {
		PlayerList playerList = server.getPlayerList();
		boolean solePlayer = playerList.getPlayers().size() == 1;

		for (ServerPlayer player : playerList.getPlayers()) {
			if (server.isSingleplayerOwner(player.nameAndId()) || solePlayer) {
				playerList.deop(player.nameAndId());
			}
		}
	}

	private static void refreshPermissions(MinecraftServer server) {
		PlayerList playerList = server.getPlayerList();

		for (ServerPlayer player : playerList.getPlayers()) {
			// 26.4 的 sendPlayerPermissionLevel 会同时下发 op-level 事件和新的指令树
			playerList.sendPlayerPermissionLevel(player);
		}
	}

	private static void save(MinecraftServer server) {
		server.saveAllChunks(true, false, true);
	}
}
