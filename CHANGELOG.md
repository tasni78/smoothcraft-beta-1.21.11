# SmoothCraft 更新记录

本项目遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## [1.0.0-beta.3] - 2026-12-20

### 修复

- **设置界面在游戏内打开/点击时闪退**（`Can only blur once per frame`）
  1.21.11 的 `Screen.renderWithTooltip` 会先自动调用 `renderBackground`（包含背景模糊），再调 `render`；
  设置界面又在 `render` 里手动调了一次 `renderBackground`，同一帧模糊两次直接抛异常。
  主菜单没有世界时走全景分支没暴露，游戏内必现。
  修复：`render` 里不再重复调用 `renderBackground`（背景由外层统一画）。

### 测试

- 新增 Fabric Client GameTest（`runClientGameTest`）：自动建世界、游戏内打开设置界面、
  翻页、保存并关闭，用于回归渲染路径（复现并验证了本次闪退）。

## [1.0.0-beta.2] - 2026-12-19

### 新增

- **游戏内设置界面（F6）**
  四页布局，覆盖 1.21.11 分支已实现的所有功能：
  - 渲染：实体剔除、各分类距离、名牌距离、阴影剔除、玩家永远渲染
  - 粒子与画面：粒子预算、预算联动、粒子距离过滤、关闭云层
  - 守护与服务端：帧率守护、目标帧率、收缩下限、服务端降频阈值与距离
  - 面板外观：面板开关、缩放、背景不透明度、重置位置
  改动即时生效；点「保存并关闭」或按 Esc 写入文件；「取消」从磁盘还原。

## [1.0.0-beta.1] - 2026-12-13

### 新增

- **1.21.11 移植版首次发布**。核心优化从 26.1.2 主线重新对接：
  - 实体渲染剔除（`EntityRenderer#shouldRender`）
  - 阴影距离剔除（`EntityRenderer#getShadowRadius`）
  - 名牌距离限制（`EntityRenderer#hasLabel`）
  - 粒子总量限制（`ParticleManager#addParticle(Particle)`）
  - 粒子距离过滤（`ParticleManager#addParticle(ParticleEffect, …)`）
  - 云层跳过（`CloudRenderer#renderClouds`）
  - 帧率守护 / 自适应距离收缩
  - 性能面板（Fabric `HudRenderCallback`）
  - 服务端 MSPT 降频（`ServerWorld#tickEntity`）+ `/smoothcraft` 命令

### 说明

- 1.21.11 使用 Yarn 映射，26.1.2 主线使用官方映射，因此同名 API 的包名/方法名多有差异，本版本是按 1.21.11 的实际签名重新实现的。
- 以下主线功能暂未移植：游戏内设置界面、HUD 拖动编辑、区块编译节流、入场加载优化、掉落物份数压制。
- 快捷键：F7 热重载 / F8 面板 / F9 总开关。
