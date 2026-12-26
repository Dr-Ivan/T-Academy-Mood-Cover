package academy.moodcover.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.Point;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import academy.moodcover.io.PngWriter;
import academy.moodcover.render.FlameRenderer;
import academy.moodcover.render.Palette;
import academy.moodcover.render.RenderConfig;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: однопоточный рендерер. */
@DisplayName("MR1. Рендерер")
class RendererTest {

    private static final double COORDINATE_TOLERANCE = 1e-12;

    @Test
    @DisplayName("Аффинное преобразование считается по формуле на известных числах")
    void affineTransformMatchesFormula() {
        var transform = new AffineTransformation(2.0, -3.0, 7.0, 5.0, -4.0, -11.0);
        var input = new Point(3.0, -2.0);

        assertThat(transform.apply(input)).isEqualTo(new Point(19.0, 12.0));
    }

    @Test
    @DisplayName("Каждая нелинейная трансформация даёт посчитанный вручную результат")
    void everyVariationMatchesExpectedPoint() {
        assertVariation(Variation.SINUSOIDAL, new Point(Math.PI / 2.0, -Math.PI / 6.0), 1.0, -0.5);
        assertVariation(Variation.SPHERICAL, new Point(3.0, 4.0), 3.0 / 25.0, 4.0 / 25.0);

        double swirlScale = Math.sqrt(Math.PI / 30.0);
        double sqrtThree = Math.sqrt(3.0);
        assertVariation(
                Variation.SWIRL,
                new Point(2.0 * swirlScale, -swirlScale),
                (2.0 + sqrtThree) * swirlScale / 2.0,
                (2.0 * sqrtThree - 1.0) * swirlScale / 2.0);

        assertVariation(Variation.HORSESHOE, new Point(3.0, -4.0), -7.0 / 5.0, -24.0 / 5.0);
        assertVariation(Variation.POLAR, new Point(1.0, -1.0), 0.75, Math.sqrt(2.0) - 1.0);
    }

    @Test
    @DisplayName("PNG создаётся, не пуст и совпадает по размеру с конфигом")
    void pngIsCreatedWithConfiguredSize(@TempDir Path tempDir) throws IOException {
        var config = renderConfig();
        var image = new FlameRenderer().render(config, new SplittableRandom(42L));
        Path output = tempDir.resolve("cover.png");

        PngWriter.write(image, output);

        byte[] pngSignature = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};
        assertThat(output).isRegularFile();
        assertThat(Files.readAllBytes(output)).startsWith(pngSignature);

        var decoded = ImageIO.read(output.toFile());
        assertThat(decoded).isNotNull();
        assertThat(decoded.getWidth()).isEqualTo(config.width());
        assertThat(decoded.getHeight()).isEqualTo(config.height());
        assertThat(pixels(decoded)).containsExactly(pixels(image));
    }

    @Test
    @DisplayName("Одинаковый конфиг, seed и число потоков дают одинаковый результат")
    void sameInputsProduceSameImage() {
        var renderer = new FlameRenderer();
        var config = renderConfig();

        int[] first = pixels(renderer.render(config, new SplittableRandom(42L)));
        int[] second = pixels(renderer.render(config, new SplittableRandom(42L)));

        assertThat(Arrays.stream(first).anyMatch(rgb -> rgb != Color.BLACK.getRGB()))
                .isTrue();
        assertThat(second).containsExactly(first);
    }

    @Test
    @DisplayName("Разный seed даёт разный результат")
    void differentSeedProducesDifferentImage() {
        var renderer = new FlameRenderer();
        var config = renderConfig();

        int[] first = pixels(renderer.render(config, new SplittableRandom(42L)));
        int[] second = pixels(renderer.render(config, new SplittableRandom(43L)));

        assertThat(Arrays.equals(first, second)).isFalse();
    }

    private static RenderConfig renderConfig() {
        return new RenderConfig(
                48,
                32,
                64,
                1,
                1.0,
                List.of(
                        new AffineTransformation(0.5, 0.0, -0.25, 0.0, 0.5, -0.25),
                        new AffineTransformation(0.5, 0.0, 0.25, 0.0, 0.5, -0.25),
                        new AffineTransformation(0.5, 0.0, 0.0, 0.0, 0.5, 0.25)),
                List.of(new WeightedVariation(Variation.SINUSOIDAL, 1.0)),
                Palette.WARM);
    }

    private static int[] pixels(BufferedImage image) {
        int width = image.getWidth();
        return image.getRGB(0, 0, width, image.getHeight(), null, 0, width);
    }

    private static void assertVariation(Variation variation, Point input, double expectedX, double expectedY) {
        var actual = variation.apply(input);
        assertThat(actual.x()).as("%s: x", variation).isCloseTo(expectedX, within(COORDINATE_TOLERANCE));
        assertThat(actual.y()).as("%s: y", variation).isCloseTo(expectedY, within(COORDINATE_TOLERANCE));
    }
}
