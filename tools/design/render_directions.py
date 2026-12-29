#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""v3 设计方向对比渲染器：三个方向在同一内容、同一 411dp 宽度下并列输出。

用法：python3 tools/design/render_directions.py docs/images/v3-directions.png
依赖：Pillow + 系统字体 NotoSansCJK / NotoSerifCJK（SC = index 2）。
输出仅用于方案实测对比（docs/design/directions.md）；真机像素以实机截屏为准。
"""
import sys
from PIL import Image, ImageDraw, ImageFont

S = 2  # 2x 渲染
W_DP, H_DP = 411, 960
W, H = W_DP * S, H_DP * S
SANS = "/system/fonts/NotoSansCJK-Regular.ttc"
SERIF = "/system/fonts/NotoSerifCJK-Regular.ttc"

_cache = {}
def font(family, size_dp, weight=400):
    key = (family, size_dp, weight)
    if key in _cache:
        return _cache[key]
    path, idx = (SERIF if family == "serif" else SANS), 2
    f = ImageFont.truetype(path, int(round(size_dp * S)), index=idx)
    _cache[key] = f
    return f

def px(v):
    return int(round(v * S))

def text(d, x, y, s, family="sans", size=14, color="#000000", weight=400, anchor="la"):
    f = font(family, size, weight)
    sw = 0
    if weight >= 600:
        sw = max(1, int(round(size * S * 0.028)))
    elif weight == 500:
        sw = max(1, int(round(size * S * 0.014)))
    d.text((px(x), px(y)), s, font=f, fill=color, anchor=anchor,
           stroke_width=sw, stroke_fill=color)

def tw(d, s, family="sans", size=14, weight=400):
    f = font(family, size, weight)
    return d.textlength(s, font=f) / S

def rr(d, x, y, w, h, r, fill=None, outline=None, width=1):
    d.rounded_rectangle([px(x), px(y), px(x + w), px(y + h)], radius=px(r),
                        fill=fill, outline=outline, width=max(1, px(width)) if outline else 0)

def caps(d, x, y, s, color, size=11.5, spacing=0.1):
    # 分组标签：字距放开
    cx = x
    for ch in s:
        text(d, cx, y, ch, size=size, color=color, weight=600)
        cx += tw(d, ch, size=size, weight=600) + size * spacing * 0.55

def status_bar(d, fg):
    text(d, 24, 14, "06:54", size=13, color=fg, weight=500)
    rr(d, W_DP - 54, 19, 24, 11, 3, fill=None, outline=fg, width=1)
    rr(d, W_DP - 51, 21.5, 16, 6, 1.5, fill=fg)
    rr(d, W_DP - 56, 22.5, 2, 4, 1, fill=fg)

def keys_rows(d, pal, pill=False, serif_keys=False):
    rows = ["qwertyuiop", "asdfghjkl", "zxcvbnm"]
    mapped = {"c", "v", "x", "a", "z"}
    pad = 16
    gap = 4
    kw = (W_DP - pad * 2 - 9 * gap) / 10.0
    kh = 38
    y = 312
    for r, row in enumerate(rows):
        widths = []
        if r == 1:
            widths = [kw * 1.5] + [kw] * 7 + [kw * 1.5]
        else:
            widths = [kw] * len(row)
        total = sum(widths) + gap * (len(row) - 1)
        x = pad + ((W_DP - pad * 2) - total) / 2.0
        for i, ch in enumerate(row):
            w = widths[i]
            sel = ch == "c"
            m = ch in mapped
            rad = 999 if pill else 9
            if sel:
                rr(d, x, y, w, kh, rad, fill=pal["accent"])
                col = pal["on_accent"]
            elif m:
                rr(d, x, y, w, kh, rad, fill=pal["soft"], outline=pal["soft_line"], width=1)
                col = pal["accent"]
            else:
                rr(d, x, y, w, kh, rad, fill=pal["key"])
                col = pal["fg2"]
            text(d, x + w / 2, y + (kh * 0.42 if m else kh / 2), ch.upper() if (sel or m) else ch,
                 family=("serif" if serif_keys else "sans"), size=14, color=col,
                 weight=600 if (sel or m) else 400, anchor="mm")
            x += w + gap
        y += kh + 5
    return y

def draw_ink_gauge(d):
    pal = dict(bg="#F3EFE6", card="#FCFBF8", key="#EAE5DA", fg="#211B15", fg2="#5C5246",
               fg3="#6B6053", accent="#9A5200", on_accent="#FFFDF7", soft="#F8E5CB",
               soft_line="#B87E38", line="#DDD6C9", ok="#2F7D52", off="#8A8073",
               muted="#EAE5DA", track="#D9D2C6")
    d.rectangle([0, 0, W, H], fill=pal["bg"])
    status_bar(d, pal["fg"])
    # app bar
    rr(d, 16, 52, 32, 32, 9, fill=pal["fg"])
    d.line([px(32), px(60), px(32), px(72)], fill="#F3EFE6", width=px(2))
    d.line([px(27.5), px(68), px(32), px(72.5)], fill="#F3EFE6", width=px(2))
    d.line([px(36.5), px(68), px(32), px(72.5)], fill="#F3EFE6", width=px(2))
    d.ellipse([px(40.5), px(77), px(44.5), px(81)], fill=pal["accent"])
    text(d, 58, 60, "下滑快捷键", family="serif", size=19, color=pal["fg"], weight=600)
    rr(d, W_DP - 16 - 40, 48, 40, 40, 20, fill=pal["card"], outline=pal["line"], width=1)
    text(d, W_DP - 36, 68, "?", size=16, color=pal["fg2"], weight=600, anchor="mm")
    # status sheet
    rr(d, 16, 104, W_DP - 32, 136, 24, fill=pal["card"], outline=pal["line"], width=1)
    d.ellipse([px(38), px(125), px(46), px(133)], fill=pal["ok"])
    text(d, 54, 128, "运行中", family="serif", size=24, color=pal["fg"], weight=600,
         anchor="lm")
    text(d, W_DP - 36, 129, "1 分钟前", size=11.5, color=pal["fg3"], anchor="rm")
    text(d, 36, 152, "豆包输入法 1.5.11 · LSPosed API 102", size=12.5, color=pal["fg2"])
    d.line([px(36), px(181.5), px(W_DP - 36), px(181.5)], fill=pal["line"], width=px(1))
    labels = ["钩子", "动作通道", "最近快捷键"]
    vals = ["已挂载", "就绪", "copy → ok"]
    colw = (W_DP - 72) / 3
    for i in range(3):
        x = 36 + colw * i + (0 if i == 0 else 8)
        if i:
            d.line([px(36 + colw * i), px(189), px(36 + colw * i), px(226)], fill=pal["line"], width=px(1))
        text(d, x, 193, labels[i], size=10.5, color=pal["fg3"], weight=500)
        mono = i == 2
        text(d, x, 211, vals[i], family="sans", size=(11.2 if mono else 12.5),
             color=(pal["accent"] if mono else pal["fg"]), weight=600)
    # section
    rr(d, 20, 266, 3, 11, 1.5, fill=pal["accent"])
    caps(d, 29, 264, "手势", pal["fg3"])
    text(d, W_DP - 16, 266, "按住字母向下滑 · 松开触发", size=11.5, color=pal["fg3"], anchor="ra")
    # gauge card
    rr(d, 16, 290, W_DP - 32, 400, 24, fill=pal["card"], outline=pal["line"], width=1)
    yend = keys_rows(d, pal)  # ~ 398 + 3*(38+5) = 527
    # ruler
    ry = yend + 18
    x0, x1 = 30, W_DP - 30
    tx0, tx1 = x0 + 8, x1 - 76
    d.line([px(x0), px(ry), px(x1), px(ry)], fill=pal["line"], width=px(1))
    for t in range(0, 13):
        tx = tx0 + (tx1 - tx0) * t / 12.0
        d.line([px(tx), px(ry - (5 if t % 3 == 0 else 3)), px(tx), px(ry + 3)], fill=pal["fg3"], width=px(1))
    d.line([px(tx1), px(ry - 9), px(tx1), px(ry + 5)], fill=pal["accent"], width=px(2))
    text(d, x0, ry + 8, "0", size=9.5, color=pal["fg3"])
    text(d, tx0 + (tx1 - tx0) * 0.2 + 4, ry + 8, "死区 12px", size=12, color=pal["fg2"], weight=500)
    text(d, x1, ry + 8, "触发 60px", size=12, color=pal["accent"], weight=600, anchor="ra")
    # caption
    text(d, 30, ry + 38, "C", family="serif", size=17, color=pal["fg"], weight=600)
    text(d, 52, ry + 38, "复制", size=15, color=pal["accent"], weight=600)
    text(d, W_DP - 30, ry + 39, "向下滑 · 松开触发", size=12, color=pal["fg3"], anchor="ra")
    text(d, 30, ry + 66, "轻点打字 · 上滑输符号 · 长按浮层", size=11.5, color=pal["fg3"])
    # prefs section
    caps(d, 20, 726, "偏好", pal["fg3"])
    rr(d, 16, 752, W_DP - 32, 196, 24, fill=pal["card"], outline=pal["line"], width=1)
    rows = [("震动反馈", "触发快捷键时轻震一下", "switch", True),
            ("下滑灵敏度", None, "seg", 1)]
    text(d, 36, 770, "震动反馈", size=14.5, color=pal["fg"], weight=500)
    text(d, 36, 791, "触发快捷键时轻震一下", size=12, color=pal["fg3"])
    rr(d, W_DP - 36 - 44, 776, 44, 26, 13, fill=pal["accent"])
    d.ellipse([px(W_DP - 36 - 24), px(778.5), px(W_DP - 36 - 3), px(799.5)], fill="#FFFDF7")
    d.line([px(36), px(822.5), px(W_DP - 36), px(822.5)], fill=pal["line"], width=px(1))
    text(d, 36, 836, "下滑灵敏度", size=14.5, color=pal["fg"], weight=500)
    rr(d, W_DP - 36 - 156, 832, 156, 32, 11, fill=pal["muted"])
    rr(d, W_DP - 36 - 154, 834, 52, 28, 9, fill=pal["card"], outline=pal["line"], width=1)
    text(d, W_DP - 36 - 128, 848, "稳", size=12, color=pal["fg3"], weight=500, anchor="mm")
    text(d, W_DP - 36 - 128 + 52, 848, "标准", size=12, color=pal["fg"], weight=600, anchor="mm")
    text(d, W_DP - 36 - 128 + 104, 848, "灵敏", size=12, color=pal["fg3"], weight=500, anchor="mm")
    d.line([px(36), px(877.5), px(W_DP - 36), px(877.5)], fill=pal["line"], width=px(1))
    text(d, 36, 890, "详细日志", size=14.5, color=pal["fg"], weight=500)
    text(d, 36, 911, "逐次写入 LSPosed 日志，即时生效", size=12, color=pal["fg3"])
    rr(d, W_DP - 36 - 44, 895, 44, 26, 13, fill=pal["off"])
    d.ellipse([px(W_DP - 36 - 44 + 3), px(898), px(W_DP - 36 - 44 + 24), px(919)], fill="#FFFDF7")

def draw_obsidian(d):
    # 方向 B：深色玻璃 + 极光量规
    bg, card, fg, fg2, acc, line = "#07090D", "#10151D", "#EEF3FF", "#8D98AB", "#7C9CFF", "#1F2836"
    d.rectangle([0, 0, W, H], fill=bg)
    # aurora glow：同心椭圆向底色衰减（假渐变，避免 PIL 滤镜依赖）
    def mix(a, b, t):
        a = a.lstrip("#"); b = b.lstrip("#")
        return "#%02X%02X%02X" % tuple(int(int(a[k:k+2], 16) * (1 - t) + int(b[k:k+2], 16) * t) for k in (0, 2, 4))
    for (cx, cy, r, c) in [(380, 10, 300, "#27408F"), (10, 960, 340, "#5A237F")]:
        for k in range(24, 0, -1):
            t = k / 24.0
            rr_ = r * t
            col = mix(bg, c, 0.34 * (1 - t) ** 1.6)
            d.ellipse([px(cx - rr_), px(cy - rr_), px(cx + rr_), px(cy + rr_)], fill=col)
    status_bar(d, fg)
    rr(d, 16, 52, 32, 32, 16, fill=acc)
    text(d, 32, 68, "↓", size=18, color=bg, weight=700, anchor="mm")
    text(d, 58, 60, "下滑快捷键", size=18, color=fg, weight=700)
    rr(d, W_DP - 16 - 40, 48, 40, 40, 20, fill="#141B27", outline=line, width=1)
    text(d, W_DP - 36, 68, "?", size=16, color=fg2, weight=600, anchor="mm")
    rr(d, 16, 104, W_DP - 32, 136, 28, fill=card, outline=line, width=1)
    d.ellipse([px(36), px(122), px(56), px(142)], outline=acc, width=px(2))
    d.ellipse([px(42), px(128), px(50), px(136)], fill=acc)
    text(d, 66, 132, "运行中", size=24, color=fg, weight=700, anchor="lm")
    text(d, W_DP - 36, 129, "1 分钟前", size=11.5, color=fg2, anchor="rm")
    text(d, 36, 152, "豆包输入法 1.5.11 · LSPosed API 102", size=12.5, color=fg2)
    d.line([px(36), px(181.5), px(W_DP - 36), px(181.5)], fill=line, width=px(1))
    for i, (l, v) in enumerate([("钩子", "已挂载"), ("动作通道", "就绪"), ("最近快捷键", "copy → ok")]):
        x = 36 + ((W_DP - 72) / 3) * i + (0 if i == 0 else 8)
        text(d, x, 193, l, size=10.5, color=fg2, weight=500)
        text(d, x, 211, v, size=12.5, color=(acc if i == 2 else fg), weight=600)
    text(d, 16, 264, "手势", size=11.5, color=acc, weight=700)
    text(d, W_DP - 16, 266, "按住字母向下滑 · 松开触发", size=11.5, color=fg2, anchor="ra")
    rr(d, 16, 290, W_DP - 32, 400, 28, fill=card, outline=line, width=1)
    pal = dict(accent=acc, on_accent="#0A1020", soft="#1B2742", soft_line="#3C538C", key="#151C28",
               fg2=fg2, fg=fg)
    yend = keys_rows(d, pal, pill=True, serif_keys=False)
    ry = yend + 18
    x0, x1 = 30, W_DP - 30
    tx0, tx1 = x0 + 8, x1 - 76
    d.line([px(x0), px(ry), px(x1), px(ry)], fill=line, width=px(1))
    for t in range(0, 13):
        tx = tx0 + (tx1 - tx0) * t / 12.0
        d.line([px(tx), px(ry - (5 if t % 3 == 0 else 3)), px(tx), px(ry + 3)], fill=fg2, width=px(1))
    d.line([px(tx1), px(ry - 9), px(tx1), px(ry + 5)], fill=acc, width=px(2))
    text(d, x0, ry + 8, "0", size=9.5, color=fg2)
    text(d, tx0 + (tx1 - tx0) * 0.2 + 4, ry + 8, "死区 12px", size=12, color=fg2, weight=500)
    text(d, x1, ry + 8, "触发 60px", size=12, color=acc, weight=600, anchor="ra")
    text(d, 30, ry + 38, "C 复制", size=15, color=fg, weight=700)
    text(d, W_DP - 30, ry + 39, "向下滑 · 松开触发", size=12, color=fg2, anchor="ra")
    text(d, 30, ry + 66, "轻点打字 · 上滑输符号 · 长按浮层", size=11.5, color=fg2)
    text(d, 16, 726, "偏好", size=11.5, color=acc, weight=700)
    rr(d, 16, 752, W_DP - 32, 196, 28, fill=card, outline=line, width=1)
    text(d, 36, 770, "震动反馈", size=14.5, color=fg, weight=600)
    text(d, 36, 791, "触发快捷键时轻震一下", size=12, color=fg2)
    rr(d, W_DP - 36 - 44, 776, 44, 26, 13, fill=acc)
    d.ellipse([px(W_DP - 36 - 24), px(778.5), px(W_DP - 36 - 3), px(799.5)], fill="#0A1020")
    d.line([px(36), px(822.5), px(W_DP - 36), px(822.5)], fill=line, width=px(1))
    text(d, 36, 836, "下滑灵敏度", size=14.5, color=fg, weight=600)
    for i, l in enumerate(["稳", "标准", "灵敏"]):
        cx = W_DP - 36 - 132 + i * 52
        if i == 1:
            rr(d, cx - 26, 831, 52, 32, 16, fill=acc)
            text(d, cx, 847, l, size=12, color="#0A1020", weight=700, anchor="mm")
        else:
            text(d, cx, 847, l, size=12, color=fg2, weight=500, anchor="mm")
    d.line([px(36), px(877.5), px(W_DP - 36), px(877.5)], fill=line, width=px(1))
    text(d, 36, 890, "详细日志", size=14.5, color=fg, weight=600)
    text(d, 36, 911, "逐次写入 LSPosed 日志，即时生效", size=12, color=fg2)
    rr(d, W_DP - 36 - 44, 895, 44, 26, 13, fill="#2A3445")
    d.ellipse([px(W_DP - 36 - 44 + 3), px(898), px(W_DP - 36 - 44 + 24), px(919)], fill="#C7D2E6")

def draw_vermilion(d):
    bg, fg, fg2, red, rule = "#FAF7F0", "#1A1512", "#6E6359", "#B3261E", "#1A1512"
    d.rectangle([0, 0, W, H], fill=bg)
    status_bar(d, fg)
    d.rectangle([px(16), px(62), px(30), px(76)], fill=red)
    text(d, 17.2, 66, "滑", size=9.5, color="#FAF7F0", weight=700, anchor="mm")
    text(d, 40, 59, "下滑快捷键", family="serif", size=20, color=fg, weight=600)
    text(d, W_DP - 16, 63, "帮助 ↗", size=12, color=fg2, anchor="ra")
    d.rectangle([px(16), px(88), px(W_DP - 16), px(90)], fill=fg)
    text(d, 16, 102, "运行中", family="serif", size=40, color=fg, weight=600)
    text(d, W_DP - 16, 118, "01′", family="serif", size=18, color=red, anchor="ra")
    text(d, 16, 162, "豆包输入法 1.5.11 · LSPosed API 102", size=12.5, color=fg2)
    d.line([px(16), px(190), px(W_DP - 16), px(190)], fill=rule, width=px(1))
    for i, (l, v) in enumerate([("钩子", "已挂载"), ("动作通道", "就绪"), ("最近快捷键", "copy → ok")]):
        x = 16 + ((W_DP - 32) / 3) * i
        text(d, x, 200, l, size=10.5, color=fg2, weight=500)
        text(d, x, 218, v, size=13, color=(red if i == 2 else fg), weight=600)
    d.rectangle([px(16), px(270), px(W_DP - 16), px(271.5)], fill=fg)
    caps(d, 16, 282, "手势", red, size=11.5)
    text(d, W_DP - 16, 283, "按住字母向下滑 · 松开触发", size=11.5, color=fg2, anchor="ra")
    pal = dict(accent=red, on_accent="#FAF7F0", soft="#F3E0DC", soft_line=red, key="#EFEAE0",
               fg2=fg2, fg=fg)
    yend = keys_rows(d, pal, pill=False, serif_keys=True)
    ry = yend + 16
    tx0, tx1 = 24, W_DP - 16 - 70
    d.line([px(16), px(ry), px(W_DP - 16), px(ry)], fill=rule, width=px(1))
    for t in range(0, 13):
        tx = tx0 + (tx1 - tx0) * t / 12.0
        d.line([px(tx), px(ry - (6 if t % 3 == 0 else 3)), px(tx), px(ry + 2)], fill=fg, width=px(1))
    d.line([px(tx1), px(ry - 10), px(tx1), px(ry + 4)], fill=red, width=px(2))
    text(d, 16, ry + 9, "死区 12", size=11.5, color=fg2)
    text(d, W_DP - 16, ry + 9, "触发 60px", size=11.5, color=red, weight=600, anchor="ra")
    text(d, 16, ry + 38, "C · 复制", family="serif", size=18, color=fg, weight=600)
    text(d, W_DP - 16, ry + 40, "向下滑 · 松开触发", size=12, color=fg2, anchor="ra")
    text(d, 16, ry + 68, "轻点打字 · 上滑输符号 · 长按浮层", size=11.5, color=fg2)
    d.rectangle([px(16), px(722), px(W_DP - 16), px(723)], fill=fg)
    caps(d, 16, 734, "偏好", red)
    text(d, 16, 762, "震动反馈", size=14.5, color=fg, weight=600)
    text(d, 16, 783, "触发快捷键时轻震一下", size=12, color=fg2)
    d.rectangle([px(W_DP - 16 - 40), px(764), px(W_DP - 16), px(790)], fill=fg)
    d.rectangle([px(W_DP - 16 - 19), px(767), px(W_DP - 16 - 3), px(787)], fill="#FAF7F0")
    d.line([px(16), px(810), px(W_DP - 16), px(810)], fill=rule, width=px(1))
    text(d, 16, 822, "下滑灵敏度", size=14.5, color=fg, weight=600)
    for i, l in enumerate(["稳", "标准", "灵敏"]):
        x = W_DP - 16 - 126 + i * 44
        text(d, x, 826, l, size=12, color=(fg if i == 1 else fg2), weight=(600 if i == 1 else 400))
        if i == 1:
            d.rectangle([px(x - 2), px(844), px(x + 26), px(846)], fill=red)
    d.line([px(16), px(860), px(W_DP - 16), px(860)], fill=rule, width=px(1))
    text(d, 16, 872, "详细日志", size=14.5, color=fg, weight=600)
    text(d, 16, 893, "逐次写入 LSPosed 日志，即时生效", size=12, color=fg2)

def render(fn, label, sub):
    img = Image.new("RGB", (W, H), "#FFFFFF")
    d = ImageDraw.Draw(img)
    d._image = img
    fn(d)
    d2 = ImageDraw.Draw(img)
    return img

def main():
    out = sys.argv[1] if len(sys.argv) > 1 else "docs/images/v3-directions.png"
    panels = [("A · 墨衡 Ink Gauge", draw_ink_gauge), ("B · 玄璃 Obsidian Glass", draw_obsidian),
              ("C · 朱批 Vermilion Editorial", draw_vermilion)]
    gap, top, bottom = 26, 58, 16
    canvas = Image.new("RGB", (len(panels) * W + (len(panels) + 1) * gap, H + top + bottom), "#E5E1D8")
    cd = ImageDraw.Draw(canvas)
    for i, (label, fn) in enumerate(panels):
        img = render(fn, label, "")
        x = gap + i * (W + gap)
        canvas.paste(img, (x, top))
        # 细边框
        cd.rectangle([x, top, x + W, top + H], outline="#C9C3B7", width=2)
        cd.text((x, 14), label, fill="#231D17")
    canvas.save(out, optimize=True)
    print("wrote", out, canvas.size)

if __name__ == "__main__":
    main()
