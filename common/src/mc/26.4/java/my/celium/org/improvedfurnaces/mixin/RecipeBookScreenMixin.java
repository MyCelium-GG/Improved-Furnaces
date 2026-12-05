package my.celium.org.improvedfurnaces.mixin;

import my.celium.org.improvedfurnaces.client.FurnacePanels;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A click on a Improved Furnaces panel is not a click outside the screen, so it never throws the carried item (this copy: 26.4). */
@Mixin(AbstractRecipeBookScreen.class)
abstract class RecipeBookScreenMixin {
    @Inject(method = "hasClickedOutside", at = @At("RETURN"), cancellable = true)
    private void improvedfurnaces$panelsAreInside(double mx, double my, CallbackInfoReturnable<Boolean> info) {
        if (info.getReturnValueZ() && (Object) this instanceof FurnacePanels.Holder holder && holder.improvedfurnaces$panels() != null
                && holder.improvedfurnaces$panels().contains(mx, my)) {
            info.setReturnValue(false);
        }
    }
}
