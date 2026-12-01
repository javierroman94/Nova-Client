package com.novapx.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;

/** Diferencias de la API entre 26.1/26.2 (familia a) y 26.3+ (familia b). */
final class Compat {
    private Compat() {}
    static Screen screen(Minecraft c) { return c.gui.screen(); }
    static void open(Minecraft c, Screen s) { c.setScreenAndShow(s); }
    static KeyMapping key(String id, int code, KeyMapping.Category cat) { return new KeyMapping(id, code, cat); }
    static boolean guiHidden(Minecraft c) { return c.gui.hud.isHidden(); }
    /** 26.2 crea OptionsScreen con (pantalla, opciones, en partida) y 26.3 sin el tercer dato: se usa el que exista. */
    static Screen optionsScreen(Screen parent, Minecraft c) {
        try {
            for (java.lang.reflect.Constructor<?> k : OptionsScreen.class.getConstructors()) {
                Class<?>[] p = k.getParameterTypes();
                if (p.length == 2) return (Screen) k.newInstance(parent, c.options);
                if (p.length == 3 && p[2] == boolean.class) return (Screen) k.newInstance(parent, c.options, c.level != null);
            }
        } catch (ReflectiveOperationException e) {
            NovaClient.LOG.warn("No se pudo abrir Opciones: " + e);
        }
        return parent;
    }
}
