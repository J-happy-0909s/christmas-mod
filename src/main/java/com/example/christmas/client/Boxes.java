package com.example.christmas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Block;

/** Draws a box of the given size using a block's texture; the models here are built from these. */
final class Boxes {
    private Boxes() {
    }

    static void draw(PoseStack pose, MultiBufferSource buffers, int light, Block block,
                     double x, double y, double z, double width, double height, double depth) {
        pose.pushPose();
        pose.translate(x - width / 2, y, z - depth / 2);
        pose.scale((float) width, (float) height, (float) depth);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                block.defaultBlockState(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
