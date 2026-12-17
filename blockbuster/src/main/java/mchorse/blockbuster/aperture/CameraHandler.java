package mchorse.blockbuster.aperture;

import mchorse.aperture.camera.CameraAPI;
import mchorse.aperture.camera.minema.MinemaIntegration;
import mchorse.blockbuster.recording.scene.SceneLocation;
import mchorse.mclib.config.ConfigBuilder;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.utils.resources.RLUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class CameraHandler
{
    public static int tick = 0;

    public static ValueBoolean reload;

    /** Whether actions should be played back also. */
    public static ValueBoolean actions;

    /** Whether the scene should be stopped when exiting the camera editor GUI. */
    public static ValueBoolean stopScene;

    /* Client-installed seams (default sentinels preserved). */

    public static Supplier<Float> rollGetter = () -> 0F;

    public static RollSetter rollSetter = (prevRoll, roll) -> {};

    public static RollPartialGetter rollPartialGetter = (partialTicks) -> 0F;

    public static Runnable rollResetter = () -> {};

    public static IntSupplier offsetGetter = () -> -1;

    public static Runnable outsideAttacher = () -> {};

    public static Runnable outsideDetacher = () -> {};

    public static Runnable screenCloser = () -> {};

    public static Runnable playerPositionUpdater = () -> {};

    public static Consumer<Object> recordPanelMover = (panel) -> {};

    public static BiConsumer<SceneLocation, List<String>> playbackScreenOpener = (location, scenes) -> {};

    public static Runnable cameraEditorOpener = () -> {};

    public interface RollSetter
    {
        void setRoll(float prevRoll, float roll);
    }

    public interface RollPartialGetter
    {
        float getRoll(float partialTicks);
    }

    public static boolean isApertureLoaded()
    {
        return true;
    }

    public static boolean isMinemaAvailable()
    {
        return MinemaIntegration.isAvailable();
    }

    public static boolean isApertureAndMinemaLoaded()
    {
        return isApertureLoaded() && isMinemaAvailable();
    }

    public static void registerConfig(ConfigBuilder builder)
    {
        builder.category("aperture");
        reload = builder.getBoolean("reload", true);
        actions = builder.getBoolean("actions", true);
        stopScene = builder.getBoolean("stop_scene", false);

        builder.getCategory().clientSide().invisible();
    }

    public static BooleanSupplier cameraEditorOpen = () -> false;

    public static boolean isCameraEditorOpen()
    {
        return cameraEditorOpen.getAsBoolean();
    }

    public static SceneLocation location;

    public static Supplier<SceneLocation> heldPlaybackLocation = () -> null;

    public static SceneLocation get()
    {
        SceneLocation held = heldPlaybackLocation.get();

        return held == null ? location : held;
    }

    public static boolean canSync()
    {
        return get() != null;
    }

    public static float getRoll()
    {
        return rollGetter.get();
    }

    public static float getRoll(float partialTicks)
    {
        return rollPartialGetter.getRoll(partialTicks);
    }

    public static void setRoll(float prevRoll, float roll)
    {
        rollSetter.setRoll(prevRoll, roll);
    }

    public static void resetRoll()
    {
        rollResetter.run();
    }

    public static int getOffset()
    {
        return offsetGetter.getAsInt();
    }

    public static void attachOutside()
    {
        outsideAttacher.run();
    }

    public static void detachOutside()
    {
        outsideDetacher.run();
    }

    public static void closeScreenOrCameraEditor()
    {
        screenCloser.run();
    }

    public static void updatePlayerPosition()
    {
        playerPositionUpdater.run();
    }

    public static void moveRecordPanel(Object panel)
    {
        recordPanelMover.accept(panel);
    }

    public static void attach(SceneLocation location, List<String> scenes)
    {
        playbackScreenOpener.accept(location, scenes);
    }

    public static void openCameraEditor()
    {
        cameraEditorOpener.run();
    }

    public static int getModeFromNBT(CompoundTag tag)
    {
        if (tag.contains("CameraPlay"))
        {
            return 1;
        }
        else if (tag.contains("CameraProfile"))
        {
            return 2;
        }

        return 0;
    }

    public static void handlePlaybackItem(Player player, CompoundTag tag)
    {
        /* To allow actors using the playback item without a crash */
        if (player instanceof ServerPlayer serverPlayer)
        {
            if (tag.contains("CameraPlay"))
            {
                CameraAPI.playCurrentProfile(serverPlayer);
            }
            else if (tag.contains("CameraProfile"))
            {
                CameraAPI.playCameraProfile(serverPlayer,
                    RLUtils.create(tag.getString("CameraProfile")));
            }
        }
    }
}
