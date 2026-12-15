package academy.moodcover.render;

import academy.moodcover.geometry.Point;
import java.util.concurrent.CancellationException;
import java.util.function.IntConsumer;
import java.util.function.ObjDoubleConsumer;
import java.util.random.RandomGenerator;
import org.jspecify.annotations.Nullable;

/** Генерирует точки Chaos Game и позиции их цветов в палитре. */
final class ChaosGame {

    private static final int WARMUP_STEPS = 20;
    private static final double PALETTE_MIDPOINT = 0.5;
    private static final int MIN_PROGRESS_ITERATIONS = 100_000;
    private static final int PROGRESS_INTERVAL_PERCENT = 25;
    private static final int FULL_PERCENT = 100;

    private final RenderConfig config;
    private final FlameTransform transform;

    ChaosGame(RenderConfig config) {
        this.config = config;
        transform = new FlameTransform(config.variations());
    }

    void generate(RandomGenerator random, ObjDoubleConsumer<Point> onSample) {
        generate(random, onSample, null);
    }

    void generate(RandomGenerator random, ObjDoubleConsumer<Point> onSample, @Nullable IntConsumer onProgress) {
        generate(config.iterationCount(), random, onSample, onProgress);
    }

    void generate(
            int iterations,
            RandomGenerator random,
            ObjDoubleConsumer<Point> onSample,
            @Nullable IntConsumer onProgress) {
        var affines = config.affineTransformations();
        int affineCount = affines.size();
        Point point = randomPoint(random);
        double palettePosition = PALETTE_MIDPOINT;
        int warmupRemaining = WARMUP_STEPS;

        int progressPercent = PROGRESS_INTERVAL_PERCENT;
        int nextProgressStep = onProgress != null && iterations >= MIN_PROGRESS_ITERATIONS
                ? progressStep(iterations, progressPercent)
                : iterations;

        for (int step = -WARMUP_STEPS; step < iterations; step++) {
            if (Thread.currentThread().isInterrupted()) {
                throw new CancellationException("Генерация прервана");
            }
            if (step == nextProgressStep && onProgress != null) {
                onProgress.accept(progressPercent);
                progressPercent += PROGRESS_INTERVAL_PERCENT;
                nextProgressStep = progressStep(iterations, progressPercent);
            }
            int selected = random.nextInt(affineCount);
            Point next = transform.apply(affines.get(selected), point);
            if (!Double.isFinite(next.x()) || !Double.isFinite(next.y())) {
                point = randomPoint(random);
                palettePosition = PALETTE_MIDPOINT;
                warmupRemaining = WARMUP_STEPS;
                continue;
            }

            point = next;
            double targetPosition = affineCount == 1 ? PALETTE_MIDPOINT : (double) selected / (affineCount - 1);
            palettePosition = (palettePosition + targetPosition) / 2.0;
            if (warmupRemaining > 0) {
                warmupRemaining--;
            } else {
                onSample.accept(point, palettePosition);
            }
        }
    }

    private static int progressStep(int iterations, int percent) {
        return (int) Math.ceilDiv((long) iterations * percent, FULL_PERCENT);
    }

    private static Point randomPoint(RandomGenerator random) {
        return new Point(random.nextDouble(-1.0, 1.0), random.nextDouble(-1.0, 1.0));
    }
}
