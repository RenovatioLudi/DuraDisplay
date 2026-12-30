package gtnhqol.duradisplay.gui;

import gtnhqol.duradisplay.config.Option;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The editor for a list of fixed length, like Forge's 1.7.10 one: a text field per entry marked with a tick or a
 * cross, and no way to add or remove one. Done waits until every entry can be read.
 */
final class ListEditScreen extends ListScreen {

    private final Session session;
    private final Option option;
    private final List<String> before;
    private final List<String> entries;
    private Button doneButton;

    ListEditScreen(Screen parent, Session session, Option option, List<String> titles) {
        super(parent, titles);
        this.session = session;
        this.option = option;
        before = List.copyOf(session.list(option));
        entries = new ArrayList<>(before);
    }

    @Override
    protected void init() {
        clearWidgets();
        rows.clear();
        Button[] undo = new Button[1];
        Button[] reset = new Button[1];
        doneButton = footer(0, this::done, undo, reset, () -> replace(before), () -> replace(defaults())).done();
        undoButton = undo[0];
        resetButton = reset[0];
        for (int i = 0; i < entries.size(); i++) {
            rows.add(new LineRow(i));
        }
    }

    private List<String> defaults() {
        return ((List<?>) option.defaultValue).stream().map(Object::toString).toList();
    }

    private void replace(List<String> with) {
        entries.clear();
        entries.addAll(with);
        init();
    }

    private void done() {
        session.put(option, entries.stream().map(String::trim).toList());
        open(parent);
    }

    @Override
    protected int scrollBarX() {
        return width - width / 4;
    }

    @Override
    protected void updateButtons() {
        doneButton.active = entries.stream().allMatch(option::accepts);
        undoButton.active = !entries.equals(before);
        resetButton.active = !entries.equals(defaults());
    }

    private final class LineRow extends Row {
        private final int index;
        private final EditBox box;

        LineRow(int index) {
            this.index = index;
            box = input(new EditBox(font, width / 4 + 1, 0, width / 2 - 3, 16, Component.empty()));
            box.setMaxLength(10000);
            box.setValue(entries.get(index));
            box.setResponder(text -> entries.set(index, text));
        }

        @Override
        void place(int y, boolean shown) {
            box.setY(y + 1);
            setShown(box, shown);
        }

        @Override
        void draw(Canvas canvas, int y, int mouseX, int mouseY, float partialTick) {
            boolean good = option.accepts(entries.get(index));
            String mark = good ? "\u00a7a\u2714" : "\u00a7c\u2715";
            canvas.text(font, mark, width / 4 - font.width(mark) - 2, y + 5, 0xFFFFFF);
            canvas.widget(box, mouseX, mouseY, partialTick);
        }
    }
}
