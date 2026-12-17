package mchorse.mclib.client.gui.utils;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.utils.KeyCodes;
import mchorse.mclib.utils.Keys;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.function.Supplier;

public class GuiUtils
{
    private static final Logger LOGGER = LoggerFactory.getLogger("mclib");

    public static IntPredicate keyDownOverride;

    public static String headlessClipboard = "";

    public static Supplier<String> clipboardGetter;

    public static Consumer<String> clipboardSetter;

    public static Consumer<String> webLinkOverride;

    public static Consumer<String> folderOverride;

    public static void installKeyPoller()
    {
        Keys.keyDownPoller = GuiUtils::isKeyDown;
    }

    public static boolean isKeyDown(int lwjgl2Code)
    {
        if (keyDownOverride != null)
        {
            return keyDownOverride.test(lwjgl2Code);
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.getWindow() == null)
        {
            return false;
        }

        int glfw = KeyCodes.lwjgl2ToGlfw(lwjgl2Code);

        if (glfw == KeyCodes.GLFW_KEY_UNKNOWN)
        {
            return false;
        }

        return InputConstants.isKeyDown(mc.getWindow().getWindow(), glfw);
    }

    public static boolean isShiftKeyDown()
    {
        return isKeyDown(Keys.KEY_LSHIFT) || isKeyDown(Keys.KEY_RSHIFT);
    }

    public static boolean isCtrlKeyDown()
    {
        return isKeyDown(Keys.KEY_LCONTROL) || isKeyDown(Keys.KEY_RCONTROL);
    }

    public static boolean isAltKeyDown()
    {
        return isKeyDown(Keys.KEY_LMENU) || isKeyDown(Keys.KEY_RMENU);
    }

    public static String getClipboardString()
    {
        if (clipboardGetter != null)
        {
            return clipboardGetter.get();
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.keyboardHandler == null)
        {
            return headlessClipboard;
        }

        try
        {
            return mc.keyboardHandler.getClipboard();
        }
        catch (Exception e)
        {
            LOGGER.warn("Reading the system clipboard failed; pasting will yield nothing", e);

            return "";
        }
    }

    public static void setClipboardString(String string)
    {
        if (clipboardSetter != null)
        {
            clipboardSetter.accept(string);

            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.keyboardHandler == null)
        {
            headlessClipboard = string;

            return;
        }

        try
        {
            mc.keyboardHandler.setClipboard(string);
        }
        catch (Exception e)
        {
            LOGGER.warn("Writing the system clipboard failed; the copy did not happen", e);
        }
    }

    public static void drawEntityOnScreen(int posX, int posY, float scale, LivingEntity ent, float alpha)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();
        Minecraft mc = Minecraft.getInstance();

        if (dc == null || mc == null || ent == null)
        {
            return;
        }

        PoseStack matrices = dc.pose();

        matrices.pushPose();
        matrices.translate(posX, posY, 100.0F);
        matrices.last().pose().scale(-scale, scale, scale);
        matrices.mulPose(Axis.XN.rotationDegrees(45.0F));
        matrices.mulPose(Axis.YN.rotationDegrees(45.0F));
        matrices.mulPose(Axis.ZP.rotationDegrees(180.0F));

        boolean render = ent.isCustomNameVisible();

        if (ent instanceof EnderDragon)
        {
            matrices.mulPose(Axis.YP.rotationDegrees(180.0F));
        }

        RenderSystem.setShaderColor(1F, 1F, 1F, alpha);

        float f = ent.yBodyRot;
        float f1 = ent.getYRot();
        float f2 = ent.getXRot();
        float f3 = ent.yHeadRotO;
        float f4 = ent.yHeadRot;

        ent.yBodyRot = 0;
        ent.setYRot(0);
        ent.setXRot(0);
        ent.yHeadRot = ent.getYRot();
        ent.yHeadRotO = ent.getYRot();
        ent.setCustomNameVisible(false);

        Lighting.setupForEntityInInventory();

        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();

