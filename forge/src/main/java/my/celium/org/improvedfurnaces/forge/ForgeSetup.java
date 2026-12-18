package my.celium.org.improvedfurnaces.forge;

import my.celium.org.improvedfurnaces.ImprovedFurnacesMod;
import my.celium.org.improvedfurnaces.client.FurnaceClient;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import my.celium.org.client.ClientHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Only loaded when Mycel is installed: config, the packets and the client hooks. */
final class ForgeSetup {
    private ForgeSetup() {
    }

    static void start(ModLoadingContext context) {
        ImprovedFurnacesMod.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory(
                            (Minecraft minecraft, Screen parent) -> ClientHooks.createConfigScreen(parent,
                                    ImprovedFurnacesMod.ID)));
            ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(event -> FurnaceClient.clear());
        }
    }
}
