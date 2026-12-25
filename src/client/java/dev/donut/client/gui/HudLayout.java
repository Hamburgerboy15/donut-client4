package dev.donut.client.gui;

/** Pure layout math for HUD widgets. Positions are normalized to the leftover screen travel. */
public final class HudLayout {
    private HudLayout() { }

    public record Box(int x, int y, int width, int height) {
        public boolean contains(double mx, double my) {
            return mx >= x && my >= y && mx < x + width && my < y + height;
        }

        public int right() { return x + width; }
        public int bottom() { return y + height; }
    }

    public static Box place(int screenW, int screenH, int boxW, int boxH, double nx, double ny) {
        int width = Math.max(1, boxW);
        int height = Math.max(1, boxH);
        int travelX = Math.max(0, screenW - width);
        int travelY = Math.max(0, screenH - height);
        int x = (int) Math.round(clamp01(nx) * travelX);
        int y = (int) Math.round(clamp01(ny) * travelY);
        return new Box(x, y, width, height);
    }

    public static double[] normalize(int screenW, int screenH, int boxW, int boxH, double left, double top) {
        int travelX = Math.max(0, screenW - Math.max(1, boxW));
        int travelY = Math.max(0, screenH - Math.max(1, boxH));
        double nx = travelX == 0 ? 0 : clamp01(left / travelX);
        double ny = travelY == 0 ? 0 : clamp01(top / travelY);
        return new double[] {nx, ny};
    }

    public static int scaled(int value, double scale) {
        return Math.max(1, (int) Math.round(value * scale));
    }

    private static double clamp01(double value) {
        return Double.isFinite(value) ? Math.clamp(value, 0.0, 1.0) : 0.0;
    }
}
