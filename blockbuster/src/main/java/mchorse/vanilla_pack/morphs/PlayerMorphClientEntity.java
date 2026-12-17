package mchorse.vanilla_pack.morphs;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.PlayerModelPart;

public class PlayerMorphClientEntity extends RemotePlayer
{
    public GameProfile profile;
    public boolean isBaby;
    public String skinType = "";

    /**
     * Player's network info
     */
    public PlayerInfo info;

    public PlayerMorphClientEntity(ClientLevel world, GameProfile profile)
    {
        super(world, profile);

        this.profile = profile;
    }

    /**
     * Initiate network info property thing
     */
    protected void initiateNetworkInfo()
    {
        if (this.info == null)
        {
            this.info = new PlayerInfo(this.profile, false);
        }
    }

    @Override
    public boolean isBaby()
    {
        return this.isBaby;
    }

    @Override
    public PlayerSkin getSkin()
    {
        this.initiateNetworkInfo();

        PlayerSkin textures = this.info.getSkin();

        if (this.skinType.isEmpty())
        {
            return textures;
        }

        PlayerSkin.Model model = this.skinType.equals("alex") ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE;

        if (model == textures.model())
        {
            return textures;
        }

        return new PlayerSkin(textures.texture(), textures.textureUrl(), textures.capeTexture(), textures.elytraTexture(), model, textures.secure());
    }

    /**
     * This player is always wearing every part of the body
     */
    @Override
    public boolean isModelPartShown(PlayerModelPart part)
    {
        return true;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound)
    {
        super.readAdditionalSaveData(compound);

        this.isBaby = compound.getBoolean("IsBaby");
        this.skinType = compound.getString("SkinType");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound)
    {
        super.addAdditionalSaveData(compound);

        compound.putBoolean("IsBaby", this.isBaby);
        compound.putString("SkinType", this.skinType);
    }
}
