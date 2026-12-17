package mchorse.blockbuster.recording.scene;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.recording.data.Mode;
import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.mclib.utils.PastCopies;
import mchorse.mclib.utils.AtomicWrite;
import mchorse.mclib.utils.Patterns;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SceneManager
{
    /**
     * Currently loaded scenes
     */
    private Map<String, Scene> scenes = new ConcurrentHashMap<String, Scene>();

    private List<String> toRemove = new ArrayList<String>();
    private Map<String, Scene> toPut = new HashMap<String, Scene>();
    private boolean ticking;

    public Map<String, Scene> getScenes()
    {
        return new HashMap<>(this.scenes);
    }

    public static boolean isValidFilename(String filename)
    {
        return !filename.isEmpty() && Patterns.FILENAME.matcher(filename).matches();
    }

    public void reset()
    {
        this.ticking = false;
        this.toRemove.clear();
        this.toPut.clear();

        this.scenes.clear();
    }

    public void stopAll()
    {
        this.stopEach(this.snapshot());
        this.reset();
    }

    public void stopAllIn(Level world)
    {
        if (world == null)
        {
            return;
        }

        List<Scene> matching = new ArrayList<Scene>();

        for (Scene scene : this.snapshot())
        {
            if (scene != null && scene.getWorld() == world)
            {
                matching.add(scene);
            }
        }

        this.stopEach(matching);
    }

    public void stopScenesTargeting(Player player)
    {
        if (player == null)
        {
            return;
        }

        List<Scene> matching = new ArrayList<Scene>();

        for (Scene scene : this.snapshot())
        {
            if (scene != null && scene.isPlayerTargetPlayback(player))
            {
                matching.add(scene);
            }
        }

        this.stopEach(matching);
    }

    private List<Scene> snapshot()
    {
        return new ArrayList<Scene>(this.scenes.values());
    }

    private void stopEach(List<Scene> targets)
    {
        for (Scene scene : targets)
        {
            try
            {
                if (scene != null && scene.getWorld() != null)
                {
                    scene.stopPlayback(true);
                }
            }
            catch (Exception e)
            {
                Blockbuster.LOGGER.error("Failed to stop scene '" + (scene == null ? "?" : scene.getId()) + "' during teardown", e);
            }
        }
    }

    /**
     * Spawn actors and execute unsafe actions
     */
    public void worldTick(Level world)
    {
        for (Map.Entry<String, Scene> entry : this.scenes.entrySet())
        {
            Scene scene = entry.getValue();

            scene.worldTick(world);
        }
    }

    public void tick()
    {
        this.ticking = true;

        try
        {
            for (Map.Entry<String, Scene> entry : this.scenes.entrySet())
            {
                Scene scene = entry.getValue();

                scene.tick();

                if (!scene.playing)
                {
                    this.toRemove.add(entry.getKey());
                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        this.ticking = false;

        for (String scene : this.toRemove)
        {
            this.scenes.remove(scene);
        }

        this.scenes.putAll(this.toPut);

        this.toRemove.clear();
        this.toPut.clear();
    }

    /**
     * Play a scene
     */
    public boolean play(String filename, Level world)
    {
        Scene scene = this.get(filename, world);

        if (scene == null)
        {
            return false;
        }

        scene.startPlayback(0);

        return true;
    }

    public void record(String filename, String record, ServerPlayer player)
    {
        this.record(filename, record, 0, player);
    }

    public void record(String filename, String record, int offset, ServerPlayer player)
    {
        final Scene scene = this.get(filename, player.level());

        if (scene != null)
        {
            scene.setWorld(player.level());

            final Replay replay = scene.getByFile(record);

            if (replay != null)
            {
                CommonProxy.manager.record(replay.id, player, Mode.ACTIONS, replay.teleportBack, true, offset, () ->
                {
                    if (!CommonProxy.manager.recorders.containsKey(player))
                    {
                        this.put(filename, scene);
                        scene.startPlayback(record, offset);
                    }
                    else
                    {
                        scene.stopPlayback(true);
                    }

                    replay.apply(player);
                });
            }
        }
    }

    /**
     * Toggle playback of a scene by given filename.
     */
    public boolean toggle(String filename, Level world)
    {
        Scene scene = this.scenes.get(filename);

        if (scene != null)
        {
            scene.stopPlayback(true);

            return false;
        }

        return this.play(filename, world);
    }

    /**
     * Get currently running or load a scene.
     */
    public Scene get(String filename, Level world)
    {
        Scene scene = this.scenes.get(filename);

        if (scene != null)
        {
            return scene;
        }

        try
        {
            scene = this.load(filename);

            if (scene != null)
            {
                scene.setWorld(world);
                scene.setSender(new SceneSender(scene));
                this.put(filename, scene);
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return scene;
    }

    public Scene load(String filename) throws IOException
    {
        File file = sceneFile(filename);

        if (!file.isFile())
        {
            return null;
        }

        CompoundTag compound = NbtIo.readCompressed(new FileInputStream(file), NbtAccounter.unlimitedHeap());
        Scene scene = new Scene();

        scene.setId(filename);
        scene.fromNBT(compound);

        return scene;
    }

    public void save(String filename, Scene scene) throws IOException
    {
        this.save(filename, scene, Blockbuster.sceneSaveUpdate.get());
    }

    public void save(String filename, Scene scene, boolean reload) throws IOException
    {
        Scene present = this.scenes.get(scene.getId());

        if (reload && present != null)
        {
            present.copy(scene);
            present.reload(present.getCurrentTick());
        }

        File file = sceneFile(filename);
        CompoundTag compound = new CompoundTag();

        scene.toNBT(compound);

        warnOnReplayLoss(file, filename, compound);
        PastCopies.rotate(file, ".dat");

        AtomicWrite.write(file, stream -> NbtIo.writeCompressed(compound, stream));
    }

    static void warnOnReplayLoss(File file, String filename, CompoundTag saving)
    {
        if (file == null || !file.isFile() || !saving.getList("Actors", Tag.TAG_COMPOUND).isEmpty())
        {
            return;
        }

        try (FileInputStream stream = new FileInputStream(file))
        {
            CompoundTag previous = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
            int had = previous.getList("Actors", Tag.TAG_COMPOUND).size();

            if (had > 0)
            {
                Blockbuster.LOGGER.warn(
                    "Saving scene '{}' with no actors over a scene file that had {} - "
                    + "the previous version was rotated to '{}.dat~1'.",
                    filename, had, filename);
            }
        }
        catch (Exception e)
        {
            /* diagnostics only */
        }
    }

    public boolean rescue(String filename, CompoundTag payload) throws IOException
    {
        File file = sceneFile(filename);

        if (file.exists())
        {
            return false;
        }

        AtomicWrite.write(file, stream -> NbtIo.writeCompressed(payload, stream));

        return true;
    }

    public boolean rename(String from, String to)
    {
        File fromFile = sceneFile(from);
        File toFile = sceneFile(to);

        if (fromFile.isFile() && !toFile.exists())
        {
            boolean renamed = fromFile.renameTo(toFile);

            if (renamed)
            {
                for (int i = 1; i <= PastCopies.COPIES; i++)
                {
                    File iteration = new File(fromFile.getParentFile(), from + ".dat~" + i);

                    if (iteration.isFile())
                    {
                        iteration.renameTo(new File(toFile.getParentFile(), to + ".dat~" + i));
                    }
                }
            }

            return renamed;
        }

        return false;
    }

    /**
     * Remove a scene from the disk.
     */
    public boolean remove(String filename)
    {
        File file = sceneFile(filename);

        if (file.exists())
        {
            return file.delete();
        }

        return false;
    }

    private File sceneFile(String filename)
    {
        return BlockbusterPaths.scenes(CommonProxy.saveRoot(), filename);
    }

    private void put(String filename, Scene scene)
    {
        (this.ticking ? this.toPut : this.scenes).put(filename, scene);
    }

    /**
     * Get all the NBT files in the scenes folder.
     */
    public List<String> sceneFiles()
    {
        return BlockbusterPaths.scenes(CommonProxy.saveRoot());
    }
}
