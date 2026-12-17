package mchorse.blockbuster.api;

import com.google.common.base.MoreObjects;

import mchorse.mclib.utils.Interpolation;
import mchorse.mclib.utils.MatrixUtils;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import javax.vecmath.Vector4f;

public class ModelTransform
{
    /**
     * Default model transform. Please don't modify its values.
     */
    public static final ModelTransform DEFAULT = new ModelTransform();

    public float[] translate = new float[] {0, 0, 0};
    public float[] scale = new float[] {1, 1, 1};
    public float[] rotate = new float[] {0, 0, 0};

    public void addTranslation(double x, double y, double z, boolean local)
    {
        Vector4f trans = new Vector4f((float) x, (float) y, (float) z, 1);

        if (local)
        {
            float rotX = (float) Math.toRadians(this.rotate[0]);
            float rotY = (float) Math.toRadians(this.rotate[1]);
            float rotZ = (float) Math.toRadians(this.rotate[2]);

            MatrixUtils.getRotationMatrix(rotX, rotY, rotZ, MatrixUtils.RotationOrder.XYZ).transform(trans);
        }

        this.translate[0] += trans.x;
        this.translate[1] += trans.y;
        this.translate[2] += trans.z;
    }

    public static boolean equalFloatArray(float[] a, float[] b)
    {
        if (a.length != b.length)
        {
            return false;
        }

        for (int i = 0; i < a.length; i++)
        {
            if (Math.abs(a[i] - b[i]) > 0.0001F)
            {
                return false;
            }
        }

        return true;
    }

    public boolean isDefault()
    {
        return this.equals(DEFAULT);
    }

    public float getFixed()
    {
        return 0F;
    }

    public void copy(ModelTransform transform)
    {
        for (int i = 0; i < 3; i++)
            this.translate[i] = transform.translate[i];
        for (int i = 0; i < 3; i++)
            this.scale[i] = transform.scale[i];
        for (int i = 0; i < 3; i++)
            this.rotate[i] = transform.rotate[i];
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof ModelTransform)
        {
            ModelTransform transform = (ModelTransform) obj;

            return equalFloatArray(this.translate, transform.translate) && equalFloatArray(this.rotate, transform.rotate) && equalFloatArray(this.scale, transform.scale);
        }

        return super.equals(obj);
    }

    /**
     * Clone a model transform
     */
    @Override
    public ModelTransform clone()
    {
        ModelTransform b = new ModelTransform();

        b.translate = new float[] {this.translate[0], this.translate[1], this.translate[2]};
        b.rotate = new float[] {this.rotate[0], this.rotate[1], this.rotate[2]};
        b.scale = new float[] {this.scale[0], this.scale[1], this.scale[2]};

        return b;
    }

    public void fromNBT(CompoundTag tag)
    {
        if (tag.contains("P", Tag.TAG_LIST)) NBTUtils.readFloatList(tag.getList("P", 5), this.translate);
        if (tag.contains("S", Tag.TAG_LIST)) NBTUtils.readFloatList(tag.getList("S", 5), this.scale);
        if (tag.contains("R", Tag.TAG_LIST)) NBTUtils.readFloatList(tag.getList("R", 5), this.rotate);
    }

    public CompoundTag toNBT()
    {
        CompoundTag tag = new CompoundTag();

        if (!this.isDefault())
        {
            if (!equalFloatArray(DEFAULT.translate, this.translate)) tag.put("P", NBTUtils.writeFloatList(new ListTag(), this.translate));
            if (!equalFloatArray(DEFAULT.scale, this.scale)) tag.put("S", NBTUtils.writeFloatList(new ListTag(), this.scale));
            if (!equalFloatArray(DEFAULT.rotate, this.rotate)) tag.put("R", NBTUtils.writeFloatList(new ListTag(), this.rotate));
        }

        return tag;
    }

    @Override
    public String toString()
    {
        return MoreObjects.toStringHelper(this).add("translate", this.translate).add("scale", this.scale).add("rotate", this.rotate).toString();
    }

    public void interpolate(ModelTransform a, ModelTransform b, float x, Interpolation interp)
    {
        for (int i = 0; i < this.translate.length; i++)
        {
            this.translate[i] = interp.interpolate(a.translate[i], b.translate[i], x);
            this.scale[i] = interp.interpolate(a.scale[i], b.scale[i], x);
            this.rotate[i] = interp.interpolate(a.rotate[i], b.rotate[i], x);
        }
    }
}
