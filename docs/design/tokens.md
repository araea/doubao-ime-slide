# 令牌规范 · 「墨衡」v3

代码唯一真相：`app/src/main/java/app/xuan/doubaoslide/ui/Palette.java`（颜色）与 `Tokens.java`（非颜色）。
任何组件不得写死色值或尺寸。契约测试：`ui/PaletteTest.java`。

## 1. 分层

```
基色表（本文 §2 的 hex，由 OKLCH 推敲后换算）
   └─ 语义别名  Palette 字段：bg / sheet / field / line / controlLine / fg / fg2 / fg3 /
                primary / primaryFg / accentSoft / accentLine / success / warning / danger /
                inverseBg / inverseFg / inverseAction / scrim / pressInk / pressAlpha / rim
         └─ 组件：SettingsSurface 只读 pal.*（零硬编码）
```

## 2. 色彩令牌（亮 · 宣纸 / 暗 · 墨夜）

| 令牌 | 亮色 | 暗色 | 用途 |
| :--- | :---: | :---: | :--- |
| `bg` | `#F3EFE6` | `#0B0E13` | 页面底色（宣纸 / 墨夜） |
| `sheet` | `#FCFBF8` | `#141920` | 卡片、帮助面板、提示条之外的表面 |
| `field` | `#EAE5DA` | `#1C222B` | 内凹：键帽、分段轨道、次按钮 |
| `line` | `#DDD6C9` | `#2A323D` | 发丝线与分隔（装饰性，不承载语义） |
| `controlLine` | `#8A8073` | `#5D6877` | 控件边界：关闭态开关轨道（≥3:1） |
| `fg` | `#211B15` | `#F1EDE4` | 正文（墨 / 纸白） |
| `fg2` | `#5C5246` | `#AEB5BE` | 次级文字 |
| `fg3` | `#6B6053` | `#8E97A3` | 三级文字（元信息、微标签、提示） |
| `primary` | `#9A5200` | `#E8AE63` | **唯一信号色**：赭石。选中、开启、越过触发线、主操作 |
| `primaryFg` | `#FFFDF7` | `#231505` | 强调底上的文字与图标 |
| `accentSoft` | `#F8E5CB` | `#35240F` | 映射键浅底 |
| `accentLine` | `#B87E38` | `#966A33` | 映射键描边（≥3:1 vs sheet） |
| `success` | `#2F7D52` | `#6FD19A` | 状态点（运行中） |
| `warning` | `#9A5B00` | `#F0B354` | 需要留意；告警文字 |
| `danger` | `#C0261F` | `#FF7B72` | 异常；危险文字 |
| `inverseBg` / `inverseFg` / `inverseAction` | `#231D17` / `#F7F3EA` / `#F2B56B` | `#F1EDE4` / `#1A1510` / `#8A4700` | 反色提示条 |
| `pressInk` + `pressAlpha` | 墨 22/255 | 白 32/255 | 按压高亮层（`Palette.alpha` 叠色） |
| `scrim` | `#73000000` | `#8C000000` | 帮助面板遮罩 |
| `rim` | true | false | 亮色保留纸面的轻浮感（暗色靠明度分层） |

## 3. 表面层级（替代阴影的「墨分五色」）

| 层 | 亮色 | 暗色 | 谁在上面 |
| :---: | :---: | :---: | :--- |
| L0 纸底 | `bg` | `bg` | 页面空白 |
| L1 纸面 | `sheet` + 1dp `line` 描边 | `sheet` + 1dp `line` | 状态卡 / 手势卡 / 偏好卡 / 诊断卡 / 更多卡 |
| L2 内凹 | `field` | `field` | 键帽、分段轨道、次按钮、关闭轨道 |
| 反色 | `inverseBg` | `inverseBg` | 提示条 |
| 遮罩 | `scrim` | `scrim` | 帮助面板下的页面 |

- 不使用 `elevation` 阴影（暗色下零；亮色也只以描边分层）。与 v2 相比去掉了 1.5dp 投影与 `ViewOutlineProvider`。
- 异常状态：卡片底 = `blend(sheet, tone, 11/255亮 · 18/255暗)`，描边 = `blend(line, tone, 90/255)`——**整卡着色但不刺眼**。

## 4. 对比度契约（`PaletteTest` 锁定；Windows/macOS 任意像素取色一致）

