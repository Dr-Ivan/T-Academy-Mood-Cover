package academy.moodcover.cli;

import academy.moodcover.benchmark.RenderBenchmark;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.JsonConfigLoader;
import academy.moodcover.config.RenderOptions;
import academy.moodcover.config.RenderRequest;
import academy.moodcover.io.BenchmarkReport;
import academy.moodcover.io.PngWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.ExitCode;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

/** Сравнивает рендер на нескольких числах потоков и сохраняет отчёт. */
@Command(
        name = "benchmark",
        mixinStandardHelpOptions = true,
        version = RenderCommand.VERSION,
        description = "Измеряет время рендера. Записывает отчёт и PNG однопоточного запуска.")
final class BenchmarkCommand implements Callable<Integer> {

    @Option(
            names = "--config",
            paramLabel = "FILE",
            description = "JSON-конфиг рендера. По умолчанию используется chill.")
    private @Nullable Path config;

    @Option(
            names = "--threads",
            paramLabel = "N[,N...]",
            description = "Число потоков через запятую. По умолчанию 1,2,4,8.")
    private String threads = "1,2,4,8";

    @Option(
            names = "--output",
            paramLabel = "FILE",
            description = "Путь к Markdown или HTML. По умолчанию benchmark.md.")
    private Path output = Path.of("benchmark.md");

    @Spec
    private @Nullable CommandSpec spec;

    @Override
    public Integer call() {
        var commandLine = Objects.requireNonNull(spec).commandLine();
        BenchmarkReport format;
        List<Integer> counts;
        RenderRequest request;
        try {
            RenderCommand.requireSubcommandOptions(commandLine, "Параметры замера указываются после benchmark");
            format = BenchmarkReport.forOutput(output);
            counts = parseThreads();
            var png = format.pngPath(output);
            var input = config;
            var json = input == null ? RenderOptions.empty() : JsonConfigLoader.load(input);
            if (input != null && (sameFile(input, output) || sameFile(input, png))) {
                throw new IllegalArgumentException("Пути к отчёту и PNG должны отличаться от пути к JSON-конфигу");
            }
            var baseline =
                    new RenderOptions(null, null, null, null, 1, png.toString(), null, null, null, null, null, null);
            request = ConfigResolver.resolve(baseline, json);
        } catch (IOException | IllegalArgumentException e) {
            commandLine.getErr().println("Error: " + e.getMessage());
            return ExitCode.USAGE;
        }

        try {
            if (Files.isDirectory(output)) {
                throw new IOException("Путь к отчёту указывает на каталог " + output);
            }
            PngWriter.rejectDirectoryTarget(request.output());
            var result = RenderBenchmark.measure(request.renderConfig(), request.seed(), counts);
            PngWriter.write(result.baselineImage(), request.output());
            format.write(output, request, result.measurements());
        } catch (IOException | IllegalStateException e) {
            commandLine.getErr().println("Error: benchmark не завершён. " + e.getMessage());
            return ExitCode.SOFTWARE;
        }

        commandLine.getOut().println("Отчёт сохранён в " + output);
        commandLine.getOut().println("PNG сохранён в " + request.output());
        return ExitCode.OK;
    }

    private List<Integer> parseThreads() {
        var counts = new ArrayList<Integer>();
        for (String item : threads.split(",", -1)) {
            int count;
            try {
                count = Integer.parseInt(item.strip());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Некорректное значение --threads '" + item + "'", e);
            }
            if (count <= 0) {
                throw new IllegalArgumentException("--threads принимает только положительные числа");
            }
            counts.add(count);
        }
        return counts;
    }

    private static boolean sameFile(Path input, Path target) throws IOException {
        return Files.exists(target) && Files.isSameFile(input, target);
    }
}
