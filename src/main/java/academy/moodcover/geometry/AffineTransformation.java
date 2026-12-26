package academy.moodcover.geometry;

/** Аффинное преобразование точки по шести коэффициентам. */
public record AffineTransformation(double a, double b, double c, double d, double e, double f) {

    public AffineTransformation {
        if (!Double.isFinite(a)
                || !Double.isFinite(b)
                || !Double.isFinite(c)
                || !Double.isFinite(d)
                || !Double.isFinite(e)
                || !Double.isFinite(f)) {
            throw new IllegalArgumentException("Коэффициенты аффинного преобразования должны быть конечными");
        }
    }

    public Point apply(Point point) {
        double x = point.x();
        double y = point.y();
        return new Point(a * x + b * y + c, d * x + e * y + f);
    }
}
