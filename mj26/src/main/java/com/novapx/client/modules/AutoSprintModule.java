package com.novapx.client.modules;

import com.novapx.client.NovaClient;
import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.Minecraft;

/** Corre siempre al avanzar, sin mantener la tecla de correr (si tienes hambre suficiente y no vas agachado). */
public class AutoSprintModule extends Module {
    private final Setting.Toggle onlyGround;

    public AutoSprintModule() {
        super("autosprint", "Correr siempre", "Corres al avanzar sin pulsar la tecla de correr.", false);
        onlyGround = add(new Setting.Toggle("ground", "Solo en el suelo", false));
    }

    @Override
    public void tick(Minecraft c) {
        if (!enabled || c.player == null || NovaClient.screenOpen(c)) return;
        boolean forward = c.options.keyUp.isDown();
        if (!forward || c.player.isShiftKeyDown() || c.player.isSprinting()) return;
        if (c.player.getFoodData().getFoodLevel() <= 6) return;
        if (onlyGround.get() && !c.player.onGround()) return;
        c.player.setSprinting(true);
    }
}
