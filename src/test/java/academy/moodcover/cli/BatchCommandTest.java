package academy.moodcover.cli;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.support.CliRunner;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine;

@DisplayName("Серийный рендер")
class BatchCommandTest {

    @Test
    @DisplayName("Серия создаёт три PNG с воспроизводимыми seed")
    void rendersReplayableSequence(@TempDir Path tempDir) throws IOException {
        var config = Files.writeString(tempDir.resolve("cover.json"), """
                {"width":48,"height":36,"iterations":250,"seed":50,"threads":2}
                """);
        var result = CliRunner.run(
                tempDir,
                null,
                "batch",
                "--config",
                config.toString(),
                "--width",
                "64",
                "--seed",
                "5",
                "--count",
                "3",
                "--output",
                "covers/chill.png");

        var first = Path.of("covers", "chill-001.png");
        var second = Path.of("covers", "chill-002.png");
        var third = Path.of("covers", "chill-003.png");
        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(result.stdout().lines())
                .containsExactly(
                        "PNG сохранён в " + first + " (seed=5)",
                        "PNG сохранён в " + second + " (seed=6)",
                        "PNG сохранён в " + third + " (seed=7)");
        assertThat(tempDir.resolve("covers/chill.png")).doesNotExist();

        int[] secondPixels = pixels(tempDir.resolve(second));
        assertThat(Arrays.stream(secondPixels).anyMatch(rgb -> (rgb & 0xffffff) != 0))
                .isTrue();
        assertThat(pixels(tempDir.resolve(first))).isNotEqualTo(secondPixels);
        assertThat(pixels(tempDir.resolve(third))).isNotEqualTo(secondPixels);

        var replay = CliRunner.run(
                tempDir, null, "--config", config.toString(), "--width", "64", "--seed", "6", "--output", "replay.png");

        assertThat(replay.exitCode()).as("%s", replay).isZero();
        assertThat(secondPixels).containsExactly(pixels(tempDir.resolve("replay.png")));
    }

    @ParameterizedTest(name = "count={0}, seed={1}")
    @CsvSource({"0, 5, count", "-1, 5, count", "2, 9223372036854775807, seed"})
    @DisplayName("Некорректные параметры серии отклоняются до записи")
    void rejectsInvalidRanges(String count, String seed, String message, @TempDir Path tempDir) {
        var output = tempDir.resolve("covers").resolve("chill.png");
        var errors = new StringWriter();
        var commandLine = new CommandLine(new RenderCommand());
        commandLine.setErr(new PrintWriter(errors));

        int exitCode = commandLine.execute("batch", "--count", count, "--seed", seed, "--output", output.toString());

        assertThat(exitCode).isEqualTo(2);
        assertThat(errors.toString()).contains(message);
        assertThat(output.getParent()).doesNotExist();
    }

    @Test
    @DisplayName("При сбое записи серия сохраняет уже готовые PNG и останавливается")
    void retainsCompletedImagesOnFailure(@TempDir Path tempDir) throws IOException {
        var covers = tempDir.resolve("covers");
        Files.createDirectories(covers.resolve("chill.png"));
        Files.createDirectory(covers.resolve("chill-002.png"));

        var result = CliRunner.run(
                tempDir,
                null,
                "batch",
                "--count",
                "3",
                "--width",
                "32",
                "--height",
                "24",
                "--iterations",
                "64",
                "--output",
                "covers/chill.png");

        assertThat(result.exitCode()).as("%s", result).isEqualTo(1);
        assertThat(result.stdout()).contains("chill-001.png", "seed=5");
        assertThat(result.stderr())
                .contains("Рендер 32x24, 64 итераций, seed=5", "Путь к PNG указывает на каталог", "chill-002.png")
                .doesNotContain("Рендер 32x24, 64 итераций, seed=6");
        assertThat(covers.resolve("chill.png")).isDirectory();
        assertThat(covers.resolve("chill-001.png")).isRegularFile();
        assertThat(covers.resolve("chill-002.png")).isDirectory();
        assertThat(covers.resolve("chill-003.png")).doesNotExist();
    }

    @Test
    @DisplayName("Параметры серии перед подкомандой отклоняются до записи")
    void rejectsOptionsBeforeBatch(@TempDir Path tempDir) {
        var result = CliRunner.run(tempDir, null, "--seed", "99", "--output", "requested.png", "batch", "--count", "1");

        assertThat(result.exitCode()).as("%s", result).isEqualTo(2);
        assertThat(result.stderr()).contains("Параметры серии указываются после batch");
        assertThat(result.stdout()).isBlank();
        assertThat(tempDir.resolve("result-001.png")).doesNotExist();
        assertThat(tempDir.resolve("requested-001.png")).doesNotExist();
    }

    private static int[] pixels(Path path) throws IOException {
        var image = ImageIO.read(path.toFile());
        assertThat(image).as("%s", path).isNotNull();
        assertThat(image.getWidth()).isEqualTo(64);
        assertThat(image.getHeight()).isEqualTo(36);
        return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
    }
}
