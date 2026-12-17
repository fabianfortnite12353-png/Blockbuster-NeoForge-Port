package mchorse.blockbuster.commands.modelblock;

import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.blockbuster.network.common.PacketModifyModelBlock;
import mchorse.mclib.commands.SubCommandBase;
import mchorse.mclib.commands.utils.CommandException;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.MinecraftServer;

public class SubCommandModelBlockMorph extends SubCommandModelBlockBase
{
    @Override
    public String getName()
    {
        return "morph";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.modelblock.morph";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}modelblock {8}morph{r} {7}<x> <y> <z> [morph_nbt]{r}";
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        TileEntityModel model = this.getModelBlock(sender, args);
        String morphData = args.length >= 4 ? String.join(" ", SubCommandBase.dropFirstArguments(args, 3)) : null;
        AbstractMorph morph = null;

        if (morphData != null)
        {
            try
            {
                morph = MorphManager.INSTANCE.morphFromNBT(TagParser.parseTag(morphData));
            }
            catch (Exception e)
            {}
        }

        model.setMorph(morph);

        PacketModifyModelBlock message = new PacketModifyModelBlock(model.getBlockPos(), model, true);

        broadcastAround(sender, model.getBlockPos(), message);
    }
}
