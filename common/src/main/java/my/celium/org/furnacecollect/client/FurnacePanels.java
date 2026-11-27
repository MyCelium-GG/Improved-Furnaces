package my.celium.org.furnacecollect.client;

import java.util.List;
import java.util.Locale;

import my.celium.org.furnacecollect.FurnaceCollectMod;
import my.celium.org.furnacecollect.net.FurnaceRequest;
import my.celium.org.furnacecollect.net.FurnaceStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The two panels beside a furnace, blast furnace or smoker screen, drawn like the furnace itself:
 * grey with the bevelled edge, dark labels, slot boxes and the furnace's own flame and arrow.
 *
 * <p>Left, the info panel: furnaces in range, items to smelt, items ready, XP waiting, time left,
 * fuel, and the items being smelted. Right, the controls: the radius slider, Refill Fuel, the
 * collect progress, the last click's result and, at the bottom, Collect All.
 *
 * <p>One instance per screen, made in the screen's {@code init}. The screen's position changes when
 * the recipe book opens, so everything is placed again every frame. Client only.
 */
public final class FurnacePanels {
    /** Lets mixins reach the panels of a furnace screen. */
    public interface Holder {
        FurnacePanels furnacecollect$panels();
    }

    static final int WIDTH = 112;
    static final int GAP = 2;
    static final int PAD = 6;
    static final int ROW = 17;
    static final int SLOT = 18;
    static final int SLOTS_PER_ROW = 5;
    static final int BUTTON_W = WIDTH - 2 * PAD;
    /** Below this width vanilla draws the recipe book over the furnace. */
    static final int NARROW = 379;

    static final int BODY = 0xFFC6C6C6;
    static final int LIGHT = 0xFFFFFFFF;
    static final int SHADOW = 0xFF555555;
    static final int EDGE = 0xFF000000;
    static final int SLOT_FILL = 0xFF8B8B8B;
    static final int SLOT_DARK = 0xFF373737;
    static final int LABEL = 0xFF404040;
    static final int WARN = 0xFFAA2020;
    static final int GOOD = 0xFF2E6B1F;

    private static final Identifier FURNACE_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/furnace.png");
    private static final Identifier BURN_SPRITE = Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final Identifier LIT_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");

    private static final ItemStack ICON_FURNACE = new ItemStack(Items.FURNACE);
    private static final ItemStack ICON_INPUT = new ItemStack(Items.RAW_IRON);
    private static final ItemStack ICON_READY = new ItemStack(Items.IRON_INGOT);
    private static final ItemStack ICON_XP = new ItemStack(Items.EXPERIENCE_BOTTLE);
    private static final ItemStack ICON_TIME = new ItemStack(Items.CLOCK);
    private static final ItemStack ICON_FUEL = new ItemStack(Items.COAL);

    private final RadiusSlider slider;
    private final Button refuel;
    private final Button collect;
    private final List<AbstractWidget> widgets;
    private final int imageHeight;

    private boolean infoShown;
    private boolean controlsShown;
    private int infoX;
    private int controlsX;
    private int panelY;

    private FurnacePanels(int imageHeight) {
        this.imageHeight = imageHeight;
        slider = new RadiusSlider();
        refuel = Button.builder(Component.translatable("furnacecollect.refuel"), b -> FurnaceClient.send(FurnaceRequest.REFUEL))
                .bounds(0, 0, BUTTON_W, 20)
                .tooltip(Tooltip.create(Component.translatable("furnacecollect.refuel.tip")))
                .build();
        collect = Button.builder(Component.translatable("furnacecollect.collect"), b -> FurnaceClient.send(FurnaceRequest.COLLECT))
                .bounds(0, 0, BUTTON_W, 20)
                .tooltip(Tooltip.create(Component.translatable("furnacecollect.collect.tip")))
                .build();
        widgets = List.of(slider, refuel, collect);
        for (AbstractWidget widget : widgets) {
            widget.visible = false;
        }
    }

    /** Panels for a furnace screen, or {@code null} when the mod is off. */
    public static FurnacePanels create(int imageHeight) {
        try {
            if (!FurnaceCollectMod.isModEnabled()) {
                return null;
            }
            return new FurnacePanels(imageHeight);
        } catch (RuntimeException e) {
            FurnaceCollectMod.debug("Panels not added: {}", e.toString());
            return null;
        }
    }

    /** The buttons and the slider, for the screen to add as its widgets. */
    public List<AbstractWidget> widgets() {
        return widgets;
    }

