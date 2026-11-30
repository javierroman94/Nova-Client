package com.novapx.client.modules;

import com.novapx.client.Module;
import com.novapx.client.Setting;
import net.minecraft.client.Minecraft;

import java.util.ArrayDeque;
import java.util.Deque;

/** Clics por segundo (izquierdo | derecho), contados en el último segundo. */
public class CpsModule extends Module {
    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();
    private boolean wasLeft, wasRight;
    private final Setting.Choice show;

    public CpsModule() {
        super("cps", "CPS", "Clics por segundo.", true);
        show = add(new Setting.Choice("show", "Mostrar", 0, "Izquierdo | Derecho", "Solo izquierdo"));
        textStyle(0, 0);
    }

    @Override public boolean hasHud() { return true; }

    @Override protected String sampleLine() { return show.index() == 1 ? "0 CPS" : "0 | 0 CPS"; }

    private static void trim(Deque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
    }

    /** Mira los botones del ratón y cuenta cada clic nuevo. Se llama en cada tick y al dibujar, para no perder clics rápidos. */
    private void poll(Minecraft client) {
        long now = System.currentTimeMillis();
        boolean l = client.mouseHandler.isLeftPressed();
        boolean r = client.mouseHandler.isRightPressed();
        if (l && !wasLeft) left.addLast(now);
        if (r && !wasRight) right.addLast(now);
        wasLeft = l;
        wasRight = r;
        trim(left, now);
        trim(right, now);
    }

    @Override
    public void tick(Minecraft client) { poll(client); }

    @Override
    public String line(Minecraft client) {
        poll(client);
        return show.index() == 1 ? left.size() + " CPS" : left.size() + " | " + right.size() + " CPS";
    }
}
