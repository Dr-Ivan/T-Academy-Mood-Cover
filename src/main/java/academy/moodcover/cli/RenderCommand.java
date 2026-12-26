package academy.moodcover.cli;

import academy.moodcover.config.RenderRequest;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.ExitCode;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

/** Запускает рендер одного изображения. */
@Command(
        name = "mood-cover",
        mixinStandardHelpOptions = true,
        version = RenderCommand.VERSION,
        subcommands = {BatchCommand.class, BenchmarkCommand.class},
        description = "Генерирует fractal flame и сохраняет его в PNG.")
public final class RenderCommand implements Callable<Integer> {

    static final String VERSION = "MoodCover MR3";

    @Mixin
    private final RenderArguments arguments = new RenderArguments();

    @Spec
    private @Nullable CommandSpec spec;

    static void requireSubcommandOptions(CommandLine commandLine, String message) {
        var parent = commandLine.getParent();
        var parseResult = parent == null ? null : parent.getParseResult();
        if (parseResult != null && !parseResult.matchedOptions().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    public RenderRequest resolveRequest() throws IOException {
        return arguments.resolve();
    }

    @Override
    public Integer call() {
        var commandLine = Objects.requireNonNull(spec).commandLine();
        RenderRequest request;
        try {
            request = resolveRequest();
            PngRender.validate(request);
        } catch (IOException | IllegalArgumentException e) {
            commandLine.getErr().println("Error: " + e.getMessage());
            return ExitCode.USAGE;
        }

        int exitCode = PngRender.renderAndWrite(request, commandLine.getErr());
        if (exitCode == ExitCode.OK) {
            commandLine.getOut().println("PNG сохранён в " + request.output());
        }
        return exitCode;
    }
}
