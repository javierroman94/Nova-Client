package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;

public class FpsModule extends Module {
    private final Setting.Choice format;

    public FpsModule() {
        super("fps", "FPS", "Muestra los fotogramas por segundo.", true);
        format = add(new Setting.Choice("format", "Formato", 0, "120 FPS", "FPS: 120", "120"));
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    /** 1.8.9 no tiene un lector de FPS público: el texto de depuración empieza por «NN fps». */
    private static int fps(MinecraftClient client) {
        String s = client.fpsDebugString;
        if (s == null) return 0;
        int i = 0;
        while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
        try { return i == 0 ? 0 : Integer.parseInt(s.substring(0, i)); } catch (NumberFormatException e) { return 0; }
    }

    @Override
    public String line(MinecraftClient client) {
        int fps = fps(client);
        switch (format.index()) {
            case 1: return "FPS: " + fps;
            case 2: return String.valueOf(fps);
            default: return fps + " FPS";
        }
    }
}
