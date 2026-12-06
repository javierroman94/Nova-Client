package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;

/** Memoria que usa el juego. */
public class MemoryModule extends Module {
    private final Setting.Choice format;

    public MemoryModule() {
        super("memory", "Memoria", "Memoria que está usando el juego.", false);
        format = add(new Setting.Choice("format", "Formato", 0, "MB usados", "Porcentaje"));
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    @Override
    public String line(MinecraftClient c) {
        Runtime r = Runtime.getRuntime();
        long used = (r.totalMemory() - r.freeMemory()) / (1024 * 1024), max = r.maxMemory() / (1024 * 1024);
        return format.index() == 1 ? "Mem " + (used * 100 / Math.max(1, max)) + "%" : "Mem " + used + "/" + max + " MB";
    }
}
