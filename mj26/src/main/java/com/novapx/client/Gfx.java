package com.novapx.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** Dibujo en pantalla para 26.x (la misma API que Gfx en el proyecto principal, para la interfaz compartida). */
public final class Gfx {
    private final GuiGraphicsExtractor g;
    private final Font font = Minecraft.getInstance().font;

    public Gfx(GuiGraphicsExtractor g) { this.g = g; }

    public void fill(int x1, int y1, int x2, int y2, int color) { g.fill(x1, y1, x2, y2, color); }
    public void text(String s, int x, int y, int color) { g.text(font, s, x, y, color, true); }
    public void plain(String s, int x, int y, int color) { g.text(font, s, x, y, color, false); }
    public void centered(String s, int cx, int y, int color) { g.text(font, s, cx - font.width(s) / 2, y, color, true); }
    public int width(String s) { return font.width(s); }
    public String trim(String s, int w) { return font.plainSubstrByWidth(s, w); }
    public void item(ItemStack s, int x, int y) { g.item(s, x, y); }
    public void overlay(ItemStack s, int x, int y) { g.itemDecorations(font, s, x, y); }
}
