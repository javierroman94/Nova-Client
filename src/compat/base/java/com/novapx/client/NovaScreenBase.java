package com.novapx.client;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.Version;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Pantalla base de Nova (variante «base»): da acceso al fondo vanilla con desenfoque cuando esta versión lo tiene. */
public abstract class NovaScreenBase extends Screen {
    protected NovaScreenBase(Text title) { super(title); }

    /** El desenfoque del panorama llegó en 1.20.5; de 1.20.2 a 1.20.4 el fondo vanilla es de tierra y se usa el propio de Nova. */
    private static final boolean BLUR = FabricLoader.getInstance().getModContainer("minecraft").map(c -> {
        try { return c.getMetadata().getVersion().compareTo(Version.parse("1.20.5")) >= 0; } catch (Exception e) { return false; }
    }).orElse(false);

    protected boolean vanillaBlurBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!BLUR) return false;
        super.renderBackground(ctx, mouseX, mouseY, delta);
        return true;
    }

    /** Clic de ratón (0 = izquierdo, 1 = derecho). Devuelve true si la pantalla lo usa. */
    protected boolean onMouseClick(double x, double y, int button) { return false; }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return onMouseClick(x, y, button) || super.mouseClicked(x, y, button);
    }
}