        dispatcher.overrideCameraOrientation(new Quaternionf().rotationY((float) Math.PI));
        dispatcher.setRenderShadow(false);
        dispatcher.render(ent, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, matrices, dc.bufferSource(), LightTexture.FULL_BRIGHT);
        dc.flush();
        dispatcher.setRenderShadow(true);

        ent.yBodyRot = f;
        ent.setYRot(f1);
        ent.setXRot(f2);
        ent.yHeadRotO = f3;
        ent.yHeadRot = f4;

        ent.setCustomNameVisible(render);

        matrices.popPose();
        Lighting.setupFor3DItems();
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    public static void drawEntityOnScreen(int posX, int posY, int scale, int mouseX, int mouseY, LivingEntity ent)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();
        Minecraft mc = Minecraft.getInstance();

        if (dc == null || mc == null || ent == null)
        {
            return;
        }

        PoseStack matrices = dc.pose();

        matrices.pushPose();
        matrices.translate(posX, posY, 100.0F);
        matrices.last().pose().scale(-scale, scale, scale);
        matrices.mulPose(Axis.ZP.rotationDegrees(180.0F));

        float f = ent.yBodyRot;
        float f1 = ent.getYRot();
        float f2 = ent.getXRot();
        float f3 = ent.yHeadRotO;
        float f4 = ent.yHeadRot;

        ent.yBodyRot = (float) Math.atan(mouseX / 40.0F) * 20.0F;
        ent.setYRot((float) Math.atan(mouseX / 40.0F) * 40.0F);
        ent.setXRot(-((float) Math.atan(mouseY / 40.0F)) * 20.0F);
        ent.yHeadRot = ent.getYRot();
        ent.yHeadRotO = ent.getYRot();

        Lighting.setupForEntityInInventory();

        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();

        dispatcher.overrideCameraOrientation(new Quaternionf().rotationY((float) Math.PI));
        dispatcher.setRenderShadow(false);
        dispatcher.render(ent, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, matrices, dc.bufferSource(), LightTexture.FULL_BRIGHT);
        dc.flush();
        dispatcher.setRenderShadow(true);

        ent.yBodyRot = f;
        ent.setYRot(f1);
        ent.setXRot(f2);
        ent.yHeadRotO = f3;
        ent.yHeadRot = f4;

        matrices.popPose();
        Lighting.setupFor3DItems();
    }

    /* Miscellaneous */

    public static void playClick()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null && mc.getSoundManager() != null)
        {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    public static void openWebLink(String address)
    {
        if (webLinkOverride != null)
        {
            webLinkOverride.accept(address);

            return;
        }

        try
        {
            openWebLink(new URI(address));
        }
        catch (Exception e)
        {
            LOGGER.warn("Not a valid web link, ignoring: {}", address);
        }
    }

    public static void openWebLink(URI uri)
    {
        if (uri == null)
        {
            return;
        }

        if (webLinkOverride != null)
        {
            webLinkOverride.accept(uri.toString());

            return;
        }

        try
        {
            Util.getPlatform().openUri(uri);
        }
        catch (Exception e)
        {
            LOGGER.warn("Failed to open web link {}", uri, e);
        }
    }

    public static void openFolder(String url)
    {
        if (folderOverride != null)
        {
            folderOverride.accept(url);

            return;
        }

        File file = new File(url);

        switch (Util.getPlatform())
        {
            case WINDOWS:
                try
                {
                    Runtime.getRuntime().exec(new String[]
                    {
                        "cmd.exe", "/C", "start", "\"Open file\"", file.getAbsolutePath()
                    });

                    return;
                }
                catch (IOException ioexception)
                {
                    LOGGER.warn("Failed to open folder {} through cmd.exe", file, ioexception);

                    break;
                }

            case OSX:
                try
                {
                    Runtime.getRuntime().exec(new String[]
                    {
                        "/usr/bin/open", file.getAbsolutePath()
                    });

                    return;
                }
                catch (IOException ioexception1)
                {
                    LOGGER.warn("Failed to open folder {} through /usr/bin/open", file, ioexception1);
                }

            default:
                break;
        }

        try
        {
            Util.getPlatform().openFile(file);
        }
        catch (Exception e)
        {
            LOGGER.warn("Failed to open folder {}", file, e);
        }
    }
}
