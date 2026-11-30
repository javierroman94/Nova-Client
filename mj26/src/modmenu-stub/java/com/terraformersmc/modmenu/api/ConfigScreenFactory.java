package com.terraformersmc.modmenu.api;

import net.minecraft.client.gui.screens.Screen;

/** Copia mínima de la API de Mod Menu, solo para compilar (no va dentro del .jar; en el juego se usa la de Mod Menu). */
@FunctionalInterface
public interface ConfigScreenFactory<S extends Screen> {
    S create(Screen parent);
}
