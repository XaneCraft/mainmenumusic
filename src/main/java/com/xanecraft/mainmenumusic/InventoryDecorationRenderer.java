
package com.xanecraft.mainmenumusic;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = "mainmenumusic", value = Dist.CLIENT)
public class InventoryDecorationRenderer {

    private static final Identifier INVENTORY_DECORATION =
            Identifier.fromNamespaceAndPath(
                    "minecraft",
                    "textures/gui/inventory_decorations.png"
            );

    private static final Identifier CRAFTING_DECORATION =
            Identifier.fromNamespaceAndPath(
                    "minecraft",
                    "textures/gui/crafting_table_decorations.png"
            );

    @SubscribeEvent
    public static void onInventoryRender(ScreenEvent.Render.Post event) {

        GuiGraphicsExtractor graphics = event.getGuiGraphics();

        // Player inventory screen
        if (event.getScreen() instanceof InventoryScreen screen) {

            int x = screen.getLeftPos();
            int y = screen.getTopPos();

            // Original inventory decorations
            drawDecoration(graphics, INVENTORY_DECORATION, x, y);

            // Crafting decorations for the 2x2 grid
            drawDecoration(graphics, CRAFTING_DECORATION, x, y);
        }

        // Regular crafting table screen
        else if (event.getScreen() instanceof CraftingScreen screen) {

            int x = screen.getLeftPos();
            int y = screen.getTopPos();

            // Crafting decorations for the 3x3 grid
            drawDecoration(graphics, CRAFTING_DECORATION, x, y);
        }
    }

    private static void drawDecoration(
            GuiGraphicsExtractor graphics,
            Identifier texture,
            int x,
            int y
    ) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                texture,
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
