package academy.moodcover.io;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/** Заменяет целевой файл после успешной записи временного файла в том же каталоге. */
final class AtomicFileWriter {

    private AtomicFileWriter() {}

    static void write(Path output, Content content) throws IOException {
        var target = output.toAbsolutePath();
        var directory = Files.createDirectories(Objects.requireNonNull(target.getParent()));
        var temporary = Files.createTempFile(directory, ".moodcover-", ".tmp");
        try {
            content.write(temporary);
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

    @FunctionalInterface
    interface Content {
        void write(Path temporary) throws IOException;
    }
}
