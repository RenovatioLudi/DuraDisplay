package gtnhqol.duradisplay.gui;

import gtnhqol.duradisplay.config.Category;
import gtnhqol.duradisplay.config.DuraDisplayConfig;
import gtnhqol.duradisplay.config.Option;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** The settings, laid out as the original's 1.7.10 screen: a button per category, then that category's values. */
public final class ConfigScreen extends ListScreen {

    private final Session session;
    private final Category category;
    /** The names of the categories walked through to get here. */
    private final List<String> path;
    private boolean applyGlobally;

    private int labelX;
    private int controlX;
    private int controlWidth;
    private int scrollBarX;
    private Button globallyBox;

    public static Screen create(Screen parent) {
        Category root = DuraDisplayConfig.screen();
        Session session = new Session();
        file(session, root, "");
        return new ConfigScreen(parent, session, root, List.of());
    }

    private static void file(Session session, Category category, String path) {
        category.options.forEach(option -> session.file(option, path));
        category.categories.forEach(child -> file(session, child, path + "." + child.name));
    }

    private static List<String> titles(List<String> path) {
        return path.isEmpty() ? List.of(DuraDisplayConfig.screenTitle())
                : List.of(DuraDisplayConfig.screenTitle(), String.join(" > ", path));
    }

    private ConfigScreen(Screen parent, Session session, Category category, List<String> path) {
        super(parent, titles(path));
        this.session = session;
        this.category = category;
        this.path = path;
    }

    @Override
    protected void init() {
        rows.clear();
        int labelWidth = 0;
        for (Option option : category.options) {
            labelWidth = Math.max(labelWidth, font.width(option.name));
        }
        int viewWidth = labelWidth + 8 + width / 2;
        labelX = width / 2 - viewWidth / 2;
        controlX = labelX + labelWidth + 8;
        int right = width / 2 + viewWidth / 2 - 45 + 40;
        if (!category.categories.isEmpty()) {
            right = Math.max(right, width / 2 + 155 + 22 + 18);
        }
        scrollBarX = right + 5;
        controlWidth = right - controlX - 45;

        // the footer goes first so that a row half under it never takes its clicks
        Button[] undo = new Button[1];
        Button[] reset = new Button[1];
        String globally = I18n.get("duradisplay.gui.applyGlobally");
        int after = footer(font.width(globally) + 13, this::done, undo, reset, this::undoAll, this::resetAll).end();
        undoButton = undo[0];
        resetButton = reset[0];
        globallyBox = Button.builder(Component.empty(), button -> applyGlobally = !applyGlobally)
                .bounds(after, height - 24, 11, 11).build();
        footerWidget(globallyBox);

        for (Category child : category.categories) {
            rows.add(new CategoryRow(child));
        }
        for (Option option : category.options) {
            rows.add(new PropertyRow(option));
        }
    }

    @Override
    protected int scrollBarX() {
        return scrollBarX;
    }

    private void done() {
        if (!(parent instanceof ConfigScreen) && session.anyChanged()) {
            session.apply();
            DuraDisplayConfig.save();
        }
        open(parent);
    }

    private List<Option> inScope() {
        return applyGlobally ? category.all() : category.options;
    }

    private void undoAll() {
        inScope().forEach(session::undo);
        refresh();
    }

    private void resetAll() {
        inScope().forEach(session::reset);
        refresh();
    }

    private void refresh() {
        rows.forEach(row -> {
            if (row instanceof PropertyRow property) {
                property.show();
            }
        });
    }

    @Override
    protected void updateButtons() {
        List<Option> scope = inScope();
        undoButton.active = scope.stream().anyMatch(session::changed);
        resetButton.active = !scope.stream().allMatch(session::isDefault);
    }

    @Override
    protected void footerTooltips(int mouseX, int mouseY) {
        hover(undoButton, undoButton.isMouseOver(mouseX, mouseY), tip("undoAll"), mouseY);
        hover(resetButton, resetButton.isMouseOver(mouseX, mouseY), tip("resetAll"), mouseY);
        int textEnd = globallyBox.getX() + 13 + font.width(I18n.get("duradisplay.gui.applyGlobally"));
        hover(globallyBox, mouseX >= globallyBox.getX() && mouseX < textEnd && mouseY >= globallyBox.getY()
                && mouseY < globallyBox.getY() + 11, tip("applyGlobally.tooltip"), mouseY);
    }

