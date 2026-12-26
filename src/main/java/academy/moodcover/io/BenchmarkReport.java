package academy.moodcover.io;

import academy.moodcover.benchmark.RenderBenchmark;
import academy.moodcover.benchmark.RenderBenchmark.Measurement;
import academy.moodcover.config.RenderRequest;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Представляет результаты одного benchmark в Markdown или HTML. */
public enum BenchmarkReport {
    MARKDOWN(".md") {
        @Override
        String format(String imagePath, String config, List<Measurement> measurements) {
            var rows = new StringBuilder();
            for (var measurement : measurements) {
                rows.append(String.format(
                        Locale.ROOT,
                        "| %d | %.3f | %.2f |%n",
                        measurement.threads(),
                        measurement.milliseconds(),
                        measurement.speedup()));
            }
            return """
                    # MoodCover benchmark

                    %s

                    | Threads | Time ms | Speedup |
                    | ---: | ---: | ---: |
                    %s
                    ## Файл изображения

                    %s
                    ## Конфиг

                    ```json
                    %s
                    ```
                    """.formatted(METHOD, rows, imagePath.indent(MARKDOWN_CODE_INDENT), config);
        }
    },
    HTML(".html") {
        @Override
        String format(String imagePath, String config, List<Measurement> measurements) {
            var rows = new StringBuilder();
            for (var measurement : measurements) {
                rows.append(String.format(
                        Locale.ROOT,
                        "<tr><td>%d</td><td>%.3f</td><td>%.2f</td></tr>%n",
                        measurement.threads(),
                        measurement.milliseconds(),
                        measurement.speedup()));
            }
            return """
                    <!doctype html>
                    <html lang="ru">
                    <head>
                      <meta charset="UTF-8">
                      <meta name="viewport" content="width=device-width, initial-scale=1">
                      <title>MoodCover benchmark</title>
                      <style>
                        body { font-family: system-ui, sans-serif; max-width: 56rem; margin: 2rem auto; padding: 0 1rem; }
                        table { border-collapse: collapse; }
                        th, td { padding: .5rem 1rem; border: 1px solid #bbb; text-align: right; }
                        pre { padding: 1rem; background: #f3f4f6; overflow: auto; }
                        p code { white-space: pre-wrap; overflow-wrap: anywhere; }
                      </style>
                    </head>
                    <body>
                      <h1>MoodCover benchmark</h1>
                      <p>%s</p>
                      <table>
                        <thead><tr><th>Threads</th><th>Time ms</th><th>Speedup</th></tr></thead>
                        <tbody>
                    %s    </tbody>
                      </table>
                      <h2>Файл изображения</h2>
                      <p><code>%s</code></p>
                      <h2>Конфиг</h2>
                      <pre>%s</pre>
                    </body>
                    </html>
                    """.formatted(METHOD, rows, escapeHtml(imagePath), escapeHtml(config));
        }
    };

    private static final int MARKDOWN_CODE_INDENT = 4;
    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private static final String METHOD =
            """
        Для каждого числа потоков выполнен один прогрев и взята медиана %d замеров.
        Таймер охватывает рендер до готового изображения.
        Speedup показывает отношение времени на одном потоке к текущему.
        Threads отражает запрошенное число потоков. Число рабочих задач ограничено числом итераций.
        PNG сохранён из однопоточного запуска.
        """.formatted(RenderBenchmark.MEASURED_RUNS).strip();

    private final String extension;

    BenchmarkReport(String extension) {
        this.extension = extension;
    }

    public static BenchmarkReport forOutput(Path report) {
        var fileName = report.getFileName();
        if (fileName != null) {
            String name = fileName.toString().toLowerCase(Locale.ROOT);
            for (var format : values()) {
                if (name.endsWith(format.extension)) {
                    return format;
                }
            }
        }
        throw new IllegalArgumentException("--output для benchmark должен заканчиваться на .md или .html");
    }

    public Path pngPath(Path report) {
        String name = Objects.requireNonNull(report.getFileName()).toString();
        return report.resolveSibling(name.substring(0, name.length() - extension.length()) + ".png");
    }

    public void write(Path output, RenderRequest request, List<Measurement> measurements) throws IOException {
        String content = format(request.output().toString(), configJson(request), measurements);
        AtomicFileWriter.write(output, temporary -> Files.writeString(temporary, content));
    }

    abstract String format(String imagePath, String config, List<Measurement> measurements);

    private static String configJson(RenderRequest request) throws IOException {
        var config = request.renderConfig();
        var json = MAPPER.createObjectNode();
        json.put("width", config.width())
                .put("height", config.height())
                .put("iterations", config.iterationCount())
                .put("seed", request.seed())
                .put("threads", request.threads())
                .put("output", request.output().toString())
                .put("palette", config.palette().name().toLowerCase(Locale.ROOT))
                .put("gamma", config.gamma())
                .put("symmetryLevel", config.symmetryLevel());
        var functions = json.putArray("functions");
        for (var weighted : config.variations()) {
            functions
                    .addObject()
                    .put("name", weighted.variation().name().toLowerCase(Locale.ROOT))
                    .put("weight", weighted.weight());
        }
        json.set("affineParams", MAPPER.valueToTree(config.affineTransformations()));
        return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(json);
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
