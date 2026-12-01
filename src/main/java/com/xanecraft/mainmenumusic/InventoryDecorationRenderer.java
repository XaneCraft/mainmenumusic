
package com.xanecraft.mainmenumusic;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = "mainmenumusic", value = Dist.CLIENT)
public class InventoryDecorationRenderer {

    private static final Identifier DECORATION =
            Identifier.fromNamespaceAndPath(
                    "minecraft",
                    "textures/gui/inventory_decorations.png"
            );

    @SubscribeEvent
    public static void onInventoryRender(ScreenEvent.Render.Post event) {

        // Only display decorations on the regular player inventory.
        if (!(event.getScreen() instanceof InventoryScreen screen)) {
            return;
        }

        GuiGraphicsExtractor graphics = event.getGuiGraphics();

        int x = screen.getLeftPos();
        int y = screen.getTopPos();

        // Draw the transparent decoration over the inventory.
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                DECORATION,
                x,
                y,
                0,
                0,
                176,
                166,
                256,
                256
        );
    }
}
