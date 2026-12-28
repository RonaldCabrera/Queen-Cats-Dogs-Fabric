package net.pevori.queencats.gui.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.HumanoidAnimalEntity;
import net.pevori.queencats.gui.menu.HumanoidAnimalMenu;

public class HumanoidAnimalScreen extends AbstractContainerScreen<HumanoidAnimalMenu> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "textures/gui/container/humanoid_animal.png");
    private static final int TEXTURE_SIZE = 256;

    private final HumanoidAnimalEntity entity;

    public HumanoidAnimalScreen(HumanoidAnimalMenu handler, Inventory inventory, Component text) {
        super(handler, inventory, text);
        this.entity = handler.getEntity();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        int x = this.leftPos;
        int y = this.topPos;

        // TODO: Add weapon slot eventually.

        // Draws the background of the inventory.
        this.drawPart(graphics, x, y, 0, 0, this.imageWidth, this.imageHeight);

        // Draws the entity inventory slots.
        this.drawPart(graphics, x + 61, y + 17, 0, this.imageHeight, 6 * 18, 54);

        // Draws the player inventory and hotbar slots.
        this.drawPart(graphics, x + 7, y + 35, 0, this.imageHeight + 54, 18, 18);

        // Draws the entity render in the black box.
        InventoryScreen.extractEntityInInventoryFollowsMouse(
                graphics,
                x + 12,
                y + 8,
                x + 72,
                y + 74,
                20,
                0.0625F,
                mouseX,
                mouseY,
                this.entity
        );
    }

    private void drawPart(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, u, v, width, height, TEXTURE_SIZE, TEXTURE_SIZE);
    }
}
