# SmoothCraft 更新记录

本项目遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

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
