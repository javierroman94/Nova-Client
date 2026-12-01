package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.NovaClient;
import com.novapx.client.NovaMode;
import com.novapx.client.OptimizeCanvas;
import com.novapx.client.Nav;
import com.novapx.client.Setting;

/** Interruptor de modo (PvP, Clásico o Rendimiento). Al encenderlo apaga los otros y ajusta módulos y gráficos. */
public class ModeModule extends Module {
    private final String mode;

    public ModeModule(String mode) {
        super("mode_" + mode,
              mode.equals("pvp") ? "\u2694 Modo PvP" : mode.equals("perf") ? "\u26a1 Modo Rendimiento" : "\u2302 Modo Cl\u00e1sico",
              mode.equals("pvp") ? "M\u00e1ximo de FPS: CPS y teclas, sin nubes ni sombras."
                      : mode.equals("perf") ? "Para ordenadores modestos: lo m\u00e1s ligero. Con \u2699 instala Sodium y m\u00e1s para ir mucho mejor."
                      : "Para construir: gr\u00e1ficos bonitos y animaciones.",
              false);
        this.mode = mode;
        // Máximo: distancia de renderizado 4 (lo más ligero posible). Se aplica al volver a activar el modo.
        if (mode.equals("perf")) add(new Setting.Choice("level", "Nivel (al activar el modo)", 0, "Normal", "M\u00e1ximo"));
    }

    @Override public String actionTitle() { return mode.equals("perf") ? "Mods de optimizaci\u00f3n" : null; }
    @Override public String actionLabel() { return mode.equals("perf") ? "Instalar" : null; }
    @Override public void action(Runnable back) { if (mode.equals("perf")) Nav.openCanvas(new OptimizeCanvas(back)); }

    @Override
    public void toggle() {
        if (enabled) { setEnabled(false); return; }
        setEnabled(true);
        NovaMode.apply(NovaClient.modules, mode);
    }
}
