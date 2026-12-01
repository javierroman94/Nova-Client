package com.novapx.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Modos de Nova Client: «PvP» (FPS y HUD para pelear), «Clásico» (construir y jugar tranquilo) y «Rendimiento»
 * (lo más ligero, para ordenadores modestos).
 * Encender uno apaga el otro, cambia los módulos y ajusta los gráficos al momento.
 * Los gráficos se cambian por options.txt y se recargan, así funciona igual en todas las versiones.
 */
public final class NovaMode {
    private NovaMode() {}

    // Cada versión de Minecraft entiende unas claves u otras: las que no conoce las ignora.
    // renderClouds va dos veces: el formato viejo (sin comillas) y el nuevo (con comillas); gana el que entienda.
    private static final String[] PVP = {
        "renderDistance:8", "simulationDistance:6", "maxFps:260", "particles:2", "biomeBlendRadius:0",
        "enableVsync:false", "entityShadows:false", "bobView:false", "graphicsMode:0", "fancyGraphics:false",
        "entityDistanceScaling:0.5", "renderClouds:false", "renderClouds:\"false\""
    };
    private static final String[] CLASSIC = {
        "renderDistance:12", "simulationDistance:8", "maxFps:144", "particles:0", "biomeBlendRadius:2",
        "entityShadows:true", "bobView:true", "graphicsMode:1", "fancyGraphics:true",
        "entityDistanceScaling:1.0", "renderClouds:\"true\"", "renderClouds:true",
        "ao:2", "ao:true", "mipmapLevels:4"  // devuelve lo que quita el modo Rendimiento
    };
    // Rendimiento: para ordenadores modestos. Lo más ligero sin cambiar cómo se juega (iluminación suave, mipmaps y
    // distancia más bajos que en PvP). «ao» va en los dos formatos: primero el viejo (número) y luego el nuevo (sí/no); cada versión se queda con el que entiende.
    private static final String[] PERF = {
        "renderDistance:6", "simulationDistance:5", "maxFps:260", "particles:2", "biomeBlendRadius:0",
        "enableVsync:false", "entityShadows:false", "bobView:false", "graphicsMode:0", "fancyGraphics:false",
        "ao:0", "ao:false", "mipmapLevels:0", "entityDistanceScaling:0.5", "renderClouds:false", "renderClouds:\"false\""
    };
    /** Nivel «Máximo» del modo Rendimiento: igual, pero con distancia de renderizado 4. */
    private static String[] perfMax() {
        String[] out = PERF.clone();
        for (int i = 0; i < out.length; i++) if (out[i].startsWith("renderDistance:")) out[i] = "renderDistance:4";
        return out;
    }

    private static boolean perfMaxSelected(ModuleManager modules) {
        for (Module m : modules.all()) {
            if (!m.id.equals("mode_perf")) continue;
            for (Setting s : m.settings()) if (s.id.equals("level") && s instanceof Setting.Choice) return ((Setting.Choice) s).index() == 1;
        }
        return false;
    }

    private static final String[] PVP_ON = {"cps", "keystrokes", "fps", "armor", "zoom"};
    private static final String[] PVP_OFF = {"coords", "smooth_anim"};
    private static final String[] CLASSIC_ON = {"fps", "coords", "armor", "zoom", "smooth_anim"};
    private static final String[] CLASSIC_OFF = {"cps", "keystrokes"};
    private static final String[] PERF_ON = {"fps"};
    private static final String[] PERF_OFF = {"smooth_anim"};
    private static final String[] MODES = {"mode_pvp", "mode_classic", "mode_perf"};

    /** Enciende un modo («pvp», «classic» o «perf»): apaga los otros y ajusta módulos y gráficos. Se llama desde el menú. */
    public static void apply(ModuleManager modules, String mode) {
        String self = "mode_" + mode;
        String[] on = mode.equals("pvp") ? PVP_ON : mode.equals("perf") ? PERF_ON : CLASSIC_ON;
        String[] off = mode.equals("pvp") ? PVP_OFF : mode.equals("perf") ? PERF_OFF : CLASSIC_OFF;
        String[] graphics = mode.equals("pvp") ? PVP : mode.equals("perf") ? (perfMaxSelected(modules) ? perfMax() : PERF) : CLASSIC;
        for (Module m : modules.all()) {
            if (has(MODES, m.id) && !m.id.equals(self)) m.setEnabled(false);
            if (has(on, m.id)) m.setEnabled(true);
            if (has(off, m.id)) m.setEnabled(false);
        }
        Config.save(modules);
        Minecraft c = Minecraft.getInstance();
        try {
            c.options.save();
            Path file = FabricLoader.getInstance().getGameDir().resolve("options.txt");
            String text = Files.exists(file) ? new String(Files.readAllBytes(file), StandardCharsets.UTF_8) : "";
            Files.write(file, merge(text, graphics).getBytes(StandardCharsets.UTF_8));
            c.options.load();
            c.options.save();
            // 26.1 lo llama allChanged y 26.2+ resetLevelRenderData: se usa el que exista.
            if (c.levelRenderer != null) {
                for (String name : new String[] {"resetLevelRenderData", "allChanged"}) {
                    try { c.levelRenderer.getClass().getMethod(name).invoke(c.levelRenderer); break; } catch (NoSuchMethodException ignored) {}
                }
            }
        } catch (Exception e) {
            NovaClient.LOG.warn("No se pudieron cambiar los gráficos del modo: " + e);
        }
        // El menú se vuelve a abrir para que todos los interruptores muestren su estado nuevo.
        Compat.open(c, new NovaMenuScreen(modules));
    }

    private static boolean has(String[] list, String id) {
        for (String s : list) if (s.equals(id)) return true;
        return false;
    }

    /** Cambia las claves dadas y deja el resto de options.txt como estaba. */
    static String merge(String text, String[] lines) {
        Map<String, List<String>> set = new LinkedHashMap<>();
        for (String l : lines) set.computeIfAbsent(l.substring(0, l.indexOf(':')), k -> new ArrayList<>()).add(l);
        StringBuilder out = new StringBuilder();
        for (String raw : text.split("\r?\n")) {
            if (raw.isEmpty()) continue;
            int i = raw.indexOf(':');
            if (i > 0 && set.containsKey(raw.substring(0, i))) continue;
            out.append(raw).append('\n');
        }
        for (List<String> ls : set.values()) for (String l : ls) out.append(l).append('\n');
        return out.toString();
    }
}
