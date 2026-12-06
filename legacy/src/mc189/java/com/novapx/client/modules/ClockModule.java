package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;

import java.text.SimpleDateFormat;
import java.util.Date;

/** Hora del ordenador. */
public class ClockModule extends Module {
    private final Setting.Choice format;

    public ClockModule() {
        super("clock", "Reloj", "La hora de tu ordenador.", false);
        format = add(new Setting.Choice("format", "Formato", 0, "24 horas", "12 horas"));
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    @Override
    public String line(MinecraftClient c) {
        return new SimpleDateFormat(format.index() == 1 ? "h:mm a" : "HH:mm").format(new Date());
    }
}
