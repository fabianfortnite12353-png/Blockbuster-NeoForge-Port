package mchorse.blockbuster.client.model;

import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import net.minecraft.client.Minecraft;

public final class LimbGeometryCache
{
    /** System property that seeds {@link #enabled} at class load. */
    public static final String FLAG_PROPERTY = "blockbuster.render.vbo_cache";

    private static boolean enabled = Boolean.getBoolean(FLAG_PROPERTY);

    private static final Map<ModelCustomRenderer, CachedLimb> CACHE = new IdentityHashMap<ModelCustomRenderer, CachedLimb>();

    private static int bakeCount;

    private static Executor renderThread = defaultRenderThread();

    private LimbGeometryCache()
    {
    }

    public static boolean isEnabled()
    {
        return enabled;
    }

    public static void setEnabled(boolean value)
    {
        enabled = value;
    }

    public static void setRenderThread(Executor executor)
    {
        renderThread = executor == null ? defaultRenderThread() : executor;
    }

    /** Number of live cache entries (test/debug visibility). */
    public static int size()
    {
        return CACHE.size();
    }

    /** Total number of bakes performed since load (invalidation instrumentation). */
    public static int bakeCount()
    {
        return bakeCount;
    }

    /** Reset the bake counter (test instrumentation only). */
    public static void resetBakeCount()
    {
        bakeCount = 0;
    }

    public static boolean isCacheable(ModelCustomRenderer renderer)
    {
        if (renderer == null || renderer.getClass() != ModelCustomRenderer.class)
        {
            return false;
        }

        return renderer.limb == null || !renderer.limb.is3D;
    }

    public static CachedLimb get(ModelCustomRenderer renderer)
    {
        CachedLimb cached = CACHE.get(renderer);

        if (cached == null)
        {
            cached = bake(renderer);
            CACHE.put(renderer, cached);
        }

        return cached;
    }

    private static CachedLimb bake(ModelCustomRenderer renderer)
    {
        if (!renderer.compiled)
        {
            renderer.bake();
        }

        float[][][] source = renderer.baked;
        float[][][] copy = new float[source.length][][];

        for (int i = 0; i < source.length; i++)
        {
            float[][] box = source[i];
            float[][] boxCopy = new float[box.length][];

            for (int j = 0; j < box.length; j++)
            {
                boxCopy[j] = box[j].clone();
            }

            copy[i] = boxCopy;
        }

        bakeCount++;

        return new CachedLimb(copy);
    }

    public static void emit(ModelCustomRenderer renderer, PoseStack matrices, VertexConsumer consumer, float scale, float r, float g, float b, float a, int light, int overlay)
    {
        CachedLimb cached = get(renderer);

        PoseStack.Pose entry = matrices.last();
        Matrix4f pose = entry.pose();

        for (float[][] box : cached.geometry)
        {
            for (float[] v : box)
            {
                consumer.addVertex(pose, v[0] * scale, v[1] * scale, v[2] * scale)
                    .setColor(r, g, b, a)
                    .setUv(v[3], v[4])
                    .setOverlay(overlay)
                    .setLight(light)
                    .setNormal(entry, v[5], v[6], v[7]);
            }
        }
    }

    public static void invalidate(ModelCustomRenderer renderer)
    {
        CachedLimb cached = CACHE.remove(renderer);

        if (cached != null)
        {
            cached.dispose(renderThread);
        }
    }

    public static void clearByModel(ModelCustom model)
    {
        if (model == null || model.limbs == null)
        {
            return;
        }

        for (ModelCustomRenderer renderer : model.limbs)
        {
            invalidate(renderer);
        }
    }

    public static void clear()
    {
        for (CachedLimb cached : CACHE.values())
        {
            cached.dispose(renderThread);
        }

        CACHE.clear();
    }

    private static Executor defaultRenderThread()
    {
        return task ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null)
            {
                mc.execute(task);
            }
            else
            {
                task.run();
            }
        };
    }

    public static final class CachedLimb
    {
        /** Local baked geometry: {@code [box][vertex][x,y,z,u,v,nx,ny,nz]}. */
        public final float[][][] geometry;

        private AutoCloseable gpuResource;

        CachedLimb(float[][][] geometry)
        {
            this.geometry = geometry;
        }

        public void setGpuResource(AutoCloseable resource, Executor renderThread)
        {
            if (this.gpuResource != null && this.gpuResource != resource)
            {
                dispose(this.gpuResource, renderThread);
            }

            this.gpuResource = resource;
        }

        public boolean hasGpuResource()
        {
            return this.gpuResource != null;
        }

        int vertexCount()
        {
            int count = 0;

            for (float[][] box : this.geometry)
            {
                count += box.length;
            }

            return count;
        }

        void dispose(Executor renderThread)
        {
            AutoCloseable resource = this.gpuResource;
            this.gpuResource = null;

            if (resource != null)
            {
                dispose(resource, renderThread);
            }
        }

        private static void dispose(AutoCloseable resource, Executor renderThread)
        {
            renderThread.execute(() ->
            {
                try
                {
                    resource.close();
                }
                catch (Exception e)
                {
                    /* GPU free failures must never crash the render loop. */
                }
            });
        }
    }
}
