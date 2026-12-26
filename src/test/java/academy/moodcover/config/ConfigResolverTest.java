package academy.moodcover.config;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.config.RenderOptions.AffineSpec;
import academy.moodcover.config.RenderOptions.FunctionSpec;
import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import academy.moodcover.render.Palette;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Слияние настроек рендера")
class ConfigResolverTest {

    @Test
    @DisplayName("Пустые источники дают параметры chill")
    void usesChillDefaults() {
        var empty = RenderOptions.empty();
        var request = ConfigResolver.resolve(empty, empty);
        var config = request.renderConfig();

        assertThat(config.width()).isEqualTo(1920);
        assertThat(config.height()).isEqualTo(1080);
        assertThat(config.iterationCount()).isEqualTo(2500);
        assertThat(config.palette()).isEqualTo(Palette.WARM);
        assertThat(config.gamma()).isEqualTo(2.2);
        assertThat(config.symmetryLevel()).isEqualTo(4);
        assertThat(request.seed()).isEqualTo(5L);
        assertThat(request.threads()).isEqualTo(1);
        assertThat(request.output()).isEqualTo(Path.of("result.png"));
    }

    @Test
    @DisplayName("CLI выбирает пресет и переопределяет отдельные поля JSON")
    void resolvesEachFieldByPriority() {
        var cli = new RenderOptions(
                640,
                null,
                null,
                null,
                4,
                null,
                "party",
                null,
                null,
                null,
                List.of(new FunctionSpec("polar", 0.75)),
                null);
        var json = new RenderOptions(
                800,
                null,
                null,
                37L,
                2,
                "cover.png",
                "energy",
                "cold",
                1.7,
                2,
                List.of(new FunctionSpec("sinusoidal", 1.0)),
                List.of(new AffineSpec(0.5, 0.0, 0.0, 0.0, 0.5, 0.0)));

        var request = ConfigResolver.resolve(cli, json);
        var config = request.renderConfig();

        assertThat(config.width()).isEqualTo(640);
        assertThat(config.height()).isEqualTo(1080);
        assertThat(config.iterationCount()).isEqualTo(16_000);
        assertThat(config.palette()).isEqualTo(Palette.COLD);
        assertThat(config.gamma()).isEqualTo(1.7);
        assertThat(config.symmetryLevel()).isEqualTo(2);
        assertThat(config.variations()).containsExactly(new WeightedVariation(Variation.POLAR, 0.75));
        assertThat(config.affineTransformations())
                .containsExactly(new AffineTransformation(0.5, 0.0, 0.0, 0.0, 0.5, 0.0));
        assertThat(request.seed()).isEqualTo(37L);
        assertThat(request.threads()).isEqualTo(4);
        assertThat(request.output()).isEqualTo(Path.of("cover.png"));
    }
}
