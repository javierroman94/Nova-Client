package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class CoordsModule extends Module {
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
        if (client.player == null) return null;
        BlockPos p = client.player.getBlockPos();
        return format(p.getX(), p.getY(), p.getZ(), client.player.getHorizontalFacing().asString().toUpperCase(java.util.Locale.ROOT));
    }
}
