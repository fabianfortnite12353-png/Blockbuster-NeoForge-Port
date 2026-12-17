package mchorse.chameleon.mclib;

import mchorse.chameleon.Chameleon;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.config.gui.ConfigGuiProviders;
import mchorse.mclib.config.gui.GuiConfigPanel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import java.util.Arrays;
import java.util.List;

public class ChameleonConfigButtons
{
    public static void register()
    {
        ConfigGuiProviders.register(ValueButtons.class, ChameleonConfigButtons::fields);
    }

    public static List<GuiElement> fields(Minecraft mc, GuiConfigPanel config, ValueButtons value)
    {
        GuiButtonElement models = new GuiButtonElement(mc, IKey.lang("chameleon.gui.config.models"), (button) -> GuiUtils.openFolder(modelsPath()));
        GuiButtonElement tutorial = new GuiButtonElement(mc, IKey.lang("chameleon.gui.config.tutorial"), (button) -> GuiUtils.openWebLink(getTutorialURL()));
        GuiButtonElement discord = new GuiButtonElement(mc, IKey.lang("chameleon.gui.config.discord"), (button) -> GuiUtils.openWebLink(getDiscordURL()));
        GuiButtonElement wiki = new GuiButtonElement(mc, IKey.lang("chameleon.gui.config.wiki"), (button) -> GuiUtils.openWebLink(getWikiURL()));

        GuiElement first = Elements.row(mc, 5, 0, 20, models, tutorial);
        GuiElement second = Elements.row(mc, 5, 0, 20, discord, wiki);

        return Arrays.asList(first, second);
    }

    private static String modelsPath()
    {
        return Chameleon.modelsFile == null ? "" : Chameleon.modelsFile.getAbsolutePath();
    }

    public static String getTutorialURL()
    {
        return getLangOrDefault("chameleon.gui.url.tutorial", "https://www.youtube.com/playlist?list=PLLnllO8nnzE94k_xh3tqX58_tJzx92NcG");
    }

    public static String getDiscordURL()
    {
        return getLangOrDefault("chameleon.gui.url.discord", "https://discord.gg/qfxrqUF");
    }

    public static String getWikiURL()
    {
        return getLangOrDefault("chameleon.gui.url.wiki", "https://github.com/mchorse/chameleon/wiki");
    }

    private static String getLangOrDefault(String key, String def)
    {
        String string = I18n.get(key);

        return string.equals(key) ? def : string;
    }
}
