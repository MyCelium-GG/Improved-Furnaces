package my.celium.org.improvedfurnaces.mixin;

import my.celium.org.improvedfurnaces.FurnaceGate;
import my.celium.org.improvedfurnaces.client.FurnacePanels;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the Improved Furnaces panels to the furnace, blast furnace and smoker screens (they share this
 * class): the buttons in {@code init}, the panels drawn right after the furnace's own background.
 * This copy: 26.4, where drawing hooks read the mouse from the extractor.
 */
@Mixin(AbstractFurnaceScreen.class)
abstract class FurnaceScreenMixin<T extends AbstractFurnaceMenu> extends AbstractContainerScreen<T>
        implements FurnacePanels.Holder {
    @Unique
    private FurnacePanels improvedfurnaces$panels;

    private FurnaceScreenMixin(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void improvedfurnaces$init(CallbackInfo info) {
        if (!FurnaceGate.ready()) {
            return;
        }
        improvedfurnaces$panels = FurnacePanels.create(this.imageHeight);
        if (improvedfurnaces$panels != null) {
            for (AbstractWidget widget : improvedfurnaces$panels.widgets()) {
                addRenderableWidget(widget);
            }
        }
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void improvedfurnaces$draw(GuiGraphicsExtractor graphics, CallbackInfo info) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        if (improvedfurnaces$panels != null) {
            boolean bookOpen = ((Object) this instanceof RecipeBookScreenAccessor book)
                    && book.improvedfurnaces$recipeBook().isVisible();
            improvedfurnaces$panels.draw(graphics, mouseX, mouseY, this.leftPos, this.topPos, this.imageWidth, this.width, bookOpen);
        }
    }

    @Override
    public FurnacePanels improvedfurnaces$panels() {
        return improvedfurnaces$panels;
    }
}
