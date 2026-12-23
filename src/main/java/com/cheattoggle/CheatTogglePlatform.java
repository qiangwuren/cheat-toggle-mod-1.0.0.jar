package com.cheattoggle;

import net.minecraft.server.MinecraftServer;

import java.util.function.BiPredicate;

/**
 * 平台相关的出口：让主源码集在不直接依赖客户端类的情况下，
 * 使用集成服务端（IntegratedServer）的原版 API。
 */
public final class CheatTogglePlatform {
	private static volatile BiPredicate<MinecraftServer, Boolean> worldAllowCommandsSetter;

	private CheatTogglePlatform() {
	}

	public static void registerWorldAllowCommandsSetter(BiPredicate<MinecraftServer, Boolean> setter) {
		worldAllowCommandsSetter = setter;
	}

	/**
	 * @return true 表示已由平台实现处理；false 表示调用方需要走通用回退路径。
	 */
	public static boolean setWorldAllowCommands(MinecraftServer server, boolean enable) {
		BiPredicate<MinecraftServer, Boolean> setter = worldAllowCommandsSetter;
		return setter != null && setter.test(server, enable);
	}
}
