package mchorse.mclib.network.mclib.client;

import mchorse.mclib.client.gui.framework.elements.GuiConfirmationScreen;
import mchorse.mclib.client.gui.utils.ScreenOpener;

public final class ConfirmScreenWiring
{
    private ConfirmScreenWiring()
    {}

    public static void install()
    {
        ClientHandlerConfirm.screenOpener = (packet, answer) ->
            ScreenOpener.open(new GuiConfirmationScreen(packet.langKey, answer));
    }

    public static void uninstall()
    {
        ClientHandlerConfirm.screenOpener = ClientHandlerConfirm.HEADLESS_OPENER;
    }
}
