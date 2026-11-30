package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Hora del ordenador. */
public class ClockModule extends Module {
    private static final DateTimeFormatter H24 = DateTimeFormatter.ofPattern("HH:mm"), H12 = DateTimeFormatter.ofPattern("h:mm a");
    private final Setting.Choice format;

    public ClockModule() {
        super("clock", "Reloj", "La hora de tu ordenador.", false);
        format = add(new Setting.Choice("format", "Formato", 0, "24 horas", "12 horas"));
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    @Override
    public String line(MinecraftClient c) { return LocalTime.now().format(format.index() == 1 ? H12 : H24); }
}
