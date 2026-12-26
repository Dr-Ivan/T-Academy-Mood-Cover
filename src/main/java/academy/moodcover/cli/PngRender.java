package academy.moodcover.cli;

import academy.moodcover.config.RenderRequest;
import academy.moodcover.io.PngWriter;
import academy.moodcover.render.FlameRenderer;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.SplittableRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine.ExitCode;

/** Проверяет и выполняет рендер одного PNG для команд CLI. */
final class PngRender {

    private static final Logger LOG = LoggerFactory.getLogger(PngRender.class);

    private PngRender() {}

    static void validate(RenderRequest request) {
        PngWriter.validateOutputPath(request.output());
    }

    static int renderAndWrite(RenderRequest request, PrintWriter errors) {
        var output = request.output();
        try {
            PngWriter.rejectDirectoryTarget(output);
            var config = request.renderConfig();
            LOG.info(
                    "Рендер {}x{}, {} итераций, seed={}, threads={}",
                    config.width(),
                    config.height(),
                    config.iterationCount(),
                    request.seed(),
                    request.threads());
            var renderer = new FlameRenderer();
            var image = request.threads() == 1
                    ? renderer.render(
                            config, new SplittableRandom(request.seed()), percent -> LOG.info("Генерация {}%", percent))
                    : renderer.render(config, request.seed(), request.threads());
            LOG.info("Запись PNG в {}", output);
            PngWriter.write(image, output);
            return ExitCode.OK;
        } catch (IllegalStateException e) {
            errors.println("Error: " + e.getMessage());
        } catch (IOException e) {
            errors.println("Error: не удалось записать PNG в " + output + ". " + e.getMessage());
        }
        return ExitCode.SOFTWARE;
    }
}
