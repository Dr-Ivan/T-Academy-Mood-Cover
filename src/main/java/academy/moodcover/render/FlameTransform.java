package academy.moodcover.render;

import academy.moodcover.geometry.AffineTransformation;
import academy.moodcover.geometry.Point;
import academy.moodcover.geometry.Variation;
import academy.moodcover.geometry.WeightedVariation;
import java.util.List;

/** Один переход fractal flame для выбранного аффинного преобразования. */
final class FlameTransform {

    private final Term[] terms;

    FlameTransform(List<WeightedVariation> variations) {
        var input = List.copyOf(variations);
        double maxWeight = input.stream()
                .mapToDouble(WeightedVariation::weight)
                .max()
                .orElseThrow(() -> new IllegalArgumentException("Нужна хотя бы одна вариация"));
        double scaledSum =
                input.stream().mapToDouble(item -> item.weight() / maxWeight).sum();

        terms = input.stream()
                .map(item -> new Term(item.variation(), (item.weight() / maxWeight) / scaledSum))
                .filter(term -> term.coefficient() > 0.0)
                .toArray(Term[]::new);
    }

    Point apply(AffineTransformation affine, Point point) {
        Point affinePoint = affine.apply(point);
        double x = 0.0;
        double y = 0.0;
        for (Term term : terms) {
            Point transformed = term.variation().apply(affinePoint);
            x += term.coefficient() * transformed.x();
            y += term.coefficient() * transformed.y();
        }
        return new Point(x, y);
    }

    private record Term(Variation variation, double coefficient) {}
}
