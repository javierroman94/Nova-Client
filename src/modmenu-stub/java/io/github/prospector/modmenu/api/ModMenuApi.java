package io.github.prospector.modmenu.api;

/** Copia mínima de la API de Mod Menu, solo para compilar (no va dentro del .jar; en el juego se usa la de Mod Menu). */
public interface ModMenuApi {
    default ConfigScreenFactory<?> getModConfigScreenFactory() { return parent -> null; }
}