    @Override
    protected void footerText(Canvas canvas) {
        // Forge's 1.7.10 checkbox is always the dark box of a disabled button, though it can be clicked
        canvas.darkWidget(globallyBox);
        if (applyGlobally) {
            canvas.text(font, "x", globallyBox.getX() + 3, globallyBox.getY() + 1, 0xE0E0E0);
        }
        canvas.text(font, I18n.get("duradisplay.gui.applyGlobally"), globallyBox.getX() + 13,
                globallyBox.getY() + 2, 0xE0E0E0);
    }

    private List<FormattedCharSequence> tip(String key) {
        return font.split(Component.translatable("duradisplay.gui." + key), 300);
    }

    /** The two small buttons at the end of every line. */
    private abstract class EntryRow extends Row {
        final Button undo = input(Button.builder(Component.empty(), button -> undo()).bounds(0, 0, 18, 18)
                .build());
        final Button reset = input(Button.builder(Component.empty(), button -> reset()).bounds(0, 0, 18, 18)
                .build());

        abstract void undo();

        abstract void reset();

        abstract boolean changed();

        abstract boolean isDefault();

        void placeEnd(int y, boolean shown) {
            undo.setX(scrollBarX - 44);
            undo.setY(y);
            reset.setX(scrollBarX - 22);
            reset.setY(y);
            setShown(undo, shown);
            setShown(reset, shown);
        }

        void drawEnd(Canvas canvas, int mouseX, int mouseY, float partialTick) {
            undo.active = changed();
            reset.active = !isDefault();
            canvas.widget(undo, mouseX, mouseY, partialTick);
            canvas.widget(reset, mouseX, mouseY, partialTick);
            drawSymbol(canvas, undo, UNDO);
            drawSymbol(canvas, reset, RESET);
            hover(undo, undo.isMouseOver(mouseX, mouseY), tip("undoChanges"), mouseY);
            hover(reset, reset.isMouseOver(mouseX, mouseY), tip("resetToDefault"), mouseY);
        }
    }

    private void drawSymbol(Canvas canvas, Button button, Component symbol) {
        canvas.glyph(font, symbol, button.getX() + (button.getWidth() - font.width(symbol)) / 2, button.getY() + 5,
                labelColor(button));
    }

    private final class PropertyRow extends EntryRow {
        private final Option option;
        private final Button button;
        private final EditBox box;
        private final List<FormattedCharSequence> tooltip;

        PropertyRow(Option option) {
            this.option = option;
            tooltip = describe(option);
            if (option.type == Option.Type.INTEGER || option.type == Option.Type.HEX) {
                button = null;
                box = input(new EditBox(font, controlX + 2, 0, controlWidth - 4, 16, Component.literal(option.name)));
                box.setMaxLength(10000);
                box.setValue(session.text(option));
                box.setResponder(text -> {
                    if (!text.equals(session.text(option))) {
                        session.put(option, text);
                    }
                });
            } else {
                box = null;
                button = input(Button.builder(Component.empty(), pressed -> press()).bounds(controlX, 0, controlWidth, 18)
                        .build());
                show();
            }
        }

        private void press() {
            if (option.type == Option.Type.BOOLEAN) {
                session.put(option, !(Boolean) session.value(option));
                show();
            } else if (option.type == Option.Type.CHOICE) {
                int next = (option.choices.indexOf(session.text(option)) + 1) % option.choices.size();
                session.put(option, option.choices.get(next));
                show();
            } else {
                List<String> titles = new ArrayList<>(titles(path));
                titles.add(option.name);
                open(new ListEditScreen(ConfigScreen.this, session, option, titles));
            }
        }

