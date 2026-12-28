# Dibujos de los efectos en una sola textura: python3 herramientas/efectos.py src/main/resources
# La cuadrícula es de 8 x 8 casillas de 64 px; las posiciones están repetidas en client/Pincel.java.
# Los colores van multiplicados por su opacidad: así lo que brilla y lo que mancha se dibujan de una sola vez.
import sys
import numpy as np
from PIL import Image
rng = np.random.default_rng(12)
hoja = np.zeros((512, 512, 4))

def malla(w, h=None):
    h = h or w
    y, x = np.mgrid[0:h, 0:w]
    return (x + .5) / w * 2 - 1, (y + .5) / h * 2 - 1
def ruido(w, h, celdas, periodico=False):                      # valores suaves de 0 a 1
    n = rng.random((celdas + 1, celdas + 1))
    if periodico: n[:, -1] = n[:, 0]
    y, x = np.mgrid[0:h, 0:w]; x = x / w * celdas; y = y / h * celdas
    i, j = x.astype(int), y.astype(int); f, g = x - i, y - j
    f, g = f * f * (3 - 2 * f), g * g * (3 - 2 * g)
    return (n[j, i] * (1 - f) + n[j, i + 1] * f) * (1 - g) + (n[j + 1, i] * (1 - f) + n[j + 1, i + 1] * f) * g
