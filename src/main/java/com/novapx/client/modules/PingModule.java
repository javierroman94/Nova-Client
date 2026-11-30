package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

/** Latencia con el servidor (la que muestra la lista de jugadores). */
public class PingModule extends Module {
    private final Setting.Choice format;

    public PingModule() {
        super("ping", "Ping", "Tu latencia con el servidor en milisegundos.", false);
        format = add(new Setting.Choice("format", "Formato", 0, "35 ms", "Ping: 35"));
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    private String format(int ms) { return format.index() == 1 ? "Ping: " + ms : ms + " ms"; }

    @Override protected String sampleLine() { return format(35); }

    @Override
    public String line(MinecraftClient c) {
        if (c.player == null || c.getNetworkHandler() == null) return null;
        PlayerListEntry e = c.getNetworkHandler().getPlayerListEntry(c.player.getUuid());
        return e == null ? null : format(e.getLatency());
    }
}
