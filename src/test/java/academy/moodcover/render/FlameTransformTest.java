package academy.moodcover.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.Point;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Составное преобразование fractal flame")
class FlameTransformTest {

    private static final double COORDINATE_TOLERANCE = 1e-12;

    @Test
    @DisplayName("Шаг применяет аффинное преобразование и взвешивает вариации")
    void appliesAffineBeforeBlending() {
        var affine = new AffineTransformation(1.0, 0.0, -2.0, 0.0, 1.0, 3.0);
        var transform = new FlameTransform(
                List.of(new WeightedVariation(Variation.HORSESHOE, 1.0), new WeightedVariation(Variation.POLAR, 3.0)));

        var result = transform.apply(affine, new Point(3.0, -4.0));

        assertThat(result.x()).isCloseTo(9.0 / 16.0, within(COORDINATE_TOLERANCE));
        assertThat(result.y()).isCloseTo((2.0 * Math.sqrt(2.0) - 3.0) / 4.0, within(COORDINATE_TOLERANCE));
    }

    @Test
    @DisplayName("Большие веса нормализуются без переполнения")
    void normalizesLargeWeights() {
        var identity = new AffineTransformation(1.0, 0.0, 0.0, 0.0, 1.0, 0.0);
        var transform = new FlameTransform(List.of(
                new WeightedVariation(Variation.SPHERICAL, Double.MAX_VALUE),
                new WeightedVariation(Variation.POLAR, Double.MAX_VALUE)));

        assertThat(transform.apply(identity, new Point(1.0, 0.0))).isEqualTo(new Point(0.75, 0.0));
    }
}
