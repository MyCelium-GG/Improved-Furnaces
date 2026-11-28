package my.celium.org.improvedfurnaces.net;

import my.celium.org.improvedfurnaces.ImprovedFurnacesMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Client to server: look at (or act on) the furnaces within {@code radius} blocks. Sent twice a second
 * while a furnace screen is open, and once per button click. The server clamps the radius.
 */
public record FurnaceRequest(int action, int radius) implements CustomPacketPayload {
    /** Only report. */
    public static final int QUERY = 0;
    /** Take every finished item into the inventory, with its XP. */
    public static final int COLLECT = 1;
    /** Put fuel from the inventory into furnaces that will run out. */
    public static final int REFUEL = 2;

    public static final Type<FurnaceRequest> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ImprovedFurnacesMod.ID, "request"));
    public static final StreamCodec<FriendlyByteBuf, FurnaceRequest> CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeVarInt(packet.action);
                buf.writeVarInt(packet.radius);
            },
            buf -> new FurnaceRequest(buf.readVarInt(), buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
