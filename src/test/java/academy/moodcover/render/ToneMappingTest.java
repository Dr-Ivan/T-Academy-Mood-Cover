package academy.moodcover.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.Point;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import java.awt.Color;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Плотность и гамма-коррекция")
class ToneMappingTest {

    @Test
    @DisplayName("Яркость зависит от плотности и гаммы, а цвет определяется средним RGB")
    void mapsDensityAndAverageColor() {
        var baseline = config(1.0);
        var pixels = new PixelAccumulator(baseline, Palette.WARM);
        pixels.add(new Point(-2.0, 0.0), 0.15);

        var brightPoint = new Point(0.0, 0.0);
        for (int group = 0; group < 5; group++) {
            pixels.add(brightPoint, 0.0);
            pixels.add(brightPoint, 1.0);
            pixels.add(brightPoint, 1.0);
        }

        var linear = FlameRenderer.toImage(baseline, pixels);
        var corrected = FlameRenderer.toImage(config(2.0), pixels);
        var lowGamma = FlameRenderer.toImage(config(Double.MIN_VALUE), pixels);

        assertThat(linear.getRGB(0, 0)).isEqualTo(new Color(58, 23, 24).getRGB());
        assertThat(corrected.getRGB(0, 0)).isEqualTo(new Color(116, 46, 48).getRGB());
        assertThat(lowGamma.getRGB(0, 0)).isEqualTo(Color.BLACK.getRGB());

        int peakColor = new Color(246, 164, 114).getRGB();
        assertThat(linear.getRGB(1, 0)).isEqualTo(peakColor);
        assertThat(corrected.getRGB(1, 0)).isEqualTo(peakColor);
        assertThat(lowGamma.getRGB(1, 0)).isEqualTo(peakColor);
        assertThat(corrected.getRGB(2, 0)).isEqualTo(Color.BLACK.getRGB());
    }

    @Test
    @DisplayName("Кадр без попаданий целиком чёрный")
    void rendersBlackImageWhenNoPointsHit() {
        var config = config(2.0);
        var image = FlameRenderer.toImage(config, new PixelAccumulator(config, Palette.WARM));

        assertThat(image.getRGB(0, 0, 3, 1, null, 0, 3)).containsOnly(Color.BLACK.getRGB());
    }

    @Test
    @DisplayName("Гамма должна быть конечной и положительной")
    void rejectsInvalidGamma() {
        for (double gamma : new double[] {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThatIllegalArgumentException().isThrownBy(() -> config(gamma)).withMessageContaining("gamma");
        }
    }

    private static RenderConfig config(double gamma) {
        return new RenderConfig(
                3,
                1,
                16,
                1,
                gamma,
                List.of(new AffineTransformation(1.0, 0.0, 0.0, 0.0, 1.0, 0.0)),
                List.of(new WeightedVariation(Variation.HORSESHOE, 1.0)),
                Palette.WARM);
    }
}
