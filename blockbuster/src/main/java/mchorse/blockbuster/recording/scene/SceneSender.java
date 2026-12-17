package mchorse.blockbuster.recording.scene;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class SceneSender
{
    public final Scene scene;

    public SceneSender(Scene scene)
    {
        this.scene = scene;
    }

    public String getName()
    {
        return "SceneSender(" + this.scene.getId() + ")";
    }

    public CommandSourceStack create()
    {
        Level world = this.scene.getWorld();

        if (!(world instanceof ServerLevel serverWorld))
        {
            return null;
        }

        MinecraftServer server = serverWorld.getServer();
        String name = this.getName();

        return new CommandSourceStack(server, Vec3.ZERO, Vec2.ZERO, serverWorld, 4, name, Component.literal(name), server, null).withSuppressedOutput();
    }
}
