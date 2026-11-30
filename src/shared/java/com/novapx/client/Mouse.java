package com.novapx.client;

/**
 * Ratón de las pantallas Canvas. Los clics llegan como eventos (press), así no se pierde ninguno aunque el juego vaya
 * a pocos FPS; si el botón sigue pulsado (para arrastrar) se pregunta a Minecraft en cada fotograma.
 */
public final class Mouse {
    private boolean wasLeft, wasRight, pendingLeft, pendingRight;
    /** Botón izquierdo pulsado ahora; recién pulsado; recién soltado; botón derecho recién pulsado. */
    public boolean down, clicked, released, rightClicked;

    /** Empieza con el estado actual: el clic que abrió la pantalla no cuenta como clic dentro de ella. */
    public Mouse() {
        wasLeft = pressed(0);
        wasRight = pressed(1);
    }

    private static boolean pressed(int button) { return Nav.mouseDown(button); }

    /** Lo llama la pantalla cuando Minecraft le avisa de un clic (0 = izquierdo, 1 = derecho). */
    public void press(int button) {
        if (button == 0) pendingLeft = true;
        if (button == 1) pendingRight = true;
    }

    public void update() {
        boolean l = pressed(0), r = pressed(1);
        clicked = pendingLeft;
        rightClicked = pendingRight;
        pendingLeft = pendingRight = false;
        released = !l && wasLeft;
        down = l;
        wasLeft = l;
        wasRight = r;
    }
}
