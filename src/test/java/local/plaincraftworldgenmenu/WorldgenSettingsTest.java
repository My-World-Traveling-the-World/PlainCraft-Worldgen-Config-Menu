package local.plaincraftworldgenmenu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import local.plaincraftworldgenmenu.PlainCraftWorldgenConfigMenu.Targets;
import local.plaincraftworldgenmenu.PlainCraftWorldgenConfigMenu.WorldgenSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class WorldgenSettingsTest {
    private static final Targets ALL = new Targets(true, true, true, true, true);
    @TempDir Path config;
    @TempDir Path edits;

    @ParameterizedTest
    @ValueSource(ints = {2048, 6000, 384, 256})
    void anotherModDoesNotRewriteTectonicOrCreateUntouchedFiles(int height) throws IOException {
        String original = """
                { "minor_version": 26, "global_terrain": { "max_y": %d, "vertical_scale": 7.25 } }
                """.formatted(height);
        Files.writeString(config.resolve("tectonic.json"), original);
        WorldgenSettings opened = WorldgenSettings.load(config);
        assertEquals(height > 384, opened.tectonicIncreasedHeight());
        Files.writeString(edits.resolve("tectonic.json"), original);
        Files.writeString(edits.resolve("terralith.json"), """
                {"modules":{"skylands":false}}
                """);
        WorldgenSettings.load(edits).save(config, ALL, opened);
        assertEquals(original, Files.readString(config.resolve("tectonic.json")));
        assertEquals(json("""
                {"modules":{"skylands":false}}
                """), read("terralith.json"));
        assertFalse(Files.exists(config.resolve("lithostitched.json")));
        assertFalse(Files.exists(config.resolve("structurify.json")));
        assertFalse(Files.exists(config.resolve("ctov.json")));
    }

    @ParameterizedTest
    @ValueSource(ints = {2048, 6000, 384})
    void changingTectonicFieldPreservesCustomValuesAndSparseStructure(int height) throws IOException {
        String original = """
                {
                  "minor_version": 26,
                  "general": {"snow_start_offset": 1250},
                  "global_terrain": {"max_y": %d, "vertical_scale": 8.5, "lava_tunnels": true},
                  "oceans": {"monument_offset": -75, "deep_ocean_depth": -3.4},
                  "additional": {"keys": ["custom", 2], "optional": null}
                }
                """.formatted(height);
        JsonObject expected = json(original);
        expected.getAsJsonObject("global_terrain").addProperty("lava_tunnels", false);
        saveTectonic(original, expected.toString());
        assertEquals(expected, read("tectonic.json"));
    }

    @ParameterizedTest
    @CsvSource({"2048,320", "6000,320", "320,640", "384,640"})
    void onlyExplicitHeightToggleAppliesPreset(int initial, int target) throws IOException {
        String template = """
                {"global_terrain":{"max_y":%d,"min_y":-128},"oceans":{"monument_offset":-50}}
                """;
        String expected = template.formatted(target);
        saveTectonic(template.formatted(initial), expected);
        assertEquals(json(expected), read("tectonic.json"));
    }

    @Test
    void legacyUsesBooleanAndKeepsUnknownKeysAndRanges() throws IOException {
        String original = """
                {"feature_toggles":{"increased_height":false,"other":true},"terrain_scales":{"vertical_multiplier":10.5}}
                """;
        JsonObject expected = json(original);
        expected.getAsJsonObject("feature_toggles").addProperty("increased_height", true);
        saveTectonic(original, expected.toString());
        assertEquals(expected, read("tectonic.json"));
    }

    @Test
    void explicitOffsetAndScaleChangesKeepLatestHeightIncludingExternalEdit() throws IOException {
        Path file = config.resolve("tectonic.json");
        Files.writeString(file, """
                {"global_terrain":{"max_y":2048},"oceans":{"monument_offset":-62}}
                """);
        WorldgenSettings opened = WorldgenSettings.load(config);
        Files.writeString(file, """
                {"global_terrain":{"max_y":6000,"extra":1},"oceans":{"monument_offset":-62}}
                """);
        Files.writeString(edits.resolve("tectonic.json"), """
                {"global_terrain":{"max_y":2048,"vertical_scale":1.9},"oceans":{"monument_offset":0}}
                """);
        WorldgenSettings.load(edits).save(config, ALL, opened);
        assertEquals(json("""
                {"global_terrain":{"max_y":6000,"extra":1,"vertical_scale":1.9},"oceans":{"monument_offset":0}}
                """), read("tectonic.json"));
    }

    @Test
    void externalHeightWrittenDuringSerializationIsMergedBeforeReplacement() throws IOException {
        Path file = config.resolve("tectonic.json");
        Files.writeString(file, """
                {"global_terrain":{"max_y":2048,"vertical_scale":1.1}}
                """);
        JsonObject opened = json("""
                {"global_terrain":{"max_y":640,"vertical_scale":1.1}}
                """);
        JsonObject edited = opened.deepCopy();
        // 让外部写入恰好发生在第一次序列化中，避免使用定时等待或依赖机器速度。
        edited.getAsJsonObject("global_terrain").addProperty("vertical_scale", new BigDecimal("1.9") {
            private boolean changed;

            @Override
            public String toString() {
                if (!changed) {
                    changed = true;
                    try {
                        Files.writeString(file, """
                                {"global_terrain":{"max_y":6000,"vertical_scale":1.1,"extra":true}}
                                """);
                    } catch (IOException failure) {
                        throw new UncheckedIOException(failure);
                    }
                }
                return super.toString();
            }
        });
        PlainCraftWorldgenConfigMenu.saveChanges(file, opened, edited);
        assertEquals(json("""
                {"global_terrain":{"max_y":6000,"vertical_scale":1.9,"extra":true}}
                """), read("tectonic.json"));
    }

    @Test
    void otherSettingsAlsoKeepUntouchedValuesAndAbsentKeys() throws IOException {
        String ctov = """
                {"weights":{"largeVillageWeight":200}}
                """;
        String structurify = """
                {"general":{"global_spacing_and_separation_modifier":9.75}}
                """;
        Files.writeString(config.resolve("ctov.json"), ctov);
        Files.writeString(config.resolve("structurify.json"), structurify);
        Files.writeString(edits.resolve("ctov.json"), ctov);
        Files.writeString(edits.resolve("structurify.json"), structurify);
        Files.writeString(edits.resolve("lithostitched.json"), """
                {"log_debug_messages":true}
                """);
        WorldgenSettings.load(edits).save(config, ALL, WorldgenSettings.load(config));
        assertFalse(Files.exists(config.resolve("tectonic.json")));
        assertEquals(ctov, Files.readString(config.resolve("ctov.json")));
        assertEquals(structurify, Files.readString(config.resolve("structurify.json")));
        assertEquals(json("{\"log_debug_messages\":true}"), read("lithostitched.json"));
    }

    @Test
    void damagedFileCannotBeReplacedByDefaults() throws IOException {
        String damaged = "{\"global_terrain\":{\"max_y\":2048,";
        assertThrows(IllegalStateException.class, () -> saveTectonic(damaged, """
                {"global_terrain":{"max_y":320}}
                """));
        assertEquals(damaged, Files.readString(config.resolve("tectonic.json")));
    }

    private void saveTectonic(String original, String edited) throws IOException {
        // 使用同一读取入口构造开屏和编辑后的值，保存经过实际菜单回调使用的整条路径。
        Files.writeString(config.resolve("tectonic.json"), original);
        Files.writeString(edits.resolve("tectonic.json"), edited);
        WorldgenSettings.load(edits).save(config, ALL, WorldgenSettings.load(config));
    }

    private JsonObject read(String name) throws IOException {
        return json(Files.readString(config.resolve(name)));
    }

    private static JsonObject json(String source) {
        return JsonParser.parseString(source).getAsJsonObject();
    }
}
