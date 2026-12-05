package com.novapx.client.modules;

import com.novapx.client.FrameStats;
import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;

/** Tiempo medio por fotograma y «1 % bajo»: sirve para ver tirones que la media de FPS no enseña. */
public class FrameTimeModule extends Module {
    private final Setting.Choice format;

    public FrameTimeModule() {
        super("frametime", "Tiempos de fotograma", "Milisegundos por fotograma y el 1 % bajo (los tirones).", false);
        format = add(new Setting.Choice("format", "Formato", 0, "8.3 ms · 1% 72", "8.3 ms"));
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    private String text(double ms, int low) {
        String t = String.format(java.util.Locale.ROOT, "%.1f ms", ms);
        return format.index() == 1 || low <= 0 ? t : t + " · 1% " + low;
    }

    @Override protected String sampleLine() { return text(8.3, 72); }

    @Override
    public String line(MinecraftClient client) {
        return FrameStats.frames() < 10 ? null : text(FrameStats.averageMs(), FrameStats.onePercentLowFps());
    }
}
