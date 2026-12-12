package com.cheattoggle.command;

import com.cheattoggle.CheatToggleMod;
import com.cheattoggle.OperatorItemsTab;
import com.cheattoggle.server.CheatService;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;

/**
 * {@code /cheattoggle} 指令树的定义与执行。
 *
 * <p>只负责三件事：声明指令结构、校验单人游戏环境、把操作转交给
 * {@link CheatService} 并向玩家反馈结果。</p>
 *
 * <p>注意：26.4 起 {@code Commands.argument} 要求参数类型可序列化
 * （{@code SerializableArgument}）。Brigadier 的 {@code BoolArgumentType} 不满足该要求，
 * 使用它会在世界创建阶段抛出异常并导致加载卡死，因此布尔参数必须使用原版的
 * {@link BooleanArgument}。</p>
 */
public final class CheatToggleCommands {
	private static final String ARG_ENABLE = "enable";

	private CheatToggleCommands() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("cheattoggle")
			.then(Commands.literal("cheats")
				.then(Commands.argument(ARG_ENABLE, BooleanArgument.bool())
					.executes(context -> setCheats(context, BooleanArgument.getBool(context, ARG_ENABLE)))))
			.then(Commands.literal("difficulty")
				.then(Commands.literal("peaceful")
					.executes(context -> setDifficulty(context, Difficulty.PEACEFUL)))
				.then(Commands.literal("easy")
					.executes(context -> setDifficulty(context, Difficulty.EASY)))
				.then(Commands.literal("normal")
					.executes(context -> setDifficulty(context, Difficulty.NORMAL)))
				.then(Commands.literal("hard")
					.executes(context -> setDifficulty(context, Difficulty.HARD))))
			.then(Commands.literal("operatoritems")
				.then(Commands.argument(ARG_ENABLE, BooleanArgument.bool())
					.executes(context -> setOperatorItems(context, BooleanArgument.getBool(context, ARG_ENABLE)))))
		);
	}

	private static int setCheats(CommandContext<CommandSourceStack> context, boolean enable) {
		return execute(context, server -> {
			CheatService.setCheats(server, enable);
			return Component.literal("Cheats have been " + (enable ? "enabled" : "disabled") + " for this world");
		});
	}

	private static int setDifficulty(CommandContext<CommandSourceStack> context, Difficulty difficulty) {
		return execute(context, server -> {
			CheatService.setDifficulty(server, difficulty);
			return Component.literal("Difficulty set to " + difficulty.getDisplayName().getString());
		});
	}

	private static int setOperatorItems(CommandContext<CommandSourceStack> context, boolean enable) {
		return execute(context, server -> {
			OperatorItemsTab.request(enable);
			return Component.literal("Operator items tab " + (enable ? "shown" : "hidden"));
		});
	}

	/**
	 * 统一的单人游戏校验、异常处理与结果反馈。
	 */
	private static int execute(CommandContext<CommandSourceStack> context, CommandAction action) {
		CommandSourceStack source = context.getSource();
		MinecraftServer server = source.getServer();

		if (!server.isSingleplayer()) {
			source.sendFailure(Component.literal("This command is only available in single player mode"));
			return 0;
		}

		try {
			Component message = action.run(server);
			source.sendSuccess(() -> message, true);
			return 1;
		} catch (RuntimeException exception) {
			CheatToggleMod.LOGGER.error("Failed to apply /cheattoggle command", exception);
			source.sendFailure(Component.literal("Failed to apply the change; see the game log for details"));
			return 0;
		}
	}

	@FunctionalInterface
	private interface CommandAction {
		Component run(MinecraftServer server);
	}
}
