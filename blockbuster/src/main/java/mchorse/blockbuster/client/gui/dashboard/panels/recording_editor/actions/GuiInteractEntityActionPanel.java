package mchorse.blockbuster.client.gui.dashboard.panels.recording_editor.actions;

import mchorse.blockbuster.client.gui.dashboard.panels.recording_editor.GuiRecordingEditorPanel;
import mchorse.blockbuster.recording.actions.InteractEntityAction;
import net.minecraft.client.Minecraft;

public class GuiInteractEntityActionPanel extends GuiItemUseActionPanel<InteractEntityAction>
{
    public GuiInteractEntityActionPanel(Minecraft mc, GuiRecordingEditorPanel panel)
    {
        super(mc, panel);
    }
}
