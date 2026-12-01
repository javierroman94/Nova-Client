package com.novapx.client;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Un módulo del cliente: se puede activar o desactivar desde el menú Nova, tiene ajustes y puede dibujar en el HUD. */
public abstract class Module {
    public final String id;
    public final String name;
    public final String description;
    protected boolean enabled;

    private final List<Setting> settings = new ArrayList<>();

    /** Posición en el HUD como fracción del espacio libre (0 = izquierda/arriba, 1 = derecha/abajo); -1 = posición automática. */
    public float hudX = -1, hudY = -1;

    // Estilo de los módulos de texto (FPS, CPS, coordenadas...). Solo existe si el módulo llama a textStyle().
    private Setting.Choice textColor, textBackground;

    protected Module(String id, String name, String description, boolean enabledByDefault) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.enabled = enabledByDefault;
    }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean value) { this.enabled = value; }
    public void toggle() { setEnabled(!enabled); }

    public List<Setting> settings() { return Collections.unmodifiableList(settings); }
    protected <T extends Setting> T add(T s) { settings.add(s); return s; }

    /** Añade los ajustes de color de texto y fondo (para módulos que muestran una línea de texto). */
    protected void textStyle(int defColor, int defBackground) {
        textColor = add(Setting.color("color", "Color del texto", defColor));
        textBackground = add(Setting.background(defBackground));
    }

    /** Vuelve a los ajustes y la posición de fábrica. */
    /** Fila extra en los ajustes (por ejemplo, instalar mods): su título y el texto del botón; null si no hay. */
    public String actionTitle() { return null; }
    public String actionLabel() { return null; }
    /** Se llama al pulsar el botón; «back» abre otra vez los ajustes de este módulo. */
    public void action(Runnable back) {}

    /** Olvida el texto guardado (tras cambiar un ajuste, para que la vista previa cambie al momento). */
    public void refresh() { cachedAt = 0; }

    public void resetSettings() {
        for (Setting s : settings) s.reset();
        hudX = hudY = -1;
    }

    /** Se llama en cada tick del cliente (20 veces por segundo), con el módulo activo o no. */
    public void tick(MinecraftClient client) {}

    // ---------- HUD ----------

    /** true si el módulo dibuja algo en el HUD (y se puede mover en el editor). */
    public boolean hasHud() { return false; }

    /** true para elementos gráficos (teclas, armadura, pociones): en la posición automática van debajo de los de texto. */
    public boolean graphicHud() { return false; }

    /** Línea de texto de los módulos simples (null si ahora no hay nada que mostrar). */
    public String line(MinecraftClient client) { return null; }

    /** Texto de ejemplo para el editor y la vista previa cuando line() no tiene datos (por ejemplo, fuera de una partida). */
    protected String sampleLine() { return name; }

    // El texto cambia como mucho una vez por tick: se guarda 50 ms para no rehacerlo en cada fotograma (más FPS).
    private String cachedLine;
    private long cachedAt;

    private String shownLine(boolean preview) {
        long now = System.currentTimeMillis();
        if (now - cachedAt >= 50 || now < cachedAt) {
            cachedLine = line(MinecraftClient.getInstance());
            cachedAt = now;
        }
        return cachedLine == null && preview ? sampleLine() : cachedLine;
    }

    /** Tamaño {ancho, alto} del elemento; {0, 0} si ahora no dibuja nada. «preview» = editor o vista previa. */
    public int[] hudSize(Gfx g, boolean preview) {
        String s = shownLine(preview);
        return s == null ? new int[]{0, 0} : new int[]{g.width(s) + 6, 12};
    }

    /** Dibuja el elemento con su esquina superior izquierda en (x, y). */
    public void drawHud(Gfx g, int x, int y, boolean preview) {
        String s = shownLine(preview);
        if (s == null) return;
        int w = g.width(s) + 6;
        if (textBackground != null) Setting.paintBackground(g, textBackground, x, y, x + w, y + 12);
        else g.fill(x, y, x + w, y + 12, 0x88000000);
        g.text(s, x + 3, y + 2, textColor != null ? Setting.colorOf(textColor) : 0xFFFFFFFF);
    }
}
