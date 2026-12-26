package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntConsumer;
import java.util.random.RandomGenerator;
import org.jspecify.annotations.Nullable;

/** Строит цветное изображение fractal flame. */
public final class FlameRenderer {

    public BufferedImage render(RenderConfig config, RandomGenerator random) {
        return render(config, random, null);
    }

    /** Передаёт процент выполненной генерации на контрольных отметках. */
    public BufferedImage render(RenderConfig config, RandomGenerator random, @Nullable IntConsumer onProgress) {
        return toImage(config, accumulate(config, config.iterationCount(), random, onProgress));
    }

    /** Строит изображение из воспроизводимых траекторий с заданным seed. */
    public BufferedImage render(RenderConfig config, long seed, int threads) {
        if (threads <= 0) {
            throw new IllegalArgumentException("threads должен быть больше нуля");
        }

        var random = new SplittableRandom(seed);
        int workers = Math.min(threads, config.iterationCount());
        if (workers == 1) {
            return render(config, random);
        }

        return toImage(config, accumulateInParallel(config, random, workers));
    }

    private static PixelAccumulator accumulate(
            RenderConfig config, int iterations, RandomGenerator random, @Nullable IntConsumer onProgress) {
        var pixels = new PixelAccumulator(config, config.palette());
        new ChaosGame(config).generate(iterations, random, pixels::add, onProgress);
        return pixels;
    }

    private static PixelAccumulator accumulateInParallel(RenderConfig config, SplittableRandom random, int workers) {
        int iterationsPerWorker = config.iterationCount() / workers;
        int remainder = config.iterationCount() % workers;
        try (var executor = Executors.newFixedThreadPool(workers)) {
            var completed = new ExecutorCompletionService<PixelAccumulator>(executor);
            var tasks = new ArrayList<Future<PixelAccumulator>>();
            try {
                for (int worker = 0; worker < workers; worker++) {
                    int iterations = iterationsPerWorker + (worker < remainder ? 1 : 0);
                    var workerRandom = random.split();
                    tasks.add(completed.submit(() -> accumulate(config, iterations, workerRandom, null)));
                }

                var merged = completed.take().get();
                for (int worker = 1; worker < workers; worker++) {
                    merged.mergeFrom(completed.take().get());
                }
                return merged;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Рендер прерван", e);
            } catch (ExecutionException e) {
                throw new IllegalStateException("Ошибка при генерации траектории", e.getCause());
            } finally {
                for (var task : tasks) {
                    task.cancel(true);
                }
            }
        }
    }

    static BufferedImage toImage(RenderConfig config, PixelAccumulator pixels) {
        int width = config.width();
        int height = config.height();
        int pixelCount = width * height;
        var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        long maxHits = maxHits(pixels, pixelCount);
        if (maxHits == 0L) {
            return image;
        }

        double maxDensity = StrictMath.log1p((double) maxHits);
        double gamma = config.gamma();
        for (int index = 0; index < pixelCount; index++) {
            long hits = pixels.hitsAt(index);
            if (hits == 0L) {
                continue;
            }

            double density = StrictMath.log1p((double) hits) / maxDensity;
            double brightness = gamma == 1.0 ? density : StrictMath.exp(StrictMath.log(density) / gamma);
            int rgb = Palette.rgb(
                    channelValue(pixels.redSumAt(index), hits, brightness),
                    channelValue(pixels.greenSumAt(index), hits, brightness),
                    channelValue(pixels.blueSumAt(index), hits, brightness));
            image.setRGB(index % width, index / width, rgb);
        }
        return image;
    }

    private static long maxHits(PixelAccumulator pixels, int pixelCount) {
        long max = 0L;
        for (int index = 0; index < pixelCount; index++) {
            max = Math.max(max, pixels.hitsAt(index));
        }
        return max;
    }

    private static int channelValue(long sum, long hits, double brightness) {
        double mean = (double) sum / hits;
        return (int) Math.round(mean * brightness);
    }
}
