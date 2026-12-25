package dev.donut.client.gui;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class HudLayoutTest {
    @Test void widgetsStayInsideTheScreenAtEveryCorner() {
        HudLayout.Box topLeft = HudLayout.place(320, 180, 90, 40, 0, 0);
        HudLayout.Box bottomRight = HudLayout.place(320, 180, 90, 40, 1, 1);
        assertEquals(0, topLeft.x());
        assertEquals(0, topLeft.y());
        assertEquals(230, bottomRight.x());
        assertEquals(140, bottomRight.y());
        assertTrue(bottomRight.right() <= 320);
        assertTrue(bottomRight.bottom() <= 180);
    }

    @Test void oversizedWidgetsPinToTheOrigin() {
        HudLayout.Box box = HudLayout.place(80, 40, 120, 60, 1, 1);
        assertEquals(0, box.x());
        assertEquals(0, box.y());
    }

    @Test void normalizeRoundTripsAMovedWidget() {
        HudLayout.Box placed = HudLayout.place(400, 240, 100, 50, 0.5, 0.25);
        double[] normalized = HudLayout.normalize(400, 240, 100, 50, placed.x(), placed.y());
        assertEquals(0.5, normalized[0], 0.01);
        assertEquals(0.25, normalized[1], 0.01);
    }
}
