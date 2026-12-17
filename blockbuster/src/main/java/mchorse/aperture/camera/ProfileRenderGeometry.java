package mchorse.aperture.camera;

import mchorse.aperture.camera.data.InterpolationType;
import mchorse.aperture.camera.data.Position;
import mchorse.aperture.camera.fixtures.AbstractFixture;
import mchorse.aperture.camera.fixtures.CircularFixture;
import mchorse.aperture.camera.fixtures.DollyFixture;
import mchorse.aperture.camera.fixtures.KeyframeFixture;
import mchorse.aperture.camera.fixtures.ManualFixture;
import mchorse.aperture.camera.fixtures.PathFixture;
import mchorse.mclib.utils.Color;

import javax.vecmath.Vector2d;
import java.util.ArrayList;
import java.util.List;

public class ProfileRenderGeometry
{
    public static final int SEGMENTS_PER_POINT = 15;

    public static final int TICKS_PER_STEP = 5;

    public static final double CARD_SPLIT_DISTANCE = 0.5;

    public static final int CIRCULAR_STEP = 5;

    public static final int CIRCULAR_DASH = 3;

    public static final float CIRCULAR_MAX = 360;

    public static final int ANCHOR_OUTER_PIXELS = 10;

    public static final int ANCHOR_INNER_PIXELS = 8;

    public static final float LINE_WIDTH = 4;

    public static final float CARD_SIZE = 0.5F;

    public static final float POINT_SIZE = 0.1F;

    public static class LineVertex
    {
        public final double x;
        public final double y;
        public final double z;
        public final float r;
        public final float g;
        public final float b;
        public final float a;

        public LineVertex(double x, double y, double z, float r, float g, float b, float a)
        {
            this.x = x;
            this.y = y;
            this.z = z;
            this.r = r;
            this.g = g;
            this.b = b;
            this.a = a;
        }
    }

    public static class Anchor
    {
        public final double x;
        public final double y;
        public final double z;

