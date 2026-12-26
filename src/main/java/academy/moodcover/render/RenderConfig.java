package academy.moodcover.render;

import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.WeightedVariation;
import java.util.List;
import java.util.Objects;

/** Параметры генерации изображения. */
public record RenderConfig(
        int width,
        int height,
        int iterationCount,
        int symmetryLevel,
        double gamma,
        List<AffineTransformation> affineTransformations,
        List<WeightedVariation> variations,
        Palette palette) {

    public RenderConfig {
        requirePositive("width", width);
        requirePositive("height", height);
        requirePositive("iterations", iterationCount);
        requirePositive("symmetryLevel", symmetryLevel);
        if (!Double.isFinite(gamma) || gamma <= 0.0) {
            throw new IllegalArgumentException("gamma должна быть конечным числом больше нуля");
        }
        if ((long) iterationCount * symmetryLevel > Long.MAX_VALUE / Palette.MAX_CHANNEL) {
            throw new IllegalArgumentException("Число итераций и уровень симметрии превышают предел накопления RGB");
        }
        if ((long) width * height >= Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Слишком много пикселей для одного буфера: " + width + "x" + height);
        }

        affineTransformations = List.copyOf(affineTransformations);
        variations = List.copyOf(variations);
        if (affineTransformations.isEmpty()) {
            throw new IllegalArgumentException("Нужно хотя бы одно аффинное преобразование");
        }
        if (variations.isEmpty()) {
            throw new IllegalArgumentException("Нужна хотя бы одна вариация");
        }
        Objects.requireNonNull(palette, "palette");
    }

    private static void requirePositive(String name, int value) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " должен быть больше нуля");
        }
    }
}
