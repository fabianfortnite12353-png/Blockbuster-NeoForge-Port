package mchorse.blockbuster.client.gui;

import java.util.function.Consumer;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.utils.LegacyKeyCodes;
import mchorse.mclib.utils.EntityUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.GameType;

public class ImmersiveEditorLogic<T>
{
    public static final String CATEGORY_KEY = "blockbuster.gui.immersive_editor.keys.category";
    public static final String TOGGLE_OUTER_PANEL_KEY = "blockbuster.gui.immersive_editor.keys.toggle_outer_panel";
    public static final String HIDE_OUTER_PANEL_KEY = "blockbuster.gui.immersive_editor.hide_outer_panel";

    public static final int TOGGLE_OUTER_PANEL_KEYCODE = LegacyKeyCodes.KEY_F1;

    public static final int FIRST_PERSON = 0;

    public Screen lastScreen;
    public int lastTPS;
    public GameType lastMode;

    public double lastPosX;
    public double lastPosY;
    public double lastPosZ;
    public float lastRotPitch;
    public float lastRotYaw;

    /** The screen that owns this state machine (passed to {@link #onClose}). */
    public T owner;

    public Consumer<T> onClose;

    public ImmersiveEditorLogic()
    {}

    public ImmersiveEditorLogic(T owner)
    {
        this.owner = owner;
    }

    public void show(Screen previousScreen, int thirdPersonView, GameType gameMode,
        double posX, double posY, double posZ, float rotPitch, float rotYaw)
    {
        this.lastScreen = previousScreen;
        this.lastTPS = thirdPersonView;
        this.lastMode = gameMode;
        this.lastPosX = posX;
        this.lastPosY = posY;
        this.lastPosZ = posZ;
        this.lastRotPitch = rotPitch;
        this.lastRotYaw = rotYaw;
    }

    public void show(Minecraft mc, Screen previousScreen)
    {
        int tps = mc != null && mc.options != null ? thirdPersonView(mc.options.getCameraType()) : FIRST_PERSON;
        GameType mode = EntityUtils.getGameMode();
        LocalPlayer player = mc == null ? null : mc.player;

        if (player == null)
        {
            this.show(previousScreen, tps, mode, 0, 0, 0, 0F, 0F);
        }
        else
        {
            this.show(previousScreen, tps, mode,
                player.getX(), player.getY(), player.getZ(), player.getXRot(), player.getYRot());
        }
    }

    /** Whether {@link #show} ran and {@link #closeScreen} has not yet. */
    public boolean isShowing()
    {
        return this.lastScreen != null;
    }

    public String enterCommand()
    {
        return this.lastMode == GameType.SPECTATOR ? null : "gamemode " + modeName(GameType.SPECTATOR);
    }

    public static final class Restore
    {
        public final boolean ran;

        public final Screen previousScreen;

        public final int thirdPersonView;
        public final String restoreCommand;
        public final double posX;
        public final double posY;
        public final double posZ;
        public final float rotPitch;
        public final float rotYaw;

        private Restore(boolean ran, Screen previousScreen, int tps, String cmd,
            double x, double y, double z, float pitch, float yaw)
        {
            this.ran = ran;
            this.previousScreen = previousScreen;
            this.thirdPersonView = tps;
            this.restoreCommand = cmd;
            this.posX = x;
            this.posY = y;
            this.posZ = z;
            this.rotPitch = pitch;
            this.rotYaw = yaw;
        }

        public CameraType perspective()
        {
            return ImmersiveEditorLogic.perspective(this.thirdPersonView);
        }

        static Restore noop()
        {
            return new Restore(false, null, 0, null, 0, 0, 0, 0F, 0F);
        }
    }

    public Restore closeScreen(boolean playerPresent)
    {
        return this.closeScreen(playerPresent, null);
    }

    public Restore closeScreen(boolean playerPresent, Consumer<Restore> applyRestore)
    {
        if (this.lastScreen == null)
        {
            return Restore.noop();
        }

        Screen previous = this.lastScreen;
        int tps = this.lastTPS;
        Restore restore;

        if (playerPresent)
        {
            restore = new Restore(true, previous, tps, "gamemode " + modeName(this.lastMode),
                this.lastPosX, this.lastPosY, this.lastPosZ, this.lastRotPitch, this.lastRotYaw);
        }
        else
        {
            restore = new Restore(true, previous, tps, null, 0, 0, 0, 0F, 0F);
        }

        this.lastScreen = null;

        if (applyRestore != null)
        {
            applyRestore.accept(restore);
        }

        if (this.onClose != null)
        {
            Consumer<T> consumer = this.onClose;

            this.onClose = null;
            consumer.accept(this.owner);
        }

        return restore;
    }

    public Restore closeScreen(Minecraft mc)
    {
        return this.closeScreen(mc != null && mc.player != null, null);
    }

    public Restore closeScreen(Minecraft mc, Consumer<Restore> applyRestore)
    {
        return this.closeScreen(mc != null && mc.player != null, applyRestore);
    }

    public static boolean outerPanelToggleActive(int outerPanelChildCount)
    {
        return outerPanelChildCount > 0;
    }

    public static boolean outerPanelToggleActive(GuiElement outerPanel)
    {
        return outerPanel != null && !outerPanel.getChildren().isEmpty();
    }

    public static String modeName(GameType mode)
    {
        return mode == null ? GameType.SURVIVAL.getName() : mode.getName();
    }

    public static CameraType perspective(int thirdPersonView)
    {
        CameraType[] values = CameraType.values();

        if (thirdPersonView < 0 || thirdPersonView >= values.length)
        {
            return CameraType.FIRST_PERSON;
        }

        return values[thirdPersonView];
    }

    public static int thirdPersonView(CameraType perspective)
    {
        return perspective == null ? FIRST_PERSON : perspective.ordinal();
    }
}
