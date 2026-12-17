package mchorse.mclib.events;

import mchorse.mclib.utils.resources.MultiResourceLocation;

import java.awt.image.BufferedImage;

public class MultiskinProcessedEvent
{
    public final MultiResourceLocation location;
    public final BufferedImage image;

    public MultiskinProcessedEvent(MultiResourceLocation location, BufferedImage image)
    {
        this.location = location;
        this.image = image;
    }
}
