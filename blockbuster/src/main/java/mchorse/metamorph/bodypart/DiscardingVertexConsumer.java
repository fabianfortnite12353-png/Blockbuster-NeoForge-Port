package mchorse.metamorph.bodypart;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class DiscardingVertexConsumer implements VertexConsumer
{
    public static final DiscardingVertexConsumer INSTANCE = new DiscardingVertexConsumer();

    private DiscardingVertexConsumer()
    {
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z)
    {
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha)
    {
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v)
    {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v)
    {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v)
    {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z)
    {
        return this;
    }
}
