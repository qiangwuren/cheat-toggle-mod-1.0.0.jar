package com.cheattoggle;

/**
 * 管理员物品分栏的待应用状态。
 *
 * <p>指令在主线程写入，客户端 {@code CreativeModeInventoryScreenMixin}
 * 在下次打开物品栏时读取并消费，因此使用 {@code volatile} 保证可见性。</p>
 */
public final class OperatorItemsTab {
	private static volatile Boolean pendingValue;

	private OperatorItemsTab() {
	}

	public static void request(boolean visible) {
		pendingValue = visible;
	}

	/**
	 * 取出并清空待应用的值；没有待应用的值时返回 {@code null}。
	 */
	public static Boolean consumePendingValue() {
		Boolean value = pendingValue;
		pendingValue = null;
		return value;
	}
}
