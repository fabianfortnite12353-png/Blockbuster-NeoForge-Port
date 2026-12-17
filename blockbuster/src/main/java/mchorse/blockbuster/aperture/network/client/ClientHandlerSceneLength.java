package mchorse.blockbuster.aperture.network.client;

import mchorse.aperture.ClientProxy;
import mchorse.aperture.client.gui.GuiCameraEditor;
import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.aperture.gui.GuiDirectorConfigOptions;
import mchorse.blockbuster.aperture.network.common.PacketSceneLength;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerSceneLength extends ClientMessageHandler<PacketSceneLength>
{
    @Override
    public void run(LocalPlayer player, PacketSceneLength message)
    {
        GuiCameraEditor editor = ClientProxy.getCameraEditor();

        editor.maxScrub = message.length;
        editor.timeline.value = CameraHandler.tick;
        editor.updateValues();
        editor.timeline.scale.view(editor.timeline.scale.getMinValue(), Math.max((int) editor.getProfile().getDuration(), message.length));

        GuiDirectorConfigOptions.getInstance().audioShift.setValue(message.shift);
    }
}
