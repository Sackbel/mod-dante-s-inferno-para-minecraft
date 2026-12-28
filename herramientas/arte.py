import sys,json,random,gzip,struct
from PIL import Image
R=sys.argv[1]; A=R+'/assets/nueveabismos/'; random.seed(9)
def noise(im,x,y,w,h,c,v=9,alpha=255):
    for i in range(x,x+w):
        for j in range(y,y+h):
            d=random.randint(-v,v); im.putpixel((i,j),tuple(max(0,min(255,k+d)) for k in c)+(alpha,))
def box(im,u,v,w,h,d,c,va=9): noise(im,u+d,v,2*w,d,c,va); noise(im,u,v+d,2*(w+d),h,c,va)
SKIN=(136,146,148);CLOTH=(66,74,82);DARK=(24,28,34)
t=Image.new('RGBA',(64,64)); g=Image.new('RGBA',(64,64))
box(t,0,0,7,8,7,SKIN)
noise(t,8,9,5,5,(112,121,124),4)                       # rostro liso, hundido
for y in range(8,15): t.putpixel((10,y),(92,100,104,255))  # costura vertical
box(t,28,0,7,8,7,CLOTH)
for x in range(36,41):                                  # abertura de la capucha
    for y in range(8,15): t.putpixel((x,y),(0,0,0,0))
for x in range(28,56):
    for k in range(random.randint(0,2)): t.putpixel((x,14-k),(0,0,0,0))
box(t,0,16,8,12,4,CLOTH)
hole=[(7,23),(8,23),(6,24),(7,24),(8,24),(9,24),(6,25),(7,25),(8,25),(9,25),(7,26),(8,26),(8,27)]
for x in range(5,11):
    for y in range(22,29): t.putpixel((x,y),DARK+(255,))
for x,y in hole:
    c=(143,227,208,255) if x in(7,8) else (70,140,130,255); t.putpixel((x,y),c); g.putpixel((x,y),c)
for u in(24,36):
    box(t,u,16,3,16,3,SKIN)
    noise(t,u,19,12,6,CLOTH)
    noise(t,u,33,12,2,(52,58,62),5)
box(t,0,36,9,9,5,(56,63,71))
for x in range(28):
    for k in range(random.randint(0,4)): t.putpixel((x,49-k),(0,0,0,0))
for u in(28,40): box(t,u,36,3,9,2,(44,50,57))
t.save(A+'textures/entity/olvidado.png'); g.save(A+'textures/entity/olvidado_brillo.png')
# Lapidario
PIEDRA=(98,96,92);BARRO=(74,64,54);BRASA=(224,154,60)
t=Image.new('RGBA',(128,128)); g=Image.new('RGBA',(128,128))
box(t,0,0,16,18,9,BARRO); noise(t,9,9,16,4,(58,50,43)); noise(t,34,9,16,4,(58,50,43))
box(t,52,0,8,8,8,(112,104,94))
box(t,0,28,6,18,6,(92,82,70)); box(t,24,28,6,18,6,(92,82,70))
for u in(0,24):
    noise(t,u,46,24,6,(60,52,45))
box(t,0,54,6,11,6,(56,48,42)); box(t,24,54,6,11,6,(56,48,42))
box(t,52,54,8,5,8,PIEDRA,12)
box(t,52,20,14,24,3,PIEDRA,12); box(t,52,48,10,2,3,PIEDRA,12)
def brasa(x,y,k=1.0):
    c=tuple(int(v*k) for v in BRASA)+(255,); t.putpixel((x,y),c); g.putpixel((x,y),c)
for x,y in((16,14),(17,15),(17,16),(16,17),(15,18),(16,19),(17,20),(18,21),(18,16),(14,19),(19,22)): brasa(x,y)   # grieta del pecho
for x in(62,63,65,66): brasa(x,12)                       # ojos hundidos
for x in range(61,67): t.putpixel((x,11),(52,46,40,255))
for x in range(56,68):                                   # marco de la lápida
    for y in(24,45): t.putpixel((x,y),(62,60,58,255))
for y in range(24,46):
    for x in(56,67): t.putpixel((x,y),(62,60,58,255))
for y in(28,31,34):                                      # nombre borrado a golpes
    for x in range(58,66):
        if random.random()<.7: brasa(x,y,.75) if random.random()<.35 else t.putpixel((x,y),(50,48,46,255))
