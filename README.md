# SmoothCraft 流畅工坊（1.21.11 Beta）

Minecraft **1.21.11** · Fabric Loader **0.20.1+** · Fabric API **0.140.2+1.21.11** · Java **21**

> 这是 [smoothcraft](https://github.com/tasni78/smoothcraft)（26.1.2 主线）的 **1.21.11 移植分支**。
> 两代 Minecraft 的渲染 / GUI / HUD API 差异很大（1.21.11 用 Yarn 映射、26.x 用官方映射），
> 因此这不是简单换版本号，核心逻辑是重新对接的。

## 一、这是什么

一个纯客户端 + 服务端的性能优化模组，原则是**不改变玩法**，只减少「看不到或不重要的东西」的渲染/计算开销。

| 功能 | 做法 | 默认阈值 |
| --- | --- | --- |
| **实体渲染剔除** | 超出距离的实体这一帧不画（不影响实体逻辑、碰撞、AI） | 生物 80 / 掉落物 32 / 其他 96 格 |
| **方块实体剔除** | 箱子、告示牌、刷怪笼等远处不渲染 | 计划中 |
| **阴影剔除** | 远处实体的落地阴影不画（省半透明四边形） | 48 格 |
| **名牌距离限制** | 远处不显示名字 | 32 格 |
| **粒子总量限制** | 每刻最多新建 N 个粒子，超出丢弃 | 400 / 刻 |
| **粒子距离过滤** | 火把火焰、烟、岩浆滴落等小粒子远处不生成 | 24 格 |
| **云层 / 星空跳过** | 可选手动关闭 | 默认关 |
| **帧率守护** | 掉帧时自动收缩剔除距离，回血后缓慢恢复 | 目标 60 FPS |
| **服务端远处降频** | MSPT 超阈值时，32 格外只有掉落物/经验球隔刻 tick | 45 ms |
| **性能面板** | 左上角显示 FPS、剔除数、粒子数、自适应比例 | F8 开关 |

所有阈值都能在 `config/smoothcraft.json` 里改。

## 二、和 26.1.2 主线的差异

这个 beta 分支**暂未包含**以下主线功能（它们依赖 26.x 专有 API，需要逐个重新对接）：

- HUD 拖动编辑器（位置可在外观页「重置到左上角」，或手改配置的 `hud.x` / `hud.y`）
- 区块编译节流（主线已因「远处空洞」问题默认关闭）
- 入场加载优化（提前放行 / 视距爬坡）
- 掉落物「一叠画几份」压制与同格聚合

主线这些功能在 1.21.11 上需要不同的注入点，会在后续版本补齐。

## 三、快捷键

| 键 | 作用 |
| --- | --- |
| `F6` | 打开设置界面（四页） |
| `F7` | 热重载配置文件 |
| `F8` | 开关性能面板 |
| `F9` | 开关整个模组（排查兼容性时一键静音） |

> 界面打开时 F7 不响应，避免热重载替换配置实例导致界面上未保存的修改丢失。

## 四、配置文件

路径：`.minecraft/config/smoothcraft.json`，首次启动自动生成。

```json
{
  "enabled": true,
  "entityCulling": {
    "enabled": true,
    "maxDistance": 96.0,
    "mobsDistance": 80.0,
    "itemsDistance": 32.0,
    "playersDistance": 128.0,
    "cullShadows": true,
    "shadowDistance": 48.0,
    "keepPlayersAlways": true
  },
  "particleLimiting": { "enabled": true, "maxPerTick": 400, "followAdaptive": true },
  "particleFilter": { "enabled": true, "maxDistance": 24.0, "types": ["minecraft:flame", "..."] },
  "serverThrottle": { "enabled": true, "maxDistance": 32.0, "msptThreshold": 45.0, "skipRatio": 2 }
}
```

改完按 `F7` 热重载，或重启游戏。

## 五、服务端

单人游戏（集成服务器）和专用服务器都会加载服务端模块：

```
/smoothcraft status   # 查看 TPS / MSPT / 近一秒降频实体数
/smoothcraft reload   # 热重载配置
```

## 六、构建

```bash
# 需要 JDK 21
./gradlew build
# 产物：build/libs/smoothcraft-1.0.0-beta.2.jar
```

## 七、许可

MIT —— 可自由使用、修改、分发、商用，保留版权声明即可。
