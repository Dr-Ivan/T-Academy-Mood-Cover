package academy.moodcover.config;

import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.type.LogicalType;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Читает частичные настройки из JSON и загружает встроенные пресеты. */
public final class JsonConfigLoader {

    private static final String PRESETS_RESOURCE = "/presets.json";
    private static final JsonMapper MAPPER = JsonMapper.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS, DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
            .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
            .withCoercionConfig(
                    LogicalType.Textual,
                    config -> config.setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                            .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                            .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail))
            .build();

    private JsonConfigLoader() {}

    public static RenderOptions load(Path path) throws IOException {
        try (var input = Files.newInputStream(path)) {
            return MAPPER.treeToValue(readObject(input), RenderOptions.class);
        } catch (IOException e) {
            throw new IOException("Не удалось прочитать JSON-конфиг " + path + ": " + e.getMessage(), e);
        }
    }

    static Map<String, RenderOptions> loadPresets() {
        try (var input = JsonConfigLoader.class.getResourceAsStream(PRESETS_RESOURCE)) {
            if (input == null) {
                throw new IOException("Ресурс отсутствует");
            }

            var presets = new HashMap<String, RenderOptions>();
            for (var entry : readObject(input).properties()) {
                if (!entry.getValue().isObject()) {
                    throw new IOException("Пресет " + entry.getKey() + " должен быть JSON-объектом");
                }
                presets.put(entry.getKey(), MAPPER.treeToValue(entry.getValue(), RenderOptions.class));
            }
            return Map.copyOf(presets);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось загрузить " + PRESETS_RESOURCE + ": " + e.getMessage(), e);
        }
    }

    private static JsonNode readObject(InputStream input) throws IOException {
        var root = MAPPER.readTree(input);
        if (root == null || !root.isObject()) {
            throw new IOException("Ожидается JSON-объект");
        }
        rejectNulls(root, "$");
        return root;
    }

    private static void rejectNulls(JsonNode node, String path) throws IOException {
        if (node.isNull()) {
            throw new IOException("Поле " + path + " содержит null");
        }
        for (var entry : node.properties()) {
            rejectNulls(entry.getValue(), path + "." + entry.getKey());
        }
        if (node.isArray()) {
            for (int index = 0; index < node.size(); index++) {
                rejectNulls(node.path(index), path + "[" + index + "]");
            }
        }
    }
}
