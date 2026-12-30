package gtnhqol.duradisplay.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
//#if >=26.1.2
import net.minecraft.network.chat.FontDescription;
//#endif
import net.minecraft.util.FormattedCharSequence;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
//#if >=26.4
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
//#endif

/**
 * A screen laid out like Forge's 1.7.10 config screens: up to three centred title lines, a dirt backed list of 20
 * pixel rows that scrolls, and Done, Undo Changes and Reset to Default along the bottom.
 */
abstract class ListScreen extends Screen {

    static final Component UNDO = Component.literal("\u21B6");
    /** In the uniform font, which has 1.7.10's narrow comet; today's default font draws a wider one. */
    static final Component RESET = Component.literal("\u2604").withStyle(style -> style.withFont(
            //#if >=26.1.2
            new FontDescription.Resource(Ids.of("minecraft", "uniform"))
            //#else
            Minecraft.UNIFORM_FONT
            //#endif
    ));
    private static final int ROW = 20;
    private static final long HOVER_DELAY = 800;

    /** A line of the list. */
    abstract static class Row {
        /** Moves the widgets to the row's place; {@code shown} is false when it is scrolled out of view. */
        abstract void place(int y, boolean shown);

        abstract void draw(Canvas canvas, int y, int mouseX, int mouseY, float partialTick);
    }

    protected final Screen parent;
    protected final List<Row> rows = new ArrayList<>();
    private final List<String> titles;
    private final List<AbstractWidget> footer = new ArrayList<>();

    private double scroll;
    private boolean dragging;
    private boolean wasPressed;
    //#if >=26.4
    private boolean leftDown;
    //#endif
    private Object hovered;
    private long hoveredSince;
    private List<FormattedCharSequence> tooltip;

    protected ListScreen(Screen parent, List<String> titles) {
        super(Component.literal(titles.get(0)));
        this.parent = parent;
        this.titles = titles;
    }

    static void open(Screen screen) {
        //#if <=26.1.2
        Minecraft.getInstance().setScreen(screen);
        //#else
        Minecraft.getInstance().gui.setScreen(screen);
        //#endif
    }

    static void setShown(AbstractWidget widget, boolean shown) {
        //#if <26.4
        widget.visible = shown;
        //#else
        widget.setVisible(shown);
        //#endif
    }

    protected int top() {
        return titles.size() > 2 ? 43 : titles.size() > 1 ? 33 : 23;
    }

    protected int bottom() {
        return height - 32;
    }

    /** Where the scroll bar starts. */
    protected abstract int scrollBarX();

    private int maxScroll() {
        return Math.max(0, rows.size() * ROW - (bottom() - top() - 4));
    }

    protected <T extends AbstractWidget> T input(T widget) {
        addWidget(widget);
        return widget;
    }

    /** The Done button, and the x just right of the three buttons. */
    record Footer(Button done, int end) {
    }

    /** Builds Done, Undo Changes and Reset to Default. */
    protected Footer footer(int extraWidth, Runnable done, Button[] undo, Button[] reset, Runnable onUndo,
            Runnable onReset) {
        footer.clear();
        String undoText = " " + I18n.get("duradisplay.gui.undoChanges");
        String resetText = " " + I18n.get("duradisplay.gui.resetToDefault");
        int doneWidth = Math.max(font.width(I18n.get("gui.done")) + 20, 100);
        int undoWidth = font.width(undoText) + font.width(UNDO) * 2 + 20;
        int resetWidth = font.width(resetText) + font.width(RESET) * 2 + 20;
        int left = width / 2 - (doneWidth + 5 + undoWidth + 5 + resetWidth + (extraWidth > 0 ? 5 + extraWidth : 0)) / 2;
        int y = height - 29;
        Button doneButton = input(Button.builder(Component.translatable("gui.done"), button -> done.run())
                .bounds(left, y, doneWidth, 20).build());
        footer.add(doneButton);
        undo[0] = input(Button.builder(Component.empty(), button -> onUndo.run())
                .bounds(left + doneWidth + 5, y, undoWidth, 20).build());
        reset[0] = input(Button.builder(Component.empty(), button -> onReset.run())
                .bounds(left + doneWidth + 5 + undoWidth + 5, y, resetWidth, 20).build());
        footer.add(undo[0]);
        footer.add(reset[0]);
        return new Footer(doneButton, left + doneWidth + 5 + undoWidth + 5 + resetWidth + 5);
    }

    protected void footerWidget(AbstractWidget widget) {
        footer.add(input(widget));
    }

    /** The colour Forge 1.7.10 wrote on a button in. */
    static int labelColor(Button button) {
        return !button.active ? 0xA0A0A0 : button.isHovered() || button.isFocused() ? 0xFFFFA0 : 0xE0E0E0;
    }

    /** The big glyph and the words of an Undo Changes or Reset to Default button. */
    private void glyphLabel(Canvas canvas, Button button, Component glyph, String words) {
        int color = labelColor(button);
        int total = font.width(glyph) * 2 + font.width(words);
        int x = button.getX() + button.getWidth() / 2 - total / 2;
        canvas.big(font, glyph, x, button.getY() + 1, color);
        canvas.text(font, words, x + font.width(glyph) * 2, button.getY() + 6, color);
    }

    protected Button undoButton;
    protected Button resetButton;

    /** Sets what the footer buttons can do, just before they are drawn. */
    protected abstract void updateButtons();

