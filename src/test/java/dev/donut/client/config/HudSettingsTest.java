package dev.donut.client.config;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HudSettingsTest {
    @TempDir Path directory;

    @Test void olderConfigurationsGainHudDefaultsWithoutLosingTheArrayListToggle() throws Exception {
        Path file = directory.resolve("old.json");
        java.nio.file.Files.writeString(file, "{\"showHud\":false,\"accentColor\":12863487}");
        ClientConfig config = new ConfigStore(file).load();
        assertFalse(config.showHud);
        assertNotNull(config.hud);
        assertTrue(config.hud.showFps);
        assertTrue(config.hud.showCoords);
        assertTrue(config.hud.showWatermark);
        assertEquals(1.0, config.hud.scale);
        assertEquals(0.0, config.hud.statusX);
        assertEquals(1.0, config.hud.arrayListX);
    }

    @Test void hudPreferencesPersistAndInvalidNumbersAreClamped() {
        ConfigStore store = new ConfigStore(directory.resolve("config.json"));
        ClientConfig config = new ClientConfig();
        config.hud.showFps = false;
        config.hud.showCoords = false;
        config.hud.scale = 1.4;
        config.hud.statusX = 0.25;
        config.hud.arrayListY = 0.8;
        store.save(config);
        ClientConfig loaded = store.load();
        assertFalse(loaded.hud.showFps);
        assertFalse(loaded.hud.showCoords);
        assertTrue(loaded.hud.showWatermark);
        assertEquals(1.4, loaded.hud.scale);
        assertEquals(0.25, loaded.hud.statusX);
        assertEquals(0.8, loaded.hud.arrayListY);

        loaded.hud.scale = Double.NaN;
        loaded.hud.statusX = 4;
        loaded.hud.arrayListY = -2;
        loaded.sanitize();
        assertEquals(1.0, loaded.hud.scale);
        assertEquals(1.0, loaded.hud.statusX);
        assertEquals(0.0, loaded.hud.arrayListY);
    }

    @Test void profilesCopyHudPlacement() {
        ClientConfig source = new ClientConfig();
        source.hud.showWatermark = false;
        source.hud.statusY = 0.4;
        ClientConfig target = new ClientConfig();
        target.applyProfile(ConfigStore.snapshot(source));
        assertFalse(target.hud.showWatermark);
        assertEquals(0.4, target.hud.statusY);
    }
}
