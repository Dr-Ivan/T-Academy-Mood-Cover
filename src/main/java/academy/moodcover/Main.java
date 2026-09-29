package academy.moodcover;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа в MoodCover. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private Main() {}

    public static void main(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        // TODO: разобрать параметры и запустить генерацию.
        System.out.println("MoodCover — шаблон проекта Т-Академии.");
        System.out.println("Ничего ещё не реализовано. Начни с README.");
    }
}
