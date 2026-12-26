package academy.moodcover.render;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import java.awt.Color;
import java.util.List;
import java.util.SplittableRandom;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Палитры рендера")
class PaletteRenderTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "WARM, 242, 141, 108",
        "COLD, 94, 159, 215",
        "NEON, 180, 25, 214",
        "PASTEL, 220, 193, 229",
        "MONO, 164, 164, 164"
    })
    @DisplayName("Рендерер использует выбранную палитру для цвета пикселя")
    void rendersWithConfiguredPalette(Palette palette, int red, int green, int blue) {
        var config = new RenderConfig(
                3,
                3,
                1,
                1,
                1.0,
                List.of(new AffineTransformation(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)),
                List.of(new WeightedVariation(Variation.SINUSOIDAL, 1.0)),
                palette);

        var image = new FlameRenderer().render(config, new SplittableRandom(5L));

        assertThat(image.getRGB(1, 1)).isEqualTo(new Color(red, green, blue).getRGB());
    }
}
