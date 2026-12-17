package mchorse.mclib.client.gui.framework.elements.keyframes;

import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.utils.keyframes.Keyframe;

public interface IAxisConverter
{
    public String format(double value);

    public double from(double x);

    public double to(double x);

    public void updateField(GuiTrackpadElement element);

    public boolean forceInteger(Keyframe keyframe, Selection selection, boolean forceInteger);
}
