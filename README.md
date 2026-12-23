# Cheat Toggle Mod

一个面向 **Minecraft 26.4 (Fabric)** 的单人游戏实用模组：无需退出世界，也不用 NBT 修改器，就能直接调整已创建存档的作弊状态、游戏难度和创造模式管理员物品分栏。

> 
>
> ⚠️ **仅适用于单人游戏**，多人服务器不可用。

## 功能

- **作弊热切换**：在已创建的世界中开启或关闭作弊，立即生效，无需保存退出。
- **难度调整**：直接修改世界难度，极限模式下同样可用。
- **管理员物品分栏**：按设置显示或隐藏创造模式物品栏中的管理员物品分栏。

## 实现原理

### 作弊开关

通过集成服务端的 `IntegratedServer#setWorldAllowCommands` 开启 / 关闭作弊（内部写入存档 `level.dat` 中的 `Data.allowCommands`）：

```
IntegratedServer.setWorldAllowCommands(enable)
  -> 重新下发玩家权限（sendPlayerPermissionLevel，含 op-level 事件）
  -> 重建客户端指令树（sendCommands）
  -> saveAllChunks(...)
```

26.4 的权限体系位于 `net.minecraft.server.permissions`：玩家权限由 `MinecraftServer#getProfilePermissions` 实时计算，单人游戏下直接读取世界数据中的 `allowCommands` 标志，因此无需重启世界。

### 难度调整

通过 `MinecraftServer#setDifficulty` 修改难度，并向所有已连接玩家广播更新。

极限模式下 `MinecraftServer#setDifficulty` 会把难度强制为 `HARD`。模组在调用前临时把 `LevelSettings.DifficultySettings.hardcore` 置为 `false`，调用结束后再依据**最新**状态恢复，从而在极限模式中也能调整难度。

> 该字段没有公开的写入入口，相关访问集中封装在 `WorldSettingsAccess` 一个类里。

### 管理员物品分栏

参考 [Wurst Client](https://github.com/Wurst-Imperium/Wurst-MC) 的 `CreativeModeInventoryScreenMixin`，通过客户端 Mixin 拦截 `hasPermissions()`，忽略 `canUseGameMasterBlocks()` 检查，仅由 `operatorItemsTab` 选项控制分栏可见性。

## 环境要求

| 项 | 版本 |
|---|---|
| Minecraft | **26.4** |
| Fabric Loader | `>= 0.20.1` |
| Fabric API | `0.169.3+26.4` |
| Java | `>= 25` |
| 游戏模式 | 仅单人游戏 |

## 构建

```bat
:: Windows
gradlew.bat build
```

```bash
# Linux / macOS
./gradlew build
```

构建产物：

- `build/libs/cheat-toggle-mod-1.1.0+mc26.4.jar` — 可直接放入游戏
- `build/libs/cheat-toggle-mod-1.1.0-sources.jar` — 源码包

构建产物不提交到仓库，发布时作为 [GitHub Releases](https://github.com/qiangwuren/cheat-toggle-mod-1.0.0.jar/releases) 附件上传。

首次构建会下载 Gradle、Loom、Minecraft 26.4 与 Fabric API，耗时取决于网络。

## 安装

1. 安装对应版本的 **Fabric Loader** 与 **Fabric API**
2. 把 `cheat-toggle-mod-1.1.0+mc26.4.jar` 放入 `.minecraft/mods/`
3. 启动游戏

## 项目结构

```
src/main/java/com/cheattoggle/
├── CheatToggleMod.java              入口，只注册指令
├── OperatorItemsTab.java            管理员物品分栏的待应用状态
├── command/CheatToggleCommands.java 指令树、单人校验、结果反馈
└── server/
    ├── CheatService.java            世界操作（作弊、难度）
    └── WorldSettingsAccess.java     hardcore 标志的唯一反射入口

src/client/java/com/cheattoggle/client/mixin/
└── CreativeModeInventoryScreenMixin.java
```

## 开发环境

| 组件 | 版本 |
|---|---|
| Gradle | 9.9.4（腾讯云镜像） |
| Fabric Loom | 1.20.1 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.169.3+26.4 |
| Java | 25（`--release 25`） |

已开启 Gradle 配置缓存、并行构建与构建缓存；依赖仓库使用 Fabric 官方源 + 国内镜像。

## 下载

所有版本统一发布在最新 Release：[v26.4（全部版本）](https://github.com/qiangwuren/cheat-toggle-mod-1.0.0.jar/releases/tag/v26.4)

| mod 版本 | Minecraft 版本 | 下载 |
|---|---|---|
| **1.1.0** | **26.4** | [cheat-toggle-mod-1.1.0+mc26.4.jar](https://github.com/qiangwuren/cheat-toggle-mod-1.0.0.jar/releases/download/v26.4/cheat-toggle-mod-1.1.0%2Bmc26.4.jar) |
| 1.0.1 | 26.3 | [cheat-toggle-mod-1.0.1+mc26.3.jar](https://github.com/qiangwuren/cheat-toggle-mod-1.0.0.jar/releases/download/v26.4/cheat-toggle-mod-1.0.1%2Bmc26.3.jar) |
| 1.0.0 | 26.2 | [cheat-toggle-mod-1.0.0.jar](https://github.com/qiangwuren/cheat-toggle-mod-1.0.0.jar/releases/download/v26.4/cheat-toggle-mod-1.0.0.jar) |

每个版本只保留一份 jar；历史版本也保留在各自的 Release 中。

## 分支说明

- `main`：最新版本（Minecraft 26.4）
- `26.3`：Minecraft 26.3 历史版本（保留一份 1.0.1 jar）
- `26.2`：Minecraft 26.2 历史版本（保留一份 1.0.0 jar）

历史分支保留对应版本的源码和一份 jar；可下载的全部版本统一汇总在最新 Release。

## 开源许可

本项目基于 [MIT License](LICENSE) 开源。

原作者：**qiangwuren**

## 免责声明

本模组仅用于单人游戏，请遵守游戏协议与服务器规则。

## 特别鸣谢

![感谢](icon/ds.png "所有代码都是他写的")

**特别鸣谢这一位开发者，所有代码都是他写的，为我节省了大量的时间。**
