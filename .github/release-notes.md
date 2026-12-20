# SmoothCraft 流畅工坊 v1.0.0-beta.3（1.21.11）

Minecraft **1.21.11** · Fabric Loader **0.20.1+** · Fabric API **0.140.2+1.21.11** · Java **21**

本次更新：**修复设置界面在游戏内打开/点击时的闪退。**

## 修复：`Can only blur once per frame`

### 现象

在游戏里按 `F6` 打开设置界面，一点按钮（翻页/复选框/滑块/保存）游戏就崩。

### 原因

1.21.11 的 `Screen.renderWithTooltip` 会**先自动调用一次 `renderBackground`**（里面带背景模糊），然后再调用 `render`。
设置界面又在 `render` 里手动调了一次 `renderBackground`，同一帧要求模糊两次，直接抛 `IllegalStateException: Can only blur once per frame`。

之前只在主菜单验证过，而主菜单（没有世界）走的是全景背景分支，不会触发模糊检查，所以没暴露出来。

### 修复

`render` 里不再重复调用 `renderBackground` —— 背景由 `renderWithTooltip` 统一负责。

## 验证

新增 Fabric Client GameTest（`runClientGameTest`）：自动创建世界 → 在游戏内打开设置界面 → 翻页 → 点「保存并关闭」，全程通过。

## 当前已包含的功能

| 功能 | 默认阈值 |
| --- | --- |
| 设置界面（F6，四页） | — |
| 实体渲染剔除 | 生物 80 / 掉落物 32 / 其他 96 格 |
| 阴影剔除 | 48 格 |
| 名牌距离限制 | 32 格 |
| 粒子总量限制 / 距离过滤 | 400 / 刻、24 格 |
| 云层跳过 | 默认关 |
| 帧率守护 | 目标 60 FPS |
| 服务端降频 | MSPT 阈值 45 ms |
| 性能面板 | F8 |

## 快捷键

- `F6` 设置界面
- `F7` 热重载配置（界面打开时不响应）
- `F8` 开关性能面板
- `F9` 开关整个模组

## 下载与安装

- 附件：`smoothcraft-1.0.0-beta.3.jar`
- 前置：**Fabric Loader 0.20.1+** 与 **Fabric API 0.140.2+1.21.11**

## 许可

MIT —— 可自由使用、修改、分发、商用，保留版权声明即可。
