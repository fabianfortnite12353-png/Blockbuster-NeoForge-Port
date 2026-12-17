package mchorse.blockbuster.client.gui.dashboard.panels.model_editor.utils;

import javax.vecmath.Matrix4d;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector3f;

import mchorse.blockbuster.api.ModelTransform;
import mchorse.mclib.utils.Interpolations;
import mchorse.mclib.utils.MatrixUtils;

public final class ModelEditorMath
{
    private ModelEditorMath()
    {}

    public enum LimbKind
    {
        VANILLA, OBJ, VOX, NONE
    }

    public static void fixLimbPosition(ModelTransform transform, int[] size, boolean legacyObj, LimbKind kind, float lastAnchorX, float lastAnchorY, float lastAnchorZ, float x, float y, float z)
    {
        Matrix4f mat = new Matrix4f();
        mat.setIdentity();
        mat.m03 = transform.translate[0];
        mat.m13 = transform.translate[1];
        mat.m23 = transform.translate[2];

        Matrix4f mat2 = new Matrix4f();
        mat2.rotZ((float) Math.toRadians(transform.rotate[2]));
        mat.mul(mat2);
        mat2.rotY((float) Math.toRadians(transform.rotate[1]));
        mat.mul(mat2);
        mat2.rotX((float) Math.toRadians(transform.rotate[0]));
        mat.mul(mat2);

        mat2.setIdentity();
        mat2.m00 = transform.scale[0];
        mat2.m11 = transform.scale[1];
        mat2.m22 = transform.scale[2];
        mat.mul(mat2);

        if (kind != LimbKind.VANILLA)
        {
            if (kind == LimbKind.OBJ)
            {
                mat2.setIdentity();
                mat2.m00 = legacyObj ? 16 : -16;
                mat2.m11 = 16;
                mat2.m22 = 16;
                mat.mul(mat2);
            }

            mat2.setIdentity();
            mat2.m03 = x - lastAnchorX;
            mat2.m13 = y - lastAnchorY;
            mat2.m23 = lastAnchorZ - z;
            mat.mul(mat2);
        }
        else
        {
            mat2.setIdentity();
            mat2.m00 = size[0];
            mat2.m11 = size[1];
            mat2.m22 = size[2];
            mat.mul(mat2);

            mat2.setIdentity();
            mat2.m03 = lastAnchorX - x;
            mat2.m13 = lastAnchorY - y;
            mat2.m23 = lastAnchorZ - z;
            mat.mul(mat2);
        }

        transform.translate[0] = mat.m03;
        transform.translate[1] = mat.m13;
        transform.translate[2] = mat.m23;
    }

    /** Result of {@link #computeParentCorrection}. */
    public static final class ParentCorrection
    {
        public final float[] translate;
        public final float[] rotate;
        public final float[] scale;

        public ParentCorrection(float[] translate, float[] rotate, float[] scale)
        {
            this.translate = translate;
            this.rotate = rotate;
            this.scale = scale;
        }
    }

    public static ParentCorrection computeParentCorrection(Matrix4d limbWorld, Matrix4d newParentWorld, Matrix4d modelMatrix, Matrix4d limbModelView)
    {
        Matrix4d diff;

        if (newParentWorld != null)
        {
            diff = new Matrix4d(newParentWorld);
            diff.invert();
            diff.mul(limbWorld);
        }
        else
        {
            diff = new Matrix4d(modelMatrix);
            diff.invert();
            diff.mul(limbModelView);
            diff.m13 -= 24 / 16F;
        }

        MatrixUtils.Transformation correction = MatrixUtils.getTransformation(diff);

        correction.rotation.transpose();

        Vector3f trans = correction.getTranslation3f();
        Vector3f rot = correction.getRotation(MatrixUtils.RotationOrder.XYZ);
        Vector3f scale = correction.getScale();

        trans.scale(16);

        return new ParentCorrection(
            new float[] {trans.x, -trans.y, -trans.z},
            new float[] {rot.x, -rot.y, -rot.z},
            new float[] {scale.x, scale.y, scale.z});
    }

    public static float[] anchorMoveTranslate(float[] origin)
    {
        return new float[] {-origin[0] * 16, origin[1] * 16, -origin[2] * 16};
    }

    public static float[] anchorLerpOrigin(Vector3f min, Vector3f max, Vector3f anchor)
    {
        return new float[] {
            Interpolations.lerp(min.x, max.x, anchor.x),
            Interpolations.lerp(min.y, max.y, anchor.y),
            Interpolations.lerp(min.z, max.z, anchor.z)
        };
    }
}
