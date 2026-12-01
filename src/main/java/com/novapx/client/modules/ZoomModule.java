package com.novapx.client.modules;

import com.novapx.client.Env;
import com.novapx.client.Module;
import com.novapx.client.NovaClient;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;

/** Zoom mientras mantienes pulsada la tecla C: baja el FOV y lo devuelve al soltar. */
public class ZoomModule extends Module {
    private static final int[] LEVEL_FOV = {50, 30, 15};
    private final Setting.Choice level;
    private int savedFov = -1;

    public ZoomModule() {
        super("zoom", "Zoom (tecla C)", "Mantén C para acercar la vista.", true);
        level = add(new Setting.Choice("level", "Nivel de zoom", 1, "Suave", "Normal", "Fuerte"));
    }

    @Override
    public void tick(MinecraftClient client) {
        boolean zooming = enabled && client.currentScreen == null && NovaClient.zoomKey.isPressed();
        if (zooming && savedFov < 0) {
            savedFov = Env.getFov(client);
            Env.setFov(client, LEVEL_FOV[level.index()]);
        } else if (!zooming && savedFov >= 0) {
            Env.setFov(client, savedFov);
            savedFov = -1;
        }
    }
}
