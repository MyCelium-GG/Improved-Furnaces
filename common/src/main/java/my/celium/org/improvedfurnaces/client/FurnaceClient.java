package my.celium.org.improvedfurnaces.client;

import my.celium.org.improvedfurnaces.ImprovedFurnacesMod;
import my.celium.org.improvedfurnaces.net.FurnaceRequest;
import my.celium.org.improvedfurnaces.net.FurnaceStatus;
import my.celium.org.network.MycelNetwork;
import net.minecraft.util.Util;

/** What the client knows about the furnaces around it: the server's last answer and the last click. Client only. */
public final class FurnaceClient {
    /** How often an open furnace screen asks for fresh numbers. */
    static final long QUERY_EVERY_MS = 500;
    /** How long the last click's message stays. */
    static final long RESULT_SHOWN_MS = 6000;

    private static FurnaceStatus last;
    private static long lastReceived;
    private static long lastQuery;
    private static String result = "";
    private static int resultAmount;
    private static long resultAt;
    /** The radius being dragged on the slider, not saved yet; 0 when not dragging. */
    private static int previewRadius;
    /** Fastest asking rate while dragging. */
    static final long PREVIEW_EVERY_MS = 150;

    private FurnaceClient() {
    }

    /** On the client thread when the server answers. */
    public static void receive(FurnaceStatus status) {
        last = status;
        lastReceived = Util.getMillis();
        if (!status.result().isEmpty()) {
            result = status.result();
            resultAmount = status.amount();
            resultAt = lastReceived;
        }
    }

    /** Whether the server has Improved Furnaces (always true in singleplayer). */
    static boolean serverHasMod() {
        try {
            return ImprovedFurnacesMod.request != null && MycelNetwork.canSendToServer(ImprovedFurnacesMod.request);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Asks for fresh numbers if the last ask is old enough. Called every frame while a furnace screen is open. */
    static void queryIfDue() {
        long now = Util.getMillis();
        if (now - lastQuery >= QUERY_EVERY_MS) {
            send(FurnaceRequest.QUERY);
        }
    }

    static void send(int action) {
        if (!serverHasMod()) {
            return;
        }
        lastQuery = Util.getMillis();
        int radius = previewRadius > 0 ? previewRadius : ImprovedFurnacesMod.radius.get();
        MycelNetwork.sendToServer(ImprovedFurnacesMod.request, new FurnaceRequest(action, radius));
    }

    /** While the slider is dragged: ask with that radius (a few times a second at most). 0 ends it. */
    static void preview(int radius) {
        int old = previewRadius;
        previewRadius = radius;
        if (radius > 0 && radius != old && Util.getMillis() - lastQuery >= PREVIEW_EVERY_MS) {
            send(FurnaceRequest.QUERY);
        }
    }

    /** The last answer, or {@code null} before the first one. */
    static FurnaceStatus status() {
        return last;
    }

    /** The last click's message key, or {@code ""} once it is old. */
    static String result() {
        return Util.getMillis() - resultAt < RESULT_SHOWN_MS ? result : "";
    }

    static int resultAmount() {
        return resultAmount;
    }

    /** Forgets everything, e.g. when leaving a world. */
    public static void clear() {
        last = null;
        result = "";
        lastQuery = 0;
        previewRadius = 0;
    }
}
