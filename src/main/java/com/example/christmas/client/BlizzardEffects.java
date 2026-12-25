package com.example.christmas.client;

import com.example.christmas.Blizzard;
import com.example.christmas.ChristmasMod;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Thick fog and wind-blown snow during a blizzard. */
@Mod.EventBusSubscriber(modid = ChristmasMod.ID, value = Dist.CLIENT)
public class BlizzardEffects {
    private static float strength;

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        boolean inside = Blizzard.at(mc.level, mc.player.blockPosition());
        // Fade in and out over about three seconds.
        strength = Math.max(0F, Math.min(1F, strength + (inside ? 0.017F : -0.017F)));
        if (!inside) {
            return;
        }
        RandomSource random = mc.level.random;
        for (int i = 0; i < 40 * strength; i++) {
            mc.level.addParticle(ParticleTypes.SNOWFLAKE,
                    mc.player.getX() - 6 + random.nextDouble() * 16,
                    mc.player.getY() + random.nextDouble() * 6 - 1,
                    mc.player.getZ() - 8 + random.nextDouble() * 16,
                    -0.45, -0.06, 0.08);
        }
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog event) {
        if (strength <= 0F || event.getType() != FogType.NONE) {
            return;
        }
        float far = event.getFarPlaneDistance();
        event.setFarPlaneDistance(far + (Math.min(far, 28F) - far) * strength);
        event.setNearPlaneDistance(event.getNearPlaneDistance() * (1F - strength));
        event.setCanceled(true);
    }
}
