package academy.moodcover.geometry;

import java.util.Objects;

/** Нелинейная вариация с относительным весом. */
public record WeightedVariation(Variation variation, double weight) {

    public WeightedVariation {
        Objects.requireNonNull(variation, "variation");
        if (!Double.isFinite(weight) || weight <= 0.0) {
            throw new IllegalArgumentException("Вес вариации должен быть конечным числом больше нуля");
        }
    }
}
