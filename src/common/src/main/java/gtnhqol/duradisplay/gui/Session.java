package gtnhqol.duradisplay.gui;

import gtnhqol.duradisplay.config.Option;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The values as edited so far. Nothing reaches the config until Done on the first screen, and leaving that screen
 * with Escape drops them.
 */
final class Session {

    private final Map<String, Edit> edited = new HashMap<>();

    private record Edit(Option option, Object value) {
    }

    /** Options are rebuilt with each screen tree, so edits are filed by the category path as well as the name. */
    private final Map<Option, String> keys = new HashMap<>();

    void file(Option option, String path) {
        keys.put(option, path + "." + option.name);
    }

    Object value(Option option) {
        Edit edit = edited.get(keys.get(option));
        return edit != null ? edit.value : option.get();
    }

    String text(Option option) {
        return (String) value(option);
    }

    List<String> list(Option option) {
        return ((List<?>) value(option)).stream().map(Object::toString).toList();
    }

    void put(Option option, Object value) {
        edited.put(keys.get(option), new Edit(option, value));
    }

    boolean changed(Option option) {
        return !value(option).equals(option.get());
    }

    boolean isDefault(Option option) {
        return value(option).equals(option.defaultValue);
    }

    boolean valid(Option option) {
        if (option.isList()) {
            return list(option).stream().allMatch(option::accepts);
        }
        return option.type == Option.Type.BOOLEAN || option.accepts(text(option));
    }

    void undo(Option option) {
        edited.remove(keys.get(option));
    }

    void reset(Option option) {
        put(option, option.defaultValue);
    }

    boolean anyChanged() {
        return edited.values().stream().anyMatch(edit -> !edit.value.equals(edit.option.get()));
    }

    /**
     * Writes the changed values into the config. A number outside its range is pulled into it; anything that cannot
     * be read goes back to the default.
     */
    void apply() {
        for (Edit edit : edited.values()) {
            Option option = edit.option;
            Object value = edit.value;
            if (value.equals(option.get())) {
                continue;
            }
            if (option.type == Option.Type.INTEGER) {
                try {
                    double number = Long.parseLong(((String) value).trim());
                    value = Integer.toString((int) Math.max(option.min, Math.min(option.max, number)));
                } catch (NumberFormatException e) {
                    value = option.defaultValue;
                }
            } else if (option.type == Option.Type.HEX && !option.accepts((String) value)) {
                value = option.defaultValue;
            } else if (option.isList() && !((List<?>) value).stream().allMatch(v -> option.accepts(v.toString()))) {
                value = option.defaultValue;
            }
            option.set(value);
        }
    }
}
