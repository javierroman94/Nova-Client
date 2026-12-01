package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.NovaClient;
import com.novapx.client.Setting;
import net.minecraft.client.Minecraft;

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
    public void tick(Minecraft client) {
        boolean zooming = enabled && !NovaClient.screenOpen(client) && NovaClient.zoomKey.isDown();
        if (zooming && savedFov < 0) {
            savedFov = client.options.fov().get();
            client.options.fov().set(LEVEL_FOV[level.index()]);
        } else if (!zooming && savedFov >= 0) {
            client.options.fov().set(savedFov);
            savedFov = -1;
        }
    }
}
