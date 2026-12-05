package com.novapx.client;

import java.util.Arrays;

/**
 * Tiempo que tarda cada fotograma, sin depender de Minecraft. {@link #mark()} se llama una vez por fotograma (desde el
 * dibujo del HUD) y guarda los últimos {@link #N}; de ahí salen el tiempo medio y el «1 % bajo»: los FPS del 1 % de
 * fotogramas más lentos, que es lo que se nota como tirones aunque la media sea alta.
 */
public final class FrameStats {
    private static final int N = 300;
    private static final long[] nanos = new long[N];
    private static int count, head;
    private static long last;

    private FrameStats() {}

    /** Se llama al dibujar cada fotograma. Una pausa muy larga (menú, cargar un mundo) no cuenta como un tirón. */
    public static void mark() {
        long now = System.nanoTime();
        if (last != 0) {
            long d = now - last;
            if (d > 0 && d < 500_000_000L) {
                nanos[head] = d;
                head = (head + 1) % N;
                if (count < N) count++;
            }
        }
        last = now;
    }

    public static int frames() { return count; }

    /** Tiempo medio de un fotograma en milisegundos (0 si aún no hay datos). */
    public static double averageMs() {
        if (count == 0) return 0;
        long sum = 0;
        for (int i = 0; i < count; i++) sum += nanos[i];
        return sum / (double) count / 1_000_000.0;
    }

    /** FPS del 1 % de fotogramas más lentos (0 si aún no hay datos suficientes). */
    public static int onePercentLowFps() {
        if (count < 30) return 0;
        long[] copy = Arrays.copyOf(nanos, count);
        Arrays.sort(copy);
        int from = Math.min(count - 1, (int) Math.floor(count * 0.99));
        long sum = 0;
        int n = 0;
        for (int i = from; i < count; i++) { sum += copy[i]; n++; }
        double ms = sum / (double) n / 1_000_000.0;
        return ms <= 0 ? 0 : (int) Math.round(1000.0 / ms);
    }

    public static void reset() { count = 0; head = 0; last = 0; }
}
