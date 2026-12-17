package mchorse.blockbuster.client.gui;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.recording.RecordRecorder;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;

public class GuiRecordingOverlay
{
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, "textures/gui/recording.png");

    public interface Translator
    {
        String translate(String key, Object... args);
    }

    public static Translator translator = I18n::get;

    public static String composeCaption(RecordingOverlayState state, RecordRecorder recorder)
    {
        String caption = state.getCaption();

        if (state.isFilename())
        {
            caption = translator.translate("blockbuster.recording", caption);

            if (recorder != null)
            {
                caption += "§r (§l" + (recorder.tick + recorder.offset) + "§r)";
            }
        }

        return caption;
    }

    public void draw(GuiGraphics context, int width, int height)
    {
        RecordingOverlayState state = ClientProxy.recordingOverlay;

        if (!state.isVisible())
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        RecordRecorder recorder = null;

        if (state.isFilename() && mc != null && mc.player != null)
        {
            recorder = ClientProxy.manager.recorders.get(mc.player);
        }

        String caption = composeCaption(state, recorder);

        context.blit(TEXTURE, 4, 4, 0, 0, 16, 16);

        if (mc != null)
        {
            GuiDraw.bindDrawContext(context);
            GuiDraw.drawStringWithShadow(mc.font, caption, 22, 8, 0xffffffff);
        }
    }
}
