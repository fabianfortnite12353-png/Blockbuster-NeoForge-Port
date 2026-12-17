package mchorse.blockbuster.utils.mclib;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.config.gui.ConfigGuiProviders;
import mchorse.mclib.config.gui.GuiConfigPanel;
import net.minecraft.client.Minecraft;
import java.io.File;
import java.util.Arrays;
import java.util.List;

public class BlockbusterConfigButtons
{
    public static void register()
    {
        ConfigGuiProviders.register(ValueMainButtons.class, BlockbusterConfigButtons::mainFields);
        ConfigGuiProviders.register(ValueAudioButtons.class, BlockbusterConfigButtons::audioFields);
    }

    public static List<GuiElement> mainFields(Minecraft mc, GuiConfigPanel config, ValueMainButtons value)
    {
        GuiButtonElement wiki = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.main.wiki"), (button) -> GuiUtils.openWebLink(Blockbuster.WIKI_URL()));
        GuiButtonElement discord = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.main.discord"), (button) -> GuiUtils.openWebLink(Blockbuster.DISCORD_URL()));
        GuiButtonElement tutorial = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.main.tutorial"), (button) -> GuiUtils.openWebLink(Blockbuster.TUTORIAL_URL()));
        GuiButtonElement models = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.main.models"), (button) -> GuiUtils.openFolder(BlockbusterPaths.models().toFile().getAbsolutePath()));
        GuiButtonElement skins = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.main.skins"), (button) -> GuiUtils.openFolder(BlockbusterPaths.skins().toFile().getAbsolutePath()));
        GuiIconElement youtube = new GuiIconElement(mc, BBIcons.YOUTUBE, (button) -> GuiUtils.openWebLink(Blockbuster.CHANNEL_URL()));
        GuiIconElement twitter = new GuiIconElement(mc, BBIcons.TWITTER, (button) -> GuiUtils.openWebLink(Blockbuster.TWITTER_URL()));

        GuiElement first = Elements.row(mc, 5, 0, 20, models, skins);
        GuiElement second = Elements.row(mc, 5, 0, 20, tutorial, wiki);
        GuiElement third = Elements.row(mc, 5, 0, 20, discord, twitter, youtube);

        return Arrays.asList(first, second, third);
    }

    public static List<GuiElement> audioFields(Minecraft mc, GuiConfigPanel config, ValueAudioButtons value)
    {
        GuiButtonElement resetAudio = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.main.reset_audio"), (button) ->
        {
            if (ClientProxy.audio != null)
            {
                ClientProxy.audio.reset();
            }
        });
        GuiButtonElement openAudio = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.main.open_audio"), (button) -> GuiUtils.openFolder(audioFolder().getAbsolutePath()));

        return Arrays.asList(Elements.row(mc, 5, 0, 20, resetAudio, openAudio));
    }

    private static File audioFolder()
    {
        return ClientProxy.audio != null ? ClientProxy.audio.folder : BlockbusterPaths.audio().toFile();
    }
}
