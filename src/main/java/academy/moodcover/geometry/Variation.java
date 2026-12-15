package academy.moodcover.geometry;

/** Нелинейные вариации из алгоритма fractal flame. */
public enum Variation {
    SINUSOIDAL {
        @Override
        public Point apply(Point point) {
            return new Point(StrictMath.sin(point.x()), StrictMath.sin(point.y()));
        }
    },
    SPHERICAL {
        @Override
        public Point apply(Point point) {
            double x = point.x();
            double y = point.y();
            double radius = StrictMath.hypot(x, y);
            if (radius == 0.0) {
                return new Point(0.0, 0.0);
            }
            return new Point(x / radius / radius, y / radius / radius);
        }
    },
    SWIRL {
        @Override
        public Point apply(Point point) {
            double x = point.x();
            double y = point.y();
            double radiusSquared = x * x + y * y;
            double sin = StrictMath.sin(radiusSquared);
            double cos = StrictMath.cos(radiusSquared);
            return new Point(x * sin - y * cos, x * cos + y * sin);
        }
    },
    HORSESHOE {
        @Override
        public Point apply(Point point) {
            double x = point.x();
            double y = point.y();
            double radius = StrictMath.hypot(x, y);
            if (radius == 0.0) {
                return new Point(0.0, 0.0);
            }

            double unitX = x / radius;
            double unitY = y / radius;
            return new Point(x * unitX - y * unitY, 2.0 * (x * unitY));
        }
    },
    POLAR {
        @Override
        public Point apply(Point point) {
            double x = point.x();
            double y = point.y();
            double radius = StrictMath.hypot(x, y);
            double angle = radius == 0.0 ? 0.0 : StrictMath.atan2(x, y);
            return new Point(angle / StrictMath.PI, radius - 1.0);
        }
    };

    public abstract Point apply(Point point);
}
