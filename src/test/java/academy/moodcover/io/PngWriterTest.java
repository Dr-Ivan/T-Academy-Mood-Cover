package academy.moodcover.io;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIOException;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("Запись PNG")
class PngWriterTest {

    @Test
    @DisplayName("Некорректное расширение и путь к каталогу отклоняются")
    void rejectsInvalidTargets(@TempDir Path tempDir) throws IOException {
        var image = pixel(0xffe4475b);
        Path wrongExtension = tempDir.resolve("cover.jpg");
        Files.writeString(wrongExtension, "прежнее содержимое");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> PngWriter.write(image, wrongExtension))
                .withMessageContaining(".png");
        assertThat(Files.readString(wrongExtension)).isEqualTo("прежнее содержимое");

        Path directory = Files.createDirectory(tempDir.resolve("folder.png"));
        assertThatIOException()
                .isThrownBy(() -> PngWriter.write(image, directory))
                .withMessageContaining("каталог");
        assertThat(directory).isDirectory();
    }

    @Test
    @DisplayName("Повторная запись заменяет PNG и убирает временные файлы")
    void replacesPngAndLeavesOnlyResult(@TempDir Path tempDir) throws IOException {
        Path directory = tempDir.resolve("nested");
        Path output = directory.resolve("cover.png");

        PngWriter.write(pixel(0xffe4475b), output);
        PngWriter.write(pixel(0xffffd27d), output);

        var decoded = ImageIO.read(output.toFile());
        assertThat(decoded).isNotNull();
        assertThat(decoded.getRGB(0, 0)).isEqualTo(0xffffd27d);
        try (var files = Files.list(directory)) {
            assertThat(files.toList()).containsExactly(output);
        }
    }

    private static BufferedImage pixel(int argb) {
        var image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, argb);
        return image;
    }
}
