package app.xuan.doubaoslide;

/**
 * 编译后的键盘几何计划：把「(x,y) → 快捷键动作」预先算成两张小表，按下时只做两次查表。
 *
 * <p><b>为什么是表。</b>v2 的 {@link Geometry#letterAt} 每次按下要做浮点乘法、除法、多次
 * {@code (int)} 截断再放进 {@code HashMap<Character,String>} 查动作名——热路径上每一步都
 * 是开销。键盘视图的宽高固定（实测恒为 1080×909 / 1216×890），灵敏度只有三档，所以
 * 「坐标 → 动作」是一个小到能整个塞进 L1 的确定性映射：
 * <ul>
 *   <li>{@code rowAt[y]}：这一行 y 属于哪条字母行（0–2），不是字母行记 3；</li>
 *   <li>{@code action[row * w + x]}：该像素上的动作 id（0 = 无，1–5 = 复制…撤销）。</li>
 * </ul>
 * 两张表合计约 4.5 KB（1216×890 视图），一次构建、长期复用，构建时用的仍是
 * {@link Geometry} 的同一套浮点公式——逐像素与 v2 的判定完全一致（有单测逐像素比对）。
 *
 * <p>表里直接存动作 id 而不是字母：只有 C V X A Z 五个键会被捕获，捕获后需要字母时由
 * {@link TouchCore#letterOf(int)} 反查，不再需要 {@code HashMap} 与装箱。
 */
final class TouchPlan {

    /** 灵敏度档位变化或视图尺寸变化时重建。字段全 final，发布后只读。 */
    final int w;
    final int h;
    final int sens;

    /** 触发线 / 死区线 / 长按浮层横拖线（像素，已按视图高与灵敏度算好）。 */
    final int firePx;
    final int gatePx;
    final int pickPx;

    private final byte[] rowAt;
    private final byte[] action;

    private TouchPlan(int w, int h, int sens, int firePx, int gatePx, int pickPx,
                      byte[] rowAt, byte[] action) {
        this.w = w;
        this.h = h;
        this.sens = sens;
        this.firePx = firePx;
        this.gatePx = gatePx;
        this.pickPx = pickPx;
        this.rowAt = rowAt;
        this.action = action;
    }

    /**
     * 按 v2 {@link Geometry#letterAt} 的同一套浮点公式逐像素编译。
     *
     * <p>{@code h} 太小导致行高非正（键盘还没量过尺寸）时，返回一张空表：任何点都不命中，
     * 模块保持不介入。
     */
    static TouchPlan compile(int w, int h, int sens) {
        int firePx = Math.max(1, Math.round(h * Geometry.fireFrac(sens)));
        int gatePx = Math.max(1, Math.round(h * Geometry.gateFrac(sens)));
        int pickPx = Math.max(1, Math.round(h * Geometry.PICK_FRAC));
        byte[] rowAt = new byte[Math.max(0, h)];
        java.util.Arrays.fill(rowAt, (byte) 3);
        byte[] action = new byte[Math.max(0, w) * 3];
        if (w <= 0 || h <= 0) {
            return new TouchPlan(w, h, sens, firePx, gatePx, pickPx, rowAt, action);
        }

        float top = h * Geometry.TOP_FRAC;
        float rowHeight = (h - top - h * Geometry.BOTTOM_FRAC) / 4f;
        if (rowHeight > 0f) {
            for (int y = 0; y < h; y++) {
                int row = (int) ((y - top) / rowHeight);
                if (row >= 0 && row <= 2) {
                    rowAt[y] = (byte) row;
                }
            }
        }

        float unit = w / 100f;
        float keyW = 10f * unit;
        float leftBig = 15f * unit;
        float rightBig = 85f * unit;
        for (int x = 0; x < w; x++) {
            // 第 1 行：q w e r t y u i o p
            int i0 = (int) (x / keyW);
            if (i0 >= 0 && i0 < Geometry.ROW1.length()) {
                action[x] = TouchCore.actionOfChar(Geometry.ROW1.charAt(i0));
            }
            // 第 2 行：a=15，中间 7 键各 10，l=15
            byte a1;
            if (x < leftBig) {
                a1 = TouchCore.SELECT_ALL;                   // 'a'
            } else if (x >= rightBig) {
                a1 = 0;                                       // 'l'
            } else {
                int i1 = (int) ((x - leftBig) / keyW);
                a1 = i1 >= 0 && i1 < Geometry.ROW2_MID.length()
                        ? TouchCore.actionOfChar(Geometry.ROW2_MID.charAt(i1)) : 0;
            }
            action[w + x] = a1;
            // 第 3 行：⇧=15，中间 7 键 z x c v b n m，⌫=15
            byte a2 = 0;
            if (x >= leftBig && x < rightBig) {
                int i2 = (int) ((x - leftBig) / keyW);
                if (i2 >= 0 && i2 < Geometry.ROW3_MID.length()) {
                    a2 = TouchCore.actionOfChar(Geometry.ROW3_MID.charAt(i2));
                }
            }
            action[2 * w + x] = a2;
        }
        return new TouchPlan(w, h, sens, firePx, gatePx, pickPx, rowAt, action);
    }

    /** 按下点对应的快捷键动作 id；不在映射键上返回 0。热路径零分配。 */
    int actionAt(int x, int y) {
        if (x < 0 || x >= w || y < 0 || y >= h) {
            return 0;
        }
        int row = rowAt[y];
        if (row > 2) {
            return 0;
        }
        return action[row * w + x];
    }
}
