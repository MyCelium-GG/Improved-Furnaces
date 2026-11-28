package my.celium.org.improvedfurnaces.net;

import java.util.ArrayList;
import java.util.List;

import my.celium.org.improvedfurnaces.ImprovedFurnacesMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Server to client: the furnaces within the radius, summed up, and what the last click did.
 *
 * @param radius     the radius the server used (after clamping)
 * @param maxRadius  the largest radius this server allows
 * @param furnaces   furnaces, blast furnaces and smokers found
 * @param active     how many of them have something to smelt
 * @param toSmelt    items waiting in the input slots
 * @param ready      finished items waiting in the output slots
 * @param xp         experience the finished items give when collected
 * @param ticksLeft  until the slowest furnace is done (they all run at once)
 * @param noFuel     furnaces that will stop before their input is used up
 * @param full       furnaces whose output slot is full, so they wait
 * @param smelting   what is in the input slots, largest first
 * @param result     what the last click did ({@code ""} when this is a plain update), see the lang file
 * @param amount     the number that goes with {@code result}
 */
public record FurnaceStatus(int radius, int maxRadius, int furnaces, int active, int toSmelt, int ready, float xp,
        int ticksLeft, int noFuel, int full, List<Entry> smelting, String result, int amount) implements CustomPacketPayload {
    public static final int MAX_ENTRIES = 5;

    /** One kind of item being smelted: its registry id and how many. */
    public record Entry(String item, int count) {
    }

    public static final Type<FurnaceStatus> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ImprovedFurnacesMod.ID, "status"));
    public static final StreamCodec<FriendlyByteBuf, FurnaceStatus> CODEC = StreamCodec.of(
            (buf, s) -> {
                buf.writeVarInt(s.radius);
                buf.writeVarInt(s.maxRadius);
                buf.writeVarInt(s.furnaces);
                buf.writeVarInt(s.active);
                buf.writeVarInt(s.toSmelt);
                buf.writeVarInt(s.ready);
                buf.writeFloat(s.xp);
                buf.writeVarInt(s.ticksLeft);
                buf.writeVarInt(s.noFuel);
                buf.writeVarInt(s.full);
                buf.writeVarInt(Math.min(MAX_ENTRIES, s.smelting.size()));
                for (int i = 0; i < Math.min(MAX_ENTRIES, s.smelting.size()); i++) {
                    buf.writeUtf(s.smelting.get(i).item, 256);
                    buf.writeVarInt(s.smelting.get(i).count);
                }
                buf.writeUtf(s.result, 64);
                buf.writeVarInt(s.amount);
            },
            buf -> {
                int radius = buf.readVarInt();
                int maxRadius = buf.readVarInt();
                int furnaces = buf.readVarInt();
                int active = buf.readVarInt();
                int toSmelt = buf.readVarInt();
                int ready = buf.readVarInt();
                float xp = buf.readFloat();
                int ticksLeft = buf.readVarInt();
                int noFuel = buf.readVarInt();
                int full = buf.readVarInt();
                int size = Math.min(MAX_ENTRIES, buf.readVarInt());
                List<Entry> smelting = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    smelting.add(new Entry(buf.readUtf(256), buf.readVarInt()));
                }
                return new FurnaceStatus(radius, maxRadius, furnaces, active, toSmelt, ready, xp, ticksLeft, noFuel, full,
                        smelting, buf.readUtf(64), buf.readVarInt());
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
