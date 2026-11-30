package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.NovaClient;
import com.novapx.client.NovaMode;

/** Interruptor de modo (PvP, Clásico o Rendimiento). Al encenderlo apaga los otros y ajusta módulos y gráficos. */
public class ModeModule extends Module {
    private final String mode;

    public ModeModule(String mode) {
        super("mode_" + mode,
              mode.equals("pvp") ? "\u2694 Modo PvP" : mode.equals("perf") ? "\u26a1 Modo Rendimiento" : "\u2302 Modo Cl\u00e1sico",
              mode.equals("pvp") ? "M\u00e1ximo de FPS: CPS y teclas, sin nubes ni sombras."
                      : mode.equals("perf") ? "Para ordenadores modestos: lo m\u00e1s ligero (distancia 6, gr\u00e1ficos r\u00e1pidos)."
                      : "Para construir: gr\u00e1ficos bonitos y animaciones.",
              false);
        this.mode = mode;
    }

    @Override
    public void toggle() {
        if (enabled) { setEnabled(false); return; }
        setEnabled(true);
        NovaMode.apply(NovaClient.modules, mode);
    }
}
