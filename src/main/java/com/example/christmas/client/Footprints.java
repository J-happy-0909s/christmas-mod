package com.example.christmas.client;

import com.example.christmas.ChristmasMod;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/** Client-only footprints: drawn on top of snow, never change the world. */
@Mod.EventBusSubscriber(modid = ChristmasMod.ID, value = Dist.CLIENT)
public class Footprints {
    private static final int LIFETIME = 20 * 60;
    private static final int MAX = 600;
    private static final double STRIDE = 0.6;

    private static class Print {
        final double x, y, z;
        final float yaw;
        int life = LIFETIME;

        Print(double x, double y, double z, float yaw) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
        }
    }

    private static final class Walker {
        Vec3 last;
        boolean left;
    }

    private static final List<Print> PRINTS = new ArrayList<>();
    private static final Map<UUID, Walker> WALKERS = new HashMap<>();
    private static ClientLevel currentLevel;

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        PRINTS.clear();
        WALKERS.clear();
        currentLevel = null;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.level == null || mc.isPaused()) {
            return;
        }
        if (mc.level != currentLevel) {
            PRINTS.clear();
            WALKERS.clear();
            currentLevel = mc.level;
        }
        // Falling snow covers prints four times faster.
        int decay = mc.level.isRaining() ? 4 : 1;
        PRINTS.removeIf(p -> (p.life -= decay) <= 0);

        for (Player player : mc.level.players()) {
            step(mc.level, player);
        }
    }

    private static void step(ClientLevel level, LivingEntity entity) {
        if (!entity.onGround() || entity.isSpectator() || entity.isPassenger()) {
            return;
        }
        Walker walker = WALKERS.computeIfAbsent(entity.getUUID(), id -> new Walker());
        Vec3 now = entity.position();
        if (walker.last != null && walker.last.distanceToSqr(now) < STRIDE * STRIDE) {
            return;
        }
        Vec3 before = walker.last;
        walker.last = now;
        if (before == null || before.distanceToSqr(now) > 9.0) {
            return;
        }
        float yaw = (float) Math.atan2(now.z - before.z, now.x - before.x);
        walker.left = !walker.left;
        double side = walker.left ? 0.13 : -0.13;
        double x = now.x - Math.sin(yaw) * side;
        double z = now.z + Math.cos(yaw) * side;

        BlockPos pos = BlockPos.containing(x, now.y + 0.01, z);
        BlockState state = level.getBlockState(pos);
        double y;
        if (state.is(Blocks.SNOW)) {
            y = pos.getY() + state.getValue(SnowLayerBlock.LAYERS) / 8.0;
        } else if (state.isAir() && level.getBlockState(pos.below()).is(Blocks.SNOW_BLOCK)) {
            y = pos.getY();
        } else {
            return;
        }
        if (PRINTS.size() >= MAX) {
            PRINTS.remove(0);
        }
        PRINTS.add(new Print(x, y + 0.003, z, yaw));
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || PRINTS.isEmpty()) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        Matrix4f matrix = pose.last().pose();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (Print p : PRINTS) {
            double px = p.x - camera.x;
            double py = p.y - camera.y;
            double pz = p.z - camera.z;
            int alpha = (int) (110 * Math.min(1.0F, p.life / 200.0F));
            float fx = (float) Math.cos(p.yaw) * 0.16F;
            float fz = (float) Math.sin(p.yaw) * 0.16F;
            float sx = (float) -Math.sin(p.yaw) * 0.08F;
            float sz = (float) Math.cos(p.yaw) * 0.08F;
            vertex(buffer, matrix, px + fx + sx, py, pz + fz + sz, alpha);
            vertex(buffer, matrix, px + fx - sx, py, pz + fz - sz, alpha);
            vertex(buffer, matrix, px - fx - sx, py, pz - fz - sz, alpha);
            vertex(buffer, matrix, px - fx + sx, py, pz - fz + sz, alpha);
        }
        tesselator.end();

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        pose.popPose();
    }

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, double x, double y, double z, int alpha) {
        buffer.vertex(matrix, (float) x, (float) y, (float) z).color(90, 110, 140, alpha).endVertex();
    }
}
