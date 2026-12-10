package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.OfficialServer;
import com.novapx.client.Setting;
import net.minecraft.client.Minecraft;

/** Dónde juegas. Por defecto solo dice «Multijugador» para no enseñar la dirección en directos ni capturas. */
public class ServerInfoModule extends Module {
    private final Setting.Choice show;

    public ServerInfoModule() {
        super("server", "Información del servidor", "Si juegas solo o en un servidor (la dirección es opcional).", false);
        show = add(new Setting.Choice("show", "Mostrar", 0, "Solo el tipo", "Nombre", "Dirección", "Red Nova"));
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    @Override protected String sampleLine() { return show.index() == 2 ? "play.ejemplo.net" : show.index() == 1 ? "Mi servidor" : "Multijugador"; }

    @Override
    public String line(Minecraft client) {
        if (client.player == null) return null;
        net.minecraft.client.multiplayer.ServerData d = client.getCurrentServer();
        if (d == null) return "Un jugador";
        if (show.index() == 3 && OfficialServer.matches(d.ip)) return "NOVA PX · Oficial";
        if (show.index() == 2 && d.ip != null && !d.ip.isEmpty()) return d.ip;
        if (show.index() == 1 && d.name != null && !d.name.isEmpty()) return d.name;
        return "Multijugador";
    }
}
