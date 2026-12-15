package academy.moodcover.render;

/** Градиент для перевода позиции в палитре в RGB. */
enum Palette {
    WARM(0xe4475b, 0xffd27d);

    static final int MAX_CHANNEL = 0xff;

    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;

    private final int startRgb;
    private final int endRgb;

    Palette(int startRgb, int endRgb) {
        this.startRgb = startRgb;
        this.endRgb = endRgb;
    }

    int colorAt(double position) {
        return rgb(
                interpolate(red(startRgb), red(endRgb), position),
                interpolate(green(startRgb), green(endRgb), position),
                interpolate(blue(startRgb), blue(endRgb), position));
    }

    static int red(int rgb) {
        return (rgb >>> RED_SHIFT) & MAX_CHANNEL;
    }

    static int green(int rgb) {
        return (rgb >>> GREEN_SHIFT) & MAX_CHANNEL;
    }

    static int blue(int rgb) {
        return rgb & MAX_CHANNEL;
    }

    static int rgb(int red, int green, int blue) {
        return (red << RED_SHIFT) | (green << GREEN_SHIFT) | blue;
    }

    private static int interpolate(int start, int end, double position) {
        return (int) Math.round(start + (end - start) * position);
    }
}
