package my.celium.org.improvedfurnaces.server;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import my.celium.org.improvedfurnaces.ImprovedFurnacesMod;
import my.celium.org.improvedfurnaces.mixin.FurnaceAccessor;
import my.celium.org.improvedfurnaces.net.FurnaceRequest;
import my.celium.org.improvedfurnaces.net.FurnaceStatus;
import my.celium.org.network.MycelNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * The server part: answers the panels' requests. It looks at furnaces, blast furnaces and smokers
 * within the radius around the player (a cube, loaded chunks only), sums them up, and on a click
 * collects their output into the player's inventory (with the XP, exactly as taking it by hand) or
 * tops up their fuel from the player's inventory.
 */
public final class FurnaceServer {
    /** Slots of every furnace-type block entity. */
    private static final int INPUT = 0;
    private static final int FUEL = 1;
    private static final int RESULT = 2;
    /** Vanilla's cook time when nothing has set one yet. */
    private static final int DEFAULT_COOK_TICKS = 200;
    /** Ticks between two clicks the server accepts from one player. */
    private static final int CLICK_COOLDOWN = 5;

    private static final Map<UUID, Integer> LAST_CLICK = new HashMap<>();

    private FurnaceServer() {
    }

    /** On the server thread, for one request. */
    public static void handle(ServerPlayer player, FurnaceRequest request) {
        if (player == null || !ImprovedFurnacesMod.isModEnabled()) {
            return;
        }
        try {
            ServerLevel level = player.level();
            int max = ImprovedFurnacesMod.maxRadius.get();
            int radius = Math.clamp(request.radius(), 1, max);
            List<AbstractFurnaceBlockEntity> furnaces = find(level, player, radius);
            String result = "";
            int amount = 0;
            if (request.action() != FurnaceRequest.QUERY) {
                int now = level.getServer().getTickCount();
                Integer last = LAST_CLICK.get(player.getUUID());
                if (last != null && now - last < CLICK_COOLDOWN && now >= last) {
                    return;
                }
                LAST_CLICK.put(player.getUUID(), now);
                // Clicks only touch furnaces the player could open by hand: not inside spawn protection
                // (or whatever else the server or a claim mod blocks through mayInteract).
                List<AbstractFurnaceBlockEntity> usable = furnaces.stream()
                        .filter(furnace -> level.mayInteract(player, furnace.getBlockPos()))
                        .toList();
                if (player.isSpectator()) {
                    result = "spectator";
                } else if (request.action() == FurnaceRequest.COLLECT) {
                    if (!ImprovedFurnacesMod.allowCollect.get()) {
                        result = "collect_off";
                    } else {
                        int[] done = collect(player, usable);
                        amount = done[0];
                        result = done[0] == 0 ? (done[1] > 0 ? "inventory_full" : "nothing_ready")
                                : done[1] > 0 ? "collected_full" : "collected";
                    }
                } else if (request.action() == FurnaceRequest.REFUEL) {
                    if (!ImprovedFurnacesMod.allowRefuel.get()) {
                        result = "refuel_off";
                    } else {
                        int[] done = refuel(level, player, usable);
                        amount = done[0];
                        result = done[0] > 0 ? "refueled" : done[1] > 0 ? "no_fuel_items" : "fuel_enough";
                    }
                }
                ImprovedFurnacesMod.debug("{} clicked {} at radius {}: {} furnaces, {} {}", player.getName().getString(),
                        request.action(), radius, furnaces.size(), result, amount);
            }
            if (MycelNetwork.canSend(player, ImprovedFurnacesMod.status)) {
                MycelNetwork.sendToPlayer(player, ImprovedFurnacesMod.status, status(level, furnaces, radius, max, result, amount));
            }
        } catch (RuntimeException e) {
            ImprovedFurnacesMod.debug("Request failed: {}", e.toString());
        }
    }