        public Anchor(double x, double y, double z)
        {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    public static class Card
    {
        public final double x;
        public final double y;
        public final double z;
        public final float r;
        public final float g;
        public final float b;
        public final int index;
        public final long duration;

        public Card(double x, double y, double z, float r, float g, float b, int index, long duration)
        {
            this.x = x;
            this.y = y;
            this.z = z;
            this.r = r;
            this.g = g;
            this.b = b;
            this.index = index;
            this.duration = duration;
        }
    }

    public static class PathPoint
    {
        public final double x;
        public final double y;
        public final double z;
        public final int index;

        public PathPoint(double x, double y, double z, int index)
        {
            this.x = x;
            this.y = y;
            this.z = z;
            this.index = index;
        }
    }

    public final List<LineVertex> lines = new ArrayList<LineVertex>();
    public final List<Anchor> anchors = new ArrayList<Anchor>();
    public final List<Card> cards = new ArrayList<Card>();
    public final List<PathPoint> points = new ArrayList<PathPoint>();

    private final Position prev = new Position(0, 0, 0, 0, 0);
    private final Position next = new Position(0, 0, 0, 0, 0);
    private final Color color = new Color();

    public static ProfileRenderGeometry build(CameraProfile profile)
    {
        ProfileRenderGeometry geometry = new ProfileRenderGeometry();

        geometry.generate(profile);

        return geometry;
    }

    public void generate(CameraProfile profile)
    {
        if (profile == null)
        {
            return;
        }

        for (int i = 0; i < profile.fixtures.size(); i++)
        {
            AbstractFixture fixture = profile.fixtures.get(i);

            if (fixture instanceof PathFixture)
            {
                ((PathFixture) fixture).disableSpeed();
            }

            fixture.applyFixture(0L, 0.0F, profile, this.prev);
            fixture.applyFixture(fixture.getDuration(), 0.0F, profile, this.next);

            long duration = fixture.getDuration();

            double distX = Math.abs(this.next.point.x - this.prev.point.x);
            double distY = Math.abs(this.next.point.y - this.prev.point.y);
            double distZ = Math.abs(this.next.point.z - this.prev.point.z);

            this.color.set(fixture.color.get(), false);

            if (this.color.getRGBColor() == 0)
            {
                Color registry = registryColor(fixture);

                if (registry != null)
                {
                    this.color.copy(registry);
                }
            }

            if (distX + distY + distZ >= CARD_SPLIT_DISTANCE)
            {
                this.card(i, duration, this.next);
            }

            this.card(i, duration, this.prev);
            this.fixture(profile, fixture, duration);

            if (fixture instanceof PathFixture)
            {
                ((PathFixture) fixture).reenableSpeed();
            }
        }
    }

    private static Color registryColor(AbstractFixture fixture)
    {
        FixtureRegistry.FixtureInfo info = FixtureRegistry.CLIENT.get(fixture.getClass());

        return info == null ? null : info.color;
    }

    private void card(int index, long duration, Position position)
    {
        this.cards.add(new Card(position.point.x, position.point.y, position.point.z, this.color.r, this.color.g, this.color.b, index, duration));
    }

    private void line(Position position)
    {
        this.lines.add(new LineVertex(position.point.x, position.point.y, position.point.z, this.color.r, this.color.g, this.color.b, 1F));
    }

    private void fixture(CameraProfile profile, AbstractFixture fixture, long duration)
    {
        if (fixture instanceof PathFixture || fixture instanceof KeyframeFixture || fixture instanceof DollyFixture || fixture instanceof ManualFixture)
        {
            this.path(profile, fixture, duration);
        }
        else if (fixture instanceof CircularFixture)
        {
            this.circular(profile, fixture, duration);
        }
    }

    private void path(CameraProfile profile, AbstractFixture fixture, long duration)
    {
        int size = (int) (duration / TICKS_PER_STEP);
        PathFixture path = null;

        if (fixture instanceof PathFixture)
        {
            path = (PathFixture) fixture;
            size = path.size();
        }

        final int p = SEGMENTS_PER_POINT;

        if (fixture instanceof DollyFixture)
        {
            /* Dolly is a straight line: start and end only */
            this.line(this.prev);
            this.line(this.next);
        }
        else
        {
            for (int i = 0; i < size; i++)
            {
                for (int j = 0; j < p; j++)
                {
                    fixture.applyFixture((long) ((float) (j + i * p) / (float) (size * p) * duration), 0, profile, this.prev);
                    fixture.applyFixture((long) ((float) (j + i * p + 1) / (float) (size * p) * duration), 0, profile, this.next);

                    this.line(this.prev);
                    this.line(this.next);
                }
            }
        }

        if (path != null && path.interpolation.get() == InterpolationType.CIRCULAR && path.size() > 0)
        {
            Vector2d center = path.getCenter();
            double y = 0;

            for (int i = 0; i < path.size(); i++)
            {
                y += path.points.get(i).point.y;
            }

            y /= path.size();

            this.anchors.add(new Anchor(center.x, y, center.y));
        }

        if (path != null)
        {
            for (int i = 1; i < path.size() - 1; i++)
            {
                fixture.applyFixture(path.getTickForPoint(i), 0, profile, this.prev);

                this.points.add(new PathPoint(this.prev.point.x, this.prev.point.y, this.prev.point.z, i));
            }
        }
    }

    private void circular(CameraProfile profile, AbstractFixture fixture, long duration)
    {
        float circles = Math.min(((CircularFixture) fixture).circles.get(), CIRCULAR_MAX);

        for (int i = 0; i < circles; i += CIRCULAR_STEP)
        {
            float a = i / circles * duration;
            float b = (i + CIRCULAR_DASH) / circles * duration;

            fixture.applyFixture((long) a, a - (int) a, profile, this.prev);
            fixture.applyFixture((long) b, b - (int) b, profile, this.next);

            if (i == 0)
            {
                this.line(this.prev);
            }

            this.line(this.next);
        }
    }
}
