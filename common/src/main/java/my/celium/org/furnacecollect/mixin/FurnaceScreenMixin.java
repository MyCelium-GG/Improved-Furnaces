package my.celium.org.furnacecollect.mixin;

import my.celium.org.furnacecollect.FurnaceGate;
import my.celium.org.furnacecollect.client.FurnacePanels;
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
 * Adds the Furnace Collect panels to the furnace, blast furnace and smoker screens (they share this
 * class): the buttons in {@code init}, the panels drawn right after the furnace's own background.
 */
@Mixin(AbstractFurnaceScreen.class)
abstract class FurnaceScreenMixin<T extends AbstractFurnaceMenu> extends AbstractContainerScreen<T>
        implements FurnacePanels.Holder {
    @Unique
    private FurnacePanels furnacecollect$panels;

    private FurnaceScreenMixin(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void furnacecollect$init(CallbackInfo info) {
        if (!FurnaceGate.ready()) {
            return;
        }
        furnacecollect$panels = FurnacePanels.create(this.imageHeight);
        if (furnacecollect$panels != null) {
            for (AbstractWidget widget : furnacecollect$panels.widgets()) {
                addRenderableWidget(widget);
            }
        }
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void furnacecollect$draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo info) {
        if (furnacecollect$panels != null) {
            boolean bookOpen = ((Object) this instanceof RecipeBookScreenAccessor book)
                    && book.furnacecollect$recipeBook().isVisible();
            furnacecollect$panels.draw(graphics, mouseX, mouseY, this.leftPos, this.topPos, this.imageWidth, this.width, bookOpen);
        }
    }

    @Override
    public FurnacePanels furnacecollect$panels() {
        return furnacecollect$panels;
    }
}
