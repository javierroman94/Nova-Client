"""Genera el icono de Nova Client (128x128) que muestran Mod Menu y Modrinth: estrella Nova sobre fondo oscuro.

Uso: python3 tools/gen_icon.py   (necesita Pillow). Escribe el PNG en las dos carpetas de recursos del mod.
"""
from pathlib import Path
from PIL import Image, ImageDraw

STAR = ["000010000", "000010000", "000111000", "001111100", "111111111", "001111100", "000111000", "000010000", "000010000"]
BLACK, BLUE, CYAN, WHITE = (16, 19, 24), (22, 139, 255), (0, 217, 255), (255, 255, 255)
SIZE, PX = 128, 12


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


def main():
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle((0, 0, SIZE - 1, SIZE - 1), radius=22, fill=BLACK + (255,))
    # Brillo suave detrás de la estrella (en otra capa, para que se mezcle con el fondo).
    glow = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    c = SIZE // 2
    for r, a in ((50, 22), (36, 30), (22, 40)):
        layer = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
        ImageDraw.Draw(layer).ellipse((c - r, c - r, c + r, c + r), fill=BLUE + (a,))
        glow = Image.alpha_composite(glow, layer)
    img = Image.alpha_composite(img, glow)
    d = ImageDraw.Draw(img)
    off = (SIZE - 9 * PX) // 2
    for y, row in enumerate(STAR):
        for x, ch in enumerate(row):
            if ch != "1":
                continue
            core = abs(x - 4) + abs(y - 4) <= 1
            col = WHITE if core else mix(BLUE, CYAN, (x + y) / 16)
            d.rectangle((off + x * PX, off + y * PX, off + (x + 1) * PX - 1, off + (y + 1) * PX - 1), fill=col + (255,))
    # Línea de acento inferior (azul a cian), la firma de la interfaz Nova.
    for x in range(20, SIZE - 20):
        d.point((x, SIZE - 14), fill=mix(BLUE, CYAN, (x - 20) / (SIZE - 40)) + (255,))
        d.point((x, SIZE - 13), fill=mix(BLUE, CYAN, (x - 20) / (SIZE - 40)) + (255,))
    root = Path(__file__).resolve().parent.parent
    for res in ("src/brand/resources", "mj26/src/main/resources"):
        out = root / res / "assets/nova_client/icon.png"
        out.parent.mkdir(parents=True, exist_ok=True)
        img.save(out)
        print("Icono:", out.relative_to(root))


if __name__ == "__main__":
    main()