        /** Puts the current value in the control. */
        void show() {
            if (box != null) {
                box.setValue(session.text(option));
            } else if (option.type == Option.Type.BOOLEAN) {
                boolean on = (Boolean) session.value(option);
                button.setMessage(Component.literal(Boolean.toString(on))
                        .withStyle(on ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_RED));
            } else if (option.type == Option.Type.CHOICE) {
                button.setMessage(Component.literal(session.text(option)));
            } else {
                String shown = "[" + String.join("], [", session.list(option)) + "]";
                if (font.width(shown) > controlWidth - 6) {
                    shown = font.plainSubstrByWidth(shown, controlWidth - 6 - font.width("...")).trim() + "...";
                }
                button.setMessage(Component.literal(shown));
            }
        }

        @Override
        void undo() {
            session.undo(option);
            show();
        }

        @Override
        void reset() {
            session.reset(option);
            show();
        }

        @Override
        boolean changed() {
            return session.changed(option);
        }

        @Override
        boolean isDefault() {
            return session.isDefault(option);
        }

        @Override
        void place(int y, boolean shown) {
            if (box != null) {
                box.setY(y + 1);
                setShown(box, shown);
            } else {
                button.setY(y);
                setShown(button, shown);
            }
            placeEnd(y, shown);
        }

        @Override
        void draw(Canvas canvas, int y, int mouseX, int mouseY, float partialTick) {
            boolean changed = changed();
            String color = !session.valid(option) ? "\u00a7c" : changed ? "\u00a7f" : "\u00a77";
            canvas.text(font, color + (changed ? "\u00a7o" : "") + option.name, labelX, y + 4, 0xFFFFFF);
            canvas.widget(box != null ? box : button, mouseX, mouseY, partialTick);
            drawEnd(canvas, mouseX, mouseY, partialTick);
            hover(option, mouseX >= 2 && mouseX < controlX - 8 && mouseY >= y && mouseY < y + 16, tooltip, mouseY);
        }
    }

    private final class CategoryRow extends EntryRow {
        private final Category child;
        private final Button button;
        private final List<FormattedCharSequence> tooltip;

        CategoryRow(Category child) {
            this.child = child;
            List<String> below = new ArrayList<>(path);
            below.add(child.name);
            button = input(Button.builder(Component.literal(child.name),
                    pressed -> open(new ConfigScreen(ConfigScreen.this, session, child, below)))
                    .bounds(width / 2 - 150, 0, 300, 18).build());
            tooltip = wrap(child.name, ChatFormatting.GREEN);
            tooltip.addAll(child.comment == null ? wrap("No tooltip defined.", ChatFormatting.RED)
                    : wrap(child.comment, ChatFormatting.YELLOW));
        }

        @Override
        void undo() {
            child.all().forEach(session::undo);
        }

        @Override
        void reset() {
            child.all().forEach(session::reset);
        }

        @Override
        boolean changed() {
            return child.all().stream().anyMatch(session::changed);
        }

        @Override
        boolean isDefault() {
            return child.all().stream().allMatch(session::isDefault);
        }

        @Override
        void place(int y, boolean shown) {
            button.setY(y);
            setShown(button, shown);
            placeEnd(y, shown);
        }

        @Override
        void draw(Canvas canvas, int y, int mouseX, int mouseY, float partialTick) {
            canvas.widget(button, mouseX, mouseY, partialTick);
            drawEnd(canvas, mouseX, mouseY, partialTick);
            hover(button, button.isMouseOver(mouseX, mouseY), tooltip, mouseY);
        }
    }

    private List<FormattedCharSequence> describe(Option option) {
        List<FormattedCharSequence> lines = wrap(option.name, ChatFormatting.GREEN);
        lines.addAll(wrap(option.comment, ChatFormatting.YELLOW));
        String shown = option.isList()
                ? "[" + String.join("], [", ((List<?>) option.defaultValue).stream().map(Object::toString).toList()) + "]"
                : option.defaultValue.toString();
        String range;
        if (option.type == Option.Type.INTEGER) {
            range = "[range: " + (int) option.min + " ~ " + (int) option.max + ", default: " + shown + "]";
        } else if (option.type == Option.Type.NUMBERS) {
            range = "[range: " + option.min + " ~ " + option.max + ", default: " + shown + "]";
        } else {
            range = "[default: " + shown + "]";
        }
        lines.addAll(wrap(range, ChatFormatting.AQUA));
        return lines;
    }
}
