package com.novapx.client.modules;

import com.novapx.client.Env;
import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;

/** Corre siempre al avanzar, sin mantener la tecla de correr (si tienes hambre suficiente y no vas agachado). */
public class AutoSprintModule extends Module {
    private final Setting.Toggle onlyGround;

    public AutoSprintModule() {
        super("autosprint", "Correr siempre", "Corres al avanzar sin pulsar la tecla de correr.", false);
        onlyGround = add(new Setting.Toggle("ground", "Solo en el suelo", false));
    }

    @Override
    public void tick(MinecraftClient c) {
        if (!enabled || c.player == null || c.currentScreen != null) return;
        boolean forward = Env.moveKeys(c)[0].isPressed();
        if (!forward || c.player.isSneaking() || c.player.isSprinting()) return;
        if (c.player.getHungerManager().getFoodLevel() <= 6) return;
        if (onlyGround.get() && !Env.onGround(c)) return;
        c.player.setSprinting(true);
    }
}
