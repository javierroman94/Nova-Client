package com.novapx.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.item.ItemRenderer;

/** Dibujo en pantalla para 1.8.9 (la misma API que Gfx en los demás proyectos, para la interfaz compartida). */
public final class Gfx {
    private final TextRenderer font = MinecraftClient.getInstance().textRenderer;

    public void fill(int x1, int y1, int x2, int y2, int color) { DrawableHelper.fill(x1, y1, x2, y2, color); }
    public void text(String s, int x, int y, int color) { font.draw(s, x, y, color, true); }
    public void plain(String s, int x, int y, int color) { font.draw(s, x, y, color); }
    public void centered(String s, int cx, int y, int color) { font.draw(s, cx - font.getStringWidth(s) / 2, y, color, true); }
    public int width(String s) { return font.getStringWidth(s); }
    public String trim(String s, int w) { return font.trimToWidth(s, w); }

    private static final ItemRenderer ITEMS = new ItemRenderer();

    public void item(ItemStack s, int x, int y) {
        MinecraftClient mc = MinecraftClient.getInstance();
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL12.GL_RESCALE_NORMAL);
        DiffuseLighting.enable();
        ITEMS.method_5762(font, mc.getTextureManager(), s, x, y);
        DiffuseLighting.disable();
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL12.GL_RESCALE_NORMAL);
    }
    public void overlay(ItemStack s, int x, int y) {
        ITEMS.method_1549(font, MinecraftClient.getInstance().getTextureManager(), s, x, y);
    }
}
