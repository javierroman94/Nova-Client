package com.novapx.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Botón de configuración de Nova Client en Mod Menu: abre el panel de mods de Nova y, al cerrarlo, vuelve a Mod Menu. */
public class NovaModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new NovaMenuScreen(NovaClient.modules, parent);
    }
}
