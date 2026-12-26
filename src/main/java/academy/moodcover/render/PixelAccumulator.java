package academy.moodcover.render;

import academy.moodcover.geometry.Point;

/** Проецирует точки на кадр и накапливает попадания и суммы RGB по пикселям. */
final class PixelAccumulator {

    private final int width;
    private final int height;
    private final double scale;
    private final int symmetryLevel;
    private final double rotationCos;
    private final double rotationSin;
    private final Palette palette;

    private final long[] hits;
    private final long[] redSums;
    private final long[] greenSums;
    private final long[] blueSums;

    PixelAccumulator(RenderConfig config, Palette palette) {
        width = config.width();
        height = config.height();
        scale = Math.min(width, height) / 2.0;
        symmetryLevel = config.symmetryLevel();
        double angle = 2.0 * StrictMath.PI / symmetryLevel;
        rotationCos = StrictMath.cos(angle);
        rotationSin = StrictMath.sin(angle);
        this.palette = palette;

        int pixelCount = width * height;
        hits = new long[pixelCount];
        redSums = new long[pixelCount];
        greenSums = new long[pixelCount];
        blueSums = new long[pixelCount];
    }

    void add(Point point, double palettePosition) {
        int rgb = palette.colorAt(palettePosition);
        double x = point.x();
        double y = point.y();
        recordHit(x, y, rgb);

        for (int copy = 1; copy < symmetryLevel; copy++) {
            double rotatedX = x * rotationCos - y * rotationSin;
            y = x * rotationSin + y * rotationCos;
            x = rotatedX;
            recordHit(x, y, rgb);
        }
    }

    /** Добавляет попадания и суммы RGB из буфера с теми же размерами кадра. */
    void mergeFrom(PixelAccumulator source) {
        if (width != source.width || height != source.height) {
            throw new IllegalArgumentException("Размеры кадров при слиянии должны совпадать");
        }

        for (int index = 0; index < hits.length; index++) {
            hits[index] += source.hits[index];
            redSums[index] += source.redSums[index];
            greenSums[index] += source.greenSums[index];
            blueSums[index] += source.blueSums[index];
        }
    }

    long hitsAt(int index) {
        return hits[index];
    }

    long redSumAt(int index) {
        return redSums[index];
    }

    long greenSumAt(int index) {
        return greenSums[index];
    }

    long blueSumAt(int index) {
        return blueSums[index];
    }

    private void recordHit(double x, double y, int rgb) {
        double pixelX = width / 2.0 + x * scale;
        double pixelY = height / 2.0 - y * scale;
        if (pixelX >= 0.0 && pixelX < width && pixelY >= 0.0 && pixelY < height) {
            int row = (int) pixelY;
            int column = (int) pixelX;
            int index = row * width + column;
            hits[index]++;
            redSums[index] += Palette.red(rgb);
            greenSums[index] += Palette.green(rgb);
            blueSums[index] += Palette.blue(rgb);
        }
    }
}
