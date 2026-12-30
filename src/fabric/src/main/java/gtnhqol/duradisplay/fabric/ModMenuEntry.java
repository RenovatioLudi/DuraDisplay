package gtnhqol.duradisplay.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import gtnhqol.duradisplay.gui.ConfigScreen;

/** The Config button in Mod Menu's list; only Mod Menu loads this class. */
public final class ModMenuEntry implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigScreen::create;
    }
}
