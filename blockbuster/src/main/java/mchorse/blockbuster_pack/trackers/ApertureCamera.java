package mchorse.blockbuster_pack.trackers;

import javax.vecmath.Matrix4f;
import javax.vecmath.SingularMatrixException;
import javax.vecmath.Vector3f;

import mchorse.mclib.utils.MatrixUtils;
import mchorse.mclib.utils.MatrixUtils.RotationOrder;
import mchorse.mclib.utils.MatrixUtils.Transformation;
import net.minecraft.world.entity.LivingEntity;

public class ApertureCamera extends BaseTracker
{
    private static final Matrix4f BUFFER = new Matrix4f();

    public static boolean enable = false;
    public static String tracking = "";

    public static boolean capturing = false;

    public static final Vector3f pos = new Vector3f();
    public static final Vector3f rot = new Vector3f();

    public static final Vector3f offsetPos = new Vector3f();
    public static final Vector3f offsetRot = new Vector3f();

    public interface ICapture
    {
        void capture(Matrix4f buffer);
    }

    public static ICapture captureHook;

    @Override
    public void track(LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks)
    {
        if (enable && tracking != null && !tracking.isEmpty() && tracking.equals(this.name))
        {
            if (captureHook == null)
            {
                return;
            }

            captureHook.capture(BUFFER);

            enable = false;

            extract(BUFFER);
        }
    }

    public static void extract(Matrix4f modelView)
    {
        Transformation transform = MatrixUtils.extractTransformations(null, modelView);
        pos.set(transform.getTranslation3f());

        try
        {
            transform.rotation.invert();
        }
        catch (SingularMatrixException e)
        {
            return;
        }

        Vector3f rotation = transform.getRotation(RotationOrder.YXZ, 1);

        if (rotation != null)
        {
            rot.set(rotation);

            if (transform.getScale(1).y < 0)
            {
                rot.z += 180;
            }
            else
            {
                rot.x *= -1;
                rot.z *= -1;
            }
        }
    }

    @Override
    public boolean equals(Object obj)
    {
        return obj instanceof ApertureCamera && super.equals(obj);
    }
}
