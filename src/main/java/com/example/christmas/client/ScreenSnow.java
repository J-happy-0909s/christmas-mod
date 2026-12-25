package com.example.christmas.client;

import com.example.christmas.ChristmasMod;
import java.util.Random;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Snow falling over menu screens, in three depth layers with a slowly changing wind. */
@Mod.EventBusSubscriber(modid = ChristmasMod.ID, value = Dist.CLIENT)
public class ScreenSnow {
    private static final int COUNT = 140;
    // Positions are fractions of the screen, so resizing keeps the flakes spread out.
    private static final float[] X = new float[COUNT];
    private static final float[] Y = new float[COUNT];
    private static final float[] PHASE = new float[COUNT];
    private static long lastFrame;

    static {
        Random random = new Random();
        for (int i = 0; i < COUNT; i++) {
            X[i] = random.nextFloat();
            Y[i] = random.nextFloat();
            PHASE[i] = random.nextFloat() * 6.2832F;
        }
    }

    // HIGH: drawn before ButtonSnow, so shaken-off snow stays in front.
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRender(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        // Keep inventories and chat clear.
        if (screen instanceof AbstractContainerScreen<?> || screen instanceof ChatScreen) {
            return;
        }
        long now = Util.getMillis();
        float delta = Math.min((now - lastFrame) / 1000F, 0.05F);
        lastFrame = now;
        float wind = (float) Math.sin(now / 7000.0) * 12F;

        GuiGraphics g = event.getGuiGraphics();
        g.pose().pushPose();
        g.pose().translate(0, 0, 190);
        for (int i = 0; i < COUNT; i++) {
            int layer = i % 3; // 0 far, 1 middle, 2 near
            float fall = 12F + layer * 9F;
            float sway = (float) Math.sin(now / 900.0 + PHASE[i]) * (3F + layer * 2F);
            Y[i] += fall * delta / screen.height;
            X[i] += wind * (0.4F + layer * 0.3F) * delta / screen.width;
            if (Y[i] > 1F) {
                Y[i] -= 1F;
            }
            X[i] -= (float) Math.floor(X[i]);

            int x = (int) (X[i] * screen.width + sway);
            int y = (int) (Y[i] * screen.height);
            if (layer == 2) {
                g.fill(x - 1, y, x + 2, y + 1, 0xD0FFFFFF);
                g.fill(x, y - 1, x + 1, y + 2, 0xD0FFFFFF);
            } else {
                g.fill(x, y, x + 1, y + 1, layer == 1 ? 0xB0FFFFFF : 0x70FFFFFF);
            }
        }
        g.pose().popPose();
    }
}