    /** Offers a tooltip for something the mouse is over; it appears after it has rested there. */
    protected void hover(Object key, boolean over, List<FormattedCharSequence> lines, int mouseY) {
        if (!over || mouseY <= top() || mouseY >= bottom() && !(key instanceof AbstractWidget)) {
            return;
        }
        if (!key.equals(hovered)) {
            hovered = key;
            hoveredSince = System.currentTimeMillis();
        }
        if (System.currentTimeMillis() - hoveredSince >= HOVER_DELAY) {
            tooltip = lines;
        }
        hoveredThisFrame = true;
    }

    private boolean hoveredThisFrame;

    protected List<FormattedCharSequence> wrap(String text, ChatFormatting color) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        for (String line : text.split("\n")) {
            lines.addAll(font.split(FormattedText.of(color + line), 300));
        }
        return lines;
    }

    private void paint(Canvas canvas, int mouseX, int mouseY, float partialTick) {
        dragScrollBar(mouseX, mouseY);
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        int top = top();
        int bottom = bottom();
        tooltip = null;
        hoveredThisFrame = false;

        canvas.dirt(0, top, width, bottom, 32, (int) scroll);
        canvas.clip(0, top, width, bottom);
        // as in 1.7.10, a list too short to scroll sits in the middle
        int lead = Math.max(0, bottom - top - 4 - rows.size() * ROW) / 2;
        for (int i = 0; i < rows.size(); i++) {
            int y = top + 4 + lead - (int) scroll + i * ROW;
            boolean shown = y + 18 > top && y < bottom;
            rows.get(i).place(y, shown);
            if (shown) {
                rows.get(i).draw(canvas, y, mouseX, mouseY, partialTick);
            }
        }
        canvas.unclip();
        canvas.dirt(0, 0, width, top, 64, 0);
        canvas.dirt(0, bottom, width, height, 64, 0);
        canvas.gradient(0, top, width, top + 4, 0xFF000000, 0);
        canvas.gradient(0, bottom - 4, width, bottom, 0, 0xFF000000);
        drawScrollBar(canvas);

        for (int i = 0; i < titles.size(); i++) {
            String title = titles.get(i);
            if (font.width(title) > width - 6) {
                title = font.plainSubstrByWidth(title, width - 6 - font.width("...")).trim() + "...";
            }
            canvas.centered(font, title, width / 2, 8 + i * 10, 0xFFFFFF);
        }
        updateButtons();
        for (AbstractWidget widget : footer) {
            canvas.widget(widget, mouseX, mouseY, partialTick);
        }
        footerText(canvas);
        glyphLabel(canvas, undoButton, UNDO, " " + I18n.get("duradisplay.gui.undoChanges"));
        glyphLabel(canvas, resetButton, RESET, " " + I18n.get("duradisplay.gui.resetToDefault"));
        footerTooltips(mouseX, mouseY);

        if (!hoveredThisFrame) {
            hovered = null;
        }
        if (tooltip != null) {
            canvas.tooltip(font, tooltip, mouseX, mouseY);
        }
    }

    protected void footerText(Canvas canvas) {
    }

    protected void footerTooltips(int mouseX, int mouseY) {
    }

    private void drawScrollBar(Canvas canvas) {
        int max = maxScroll();
        if (max <= 0) {
            return;
        }
        int x = scrollBarX();
        int view = bottom() - top();
        int bar = Math.max(32, Math.min(view * view / (rows.size() * ROW), view - 8));
        int y = Math.max(top(), (int) scroll * (view - bar) / max + top());
        canvas.fill(x, top(), x + 6, bottom(), 0xFF000000);
        canvas.fill(x, y, x + 6, y + bar, 0xFF808080);
        canvas.fill(x, y, x + 5, y + bar - 1, 0xFFC0C0C0);
    }

    private void dragScrollBar(int mouseX, int mouseY) {
        //#if <26.4
        boolean pressed = Minecraft.getInstance().mouseHandler.isLeftPressed();
        //#else
        boolean pressed = leftDown;
        //#endif
        if (pressed && !wasPressed) {
            dragging = maxScroll() > 0 && mouseX >= scrollBarX() && mouseX <= scrollBarX() + 6 && mouseY >= top()
                    && mouseY <= bottom();
        }
        wasPressed = pressed;
        if (!pressed) {
            dragging = false;
        }
        if (dragging) {
            int view = bottom() - top();
            int bar = Math.max(32, Math.min(view * view / (rows.size() * ROW), view - 8));
            scroll = (double) (mouseY - top() - bar / 2) * maxScroll() / Math.max(1, view - bar);
        }
    }

    //#if 1.20.1
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        scroll -= Math.signum(amount) * ROW / 2;
        return true;
    }
    //#else
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double sideways, double amount) {
        scroll -= Math.signum(amount) * ROW / 2;
        return true;
    }
    //#endif

    //#if 1.20.1
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        paint(new Canvas(graphics), mouseX, mouseY, partialTick);
    }
    //#elif 1.21.1
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        paint(new Canvas(graphics), mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }
    //#elif <26.4
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        paint(new Canvas(graphics), mouseX, mouseY, partialTick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }
    //#else
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        paint(new Canvas(graphics), graphics.mouseX(), graphics.mouseY(), 0);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        leftDown |= event.button() == InputConstants.MOUSE_BUTTON_LEFT;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        leftDown &= event.button() != InputConstants.MOUSE_BUTTON_LEFT;
        return super.mouseReleased(event);
    }
    //#endif

    @Override
    public void onClose() {
        open(parent);
    }
}
