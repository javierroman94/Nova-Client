package com.novapx.client.modules;

import com.novapx.client.Gfx;
import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

/** Teclas W A S D y espacio en pantalla; se iluminan al pulsarlas. */
public class KeystrokesModule extends Module {
    private static final int SIZE = 20, GAP = 2;
    private final Setting.Toggle space;
    private final Setting.Choice pressed;
    private final Setting.Choice background;

    public KeystrokesModule() {
        super("keystrokes", "Teclas", "Muestra W A S D y espacio al pulsarlos.", true);
        space = add(new Setting.Toggle("space", "Barra espaciadora", true));
        pressed = add(Setting.color("pressed", "Color al pulsar", 0));
        background = add(new Setting.Choice("background", "Fondo", 0, "Oscuro", "Nova", "Claro"));
    }

    @Override public boolean hasHud() { return true; }
    @Override public boolean graphicHud() { return true; }

    private void key(Gfx ctx, int x, int y, int w, String label, boolean on) {
        int off = background.index() == 1 ? 0xB0101318 : (background.index() == 2 ? 0x55FFFFFF : 0x88000000);
        int lit = Setting.colorOf(pressed) & 0xCCFFFFFF;
        ctx.fill(x, y, x + w, y + SIZE, on ? lit : off);
        if (!on && background.index() == 1) ctx.fill(x, y + SIZE - 1, x + w, y + SIZE, 0xFF168BFF);
        int tw = ctx.width(label);
        ctx.plain(label, x + (w - tw) / 2, y + 6, on ? 0xFF000000 : 0xFFFFFFFF);
    }

    @Override
    public int[] hudSize(Gfx g, boolean preview) {
        int step = SIZE + GAP;
        return new int[]{step * 3 - GAP, step * (space.get() ? 3 : 2) - GAP};
    }

    @Override
    public void drawHud(Gfx ctx, int x, int y, boolean preview) {
        MinecraftClient c = MinecraftClient.getInstance();
        KeyBinding[] o = {c.options.forwardKey, c.options.leftKey, c.options.backKey, c.options.rightKey, c.options.jumpKey};
        int step = SIZE + GAP;
        key(ctx, x + step, y, SIZE, "W", o[0].isPressed());
        key(ctx, x, y + step, SIZE, "A", o[1].isPressed());
        key(ctx, x + step, y + step, SIZE, "S", o[2].isPressed());
        key(ctx, x + step * 2, y + step, SIZE, "D", o[3].isPressed());
        if (space.get()) key(ctx, x, y + step * 2, step * 3 - GAP, "ESPACIO", o[4].isPressed());
    }
}
