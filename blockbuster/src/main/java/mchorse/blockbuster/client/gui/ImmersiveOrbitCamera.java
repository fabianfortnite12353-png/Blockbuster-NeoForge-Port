package mchorse.blockbuster.client.gui;

import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class ImmersiveOrbitCamera
{
    private static final float PI = 3.1415927F;

    public static final double Y_FLOOR = -64.0;

    /** Extra pull-back nudge always added to the orbit Z. */
    public static final float Z_NUDGE = -0.05F;

    private ImmersiveOrbitCamera()
    {}

    /**
     * Computed world-camera placement for one immersive frame.
     */
    public static final class Result
    {
        public final double x;
        public final double y;
        public final double z;
        public final float yaw;
        public final float pitch;

        public Result(double x, double y, double z, float yaw, float pitch)
        {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }

        public void applyTo(Player camera)
        {
            if (camera == null)
            {
                return;
            }

            camera.absMoveTo(this.x, this.y, this.z, this.yaw, this.pitch);
            camera.moveTo(this.x, this.y, this.z, this.yaw, this.pitch);
            camera.setDeltaMovement(Vec3.ZERO);
        }
    }

    public static float clampPitch(float pitch)
    {
        if (pitch < -90F)
        {
            return -90F;
        }

        if (pitch > 90F)
        {
            return 90F;
        }

        return pitch;
    }

    public static Result compute(
        float rendererPosX, float rendererPosY, float rendererPosZ,
        float yaw, float pitch, float scale, boolean flight,
        double targetPosX, double targetPosY, double targetPosZ,
        float targetYaw, float eyeHeight)
    {
        float clampedPitch = clampPitch(pitch);

        /* vec = (0, 0, (flight ? 0 : -scale) - 0.05) */
        float vx = 0F;
        float vy = 0F;
        float vz = (flight ? 0F : -scale) + Z_NUDGE;

        /* mat.rotX(pitch); mat.transform(vec) */
        {
            float a = clampedPitch / 180.0F * PI;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            float ny = cos * vy - sin * vz;
            float nz = sin * vy + cos * vz;
            vy = ny;
            vz = nz;
        }

        /* mat.rotY(180 - yaw); mat.transform(vec) */
        {
            float a = (180.0F - yaw) / 180.0F * PI;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            float nx = cos * vx + sin * vz;
            float nz = -sin * vx + cos * vz;
            vx = nx;
            vz = nz;
        }

        /* temp = renderer.pos + vec */
        float tx = rendererPosX + vx;
        float ty = rendererPosY + vy;
        float tz = rendererPosZ + vz;

        /* mat.rotY(-targetYaw); mat.transform(temp) */
        {
            float a = -targetYaw / 180.0F * PI;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            float nx = cos * tx + sin * tz;
            float nz = -sin * tx + cos * tz;
            tx = nx;
            tz = nz;
        }

        /* temp += target.pos */
        double wx = tx + targetPosX;
        double wy = ty + targetPosY;
        double wz = tz + targetPosZ;

        double camY = Math.max(wy - eyeHeight, Y_FLOOR);
        float camYaw = yaw + targetYaw + 180F;

        return new Result(wx, camY, wz, camYaw, clampedPitch);
    }

    public static float clampRendererPitch(GuiModelRenderer renderer)
    {
        if (renderer == null)
        {
            return 0F;
        }

        return renderer.pitch = clampPitch(renderer.pitch);
    }

    public static Result compute(GuiModelRenderer renderer, LivingEntity target, float eyeHeight)
    {
        if (renderer == null || target == null)
        {
            return null;
        }

        clampRendererPitch(renderer);

        return compute(
            renderer.pos.x, renderer.pos.y, renderer.pos.z,
            renderer.yaw, renderer.pitch, renderer.scale, renderer.flight,
            target.getX(), target.getY(), target.getZ(),
            target.getYRot(), eyeHeight);
    }

    public static final float SNEAKING_EYE_HEIGHT = 1.54F;

    public static float cameraEyeHeight(Player camera)
    {
        return camera.isCrouching() ? SNEAKING_EYE_HEIGHT : camera.getEyeHeight();
    }

    public static Result place(GuiModelRenderer renderer, LivingEntity target, Player camera)
    {
        if (camera == null)
        {
            return null;
        }

        Result result = compute(renderer, target, cameraEyeHeight(camera));

        if (result != null)
        {
            result.applyTo(camera);
        }

        return result;
    }
}
