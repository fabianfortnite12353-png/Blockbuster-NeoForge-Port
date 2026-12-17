package mchorse.blockbuster_pack.morphs.structure;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mchorse.blockbuster.fabric.EnvType;
import mchorse.blockbuster.fabric.Environment;

@Environment(EnvType.CLIENT)
public class MatrixVertexConsumer implements VertexConsumer
{
    private final VertexConsumer delegate;
    private final PoseStack.Pose entry;

    public MatrixVertexConsumer(VertexConsumer delegate, PoseStack.Pose entry)
    {
        this.delegate = delegate;
        this.entry = entry;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z)
    {
        this.delegate.addVertex(this.entry.pose(), x, y, z);

        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha)
    {
        this.delegate.setColor(red, green, blue, alpha);

        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v)
    {
        this.delegate.setUv(u, v);

        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v)
    {
        this.delegate.setUv1(u, v);

        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v)
    {
        this.delegate.setUv2(u, v);

        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z)
    {
        this.delegate.setNormal(this.entry, x, y, z);

        return this;
    }
}