    /** Whether a point is on one of the panels (so a click there does not drop the carried item). */
    public boolean contains(double x, double y) {
        if (y < panelY || y >= panelY + imageHeight) {
            return false;
        }
        return infoShown && x >= infoX && x < infoX + WIDTH || controlsShown && x >= controlsX && x < controlsX + WIDTH;
    }

    /**
     * Places and draws both panels behind the screen's widgets. {@code left}/{@code top} are the
     * furnace image's corner, {@code bookOpen} whether the recipe book takes the left side.
     */
    public void draw(GuiGraphicsExtractor gfx, int mouseX, int mouseY, int left, int top, int imageWidth, int screenWidth,
            boolean bookOpen) {
        try {
            panelY = top;
            infoX = left - GAP - WIDTH;
            controlsX = left + imageWidth + GAP;
            infoShown = FurnaceCollectMod.showInfo.get() && !bookOpen && infoX >= 0;
            // On a narrow window the open recipe book covers the furnace itself; stay out of its way.
            controlsShown = FurnaceCollectMod.showControls.get() && controlsX + WIDTH <= screenWidth
                    && !(bookOpen && screenWidth < NARROW);
            place();
            if (!infoShown && !controlsShown) {
                return;
            }
            FurnaceClient.queryIfDue();
            Font font = Minecraft.getInstance().font;
            FurnaceStatus status = FurnaceClient.status();
            boolean server = FurnaceClient.serverHasMod();
            if (infoShown) {
                drawInfo(gfx, font, status, server, mouseX, mouseY);
            }
            if (controlsShown) {
                drawControls(gfx, font, status, server);
            }
        } catch (RuntimeException e) {
            FurnaceCollectMod.debug("Panel drawing failed: {}", e.toString());
        }
    }

    private void place() {
        boolean server = FurnaceClient.serverHasMod();
        int x = controlsX + PAD;
        slider.setPosition(x, panelY + 18);
        refuel.setPosition(x, panelY + 42);
        collect.setPosition(x, panelY + imageHeight - PAD - 20);
        for (AbstractWidget widget : widgets) {
            widget.visible = controlsShown;
            widget.active = server;
        }
        FurnaceStatus status = FurnaceClient.status();
        if (status != null) {
            slider.setMax(status.maxRadius());
            collect.active = server && status.ready() > 0;
            refuel.active = server && status.active() > 0;
        }
    }

    // ------------------------------------------------------------------ info panel

    private void drawInfo(GuiGraphicsExtractor gfx, Font font, FurnaceStatus status, boolean server, int mouseX, int mouseY) {
        int x = infoX;
        int y = panelY;
        panel(gfx, x, y, WIDTH, imageHeight);
        title(gfx, font, Component.translatable("furnacecollect.info.title"), x, y);
        if (!server || status == null) {
            gfx.textWithWordWrap(font, Component.translatable(server ? "furnacecollect.waiting" : "furnacecollect.no_server"),
                    x + PAD, y + 20, WIDTH - 2 * PAD, LABEL, false);
            return;
        }
        int rowY = y + 17;
        row(gfx, font, ICON_FURNACE, Component.translatable("furnacecollect.info.furnaces", status.furnaces()), LABEL, x, rowY,
                mouseX, mouseY, Component.translatable("furnacecollect.info.furnaces.tip", status.active(), status.full(),
                        status.radius()));
        rowY += ROW;
        row(gfx, font, ICON_INPUT, Component.translatable("furnacecollect.info.to_smelt", status.toSmelt()), LABEL, x, rowY,
                mouseX, mouseY, Component.translatable("furnacecollect.info.to_smelt.tip"));
        rowY += ROW;
        row(gfx, font, ICON_READY, Component.translatable("furnacecollect.info.ready", status.ready()),
                status.ready() > 0 ? GOOD : LABEL, x, rowY, mouseX, mouseY, Component.translatable("furnacecollect.info.ready.tip"));
        rowY += ROW;
        row(gfx, font, ICON_XP, Component.translatable("furnacecollect.info.xp", xp(status.xp())), LABEL, x, rowY,
                mouseX, mouseY, Component.translatable("furnacecollect.info.xp.tip"));
        rowY += ROW;
        Component time = status.ticksLeft() <= 0 ? Component.translatable("furnacecollect.info.time.done")
                : Component.translatable("furnacecollect.info.time", time(status.ticksLeft()));
        row(gfx, font, ICON_TIME, time, LABEL, x, rowY, mouseX, mouseY, Component.translatable("furnacecollect.info.time.tip"));
        rowY += ROW;
        Component fuel = status.noFuel() > 0 ? Component.translatable("furnacecollect.info.no_fuel", status.noFuel())
                : Component.translatable("furnacecollect.info.fuel_ok");
        row(gfx, font, ICON_FUEL, fuel, status.noFuel() > 0 ? WARN : LABEL, x, rowY, mouseX, mouseY,
                Component.translatable("furnacecollect.info.fuel.tip"));

        // What is being smelted, in slot boxes like the furnace's own.
        int gridW = SLOTS_PER_ROW * SLOT;
        int gridX = x + (WIDTH - gridW) / 2;
        int gridY = y + imageHeight - PAD - 2 * SLOT;
        gfx.text(font, Component.translatable("furnacecollect.info.smelting"), x + PAD, gridY - 10, LABEL, false);
        List<FurnaceStatus.Entry> entries = status.smelting();
        for (int i = 0; i < 2 * SLOTS_PER_ROW; i++) {
            int sx = gridX + (i % SLOTS_PER_ROW) * SLOT;
            int sy = gridY + (i / SLOTS_PER_ROW) * SLOT;
            slot(gfx, sx, sy);
            if (i >= entries.size()) {
                continue;
            }
            ItemStack stack = stack(entries.get(i));
            if (stack.isEmpty()) {
                continue;
            }
            gfx.item(stack, sx + 1, sy + 1);
            gfx.itemDecorations(font, stack, sx + 1, sy + 1, count(entries.get(i).count()));
            if (mouseX >= sx && mouseX < sx + SLOT && mouseY >= sy && mouseY < sy + SLOT) {
                gfx.setTooltipForNextFrame(font, stack, mouseX, mouseY);
            }
        }
    }

