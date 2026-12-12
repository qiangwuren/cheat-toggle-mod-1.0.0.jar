package com.cheattoggle.client.mixin;

import com.cheattoggle.OperatorItemsTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让创造模式物品栏的「管理员物品」分栏只由 {@code operatorItemsTab} 选项控制，
 * 忽略原版的权限检查。
 */
@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenMixin {
	@Inject(
		method = "hasPermissions(Lnet/minecraft/world/entity/player/Player;)Z",
		at = @At("RETURN"),
		cancellable = true
	)
	private void cheattoggle$applyOperatorItemsTab(Player player, CallbackInfoReturnable<Boolean> callback) {
		Minecraft minecraft = Minecraft.getInstance();
		Boolean pendingValue = OperatorItemsTab.consumePendingValue();

		if (pendingValue != null) {
			minecraft.options.operatorItemsTab().set(pendingValue);
			minecraft.options.save();
		}

		callback.setReturnValue(minecraft.options.operatorItemsTab().get());
	}
}