| 前景 / 背景 | 亮色 | 暗色 | 要求 |
| :--- | :---: | :---: | :--- |
| `fg` / `bg` | 14.85 | 16.54 | AA+ 正文 ≥7 |
| `fg` / `sheet` | 16.47 | 15.11 | AA+ 正文 ≥7 |
| `fg` / `field` | 13.57 | 13.69 | AA+ 正文 ≥7 |
| `fg2` / `sheet` | 7.38 | 8.53 | AA 次文 ≥4.5 |
| `fg2` / `bg` | 6.65 | 9.34 | AA 次文 ≥4.5 |
| `fg2` / `field` | 6.08 | 7.73 | AA 次文 ≥4.5 |
| `fg3` / `sheet` | 5.93 | 5.97 | AA 三级文 ≥4.5 |
| `fg3` / `bg` | 5.35 | 6.54 | AA 三级文 ≥4.5 |
| `fg3` / `field` | 4.88 | 5.41 | AA 三级文 ≥4.5 |
| `primary` / `sheet` | 5.67 | 8.97 | AA 强调文字 ≥4.5 |
| `primary` / `bg` | 5.11 | 9.82 | AA 强调文字 ≥4.5 |
| `primary` / `field` | 4.67 | 8.12 | AA 强调文字 ≥4.5 |
| `primary` / `accentSoft` | 4.76 | 7.56 | AA 强调文字 ≥4.5 |
| `primaryFg` / `primary` | 5.77 | 9.03 | AA 强调底文字 ≥4.5 |
| `accentLine` / `sheet` | 3.34 | 3.70 | 非文本 ≥3 |
| `controlLine` / `sheet` | 3.75 | 3.12 | 非文本 ≥3 |
| `controlLine` / `bg` | 3.38 | 3.42 | 非文本 ≥3 |
| `success` / `sheet` | 4.86 | 9.47 | 状态色 ≥3（配文字） |
| `warning` / `sheet` | 5.24 | 9.48 | 告警文字 ≥4.5 |
| `danger` / `sheet` | 5.74 | 7.00 | 危险文字 ≥4.5 |
| `inverseFg` / `inverseBg` | 15.06 | 15.51 | 反色条文字 ≥4.5 |
| `inverseAction` / `inverseBg` | 9.21 | 6.03 | 反色条操作 ≥4.5 |
| `line` / `sheet` | 1.40 | 1.36 | 装饰性发丝线（不承载语义） |

> 备注：`accentLine` 在 `accentSoft` 上为 2.81（亮）/ 3.12（暗）；映射键的可辨识性由「浅赭底 + 赭石文字/图标
> （4.76 / 7.56）+ 对纸面的描边（3.34 / 3.70）」共同承担，两者均过线。v2 的 `toggleOff`（1.5:1）已按
> WCAG 2.2 非文本对比度改为 `controlLine`。

## 5. 非颜色令牌（`Tokens.java`）

| 桶 | 令牌 | 值（dp / sp / ms / 物理量） |
| :--- | :--- | :--- |
| 间距 | `S1…S8` | 4 / 8 / 12 / 16 / 20 / 24 / 32（全部 4 的倍数） |
| 页面 | `PAGE_GUTTER` · `SHEET_PAD` · `MAX_CONTENT` | 16 · 20 · 560 |
| 圆角 | `R_SHEET` · `R_CONTROL` · `R_CHIP` · `R_KEY` · `R_PILL` | 24 · 14 · 10 · 9 · 999（单调） |
| 形状 | 键帽按压形变 | `R_KEY − 1.5dp × pressProgress`（M3 press shape） |
| 尺寸 | `TOUCH_MIN` · `APP_BAR_H` · `SECTION_H` · `ROW_H` | 48 · 56 · 40 · 64 |
| 尺寸 | `SEGMENT_H` · `BUTTON_H` · `SWITCH_W/H/THUMB` | 36 · 44 · 46/28/22 |
| 尺寸 | `KEY_H` · `ICON` · `ICON_BTN` | 38 · 18 · 48 |
| 动效时长 | `T_PRESS_IN/OUT` · `T_COLOR/TOGGLE_COLOR` · `T_CHEVRON` | 90 · 180 · 180 · 180 · 260 |
| 动效时长 | `T_SHEET_OUT` · `T_SNACK_IN/OUT` · `T_DEMO` (+`DELAY`) | 240 · 200 · 160 · 560 (+420) |
| 动效时长 | `T_PULSE` · `T_SNACK_HOLD`(+ACTION) | 2400 · 4000 (6000) |
| 弹簧 | 空间 `SPATIAL` | 阻尼比 0.8 · 刚度 380（轻微回弹 ≤12%） |
| 弹簧 | 效果 `EFFECTS` | 1.0 · 600（临界阻尼） |
| 弹簧 | 快落 `SNAP` · 轻缓 `GENTLE` | 1.0 · 900 · 1.0 · 300 |
| 按压层 | `pressAlpha` | 亮 22 · 暗 32（/255） |

## 6. 什么不是令牌

- 字体文件：不打包。字体由 `SettingsSurface.typeface(family, weight)` 从系统字族派生（`serif` / `sans-serif` / `monospace`）。
- 图标资源：不打包 `ic_*.xml`。13 个 Lucide 轮廓路径内联在 `ui/Glyphs.java`（24 视框，1.9 描边，圆头）。
- 阴影/模糊：不存在。
