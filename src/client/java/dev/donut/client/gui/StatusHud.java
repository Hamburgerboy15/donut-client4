package dev.donut.client.gui;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.HudSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;

/** Compact FPS, coordinates, and watermark card for the in-game HUD. */
public final class StatusHud {
    private static final int PAD_X = 10;
    private static final int PAD_Y = 8;
    private static final int LINE = 12;
    private static final int MIN_WIDTH = 92;
    private static final int MARGIN = 8;

    private StatusHud() { }

    public static void render(GuiGraphics graphics, Font font, ClientConfig config) {
        HudSettings hud = config.hud;
        if (hud == null || !hud.statusVisible()) return;
        List<String> lines = lines(Minecraft.getInstance(), hud, false);
        if (lines.isEmpty()) return;
        HudLayout.Box bounds = layout(graphics.guiWidth(), graphics.guiHeight(), font, config, lines);
        drawCard(graphics, font, bounds, lines, config.accentColor, hud.scale);
    }

    public static void renderPreview(GuiGraphics graphics, Font font, ClientConfig config) {
        HudSettings hud = config.hud == null ? new HudSettings() : config.hud;
        List<String> lines = lines(Minecraft.getInstance(), hud, true);
        HudLayout.Box bounds = layout(graphics.guiWidth(), graphics.guiHeight(), font, config, lines);
        drawCard(graphics, font, bounds, lines, config.accentColor, hud.scale);
    }

    public static HudLayout.Box layout(int screenW, int screenH, Font font, ClientConfig config) {
        HudSettings hud = config.hud == null ? new HudSettings() : config.hud;
        return layout(screenW, screenH, font, config, lines(Minecraft.getInstance(), hud, true));
    }

    public static void moveTo(ClientConfig config, int screenW, int screenH, Font font, double left, double top) {
        HudLayout.Box bounds = layout(screenW, screenH, font, config);
        double[] normalized = HudLayout.normalize(
                Math.max(1, screenW - MARGIN * 2), Math.max(1, screenH - MARGIN * 2),
                bounds.width(), bounds.height(), left - MARGIN, top - MARGIN);
        config.hud.statusX = normalized[0];
        config.hud.statusY = normalized[1];
    }

    private static HudLayout.Box layout(int screenW, int screenH, Font font, ClientConfig config, List<String> lines) {
        HudSettings hud = config.hud;
        double scale = hud.scale;
        int textWidth = MIN_WIDTH;
        for (String line : lines) textWidth = Math.max(textWidth, UiPaint.width(font, line));
        int width = HudLayout.scaled(textWidth + PAD_X * 2, scale);
        int height = HudLayout.scaled(PAD_Y * 2 + Math.max(1, lines.size()) * LINE, scale);
        HudLayout.Box inner = HudLayout.place(
                Math.max(1, screenW - MARGIN * 2), Math.max(1, screenH - MARGIN * 2),
                width, height, hud.statusX, hud.statusY);
        return new HudLayout.Box(inner.x() + MARGIN, inner.y() + MARGIN, inner.width(), inner.height());
    }

    private static List<String> lines(Minecraft client, HudSettings hud, boolean preview) {
        List<String> lines = new ArrayList<>();
        boolean showWatermark = hud.showWatermark || preview && !hud.statusVisible();
        boolean showFps = hud.showFps || preview && !hud.statusVisible();
        boolean showCoords = hud.showCoords || preview && !hud.statusVisible();
        if (showWatermark) lines.add("Donut Client");
        if (showFps) lines.add(fps(client) + " FPS");
        if (showCoords) {
            LocalPlayer player = client.player;
            if (player != null) {
                lines.add(String.format(Locale.ROOT, "XYZ  %.1f  %.1f  %.1f", player.getX(), player.getY(), player.getZ()));
            } else if (preview) {
                lines.add("XYZ  0.0  64.0  0.0");
            }
        }
        if (lines.isEmpty() && preview) {
            lines.add("Donut Client");
            lines.add(fps(client) + " FPS");
        }
        return lines;
    }

    private static int fps(Minecraft client) {
        return client.getFps();
    }

    private static void drawCard(GuiGraphics graphics, Font font, HudLayout.Box bounds, List<String> lines,
                                 int accent, double scale) {
        graphics.pose().pushMatrix();
        try {
            graphics.pose().translate(bounds.x(), bounds.y());
            graphics.pose().scale((float) scale, (float) scale);
            int width = Math.max(1, Math.round(bounds.width() / (float) scale));
            int height = Math.max(1, Math.round(bounds.height() / (float) scale));
            UiPaint.round(graphics, 0, 0, width, height, 8, 0xCC12151C);
            UiPaint.round(graphics, 0, 0, 3, height, 2, 0xFF000000 | (accent & 0xFFFFFF));
            UiPaint.outline(graphics, 0, 0, width, height, 8, 0x33FFFFFF);
            int y = PAD_Y;
            for (int i = 0; i < lines.size(); i++) {
                int color = i == 0 ? 0xFFF4F7FB : 0xFFC5CDD8;
                UiPaint.text(graphics, font, lines.get(i), PAD_X, y, color);
                y += LINE;
            }
        } finally {
            graphics.pose().popMatrix();
        }
    }
}
