package academy.moodcover.config;

import academy.moodcover.config.RenderOptions.AffineSpec;
import academy.moodcover.config.RenderOptions.FunctionSpec;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import academy.moodcover.render.Palette;
import academy.moodcover.render.RenderConfig;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/** Собирает настройки рендера из CLI, JSON и выбранного пресета. */
public final class ConfigResolver {

    private static final long DEFAULT_SEED = 5L;
    private static final int DEFAULT_THREADS = 1;
    private static final String DEFAULT_OUTPUT = "result.png";
    private static final String DEFAULT_PRESET = "chill";
    private static final int DEFAULT_SYMMETRY_LEVEL = 4;
    private static final double DEFAULT_GAMMA = 2.2;

    private static final Map<String, RenderOptions> PRESETS = JsonConfigLoader.loadPresets();

    private ConfigResolver() {}

    public static RenderRequest resolve(RenderOptions cli, RenderOptions json) {
        String presetName = choose(cli.preset(), json.preset(), DEFAULT_PRESET);
        var preset = PRESETS.get(presetName.strip().toLowerCase(Locale.ROOT));
        if (preset == null) {
            throw new IllegalArgumentException("unknown preset: " + presetName);
        }

        return new RenderRequest(
                resolveRenderConfig(cli, json, preset),
                choose(cli.seed(), json.seed(), DEFAULT_SEED),
                choose(cli.threads(), json.threads(), DEFAULT_THREADS),
                Path.of(choose(cli.output(), json.output(), DEFAULT_OUTPUT)));
    }

    private static RenderConfig resolveRenderConfig(RenderOptions cli, RenderOptions json, RenderOptions preset) {
        var affines = choose(cli.affineParams(), json.affineParams(), required(preset.affineParams(), "affineParams"));
        var functions = choose(cli.functions(), json.functions(), required(preset.functions(), "functions"));
        var paletteName = choose(cli.palette(), json.palette(), required(preset.palette(), "palette"));

        return new RenderConfig(
                choose(cli.width(), json.width(), required(preset.width(), "width")),
                choose(cli.height(), json.height(), required(preset.height(), "height")),
                choose(cli.iterations(), json.iterations(), required(preset.iterations(), "iterations")),
                choose(cli.symmetryLevel(), json.symmetryLevel(), DEFAULT_SYMMETRY_LEVEL),
                choose(cli.gamma(), json.gamma(), DEFAULT_GAMMA),
                affines.stream().map(AffineSpec::toTransformation).toList(),
                functions.stream().map(ConfigResolver::weightedVariation).toList(),
                palette(paletteName));
    }

    private static <T> T required(@Nullable T value, String field) {
        if (value == null) {
            throw new IllegalStateException("В пресете отсутствует поле " + field);
        }
        return value;
    }

    private static WeightedVariation weightedVariation(FunctionSpec spec) {
        String name = spec.name();
        Variation variation;
        try {
            variation = Variation.valueOf(name.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("unknown transformation: " + name, e);
        }
        return new WeightedVariation(variation, spec.weight());
    }

    private static Palette palette(String name) {
        try {
            return Palette.valueOf(name.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("unknown palette: " + name, e);
        }
    }

    private static <T> @Nullable T choose(@Nullable T cli, @Nullable T json) {
        return cli != null ? cli : json;
    }

    private static <T> T choose(@Nullable T cli, @Nullable T json, T fallback) {
        return Objects.requireNonNullElse(choose(cli, json), fallback);
    }
}
