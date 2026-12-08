package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.NovaClient;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Marcadores: pulsa B para marcar el sitio donde estás. El HUD muestra la distancia y una flecha hacia el último
 * marcador (o el más cercano), para volver a una cueva, a tu base o a donde dejaste las cosas.
 * Viven en memoria mientras sigas en esa partida: al salir del mundo o del servidor se borran.
 */
public class MarkersModule extends Module {
    private static final int MAX = 9;
    private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

    private static final class Marker {
        final double x, y, z;
        final int n;
        Marker(double x, double y, double z, int n) { this.x = x; this.y = y; this.z = z; this.n = n; }
    }

    private final List<Marker> markers = new ArrayList<>();
    private int counter;
    private Object world;
    private final Setting.Choice target;

    public MarkersModule() {
        super("markers", "Marcadores (tecla B)", "Pulsa B para marcar donde estás; el HUD te indica la distancia y la dirección para volver.", true);
        target = add(new Setting.Choice("target", "Mostrar", 0, "El último", "El más cercano"));
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }
    @Override public String actionTitle() { return "Marcadores guardados"; }
    @Override public String actionLabel() { return "Borrar todos"; }
    @Override public void action(Runnable back) { markers.clear(); counter = 0; refresh(); back.run(); }

    @Override
    public void tick(MinecraftClient client) {
        // Otra partida (u otra dimensión): los marcadores de antes ya no sirven.
        if (client.world != world) { world = client.world; markers.clear(); counter = 0; }
        if (NovaClient.markerKey == null) return;
        while (NovaClient.markerKey.wasPressed()) {
            if (!enabled || client.currentScreen != null || client.player == null) continue;
            if (markers.size() >= MAX) markers.remove(0);
            counter = counter >= 99 ? 1 : counter + 1;
            markers.add(new Marker(client.player.getX(), client.player.getY(), client.player.getZ(), counter));
            refresh();
        }
    }

    private Marker pick(MinecraftClient client) {
        if (markers.isEmpty()) return null;
        if (target.index() == 0 || client.player == null) return markers.get(markers.size() - 1);
        Marker best = null;
        double bestD = Double.MAX_VALUE;
        for (Marker m : markers) {
            double d = dist2(client, m);
            if (d < bestD) { bestD = d; best = m; }
        }
        return best;
    }

    private static double dist2(MinecraftClient c, Marker m) {
        double dx = m.x - c.player.getX(), dz = m.z - c.player.getZ();
        return dx * dx + dz * dz;
    }

    /** Flecha hacia el marcador según hacia dónde miras: ↑ = delante. */
    static String arrow(double lookX, double lookZ, double dx, double dz) {
        if (Math.abs(dx) < 0.5 && Math.abs(dz) < 0.5) return "•";
        double rel = Math.atan2(dz, dx) - Math.atan2(lookZ, lookX);
        int sector = (int) Math.round(rel / (Math.PI / 4));
        return ARROWS[(sector % 8 + 8) % 8];
    }

    @Override protected String sampleLine() { return "◆ 1 · 34 m ↗ · Y +3"; }

    @Override
    public String line(MinecraftClient client) {
        if (client.player == null) return null;
        Marker m = pick(client);
        if (m == null) return null;
        double dx = m.x - client.player.getX(), dz = m.z - client.player.getZ();
        int meters = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
        Vec3d look = client.player.getRotationVector();
        int dy = (int) Math.round(m.y - client.player.getY());
        String height = Math.abs(dy) >= 2 ? " · Y " + (dy > 0 ? "+" : "") + dy : "";
        String count = markers.size() > 1 ? " (" + markers.size() + ")" : "";
        return "◆ " + m.n + " · " + meters + " m " + arrow(look.x, look.z, dx, dz) + height + count;
    }
}
