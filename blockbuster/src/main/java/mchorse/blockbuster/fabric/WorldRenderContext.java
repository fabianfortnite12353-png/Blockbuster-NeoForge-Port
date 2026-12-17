package mchorse.blockbuster.fabric;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;

public record WorldRenderContext(LevelRenderer worldRenderer, PoseStack matrixStack, float tickDelta, Camera camera,
                                 Matrix4f projectionMatrix, ClientLevel world, MultiBufferSource consumers)
{}
