package mchorse.aperture.camera.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import mchorse.aperture.Aperture;
import mchorse.mclib.utils.ICopy;
import mchorse.mclib.utils.Interpolations;
import net.minecraft.world.entity.player.Player;

public class RenderFrame implements ICopy<RenderFrame>
{
    public double x;
    public double y;
    public double z;
    public float yaw;
    public float pitch;
    public float roll;
    public float fov;
    public float pt;

    /**
     * Used only during recording
     */
    public int tick;

    public static IntSupplier currentRecordingTick = () -> 0;

    public static BooleanSupplier zooming = () -> false;

    public RenderFrame()
    {}

    public RenderFrame(Player player, float partialTicks)
    {
        this.fromPlayer(player, partialTicks);
    }

    public void position(double x, double y, double z)
    {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void angle(float yaw, float pitch, float roll, float fov)
    {
        this.yaw = yaw;
        this.pitch = pitch;
        this.roll = roll;
        this.fov = fov;
    }

    public void apply(Position pos)
    {
        pos.point.set(this.x, this.y, this.z);
        pos.angle.set(this.yaw, this.pitch, this.roll, this.fov);
    }

    public void fromPlayer(Player player, float partialTicks)
    {
        this.x = Interpolations.lerp(player.xo, player.getX(), partialTicks);
        this.y = Interpolations.lerp(player.yo, player.getY(), partialTicks);
        this.z = Interpolations.lerp(player.zo, player.getZ(), partialTicks);
        this.yaw = player.getYRot();
        this.pitch = player.getXRot();
        this.roll = Aperture.currentRoll.get();
        this.fov = Aperture.currentFov.get();
        this.pt = partialTicks;
        this.tick = currentRecordingTick.getAsInt();

        this.applyZoom();
    }

    public void applyZoom()
    {
        if (zooming.getAsBoolean())
        {
            this.fov *= 0.25F;
        }
    }

    @Override
    public RenderFrame copy()
    {
        RenderFrame frame = new RenderFrame();

        frame.copy(this);

        return frame;
    }

    @Override
    public void copy(RenderFrame origin)
    {
        this.position(origin.x, origin.y, origin.z);
        this.angle(origin.yaw, origin.pitch, origin.roll, origin.fov);
        this.pt = origin.pt;
    }

    public void fromJSON(JsonElement element)
    {
        if (element.isJsonArray() && element.getAsJsonArray().size() >= 8)
        {
            JsonArray array = element.getAsJsonArray();

            this.x = array.get(0).getAsDouble();
            this.y = array.get(1).getAsDouble();
            this.z = array.get(2).getAsDouble();
            this.yaw = array.get(3).getAsFloat();
            this.pitch = array.get(4).getAsFloat();
            this.roll = array.get(5).getAsFloat();
            this.fov = array.get(6).getAsFloat();
            this.pt = array.get(7).getAsFloat();
        }
        else if (element.isJsonObject())
        {
            JsonObject object = element.getAsJsonObject();

            this.x = object.get("x").getAsDouble();
            this.y = object.get("y").getAsDouble();
            this.z = object.get("z").getAsDouble();
            this.yaw = object.get("yaw").getAsFloat();
            this.pitch = object.get("pitch").getAsFloat();
            this.roll = object.get("roll").getAsFloat();
            this.fov = object.get("fov").getAsFloat();
            this.pt = object.get("pt").getAsFloat();
        }
    }

    public JsonArray toJSON()
    {
        JsonArray array = new JsonArray();

        array.add(this.x);
        array.add(this.y);
        array.add(this.z);
        array.add(this.yaw);
        array.add(this.pitch);
        array.add(this.roll);
        array.add(this.fov);
        array.add(this.pt);

        return array;
    }
}
