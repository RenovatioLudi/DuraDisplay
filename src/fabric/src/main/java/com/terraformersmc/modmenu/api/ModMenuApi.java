package com.terraformersmc.modmenu.api;

/**
 * Mod Menu's entry point for config screens, reduced to the one method used here, only to compile against. It is left
 * out of the jar: Mod Menu brings the real one.
 */
public interface ModMenuApi {

    default ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> null;
    }
}
