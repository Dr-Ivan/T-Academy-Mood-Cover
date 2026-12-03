package academy.moodcover.io;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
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

        Path directory = Files.createDirectories(Objects.requireNonNull(target.getParent()));
        Path temporary = Files.createTempFile(directory, ".moodcover-", ".tmp");
        try {
            try (var stream = Files.newOutputStream(temporary)) {
                if (!ImageIO.write(image, "png", stream)) {
                    throw new IOException("В этой JVM отсутствует кодировщик PNG");
                }
            }
            replace(temporary, target);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static void replace(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException | FileAlreadyExistsException e) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
