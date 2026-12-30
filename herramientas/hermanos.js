// Modelos y texturas de los dos hermanos, los vecinos y los enemigos, y sus bocetos. Necesita Node, playwright y three 0.160 (npm i three@0.160).
// Uso: node herramientas/hermanos.js src/main/resources <carpeta node_modules de three> [bocetos [vistas]]
// Con vistas (por ejemplo olvidado,lapidario,enemigos) solo dibuja esos bocetos y no toca el juego.
const {chromium} = require('playwright'), http = require('http'), fs = require('fs'), path = require('path');
const [res, modulos, bocetos, vistas] = process.argv.slice(2), A = path.resolve(res, 'assets/nueveabismos');
const servidor = http.createServer((q, a) => {
  const u = decodeURIComponent(q.url.split('?')[0]);
  const f = u.startsWith('/res/') ? path.join(A, u.slice(5)) : u.startsWith('/three/') ? path.join(modulos, u) : path.join(__dirname, 'hermanos.html');
  if (!fs.existsSync(f)) { a.writeHead(404); return a.end(); }
  a.writeHead(200, {'content-type': f.endsWith('js') ? 'text/javascript' : f.endsWith('html') ? 'text/html' : 'application/octet-stream'});
  a.end(fs.readFileSync(f));
}).listen(0, '127.0.0.1', async () => {
  const b = await chromium.launch({args: ['--use-gl=swiftshader', '--enable-unsafe-swiftshader']});
  const abrir = async v => {
    const p = await b.newPage({viewport: {width: 1500, height: 900}, deviceScaleFactor: bocetos ? 2 : 1});
    p.on('pageerror', e => console.error(v, e.message));
    await p.goto(`http://127.0.0.1:${servidor.address().port}/?v=${v}`);
    await p.waitForFunction(() => document.title == 'listo', null, {timeout: 60000});
    return p;
  };
  const p = vistas ? null : await abrir('david');
  const vecinos = ['ines', 'nino', 'nina', 'sancha', 'gil', 'beltran', 'viejo1', 'viejo2', 'mencia', 'hombre', 'mujer', 'perro', 'urraca', 'nadie', 'caballero', 'martin'];
  for (const n of vistas ? [] : ['david', 'daniel', 'olvidado', 'lapidario', 'rastrero', 'cantero', 'escribano', 'amante', 'celosa', 'lecho', 'boca', 'trinchante', 'cebado', 'acunado', 'tasador', 'arca', 'furioso', 'atizador', 'ancla', 'predicador', 'penitente', 'relicario', 'mesnadero', 'centauro', 'arbol', 'impostor', 'tramoyista', 'titiritero', 'gelido', 'judas', 'tempano', 'encadenado', 'ala', 'caido', 'comico', 'madre', 'maestresala', 'tenia', 'tuerto', 'yelmo', 'viejos', 'manojo', 'inquisidor', 'minotauro', 'verdugo', 'tome', 'sierpe', 'voz', 'garganta', 'coloso', 'barquero', 'papa', 'pretendiente', 'novia', 'reina', 'consorte', 'partera', 'alguacil', 'juez', 'piedra', ...vecinos]) {
    const enemigo = n != 'david' && n != 'daniel' && !vecinos.includes(n), carpeta = enemigo ? 'enemigos' : vecinos.includes(n) ? 'vecinos' : 'hermanos';
    const m = await p.evaluate(x => window.exportar(x), n);
    fs.writeFileSync(`${A}/textures/entity/${n}.png`, Buffer.from(m.png.split(',')[1], 'base64'));
    // número de huesos; por hueso: nombre, padre, origen y caras (normal y cuatro vértices con su textura); los enemigos llevan después las caras que brillan
    const trozos = [], corto = v => { const t = Buffer.alloc(2); t.writeInt16BE(v); trozos.push(t); };
    const reales = l => { const t = Buffer.alloc(l.length * 4); l.forEach((v, i) => t.writeFloatBE(v, i * 4)); trozos.push(t); };
    corto(m.huesos.length);
    for (const h of m.huesos) {
      corto(h.nombre.length); trozos.push(Buffer.from(h.nombre, 'latin1'));
      corto(h.padre); reales(h.p); corto(h.caras.length); h.caras.forEach(reales);
      if (enemigo) { corto(h.luces.length); h.luces.forEach(reales); }
    }
    fs.mkdirSync(`${A}/${carpeta}`, {recursive: true});
    fs.writeFileSync(`${A}/${carpeta}/${n}.bin`, Buffer.concat(trozos));
    console.log(n, m.huesos.length, 'huesos,', m.huesos.reduce((s, h) => s + h.caras.length + h.luces.length, 0), 'caras, textura hasta la fila', m.uso, '\n ', m.huesos.map(h => h.nombre).join(' '));
  }
  if (bocetos) for (const v of vistas ? vistas.split(',') : ['david', 'daniel', 'juntos', 'olvidado', 'lapidario', 'rastrero', 'cantero', 'escribano', 'amante', 'celosa', 'lecho', 'boca', 'trinchante', 'cebado', 'acunado', 'tasador', 'arca', 'furioso', 'atizador', 'ancla', 'predicador', 'penitente', 'relicario', 'mesnadero', 'centauro', 'arbol', 'impostor', 'tramoyista', 'titiritero', 'gelido', 'judas', 'tempano', 'encadenado', 'ala', 'caido', 'comico', 'madre', 'maestresala', 'tenia', 'tuerto', 'yelmo', 'viejos', 'manojo', 'inquisidor', 'minotauro', 'verdugo', 'tome', 'sierpe', 'voz', 'garganta', 'coloso', 'barquero', 'papa', 'pretendiente', 'novia', 'reina', 'consorte', 'partera', 'alguacil', 'juez', 'enemigos', 'vecinos', 'vecinos2', 'vecinos3']) await (await abrir(v)).screenshot({path: `${bocetos}/${v}.png`});
  await b.close(); servidor.close();
});
