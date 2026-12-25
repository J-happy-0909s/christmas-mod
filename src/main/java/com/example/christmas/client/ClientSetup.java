package com.example.christmas.client;

import com.example.christmas.ChristmasMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChristmasMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ChristmasMod.LIGHTS_ENTITY.get(), StringLightsRenderer::new);
        event.registerEntityRenderer(ChristmasMod.SNOWBALL_ENTITY.get(), BigSnowballRenderer::new);
        event.registerEntityRenderer(ChristmasMod.SANTA_ENTITY.get(), SantaSleighRenderer::new);
    }
}
