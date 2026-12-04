package com.novapx.client.modules;

import com.novapx.client.Module;
import net.minecraft.client.MinecraftClient;

/** Bioma en el que estás, con el nombre en el idioma del juego. */
public class BiomeModule extends Module {
    public BiomeModule() {
        super("biome", "Bioma", "El bioma en el que estás.", false);
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    @Override protected String sampleLine() { return "Bosque"; }

    @Override
    public String line(MinecraftClient client) {
        if (client.player == null || client.world == null) return null;
        return com.novapx.client.Env.biome(client);
    }
}
