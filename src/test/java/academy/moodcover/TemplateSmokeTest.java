package academy.moodcover;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.support.CliRunner;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Проверка окружения. Если эти тесты упали — дело в настройке, а не в задании, см. README. */
@DisplayName("Проверка окружения")
class TemplateSmokeTest {

    private static final Path EXAMPLE_CONFIG = Path.of("config", "chill.example.json");

    @Test
    @DisplayName("Приложение запускается и завершается с кодом 0")
    void applicationStartsAndExitsCleanly() {
        var result = CliRunner.run();

        assertThat(result.exitCode())
                .as("Программа завершилась с ненулевым кодом.%n%s", result)
                .isZero();
        assertThat(result.stdout()).as("Программа ничего не напечатала").isNotBlank();
    }

    @Test
    @DisplayName("Пример конфига — валидный JSON")
    void exampleConfigIsValidJson() {
        assertThat(EXAMPLE_CONFIG).exists();
        try {
            var tree = new ObjectMapper().readTree(Files.readString(EXAMPLE_CONFIG));
            assertThat(tree.has("functions")).isTrue();
            assertThat(tree.get("affineParams")).isNotEmpty();
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать " + EXAMPLE_CONFIG, e);
        }
    }

    @Test
    @DisplayName("ImageIO умеет записывать PNG в этой JVM")
    void imageIoCanWritePng(@TempDir Path tempDir) {
        var image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
        var file = tempDir.resolve("probe.png").toFile();

        try {
            assertThat(ImageIO.write(image, "png", file))
                    .as("В этой JVM нет writer'а для PNG")
                    .isTrue();
            assertThat(file).isNotEmpty();
            assertThat(ImageIO.read(file).getWidth()).isEqualTo(4);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось записать PNG", e);
        }
    }
}
