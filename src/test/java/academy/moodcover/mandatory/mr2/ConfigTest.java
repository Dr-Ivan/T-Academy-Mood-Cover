package academy.moodcover.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.moodcover.cli.RenderCommand;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.JsonConfigLoader;
import academy.moodcover.config.RenderOptions;
import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import academy.moodcover.render.Palette;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

/** Обязательные тесты: конфигурация. */
@DisplayName("MR2. Конфигурация")
class ConfigTest {

    @ParameterizedTest
    @ValueSource(strings = {"--width", "--height", "--iterations", "--threads"})
    @DisplayName("Значение <= 0 для \"{0}\" отклоняется")
    void nonPositiveNumbersAreRejected(String option, @TempDir Path tempDir) {
        String output = tempDir.resolve("rejected.png").toString();
        for (String value : new String[] {"0", "-1"}) {
            assertUsageError(option.substring(2), option, value, "--output", output);
        }
    }

    @Test
    @DisplayName("Пустой список трансформаций отклоняется")
    void emptyFunctionListIsRejected(@TempDir Path tempDir) {
        assertUsageError(
                "Нужна хотя бы одна вариация",
                "--functions=",
                "--output",
                tempDir.resolve("rejected.png").toString());
    }

    @Test
    @DisplayName("Неизвестная трансформация отклоняется с понятным сообщением")
    void unknownFunctionIsRejected(@TempDir Path tempDir) {
        assertUsageError(
                "Error: unknown transformation: spiral",
                "--functions",
                "spiral:1.0",
                "--output",
                tempDir.resolve("rejected.png").toString());
    }

    @Test
    @DisplayName("Файл вывода без расширения .png отклоняется")
    void outputWithoutPngExtensionIsRejected(@TempDir Path tempDir) {
        var output = tempDir.resolve("cover.jpg");

        assertUsageError(".png", "--output", output.toString());

        assertThat(output).doesNotExist();
    }

    @Test
    @DisplayName("Параметры читаются из JSON-конфига")
    void parametersAreReadFromJson(@TempDir Path tempDir) throws IOException {
        var path = Files.writeString(tempDir.resolve("cover.json"), """
            {
              "width": 640,
              "height": 360,
              "iterations": 8000,
              "threads": 2,
              "seed": 4294967296,
              "output": "covers/focus.png",
              "preset": "energy",
              "palette": "mono",
              "symmetryLevel": 3,
              "gamma": 1.8,
              "functions": [{"name": "swirl", "weight": 1.25}],
              "affineParams": [{"a": 0.45, "b": 0.1, "c": -0.2, "d": -0.1, "e": 0.45, "f": 0.3}]
            }
            """);

        var request = ConfigResolver.resolve(RenderOptions.empty(), JsonConfigLoader.load(path));
        var config = request.renderConfig();

        assertThat(config.width()).isEqualTo(640);
        assertThat(config.height()).isEqualTo(360);
        assertThat(config.iterationCount()).isEqualTo(8000);
        assertThat(config.palette()).isEqualTo(Palette.MONO);
        assertThat(config.symmetryLevel()).isEqualTo(3);
        assertThat(config.gamma()).isEqualTo(1.8);
        assertThat(config.variations()).containsExactly(new WeightedVariation(Variation.SWIRL, 1.25));
        assertThat(config.affineTransformations())
                .containsExactly(new AffineTransformation(0.45, 0.1, -0.2, -0.1, 0.45, 0.3));
        assertThat(request.threads()).isEqualTo(2);
        assertThat(request.seed()).isEqualTo(4_294_967_296L);
        assertThat(request.output()).isEqualTo(Path.of("covers", "focus.png"));
    }

    @Test
    @DisplayName("Невалидный JSON отклоняется")
    void invalidJsonIsRejected(@TempDir Path tempDir) throws IOException {
        var path = Files.writeString(tempDir.resolve("invalid.json"), "{\"width\": 640");

        assertThatThrownBy(() -> JsonConfigLoader.load(path))
                .isInstanceOf(IOException.class)
                .hasMessageContaining(path.toString());
    }

    @Test
    @DisplayName("Пропущенные в конфиге поля заполняются значениями по умолчанию")
    void defaultsFillTheGaps(@TempDir Path tempDir) throws IOException {
        var path = Files.writeString(tempDir.resolve("partial.json"), "{\"width\": 64}");

        var request = ConfigResolver.resolve(RenderOptions.empty(), JsonConfigLoader.load(path));
        var config = request.renderConfig();

        assertThat(config.width()).isEqualTo(64);
        assertThat(config.height()).isEqualTo(1080);
        assertThat(config.iterationCount()).isEqualTo(2500);
        assertThat(config.palette()).isEqualTo(Palette.WARM);
        assertThat(config.variations()).isNotEmpty();
        assertThat(config.affineTransformations()).isNotEmpty();
        assertThat(request.threads()).isEqualTo(1);
        assertThat(request.seed()).isEqualTo(5L);
        assertThat(request.output()).isEqualTo(Path.of("result.png"));
    }

    @Test
    @DisplayName("CLI важнее конфига: JSON threads=2 плюс --threads 4 дают 4")
    void cliOverridesJson(@TempDir Path tempDir) throws IOException {
        var config = Files.writeString(tempDir.resolve("threads.json"), "{\"threads\":2}");
        var command = new RenderCommand();
        new CommandLine(command).parseArgs("--config", config.toString(), "--threads", "4");

        assertThat(command.resolveRequest().threads()).isEqualTo(4);
    }

    private static void assertUsageError(String message, String... args) {
        var errors = new StringWriter();
        var command = new CommandLine(new RenderCommand());
        command.setErr(new PrintWriter(errors));

        int exitCode = command.execute(args);

        assertThat(exitCode).isEqualTo(2);
        assertThat(errors.toString()).contains(message);
    }
}