    private static void row(GuiGraphicsExtractor gfx, Font font, ItemStack icon, Component text, int color, int x, int y,
            int mouseX, int mouseY, Component tip) {
        gfx.item(icon, x + PAD - 1, y);
        gfx.text(font, font.plainSubstrByWidth(text.getString(), WIDTH - 2 * PAD - 18), x + PAD + 18, y + 4, color, false);
        if (mouseX >= x && mouseX < x + WIDTH && mouseY >= y && mouseY < y + ROW - 1) {
            gfx.setTooltipForNextFrame(font.split(tip, 180), mouseX, mouseY);
        }
    }

    // ------------------------------------------------------------------ controls panel

    private void drawControls(GuiGraphicsExtractor gfx, Font font, FurnaceStatus status, boolean server) {
        int x = controlsX;
        int y = panelY;
        panel(gfx, x, y, WIDTH, imageHeight);
        title(gfx, font, Component.translatable("furnacecollect.controls.title"), x, y);

        // The furnace's arrow, filled as far as the work in range is done.
        int arrowY = y + 70;
        int arrowX = x + (WIDTH - 24) / 2;
        gfx.blit(RenderPipelines.GUI_TEXTURED, FURNACE_TEXTURE, arrowX, arrowY, 79f, 34f, 24, 16, 256, 256);
        if (status != null && server) {
            int total = status.ready() + status.toSmelt();
            int filled = total == 0 ? 0 : (int) Math.ceil(24.0 * status.ready() / total);
            if (filled > 0) {
                gfx.blitSprite(RenderPipelines.GUI_TEXTURED, BURN_SPRITE, 24, 16, 0, 0, arrowX, arrowY, filled, 16);
            }
            if (status.active() > 0 && status.noFuel() < status.active()) {
                gfx.blitSprite(RenderPipelines.GUI_TEXTURED, LIT_SPRITE, arrowX - 18, arrowY + 1, 14, 14);
            }
            Component done = Component.translatable("furnacecollect.controls.progress", status.ready(), total);
            gfx.centeredText(font, done, x + WIDTH / 2, arrowY + 20, LABEL);
        }

        // What the last click did.
        String result = FurnaceClient.result();
        if (!result.isEmpty()) {
            boolean bad = result.endsWith("_off") || result.equals("inventory_full") || result.equals("no_fuel_items")
                    || result.equals("spectator") || result.equals("collected_full");
            gfx.textWithWordWrap(font, Component.translatable("furnacecollect.result." + result, FurnaceClient.resultAmount()),
                    x + PAD, arrowY + 34, WIDTH - 2 * PAD, bad ? WARN : GOOD, false);
        } else if (!server) {
            gfx.textWithWordWrap(font, Component.translatable("furnacecollect.no_server"), x + PAD, arrowY + 34,
                    WIDTH - 2 * PAD, LABEL, false);
        }
    }

