package academy.moodcover;

import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import academy.moodcover.io.PngWriter;
import academy.moodcover.render.FlameRenderer;
import academy.moodcover.render.RenderConfig;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.SplittableRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа в MoodCover. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final Path DEMO_OUTPUT = Path.of("build", "result.png");
    private static final long DEMO_SEED = 5L;
    private static final RenderConfig DEMO_CONFIG = new RenderConfig(
            1920,
            1080,
            160_000,
            4,
            2.2,
            List.of(
                    new AffineTransformation(0.5, 0.0, 0.0, 0.0, 0.5, 0.0),
                    new AffineTransformation(-0.4, 0.3, 0.2, 0.3, 0.4, -0.1),
                    new AffineTransformation(0.3, -0.5, -0.2, 0.5, 0.3, 0.1)),
            List.of(
                    new WeightedVariation(Variation.SWIRL, 1.0),
                    new WeightedVariation(Variation.HORSESHOE, 0.8),
                    new WeightedVariation(Variation.SPHERICAL, 0.6),
                    new WeightedVariation(Variation.SINUSOIDAL, 0.4)));

    private Main() {}

    public static void main(String[] args) {
        if (args.length != 0) {
            System.err.println("Демонстрационный запуск MR1 выполняется без аргументов.");
            System.exit(2);
            return;
        }

        try {
            var image = new FlameRenderer().render(DEMO_CONFIG, new SplittableRandom(DEMO_SEED));
            PngWriter.write(image, DEMO_OUTPUT);
            System.out.println("PNG сохранён в " + DEMO_OUTPUT);
        } catch (IOException e) {
            LOG.error("Не удалось записать PNG в {}. {}", DEMO_OUTPUT, e.getMessage());
            System.exit(1);
        }
    }
}
