package dev.donut.client.config;

/** HUD visibility, scale, and normalized screen placement. Independent of module behavior. */
public final class HudSettings {
    public static final double MIN_SCALE = 0.7;
    public static final double MAX_SCALE = 1.8;

    public boolean showFps = true;
    public boolean showCoords = true;
    public boolean showWatermark = true;
    public double scale = 1.0;
    /** Position within the available screen travel, so resizing keeps widgets on screen. */
    public double statusX = 0.0;
    public double statusY = 0.0;
    public double arrayListX = 1.0;
    public double arrayListY = 0.0;

    public boolean statusVisible() {
        return showFps || showCoords || showWatermark;
    }

    public void sanitize() {
        scale = clamp(scale, MIN_SCALE, MAX_SCALE, 1.0);
        statusX = clamp(statusX, 0.0, 1.0, 0.0);
        statusY = clamp(statusY, 0.0, 1.0, 0.0);
        arrayListX = clamp(arrayListX, 0.0, 1.0, 1.0);
        arrayListY = clamp(arrayListY, 0.0, 1.0, 0.0);
    }

    private static double clamp(double value, double min, double max, double fallback) {
        return Double.isFinite(value) ? Math.clamp(value, min, max) : fallback;
    }
}
