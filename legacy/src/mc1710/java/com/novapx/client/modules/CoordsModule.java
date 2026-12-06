package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;

public class CoordsModule extends Module {
    private static final String[] DIRS = {"SOUTH", "WEST", "NORTH", "EAST"};
    private final Setting.Toggle facing;
    private final Setting.Choice label;

    public CoordsModule() {
        super("coords", "Coordenadas", "Posición y hacia dónde miras.", true);
        facing = add(new Setting.Toggle("facing", "Hacia dónde miras", true));
        label = add(new Setting.Choice("label", "Prefijo", 0, "XYZ", "Sin prefijo"));
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    private String format(int x, int y, int z, String dir) {
        return (label.index() == 0 ? "XYZ " : "") + x + " " + y + " " + z + (facing.get() ? "  " + dir : "");
    }

    @Override protected String sampleLine() { return format(0, 64, 0, "NORTH"); }

    @Override
    public String line(MinecraftClient client) {
        if (client.field_3805 == null) return null;
        int d = ((int) Math.floor(client.field_3805.yaw * 4.0F / 360.0F + 0.5D)) & 3;
        return format((int) Math.floor(client.field_3805.x), (int) Math.floor(client.field_3805.y), (int) Math.floor(client.field_3805.z), DIRS[d]);
    }
}
