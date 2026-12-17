package mchorse.mclib.utils;

import java.util.ArrayList;
import java.util.List;
import javax.vecmath.Matrix3d;
import javax.vecmath.Matrix4d;
import javax.vecmath.Matrix4f;
import javax.vecmath.SingularMatrixException;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;

public class RenderingUtils
{
    public enum Facing
    {
        ROTATE_XYZ("rotate_xyz"),
        ROTATE_Y("rotate_y"),
        LOOKAT_XYZ("lookat_xyz", true, false),
        LOOKAT_Y("lookat_y", true, false),
        LOOKAT_DIRECTION("lookat_direction", true, true);

        public final String id;
        public final boolean isLookAt;
        public final boolean isDirection;

        public static Facing fromString(String string)
        {
            for (Facing facing : values())
            {
                if (facing.id.equals(string))
                {
                    return facing;
                }
            }

            return null;
        }

        Facing(String id, boolean isLookAt, boolean isDirection)
        {
            this.id = id;
            this.isLookAt = isLookAt;
            this.isDirection = isDirection;
        }

        Facing(String id)
        {
            this(id, false, false);
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static Matrix4f facingRotation(Facing facing, Vector3f position, Vector3f direction, float cameraYaw, float cameraPitch, double cameraX, double cameraY, double cameraZ)
    {
        if (facing.isDirection && direction == null)
        {
            throw new IllegalArgumentException("Argument direction cannot be null when the facing mode has isDirection=true");
        }

        Matrix4f transform = new Matrix4f();
        Matrix4f rotation = new Matrix4f();

        transform.setIdentity();

        float cYaw = -cameraYaw;
        float cPitch = cameraPitch;

        if (facing.isLookAt && !facing.isDirection)
        {
            double dX = cameraX - position.x;
            double dY = cameraY - position.y;
            double dZ = cameraZ - position.z;
            double horizontalDistance = Math.sqrt(dX * dX + dZ * dZ);

            cYaw = 180 - (float) (Math.toDegrees(Math.atan2(dZ, dX)) - 90.0F);
            cPitch = (float) (Math.toDegrees(Math.atan2(dY, horizontalDistance)));
        }

        Vector3f dir = direction == null ? null : new Vector3f(direction);

        if (facing.isDirection)
        {
            double lengthSq = dir.lengthSquared();

            if (lengthSq < 0.0001)
            {
                dir.set(1, 0, 0);
            }
            else if (Math.abs(lengthSq - 1) > 0.0001)
            {
                dir.normalize();
            }
        }

        switch (facing)
        {
            case LOOKAT_XYZ:
            case ROTATE_XYZ:
                rotation.rotX((float) Math.toRadians(cPitch));
                transform.mul(rotation);
                rotation.rotY((float) Math.toRadians(180 - cYaw));
                transform.mul(rotation);
                break;
            case ROTATE_Y:
            case LOOKAT_Y:
                rotation.rotY((float) Math.toRadians(180 - cYaw));
                transform.mul(rotation);
                break;
            case LOOKAT_DIRECTION:
                rotation.setIdentity();
                rotation.rotY((float) Math.toRadians(getYaw(dir)));
                transform.mul(rotation);
                rotation.rotX((float) Math.toRadians(getPitch(dir) + 90));
                transform.mul(rotation);

                Vector3f cameraDir = new Vector3f(
                    (float) (cameraX - position.x),
                    (float) (cameraY - position.y),
                    (float) (cameraZ - position.z));

                Vector3f rotatedNormal = new Vector3f(0, 0, 1);

                transform.transform(rotatedNormal);

                Vector3f projectDir = new Vector3f(dir);
                projectDir.scale(cameraDir.dot(dir));
                cameraDir.sub(projectDir);

                if (cameraDir.lengthSquared() < 1.0e-30) break;

                cameraDir.normalize();

                Vector3f rotationDirection = new Vector3f();
                rotationDirection.cross(cameraDir, rotatedNormal);

                rotation.rotY(-Math.copySign(cameraDir.angle(rotatedNormal), rotationDirection.dot(dir)));
                transform.mul(rotation);
                break;
        }

        transform.transpose();

        return transform;
    }

    public static Matrix4f revertRotationScale(Matrix4d worldTransform)
    {
        MatrixUtils.Transformation transformation = MatrixUtils.getTransformation(worldTransform);

        Matrix4d invertRotScale = new Matrix4d();

        invertRotScale.setIdentity();

        invertRotScale.m00 = transformation.scale.m00 != 0 ? 1 / transformation.scale.m00 : 0;
        invertRotScale.m11 = transformation.scale.m11 != 0 ? 1 / transformation.scale.m11 : 0;
        invertRotScale.m22 = transformation.scale.m22 != 0 ? 1 / transformation.scale.m22 : 0;

        Matrix4d rotation = new Matrix4d(transformation.rotation);

        try
        {
            rotation.invert();
        }
        catch (SingularMatrixException e)
        { }

        invertRotScale.mul(rotation, invertRotScale);

        Matrix4f result = new Matrix4f(invertRotScale);

        result.transpose();

        return result;
    }

    public static List<Vector3d> circleVertices(Vector3d center, Vector3d normal, double radius, int divisions, int skipDivision)
    {
        List<Vector3d> vertices = new ArrayList<Vector3d>();

        if (divisions <= 0)
        {
            return vertices;
        }

        Matrix3d rotation = new Matrix3d();
        Matrix3d transform = new Matrix3d();

        rotation.setIdentity();
        transform.rotY(Math.toRadians(getYaw(normal)));
        rotation.mul(transform);
        transform.rotX(Math.toRadians(getPitch(normal)));
        rotation.mul(transform);

        int step = Math.max(1, skipDivision + 1);

        for (int i = 1; i <= divisions; i += step)
        {
            double angle0 = 2 * Math.PI / divisions * (i - 1);
            double angle1 = 2 * Math.PI / divisions * i;

            Vector3d a = new Vector3d(radius * Math.cos(angle0), radius * Math.sin(angle0), 0);
            Vector3d b = new Vector3d(radius * Math.cos(angle1), radius * Math.sin(angle1), 0);

            rotation.transform(a);
            rotation.transform(b);

            a.add(center);
            b.add(center);

            vertices.add(a);
            vertices.add(b);
        }

        return vertices;
    }

    public static float getYaw(Vector3f direction)
    {
        return (float) getYaw(new Vector3d(direction));
    }

    public static float getPitch(Vector3f direction)
    {
        return (float) getPitch(new Vector3d(direction));
    }

    public static double getYaw(Vector3d direction)
    {
        double yaw = Math.atan2(-direction.x, direction.z);

        yaw = Math.toDegrees(yaw);

        if (yaw < -180)
        {
            yaw += 360;
        }
        else if (yaw > 180)
        {
            yaw -= 360;
        }

        return -yaw;
    }

    public static double getPitch(Vector3d direction)
    {
        double pitch = Math.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z));

        return -Math.toDegrees(pitch);
    }
}
