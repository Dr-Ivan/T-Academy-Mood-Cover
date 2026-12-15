package academy.moodcover.cli;

import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.JsonConfigLoader;
import academy.moodcover.config.RenderOptions;
import academy.moodcover.config.RenderOptions.AffineSpec;
import academy.moodcover.config.RenderOptions.FunctionSpec;
import academy.moodcover.config.RenderRequest;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Option;

/** Аргументы рендера, заданные в командной строке. */
final class RenderArguments {

    private static final String FUNCTIONS = "--functions";
    private static final String AFFINE_PARAMS = "--affine-params";
    private static final int AFFINE_COEFFICIENTS = 6;

    @Option(names = "--config", paramLabel = "FILE", description = "Путь к JSON-конфигу.")
    private @Nullable Path config;

    @Option(names = "--preset", paramLabel = "NAME", description = "Пресет: chill, energy, focus, party.")
    private @Nullable String preset;

    @Option(names = "--palette", paramLabel = "NAME", description = "Палитра: warm, cold, neon, pastel, mono.")
    private @Nullable String palette;

    @Option(names = "--width", paramLabel = "PX", description = "Ширина кадра в пикселях.")
    private @Nullable Integer width;

    @Option(names = "--height", paramLabel = "PX", description = "Высота кадра в пикселях.")
    private @Nullable Integer height;

    @Option(names = "--iterations", paramLabel = "N", description = "Число итераций после прогрева.")
    private @Nullable Integer iterations;

    @Option(names = "--seed", paramLabel = "N", description = "Начальное состояние генератора случайных чисел.")
    private @Nullable Long seed;

    @Option(names = "--threads", paramLabel = "N", description = "Число потоков. В MR2 рендер использует 1 поток.")
    private @Nullable Integer threads;

    @Option(names = "--output", paramLabel = "FILE", description = "Выходной файл .png.")
    private @Nullable String output;

    @Option(
            names = FUNCTIONS,
            paramLabel = "NAME:WEIGHT,...",
            description = "Вариации с весами, например swirl:1.0,horseshoe:0.8.")
    private @Nullable String functions;

    @Option(
            names = AFFINE_PARAMS,
            paramLabel = "A,B,C,D,E,F[;...]",
            description = "Шесть коэффициентов через запятую. Преобразования разделяются точкой с запятой.")
    private @Nullable String affineParams;

    @Option(names = "--gamma", paramLabel = "N", description = "Положительное значение гаммы.")
    private @Nullable Double gamma;

    @Option(names = "--symmetry-level", paramLabel = "N", description = "Число поворотов, включая исходное положение.")
    private @Nullable Integer symmetryLevel;

    RenderRequest resolve() throws IOException {
        var cli = new RenderOptions(
                width,
                height,
                iterations,
                seed,
                threads,
                output,
                preset,
                palette,
                gamma,
                symmetryLevel,
                parseFunctions(functions),
                parseAffines(affineParams));
        var path = config;
        var json = path == null ? RenderOptions.empty() : JsonConfigLoader.load(path);
        return ConfigResolver.resolve(cli, json);
    }

    private static @Nullable List<FunctionSpec> parseFunctions(@Nullable String input) {
        if (input == null) {
            return null;
        }
        if (input.isBlank()) {
            return List.of();
        }

        var result = new ArrayList<FunctionSpec>();
        for (String entry : input.split(",", -1)) {
            String[] parts = entry.split(":", -1);
            if (parts.length != 2 || parts[0].isBlank()) {
                throw new IllegalArgumentException("Для " + FUNCTIONS + " ожидается имя:вес, получено '" + entry + "'");
            }
            result.add(new FunctionSpec(parts[0].strip(), number(parts[1], FUNCTIONS)));
        }
        return result;
    }

    private static @Nullable List<AffineSpec> parseAffines(@Nullable String input) {
        if (input == null) {
            return null;
        }
        if (input.isBlank()) {
            return List.of();
        }

        var result = new ArrayList<AffineSpec>();
        for (String group : input.split(";", -1)) {
            String[] parts = group.split(",", -1);
            if (parts.length != AFFINE_COEFFICIENTS) {
                throw new IllegalArgumentException(
                        "Для " + AFFINE_PARAMS + " ожидается шесть коэффициентов, получено '" + group + "'");
            }

            var coefficients = Arrays.stream(parts)
                    .mapToDouble(value -> number(value, AFFINE_PARAMS))
                    .iterator();
            result.add(new AffineSpec(
                    coefficients.nextDouble(),
                    coefficients.nextDouble(),
                    coefficients.nextDouble(),
                    coefficients.nextDouble(),
                    coefficients.nextDouble(),
                    coefficients.nextDouble()));
        }
        return result;
    }

    private static double number(String value, String option) {
        try {
            return Double.parseDouble(value.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("В " + option + " некорректное число '" + value + "'", e);
        }
    }
}
