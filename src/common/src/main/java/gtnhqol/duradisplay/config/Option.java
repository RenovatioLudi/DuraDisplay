package gtnhqol.duradisplay.config;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * One setting as the settings screen sees it. The value is a Boolean for switches, a String for numbers, choices and
 * colours, and a list of Strings for the two fixed length lists.
 */
public final class Option {

    public enum Type { BOOLEAN, INTEGER, CHOICE, HEX, NUMBERS, HEXES }

    private static final Pattern HEX = Pattern.compile("^(?:[0-9a-fA-F]{3}){1,2}$");

    public final String name;
    public final Type type;
    public final Object defaultValue;
    public final String comment;
    public final double min;
    public final double max;
    public final List<String> choices;
    private final Supplier<Object> get;
    private final Consumer<Object> set;

    Option(String name, Type type, Object defaultValue, double min, double max, List<String> choices, String comment,
            Supplier<Object> get, Consumer<Object> set) {
        this.name = name;
        this.type = type;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.choices = choices;
        this.comment = comment;
        this.get = get;
        this.set = set;
    }

    public Object get() {
        return get.get();
    }

    public void set(Object value) {
        set.accept(value);
    }

    public boolean isList() {
        return type == Type.NUMBERS || type == Type.HEXES;
    }

    /** Whether a typed value, or one entry of a list, can be saved as it stands. */
    public boolean accepts(String text) {
        switch (type) {
            case HEX:
            case HEXES:
                return HEX.matcher(text.trim().replace("#", "")).matches();
            case INTEGER:
            case NUMBERS:
                // whole numbers only as digits: 5.0 and 1e0 would not be saved
                if (type == Type.INTEGER && !text.trim().matches("[+-]?\\d+")) {
                    return false;
                }
                try {
                    double number = Double.parseDouble(text.trim());
                    return number >= min && number <= max;
                } catch (NumberFormatException e) {
                    return false;
                }
            default:
                return true;
        }
    }
}
