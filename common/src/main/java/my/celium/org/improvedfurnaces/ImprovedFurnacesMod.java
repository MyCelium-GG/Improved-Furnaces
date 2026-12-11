package my.celium.org.improvedfurnaces;

import my.celium.org.Mycel;
import my.celium.org.config.ConfigBuilder;
import my.celium.org.config.ConfigValue;
import my.celium.org.config.MycelConfig;
import my.celium.org.event.MycelEvents;
import my.celium.org.improvedfurnaces.net.FurnaceRequest;
import my.celium.org.improvedfurnaces.net.FurnaceStatus;
import my.celium.org.improvedfurnaces.server.FurnaceServer;
import my.celium.org.logging.MycelLog;
import my.celium.org.metadata.ModMetadata;
import my.celium.org.network.MycelNetwork;
import my.celium.org.network.PacketDefinition;

/**
 * Improved Furnaces: two panels beside every furnace, blast furnace and smoker. The left one shows what
 * all furnaces around you are doing (items left to smelt, what is smelting, XP waiting, time left,
 * furnaces out of fuel); the right one sets the radius, refuels them all from your inventory and
 * collects every finished item with one click.
 *
 * <p>The panels are client side; the work happens on the server, so the mod is needed on both
 * (singleplayer always has both). {@link #init()} registers metadata, config and the two packets.
 */
public final class ImprovedFurnacesMod {
    public static final String ID = "improvedfurnaces";

    public static final ModMetadata META = ModMetadata.builder(ID, "Improved Furnaces", "1.1.2")
            .author("MyCelium")
            .website("https://www.curseforge.com/minecraft/mc-mods/improved-furnaces")
            .updateUrl("https://wiki.mycelium-gg.org/updates/improvedfurnaces.json")
            .build();

    /** Largest radius any server allows; the slider never goes further. */
    public static final int RADIUS_LIMIT = 32;

    public static ConfigValue<Boolean> enabled;
    public static ConfigValue<Boolean> showInfo;
    public static ConfigValue<Boolean> showControls;
    public static ConfigValue<Integer> radius;
    public static ConfigValue<Integer> maxRadius;
    public static ConfigValue<Boolean> allowCollect;
    public static ConfigValue<Boolean> allowRefuel;
    public static ConfigValue<Boolean> debug;
    public static MycelConfig config;

    public static PacketDefinition<FurnaceRequest> request;
    public static PacketDefinition<FurnaceStatus> status;

    private ImprovedFurnacesMod() {
    }

    /** Called once from each loader's entrypoint, only when Mycel is installed. */
    public static void init() {
        Mycel.initialize();
        Mycel.registerMod(META);

        ConfigBuilder builder = Mycel.config(META);
        enabled = builder.booleanValue("enabled", true,
                "Whether the mod does anything at all.");
        showInfo = builder.booleanValue("showInfo", true,
                "Client: show the info panel on the left of furnace screens.");
        showControls = builder.booleanValue("showControls", true,
                "Client: show the panel with Collect All, Refill Fuel and the radius on the right of furnace screens.");
        radius = builder.intValue("radius", 8, 1, RADIUS_LIMIT,
                "Client: how many blocks around you furnaces are tracked. Also set with the slider in the panel.");
        maxRadius = builder.intValue("maxRadius", 16, 1, RADIUS_LIMIT,
                "Server: the largest radius players may use. Larger radii reach furnaces through walls further away.");
        allowCollect = builder.booleanValue("allowCollect", true,
                "Server: allow Collect All.");
        allowRefuel = builder.booleanValue("allowRefuel", true,
                "Server: allow Refill Fuel.");
        debug = builder.booleanValue("debug", false,
                "Log requests and what they did to the game log.");
        config = builder.build();

        request = PacketDefinition.toServer(FurnaceRequest.TYPE, FurnaceRequest.CODEC,
                (packet, context) -> FurnaceServer.handle(context.sender(), packet));
        status = PacketDefinition.toClient(FurnaceStatus.TYPE, FurnaceStatus.CODEC,
                (packet, context) -> my.celium.org.improvedfurnaces.client.FurnaceClient.receive(packet));
        MycelNetwork.register(META, request);
        MycelNetwork.register(META, status);
        MycelEvents.onPlayerLeave(event -> FurnaceServer.forget(event.player().getUUID()));
        FurnaceGate.markReady();
    }

    /** Info-level log line tagged {@code [debug]}, only while the {@code debug} option is on. */
    public static void debug(String message, Object... args) {
        try {
            if (debug != null && debug.get()) {
                MycelLog.infoMod(ID, "[debug] " + message, args);
            }
        } catch (RuntimeException e) {
            // Logging must never break the caller.
        }
    }

    public static boolean isModEnabled() {
        return enabled != null && Mycel.isEnabled(ID) && enabled.get();
    }
}
