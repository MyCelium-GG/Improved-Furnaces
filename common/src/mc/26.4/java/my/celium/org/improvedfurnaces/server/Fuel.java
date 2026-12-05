package my.celium.org.improvedfurnaces.server;

import my.celium.org.improvedfurnaces.mixin.FuelInvoker;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/** Fuel questions, answered the 26.3 way (the cooking_fuel item component). One copy per Minecraft line. */
final class Fuel {
    private Fuel() {
    }

    static boolean isFuel(ServerLevel level, ItemStack stack) {
        return !stack.isEmpty() && stack.has(DataComponents.COOKING_FUEL);
    }

    /** Ticks one {@code stack} item burns in {@code furnace}. */
    static int burnTicks(ServerLevel level, AbstractFurnaceBlockEntity furnace, ItemStack stack) {
        return stack.isEmpty() ? 0 : ((FuelInvoker) furnace).improvedfurnaces$burnDuration(level, stack);
    }
}
