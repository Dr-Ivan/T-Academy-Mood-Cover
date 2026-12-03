package academy.moodcover.cli;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("Запуск рендера из CLI")
class RenderCommandTest {

    @Test
    @DisplayName("Программа создаёт PNG по JSON-конфигу и аргументам CLI")
    void rendersFromJsonAndCli(@TempDir Path tempDir) throws IOException {
        var config = Files.writeString(tempDir.resolve("cover.json"), """
                {"preset":"energy","width":48,"height":36,"threads":2}
                """);
        var output = tempDir.resolve("covers").resolve("готово.png");
        var result = CliRunner.run(
                tempDir,
                null,
                "--config",
                config.toString(),
                "--width",
                "64",
                "--threads",
                "1",
                "--palette",
                "mono",
                "--seed",
                "-9",
                "--functions",
                "horseshoe:1.0,sinusoidal:0.5",
                "--affine-params",
                "-0.4,0.3,0.2,0.3,0.4,-0.1;0.3,-0.5,-0.2,0.5,0.3,0.1",
                "--gamma",
                "1.5",
                "--symmetry-level",
                "3",
                "--output",
                output.toString());

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(result.stdout()).contains("PNG сохранён", output.toString());
        assertThat(result.stderr()).contains("64x36", "seed=-9");

        var image = ImageIO.read(output.toFile());
        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(64);
        assertThat(image.getHeight()).isEqualTo(36);
        int[] pixels = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
        assertThat(Arrays.stream(pixels).anyMatch(rgb -> (rgb & 0xffffff) != 0)).isTrue();
        assertThat(Arrays.stream(pixels).allMatch(RenderCommandTest::isGray)).isTrue();
    }

    @Test
    @DisplayName("Путь к каталогу отклоняется до начала рендера")
    void rejectsDirectoryBeforeRendering(@TempDir Path tempDir) throws IOException {
        var output = Files.createDirectory(tempDir.resolve("folder.png"));
        var result = CliRunner.run(
                tempDir, null, "--width", "32", "--height", "24", "--iterations", "64", "--output", "folder.png");

        assertThat(result.exitCode()).as("%s", result).isEqualTo(1);
        assertThat(result.stdout()).isBlank();
        assertThat(result.stderr())
                .contains("Путь к PNG указывает на каталог", "folder.png")
                .doesNotContain("Рендер ", "Запись PNG в ");
        assertThat(output).isDirectory();
    }

    private static boolean isGray(int rgb) {
        int red = (rgb >>> 16) & 0xff;
        int green = (rgb >>> 8) & 0xff;
        int blue = rgb & 0xff;
        return red == green && green == blue;
    }
}
