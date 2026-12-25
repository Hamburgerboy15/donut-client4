package dev.donut.client.gui;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.input.ModuleKeybinds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import static dev.donut.client.gui.UiPaint.outline;
import static dev.donut.client.gui.UiPaint.smallText;
import static dev.donut.client.gui.UiPaint.smallWidth;

/** Live editor for dragging the status card and array list around the screen. */
public final class HudLayoutEditorScreen extends Screen {
    private enum Target { NONE, STATUS, ARRAY_LIST }

    private final Screen parent;
    private final ClientConfig config;
    private final Runnable save;
    private Target dragging = Target.NONE;
    private Target selected = Target.STATUS;
    private boolean dirty;
    private double grabX, grabY;

    public HudLayoutEditorScreen(Screen parent, ClientConfig config, Runnable save) {
        super(Component.literal("Move HUD"));
        this.parent = parent;
        this.config = config;
        this.save = save;
    }

    @Override
    protected void init() {
        dragging = Target.NONE;
        int buttonWidth = Math.min(132, Math.max(60, (width - 32) / 2));
        addRenderableWidget(Button.builder(Component.literal("Reset positions"), button -> {
            config.hud.statusX = 0;
            config.hud.statusY = 0;
            config.hud.arrayListX = 1;
            config.hud.arrayListY = 0;
            dirty = true;
            flush();
        }).bounds(width / 2 - buttonWidth - 4, height - 32, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(width / 2 + 4, height - 32, buttonWidth, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x28060A12);
        if (dragging != Target.NONE) {
            graphics.fill(width / 2, 0, width / 2 + 1, height, 0x307A91B8);
            graphics.fill(0, height / 2, width, height / 2 + 1, 0x307A91B8);
        }
        StatusHud.renderPreview(graphics, font, config);
        ModuleArrayList.renderPreview(graphics, font, config);
        HudLayout.Box status = StatusHud.layout(width, height, font, config);
        HudLayout.Box arrayList = ModuleArrayList.layout(width, height, font, config);
        highlight(graphics, status, selected == Target.STATUS || status.contains(mouseX, mouseY));
        highlight(graphics, arrayList, selected == Target.ARRAY_LIST || arrayList.contains(mouseX, mouseY));
        String hint = "Drag a widget  /  Arrow keys to adjust  /  Esc to return";
        smallText(graphics, font, hint, Math.max(6, (width - smallWidth(font, hint)) / 2f), height - 49, 0xFFD2D9EA);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (super.mouseClicked(event, doubled)) return true;
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) return false;
        HudLayout.Box status = StatusHud.layout(width, height, font, config);
        HudLayout.Box arrayList = ModuleArrayList.layout(width, height, font, config);
        if (status.contains(event.x(), event.y())) {
            beginDrag(Target.STATUS, event.x() - status.x(), event.y() - status.y());
            return true;
        }
        if (arrayList.contains(event.x(), event.y())) {
            beginDrag(Target.ARRAY_LIST, event.x() - arrayList.x(), event.y() - arrayList.y());
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging == Target.NONE) return super.mouseDragged(event, dx, dy);
        if (dragging == Target.STATUS) {
            StatusHud.moveTo(config, width, height, font, event.x() - grabX, event.y() - grabY);
        } else {
            ModuleArrayList.moveTo(config, width, height, font, event.x() - grabX, event.y() - grabY);
        }
        dirty = true;
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging == Target.NONE) return super.mouseReleased(event);
        dragging = Target.NONE;
        flush();
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int dx = event.key() == GLFW.GLFW_KEY_LEFT ? -1 : event.key() == GLFW.GLFW_KEY_RIGHT ? 1 : 0;
        int dy = event.key() == GLFW.GLFW_KEY_UP ? -1 : event.key() == GLFW.GLFW_KEY_DOWN ? 1 : 0;
        if (dx != 0 || dy != 0) {
            int step = (event.modifiers() & GLFW.GLFW_MOD_SHIFT) != 0 ? 10 : 1;
            HudLayout.Box bounds = selected == Target.ARRAY_LIST
                    ? ModuleArrayList.layout(width, height, font, config)
                    : StatusHud.layout(width, height, font, config);
            if (selected == Target.ARRAY_LIST) {
                ModuleArrayList.moveTo(config, width, height, font, bounds.x() + dx * step, bounds.y() + dy * step);
            } else {
                StatusHud.moveTo(config, width, height, font, bounds.x() + dx * step, bounds.y() + dy * step);
            }
            dirty = true;
            flush();
            return true;
        }
        return super.keyPressed(event);
    }

    private void beginDrag(Target target, double x, double y) {
        selected = target;
        dragging = target;
        grabX = x;
        grabY = y;
    }

    private void highlight(GuiGraphics graphics, HudLayout.Box bounds, boolean active) {
        if (!active) return;
        outline(graphics, bounds.x(), bounds.y(), bounds.width(), bounds.height(), 8, 0x70DFE8FF);
    }

    private void flush() {
        if (!dirty) return;
        save.run();
        dirty = false;
    }

    @Override
    public void onClose() {
        flush();
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        dragging = Target.NONE;
        flush();
        ModuleKeybinds.suppressUntilReleased(minecraft);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
