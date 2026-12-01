package com.novapx.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Pantalla que muestra un Canvas de Nova (inicio, ajustes de un mod, editor del HUD) en 26.x. */
public class NovaCanvasScreen extends Screen {
    public final Canvas canvas;
    private final Mouse mouse = new Mouse();

    public NovaCanvasScreen(Canvas canvas) {
        super(Component.literal("Nova Client"));
        this.canvas = canvas;
    }

    /** En el editor del HUD se ve la partida tal cual; si no, el fondo desenfocado de Minecraft. */
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        if (canvas.showWorld() && this.minecraft.level != null) return;
        super.extractBackground(g, mouseX, mouseY, delta);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        mouse.update();
        canvas.render(new Gfx(g), width, height, mouseX, mouseY, mouse);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() >= 0 && event.button() < 2) Nav.held[event.button()] = true;
        mouse.press(event.button());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() >= 0 && event.button() < 2) Nav.held[event.button()] = false;
        return true;
    }

    @Override
    public void removed() {
        Nav.held[0] = Nav.held[1] = false;
        super.removed();
    }

    @Override public void onClose() { canvas.back(); }
    @Override public boolean isPauseScreen() { return false; }
}
