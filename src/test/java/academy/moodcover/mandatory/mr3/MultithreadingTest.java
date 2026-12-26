package academy.moodcover.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.cli.RenderCommand;
import academy.moodcover.config.RenderRequest;
import academy.moodcover.render.FlameRenderer;
import academy.moodcover.support.CliRunner;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

/** Обязательные тесты: многопоточность и benchmark. */
@DisplayName("MR3. Многопоточность и benchmark")
class MultithreadingTest {

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    @DisplayName("Рендер на {0} потоках завершается успешно и даёт непустое изображение")
    void multithreadedRenderProducesNonEmptyImage(int threads, @TempDir Path tempDir) throws IOException {
        var args = renderArgs(threads);
        var result = CliRunner.run(tempDir, null, args);
        assertThat(result.exitCode()).as("%s", result).isZero();

        var image = ImageIO.read(tempDir.resolve("render.png").toFile());
        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(96);
        assertThat(image.getHeight()).isEqualTo(64);
        var actual = pixels(image);
        assertThat(Arrays.stream(actual).anyMatch(rgb -> (rgb & 0xffffff) != 0)).isTrue();

        var request = resolveRequest(args);
        var expected = new FlameRenderer().render(request.renderConfig(), request.seed(), threads);
        assertThat(actual).containsExactly(pixels(expected));
    }

    @Test
    @DisplayName("Многопоточный рендер не приводит к исключениям конкурентного доступа")
    void noConcurrencyExceptions() throws IOException, InterruptedException, ExecutionException {
        var request = resolveRequest(renderArgs(4));
        var renderer = new FlameRenderer();
        var start = new CyclicBarrier(2);
        Callable<BufferedImage> render = () -> {
            start.await();
            return renderer.render(request.renderConfig(), request.seed(), request.threads());
        };

        try (var callers = Executors.newFixedThreadPool(2)) {
            for (var result : callers.invokeAll(List.of(render, render), 10, TimeUnit.SECONDS)) {
                assertThat(result.get()).isNotNull();
            }
        }
    }

    @Test
    @DisplayName("Одинаковые конфиг, seed и число потоков дают одинаковый результат")
    void resultIsReproducibleForFixedThreadCount() throws IOException {
        var request = resolveRequest(renderArgs(4));
        var renderer = new FlameRenderer();

        var first = renderer.render(request.renderConfig(), request.seed(), request.threads());
        var second = renderer.render(request.renderConfig(), request.seed(), request.threads());

        assertThat(pixels(second)).containsExactly(pixels(first));
    }

    @Test
    @DisplayName("Benchmark-отчёт содержит строки для 1, 2, 4 и 8 потоков со временем и speedup")
    void benchmarkReportHasAllThreadCounts(@TempDir Path tempDir) throws IOException {
        var config = Files.writeString(tempDir.resolve("benchmark.json"), """
                {"width":64,"height":48,"iterations":1001,"seed":42,"palette":"mono"}
                """);
        var result = CliRunner.run(
                tempDir,
                null,
                "benchmark",
                "--config",
                config.toString(),
                "--threads",
                "1,2,4,8",
                "--output",
                "reports/benchmark.md");
        assertThat(result.exitCode()).as("%s", result).isZero();

        var report = Files.readString(tempDir.resolve("reports/benchmark.md"));
        assertThat(report)
                .contains(
                        "| Threads | Time ms | Speedup |",
                        """
                ## Файл изображения

                    %s

                ## Конфиг
                """.formatted(Path.of("reports", "benchmark.png")),
                        "\"seed\" : 42",
                        "\"output\" :");
        var rowPattern = Pattern.compile("\\| (\\d+) \\| (\\d+\\.\\d+) \\| (\\d+\\.\\d+) \\|");
        var counts = new ArrayList<Integer>();
        for (String line : report.lines().toList()) {
            var row = rowPattern.matcher(line);
            if (row.matches()) {
                int threads = Integer.parseInt(row.group(1));
                assertThat(Double.parseDouble(row.group(2))).isPositive();
                if (threads == 1) {
                    assertThat(Double.parseDouble(row.group(3))).isEqualTo(1.0);
                }
                counts.add(threads);
            }
        }
        assertThat(counts).containsExactly(1, 2, 4, 8);

        var image = ImageIO.read(tempDir.resolve("reports/benchmark.png").toFile());
        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(64);
        assertThat(image.getHeight()).isEqualTo(48);
        assertThat(Arrays.stream(pixels(image)).anyMatch(rgb -> (rgb & 0xffffff) != 0))
                .isTrue();
    }

    private static String[] renderArgs(int threads) {
        return new String[] {
            "--width", "96",
            "--height", "64",
            "--iterations", "5001",
            "--seed", "42",
            "--threads", Integer.toString(threads),
            "--output", "render.png"
        };
    }

    private static RenderRequest resolveRequest(String... args) throws IOException {
        var command = new RenderCommand();
        new CommandLine(command).parseArgs(args);
        return command.resolveRequest();
    }

    private static int[] pixels(BufferedImage image) {
        return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
    }
}
