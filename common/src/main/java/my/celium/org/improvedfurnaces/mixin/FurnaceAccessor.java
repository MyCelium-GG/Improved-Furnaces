package my.celium.org.improvedfurnaces.mixin;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read access to a furnace's timers and the recipes whose XP has not been handed out yet. Same names on 26.1-26.3. */
@Mixin(AbstractFurnaceBlockEntity.class)
public interface FurnaceAccessor {
    @Accessor("litTimeRemaining")
    int improvedfurnaces$litTimeRemaining();

    @Accessor("cookingTimer")
    int improvedfurnaces$cookingTimer();

    @Accessor("cookingTotalTime")
    int improvedfurnaces$cookingTotalTime();

    @Accessor("recipesUsed")
    Reference2IntOpenHashMap<ResourceKey<Recipe<?>>> improvedfurnaces$recipesUsed();
}
