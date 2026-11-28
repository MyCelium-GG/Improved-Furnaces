package my.celium.org.improvedfurnaces.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FuelValues;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** How long one fuel item burns in this furnace (blast furnaces and smokers halve it). The 26.2 copy. */
@Mixin(AbstractFurnaceBlockEntity.class)
public interface FuelInvoker {
    @Invoker("getBurnDuration")
    int improvedfurnaces$burnDuration(FuelValues fuelValues, ItemStack stack);
}
