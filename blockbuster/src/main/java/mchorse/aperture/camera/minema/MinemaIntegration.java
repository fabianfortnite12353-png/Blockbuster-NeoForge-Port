package mchorse.aperture.camera.minema;

public class MinemaIntegration
{
    public interface Backend
    {
        boolean isRecording();

        void toggleRecording(boolean state) throws Exception;

        void setName(String name);

        void openMovies();
    }

    private static final Backend NOOP = new Backend()
    {
        @Override
        public boolean isRecording()
        {
            return false;
        }

        @Override
        public void toggleRecording(boolean state)
        {}

        @Override
        public void setName(String name)
        {}

        @Override
        public void openMovies()
        {}
    };

    public static Backend backend = NOOP;

    public static boolean isLoaded()
    {
        return true;
    }

    public static boolean isAvailable()
    {
        return true;
    }

    public static boolean isRecording()
    {
        return backend.isRecording();
    }

    public static void toggleRecording(boolean state) throws Exception
    {
        backend.toggleRecording(state);
    }

    public static void setName(String name)
    {
        backend.setName(name);
    }

    public static void openMovies()
    {
        backend.openMovies();
    }

    public static String getMessage(Exception e)
    {
        String message = e.getMessage();

        return message == null ? e.toString() : message;
    }

    public static void setEngineSpeed(float speed)
    {
        /* fixed-timestep clock owns speed; intentional no-op */
    }
}
