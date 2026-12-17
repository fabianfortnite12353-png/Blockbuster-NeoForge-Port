package mchorse.blockbuster.api;

public final class StructureReloader
{
    /**
     * Reloads cached structure-morph geometry.
     */
    public interface IStructureReloader
    {
        void reloadStructures();
    }

    private static IStructureReloader handler;

    private StructureReloader()
    {}

    /**
     * Install the reload handler (called by the structure morph when it lands).
     */
    public static void register(IStructureReloader reloader)
    {
        handler = reloader;
    }

    public static void reload()
    {
        if (handler != null)
        {
            handler.reloadStructures();
        }
    }

    /**
     * @return whether a structure reloader has been installed yet
     */
    public static boolean hasHandler()
    {
        return handler != null;
    }
}
