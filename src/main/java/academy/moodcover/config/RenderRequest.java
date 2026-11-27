package academy.moodcover.config;

import academy.moodcover.render.RenderConfig;
import java.nio.file.Path;
import java.util.Objects;

/** Настройки запуска после применения приоритетов. */
public record RenderRequest(RenderConfig renderConfig, long seed, int threads, Path output) {

    public RenderRequest {
        Objects.requireNonNull(renderConfig, "renderConfig");
        Objects.requireNonNull(output, "output");
        if (threads <= 0) {
            throw new IllegalArgumentException("threads должен быть больше нуля");
        }
    }
}
