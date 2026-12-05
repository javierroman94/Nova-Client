#!/usr/bin/env python3
"""Genera el logo de arranque de Nova Client (512x512).

Minecraft dibuja ese archivo en dos mitades: la de arriba es la parte izquierda del logo y la de abajo, la derecha.
Uso: python3 tools/make_splash.py <fuente.ttf> <salida.png>
"""
import sys
from PIL import Image, ImageDraw, ImageFont

font_path, out = sys.argv[1], sys.argv[2]
W, H = 1024, 256  # lienzo del logo completo; se corta por la mitad
canvas = Image.new('RGBA', (W, H), (0, 0, 0, 0))
d = ImageDraw.Draw(canvas)
font = ImageFont.truetype(font_path, 190)
text = 'NOVA'
box = d.textbbox((0, 0), text, font=font)
tw, th = box[2] - box[0], box[3] - box[1]
x, y = (W - tw) // 2 - box[0], (H - th) // 2 - box[1] - 14
d.text((x, y), text, font=font, fill=(255, 255, 255, 255))
d.rectangle((W // 2 - 150, H - 34, W // 2 + 150, H - 28), fill=(0, 220, 255, 255))
sheet = Image.new('RGBA', (512, 512), (0, 0, 0, 0))
sheet.paste(canvas.crop((0, 0, 512, 256)), (0, 0))
sheet.paste(canvas.crop((512, 0, 1024, 256)), (0, 256))
sheet.save(out)
