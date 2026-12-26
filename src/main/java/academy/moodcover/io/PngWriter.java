package academy.moodcover.io;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Сохраняет готовое изображение в PNG. */
public final class PngWriter {

    private PngWriter() {}

    public static void validateOutputPath(Path output) {
        Path fileName = output.getFileName();
        if (fileName == null || !fileName.toString().endsWith(".png")) {
            throw new IllegalArgumentException("Имя файла должно заканчиваться на .png");
        }
    }

    /** Отклоняет каталог в качестве выходного файла. */
    public static void rejectDirectoryTarget(Path output) throws IOException {
        Path target = output.toAbsolutePath();
        if (Files.isDirectory(target)) {
            throw new IOException("Путь к PNG указывает на каталог " + target);
        }
    }

    public static void write(BufferedImage image, Path output) throws IOException {
        Path target = output.toAbsolutePath();
        validateOutputPath(target);
        rejectDirectoryTarget(target);

        AtomicFileWriter.write(target, temporary -> {
            try (var stream = Files.newOutputStream(temporary)) {
                if (!ImageIO.write(image, "png", stream)) {
                    throw new IOException("В этой JVM отсутствует кодировщик PNG");
                }
            }
        });
    }
}
