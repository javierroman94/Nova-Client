package com.novapx.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;

/** Dibujo en pantalla para 1.8.9 (la misma API que Gfx en los demás proyectos, para la interfaz compartida). */
public final class Gfx {
    private final TextRenderer font = MinecraftClient.getInstance().textRenderer;

    public void fill(int x1, int y1, int x2, int y2, int color) { DrawableHelper.fill(x1, y1, x2, y2, color); }
    public void text(String s, int x, int y, int color) { font.drawWithShadow(s, x, y, color); }
    public void plain(String s, int x, int y, int color) { font.draw(s, x, y, color); }
    public void centered(String s, int cx, int y, int color) { font.drawWithShadow(s, cx - font.getStringWidth(s) / 2, y, color); }
    public int width(String s) { return font.getStringWidth(s); }
    public String trim(String s, int w) { return font.trimToWidth(s, w); }
}
