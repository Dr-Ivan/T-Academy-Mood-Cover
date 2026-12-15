package academy.moodcover.config;

import academy.moodcover.geometry.AffineTransformation;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.OptBoolean;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Значения, явно заданные в одном источнике настроек. */
public record RenderOptions(
        @Nullable Integer width,
        @Nullable Integer height,
        @Nullable Integer iterations,
        @Nullable Long seed,
        @Nullable Integer threads,
        @Nullable String output,
        @Nullable String preset,
        @Nullable String palette,
        @Nullable Double gamma,
        @Nullable Integer symmetryLevel,
        @Nullable List<FunctionSpec> functions,
        @Nullable List<AffineSpec> affineParams) {

    public RenderOptions {
        functions = functions == null ? null : List.copyOf(functions);
        affineParams = affineParams == null ? null : List.copyOf(affineParams);
    }

    public static RenderOptions empty() {
        return new RenderOptions(null, null, null, null, null, null, null, null, null, null, null, null);
    }

    public record FunctionSpec(
            @JsonProperty(isRequired = OptBoolean.TRUE) String name,
            @JsonProperty(isRequired = OptBoolean.TRUE) double weight) {}

    public record AffineSpec(
            @JsonProperty(isRequired = OptBoolean.TRUE) double a,
            @JsonProperty(isRequired = OptBoolean.TRUE) double b,
            @JsonProperty(isRequired = OptBoolean.TRUE) double c,
            @JsonProperty(isRequired = OptBoolean.TRUE) double d,
            @JsonProperty(isRequired = OptBoolean.TRUE) double e,
            @JsonProperty(isRequired = OptBoolean.TRUE) double f) {

        AffineTransformation toTransformation() {
            return new AffineTransformation(a, b, c, d, e, f);
        }
    }
}
