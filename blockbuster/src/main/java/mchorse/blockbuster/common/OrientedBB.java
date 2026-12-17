package mchorse.blockbuster.common;

import org.jetbrains.annotations.Nullable;

import javax.vecmath.Matrix3d;
import javax.vecmath.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class OrientedBB
{
    public static Consumer<OrientedBB> debugSink;

    /** local basis vector x */
    private Vector3d w = new Vector3d(1, 0, 0);
    /** local basis vector y */
    private Vector3d u = new Vector3d(0, 1, 0);
    /** local basis vector z */
    private Vector3d v = new Vector3d(0, 0, 1);

    /** global anchor point - mostly for rendering anchorpoints */
    private Vector3d anchorPoint = new Vector3d();

    /** scale factor determined by modelView and other scaling factors */
    public Matrix3d scale = new Matrix3d();

    public Matrix3d rotation = new Matrix3d();

    /** initial rotation defined at the beginning of model creation (degrees) */
    public double[] rotation0 = {0, 0, 0};

    /** global center point (not the anchor) */
    public Vector3d center = new Vector3d();

    /** half-width */
    public double hw;
    /** half-height */
    public double hu;
    /** half-depth */
    public double hv;

    public Corner[] corners = new Corner[8];

    /** offset from limb (calculated through modelview) */
    public Vector3d limbOffset = new Vector3d();

    /** anchor of the obb - for initial rotation */
    public Vector3d anchorOffset = new Vector3d();

    /** offset from main entity */
    public Vector3d offset = new Vector3d();

    public OrientedBB(@Nullable Vector3d center, @Nullable double[] rotation0, float width, float height, float depth)
    {
        if (center == null)
        {
            center = new Vector3d();
        }

        if (rotation0 == null)
        {
            rotation0 = new double[3];
        }

        this.setup(rotation0, width, height, depth);
        this.center.set(center);
    }

    public OrientedBB()
    {
        double[] rotation0 = new double[3];

        this.rotation.setIdentity();
        this.setup(rotation0, 0, 0, 0);
        this.buildCorners();
    }

    public void setup(double[] rotation0, float width, float height, float depth)
    {
        this.center = new Vector3d();
        this.hw = Math.abs(width) / 2;
        this.hu = Math.abs(height) / 2;
        this.hv = Math.abs(depth) / 2;
        this.rotation0 = rotation0;

        register(this);

        this.rotation.setIdentity();
        this.scale.setIdentity();
    }

    private static void register(OrientedBB obb)
    {
        Consumer<OrientedBB> sink = debugSink;

        if (sink != null)
        {
            sink.accept(obb);
        }
    }

    public Vector3d getAnchorPoint()
    {
        return this.anchorPoint;
    }

    public void buildCorners()
    {
        register(this);

        Vector3d width = new Vector3d(this.w);
        Vector3d height = new Vector3d(this.u);
        Vector3d depth = new Vector3d(this.v);
        Matrix3d rotation0 = anglesToMatrix(this.rotation0[0], this.rotation0[1], this.rotation0[2]);

        width.scale(this.hw);
        height.scale(this.hu);
        depth.scale(this.hv);

        Vector3d limbOffset0 = new Vector3d(this.limbOffset);

        Vector3d anchorOffset0 = new Vector3d(this.anchorOffset);

        Vector3d offset0 = new Vector3d(this.offset);

        Matrix3d rotscale = new Matrix3d(this.scale);

        rotscale.mul(this.rotation);
        rotscale.mul(rotation0);

        this.rotation.transform(limbOffset0);
        this.scale.transform(limbOffset0);

        rotscale.transform(anchorOffset0); // not entirely sure if that is correct - testing later in gui
        rotscale.transform(width);
        rotscale.transform(height);
        rotscale.transform(depth);

        Vector3d center = new Vector3d(this.center);

        center.add(offset0);
        this.anchorPoint.set(center);
        center.add(anchorOffset0);
        center.add(limbOffset0);

        /* calculate the corners */
        Vector3d pos = new Vector3d(center);
        pos.add(width);
        pos.add(height);
        pos.add(depth);

        Corner maxXYZ = new Corner(pos);
        this.corners[0] = maxXYZ;

        pos.set(center);
        pos.sub(width);
        pos.add(height);
        pos.add(depth);

        Corner minXmaxYZ = new Corner(pos);
        this.corners[1] = minXmaxYZ;

        pos.set(center);
        pos.sub(width);
        pos.add(height);
        pos.sub(depth);

        Corner minXmaxYminZ = new Corner(pos);
        this.corners[2] = minXmaxYminZ;

        pos.set(center);
        pos.add(width);
        pos.add(height);
        pos.sub(depth);

        Corner maxXYminZ = new Corner(pos);
        this.corners[3] = maxXYminZ;

        pos.set(center);
        pos.add(width);
        pos.sub(height);
        pos.add(depth);

        Corner maxXminYmaxZ = new Corner(pos);
        this.corners[4] = maxXminYmaxZ;

        pos.set(center);
        pos.sub(width);
        pos.sub(height);
        pos.add(depth);

        Corner minXYmaxZ = new Corner(pos);
        this.corners[5] = minXYmaxZ;

        pos.set(center);
        pos.sub(width);
        pos.sub(height);
        pos.sub(depth);

        Corner minXYZ = new Corner(pos);
        this.corners[6] = minXYZ;

        pos.set(center);
        pos.add(width);
        pos.sub(height);
        pos.sub(depth);

        Corner maxXminYZ = new Corner(pos);
        this.corners[7] = maxXminYZ;

        /* connect the corners */
        maxXYZ.connect(maxXYminZ);
        maxXYZ.connect(minXmaxYZ);
        maxXYZ.connect(maxXminYmaxZ);

        minXmaxYminZ.connect(maxXYminZ);
        minXmaxYminZ.connect(minXYZ);
        minXmaxYminZ.connect(minXmaxYZ);

        minXYmaxZ.connect(maxXminYmaxZ);
        minXYmaxZ.connect(minXYZ);
        minXYmaxZ.connect(minXmaxYZ);

        maxXminYZ.connect(maxXYminZ);
        maxXminYZ.connect(minXYZ);
        maxXminYZ.connect(maxXminYmaxZ);
    }

    public List<Vector3d> wireframeVertices()
    {
        List<Vector3d> vertices = new ArrayList<Vector3d>();

        for (int index : new int[] {0, 2, 5, 7})
        {
            Corner start = this.corners[index];

            if (start == null)
            {
                return new ArrayList<Vector3d>();
            }

            for (Corner end : start.connections)
            {
                vertices.add(new Vector3d(start.position));
                vertices.add(new Vector3d(end.position));
            }
        }

        return vertices;
    }

    public List<Vector3d> axesVertices(double length)
    {
        List<Vector3d> vertices = new ArrayList<Vector3d>();

        Matrix3d rotation0 = anglesToMatrix(this.rotation0[0], this.rotation0[1], this.rotation0[2]);

        length /= 32; // 1 <=> 1 pixel => divide by 16 and by 2 as it's half length

        Vector3d axisX1 = new Vector3d(length, 0, 0);
        Vector3d axisX2 = new Vector3d(0, length, 0);
        Vector3d axisX3 = new Vector3d(0, 0, length);

        this.rotation.transform(axisX1);
        rotation0.transform(axisX1);

        this.rotation.transform(axisX2);
        rotation0.transform(axisX2);

        this.rotation.transform(axisX3);
        rotation0.transform(axisX3);

        Vector3d center0 = this.anchorPoint;

        for (Vector3d axis : new Vector3d[] {axisX1, axisX2, axisX3})
        {
            vertices.add(new Vector3d(center0.x + axis.x, center0.y + axis.y, center0.z + axis.z));
            vertices.add(new Vector3d(center0.x - axis.x, center0.y - axis.y, center0.z - axis.z));
        }

        return vertices;
    }

    public static Matrix3d anglesToMatrix(double angleX, double angleY, double angleZ)
    {
        double radX = Math.toRadians(angleX);
        double radY = Math.toRadians(angleY);
        double radZ = Math.toRadians(angleZ);
        Matrix3d rotation = new Matrix3d();
        Matrix3d rot = new Matrix3d();

        rotation.setIdentity();
        rot.rotX(radX);
        rotation.mul(rot);
        rot.rotY(radY);
        rotation.mul(rot);
        rot.rotZ(radZ);
        rotation.mul(rot);

        return rotation;
    }

    @Override
    public OrientedBB clone()
    {
        OrientedBB d = new OrientedBB();

        d.hu = this.hu;
        d.hw = this.hw;
        d.hv = this.hv;
        d.anchorOffset.set(this.anchorOffset);
        d.offset.set(this.offset);
        d.center.set(this.center);
        d.limbOffset.set(this.limbOffset);
        d.rotation.set(this.rotation);
        d.rotation0 = this.rotation0;
        d.scale.set(this.scale);

        return d;
    }

    @Override
    public String toString()
    {
        return "OBB - center: " + this.center;
    }

    public static class Corner
    {
        /** global position (could it be also local???) */
        public Vector3d position;

        private List<Corner> connections;

        public Corner(Vector3d pos)
        {
            this.position = new Vector3d(pos);
            this.connections = new ArrayList<Corner>();
        }

        public List<Corner> getConnections()
        {
            return this.connections;
        }

        public boolean connect(Corner corner)
        {
            if (!corner.connections.contains(this) && !this.connections.contains(corner))
            {
                corner.connections.add(this);
                this.connections.add(corner);

                return true;
            }
            else if (!corner.connections.contains(this))
            {
                corner.connections.add(this);

                return true;
            }
            else if (!this.connections.contains(corner))
            {
                this.connections.add(corner);

                return true;
            }

            return false;
        }

        public boolean disconnect(Corner corner)
        {
            if (corner.connections.contains(this) && this.connections.contains(corner))
            {
                corner.connections.remove(this);
                this.connections.remove(corner);

                return true;
            }
            else if (corner.connections.contains(this))
            {
                corner.connections.remove(this);

                return true;
            }
            else if (this.connections.contains(corner))
            {
                this.connections.remove(corner);

                return true;
            }

            return false;
        }
    }
}
