package com.novapx.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Pantalla base de Nova (variante «modern2»): da acceso al fondo vanilla con desenfoque cuando esta versión lo tiene. */
public abstract class NovaScreenBase extends Screen {
    protected NovaScreenBase(Text title) { super(title); }

    /** Panorama de Minecraft con su desenfoque (y el mundo desenfocado si se abre dentro de una partida). */
    protected boolean vanillaBlurBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        return true;
    }
}
