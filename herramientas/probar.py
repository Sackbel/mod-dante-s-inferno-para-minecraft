#!/usr/bin/env python3
"""Pasa las pruebas automáticas y cuenta solo lo que importa.

  python3 herramientas/probar.py                      todas
  python3 herramientas/probar.py PruebasPeleas        las de una clase (se pueden dar varias)
  python3 herramientas/probar.py cargafrena           las que lleven eso en el nombre

El registro completo queda en build/pruebas.log. Antes de publicar hay que pasarlas todas.
"""
import re, subprocess, sys, time
from pathlib import Path

raiz = Path(__file__).resolve().parent.parent
registro = raiz / 'build/pruebas.log'
registro.parent.mkdir(exist_ok=True)
orden = ['./gradlew', 'runGameTestServer', '--console=plain'] + (['-Psolo=' + ','.join(sys.argv[1:])] if sys.argv[1:] else [])
t = time.time()
with registro.open('w') as f:
    codigo = subprocess.run(orden, cwd=raiz, stdout=f, stderr=subprocess.STDOUT).returncode
texto = registro.read_text(errors='replace')
total = re.search(r'=+ (\d+) GAME TESTS COMPLETE', texto)
fallos = re.findall(r'LogTestReporter\]: (.*)', texto)
if total and total[1] == '0': sys.exit('MAL: ninguna prueba se llama así')
if codigo == 0 and total and 'required tests passed' in texto:
    print(f'BIEN: {total[1]} pruebas en {time.time() - t:.0f} s')
    sys.exit()
print(f'MAL: {len(fallos)} de {total[1]} pruebas' if total else 'MAL: las pruebas no han llegado a terminar')
for f in dict.fromkeys(fallos): print('  -', f[:400])
if not fallos:
    lineas = texto.splitlines()
    claves = [i for i, l in enumerate(lineas) if re.search(r'\.java:\d+: error|No test functions|Caused by: (?!java.net)|/FATAL', l)]
    for i in claves[:12]: print('  ', '\n   '.join(l[:240] for l in lineas[i:i + 3]))
    if not claves: print('\n'.join(l[:240] for l in lineas[-15:]))
print('Registro completo:', registro.relative_to(raiz))
sys.exit(1)