    // ------------------------------------------------------------------ drawing helpers

    private static void title(GuiGraphicsExtractor gfx, Font font, Component text, int x, int y) {
        String s = font.plainSubstrByWidth(text.getString(), WIDTH - 2 * PAD);
        gfx.text(font, s, x + (WIDTH - font.width(s)) / 2, y + 6, LABEL, false);
    }

    /** The grey container panel with the bevelled edge that every vanilla inventory has. */
    static void panel(GuiGraphicsExtractor gfx, int x, int y, int w, int h) {
        gfx.fill(x + 1, y, x + w - 1, y + 1, EDGE);
        gfx.fill(x + 1, y + h - 1, x + w - 1, y + h, EDGE);
        gfx.fill(x, y + 1, x + 1, y + h - 1, EDGE);
        gfx.fill(x + w - 1, y + 1, x + w, y + h - 1, EDGE);
        gfx.fill(x + 1, y + 1, x + w - 1, y + h - 1, BODY);
        gfx.fill(x + 1, y + 1, x + w - 3, y + 3, LIGHT);
        gfx.fill(x + 1, y + 1, x + 3, y + h - 3, LIGHT);
        gfx.fill(x + 3, y + h - 3, x + w - 1, y + h - 1, SHADOW);
        gfx.fill(x + w - 3, y + 3, x + w - 1, y + h - 1, SHADOW);
    }

    /** An empty inventory slot, 18 x 18. */
    static void slot(GuiGraphicsExtractor gfx, int x, int y) {
        gfx.fill(x, y, x + SLOT, y + SLOT, SLOT_FILL);
        gfx.fill(x, y, x + SLOT - 1, y + 1, SLOT_DARK);
        gfx.fill(x, y, x + 1, y + SLOT - 1, SLOT_DARK);
        gfx.fill(x + 1, y + SLOT - 1, x + SLOT, y + SLOT, LIGHT);
        gfx.fill(x + SLOT - 1, y + 1, x + SLOT, y + SLOT, LIGHT);
    }

    private static ItemStack stack(FurnaceStatus.Entry entry) {
        Identifier id = Identifier.tryParse(entry.item());
        if (id == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.getValue(id);
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    /** "64", "1.2k". */
    static String count(int n) {
        return n < 1000 ? Integer.toString(n) : String.format(Locale.ROOT, "%.1fk", n / 1000.0);
    }

    /** "12", "3.5". */
    static String xp(float xp) {
        return xp >= 100 || xp == Math.floor(xp) ? Integer.toString(Math.round(xp)) : String.format(Locale.ROOT, "%.1f", xp);
    }

    /** "0:45", "12:03", "1:02:30". */
    static String time(int ticks) {
        int seconds = (ticks + 19) / 20;
        int h = seconds / 3600;
        int m = seconds / 60 % 60;
        int s = seconds % 60;
        return h > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s) : String.format(Locale.ROOT, "%d:%02d", m, s);
    }

    /** The radius slider: 1 up to what the server allows. Saved when you let go. */
    static final class RadiusSlider extends AbstractSliderButton {
        private int max = FurnaceCollectMod.maxRadius.getDefault();

        RadiusSlider() {
            super(0, 0, BUTTON_W, 20, Component.empty(), 0);
            setTooltip(Tooltip.create(Component.translatable("furnacecollect.radius.tip")));
            sync();
        }

        void setMax(int max) {
            int clamped = Math.clamp(max, 1, FurnaceCollectMod.RADIUS_LIMIT);
            if (clamped != this.max) {
                this.max = clamped;
                sync();
            }
        }

        private void sync() {
            int radius = Math.min(FurnaceCollectMod.radius.get(), max);
            value = max <= 1 ? 1 : (radius - 1) / (double) (max - 1);
            updateMessage();
        }

        private int radius() {
            return max <= 1 ? 1 : 1 + (int) Math.round(value * (max - 1));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("furnacecollect.radius", radius()));
        }

        @Override
        protected void applyValue() {
            // Snap to whole blocks so the handle sits where the number says.
            value = max <= 1 ? 1 : (radius() - 1) / (double) (max - 1);
        }

        @Override
        public void onRelease(MouseButtonEvent event) {
            super.onRelease(event);
            save();
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            boolean used = super.keyPressed(event);
            if (used) {
                save();
            }
            return used;
        }

        private void save() {
            if (radius() != FurnaceCollectMod.radius.get()) {
                FurnaceCollectMod.radius.set(radius());
                FurnaceClient.send(FurnaceRequest.QUERY);
            }
        }
    }
}
