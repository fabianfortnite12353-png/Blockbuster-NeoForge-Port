package mchorse.blockbuster.commands;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.commands.action.SubCommandActionAppend;
import mchorse.blockbuster.commands.action.SubCommandActionCancel;
import mchorse.blockbuster.commands.action.SubCommandActionClear;
import mchorse.blockbuster.commands.action.SubCommandActionPlay;
import mchorse.blockbuster.commands.action.SubCommandActionRecord;
import mchorse.blockbuster.commands.action.SubCommandActionRequest;
import mchorse.blockbuster.commands.action.SubCommandActionStop;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.mclib.commands.SubCommandBase;
import mchorse.mclib.commands.utils.CommandException;
import mchorse.mclib.commands.utils.L10n;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.level.Level;

public class CommandAction extends SubCommandBase
{
    public CommandAction()
    {
        /* Register sub-commands in alphabetical order */
        this.add(new SubCommandActionAppend());
        this.add(new SubCommandActionCancel());
        this.add(new SubCommandActionClear());
        this.add(new SubCommandActionPlay());
        this.add(new SubCommandActionRecord());
        this.add(new SubCommandActionRequest());
        this.add(new SubCommandActionStop());
    }

    @Override
    public L10n getL10n()
    {
        return Blockbuster.l10n;
    }

    @Override
    public String getName()
    {
        return "action";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.action.help";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    public static EntityActor actorFromArgs(String[] args, Level world) throws CommandException
    {
        EntityActor actor;
        AbstractMorph morph = null;

        boolean invincible = args.length >= 2 && parseBoolean(args[1]);
        String model = args.length >= 3 ? String.join(" ", SubCommandBase.dropFirstArguments(args, 2)) : null;

        if (model != null)
        {
            try
            {
                morph = MorphManager.INSTANCE.morphFromNBT(TagParser.parseTag(model));
            }
            catch (Exception e)
            {}
        }

        actor = new EntityActor(world);
        actor.modify(morph, false, true);
        actor.setInvulnerable(invincible);

        return actor;
    }
}
