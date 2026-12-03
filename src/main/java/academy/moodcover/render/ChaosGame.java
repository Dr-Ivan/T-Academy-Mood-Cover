package academy.moodcover.render;

import academy.moodcover.geometry.Point;
import java.util.function.ObjDoubleConsumer;
import java.util.random.RandomGenerator;

/** Генерирует точки Chaos Game и позиции их цветов в палитре. */
final class ChaosGame {

    private static final int WARMUP_STEPS = 20;
    private static final double PALETTE_MIDPOINT = 0.5;

    private final RenderConfig config;
    private final FlameTransform transform;

    ChaosGame(RenderConfig config) {
        this.config = config;
        transform = new FlameTransform(config.variations());
    }

    void generate(RandomGenerator random, ObjDoubleConsumer<Point> onSample) {
        var affines = config.affineTransformations();
        int affineCount = affines.size();
        Point point = randomPoint(random);
        double palettePosition = PALETTE_MIDPOINT;
        int warmupRemaining = WARMUP_STEPS;

        for (int step = -WARMUP_STEPS; step < config.iterationCount(); step++) {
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

    private static Point randomPoint(RandomGenerator random) {
        return new Point(random.nextDouble(-1.0, 1.0), random.nextDouble(-1.0, 1.0));
    }
}
