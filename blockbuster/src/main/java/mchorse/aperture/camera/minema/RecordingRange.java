package mchorse.aperture.camera.minema;

public final class RecordingRange
{
    public final int start;
    public final int end;

    public RecordingRange(int start, int end)
    {
        this.start = start;
        this.end = end;
    }

    public boolean isValid()
    {
        return this.end - this.start > 0;
    }

    public static RecordingRange custom(int left, int right)
    {
        int start = left;

        return new RecordingRange(start, start + right);
    }

    /** FULL mode: the whole profile ({@code start = 0}, {@code end = duration}). */
    public static RecordingRange full(long profileDuration)
    {
        return new RecordingRange(0, (int) profileDuration);
    }

    public static RecordingRange fixture(long offset, long duration)
    {
        int start = (int) offset;

        return new RecordingRange(start, (int) (start + duration));
    }

    public static double[] setStart(double oldLeft, double oldRight, int timelineValue)
    {
        int oldEnd = (int) (oldLeft + oldRight);
        double newLeft = timelineValue;

        return new double[] {newLeft, oldEnd - newLeft};
    }

    public static double setDuration(double left, int timelineValue)
    {
        return timelineValue - left;
    }
}
