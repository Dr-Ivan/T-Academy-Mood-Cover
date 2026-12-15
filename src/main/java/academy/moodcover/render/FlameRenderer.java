package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.util.function.IntConsumer;
import java.util.random.RandomGenerator;
import org.jspecify.annotations.Nullable;

/** Строит цветное изображение fractal flame в одном потоке. */
public final class FlameRenderer {

    public BufferedImage render(RenderConfig config, RandomGenerator random) {
        return render(config, random, null);
    }

    /** Передаёт процент выполненной генерации на контрольных отметках. */
    public BufferedImage render(RenderConfig config, RandomGenerator random, @Nullable IntConsumer onProgress) {
        var pixels = new PixelAccumulator(config, config.palette());
        new ChaosGame(config).generate(random, pixels::add, onProgress);
        return toImage(config, pixels);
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