    /** Furnaces within {@code radius} blocks on every axis, nearest first. */
    static List<AbstractFurnaceBlockEntity> find(ServerLevel level, ServerPlayer player, int radius) {
        BlockPos center = player.blockPosition();
        List<AbstractFurnaceBlockEntity> found = new ArrayList<>();
        for (int cx = (center.getX() - radius) >> 4; cx <= (center.getX() + radius) >> 4; cx++) {
            for (int cz = (center.getZ() - radius) >> 4; cz <= (center.getZ() + radius) >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    if (entity instanceof AbstractFurnaceBlockEntity furnace && !furnace.isRemoved()) {
                        BlockPos pos = furnace.getBlockPos();
                        if (Math.abs(pos.getX() - center.getX()) <= radius && Math.abs(pos.getY() - center.getY()) <= radius
                                && Math.abs(pos.getZ() - center.getZ()) <= radius) {
                            found.add(furnace);
                        }
                    }
                }
            }
        }
        found.sort(Comparator.comparingDouble(furnace -> furnace.getBlockPos().distToCenterSqr(player.position())));
        return found;
    }

    static FurnaceStatus status(ServerLevel level, List<AbstractFurnaceBlockEntity> furnaces, int radius, int max,
            String result, int amount) {
        int active = 0;
        int toSmelt = 0;
        int ready = 0;
        float xp = 0;
        int ticksLeft = 0;
        int noFuel = 0;
        int full = 0;
        Map<String, Integer> smelting = new LinkedHashMap<>();
        for (AbstractFurnaceBlockEntity furnace : furnaces) {
            ItemStack input = furnace.getItem(INPUT);
            ItemStack output = furnace.getItem(RESULT);
            ready += output.getCount();
            xp += pendingXp(level, furnace);
            if (!output.isEmpty() && output.getCount() >= output.getMaxStackSize()) {
                full++;
            }
            if (input.isEmpty()) {
                continue;
            }
            active++;
            toSmelt += input.getCount();
            smelting.merge(BuiltInRegistries.ITEM.getKey(input.getItem()).toString(), input.getCount(), Integer::sum);
            int needed = ticksNeeded(furnace);
            ticksLeft = Math.max(ticksLeft, needed);
            if (burnAvailable(level, furnace) < needed) {
                noFuel++;
            }
        }
        List<FurnaceStatus.Entry> entries = new ArrayList<>();
        smelting.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(FurnaceStatus.MAX_ENTRIES)
                .forEach(entry -> entries.add(new FurnaceStatus.Entry(entry.getKey(), entry.getValue())));
        return new FurnaceStatus(radius, max, furnaces.size(), active, toSmelt, ready, xp, ticksLeft, noFuel, full, entries,
                result, amount);
    }

    /** Ticks until this furnace has smelted everything in its input slot, if fuel lasts. */
    static int ticksNeeded(AbstractFurnaceBlockEntity furnace) {
        ItemStack input = furnace.getItem(INPUT);
        if (input.isEmpty()) {
            return 0;
        }
        FurnaceAccessor fields = (FurnaceAccessor) furnace;
        int perItem = fields.improvedfurnaces$cookingTotalTime() > 0 ? fields.improvedfurnaces$cookingTotalTime() : DEFAULT_COOK_TICKS;
        int current = Math.max(0, perItem - fields.improvedfurnaces$cookingTimer());
        return current + (input.getCount() - 1) * perItem;
    }

    /** Ticks of burning left: what is lit now plus the fuel in the fuel slot. */
    static int burnAvailable(ServerLevel level, AbstractFurnaceBlockEntity furnace) {
        ItemStack fuel = furnace.getItem(FUEL);
        long total = ((FurnaceAccessor) furnace).improvedfurnaces$litTimeRemaining()
                + (long) fuel.getCount() * Fuel.burnTicks(level, furnace, fuel);
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    /** XP this furnace hands out the next time its output is taken. */
    static float pendingXp(ServerLevel level, AbstractFurnaceBlockEntity furnace) {
        float xp = 0;
        for (Reference2IntMap.Entry<ResourceKey<Recipe<?>>> entry
                : ((FurnaceAccessor) furnace).improvedfurnaces$recipesUsed().reference2IntEntrySet()) {
            var recipe = level.recipeAccess().byKey(entry.getKey());
            if (recipe.isPresent() && recipe.get().value() instanceof AbstractCookingRecipe cooking) {
                xp += cooking.experience() * entry.getIntValue();
            }
        }
        return xp;
    }

    /** Returns {items taken, furnaces that kept items because the inventory was full}. */
    static int[] collect(ServerPlayer player, List<AbstractFurnaceBlockEntity> furnaces) {
        int taken = 0;
        int left = 0;
        Inventory inventory = player.getInventory();
        for (AbstractFurnaceBlockEntity furnace : furnaces) {
            ItemStack output = furnace.getItem(RESULT);
            if (output.isEmpty()) {
                continue;
            }
            ItemStack moving = output.copy();
            int before = moving.getCount();
            inventory.add(moving);
            int moved = before - moving.getCount();
            if (moving.getCount() > 0) {
                left++;
            }
            if (moved <= 0) {
                continue;
            }
            // Same as taking it from the output slot by hand: stats, item hooks, recipes and the XP orbs.
            output.copyWithCount(moved).onCraftedBy(player, moved);
            output.shrink(moved);
            furnace.setItem(RESULT, output.isEmpty() ? ItemStack.EMPTY : output);
            furnace.awardUsedRecipesAndPopExperience(player);
            furnace.setChanged();
            taken += moved;
        }
        if (taken > 0) {
            inventory.setChanged();
            player.containerMenu.broadcastChanges();
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP,
                    SoundSource.PLAYERS, 0.3f, 1.2f);
        }
        return new int[] {taken, left};
    }

    /**
     * Gives each furnace that would run out enough fuel from the player's main inventory to finish
     * its input, as far as the fuel slot holds. Uses the fuel already in the slot when the player
     * has it, otherwise the longest burning fuel the player carries (never the item being smelted,
     * never buckets). Returns {furnaces refueled, furnaces that needed fuel}.
     */
    static int[] refuel(ServerLevel level, ServerPlayer player, List<AbstractFurnaceBlockEntity> furnaces) {
        int refueled = 0;
        int needing = 0;
        Inventory inventory = player.getInventory();
        for (AbstractFurnaceBlockEntity furnace : furnaces) {
            ItemStack input = furnace.getItem(INPUT);
            if (input.isEmpty()) {
                continue;
            }
            int missing = ticksNeeded(furnace) - burnAvailable(level, furnace);
            if (missing <= 0) {
                continue;
            }
            needing++;
            ItemStack slot = furnace.getItem(FUEL);
            int from = pickFuel(level, furnace, inventory, slot, input);
            if (from < 0) {
                continue;
            }
            ItemStack source = inventory.getItem(from);
            int burn = Fuel.burnTicks(level, furnace, source);
            if (burn <= 0) {
                continue;
            }
            int room = slot.isEmpty() ? source.getMaxStackSize() : slot.getMaxStackSize() - slot.getCount();
            int want = Math.min(room, (missing + burn - 1) / burn);
            int given = 0;
            // Take from every stack of the same fuel, so one click finishes the job.
            for (int i = 0; i < Inventory.INVENTORY_SIZE && given < want; i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, source)) {
                    int n = Math.min(want - given, stack.getCount());
                    if (slot.isEmpty()) {
                        slot = stack.copyWithCount(n);
                    } else {
                        slot.grow(n);
                    }
                    stack.shrink(n);
                    given += n;
                }
            }
            if (given > 0) {
                furnace.setItem(FUEL, slot);
                furnace.setChanged();
                refueled++;
            }
        }
        if (refueled > 0) {
            inventory.setChanged();
            player.containerMenu.broadcastChanges();
        }
        return new int[] {refueled, needing};
    }

    /** Inventory slot of the fuel to use, or -1. */
    private static int pickFuel(ServerLevel level, AbstractFurnaceBlockEntity furnace, Inventory inventory, ItemStack slot,
            ItemStack input) {
        int best = -1;
        int bestBurn = 0;
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty() || !Fuel.isFuel(level, stack) || stack.getItem().getCraftingRemainder() != null
                    || ItemStack.isSameItemSameComponents(stack, input)) {
                continue;
            }
            if (!slot.isEmpty()) {
                if (ItemStack.isSameItemSameComponents(stack, slot)) {
                    return i;
                }
                continue;
            }
            int burn = Fuel.burnTicks(level, furnace, stack);
            if (burn > bestBurn) {
                best = i;
                bestBurn = burn;
            }
        }
        return best;
    }

    /** Forgets click times when a player leaves. */
    public static void forget(UUID player) {
        LAST_CLICK.remove(player);
    }
}
