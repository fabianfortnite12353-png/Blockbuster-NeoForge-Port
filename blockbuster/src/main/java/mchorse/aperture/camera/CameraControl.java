package mchorse.aperture.camera;

import java.util.Objects;
import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.destination.AbstractDestination;
import mchorse.aperture.client.gui.GuiCameraEditor;
import mchorse.mclib.utils.Interpolations;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.GameType;

public class CameraControl
{
    /**
     * Currently rendered/editing camera profile
     */
    public CameraProfile currentProfile;

    private boolean prevRollMode;
    private float prevRoll;

    /**
     * Roll of the camera
     */
    public float roll = 0;

    public int lastCounter;
    public float lastRoll;
    public float lastFov;
    public CameraType lastPerspective = CameraType.FIRST_PERSON;
    public GameType lastGameMode = null;

    public static Runnable dirtyProfilesSaver;

    public void cache()
    {
        if (this.lastCounter == 0)
        {
            Minecraft mc = Minecraft.getInstance();

            this.lastGameMode = getGameMode();
            this.lastRoll = roll;

            if (mc != null && mc.options != null)
            {
                this.lastFov = mc.options.fov().get();
                this.lastPerspective = mc.options.getCameraType();
            }
        }

        this.lastCounter ++;
    }

    public void restore()
    {
        this.lastCounter --;

        if (this.lastCounter == 0)
        {
            Minecraft mc = Minecraft.getInstance();

            this.roll = this.lastRoll;

            if (mc != null && mc.options != null)
            {
                mc.options.fov().set((int) this.lastFov);
                mc.options.setCameraType(this.lastPerspective);
            }

            if (this.lastGameMode != null && this.lastGameMode != getGameMode() && mc != null && mc.player != null)
            {
                mc.player.connection.sendCommand("gamemode " + this.lastGameMode.getName());
            }

            this.lastRoll = this.lastFov = 0F;
        }
    }

    public CameraProfile getProfile(AbstractDestination destination)
    {
        GuiCameraEditor editor = ClientProxy.cameraEditor;

        if (editor == null)
        {
            return null;
        }

        for (CameraProfile profile : editor.profiles.profiles.list.getList())
        {
            if (Objects.equals(profile.getDestination(), destination))
            {
                return profile;
            }
        }

        return null;
    }

    public static GameType getGameMode()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null && mc.gameMode != null)
        {
            return mc.gameMode.getPlayerMode();
        }

        return null;
    }

    /**
     * Reset camera profiles
     */
    public void reset()
    {
        /* Saving dirty camera profiles */
        if (Aperture.profileAutoSave.get() && dirtyProfilesSaver != null)
        {
            dirtyProfilesSaver.run();
        }

        this.currentProfile = null;
        this.lastCounter = 0;
        this.lastRoll = this.lastFov = 0;
        this.lastGameMode = null;
    }

    /**
     * Add roll (it can be negative too)
     */
    public void setRoll(float value)
    {
        this.prevRollMode = false;

        ClientProxy.renderer.roll.reset(value);
        this.roll = value;
    }

    /**
     * Add roll (it can be negative too)
     */
    public void setRoll(float prevValue, float value)
    {
        this.prevRollMode = true;

        ClientProxy.renderer.roll.reset(value);
        this.prevRoll = prevValue;
        this.roll = value;
    }

    /**
     * Reset roll (set it back to 0)
     */
    public void resetRoll()
    {
        this.setRoll(0.0F);
    }

    /**
     * Set FOV
     */
    public void setFOV(float value)
    {
        Minecraft mc = Minecraft.getInstance();

        ClientProxy.renderer.fov.reset(value);

        if (mc != null && mc.options != null)
        {
            mc.options.fov().set((int) value);
        }
    }

    /**
     * Reset FOV to default value
     */
    public void resetFOV()
    {
        this.setFOV(70.0F);
    }

    /**
     * Set both roll and FOV at the same time
     */
    public void setRollAndFOV(float roll, float fov)
    {
        this.setRoll(roll);
        this.setFOV(fov);
    }

    public float getRoll(float partialTicks)
    {
        return this.prevRollMode ? Interpolations.lerp(this.prevRoll, this.roll, partialTicks) : this.roll;
    }
}
