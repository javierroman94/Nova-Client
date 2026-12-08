package com.novapx.client;

import com.novapx.client.modules.ArmorModule;
import com.novapx.client.modules.AutoSprintModule;
import com.novapx.client.modules.MarkersModule;
import com.novapx.client.modules.BiomeModule;
import com.novapx.client.modules.ClockModule;
import com.novapx.client.modules.CoordsModule;
import com.novapx.client.modules.CpsModule;
import com.novapx.client.modules.FpsModule;
import com.novapx.client.modules.FrameTimeModule;
import com.novapx.client.modules.KeystrokesModule;
import com.novapx.client.modules.MemoryModule;
import com.novapx.client.modules.ModeModule;
import com.novapx.client.modules.PingModule;
import com.novapx.client.modules.PotionsModule;
import com.novapx.client.modules.ServerInfoModule;
import com.novapx.client.modules.SmoothAnimModule;
import com.novapx.client.modules.ZoomModule;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // Modos: encender uno apaga el otro y ajusta módulos y gráficos (NovaMode).
        modules.add(new ModeModule("pvp"));
        modules.add(new ModeModule("classic"));
        modules.add(new ModeModule("perf"));
        modules.add(new FpsModule());
        modules.add(new CpsModule());
        modules.add(new CoordsModule());
        modules.add(new KeystrokesModule());
        modules.add(new ArmorModule());
        modules.add(new PotionsModule());
        modules.add(new PingModule());
        modules.add(new ClockModule());
        modules.add(new MemoryModule());
        modules.add(new FrameTimeModule());
        modules.add(new BiomeModule());
        modules.add(new ServerInfoModule());
        modules.add(new ZoomModule());
        modules.add(new MarkersModule());
        modules.add(new AutoSprintModule());
        // Las animaciones necesitan un mixin que no existe en todas las versiones de Minecraft.
        if (hasMixins()) modules.add(new SmoothAnimModule());
        // Para añadir un módulo nuevo: crea la clase en modules/ y regístrala aquí.
    }

    private static boolean hasMixins() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("nova_client")
                .map(c -> c.findPath("nova_client.anim.mixins.json").isPresent()).orElse(false);
    }

    public List<Module> all() { return Collections.unmodifiableList(modules); }

    public void tick(MinecraftClient client) {
        for (Module m : modules) m.tick(client);
    }

    /** Elemento del HUD ya colocado en pantalla. */
    public static final class Placed {
        public final Module module;
        public final int x, y, w, h;
        Placed(Module module, int x, int y, int w, int h) { this.module = module; this.x = x; this.y = y; this.w = w; this.h = h; }
    }

    /**
     * Coloca los elementos del HUD de los módulos activos. Los que no se han movido van apilados arriba a la izquierda
     * (como siempre: primero los de texto y luego los gráficos); los movidos, en su posición guardada.
     * «preview» = editor del HUD: muestra datos de ejemplo cuando no los hay.
     */
    public List<Placed> layout(Gfx g, int sw, int sh, boolean preview) {
        List<Placed> out = new ArrayList<>();
        int y = 4;
        // Dos pasadas para mantener el orden de siempre: texto (una línea) y luego gráficos.
        for (int pass = 0; pass < 2; pass++) {
            for (Module m : modules) {
                if (!m.isEnabled() || !m.hasHud()) continue;
                int[] size = m.hudSize(g, preview);
                if (size[0] <= 0 || size[1] <= 0) continue;
                boolean text = !m.graphicHud();
                if (text != (pass == 0)) continue;
                int x, py;
                if (m.hudX >= 0 && m.hudY >= 0) {
                    x = Math.round(m.hudX * Math.max(0, sw - size[0]));
                    py = Math.round(m.hudY * Math.max(0, sh - size[1]));
                } else {
                    x = text ? 3 : 6;
                    py = text ? y : y + 4;
                    y += text ? 14 : size[1] + 6;
                }
                out.add(new Placed(m, x, py, size[0], size[1]));
            }
        }
        return out;
    }

    /** Dibuja el HUD (no mientras está abierto el editor del HUD, que lo dibuja él mismo). */
    public void draw(MinecraftClient client, Gfx ctx) {
        FrameStats.mark();
        if (client.options.hudHidden || Compat.debugOpen(client) || Nav.canvasOpen(HudEditor.class)) return;
        int sw = client.getWindow().getScaledWidth(), sh = client.getWindow().getScaledHeight();
        for (Placed p : layout(ctx, sw, sh, false)) p.module.drawHud(ctx, p.x, p.y, false);
    }
}
