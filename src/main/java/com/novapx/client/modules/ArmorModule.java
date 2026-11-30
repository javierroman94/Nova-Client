package com.novapx.client.modules;

import com.novapx.client.Gfx;
import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Armadura y objeto en mano con su durabilidad. */
public class ArmorModule extends Module {
    private static final EquipmentSlot[] SLOTS = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND };
    private final Setting.Choice durability;
    private final Setting.Toggle hand;
    private final Setting.Choice color;

    public ArmorModule() {
        super("armor", "Armadura", "Muestra tu armadura y objeto en mano con su durabilidad.", true);
        durability = add(new Setting.Choice("durability", "Durabilidad", 0, "Número", "Porcentaje", "Oculta"));
        hand = add(new Setting.Toggle("hand", "Objeto en mano", true));
        color = add(Setting.color("color", "Color del texto", 0));
    }

    @Override public boolean hasHud() { return true; }
    @Override public boolean graphicHud() { return true; }

    private List<ItemStack> stacks(MinecraftClient c) {
        List<ItemStack> out = new ArrayList<>();
        if (c.player == null) return out;
        for (EquipmentSlot slot : SLOTS) {
            if (slot == EquipmentSlot.MAINHAND && !hand.get()) continue;
            ItemStack s = c.player.getEquippedStack(slot);
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }

    private String label(ItemStack s) {
        if (!s.isDamageable() || durability.index() == 2) return null;
        int left = s.getMaxDamage() - s.getDamage();
        return durability.index() == 1 ? (left * 100 / Math.max(1, s.getMaxDamage())) + "%" : String.valueOf(left);
    }

    @Override
    public int[] hudSize(Gfx g, boolean preview) {
        List<ItemStack> list = stacks(MinecraftClient.getInstance());
        if (list.isEmpty()) return preview ? new int[]{44, 18 * (hand.get() ? 5 : 4)} : new int[]{0, 0};
        int w = 16;
        for (ItemStack s : list) { String l = label(s); if (l != null) w = Math.max(w, 20 + g.width(l)); }
        return new int[]{w, list.size() * 18};
    }

    @Override
    public void drawHud(Gfx g, int x, int y, boolean preview) {
        List<ItemStack> list = stacks(MinecraftClient.getInstance());
        if (list.isEmpty()) {
            if (!preview) return;
            // Sin partida o sin armadura: huecos de ejemplo para colocarlo en el editor.
            int n = hand.get() ? 5 : 4;
            for (int i = 0; i < n; i++) {
                g.fill(x, y + i * 18, x + 16, y + i * 18 + 16, 0x55FFFFFF);
                if (durability.index() != 2) g.text(durability.index() == 1 ? "100%" : "363", x + 20, y + i * 18 + 5, Setting.colorOf(color));
            }
            return;
        }
        int used = 0;
        for (ItemStack s : list) {
            g.item(s, x, y + used);
            g.overlay(s, x, y + used);
            String l = label(s);
            if (l != null) g.text(l, x + 20, y + used + 5, Setting.colorOf(color));
            used += 18;
        }
    }
}