for k in range(9): t.putpixel((58+k//2+random.randint(0,1),36+k),(48,46,44,255))
for _ in range(60):                                      # musgo
    x,y=random.randint(52,85),random.randint(40,46); t.putpixel((x,y),(70,86,52,255)) if t.getpixel((x,y))[3] else None
t.save(A+'textures/entity/lapidario.png'); g.save(A+'textures/entity/lapidario_brillo.png')
# Segadora: cuatro materiales en franjas de 8 px
s=Image.new('RGBA',(32,32))
noise(s,0,0,8,32,(74,52,38),12); noise(s,8,0,8,32,(214,203,176),10); noise(s,16,0,8,32,(143,227,208),14); noise(s,24,0,8,32,(48,66,46),12)
for y in range(0,32,5): 
    for x in range(8): s.putpixel((x,min(31,y+x//3)),(48,33,25,255))
s.save(A+'textures/item/segadora.png')
els=[]
def el(a,b,m,rot=None):
    u=m*4+.25; f={k:{'uv':[u,1,u+3.5,15],'texture':'#t'} for k in('north','south','east','west','up','down')}
    e={'from':a,'to':b,'faces':f}
    if rot:e['rotation']={'angle':rot[0],'axis':'z','origin':rot[1]}
    els.append(e)
el([7.25,-10,7.25],[8.75,4,8.75],0,(-0.0,[8,4,8])); el([7.5,4,7.25],[9,16,8.75],0); el([7.1,16,7.2],[8.7,26,8.8],0)
for y in(-7,1,9,18): el([6.9,y,6.9],[9.2,y+1,9.1],3)          # raíces enrolladas
el([6.5,-12,6.5],[9.5,-9.5,9.5],1)                              # remate de hueso
el([6,24,6.6],[10,28,9.4],1)                                    # nudillo
el([10,25,7.4],[13,26.5,8.6],1,(22.5,[10,25,8]))                # espolón
# hoja: costillas escalonadas que se curvan hacia abajo
seg=[(1,6.5,24.2,28.2,0),(-4,1.3,23.2,27.2,0),(-8.5,-3.7,21,25.2,0),(-12,-8.2,17.8,22,0),(-14.5,-11.6,13.8,18.4,0)]
for x0,x1,y0,y1,_ in seg:
    el([x0,y0+1,7.4],[x1,y1,8.6],1); el([x0+.2,y0,7.75],[x1-.2,y0+1,8.25],2)
D={'thirdperson_righthand':{'rotation':[0,-90,0],'translation':[0,6,1],'scale':[1,1,1]},
 'firstperson_righthand':{'rotation':[0,-50,12],'translation':[1,1,-3],'scale':[.5,.5,.5]},
 'gui':{'rotation':[0,0,-35],'translation':[1.5,-1.5,0],'scale':[.46,.46,.46]},
 'ground':{'translation':[0,3,0],'scale':[.5,.5,.5]},'fixed':{'rotation':[0,180,-35],'scale':[.5,.5,.5]}}
D['thirdperson_lefthand']=D['thirdperson_righthand'];D['firstperson_lefthand']=D['firstperson_righthand']
json.dump({'texture_size':[32,32],'textures':{'t':'nueveabismos:item/segadora','particle':'nueveabismos:item/segadora'},'elements':els,'display':D},open(A+'models/item/segadora.json','w'),indent=1)
json.dump({'parent':'minecraft:item/template_spawn_egg'},open(A+'models/item/huevo_olvidado.json','w'))
json.dump({'parent':'minecraft:item/template_spawn_egg'},open(A+'models/item/huevo_lapidario.json','w'))
es={'itemGroup.nueveabismos':'Nueve Abismos','item.nueveabismos.segadora':'Segadora','item.nueveabismos.huevo_olvidado':'Generar Olvidado','entity.nueveabismos.olvidado':'Olvidado','item.nueveabismos.huevo_lapidario':'Generar Lapidario','entity.nueveabismos.lapidario':'Lapidario','entity.nueveabismos.segadora_lanzada':'Segadora','hud.nueveabismos.furia':'[%s] Furia de Ánimas','key.nueveabismos.especial':'Especial del arma','key.nueveabismos.furia':'Furia de Ánimas','hud.nueveabismos.almas':'Almas: %s','hud.nueveabismos.rematar':'[%s] Rematar','key.categories.nueveabismos':'Nueve Abismos','key.nueveabismos.fijar':'Fijar enemigo','key.nueveabismos.esquiva':'Esquivar (en pelea)','key.nueveabismos.rematar':'Rematar / levantar al hermano','key.nueveabismos.correr':'Correr (con arma)','key.nueveabismos.agachar':'Agacharse (con arma)','key.nueveabismos.camara':'Cambiar cámara'}
en=dict(es,**{'item.nueveabismos.segadora':'Reaper of Roots','item.nueveabismos.huevo_olvidado':'Forgotten Spawn Egg','entity.nueveabismos.olvidado':'Forgotten','item.nueveabismos.huevo_lapidario':'Gravebearer Spawn Egg','entity.nueveabismos.lapidario':'Gravebearer','entity.nueveabismos.segadora_lanzada':'Reaper of Roots','hud.nueveabismos.furia':'[%s] Soul Fury','key.nueveabismos.especial':'Weapon special','key.nueveabismos.furia':'Soul Fury','hud.nueveabismos.almas':'Souls: %s','hud.nueveabismos.rematar':'[%s] Finish','key.nueveabismos.fijar':'Lock on','key.nueveabismos.esquiva':'Dodge (in combat)','key.nueveabismos.rematar':'Finisher / lift your brother','key.nueveabismos.correr':'Sprint (armed)','key.nueveabismos.agachar':'Sneak (armed)','key.nueveabismos.camara':'Toggle camera'})
es.update({'item.nueveabismos.badajo':'Badajo',
'hermano.nueveabismos.sepulturero':'Sepulturero','hermano.nueveabismos.campanero':'Campanero',
'hermano.nueveabismos.sepulturero.texto':'Segadora: guadaña rápida de gran alcance. Corta a varios enemigos, los clava a distancia y se balancea en las raíces. Después, el Farol de Ánimas.',
'hermano.nueveabismos.campanero.texto':'Badajo: martillo lento y demoledor. Rompe guardias, batea enemigos y mueve puentes y puertas con las campanas. Después, el Arco de Ceniza.',
'menu.nueveabismos.elige':'¿Quién desciende?','menu.nueveabismos.ocupado':'Ya lo ha elegido tu hermano.',
'menu.nueveabismos.continuar':'Continuar','menu.nueveabismos.nueva':'Nueva partida','menu.nueveabismos.unirse':'Unirse al compañero',
'menu.nueveabismos.opciones':'Opciones','menu.nueveabismos.salir':'Salir','menu.nueveabismos.partida':'Partida %s  ·  %s',
'menu.nueveabismos.direccion':'Dirección, si no aparece','menu.nueveabismos.conectar':'Conectar',
'menu.nueveabismos.buscando':'Buscando en la red local...','menu.nueveabismos.encontradas':'Partidas encontradas:',
'menu.nueveabismos.pausa':'Pausa','menu.nueveabismos.seguir':'Seguir','menu.nueveabismos.guardar':'Guardar y salir','menu.nueveabismos.desconectar':'Salir de la partida',
'juego.nueveabismos.completa':'Esta partida ya tiene a sus dos hermanos.','juego.nueveabismos.volver':'Vuelven al último punto de control',
'hud.nueveabismos.caido':'Has caído  ·  %s s','hud.nueveabismos.hermano_caido':'¡Tu hermano ha caído!  %s s  ·  a %s m',
'hud.nueveabismos.levantar':'Mantén [%s] para levantarlo','hud.nueveabismos.enganchar':'[%s] Engancharse a la raíz','hud.nueveabismos.soltar':'[%s] Soltarse con impulso',
'nivel.nueveabismos.umbral':'El umbral','nivel.nueveabismos.umbral.sub':'Dejen aquí toda duda',
'nivel.nueveabismos.abismo':'El abismo','nivel.nueveabismos.abismo.sub':'Dos caminos, un solo paso',
'nivel.nueveabismos.puerta':'La puerta de los dos','nivel.nueveabismos.puerta.sub':'No se abre para uno',
'nivel.nueveabismos.final':'El Lapidario','nivel.nueveabismos.final.sub':'Carga con un nombre que no es suyo',
'nivel.nueveabismos.superado':'Descenso superado','nivel.nueveabismos.superado.sub':'Vayan juntos a la luz para seguir bajando',
'pista.nueveabismos.espera':'Espera a tu hermano','pista.nueveabismos.solo':'Nadie desciende solo: falta tu hermano',
'pista.nueveabismos.raiz':'Mira a la raíz y pulsa [%s] para cruzar balanceándote','pista.nueveabismos.losa':'Pisa la losa: abre la reja de tu hermano',
'pista.nueveabismos.reja':'Tu hermano debe cruzar y abrirte la reja','pista.nueveabismos.campana':'Golpea la campana para tender el puente',
'pista.nueveabismos.cruza':'¡Cruza antes de que se desvanezca!','pista.nueveabismos.losa_puerta':'Quédate en la losa mientras suena la campana',
'pista.nueveabismos.campana_puerta':'Golpea la campana cuando tu hermano pise la losa','pista.nueveabismos.salida':'Vayan juntos a la luz'})
en=dict(es,**en)
en.update({'item.nueveabismos.badajo':'Bell Clapper','hermano.nueveabismos.sepulturero':'Gravedigger','hermano.nueveabismos.campanero':'Bell Ringer',
'hermano.nueveabismos.sepulturero.texto':'Reaper: a fast, long scythe. Cuts through groups, pins enemies from afar and swings from roots. Later, the Lantern of Souls.',
'hermano.nueveabismos.campanero.texto':'Clapper: a slow, crushing hammer. Breaks guards, bats enemies away and moves bridges and doors with bells. Later, the Ash Bow.',
'menu.nueveabismos.elige':'Who descends?','menu.nueveabismos.ocupado':'Your brother already chose this one.',
'menu.nueveabismos.continuar':'Continue','menu.nueveabismos.nueva':'New game','menu.nueveabismos.unirse':'Join your partner','menu.nueveabismos.opciones':'Options','menu.nueveabismos.salir':'Quit','menu.nueveabismos.partida':'Game %s  ·  %s',
'menu.nueveabismos.direccion':'Address, if not listed','menu.nueveabismos.conectar':'Connect','menu.nueveabismos.buscando':'Searching the local network...','menu.nueveabismos.encontradas':'Games found:',
'menu.nueveabismos.pausa':'Paused','menu.nueveabismos.seguir':'Resume','menu.nueveabismos.guardar':'Save and quit','menu.nueveabismos.desconectar':'Leave game',
'juego.nueveabismos.completa':'This game already has both brothers.','juego.nueveabismos.volver':'Back to the last checkpoint',
'hud.nueveabismos.caido':'You are down  ·  %s s','hud.nueveabismos.hermano_caido':'Your brother is down!  %s s  ·  %s m away','hud.nueveabismos.levantar':'Hold [%s] to lift him','hud.nueveabismos.enganchar':'[%s] Grapple the root','hud.nueveabismos.soltar':'[%s] Leap off',
'nivel.nueveabismos.umbral':'The Threshold','nivel.nueveabismos.umbral.sub':'Leave all doubt here','nivel.nueveabismos.abismo':'The Abyss','nivel.nueveabismos.abismo.sub':'Two paths, one step',
'nivel.nueveabismos.puerta':'The Door of Two','nivel.nueveabismos.puerta.sub':'It opens for no one alone','nivel.nueveabismos.final':'The Gravebearer','nivel.nueveabismos.final.sub':'He carries a name that is not his',
'nivel.nueveabismos.superado':'Descent complete','nivel.nueveabismos.superado.sub':'Walk into the light together to go deeper',
'pista.nueveabismos.espera':'Wait for your brother','pista.nueveabismos.solo':'No one descends alone: your brother is missing','pista.nueveabismos.raiz':'Look at the root and press [%s] to swing across','pista.nueveabismos.losa':'Step on the slab: it opens your brother\'s gate',
'pista.nueveabismos.reja':'Your brother must cross and open your gate','pista.nueveabismos.campana':'Strike the bell to raise the bridge','pista.nueveabismos.cruza':'Cross before it fades!','pista.nueveabismos.losa_puerta':'Stay on the slab while the bell rings',
'pista.nueveabismos.campana_puerta':'Strike the bell while your brother is on the slab','pista.nueveabismos.salida':'Walk into the light together'})
es.update({'item.nueveabismos.farol':'Farol de Ánimas','item.nueveabismos.arco':'Arco de Ceniza','entity.nueveabismos.farol_puesto':'Farol de Ánimas','entity.nueveabismos.proyectil':'Ánima',
'hud.nueveabismos.batear':'¡Batéalo!','hud.nueveabismos.marca':'Marcado: hazlo estallar','hud.nueveabismos.doble':'[%s] Remate doble',
'juego.nueveabismos.arma':'Has conseguido: %s',
'nivel.nueveabismos.armas':'La sala de las armas','nivel.nueveabismos.armas.sub':'Lo que ardió aún sirve',
'nivel.nueveabismos.sendero':'El sendero oculto','nivel.nueveabismos.sendero.sub':'Solo existe donde hay luz',
'nivel.nueveabismos.braseros':'Los tres braseros','nivel.nueveabismos.braseros.sub':'Uno los busca, el otro los enciende',
'nivel.nueveabismos.final2':'Dos lápidas','nivel.nueveabismos.final2.sub':'Remátenlos entre los dos',
'nivel.nueveabismos.superado2':'Descenso superado','nivel.nueveabismos.superado2.sub':'Vayan juntos a la luz para volver al principio',
'pista.nueveabismos.altar_farol':'Recoge el Farol de Ánimas del altar izquierdo','pista.nueveabismos.altar_arco':'Recoge el Arco de Ceniza del altar derecho',
'pista.nueveabismos.cambiar':'Pulsa [%s] para usar: %s','pista.nueveabismos.alumbra':'Tu Farol revela el camino: que tu hermano no se quede sin luz',
'pista.nueveabismos.zarzas':'Sigue la luz y quema las zarzas con una flecha','pista.nueveabismos.sigue_luz':'No te alejes de la luz del Farol',
'pista.nueveabismos.enciende':'Dispara a los tres braseros antes de que se apaguen','pista.nueveabismos.busca':'Acércate a los pilares altos: tu Farol muestra los braseros'})
en=dict(es,**en)
en.update({'item.nueveabismos.farol':'Lantern of Souls','item.nueveabismos.arco':'Ash Bow','entity.nueveabismos.farol_puesto':'Lantern of Souls','entity.nueveabismos.proyectil':'Soul',
'hud.nueveabismos.batear':'Bat him!','hud.nueveabismos.marca':'Marked: blow it up','hud.nueveabismos.doble':'[%s] Double finisher','juego.nueveabismos.arma':'You found: %s',
'nivel.nueveabismos.armas':'The Hall of Arms','nivel.nueveabismos.armas.sub':'What burned still serves','nivel.nueveabismos.sendero':'The Hidden Path','nivel.nueveabismos.sendero.sub':'It only exists where there is light',
'nivel.nueveabismos.braseros':'The Three Braziers','nivel.nueveabismos.braseros.sub':'One finds them, the other lights them','nivel.nueveabismos.final2':'Two Gravestones','nivel.nueveabismos.final2.sub':'Finish them together',
'nivel.nueveabismos.superado2':'Descent complete','nivel.nueveabismos.superado2.sub':'Walk into the light together to start over',
'pista.nueveabismos.altar_farol':'Take the Lantern of Souls from the left altar','pista.nueveabismos.altar_arco':'Take the Ash Bow from the right altar','pista.nueveabismos.cambiar':'Press [%s] to use: %s',
'pista.nueveabismos.alumbra':'Your Lantern reveals the path: keep your brother in its light','pista.nueveabismos.zarzas':'Follow the light and burn the brambles with an arrow','pista.nueveabismos.sigue_luz':'Stay close to the Lantern',
'pista.nueveabismos.enciende':'Shoot all three braziers before they go out','pista.nueveabismos.busca':'Get close to the tall pillars: your Lantern shows the braziers'})
langs={'en_us':en}; langs.update({k:es for k in('es_es','es_mx','es_ar','es_cl','es_ec','es_uy','es_ve')})
for k,v in langs.items(): json.dump(v,open(A+f'lang/{k}.json','w'),ensure_ascii=False,indent=2)
# plantilla 5x5x5 con suelo de piedra para las pruebas
def n(s): b=s.encode(); return struct.pack('>H',len(b))+b
I=lambda k,v:b'\x03'+n(k)+struct.pack('>i',v)
def L(k,t,xs): return b'\x09'+n(k)+bytes([t])+struct.pack('>i',len(xs))+b''.join(xs)
i=lambda v:struct.pack('>i',v)
bl=[L('pos',3,[i(x),i(0),i(z)])+I('state',0)+b'\0' for x in range(5) for z in range(5)]
nbt=b'\x0a\0\0'+I('DataVersion',3955)+L('size',3,[i(5)]*3)+L('palette',10,[b'\x08'+n('Name')+n('minecraft:stone')+b'\0'])+L('blocks',10,bl)+L('entities',10,[])+b'\0'
gzip.open(R+'/data/nueveabismos/structure/vacio.nbt','wb').write(nbt)

# --- 0.5.0: Badajo y piezas de los niveles ------------------------------------------------
import os
for d in('textures/block','models/block','blockstates'): os.makedirs(A+d,exist_ok=True)
def dump(o,ruta): json.dump(o,open(ruta,'w'),indent=1)
# Badajo: hierro viejo, bronce, cuero y la fisura encendida
s=Image.new('RGBA',(32,32))
noise(s,0,0,8,32,(62,60,64),12); noise(s,8,0,8,32,(150,106,52),14); noise(s,16,0,8,32,(78,48,34),10); noise(s,24,0,8,32,(238,168,72),16)
for y in range(0,32,3):
    for x in range(16,24): s.putpixel((x,min(31,y+(x-16)//4)),(48,28,20,255))
for y in(2,3,16,17,29,30):
    for x in range(8,16): s.putpixel((x,y),(196,146,78,255) if y%2 else (104,70,34,255))
for _ in range(46):
    x,y=random.randint(0,7),random.randint(0,31); s.putpixel((x,y),(104,62,42,255))      # óxido
s.save(A+'textures/item/badajo.png')
els=[]
el([7.2,-10,7.2],[8.8,18,8.8],0)                                   # vástago
el([6.8,-7,6.8],[9.2,3,9.2],2); el([6.6,8,6.6],[9.4,9.5,9.4],1)    # cuero y abrazadera
el([6.4,-12.5,6.4],[9.6,-10,9.6],1); el([7.4,-14.5,6],[8.6,-12.5,10],0)  # argolla rota
el([6,17,6],[10,19,10],1)
for y0,y1,r in((19,21,3.4),(21,24,4.8),(24,28,5.8),(28,30,4.8),(30,31.5,3)): el([8-r,y0,8-r],[8+r,y1,8+r],0)
el([1.9,25.2,1.9],[14.1,26.8,14.1],1)                              # faja de bronce
el([7.4,20,2.6],[8.6,29,3.4],3); el([7.4,20,12.6],[8.6,29,13.4],3); el([1.6,25.7,7.2],[14.4,26.3,8.8],3)  # fisura
DB=dict(D,gui={'rotation':[25,20,-42],'translation':[-1.4,-1.8,0],'scale':[.42,.42,.42]})
dump({'texture_size':[32,32],'textures':{'t':'nueveabismos:item/badajo','particle':'nueveabismos:item/badajo'},'elements':els,'display':DB},A+'models/item/badajo.json')
def textura(nombre,f):
    im=Image.new('RGBA',(16,16)); f(im); im.save(A+f'textures/block/{nombre}.png')
def cubo(a,b,tex,uv=None,lados=('north','south','east','west','up','down')):
    return {'from':a,'to':b,'faces':{k:dict({'texture':'#'+tex},**({'uv':uv} if uv else {'uv':[0,0,16,16]})) for k in lados}}
def bloque(nombre,modelo,estados=None):
    dump(modelo,A+f'models/block/{nombre}.json')
    if estados is not False: dump({'variants':estados or {'':{'model':f'nueveabismos:block/{nombre}'}}},A+f'blockstates/{nombre}.json')
# campana de bronce agrietada, mayor que un bloque
def bronce(im):
    noise(im,0,0,16,16,(158,112,56),12)
    for y,c in((2,(204,154,84)),(3,(112,76,38)),(12,(204,154,84)),(13,(112,76,38))):
        for x in range(16): im.putpixel((x,y),c+(255,))
    for x,y in((9,4),(9,5),(10,6),(9,7),(8,8),(9,9),(9,10),(10,11)): im.putpixel((x,y),(255,196,96,255))
    for _ in range(14): im.putpixel((random.randint(0,15),random.randint(0,15)),(96,132,104,255))   # verdín
textura('campana',bronce)
capas=((-6,-3,14),(-3,3,11),(3,9,9),(9,13,6.5),(13,16,3))
bloque('campana',{'ambientocclusion':False,'textures':{'t':'nueveabismos:block/campana','particle':'nueveabismos:block/campana'},
 'elements':[cubo([8-r,y0,8-r],[8+r,y1,8+r],'t') for y0,y1,r in capas]})
# raíz colgante con brotes de luz
def raiz(im):
    for x0 in(4,7,8,11):
        x=x0
        for y in range(16):
            if random.random()<.3: x=max(1,min(14,x+random.choice((-1,1))))
            im.putpixel((x,y),(92,66,46,255)); im.putpixel((x+1,y),(62,44,32,255))
    for x,y in((5,5),(10,8),(7,12),(12,13),(3,10)):
        im.putpixel((x,y),(143,227,208,255)); im.putpixel((x,y+1),(84,160,146,255))
textura('raiz_colgante',raiz)
bloque('raiz_colgante',{'parent':'minecraft:block/cross','textures':{'cross':'nueveabismos:block/raiz_colgante'}})
# losa funeraria, apagada y pisada
def losa(c):
    def f(im):
        noise(im,0,0,16,16,(74,72,76),7)
        for k in range(16):
            for x,y in((k,0),(0,k)): im.putpixel((x,y),(104,102,104,255))
            for x,y in((k,15),(15,k)): im.putpixel((x,y),(42,40,44,255))
        for x in range(4,12):
            for y in(4,11): im.putpixel((x,y),c)
        for y in range(4,12):
            for x in(4,11): im.putpixel((x,y),c)
        for x,y in((7,7),(8,7),(7,8),(8,8)): im.putpixel((x,y),c)
    return f
textura('losa',losa((92,140,130,255))); textura('losa_pulsada',losa((170,255,236,255)))
for n in('losa','losa_pulsada'): bloque(n,{'parent':'minecraft:block/cube_all','textures':{'all':f'nueveabismos:block/{n}'}},False)
dump({'variants':{'pulsada=false':{'model':'nueveabismos:block/losa'},'pulsada=true':{'model':'nueveabismos:block/losa_pulsada'}}},A+'blockstates/losa.json')
# reja de hierro
def reja(im):
    for x in(2,3,7,8,12,13):
        for y in range(16): im.putpixel((x,y),(58,56,62,255) if x in(2,7,12) else (34,32,38,255))
    for x in range(16):
        im.putpixel((x,7),(82,78,84,255)); im.putpixel((x,8),(40,38,44,255))
    for x in(2,7,12): im.putpixel((x,7),(170,122,62,255)); im.putpixel((x+1,7),(170,122,62,255))
textura('reja',reja)
bloque('reja',{'ambientocclusion':False,'textures':{'t':'nueveabismos:block/reja','particle':'nueveabismos:block/reja'},
 'elements':[cubo([0,0,6],[16,16,6],'t',lados=('north','south')),cubo([0,0,10],[16,16,10],'t',lados=('north','south'))]})
# puente de ánimas
def puente(im):
    for x in range(16):
        for y in range(16):
            d=random.randint(-14,14); borde=x in(0,15) or y in(0,15)
            im.putpixel((x,y),(110+d,210+d,192+d,235 if borde else 150))
textura('puente',puente)
bloque('puente',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/puente'}})
# mundo de la partida: vacío, sin día, clima ni criaturas
DT=R+'/data/nueveabismos/'
for d in('dimension_type','worldgen/biome','worldgen/world_preset'): os.makedirs(DT+d,exist_ok=True)
dump({'ambient_light':.42,'bed_works':False,'coordinate_scale':1.0,'effects':'nueveabismos:abismo','has_ceiling':False,'has_raids':False,'has_skylight':False,
 'height':256,'infiniburn':'#minecraft:infiniburn_overworld','logical_height':256,'min_y':0,'fixed_time':18000,'monster_spawn_block_light_limit':0,'monster_spawn_light_level':0,
 'natural':False,'piglin_safe':False,'respawn_anchor_works':False,'ultrawarm':False},DT+'dimension_type/abismo.json')
dump({'carvers':{},'downfall':0,'effects':{'ambient_sound':'minecraft:ambient.soul_sand_valley.loop','additions_sound':{'sound':'minecraft:ambient.soul_sand_valley.additions','tick_chance':.006},
 'fog_color':0x141C22,'sky_color':0x0C1216,'water_color':0x2F5A5A,'water_fog_color':0x0A1414,'particle':{'options':{'type':'minecraft:ash'},'probability':.004}},
 'features':[],'has_precipitation':False,'spawn_costs':{},'spawners':{},'temperature':1},DT+'worldgen/biome/abismo.json')
dump({'dimensions':{'minecraft:overworld':{'type':'nueveabismos:abismo','generator':{'type':'minecraft:flat','settings':{'biome':'nueveabismos:abismo','features':False,'lakes':False,'layers':[],'structure_overrides':[]}}}}},DT+'worldgen/world_preset/descenso.json')

# --- 0.6.0: Farol, Arco, disparos, brasero y zarza ----------------------------------------
# materiales en franjas de 8 px: hierro, bronce, ánimas y hierro claro
s=Image.new('RGBA',(32,32))
noise(s,0,0,8,32,(50,52,58),9); noise(s,8,0,8,32,(150,106,52),12); noise(s,16,0,8,32,(143,227,208),22); noise(s,24,0,8,32,(92,96,102),10)
for y in range(2,32,6): s.putpixel((19,y),(230,255,250,255)); s.putpixel((21,y+2),(60,140,130,255))
s.save(A+'textures/item/farol.png')
els=[]
el([6,7.5,7.4],[10,8.5,8.6],3); el([5.4,5.6,7.4],[6.4,8,8.6],3); el([9.6,5.6,7.4],[10.6,8,8.6],3); el([5.4,5,7.4],[10.6,5.8,8.6],3)  # asa
el([7.6,2.6,7.2],[8.4,5,8.8],0); el([7.2,.8,7.6],[8.8,3,8.4],0)                       # cadena
el([6.6,0,6.6],[9.4,1,9.4],1); el([5,-1.2,5],[11,0,11],0); el([4,-2,4],[12,-1.2,12],0)  # tejadillo
el([5.2,-7,5.2],[10.8,-2,10.8],2)                                                       # almas
for x in(4.2,10.8):
    for z in(4.2,10.8): el([x,-7,z],[x+1,-2,z+1],0)
el([4,-8,4],[12,-7,12],0); el([5,-4.8,3.9],[11,-4.2,12.1],1); el([3.9,-4.8,5],[12.1,-4.2,11],1)
DF=dict(D,thirdperson_righthand={'rotation':[0,0,0],'translation':[0,0,0],'scale':[1,1,1]},gui={'rotation':[20,30,0],'translation':[0,6.5,0],'scale':[.95,.95,.95]},
 firstperson_righthand={'rotation':[0,20,0],'translation':[0,3,-2],'scale':[.6,.6,.6]},ground={'translation':[0,6,0],'scale':[.8,.8,.8]})
DF['thirdperson_lefthand']=DF['thirdperson_righthand'];DF['firstperson_lefthand']=DF['firstperson_righthand']
dump({'texture_size':[32,32],'textures':{'t':'nueveabismos:item/farol','particle':'nueveabismos:item/farol'},'elements':els,'display':DF},A+'models/item/farol.json')
# Arco: madera quemada, ceniza clara, brasa y cuerda
s=Image.new('RGBA',(32,32))
noise(s,0,0,8,32,(86,66,54),12); noise(s,8,0,8,32,(120,112,106),12); noise(s,16,0,8,32,(240,132,48),22); noise(s,24,0,8,32,(206,190,164),8)
for _ in range(26): s.putpixel((random.randint(0,7),random.randint(0,31)),(196,88,34,255))
s.save(A+'textures/item/arco.png')
els=[]
el([7,5,7],[9,11,9],1)                                                                   # empuñadura
for d in(1,-1):
    for x,y0,y1,w in((6.8,11,15,2.4),(7.7,15,19,2.1),(9.3,19,22.5,1.9),(11.3,22.5,25.5,1.6)):
        a,b=(y0,y1) if d>0 else (16-y1,16-y0); el([x,a,8-w/2],[x+w,b,8+w/2],0)
        m=(a+b)/2; el([x-.25,m-.8,8-w/4],[x+.15,m+.8,8+w/4],2)                              # grietas encendidas
    a,b=(25.5,27) if d>0 else (-11,-9.5); el([12,a,7.4],[13.2,b,8.6],1)
el([12.4,-10,7.85],[12.7,26,8.15],3)                                                      # cuerda
DA=dict(D,thirdperson_righthand={'rotation':[0,-90,0],'translation':[0,0,1],'scale':[.9,.9,.9]},gui={'rotation':[0,0,-40],'translation':[-1,-1,0],'scale':[.46,.46,.46]})
DA['thirdperson_lefthand']=DA['thirdperson_righthand']
dump({'texture_size':[32,32],'textures':{'t':'nueveabismos:item/arco','particle':'nueveabismos:item/arco'},'elements':els,'display':DA},A+'models/item/arco.json')
# ánima: rostro sin rasgos con halo
im=Image.new('RGBA',(16,16))
for x in range(16):
    for y in range(16):
        d=((x-7.5)**2+((y-7)*(.85 if y>7 else 1))**2)**.5/7.5
        if d<1: im.putpixel((x,y),(int(143+100*max(0,.6-d)),int(227+28*max(0,.6-d)),int(208+45*max(0,.6-d)),int(255*min(1,(1-d)*1.7))))
for x,y in((5,6),(6,6),(9,6),(10,6),(5,7),(6,7),(9,7),(10,7),(7,10),(8,10),(7,11),(8,11)): im.putpixel((x,y),(24,66,62,255))
im.save(A+'textures/entity/anima.png')
im=Image.new('RGBA',(32,10))                                                              # flecha: la punta a la derecha
for x in range(3,28):
    for y in(4,5): im.putpixel((x,y),(70,54,46,255) if x<18 else (232,120+x,44,255))
for k in range(5):
    for y in range(k,10-k): im.putpixel((26+k,y),(255,206,110,255) if k<3 else (255,240,190,255))
for x in range(0,8):
    for y in(1,2,3,6,7,8):
        if x>=abs(y-4.5)-1 and x<7: im.putpixel((x,y),(150,142,136,230))
im.save(A+'textures/entity/flecha.png')
def ceniza(encendido):
    def f(im):
        noise(im,0,0,16,16,(52,50,56),8)
        for x in range(16):
            for y in(0,1): im.putpixel((x,y),(150,106,52,255))
        if encendido:
            for _ in range(60): im.putpixel((random.randint(1,14),random.randint(3,14)),random.choice(((240,132,48,255),(255,196,96,255))))
    return f
textura('brasero',ceniza(False)); textura('brasero_encendido',ceniza(True))
def carbon(c,v):
    def f(im): noise(im,0,0,16,16,c,v)
    return f
textura('brasero_carbon',carbon((36,32,32),10)); textura('brasero_brasa',carbon((246,150,56),40))
for n,l,c in(('brasero','brasero','brasero_carbon'),('brasero_encendido','brasero_encendido','brasero_brasa')):
    bloque(n,{'ambientocclusion':False,'textures':{'t':f'nueveabismos:block/{l}','c':f'nueveabismos:block/{c}','particle':'nueveabismos:block/brasero'},
     'elements':[cubo([4,0,4],[12,3,12],'t'),cubo([2,3,2],[14,7,14],'t'),cubo([0,7,0],[16,12,16],'t'),cubo([1,12,1],[15,13.5,15],'c')]},False)
dump({'variants':{'encendido=false':{'model':'nueveabismos:block/brasero'},'encendido=true':{'model':'nueveabismos:block/brasero_encendido'}}},A+'blockstates/brasero.json')
def zarza(im):
    for k in range(7):
        x,y=random.randint(0,15),random.choice((0,15)); dx,dy=random.choice((-1,1)),(1 if y==0 else -1)
        for _ in range(16):
            im.putpixel((x%16,y),(58,46,40,255)); im.putpixel(((x+1)%16,y),(38,30,28,255))
            if random.random()<.28: im.putpixel(((x-dx)%16,y),(150,60,44,255))
            if random.random()<.6: x+=dx
            if random.random()<.15: dx=-dx
            y+=dy
            if not 0<=y<16: break
textura('zarza',zarza)
bloque('zarza',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/zarza'}})
