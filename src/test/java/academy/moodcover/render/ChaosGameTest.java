package academy.moodcover.render;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.Point;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Траектория Chaos Game")
class ChaosGameTest {

    private static final AffineTransformation TOWARD_ONE = new AffineTransformation(0.5, 0.0, 0.5, 0.0, 0.0, 0.0);

    @Test
    @DisplayName("После прогрева генератор продолжает траекторию и смешивает цвет каждым шагом")
    void continuesOrbitAndBlendsColorAfterWarmup() {
        var game = game(2, TOWARD_ONE, TOWARD_ONE);

        assertThat(samples(game, new ScriptedRandom()))
                .containsExactly(
                        new Sample(new Point(1.0 - Math.scalb(1.0, -21), 0.0), 0.5 + Math.scalb(1.0, -22)),
                        new Sample(new Point(1.0 - Math.scalb(1.0, -22), 0.0), 0.25 + Math.scalb(1.0, -23)));
    }

    @Test
    @DisplayName("Генераторы с одинаковым seed повторяют последовательность точек и цветов")
    void reproducesPointsAndColorsForSameSeed() {
        var game = game(
                12,
                new AffineTransformation(0.25, 0.0, 0.25, 0.0, 0.0, 0.0),
                new AffineTransformation(0.25, 0.0, 0.75, 0.0, 0.0, 0.0));

        var first = samples(game, new SplittableRandom(42L));

        assertThat(first).hasSize(12).containsExactlyElementsOf(samples(game, new SplittableRandom(42L)));
        assertThat(samples(game, new SplittableRandom(43L))).isNotEqualTo(first);
    }

    @Test
    @DisplayName("После неконечной точки траектория возобновляется из новой точки и цвета")
    void restartsPointAndColorAfterNonFiniteStep() {
        var overflow = new AffineTransformation(Double.MAX_VALUE, 0.0, Double.MAX_VALUE, 0.0, 0.0, 0.0);
        var game = game(22, TOWARD_ONE, overflow);

        assertThat(samples(game, new ScriptedRandom()))
                .containsExactly(new Sample(new Point(1.0 - Math.scalb(1.0, -21), 0.0), Math.scalb(1.0, -22)));
    }

    private static ChaosGame game(int iterations, AffineTransformation... affines) {
        return new ChaosGame(new RenderConfig(
                1,
                1,
                iterations,
                1,
                1,
                List.of(affines),
                List.of(new WeightedVariation(Variation.HORSESHOE, 1.0)),
                Palette.WARM));
    }

    private static List<Sample> samples(ChaosGame game, RandomGenerator random) {
        var samples = new ArrayList<Sample>();
        game.generate(random, (point, palettePosition) -> samples.add(new Sample(point, palettePosition)));
        return samples;
    }

    private record Sample(Point point, double palettePosition) {}

    private static final class ScriptedRandom implements RandomGenerator {

        private int selections;

        @Override
        public long nextLong() {
            throw new AssertionError("Неожиданный вызов nextLong");
        }

        @Override
        public double nextDouble(double origin, double bound) {
            return 0.0;
        }

        @Override
        public int nextInt(int bound) {
            assertThat(bound).isEqualTo(2);
            return selections++ == 20 ? 1 : 0;
        }
    }
}
