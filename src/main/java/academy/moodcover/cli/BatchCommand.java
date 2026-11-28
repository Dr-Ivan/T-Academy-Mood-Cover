package academy.moodcover.cli;

import academy.moodcover.config.RenderRequest;
import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.ExitCode;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

/** Генерирует серию PNG с последовательными значениями seed. */
@Command(
        name = "batch",
        mixinStandardHelpOptions = true,
        version = RenderCommand.VERSION,
        description = {
            "Генерирует серию PNG с последовательными значениями seed.",
            "Из --output cover.png получаются cover-001.png, cover-002.png и далее."
        })
final class BatchCommand implements Callable<Integer> {

    @Mixin
    private final RenderArguments arguments = new RenderArguments();

    @Option(names = "--count", required = true, paramLabel = "N", description = "Число изображений в серии.")
    private int count;

    @Spec
    private @Nullable CommandSpec spec;

    @Override
    public Integer call() {
        var commandLine = Objects.requireNonNull(spec).commandLine();
        RenderRequest request;
        try {
            var parent = commandLine.getParent();
            var parentParseResult = parent == null ? null : parent.getParseResult();
            if (parentParseResult != null && !parentParseResult.matchedOptions().isEmpty()) {
                throw new IllegalArgumentException("Параметры серии указываются после batch");
            }

            if (count <= 0) {
                throw new IllegalArgumentException("--count должен быть больше нуля");
            }
            request = arguments.resolve();
            PngRender.validate(request);
            if (request.seed() > Long.MAX_VALUE - (count - 1L)) {
                throw new IllegalArgumentException("Последний seed превышает допустимый диапазон long");
            }
        } catch (IOException | IllegalArgumentException e) {
            commandLine.getErr().println("Error: " + e.getMessage());
            return ExitCode.USAGE;
        }

        String fileName = Objects.requireNonNull(request.output().getFileName()).toString();
        String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
        for (int index = 0; index < count; index++) {
            long seed = request.seed() + index;
            String numberedName = String.format(Locale.ROOT, "%s-%03d.png", baseName, index + 1);
            var output = request.output().resolveSibling(numberedName);
            var imageRequest = new RenderRequest(request.renderConfig(), seed, request.threads(), output);

            int exitCode = PngRender.renderAndWrite(imageRequest, commandLine.getErr());
            if (exitCode != ExitCode.OK) {
                return exitCode;
            }
            commandLine.getOut().println("PNG сохранён в " + output + " (seed=" + seed + ")");
        }
        return ExitCode.OK;
    }
}
