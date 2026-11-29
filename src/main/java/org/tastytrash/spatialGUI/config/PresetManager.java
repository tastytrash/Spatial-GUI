package org.tastytrash.spatialGUI.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.tastytrash.spatialGUI.SpatialGUI;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PresetManager {
    public static final String DEFAULT_ID = "default";

    private static Presets presets = Presets.empty();

    public record Presets(Map<String, ConfigProfiles.Profile> entries) {
        public static Presets empty() {
            return new Presets(new LinkedHashMap<>());
        }

        public ConfigProfiles.Profile get(String id) {
            return entries.get(id);
        }

        public void put(String id, ConfigProfiles.Profile profile) {
            entries.put(id, profile);
        }

        public List<String> ids() {
            return new ArrayList<>(entries.keySet());
        }

        public int size() {
            return entries.size();
        }
    }

    private PresetManager() {}

    public static Path presetsPath() {
        return SpatialGUIConfig.configDir().resolve("spatial-gui").resolve("presets.json5");
    }

    public static List<String> names() {
        return presets.ids();
    }

    public static void reload() {
        Presets loaded = Presets.empty();
        Path path = presetsPath();

        if (!Files.exists(path)) {
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                Files.writeString(path, TEMPLATE);
            } catch (IOException e) {
                SpatialGUI.LOGGER.error("Couldn't create {}: {}", path, e.getMessage());
            }
        }

        if (Files.exists(path)) {
            try {
                loaded = parsePresets(Files.readString(path));
            } catch (IOException | RuntimeException e) {
                SpatialGUI.LOGGER.error("Couldn't read {}: {}", path, e.getMessage());
            }
        }

        presets = loaded;
        SpatialGUI.LOGGER.info("Loaded {} preset(s)", presets.size());
    }

    public static void apply(String id) {
        ConfigProfiles.Profile next = presets.get(id);
        if (next == null) {
            SpatialGUI.LOGGER.warn("Unknown preset '{}'", id);
            return;
        }

        SpatialGUIConfig config = SpatialGUIConfig.get();
        ConfigProfiles.Profile previous = presets.get(config.activePreset);
        try {
            if (previous != null) {
                SpatialGUIConfig defaults = new SpatialGUIConfig();
                for (Field field : previous.settings().keySet()) {
                    field.set(config, field.get(defaults));
                }
            }
            next.applyTo(config);
        } catch (IllegalAccessException e) {
            SpatialGUI.LOGGER.error("Couldn't apply preset '{}': {}", id, e.getMessage());
            return;
        }

        config.activePreset = id;
        SpatialGUIConfig.HANDLER.save();
        ConfigManager.clearCache();
    }

    private static Presets parsePresets(String text) {
        Presets result = Presets.empty();
        JsonObject presetsJson = JsonParser.parseString(text).getAsJsonObject().getAsJsonObject("presets");
        for (Map.Entry<String, JsonElement> entry : presetsJson.entrySet()) {
            String id = entry.getKey();
            try {
                JsonObject values = entry.getValue().getAsJsonObject();
                values.remove("activePreset");
                result.put(id, new ConfigProfiles.Profile(ConfigProfiles.parseSettings("preset " + id, values)));
            } catch (RuntimeException e) {
                SpatialGUI.LOGGER.warn("preset '{}': couldn't read, skipping: {}", id, e.getMessage());
            }
        }
        return result;
    }

    private static final String TEMPLATE = """
            // Spatial GUI presets
            // Pick one in the config (General tab). Any key from spatial-gui.json5 works.
            // Switching resets the previous preset's keys to their defaults, then applies the new one.
            {
              presets: {
                default: {},
                fast: {
                  enableCloseAnimation: false,
                  enableFadeAnimation: false,
                  enableScaleAnimation: false,
                  transitionSkipPercentage: 100,
                  disableThirdPersonParallax: true,
                  disableFirstPersonParallax: true
                },
                performance: {
                  blurWorldBackground: false,
                  worldEffect: "NONE",
                  renderPlayerInFront: false,
                  dropShadowEnabled: false,
                  hideHud: true,
                  renderScalePercent: 75
                },
                third_person_front: {
                  viewMode: "THIRD_PERSON",
                  thirdPersonFrontSpecialCase: false,
                  mirrorHeadMovement: true,
                  avatarBodyRotationOffset: 160,
                  avatarBaseYawOffset: -12
                },
                time_pause: {
                  worldEffect: "DIM",
                  blurWorldBackground: true,
                  renderPlayerInFront: true,
                  dropShadowEnabled: false,
                  hideHotbar: true,
                  overrideFov: true,
                  fovOverrideMode: "PERCENTAGE",
                  targetFovPercent: 80,
                  fovLerpSpeed: 16,
                  enableScaleAnimation: false
                }
              }
            }
            """;
}