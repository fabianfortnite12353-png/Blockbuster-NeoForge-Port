package mchorse.blockbuster_pack.morphs;

import mchorse.mclib.utils.Interpolations;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector4f;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SnowstormMorph extends AbstractMorph
{
    public static ISnowstormClient CLIENT;

    private static Matrix4f matrix;

    private static Vector4f vector;

    public String scheme = "";
    public Map<String, String> variables = new HashMap<String, String>();

    public Object emitters;

    public static Matrix4f getMatrix()
    {
        if (matrix == null)
        {
            matrix = new Matrix4f();
        }

        return matrix;
    }

    public static Vector4f getVector()
    {
        if (vector == null)
        {
            vector = new Vector4f();
        }

        return vector;
    }

    public static Vector4f calculateGlobal(Matrix4f matrix, LivingEntity entity, float x, float y, float z, float partial)
    {
        Vector4f vector4f = getVector();

        vector4f.set(x, y, z, 1);
        matrix.transform(vector4f);
        vector4f.add(new Vector4f(
            (float) Interpolations.lerp(entity.xo, entity.getX(), partial),
            (float) Interpolations.lerp(entity.yo, entity.getY(), partial),
            (float) Interpolations.lerp(entity.zo, entity.getZ(), partial),
            (float) 0
        ));

        return vector4f;
    }

    public SnowstormMorph()
    {
        super();
        this.name = "snowstorm";
    }

    public void replaceVariable(String name, String expression)
    {
        this.variables.put(name, expression);

        if (CLIENT != null)
        {
            CLIENT.replaceVariable(this, name, expression);
        }
    }

    public void setScheme(String key)
    {
        this.scheme = key;

        if (CLIENT != null)
        {
            CLIENT.setScheme(this, key);
        }
    }

    @Override
    protected String getSubclassDisplayName()
    {
        return CLIENT != null ? CLIENT.getSubclassDisplayName(this) : this.name;
    }

    @Override
    public void update(LivingEntity target)
    {
        super.update(target);

        if (target.level().isClientSide() && CLIENT != null)
        {
            CLIENT.update(this);
        }
    }

    @Override
    public AbstractMorph create()
    {
        return new SnowstormMorph();
    }

    @Override
    public void copy(AbstractMorph from)
    {
        super.copy(from);

        if (from instanceof SnowstormMorph)
        {
            SnowstormMorph morph = (SnowstormMorph) from;

            this.setScheme(morph.scheme);
            this.variables.putAll(morph.variables);
        }
    }

    @Override
    public float getWidth(LivingEntity entityLivingBase)
    {
        return 0.6F;
    }

    @Override
    public float getHeight(LivingEntity entityLivingBase)
    {
        return 1.8F;
    }

    @Override
    public boolean equals(Object obj)
    {
        boolean result = super.equals(obj);

        if (obj instanceof SnowstormMorph)
        {
            SnowstormMorph morph = (SnowstormMorph) obj;

            result = result && Objects.equals(this.scheme, morph.scheme);
            result = result && Objects.equals(this.variables, morph.variables);
        }

        return result;
    }

    @Override
    public boolean useTargetDefault()
    {
        return true;
    }

    @Override
    public boolean canMerge(AbstractMorph morph)
    {
        if (morph instanceof SnowstormMorph)
        {
            SnowstormMorph snow = (SnowstormMorph) morph;

            this.mergeBasic(morph);

            this.variables = snow.variables;

            if (CLIENT != null)
            {
                CLIENT.merge(this, snow.scheme);
            }

            return true;
        }

        return super.canMerge(morph);
    }

    @Override
    public void reset()
    {
        super.reset();

        this.scheme = "";
        this.variables.clear();
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        if (tag.contains("Vars"))
        {
            CompoundTag vars = tag.getCompound("Vars");

            for (String key : vars.getAllKeys())
            {
                this.variables.put(key, vars.getString(key));
            }
        }

        if (tag.contains("Scheme"))
        {
            this.setScheme(tag.getString("Scheme"));
        }
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        if (!this.variables.isEmpty())
        {
            CompoundTag vars = new CompoundTag();

            for (Map.Entry<String, String> entry : this.variables.entrySet())
            {
                vars.putString(entry.getKey(), entry.getValue());
            }

            tag.put("Vars", vars);
        }

        tag.putString("Scheme", this.scheme);
    }
}
