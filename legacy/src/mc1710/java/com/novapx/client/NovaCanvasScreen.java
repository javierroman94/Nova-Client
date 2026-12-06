package com.novapx.client;

import net.minecraft.client.gui.screen.Screen;

/** Pantalla que muestra un Canvas de Nova (ajustes de un mod, editor del HUD) en 1.8.9. */
public class NovaCanvasScreen extends Screen {
    public final Canvas canvas;
    private final Mouse mouse = new Mouse();

    public NovaCanvasScreen(Canvas canvas) { this.canvas = canvas; }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        if (!(canvas.showWorld() && client.world != null)) renderBackground();
        mouse.update();
        canvas.render(new Gfx(), width, height, mouseX, mouseY, mouse);
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        if (button == 0 || button == 1) mouse.press(button);
    }

    @Override
    protected void keyPressed(char c, int key) {
        if (key == 1) canvas.back(); // Esc
    }

    @Override public boolean shouldPauseGame() { return false; }
}
