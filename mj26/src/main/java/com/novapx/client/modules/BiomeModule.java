package com.novapx.client.modules;

import com.novapx.client.Module;
import net.minecraft.client.Minecraft;

/** Bioma en el que estás, con el nombre en el idioma del juego. */
public class BiomeModule extends Module {
    public BiomeModule() {
        super("biome", "Bioma", "El bioma en el que estás.", false);
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    @Override protected String sampleLine() { return "Bosque"; }

    @Override
    public String line(Minecraft client) {
        if (client.player == null || client.level == null) return null;
        java.util.Optional<net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>> key =
                client.level.getBiome(client.player.blockPosition()).unwrapKey();
        if (key.isEmpty()) return null;
        return net.minecraft.client.resources.language.I18n.get(net.minecraft.util.Util.makeDescriptionId("biome", key.get().identifier()));
    }
}
