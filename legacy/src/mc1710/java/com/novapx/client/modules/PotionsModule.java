package com.novapx.client.modules;

import com.novapx.client.Gfx;
import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.ArrayList;
import java.util.List;

/** Efectos de pociones activos con su nivel y el tiempo que les queda. */
public class PotionsModule extends Module {
    private static final String[] ROMAN = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private final Setting.Toggle level;
    private final Setting.Choice color, background;

    public PotionsModule() {
        super("potions", "Pociones", "Efectos activos con su nivel y el tiempo que queda.", false);
        level = add(new Setting.Toggle("level", "Mostrar nivel", true));
        color = add(Setting.color("color", "Color del texto", 0));
        background = add(Setting.background(0));
    }

    @Override public boolean hasHud() { return true; }
    @Override public boolean graphicHud() { return true; }

    private List<String> cached;
    private long cachedAt;
    private boolean cachedPreview;

    /** Las líneas se guardan 50 ms: los efectos cambian como mucho una vez por tick. */
    private List<String> lines(boolean preview) {
        long now = System.currentTimeMillis();
        if (cached == null || preview != cachedPreview || now - cachedAt >= 50 || now < cachedAt) {
            cached = build(preview);
            cachedAt = now;
            cachedPreview = preview;
        }
        return cached;
    }

    @Override public void refresh() { cachedAt = 0; super.refresh(); }

    private List<String> build(boolean preview) {
        List<String> out = new ArrayList<String>();
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.field_3805 != null) {
            for (Object o : c.field_3805.getStatusEffectInstances()) {
                StatusEffectInstance e = (StatusEffectInstance) o;
                int amp = e.getAmplifier() + 1;
                String name = I18n.translate(e.getTranslationKey());
                if (level.get() && amp > 1) name += " " + (amp < ROMAN.length ? ROMAN[amp] : String.valueOf(amp));
                int ticks = e.getDuration();
                String time = ticks < 0 || ticks > 20 * 60 * 60 * 9 ? "∞" : String.format("%d:%02d", ticks / 1200, (ticks / 20) % 60);
                out.add(name + "  " + time);
            }
        }
        if (out.isEmpty() && preview) {
            out.add("Velocidad" + (level.get() ? " II" : "") + "  1:30");
            out.add("Fuerza  0:45");
        }
        return out;
    }

    @Override
    public int[] hudSize(Gfx g, boolean preview) {
        List<String> ls = lines(preview);
        int w = 0;
        for (String s : ls) w = Math.max(w, g.width(s) + 6);
        return ls.isEmpty() ? new int[]{0, 0} : new int[]{w, ls.size() * 12};
    }

    @Override
    public void drawHud(Gfx g, int x, int y, boolean preview) {
        List<String> ls = lines(preview);
        int w = hudSize(g, preview)[0];
        for (String s : ls) {
            Setting.paintBackground(g, background, x, y, x + w, y + 12);
            g.text(s, x + 3, y + 2, Setting.colorOf(color));
            y += 12;
        }
    }
}
