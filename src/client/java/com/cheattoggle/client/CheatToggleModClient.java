package com.cheattoggle.client;

import com.cheattoggle.CheatTogglePlatform;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.server.IntegratedServer;

/**
 * 注册集成服务端的平台实现：开启 / 关闭作弊走原版
 * {@link IntegratedServer#setWorldAllowCommands(boolean)}，
 * 它会更新 allowCommands、刷新玩家权限并重新下发指令树。
 */
public final class CheatToggleModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CheatTogglePlatform.registerWorldAllowCommandsSetter((server, enable) -> {
			if (server instanceof IntegratedServer integratedServer) {
				integratedServer.setWorldAllowCommands(enable);
				return true;
			}
			return false;
		});
	}
}
