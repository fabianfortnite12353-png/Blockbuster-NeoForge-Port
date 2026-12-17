package mchorse.chameleon.mclib;

import mchorse.mclib.utils.files.FileTree;
import mchorse.mclib.utils.files.entries.FolderImageEntry;

import java.io.File;

public class ChameleonTree extends FileTree
{
    /** The resource domain Chameleon skins live under. */
    public static final String DOMAIN = "c.s";

    public ChameleonTree(File folder)
    {
        this.root = new FolderImageEntry(DOMAIN, folder, null);
    }
}
