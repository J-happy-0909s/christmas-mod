package com.example.christmas.client;

import com.example.christmas.ChristmasMod;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Snow piles up on buttons left alone; hovering shakes it off. */
@Mod.EventBusSubscriber(modid = ChristmasMod.ID, value = Dist.CLIENT)
public class ButtonSnow {
    private static final float DELAY_MS = 4000F;
    private static final float FULL_MS = 30000F;
    private static final int MAX_HEIGHT = 6;

    private static final Map<AbstractWidget, Long> UNTOUCHED = new WeakHashMap<>();
    private static final List<Flake> FLAKES = new ArrayList<>();
    private static final Random RANDOM = new Random();
    private static long lastFrame;

    private static final class Flake {
        float x, y, vx, vy, age;

        Flake(float x, float y) {
            this.x = x;
            this.y = y;
            this.vx = (RANDOM.nextFloat() - 0.5F) * 40F;
            this.vy = RANDOM.nextFloat() * 20F;
        }
    }

    @SubscribeEvent
    public static void onOpen(ScreenEvent.Opening event) {
        FLAKES.clear();
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post event) {
        long now = Util.getMillis();
        float delta = Math.min((now - lastFrame) / 1000F, 0.05F);
        lastFrame = now;

        GuiGraphics g = event.getGuiGraphics();
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        for (GuiEventListener child : event.getScreen().children()) {
            visit(g, child, event.getMouseX(), event.getMouseY(), now);
        }
        FLAKES.removeIf(f -> {
            f.age += delta;
            f.vy += 120F * delta;
            f.x += f.vx * delta;
            f.y += f.vy * delta;
            g.fill((int) f.x, (int) f.y, (int) f.x + 1, (int) f.y + 1, 0xFFFFFFFF);
            return f.age > 0.8F;
        });
        g.pose().popPose();
    }

    private static void visit(GuiGraphics g, GuiEventListener element, int mouseX, int mouseY, long now) {
        // Scrolling lists keep off-screen widgets at stale positions, so skip them.
        if (element instanceof AbstractSelectionList<?>) {
            return;
        }
        if (element instanceof AbstractButton || element instanceof AbstractSliderButton) {
            draw(g, (AbstractWidget) element, mouseX, mouseY, now);
        } else if (element instanceof ContainerEventHandler container) {
            for (GuiEventListener child : container.children()) {
                visit(g, child, mouseX, mouseY, now);
            }
        }
    }

    private static void draw(GuiGraphics g, AbstractWidget widget, int mouseX, int mouseY, long now) {
        if (!widget.visible) {
            return;
        }
        int x = widget.getX();
        int y = widget.getY();
        int width = widget.getWidth();
        long since = UNTOUCHED.computeIfAbsent(widget, w -> now);

        boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y - 2 && mouseY < y + widget.getHeight();
        if (hovered) {
            if (height(now - since) > 0) {
                for (int i = 0; i < width / 4; i++) {
                    FLAKES.add(new Flake(x + RANDOM.nextInt(Math.max(1, width)), y));
                }
            }
            UNTOUCHED.put(widget, now);
            return;
        }

        int height = height(now - since);
        for (int column = 0; height > 0 && column < width; column += 2) {
            // Stable bumpy outline, thinner at both ends.
            int bump = Math.floorMod(column * 31 + y * 7, 5) / 2;
            int edge = Math.min(column, width - 1 - column) / 2 + 1;
            int h = Math.max(1, Math.min(height - bump, edge));
            int right = Math.min(x + column + 2, x + width);
            g.fill(x + column, y - h + 1, right, y + 1, 0xFFF4F9FF);
            g.fill(x + column, y + 1, right, y + 2, 0xFFBFD3EA);
        }
    }

    private static int height(long idleMs) {
        float progress = Math.max(0F, Math.min(1F, (idleMs - DELAY_MS) / FULL_MS));
        return (int) Math.ceil(progress * MAX_HEIGHT);
    }
}
