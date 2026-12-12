package com.cheattoggle;

import com.cheattoggle.command.CheatToggleCommands;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 模组入口：只负责注册指令，具体逻辑见
 * {@link CheatToggleCommands}、{@code com.cheattoggle.server.CheatService}。
 */
public final class CheatToggleMod implements ModInitializer {
	public static final String MOD_ID = "cheattoggle";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			CheatToggleCommands.register(dispatcher));
	}
}
