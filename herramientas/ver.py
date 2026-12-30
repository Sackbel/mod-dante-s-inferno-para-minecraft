#!/usr/bin/env python3
"""Abre dos juegos conectados, sigue un guion y junta las fotos de los dos en una sola imagen: build/tomas/hoja.png

  python3 herramientas/ver.py herramientas/tomas/ejemplo.txt

Una orden por línea. Con «1:» o «2:» delante, solo la hace ese jugador (1 es David, 2 es Daniel); sin nada, los dos.
  espera 40              ticks (20 por segundo)
  toma 40                hasta que otra toma de la escena, distinta de la última, lleve esos ticks en pantalla
  foto nombre            la hoja lleva debajo el nombre y los fotogramas por segundo
  mira giro altura       en grados
  pulsa key.forward 30   mantiene una tecla los ticks que se digan
  pausa                  abre el menú de la partida
  mando A+LB 10          aprieta botones de un mando de mentira; «mando - 30 0 -1 0 0» mueve los sticks (izq. x y, der. x y)
  boton Seguir           pulsa el botón de la pantalla abierta que diga eso
  /orden                 cualquier orden de las pruebas: /nivel, /zona, /ver, /sitio, /escena, /salta, /bajar... (prueba/EscenaPrueba.java)
Siempre crea una partida nueva, que empieza en el prólogo: «1: /nivel 0» lleva al primer nivel de prueba.
"""
import os, re, shutil, signal, subprocess, sys, time
from pathlib import Path
from PIL import Image, ImageDraw

LIMITE = 420
raiz = Path(__file__).resolve().parent.parent
if len(sys.argv) != 2 or not Path(sys.argv[1]).is_file(): sys.exit(__doc__)
guion, base = Path(sys.argv[1]).resolve(), raiz / 'build/tomas'
shutil.rmtree(base, ignore_errors=True)
for c in ('client', 'client2'):
    (base / c).mkdir(parents=True)
    (base / c / 'options.txt').write_text('pauseOnLostFocus:false\nonboardAccessibility:false\nlang:es_es\ntutorialStep:none\nskipMultiplayerWarning:true\n'
        'joinedFirstServer:true\noverrideWidth:960\noverrideHeight:540\nguiScale:2\nrenderDistance:10\nmaxFps:60\nenableVsync:false\nsoundCategory_master:0.0\n')
registro, t = base / 'registro.log', time.time()
orden = ['./gradlew', 'runClient', 'runClient2', '--console=plain', f'-Ptomas={guion}']
if not os.environ.get('DISPLAY'): orden = ['xvfb-run', '-a', '-s', '-screen 0 960x540x24'] + orden
with registro.open('w') as f:
    p = subprocess.Popen(orden, cwd=raiz, stdout=f, stderr=subprocess.STDOUT, start_new_session=True)
    try: codigo = p.wait(LIMITE)
    except (subprocess.TimeoutExpired, KeyboardInterrupt):
        codigo = None
        for c in ('client', 'client2'): subprocess.run(['pkill', '-f', f'^[^ ]*java .*nueveabismos.tomas={re.escape(str(guion))}'])
        os.killpg(p.pid, signal.SIGTERM)
texto = registro.read_text(errors='replace')
quejas = [l[:240] for l in texto.splitlines() if re.search(r'\.java:\d+: error|RODAJE|/FATAL|Unknown or incomplete|Incorrect argument', l)]
fotos = {}
if (base / 'fotos.txt').exists():
    for l in (base / 'fotos.txt').read_text().splitlines():
        quien, nombre, fps = l.split()
        fotos.setdefault(nombre, {})[int(quien)] = fps
if fotos:
    w, h, pie = 640, 360, 18
    hoja = Image.new('RGB', (w * 2, (h + pie) * len(fotos)), 'black')
    d = ImageDraw.Draw(hoja)
    for i, (nombre, quienes) in enumerate(fotos.items()):
        for q, fps in quienes.items():
            f = base / ('client' if q == 1 else 'client2') / 'screenshots' / f'{nombre}.png'
            if f.exists(): hoja.paste(Image.open(f).convert('RGB').resize((w, h), Image.LANCZOS), (w * (q - 1), i * (h + pie)))
            d.text((w * (q - 1) + 4, i * (h + pie) + h + 3), f'{nombre}  J{q}  {fps} fps', fill='white')
    hoja.save(base / 'hoja.png')
print(('BIEN' if codigo == 0 and fotos and not quejas else 'MAL' if codigo is not None else f'MAL: más de {LIMITE} s'), f'- {len(fotos)} tomas en {time.time() - t:.0f} s')
for q in quejas[:10]: print('  -', q)
if fotos: print('Hoja: build/tomas/hoja.png')
print('Registro completo: build/tomas/registro.log')
sys.exit(0 if codigo == 0 and fotos and not quejas else 1)
