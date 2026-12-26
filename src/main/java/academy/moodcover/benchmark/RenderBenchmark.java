package academy.moodcover.benchmark;

import academy.moodcover.render.FlameRenderer;
import academy.moodcover.render.RenderConfig;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;

/** Сравнивает время полного рендера для нескольких значений threads. */
public final class RenderBenchmark {

    public static final int MEASURED_RUNS = 3;

    private RenderBenchmark() {}

    public static Result measure(RenderConfig config, long seed, List<Integer> threadCounts) {
        var unique = new TreeSet<>(threadCounts);
        unique.add(1);
        var counts = List.copyOf(unique);
        if (counts.getFirst() <= 0) {
            throw new IllegalArgumentException("--threads принимает только положительные числа");
        }

        var renderer = new FlameRenderer();
        var baselineImage = renderer.render(config, seed, 1);
        for (int index = 1; index < counts.size(); index++) {
            renderer.render(config, seed, counts.get(index));
        }

        var samples = new long[counts.size()][MEASURED_RUNS];
        for (int run = 0; run < MEASURED_RUNS; run++) {
            for (int index = 0; index < counts.size(); index++) {
                int threads = counts.get(index);
                long started = System.nanoTime();
                renderer.render(config, seed, threads);
                samples[index][run] = Math.max(1L, System.nanoTime() - started);
            }
        }

        for (long[] times : samples) {
            Arrays.sort(times);
        }
        int middle = MEASURED_RUNS / 2;
        long baselineNanos = samples[0][middle];
        var measurements = new ArrayList<Measurement>(counts.size());
        for (int index = 0; index < counts.size(); index++) {
            long nanos = samples[index][middle];
            measurements.add(new Measurement(counts.get(index), nanos, (double) baselineNanos / nanos));
        }
        return new Result(baselineImage, measurements);
    }

    public record Result(BufferedImage baselineImage, List<Measurement> measurements) {
        public Result {
            measurements = List.copyOf(measurements);
        }
    }

    public record Measurement(int threads, long nanos, double speedup) {
        public double milliseconds() {
            return (double) nanos / TimeUnit.MILLISECONDS.toNanos(1L);
        }
    }
}
