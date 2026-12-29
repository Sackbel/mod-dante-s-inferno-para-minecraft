#!/usr/bin/env python3
"""ALTO: destripa. Dibuja las láminas de papel que se leen a pantalla completa en las escenas.

  python3 herramientas/hojas.py [carpeta de recursos]

Abajo van los subtítulos: lo que haya que leer se queda en los dos tercios de arriba.
"""
import random, sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

R = Path(sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources') / 'assets/nueveabismos'
W, H = 1024, 576
TINTA, SANGRE = (43, 30, 22), (112, 16, 12)
def letra(t): return ImageFont.truetype(str(R / 'font/cinzel.ttf'), t)

def ruido(semilla, *celdas):
    g = np.random.default_rng(semilla)
    n = np.zeros((H, W), np.float32)
    for i, c in enumerate(celdas):
        m = Image.fromarray((g.random((H // c + 2, W // c + 2)) * 255).astype('uint8')).resize((W, H), Image.BICUBIC)
        n += np.asarray(m, np.float32) / 255 / 2 ** i
    return n / n.max()

def papel(semilla, ancho):
    """Una hoja con los bordes comidos sobre lo oscuro."""
    n, fino = ruido(semilla, 90, 40, 14, 5), ruido(semilla + 1, 3, 2)
    y, x = np.mgrid[0:H, 0:W].astype(np.float32)
    borde = np.minimum(np.minimum(x - (W - ancho) / 2, (W + ancho) / 2 - x), np.minimum(y - 16, H + 40 - y)) + (ruido(semilla + 2, 30, 12, 5) - 0.5) * 22
    dentro = np.clip(borde / 2.5, 0, 1)[..., None]
    luz = (0.62 + n * 0.4 + fino * 0.07) * (0.55 + 0.45 * np.clip(borde / 70, 0, 1)) * (1.1 - np.hypot((x - W / 2) / W, (y - H * 0.38) / H) * 0.75)
    hoja = luz[..., None] * np.array([222, 196, 148], np.float32)
    fondo = np.array([13, 10, 9], np.float32) * (0.6 + n[..., None] * 0.7)
    return Image.fromarray(np.clip(hoja * dentro + fondo * (1 - dentro), 0, 255).astype('uint8'))

class Hoja:
    def __init__(o, semilla, ancho): o.im, o.r, o.s = papel(semilla, ancho), random.Random(semilla), semilla

    def capa(o, mascara, color, comida=0.35):
        """La tinta no agarra igual en todas partes, y deja ver el papel."""
        roto = Image.fromarray((np.clip(1 - comida * ruido(o.s + 9, 9, 3), 0, 1) * 255).astype('uint8'))
        m = ImageChops.multiply(mascara.filter(ImageFilter.GaussianBlur(0.7)), roto)
        o.im = Image.composite(ImageChops.multiply(o.im, Image.new('RGB', (W, H), tuple(min(255, c + 20) for c in color))), o.im, m)

    def texto(o, x, y, t, tam, color=TINTA, giro=0, comida=0.35, centro=True):
        """Letra a letra, con el pulso de una mano."""
        m, f = Image.new('L', (W, H)), letra(tam)
        d = ImageDraw.Draw(m)
        ancho = sum(f.getlength(c) for c in t)
        if centro: x -= ancho / 2
        for c in t:
            d.text((x, y + o.r.uniform(-1, 1) * tam * 0.035), c, 255, f, anchor='ls')
            x += f.getlength(c)
        o.capa(m.rotate(giro, Image.BICUBIC, center=(W / 2, y)), color, comida)
        return ancho

    def raya(o, puntos, grueso, color=TINTA, comida=0.2):
        m = Image.new('L', (W, H))
        d = ImageDraw.Draw(m)
        for (a, b), (x, y) in zip(puntos, puntos[1:]):
            for k in range(161):
                g = grueso * (0.75 + 0.25 * o.r.random())
                p, q = a + (x - a) * k / 160, b + (y - b) * k / 160
                d.ellipse([p - g, q - g, p + g, q + g], fill=255)
        o.capa(m, color, comida)

    def mancha(o, x, y, rx, ry, color=TINTA):
        yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
        d = np.hypot((xx - x) / rx, (yy - y) / ry) + (ruido(o.s + 4, 46, 20, 9) - 0.5) * 0.9
        o.capa(Image.fromarray((np.clip((1 - d) * 14, 0, 1) * 255).astype('uint8')), color, 0.08)
        g = Image.new('L', (W, H))
        t = ImageDraw.Draw(g)
        for _ in range(26):
            a, b, s = x + o.r.gauss(0, rx * 0.8), y + o.r.gauss(0, ry * 0.95), o.r.uniform(1, 6)
            t.ellipse([a - s, b - s, a + s, b + s], fill=255)
        o.capa(g, color, 0.08)

    def rubrica(o, y, t, tam, color):
        a = o.texto(W / 2, y, t, tam, color, 2.5, 0.15) / 2
        o.raya([(W / 2 - a - 8, y + 20), (W / 2 + a * 0.4, y + 11), (W / 2 + a + 26, y + 15), (W / 2 + a * 0.5, y + 24), (W / 2 - a * 0.2, y + 26)], 1.8, color)

    def guardar(o, n):
        f = R / f'textures/gui/{n}.png'
        o.im.quantize(200, Image.MEDIANCUT, dither=Image.FLOYDSTEINBERG).save(f, optimize=True)
        f.with_suffix('.png.mcmeta').write_text('{"texture": {"blur": true, "clamp": true}}')
        print(n, f.stat().st_size // 1024, 'KB')

def del_cajon(n, semilla, nombre, sigue):
    h = Hoja(semilla, 640)
    for y in range(120, 420, 62): h.raya([(236, y + 14), (788, y + 14)], 0.6, (120, 92, 60), 0.7)
    h.texto(W / 2, 128, nombre, 45)
    sigue(h)
    h.guardar(n)

def enero(h):
    h.texto(W / 2, 192, 'ENERO', 42)
    for x, y in ((292, 254), (736, 316), (300, 378)): h.texto(x, y, ''.join(h.r.choice('NMIUVERA') for _ in range(5)), 32)  # había más escrito
    for _ in range(3): h.mancha(W / 2, 306, 300, 88)

def julio(h):
    a = h.texto(W / 2, 212, '16 DE JULIO', 50) / 2
    for k in range(3): h.raya([(W / 2 - a - 14, 191 + k * 7), (W / 2 + a + 14, 189 + k * 7)], 1.7, SANGRE)

PUEBLO = ['ALDONZA', 'PERO', 'LOPE', 'MARINA', 'TERESA', 'FORTÚN', 'BLAS', 'JUANA', 'SANCHO', 'SANCHA', 'INÉS', 'GIL', 'BELTRÁN', 'ÁUREA', 'MENCÍA', 'NUÑO', 'MARTÍN', 'TODA', 'GARCI', 'JIMENA', 'DIEGO', 'OROSIA', 'MUNIO', 'LEONOR', 'BERMUDO', 'CONSTANZA', 'RAMIRO']

def contrato(n, semilla, recibe, firma, color):
    """En latín, que es como se firman estas cosas sin preguntar."""
    h = Hoja(semilla, 760)
    h.texto(W / 2, 108, recibe, 26)
    h.texto(W / 2, 138, 'DO ANIMAS HONDOVALLIS · CXII', 26)
    h.rubrica(204, firma, 56, color)
    for i, p in enumerate(PUEBLO): h.texto(220 + i % 4 * 194, 268 + i // 4 * 25, p, 21)
    h.guardar(n)

del_cajon('lamina1', 11, 'DANIEL DE LA FOSA', enero)
del_cajon('lamina2', 23, 'DAVID DE LA CAMPANA', julio)
contrato('lamina3', 37, 'ACCIPIO SORTEM MUTATAM', 'DANIEL', TINTA)
contrato('lamina4', 41, 'ACCIPIO QUOD TERRA TENET', 'DAVID', SANGRE)

def juntos(n, semilla):
    """Los dos contratos, uno junto al otro: solo así se lee entera la tercera firma."""
    h = Hoja(semilla, 960)
    for x, recibe, firma, color, nombres in ((282, 'ACCIPIO SORTEM MUTATAM', 'DANIEL', TINTA, PUEBLO[::2]), (742, 'ACCIPIO QUOD TERRA TENET', 'DAVID', SANGRE, PUEBLO[1::2])):
        h.texto(x, 92, recibe, 21)
        h.texto(x, 142, firma, 38, color, 0, 0.15)
        for i, p in enumerate(nombres[:12]): h.texto(x + (i % 3 - 1) * 126, 338 + i // 3 * 25, p, 17)
    for k in range(2): h.raya([(W / 2 + (-1) ** j * 3 + k, 24 + j * 22) for j in range(26)], 0.9, (60, 44, 34))
    a = h.texto(W / 2, 278, 'NADIE', 112, SANGRE, 0, 0.12) / 2
    h.raya([(W / 2 - a - 20, 304), (W / 2 + a * 0.3, 292), (W / 2 + a + 46, 298)], 2.2, SANGRE)
    h.guardar(n)

juntos('lamina5', 53)