def nubes(w, h, c, periodico=False): return ruido(w, h, c, periodico) * .6 + ruido(w, h, c * 2, periodico) * .4
def escalon(v, n): return np.round(np.clip(v, 0, 1) * n) / n   # pocos tonos, como las texturas del juego
def suave(a, b, v): t = np.clip((v - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)
def poner(x, y, tono, alfa, lado=1):                           # tono: gris o color; lado: cuántos píxeles ocupa cada punto
    tono = np.repeat(np.asarray(tono, float)[..., None], 3, 2) if np.ndim(tono) == 2 else np.asarray(tono, float)
    alfa = np.clip(alfa, 0, 1)
    im = np.dstack([np.clip(tono, 0, 1) * alfa[..., None], alfa]).repeat(lado, 0).repeat(lado, 1)
    hoja[y:y + im.shape[0], x:x + im.shape[1]] = im
def casilla(n, tono, alfa, lado=1): poner(n % 8 * 64, n // 8 * 64, tono, alfa, lado)

# --- Luces
X, Y = malla(64); R = np.hypot(X, Y)
casilla(0, np.ones_like(R), np.clip(1 - R, 0, 1) ** 2.2)
x, y = malla(16, 32)                                           # chispa: trazo vertical con la punta arriba
largo = suave(1, -.7, y) * suave(-1, -.85, y)
im = np.zeros((32, 32)); im[:, 8:24] = escalon(np.clip(1 - np.abs(x) / (.12 + .4 * largo), 0, 1) * largo * 1.4, 5); casilla(1, np.ones((32, 32)), im, 2)
x, y = malla(32); r = np.hypot(x, y)                           # destello de ocho puntas
puntas = np.clip(1 - np.abs(x * y) * 9 - r * 1.0, 0, 1) + .55 * np.clip(1 - np.abs(x * x - y * y) * 9 - r * 1.7, 0, 1)
casilla(2, np.ones_like(r), escalon(puntas + np.clip(.5 - r, 0, 1) * 1.6, 6), 2)
casilla(3, np.ones_like(r), escalon(np.clip(1 - np.abs(x * y) * 16 - r * 1.1, 0, 1) + np.clip(.32 - r, 0, 1) * 3, 4), 2)
casilla(31, np.ones_like(r), np.where(np.maximum(abs(x), abs(y)) < .26, 1, escalon(np.clip(.8 - r, 0, 1) * .5, 4)), 2)

# --- Ánima: una cara que se deshace en llama; cuatro fases
for k in range(4):
    f = k / 4 * 2 * np.pi
    onda = np.sin(y * 4 + f) * .16 * suave(.1, -1, y)          # la cola, hacia arriba, ondea
    cx = x - onda
    ancho = np.where(y > .1, np.sqrt(np.clip(.36 - (y - .25) ** 2, 0, 1)) * .95, .57 * suave(-1.02, .25, y))
    cuerpo = np.clip((ancho - np.abs(cx)) * 5, 0, 1)
    halo = np.clip(1 - np.hypot(cx * 1.15, (y - .15) * .9), 0, 1) ** 1.6 * .45
    tono = .62 + .38 * np.clip(1 - np.hypot(cx, y - .3) * 1.5, 0, 1)
    ojos = (np.hypot((np.abs(cx) - .23) * 1.0, (y - .16) * .75) < .135) | (np.hypot(cx * 1.35, (y - .55 - .03 * np.sin(f)) * .8) < .13)
    a = escalon(np.maximum(cuerpo * .92, halo), 6)
    casilla(4 + k, np.where(ojos, .05, tono), np.where(ojos, .10, a), 2)
# --- Llamas: cuatro fases
for k in range(4):
    f = k / 4 * 2 * np.pi
    lengua = np.sin(y * 5 + f) * .13 * suave(.4, -1, y) + np.sin(y * 9 - f * 2) * .05
    ancho = .62 * np.sqrt(np.clip((1 - y) / 1.1, 0, 1)) * suave(-1.0 + .1 * np.sin(f), .55, y)
    d = np.clip((ancho - np.abs(x - lengua)) / .5, 0, 1)
    tono = np.dstack([.85 + .15 * d, .72 + .28 * d, .66 + .34 * d ** 1.6])
    casilla(8 + k, tono, escalon(d * 1.7, 5), 2)
# --- Humo y polvo
for k in range(4):
    n = nubes(32, 32, 4); borde = np.clip((.95 - r - .5 * n) * 2.4, 0, 1)
    casilla(12 + k, .62 + .38 * escalon(n * .6 + (1 - y) * .25, 5), escalon(borde, 5), 2)

# --- Sangre
rojo = lambda v: np.dstack([v, v * .30, v * .28])
for k in range(3):
    x2, y2 = malla(32)
    ancho = (.30 + .07 * k) * np.sqrt(np.clip(1 - ((y2 + .42) / .42) ** 2, 0, 1)) * (y2 < -.42) + (.30 + .07 * k) * suave(.95 - .15 * k, -.42, y2) * (y2 >= -.42)
    d = ancho - np.abs(x2 + .05 * np.sin(y2 * 6 + k))
    luz = (np.hypot((x2 + .11) * 2.4, (y2 + .55) * 1.4) < .2) * .55
    casilla(16 + k, rojo(.72 + escalon(np.clip(d * 1.4, 0, .3), 6) + luz), (d > 0) * 1.0, 2)
def salpicadura(t, gotas, nucleo):
    X, Y = malla(t); A = np.arctan2(Y, X); D = np.hypot(X, Y)
    ondas = sum(np.sin(A * n + rng.random() * 6.28) * p for n, p in ((3, .10), (5, .09), (9, .08), (14, .05)))
    m = nucleo + ondas - D
    for _ in range(gotas):
        a, d, g = rng.random() * 6.28, nucleo + .1 + rng.random() * (.8 - nucleo), .03 + .08 * rng.random()
        u, w = np.cos(a) * d, np.sin(a) * d
        L = (X - u) * np.cos(a) + (Y - w) * np.sin(a); S = -(X - u) * np.sin(a) + (Y - w) * np.cos(a)
        m = np.maximum(m, g - np.hypot(L / 1.9, S))
        m = np.maximum(m, (.025 - np.abs(S)) * ((L < 0) & (L > nucleo - d)))
    v = .52 + .3 * escalon(suave(.0, .09, m), 3) - .16 * escalon(suave(.1, .3, m), 3) + .5 * ((nubes(t, t, 5) > .66) & (m > .07))
    return rojo(v), (m > 0) * .95
for k in range(4): casilla(20 + k, *salpicadura(32, 9 + 2 * k, .30 + .04 * k), 2)

# --- Piedra, ceniza, raíz y cruz
for k in range(3):
    a0 = rng.random() * 6.28; n = 5 + k
    lados = np.min([(.62 + .22 * rng.random()) - (x * np.cos(a0 + i * 6.283 / n) + y * np.sin(a0 + i * 6.283 / n)) for i in range(n)], 0)
    casilla(24 + k, escalon(.62 + .3 * np.clip(-x * .5 - y * .8, -.6, .7) + .15 * (nubes(32, 32, 6) - .5), 7), (lados > 0) * 1.0, 2)
n = nubes(32, 32, 5); casilla(27, .55 + .45 * escalon(n, 4), ((.62 - np.hypot(x * 1.5 + y * .4, y) - n * .5) > -.18) * 1.0 * (r < .8), 2)
d = .17 - np.abs(x - .28 * np.sin(y * 3.2)) * (1.0 + .5 * y); casilla(28, np.dstack([.62 + d, .47 + d, .33 + d * .6]) * (.8 + .3 * nubes(32, 32, 7))[..., None], ((d > 0) & (abs(y) < .95)) * 1.0, 2)
cruz = np.maximum(.17 - np.abs(x) - (np.abs(y) > .85), 0) + np.maximum(.17 - np.abs(y + .22), 0) * (np.abs(x) < .56)
casilla(19, np.ones_like(r), np.maximum((cruz > 0) * 1.0, escalon(np.clip(.9 - r, 0, 1) * .35, 4)), 2)
# --- Mano que sale de la fosa: antebrazo, palma y cuatro dedos abiertos
def tramo(ax, ay, bx, by, g, h):
    t = np.clip(((x - ax) * (bx - ax) + (y - ay) * (by - ay)) / ((bx - ax) ** 2 + (by - ay) ** 2), 0, 1)
    return g + (h - g) * t - np.hypot(x - ax - (bx - ax) * t, y - ay - (by - ay) * t)
m = np.max([tramo(-.05, 1.1, .02, .1, .20, .14), tramo(.02, .05, .02, -.12, .22, .24)] + [tramo(a, -.2, b, c, .085, .055) for a, b, c in ((-.15, -.36, -.62), (-.02, -.10, -.82), (.12, .16, -.80), (.22, .42, -.58))] + [tramo(-.16, .02, -.56, -.18, .09, .055)], 0)
v = .28 + .5 * suave(0, .17, m) + .2 * (nubes(32, 32, 7) - .5)
casilla(29, np.dstack([v * 1.05, v * .72, v * .70]), (m > 0) * suave(1.05, .45, y), 2)
# --- Filo: media luna con el corte hacia arriba
d1, d2 = np.hypot(x, y - .55), np.hypot(x, y - .98)
luna = np.clip((1.32 - d1) * 9, 0, 1) * np.clip((d2 - 1.28) * 4, 0, 1) * (np.abs(x) < .98)
casilla(30, .55 + .45 * suave(1.05, 1.3, d1), escalon(luna * (.35 + .75 * suave(.9, 1.3, d1)), 6), 2)

# --- Manchas grandes del suelo, de 128 px
x, y = malla(64); r = np.hypot(x, y); a = np.arctan2(y, x)
g = np.zeros((64, 64))                                         # grieta: brazos quebrados desde el centro
for i in range(9):
    px, py, ang, grosor = 0., 0., i / 9 * 6.283 + rng.random() * .4, .075
    for _ in range(26):
        ang += rng.normal() * .32; qx, qy = px + np.cos(ang) * .045, py + np.sin(ang) * .045
        g = np.maximum(g, np.hypot(x - qx, y - qy) < grosor); px, py, grosor = qx, qy, max(.012, grosor * .93)
g = np.maximum(g, (r < .16) & (nubes(64, 64, 12) > .3))
borde = np.clip(np.roll(g, 1, 0) - g, 0, 1)
poner(0, 256, np.where(g > 0, .05, .75), np.maximum(g * .9, borde * .45), 2)
def aro(c, g): return np.abs(r - c) < g
sello = aro(.95, .02) | aro(.74, .02) | aro(.30, .02)          # sello sacro: aros, cruz y muescas
sello |= ((np.abs(x) < .035) | (np.abs(y) < .035)) & (r < .74) & (r > .30)
sello |= (np.abs(np.abs(x) - np.abs(y)) < .035) & (r > .42) & (r < .62)
sello |= (np.cos(a * 24) > .5) & (r > .80) & (r < .89)
sello |= ((np.abs(x) < .03) & (y > -.2) & (y < .2)) | ((np.abs(y + .07) < .03) & (np.abs(x) < .12))
poner(128, 256, np.ones_like(r), np.maximum(sello * 1.0, .16 * np.clip(1 - r, 0, 1)), 2)
n = nubes(64, 64, 7); rasgo = .86 + .10 * (n - .5) + .04 * np.sin(a * 7) + .03 * np.sin(a * 13)       # fosa: agujero con labios de brasa
dentro = r < rasgo; hondo = suave(rasgo - .34, rasgo, r)
espiral = .5 + .5 * np.sin(a * 3 + r * 9)
c = np.dstack([.03 + .85 * hondo ** 3 + .10 * espiral * (1 - hondo), .01 + .20 * hondo ** 4, .015 + .10 * hondo ** 5])
poner(256, 256, escalon(c, 14), np.where(dentro, .96, escalon(np.clip(1 - (r - rasgo) * 7, 0, 1) * .4, 4)), 2)
n = nubes(64, 64, 9); f = np.clip((.95 - r - .45 * n) * 2.2, 0, 1)                                     # suelo quemado, con brasas
poner(384, 256, np.where(((nubes(64, 64, 14) > .66) & (f > .4))[..., None], np.array([1, .42, .10]), np.array([.06, .05, .05])), escalon(f, 5) * .85, 2)
poner(0, 384, *salpicadura(64, 16, .52), 2)
circ = aro(.95, .018) | aro(.84, .012) | ((np.cos(a * 16) > .72) & (r > .86) & (r < .93))              # círculo de la luz del Farol
gota = np.zeros_like(circ)
for i in range(8):
    t = i / 8 * 6.283; u, w = x * np.cos(t) + y * np.sin(t), -x * np.sin(t) + y * np.cos(t)
    gota |= (np.hypot((u - .68) * .7, w) < .045) | ((np.abs(w) < .045 * np.clip((.80 - u) / .12, 0, 1)) & (u > .68) & (u < .80))
poner(128, 384, np.ones_like(r), np.maximum((circ | gota) * 1.0, .10 * suave(.2, .95, r) * (r < .95)), 2)

# --- Bandas de 256 x 32, que se repiten a lo ancho salvo la primera
u, v = np.mgrid[0:128, 0:16]; u, v = (u.T + .5) / 128, (v.T + .5) / 16
hebras = nubes(128, 16, 6)[:, :]; hebras = np.repeat(ruido(16, 16, 9)[:, :1], 128, 1) * .6 + hebras * .4
poner(256, 384, .7 + .3 * suave(.35, 0, v), escalon((1 - u) ** 1.1 * (suave(1, .1, v) * (.35 + .9 * hebras) + suave(.2, 0, v) * .6), 8), 2)   # estela: de la cabeza a la cola
n = nubes(128, 16, 8, True)
poner(256, 416, .75 + .25 * suave(.4, 0, v), escalon(suave(0, .12, v) * (1 - v) ** 1.5 * (.55 + .8 * n), 8), 2)                                 # onda: el frente arriba
n = ruido(128, 2, 24, True)[:1].repeat(16, 0); poner(256, 448, np.ones((16, 128)), escalon((1 - v) ** 1.6 * (.35 + .85 * n), 10), 2)         # rayos de luz: la base arriba
w = (u * 16) % 1 * 2 - 1; z = v * 2 - 1
runas = (np.abs(np.abs(z) - .86) < .10) | ((np.abs(w) < .16) & (np.abs(z) < .55)) | ((np.abs(z + .15) < .14) & (np.abs(w) < .5))
poner(256, 480, np.ones((16, 128)), np.maximum(runas * 1.0, .22), 2)                                                                          # aro del Halo

Image.fromarray(np.round(np.clip(hoja, 0, 1) * 255).astype('uint8'), 'RGBA').save(sys.argv[1] + '/assets/nueveabismos/textures/entity/efectos.png', optimize=True)
if len(sys.argv) > 2:                                          # muestra sobre un suelo oscuro
    f = np.full((512, 512, 3), .22); f = f * (1 - hoja[..., 3:]) + hoja[..., :3]
    Image.fromarray((np.clip(f, 0, 1) * 255).astype('uint8')).resize((1024, 1024), 0).save(sys.argv[2])
