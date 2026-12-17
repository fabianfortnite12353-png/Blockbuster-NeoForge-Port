package mchorse.aperture.camera.minema;

public class RecordingLifecycle
{
    /** The recorder backend surface (the {@link MinemaIntegration} facade). */
    public interface Recorder
    {
        boolean isRecording();

        void toggleRecording(boolean state) throws Exception;

        void setName(String name);

        String getMessage(Exception e);
    }

    public interface Host
    {
        boolean isRunning();

        void togglePlayback();

        void setRootVisible(boolean visible);

        void postOperation(Runnable operation);

        void showErrorModal(String message);

        void showPrematureStopModal();

        void rewind(int start);

        /** The panel's ghost-resolved filename ({@link RecordingFilename}). */
        String getFilename();

        boolean trackingToggled();

        void trackingStart();

        boolean trackingIsTracking();

        void trackingExport(String jsonFilename);

        void trackingReset();
    }

    private final Recorder recorder;
    private final Host host;

    private boolean recording;
    private int start;
    private int end;

    public RecordingLifecycle(Recorder recorder, Host host)
    {
        this.recorder = recorder;
        this.host = host;
    }

    public boolean isRecording()
    {
        return this.recording;
    }

    public int start()
    {
        return this.start;
    }

    public int end()
    {
        return this.end;
    }

    public boolean startRecording(RecordingRange range)
    {
        if (this.host.isRunning() || this.recorder.isRecording())
        {
            return false;
        }

        this.start = range.start;
        this.end = range.end;

        if (this.end - this.start <= 0)
        {
            return false;
        }

        this.recorder.setName(this.host.getFilename());

        try
        {
            this.recorder.toggleRecording(true);
            this.host.postOperation(() -> this.recording = true);
        }
        catch (Exception e)
        {
            this.host.showErrorModal(this.recorder.getMessage(e));

            return false;
        }

        if (this.host.trackingToggled())
        {
            this.host.trackingStart();
        }

        this.host.rewind(this.start);

        if (!this.host.isRunning())
        {
            this.host.togglePlayback();
        }

        this.host.setRootVisible(false);

        return true;
    }

    public void stop()
    {
        this.stop(false);
    }

    public void stop(boolean prematureStop)
    {
        if (!this.recording)
        {
            return;
        }

        try
        {
            this.recorder.toggleRecording(false);
        }
        catch (Exception e)
        {
        }

        if (this.host.isRunning())
        {
            this.host.togglePlayback();
        }

        this.host.setRootVisible(true);
        this.recording = false;

        if (!prematureStop && this.host.trackingIsTracking())
        {
            this.host.trackingExport(RecordingFilename.exportJsonName(this.host.getFilename(), System.currentTimeMillis()));
        }

        this.host.trackingReset();
    }

    public void minema(int ticks)
    {
        if (!this.recording)
        {
            return;
        }

        if (!this.recorder.isRecording())
        {
            this.stop(true);
            this.host.showPrematureStopModal();

            return;
        }

        if (this.host.isRunning() && ticks >= this.end)
        {
            this.host.togglePlayback();
            this.stop();
        }
        else if (!this.host.isRunning())
        {
            this.stop();
        }
    }
}
