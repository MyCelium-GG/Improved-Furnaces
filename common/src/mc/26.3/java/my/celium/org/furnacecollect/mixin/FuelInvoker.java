package my.celium.org.furnacecollect.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** How long one fuel item burns in this furnace. The 26.3 copy: fuel is an item component there. */
@Mixin(AbstractFurnaceBlockEntity.class)
public interface FuelInvoker {
    @Invoker("getBurnDuration")
    int furnacecollect$burnDuration(ServerLevel level, ItemStack stack);
}
