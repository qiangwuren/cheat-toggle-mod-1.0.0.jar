package com.cheattoggle.client;

import com.cheattoggle.CheatToggleMod;
import com.cheattoggle.CheatTogglePlatform;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.permissions.Permissions;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 注册集成服务端的平台实现：开启 / 关闭作弊走原版
 * {@link IntegratedServer#setWorldAllowCommands(boolean)}，
 * 它会更新 allowCommands、刷新玩家权限并重新下发指令树。
 */
public final class CheatToggleModClient implements ClientModInitializer {
	private static final Map<IntegratedServer, Boolean> RESTORE_GUEST_COMMAND_ACCESS = new WeakHashMap<>();

	@Override
	public void onInitializeClient() {
		CheatTogglePlatform.registerWorldAllowCommandsSetter((server, enable) -> {
			if (server instanceof IntegratedServer integratedServer) {
				integratedServer.setWorldAllowCommands(enable);

				if (enable) {
					enableGuestCommandAccessIfNeeded(integratedServer);
				} else {
					restoreGuestCommandAccess(integratedServer);
				}

				return true;
			}

			return false;
		});
	}

	private static void enableGuestCommandAccessIfNeeded(IntegratedServer server) {
		var missingPlayer = server.getPlayerList().getPlayers().stream()
			.filter(player -> !player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
			.findFirst().orElse(null);

		if (missingPlayer == null || server.getGuestCommandAccess()) {
			return;
		}

		// 26.4: getCustomPermissionLevel() returns ALL when allowCommands=true and
		// guestCommandAccess=false. If the player is not accepted as the singleplayer
		// owner, that branch overrides the OWNER entry in ops.json. Enable guest
		// command access for this session so the player gets GAMEMASTER instead.
		CheatToggleMod.LOGGER.warn(
			"Enabling guest command access for this session because the singleplayer host still has no command permission (allowCommands={}, singleplayerOwner={}, operator={})",
			server.getWorldData().isAllowCommands(),
			server.isSingleplayerOwner(missingPlayer.nameAndId()),
			server.getPlayerList().isOp(missingPlayer.nameAndId()));
		RESTORE_GUEST_COMMAND_ACCESS.put(server, false);
		server.setGuestCommandAccess(true);
	}

	private static void restoreGuestCommandAccess(IntegratedServer server) {
		Boolean previous = RESTORE_GUEST_COMMAND_ACCESS.remove(server);

		if (previous != null) {
			server.setGuestCommandAccess(previous);
		}
	}
}
