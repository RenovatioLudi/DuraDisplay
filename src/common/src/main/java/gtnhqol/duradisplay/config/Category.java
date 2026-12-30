package gtnhqol.duradisplay.config;

import java.util.ArrayList;
import java.util.List;

/** A screen of settings: the categories below it first, then its own values. */
public final class Category {

    public final String name;
    /** Null where the original's category has no comment. */
    public final String comment;
    public final List<Category> categories;
    public final List<Option> options;

    Category(String name, String comment, List<Category> categories, List<Option> options) {
        this.name = name;
        this.comment = comment;
        this.categories = categories;
        this.options = options;
    }

    /** Every value here and below. */
    public List<Option> all() {
        List<Option> all = new ArrayList<>(options);
        categories.forEach(category -> all.addAll(category.all()));
        return all;
    }
}
