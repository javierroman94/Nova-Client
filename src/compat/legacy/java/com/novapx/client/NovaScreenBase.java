package com.novapx.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Pantalla base de Nova (variante «legacy»): da acceso al fondo vanilla con desenfoque cuando esta versión lo tiene. */
public abstract class NovaScreenBase extends Screen {
    protected NovaScreenBase(Text title) { super(title); }

    /** 1.20 y 1.20.1: Minecraft no tiene fondo desenfocado; se usa el fondo propio de Nova. */
    protected boolean vanillaBlurBackground(DrawContext ctx, int mouseX, int mouseY, float delta) { return false; }
}
