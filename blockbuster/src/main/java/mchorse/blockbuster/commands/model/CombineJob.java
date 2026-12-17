package mchorse.blockbuster.commands.model;

import mchorse.mclib.utils.files.GlobalTree;
import mchorse.mclib.utils.files.entries.AbstractEntry;
import mchorse.mclib.utils.files.entries.FileEntry;
import mchorse.mclib.utils.files.entries.FolderEntry;
import mchorse.mclib.utils.resources.FilteredResourceLocation;
import mchorse.mclib.utils.resources.MultiResourceLocation;
import mchorse.mclib.utils.resources.RLUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class CombineJob
{
    private CombineJob()
    {}

    public static List<FolderEntry> resolve(String[] paths)
    {
        List<FolderEntry> entries = new ArrayList<FolderEntry>();

        for (String path : paths)
        {
            FolderEntry entry = GlobalTree.TREE.getByPath("b.a/" + path, null);

            if (entry != null)
            {
                entries.add(entry);
            }
        }

        return entries;
    }

    public static List<MultiResourceLocation> generate(List<FolderEntry> entries)
    {
        List<MultiResourceLocation> toExport = new ArrayList<MultiResourceLocation>();

        if (entries.isEmpty())
        {
            return toExport;
        }

        generateRLs(entries, entries.get(0), 0, "", (string) ->
        {
            String[] splits = string.substring(1).split("!");
            MultiResourceLocation location = new MultiResourceLocation();

            for (String split : splits)
            {
                location.children.add(new FilteredResourceLocation(RLUtils.create(split)));
            }

            toExport.add(location);
        });

        return toExport;
    }

    private static void generateRLs(List<FolderEntry> entries, FolderEntry folder, int index, String prefix, Consumer<String> callback)
    {
        for (AbstractEntry entry : folder.getEntries())
        {
            if (entry instanceof FileEntry)
            {
                FileEntry file = (FileEntry) entry;

                if (index == entries.size() - 1)
                {
                    callback.accept(prefix + "!" + file.resource);
                }
                else
                {
                    generateRLs(entries, entries.get(index + 1), index + 1, prefix + "!" + file.resource, callback);
                }
            }
        }
    }
}
