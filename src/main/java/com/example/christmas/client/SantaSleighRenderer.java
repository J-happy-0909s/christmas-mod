package com.example.christmas.client;

import com.example.christmas.SantaSleigh;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

/** Sleigh, Santa and two reindeer, drawn at full brightness so they show against the night sky. */
public class SantaSleighRenderer extends EntityRenderer<SantaSleigh> {
    public SantaSleighRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(SantaSleigh sleigh, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource b, int ignored) {
        int l = LightTexture.FULL_BRIGHT;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-sleigh.getYRot()));
        pose.scale(1.6F, 1.6F, 1.6F);
        // Sleigh: runners, body, back rest, sack. +Z is forward.
        for (double x : new double[] {-0.55, 0.55}) {
            Boxes.draw(pose, b, l, Blocks.GOLD_BLOCK, x, 0, 0, 0.1, 0.1, 2.0);
        }
        Boxes.draw(pose, b, l, Blocks.RED_CONCRETE, 0, 0.2, 0, 1.2, 0.35, 1.6);
        Boxes.draw(pose, b, l, Blocks.RED_CONCRETE, 0, 0.55, -0.7, 1.2, 0.6, 0.2);
        Boxes.draw(pose, b, l, Blocks.BROWN_WOOL, 0, 0.55, -0.35, 0.8, 0.65, 0.5);
        // Santa.
        Boxes.draw(pose, b, l, Blocks.RED_WOOL, 0, 0.55, 0.25, 0.55, 0.6, 0.45);
        Boxes.draw(pose, b, l, Blocks.BIRCH_PLANKS, 0, 1.15, 0.25, 0.38, 0.34, 0.34);
        Boxes.draw(pose, b, l, Blocks.WHITE_WOOL, 0, 1.0, 0.44, 0.4, 0.26, 0.1);
        Boxes.draw(pose, b, l, Blocks.RED_WOOL, 0, 1.49, 0.25, 0.4, 0.22, 0.36);
        Boxes.draw(pose, b, l, Blocks.WHITE_WOOL, 0, 1.71, 0.25, 0.14, 0.14, 0.14);
        // Reindeer with galloping legs.
        float time = sleigh.tickCount + partialTick;
        for (int i = 0; i < 2; i++) {
            double z = 2.1 + i * 1.5;
            double bob = Math.sin(time * 0.3 + i * 2) * 0.1;
            Boxes.draw(pose, b, l, Blocks.BROWN_WOOL, 0, 0.45 + bob, z, 0.45, 0.45, 0.9);
            Boxes.draw(pose, b, l, Blocks.BROWN_WOOL, 0, 0.8 + bob, z + 0.45, 0.3, 0.55, 0.3);
            Boxes.draw(pose, b, l, Blocks.OAK_PLANKS, -0.14, 1.35 + bob, z + 0.45, 0.07, 0.35, 0.07);
            Boxes.draw(pose, b, l, Blocks.OAK_PLANKS, 0.14, 1.35 + bob, z + 0.45, 0.07, 0.35, 0.07);
            Boxes.draw(pose, b, l, i == 1 ? Blocks.REDSTONE_BLOCK : Blocks.COAL_BLOCK,
                    0, 1.0 + bob, z + 0.64, 0.12, 0.12, 0.1);
            for (int leg = 0; leg < 4; leg++) {
                double swing = Math.sin(time * 0.5 + (leg < 2 ? 0 : 3.14) + i) * 0.18;
                Boxes.draw(pose, b, l, Blocks.DARK_OAK_PLANKS, leg % 2 == 0 ? -0.15 : 0.15,
                        0.05 + bob, z + (leg < 2 ? 0.3 : -0.3) + swing, 0.11, 0.42, 0.11);
            }
        }
        Boxes.draw(pose, b, l, Blocks.GOLD_BLOCK, 0, 0.72, 2.2, 0.05, 0.05, 2.6);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(SantaSleigh sleigh) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
