package mchorse.blockbuster.client.gui;

public class RecordingOverlayState
{
    private boolean visible;
    private String caption = "";
    private boolean filename;

    public boolean isVisible()
    {
        return this.visible;
    }

    public void setVisible(boolean visible)
    {
        this.visible = visible;
    }

    public String getCaption()
    {
        return this.caption;
    }

    public boolean isFilename()
    {
        return this.filename;
    }

    public void setCaption(String caption, boolean filename)
    {
        this.caption = caption == null ? "" : caption;
        this.filename = filename;
    }
}
