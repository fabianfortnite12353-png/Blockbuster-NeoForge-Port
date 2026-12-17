package mchorse.aperture.camera;

import com.mojang.authlib.GameProfile;
import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

public class CameraOutside
{
    public boolean active;
    public RemotePlayer camera;

    public void start()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.level == null || mc.player == null)
        {
            return;
        }

        this.camera = new RemotePlayer(mc.level, new GameProfile(UUID.randomUUID(), "Camera"));
        this.camera.moveTo(mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getYRot(), mc.player.getXRot());

        mc.setCameraEntity(this.camera);

        this.active = true;
    }

    public void stop()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null)
        {
            if (this.camera != null)
            {
                this.camera.discard();
            }

            mc.setCameraEntity(mc.player);
        }

        this.camera = null;
        this.active = false;
    }

    public void onFrame()
    {
        if (!this.active || this.camera == null)
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc != null && mc.getCameraEntity() != this.camera)
        {
            mc.setCameraEntity(this.camera);
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static Vec3 skyColorPosition(Vec3 cameraPos)
    {
        Minecraft mc = Minecraft.getInstance();
        CameraRunner runner = ClientProxy.runner;

        if (mc == null || mc.player == null || runner == null)
        {
            return cameraPos;
        }

        return skyFollowsPlayer(runner.outside.active, Aperture.outsideSky.get())
            ? mc.player.position()
            : cameraPos;
    }

    public static boolean skyFollowsPlayer(boolean outsideActive, boolean skyFromCamera)
    {
        return outsideActive && !skyFromCamera;
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static boolean hidesPlayer(Player player)
    {
        Minecraft mc = Minecraft.getInstance();
        CameraRunner runner = ClientProxy.runner;

        return shouldHidePlayer(
            runner != null && runner.outside.active,
            Aperture.outsideHidePlayer.get(),
            mc != null && player != null && player == mc.player);
    }

    public static boolean shouldHidePlayer(boolean outsideActive, boolean hidePlayer, boolean localPlayer)
    {
        return outsideActive && hidePlayer && localPlayer;
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static boolean showsLocalPlayer()
    {
        CameraRunner runner = ClientProxy.runner;

        return runner != null && runner.outside.active && !Aperture.outsideHidePlayer.get();
    }

    public static boolean forcesLocalPlayer(boolean outsideActive, boolean hidePlayer)
    {
        return outsideActive && !hidePlayer;
    }

    public static boolean drawsLocalPlayer(boolean outsideActive, boolean hidePlayer, boolean thirdPerson, boolean focusedSleeping)
    {
        boolean focusedIsPlayer = !outsideActive;

        boolean notTheFirstPersonSkip = !focusedIsPlayer || thirdPerson || focusedSleeping;
        boolean clientPlayerClause = focusedIsPlayer || forcesLocalPlayer(outsideActive, hidePlayer);

        return notTheFirstPersonSkip && clientPlayerClause;
    }
}
