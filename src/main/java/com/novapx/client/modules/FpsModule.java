package com.novapx.client.modules;

import com.novapx.client.Env;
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

    @Override
    public String line(MinecraftClient client) {
        int fps = Env.fps(client);
        switch (format.index()) {
            case 1: return "FPS: " + fps;
            case 2: return String.valueOf(fps);
            default: return fps + " FPS";
        }
    }
}
