package my.celium.org.improvedfurnaces.client;

import my.celium.org.improvedfurnaces.compat.ClientCompat;
import java.util.List;

import my.celium.org.improvedfurnaces.ImprovedFurnacesMod;
import my.celium.org.improvedfurnaces.net.FurnaceRequest;
import my.celium.org.improvedfurnaces.net.FurnaceStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import my.celium.org.improvedfurnaces.compat.Pipelines;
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
        FurnacePanels improvedfurnaces$panels();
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
        refuel = Button.builder(Component.translatable("improvedfurnaces.refuel"), b -> FurnaceClient.send(FurnaceRequest.REFUEL))
                .bounds(0, 0, BUTTON_W, 20)
                .tooltip(Tooltip.create(Component.translatable("improvedfurnaces.refuel.tip")))
                .build();
        collect = Button.builder(Component.translatable("improvedfurnaces.collect"), b -> FurnaceClient.send(FurnaceRequest.COLLECT))
                .bounds(0, 0, BUTTON_W, 20)
                .tooltip(Tooltip.create(Component.translatable("improvedfurnaces.collect.tip")))
                .build();
        widgets = List.of(slider, refuel, collect);
        for (AbstractWidget widget : widgets) {
            ClientCompat.setVisible(widget, false);
        }
    }

    /** Panels for a furnace screen, or {@code null} when the mod is off. */
    public static FurnacePanels create(int imageHeight) {
        try {
            if (!ImprovedFurnacesMod.isModEnabled()) {
                return null;
            }
            return new FurnacePanels(imageHeight);
        } catch (RuntimeException e) {
            ImprovedFurnacesMod.debug("Panels not added: {}", e.toString());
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
            infoShown = ImprovedFurnacesMod.showInfo.get() && !bookOpen && infoX >= 0;
            // On a narrow window the open recipe book covers the furnace itself; stay out of its way.
            controlsShown = ImprovedFurnacesMod.showControls.get() && controlsX + WIDTH <= screenWidth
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
            ImprovedFurnacesMod.debug("Panel drawing failed: {}", e.toString());
        }
    }

    private void place() {
        boolean server = FurnaceClient.serverHasMod();
        int x = controlsX + PAD;
        slider.setPosition(x, panelY + 18);
        refuel.setPosition(x, panelY + 52);
        collect.setPosition(x, panelY + imageHeight - PAD - 20);
        for (AbstractWidget widget : widgets) {
            ClientCompat.setVisible(widget, controlsShown);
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
        title(gfx, font, Component.translatable("improvedfurnaces.info.title"), x, y);
        if (!server || status == null) {
            gfx.textWithWordWrap(font, Component.translatable(server ? "improvedfurnaces.waiting" : "improvedfurnaces.no_server"),
                    x + PAD, y + 20, WIDTH - 2 * PAD, LABEL, false);
            return;
        }
        int rowY = y + 17;
        row(gfx, font, ICON_FURNACE, Component.translatable("improvedfurnaces.info.furnaces", status.furnaces()), LABEL, x, rowY,
                mouseX, mouseY, Component.translatable("improvedfurnaces.info.furnaces.tip", status.active(), status.full(),
                        status.radius()));
        rowY += ROW;
        row(gfx, font, ICON_INPUT, Component.translatable("improvedfurnaces.info.to_smelt", Numbers.count(status.toSmelt())), LABEL, x, rowY,
                mouseX, mouseY, Component.translatable("improvedfurnaces.info.to_smelt.tip"));
        rowY += ROW;
        row(gfx, font, ICON_READY, Component.translatable("improvedfurnaces.info.ready", Numbers.count(status.ready())),
                status.ready() > 0 ? GOOD : LABEL, x, rowY, mouseX, mouseY, Component.translatable("improvedfurnaces.info.ready.tip"));
        rowY += ROW;
        row(gfx, font, ICON_XP, Component.translatable("improvedfurnaces.info.xp", Numbers.xp(status.xp())), LABEL, x, rowY,
                mouseX, mouseY, Component.translatable("improvedfurnaces.info.xp.tip"));
        rowY += ROW;
        Component time = status.ticksLeft() <= 0 ? Component.translatable("improvedfurnaces.info.time.done")
                : Component.translatable("improvedfurnaces.info.time", Numbers.time(status.ticksLeft()));
        row(gfx, font, ICON_TIME, time, LABEL, x, rowY, mouseX, mouseY, Component.translatable("improvedfurnaces.info.time.tip"));
        rowY += ROW;
        Component fuel = status.noFuel() > 0 ? Component.translatable("improvedfurnaces.info.no_fuel", status.noFuel())
                : Component.translatable("improvedfurnaces.info.fuel_ok");
        row(gfx, font, ICON_FUEL, fuel, status.noFuel() > 0 ? WARN : LABEL, x, rowY, mouseX, mouseY,
                Component.translatable("improvedfurnaces.info.fuel.tip"));

        // What is being smelted, in slot boxes like the furnace's own.
        int gridW = SLOTS_PER_ROW * SLOT;
        int gridX = x + (WIDTH - gridW) / 2;
        int gridY = y + imageHeight - PAD - SLOT;
        gfx.text(font, Component.translatable("improvedfurnaces.info.smelting"), x + PAD, gridY - 10, LABEL, false);
        List<FurnaceStatus.Entry> entries = status.smelting();
        for (int i = 0; i < SLOTS_PER_ROW; i++) {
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
            slotCount(gfx, font, Numbers.count(entries.get(i).count()), sx, sy);
            if (mouseX >= sx && mouseX < sx + SLOT && mouseY >= sy && mouseY < sy + SLOT) {
                gfx.setTooltipForNextFrame(font, stack, mouseX, mouseY);
            }
        }
    }

    private static void row(GuiGraphicsExtractor gfx, Font font, ItemStack icon, Component text, int color, int x, int y,
            int mouseX, int mouseY, Component tip) {
        gfx.item(icon, x + PAD - 1, y);
        fitted(gfx, font, text.getString(), x + PAD + 18, y + 4, WIDTH - 2 * PAD - 18, color, false);
        if (mouseX >= x && mouseX < x + WIDTH && mouseY >= y && mouseY < y + ROW - 1) {
            gfx.setTooltipForNextFrame(font.split(tip, 180), mouseX, mouseY);
        }
    }

    // ------------------------------------------------------------------ controls panel

    private void drawControls(GuiGraphicsExtractor gfx, Font font, FurnaceStatus status, boolean server) {
        int x = controlsX;
        int y = panelY;
        panel(gfx, x, y, WIDTH, imageHeight);
        title(gfx, font, Component.translatable("improvedfurnaces.controls.title"), x, y);

        // Right under the slider, so moving it shows at once what it reaches.
        Component range;
        if (!server) {
            range = Component.translatable("improvedfurnaces.no_server.short");
        } else if (status == null || status.radius() != slider.radius()) {
            range = Component.translatable("improvedfurnaces.controls.counting");
        } else {
            range = Component.translatable(status.furnaces() == 1 ? "improvedfurnaces.controls.in_range.one"
                    : "improvedfurnaces.controls.in_range", status.furnaces());
        }
        centered(gfx, font, range, x, y + 40, LABEL);

        // The furnace's arrow, filled as far as the work in range is done.
        // Flame and arrow side by side, centred together like the furnace's own.
        int arrowY = y + 80;
        int arrowX = x + (WIDTH - (14 + 4 + 24)) / 2 + 18;
        gfx.blit(Pipelines.TEXTURED, FURNACE_TEXTURE, arrowX, arrowY, 79f, 34f, 24, 16, 256, 256);
        if (status != null && server) {
            int total = status.ready() + status.toSmelt();
            int filled = total == 0 ? 0 : (int) Math.ceil(24.0 * status.ready() / total);
            if (filled > 0) {
                gfx.blitSprite(Pipelines.TEXTURED, BURN_SPRITE, 24, 16, 0, 0, arrowX, arrowY, filled, 16);
            }
            if (status.active() > 0 && status.noFuel() < status.active()) {
                gfx.blitSprite(Pipelines.TEXTURED, LIT_SPRITE, arrowX - 18, arrowY + 1, 14, 14);
            } else {
                // Unlit: the furnace's dark flame outline, from its background.
                gfx.blit(Pipelines.TEXTURED, FURNACE_TEXTURE, arrowX - 18, arrowY + 1, 56f, 36f, 14, 14, 256, 256);
            }
            centered(gfx, font, Component.translatable("improvedfurnaces.controls.progress", Numbers.count(status.ready()), Numbers.count(total)),
                    x, arrowY + 20, LABEL);
        }

        // What the last click did: one short line above Collect All.
        String result = FurnaceClient.result();
        if (!result.isEmpty()) {
            boolean bad = result.endsWith("_off") || result.equals("inventory_full") || result.equals("no_fuel_items")
                    || result.equals("spectator") || result.equals("collected_full");
            centered(gfx, font, Component.translatable("improvedfurnaces.result." + result, Numbers.count(FurnaceClient.resultAmount())),
                    x, collect.getY() - 12, bad ? WARN : GOOD);
        }
    }

    // ------------------------------------------------------------------ drawing helpers

    private static void title(GuiGraphicsExtractor gfx, Font font, Component text, int x, int y) {
        fitted(gfx, font, text.getString(), x + PAD, y + 6, WIDTH - 2 * PAD, LABEL, true);
    }

    /** One line centred in a panel, made smaller when it does not fit. */
    private static void centered(GuiGraphicsExtractor gfx, Font font, Component text, int panelX, int y, int color) {
        fitted(gfx, font, text.getString(), panelX + PAD, y, WIDTH - 2 * PAD, color, true);
    }

    /** Smallest text scale; anything still too wide is cut with "...". */
    static final float MIN_SCALE = 0.7f;

    /**
     * Text in {@code room} pixels: drawn smaller when it is too wide (longer languages), so the numbers at
     * the end are never cut off. Only beyond {@link #MIN_SCALE} is the end replaced with "...".
     */
    static void fitted(GuiGraphicsExtractor gfx, Font font, String s, int x, int y, int room, int color, boolean center) {
        int w = font.width(s);
        if (w <= room) {
            gfx.text(font, s, center ? x + (room - w) / 2 : x, y, color, false);
            return;
        }
        float scale = Math.max(MIN_SCALE, room / (float) w);
        int max = (int) (room / scale);
        if (w > max) {
            s = font.plainSubstrByWidth(s, max - font.width("...")) + "...";
            w = font.width(s);
        }
        float drawn = w * scale;
        gfx.pose().pushMatrix();
        gfx.pose().translate(center ? x + (room - drawn) / 2f : x, y + (8 - 8 * scale) / 2f);
        gfx.pose().scale(scale, scale);
        gfx.text(font, s, 0, 0, color, false);
        gfx.pose().popMatrix();
    }

    /** A stack count in the slot's bottom-right corner like vanilla's, made smaller when it is too wide. */
    private static void slotCount(GuiGraphicsExtractor gfx, Font font, String text, int slotX, int slotY) {
        int w = font.width(text);
        float scale = Math.min(1f, 16f / w);
        gfx.pose().pushMatrix();
        gfx.pose().translate(slotX + SLOT - 1, slotY + SLOT - 1);
        gfx.pose().scale(scale, scale);
        gfx.text(font, text, -w, -8, 0xFFFFFFFF, true);
        gfx.pose().popMatrix();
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

    /** The radius slider: 1 up to what the server allows. Saved when you let go. */
    static final class RadiusSlider extends AbstractSliderButton {
        private int max = ImprovedFurnacesMod.maxRadius.getDefault();

        RadiusSlider() {
            super(0, 0, BUTTON_W, 20, Component.empty(), 0);
            setTooltip(Tooltip.create(Component.translatable("improvedfurnaces.radius.tip")));
            sync();
        }

        void setMax(int max) {
            int clamped = Math.clamp(max, 1, ImprovedFurnacesMod.RADIUS_LIMIT);
            if (clamped != this.max) {
                this.max = clamped;
                sync();
            }
        }

        private void sync() {
            int radius = Math.min(ImprovedFurnacesMod.radius.get(), max);
            value = max <= 1 ? 1 : (radius - 1) / (double) (max - 1);
            updateMessage();
        }

        int radius() {
            return max <= 1 ? 1 : 1 + (int) Math.round(value * (max - 1));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("improvedfurnaces.radius", radius()));
        }

        @Override
        protected void applyValue() {
            // Snap to whole blocks so the handle sits where the number says, and show the new reach at once.
            value = max <= 1 ? 1 : (radius() - 1) / (double) (max - 1);
            FurnaceClient.preview(radius());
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
            if (radius() != ImprovedFurnacesMod.radius.get()) {
                ImprovedFurnacesMod.radius.set(radius());
            }
            FurnaceClient.preview(0);
            FurnaceClient.send(FurnaceRequest.QUERY);
        }
    }
}
