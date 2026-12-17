package mchorse.vanilla_pack.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import net.minecraft.resources.ResourceLocation;

public class CachedExtrusion
{
    public static final int FLOATS_PER_VERTEX = 3 + 3 + 2;

    public static final int VERTICES_PER_FACE = 4;

    public final ResourceLocation texture;

    private float[] data;
    private int vertices;

    public CachedExtrusion(ResourceLocation texture, int w, int h)
    {
        this.texture = texture;

        int faces = Math.max(1, w * h);

        this.data = new float[faces * VERTICES_PER_FACE * FLOATS_PER_VERTEX];
    }

    public void addVertex(float x, float y, float z, float nx, float ny, float nz, float u, float v)
    {
        int offset = this.vertices * FLOATS_PER_VERTEX;

        if (offset + FLOATS_PER_VERTEX > this.data.length)
        {
            this.data = Arrays.copyOf(this.data, Math.max(this.data.length * 2, offset + FLOATS_PER_VERTEX));
        }

        this.data[offset] = x;
        this.data[offset + 1] = y;
        this.data[offset + 2] = z;

        this.data[offset + 3] = nx;
        this.data[offset + 4] = ny;
        this.data[offset + 5] = nz;

        this.data[offset + 6] = u;
        this.data[offset + 7] = v;

        this.vertices += 1;
    }

    public void flush()
    {
        int used = this.vertices * FLOATS_PER_VERTEX;

        if (used != this.data.length)
        {
            this.data = Arrays.copyOf(this.data, used);
        }
    }

    public int getVertexCount()
    {
        return this.vertices;
    }

    public boolean isEmpty()
    {
        return this.vertices == 0;
    }

    public float[] getVertex(int index)
    {
        if (index < 0 || index >= this.vertices)
        {
            throw new IndexOutOfBoundsException("No vertex " + index + " in an extrusion of " + this.vertices);
        }

        return Arrays.copyOfRange(this.data, index * FLOATS_PER_VERTEX, (index + 1) * FLOATS_PER_VERTEX);
    }

    public void emit(VertexConsumer consumer, PoseStack.Pose entry, int light, int overlay, float r, float g, float b, float a)
    {
        this.emit(consumer, entry, light, overlay, r, g, b, a, null);
    }

    public void emit(VertexConsumer consumer, PoseStack.Pose entry, int light, int overlay, float r, float g, float b, float a, IUVTransform uv)
    {
        if (consumer == null || entry == null)
        {
            return;
        }

        float[] texture = uv == null ? null : new float[2];

        for (int i = 0; i < this.vertices; i++)
        {
            int offset = i * FLOATS_PER_VERTEX;
            float u = this.data[offset + 6];
            float v = this.data[offset + 7];

            if (uv != null)
            {
                uv.transform(u, v, texture);

                u = texture[0];
                v = texture[1];
            }

            consumer.addVertex(entry.pose(), this.data[offset], this.data[offset + 1], this.data[offset + 2])
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(entry, this.data[offset + 3], this.data[offset + 4], this.data[offset + 5]);
        }
    }

    /** See {@link #emit(VertexConsumer, PoseStack.Pose, int, int, float, float, float, float, IUVTransform)}. */
    public interface IUVTransform
    {
        /** Writes the transformed {@code (u, v)} into {@code out}. */
        void transform(float u, float v, float[] out);
    }
}
