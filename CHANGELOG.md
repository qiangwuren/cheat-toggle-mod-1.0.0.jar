# 更新日志 / Changelog

所有对项目的显著修改都会记录在此文件中。

格式基于 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/)，
并遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## [1.1.0] - 2026-12-12

### 变更

- 适配 Minecraft **26.4**
  （Fabric Loader 0.20.1 / Fabric API 0.169.3+26.4 / Fabric Loom 1.20.1 / Gradle 9.9.4 / Java 25）
- 优化代码结构：入口、指令、世界操作与设置访问分层，统一异常处理，移除空的客户端初始化器
- 移除无效的难度锁功能：删除 `lockdifficulty` 指令及相关逻辑，模组不再修改难度锁状态
- 构建产物不再提交到仓库，统一通过 GitHub Releases 发布

### 修复

- 修复 26.4 下指令参数序列化异常导致世界创建卡在“准备生成区域”的问题（改用 `BooleanArgument`）
- 修复开启作弊后命令权限未生效的问题：改用 26.4 原版 `IntegratedServer#setWorldAllowCommands` 同步权限，并增加权限校验与 op 记录兜底
- 修复个别实例中玩家未被识别为 singleplayer owner 时权限仍为 ALL 的问题：开启作弊时临时启用 guest command access，关闭时恢复

## [1.0.0] - 2026-07-31

### 新增
- `/cheattoggle cheats <true|false>` — 开启/关闭作弊，热加载生效
- `/cheattoggle lockdifficulty <true|false>` — 解锁/锁定难度
- `/cheattoggle difficulty <peaceful|easy|normal|hard>` — 修改难度，绕过极限模式限制
- `/cheattoggle operatoritems <true|false>` — 显示/隐藏管理员物品分栏
- 极限模式兼容：通过反射临时覆盖 hardcore 字段，允许修改难度后立即恢复

### 修复
- 修复 26.2 版本极限模式下无法直接开启作弊的问题
- 修复极限模式下修改难度被强制为 HARD 的问题
- 修复客户端 UI 将硬核模式视为难度锁定的问题
