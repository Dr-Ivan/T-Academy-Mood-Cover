package academy.moodcover.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.Point;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import java.util.List;
import java.util.SplittableRandom;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Попадания в пиксели")
class PixelAccumulatorTest {

    @Test
    @DisplayName("Прямоугольный кадр сохраняет масштаб и суммирует цвета внутри границ")
    void projectsAndAccumulatesHits() {
        var pixels = new PixelAccumulator(config(6, 4, 6, 1), Palette.WARM);

        pixels.add(new Point(1.25, 0.75), 0.0);
        pixels.add(new Point(1.25, 0.75), 1.0);
        pixels.add(new Point(1.25, -0.75), 0.0);
        pixels.add(new Point(-1.625, 0.75), 0.0);
        pixels.add(new Point(1.5, 0.75), 0.0);
        pixels.add(new Point(0.0, -1.0), 0.0);

        assertThat(occupiedPixels(pixels, 24)).containsExactly(5, 23);
        assertThat(pixels.hitsAt(5)).isEqualTo(2L);
        assertThat(pixels.hitsAt(23)).isEqualTo(1L);
        assertThat(pixels.redSumAt(5)).isEqualTo(483L);
        assertThat(pixels.greenSumAt(5)).isEqualTo(281L);
        assertThat(pixels.blueSumAt(5)).isEqualTo(216L);
    }

    @Test
    @DisplayName("Симметрия уровня 4 даёт четыре попадания одного цвета")
    void plotsRotatedCopiesWithSameColor() {
        var config = config(5, 5, 1, 4);
        var pixels = new PixelAccumulator(config, Palette.WARM);

        new ChaosGame(config).generate(new SplittableRandom(42L), pixels::add);

        int[] occupied = occupiedPixels(pixels, 25);
        assertThat(occupied).containsExactly(7, 11, 13, 17);
        for (int index : occupied) {
            assertThat(pixels.hitsAt(index)).isEqualTo(1L);
            assertThat(pixels.redSumAt(index)).isEqualTo(242L);
            assertThat(pixels.greenSumAt(index)).isEqualTo(141L);
            assertThat(pixels.blueSumAt(index)).isEqualTo(108L);
        }
    }

    @Test
    @DisplayName("Конфигурация проверяет уровень симметрии и предел накопления")
    void rejectsInvalidSymmetryAndOverflow() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> config(1, 1, 1, 0))
                .withMessageContaining("symmetryLevel");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> config(1, 1, Integer.MAX_VALUE, Integer.MAX_VALUE))
                .withMessageContaining("RGB");
    }

    @Test
    @DisplayName("Слияние буферов складывает попадания и суммы RGB по пикселям")
    void mergesHitsAndColorSums() {
        var config = config(3, 3, 4, 1);
        var target = new PixelAccumulator(config, Palette.WARM);
        var source = new PixelAccumulator(config, Palette.WARM);
        var center = new Point(0.0, 0.0);

        target.add(center, 0.0);
        source.add(center, 1.0);
        source.add(center, 1.0);
        source.add(new Point(-0.5, 0.5), 1.0);

        target.mergeFrom(source);

        assertThat(occupiedPixels(target, 9)).containsExactly(0, 4);
        assertThat(target.hitsAt(4)).isEqualTo(3L);
        assertThat(target.redSumAt(4)).isEqualTo(738L);
        assertThat(target.greenSumAt(4)).isEqualTo(491L);
        assertThat(target.blueSumAt(4)).isEqualTo(341L);

        assertThat(target.hitsAt(0)).isEqualTo(1L);
        assertThat(target.redSumAt(0)).isEqualTo(255L);
        assertThat(target.greenSumAt(0)).isEqualTo(210L);
        assertThat(target.blueSumAt(0)).isEqualTo(125L);
        assertThat(source.hitsAt(4)).isEqualTo(2L);
    }

    private static int[] occupiedPixels(PixelAccumulator pixels, int pixelCount) {
        return IntStream.range(0, pixelCount)
                .filter(index -> pixels.hitsAt(index) > 0)
                .toArray();
    }

    private static RenderConfig config(int width, int height, int iterations, int symmetryLevel) {
        return new RenderConfig(
                width,
                height,
                iterations,
                symmetryLevel,
                1,
                List.of(new AffineTransformation(0.0, 0.0, 0.5, 0.0, 0.0, 0.0)),
                List.of(new WeightedVariation(Variation.HORSESHOE, 1.0)),
                Palette.WARM);
    }
}
