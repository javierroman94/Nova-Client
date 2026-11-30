package com.novapx.client;

import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;

/** Botón de configuración de Nova Client en Mod Menu 1.10 (Minecraft 1.15.2): abre el panel de mods de Nova y, al cerrarlo, vuelve a Mod Menu. */
public class NovaModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new NovaMenuScreen(NovaClient.modules, parent);
    }
}
