package com.example.christmas.client;

import com.example.christmas.BigSnowball;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

public class BigSnowballRenderer extends EntityRenderer<BigSnowball> {
    public BigSnowballRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.4F;
    }

    @Override
    public void render(BigSnowball ball, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        double s = ball.size();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-ball.getYRot()));
        // Three overlapping boxes give a rounded silhouette.
        Boxes.draw(pose, buffers, light, Blocks.SNOW_BLOCK, 0, s * 0.12, 0, s, s * 0.66, s * 0.66);
        Boxes.draw(pose, buffers, light, Blocks.SNOW_BLOCK, 0, s * 0.12, 0, s * 0.66, s * 0.66, s);
        Boxes.draw(pose, buffers, light, Blocks.SNOW_BLOCK, 0, 0, 0, s * 0.72, s * 0.9, s * 0.72);
        if (ball.hasFace()) {
            double front = s * 0.5;
            Boxes.draw(pose, buffers, light, Blocks.COAL_BLOCK, -s * 0.16, s * 0.6, front, s * 0.09, s * 0.09, s * 0.06);
            Boxes.draw(pose, buffers, light, Blocks.COAL_BLOCK, s * 0.16, s * 0.6, front, s * 0.09, s * 0.09, s * 0.06);
            Boxes.draw(pose, buffers, light, Blocks.ORANGE_CONCRETE, 0, s * 0.45, front + s * 0.14,
                    s * 0.09, s * 0.09, s * 0.32);
        }
        pose.popPose();
        super.render(ball, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(BigSnowball ball) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
