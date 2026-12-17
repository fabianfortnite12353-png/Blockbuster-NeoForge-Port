package mchorse.blockbuster.utils.mclib;

import mchorse.mclib.utils.files.FileTree;
import mchorse.mclib.utils.files.entries.FolderImageEntry;

import java.io.File;

public class BlockbusterTree extends FileTree
{
    public BlockbusterTree(File folder)
    {
        this.root = new FolderImageEntry("b.a", folder, null);
    }
}
