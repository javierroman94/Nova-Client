package com.novapx.client;

/** Contenido de una pantalla de Nova dibujado y manejado sin widgets (editor del HUD, ajustes de un mod). */
public interface Canvas {
    /** true: se ve la partida sin desenfocar (editor del HUD); false: fondo desenfocado o el de Nova. */
    boolean showWorld();

    void render(Gfx g, int sw, int sh, int mx, int my, Mouse mouse);

    /** Esc o el botón de volver. */
    void back();
}
