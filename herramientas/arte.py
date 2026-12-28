# Texturas, modelos y textos: python3 herramientas/arte.py src/main/resources  (las cuatro armas salen de armas.py)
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
# --- 0.7.0: altar y mejoras
es.update({'block.nueveabismos.altar':'Altar de ánimas',
'menu.nueveabismos.altar':'Altar de ánimas',
'menu.nueveabismos.altar.pie':'Clic para mejorar  ·  no se puede deshacer',
'menu.nueveabismos.forma':'Forma %s  ·  daño +%s %%',
'menu.nueveabismos.comprada':'Adquirida',
'hud.nueveabismos.altar':'[%s] Altar de ánimas',
'pista.nueveabismos.altar':'Tienes almas para una mejora: acércate al altar',
'juego.nueveabismos.forma':'%s cambia de forma',
'key.nueveabismos.rematar':'Rematar / levantar / altar',
'mejora.nueveabismos.filo':'Filo de ánimas','mejora.nueveabismos.filo.texto':'El último golpe del combo lanza un filo que corta a distancia.',
'mejora.nueveabismos.giro':'Doble siega','mejora.nueveabismos.giro.texto':'El giro cargado da dos vueltas.',
'mejora.nueveabismos.raices':'Raíces hondas','mejora.nueveabismos.raices.texto':'Al clavarse, sujeta también a los enemigos cercanos.',
'mejora.nueveabismos.cosecha':'Cosecha','mejora.nueveabismos.cosecha.texto':'Derrotar enemigos con ella te cura y te da Furia.',
'mejora.nueveabismos.replica':'Réplica','mejora.nueveabismos.replica.texto':'La onda de choque se repite y llega más lejos.',
'mejora.nueveabismos.arrollar':'Ariete','mejora.nueveabismos.arrollar.texto':'El enemigo que bateas derriba a los que golpea.',
'mejora.nueveabismos.eco':'Gran campanada','mejora.nueveabismos.eco.texto':'La campanada llega más lejos y aturde un momento a los ligeros.',
'mejora.nueveabismos.hierro':'Temple de hierro','mejora.nueveabismos.hierro.texto':'Recibes menos daño durante los golpes pesados.',
'mejora.nueveabismos.enjambre':'Enjambre','mejora.nueveabismos.enjambre.texto':'El final del combo lanza tres ánimas en vez de dos.',
'mejora.nueveabismos.contagio':'Marca errante','mejora.nueveabismos.contagio.texto':'La marca dura más y salta a otro enemigo si el marcado muere.',
'mejora.nueveabismos.voraz':'Anillo voraz','mejora.nueveabismos.voraz.texto':'El anillo dura más y te cura cuando hiere.',
'mejora.nueveabismos.amparo':'Amparo','mejora.nueveabismos.amparo.texto':'La luz del Farol en el suelo reduce el daño que reciben los dos.',
'mejora.nueveabismos.andanada':'Andanada','mejora.nueveabismos.andanada.texto':'El final del combo dispara tres flechas en vez de dos.',
'mejora.nueveabismos.rescoldo':'Rescoldo','mejora.nueveabismos.rescoldo.texto':'La flecha explosiva deja el suelo ardiendo.',
'mejora.nueveabismos.hilera':'Hilera','mejora.nueveabismos.hilera.texto':'La flecha cargada hace más daño por cada enemigo que atraviesa.',
'mejora.nueveabismos.tormenta':'Tormenta','mejora.nueveabismos.tormenta.texto':'La lluvia dura más y frena a los enemigos.'})
en=dict(es,**en)
en.update({'block.nueveabismos.altar':'Altar of Souls',
'menu.nueveabismos.altar':'Altar of Souls',
'menu.nueveabismos.altar.pie':'Click to upgrade  ·  cannot be undone',
'menu.nueveabismos.forma':'Form %s  ·  damage +%s%%',
'menu.nueveabismos.comprada':'Owned',
'hud.nueveabismos.altar':'[%s] Altar of Souls',
'pista.nueveabismos.altar':'You have enough souls for an upgrade: go to the altar',
'juego.nueveabismos.forma':'%s takes a new form',
'key.nueveabismos.rematar':'Finisher / lift / altar',
'mejora.nueveabismos.filo':'Soul Blade','mejora.nueveabismos.filo.texto':'The last hit of the combo throws a cutting blade.',
'mejora.nueveabismos.giro':'Double Reap','mejora.nueveabismos.giro.texto':'The charged spin goes around twice.',
'mejora.nueveabismos.raices':'Deep Roots','mejora.nueveabismos.raices.texto':'When it sticks, it also holds nearby enemies.',
'mejora.nueveabismos.cosecha':'Harvest','mejora.nueveabismos.cosecha.texto':'Killing with it heals you and grants Fury.',
'mejora.nueveabismos.replica':'Aftershock','mejora.nueveabismos.replica.texto':'The shockwave repeats and reaches further.',
'mejora.nueveabismos.arrollar':'Battering Ram','mejora.nueveabismos.arrollar.texto':'The enemy you bat knocks down those it hits.',
'mejora.nueveabismos.eco':'Great Toll','mejora.nueveabismos.eco.texto':'The toll reaches further and briefly stuns light enemies.',
'mejora.nueveabismos.hierro':'Iron Temper','mejora.nueveabismos.hierro.texto':'You take less damage during heavy hits.',
'mejora.nueveabismos.enjambre':'Swarm','mejora.nueveabismos.enjambre.texto':'The combo finisher throws three souls instead of two.',
'mejora.nueveabismos.contagio':'Wandering Mark','mejora.nueveabismos.contagio.texto':'The mark lasts longer and jumps if its target dies.',
'mejora.nueveabismos.voraz':'Hungry Ring','mejora.nueveabismos.voraz.texto':'The ring lasts longer and heals you when it hurts.',
'mejora.nueveabismos.amparo':'Shelter','mejora.nueveabismos.amparo.texto':'The placed Lantern reduces the damage you both take.',
'mejora.nueveabismos.andanada':'Volley','mejora.nueveabismos.andanada.texto':'The combo finisher shoots three arrows instead of two.',
'mejora.nueveabismos.rescoldo':'Embers','mejora.nueveabismos.rescoldo.texto':'The explosive arrow leaves the ground burning.',
'mejora.nueveabismos.hilera':'Skewer','mejora.nueveabismos.hilera.texto':'The charged arrow gains damage per enemy pierced.',
'mejora.nueveabismos.tormenta':'Storm','mejora.nueveabismos.tormenta.texto':'The rain lasts longer and slows enemies.'})
# --- 0.8.0: partidas y dificultad -------------------------------------------------------------
es.update({'dificultad.nueveabismos.penitente':'Penitente','dificultad.nueveabismos.descenso':'Descenso','dificultad.nueveabismos.condena':'Condena','dificultad.nueveabismos.abismo':'Abismo',
'dificultad.nueveabismos.penitente.texto':'Fácil. Los enemigos aguantan y hieren menos, y atacan de uno en uno a cada hermano.\n\n30 segundos para levantar al hermano caído.',
'dificultad.nueveabismos.descenso.texto':'Normal. El combate tal como se pensó: hay que leer los anillos y ayudarse.\n\n20 segundos para levantar al hermano caído.',
'dificultad.nueveabismos.condena.texto':'Difícil. Los enemigos aguantan un 30 % más, hieren un 40 % más y atacan de tres en tres.\n\n15 segundos para levantar al hermano caído.',
'dificultad.nueveabismos.abismo.texto':'Muy difícil. Más vida, casi el doble de daño y apenas un respiro entre ataques.\n\n10 segundos para levantar al hermano caído.',
'menu.nueveabismos.dificultad':'Elige la dificultad','menu.nueveabismos.dificultad.nota':'Vale para los dos hermanos y no se puede cambiar después.','menu.nueveabismos.dificultad.actual':'Dificultad: %s',
'menu.nueveabismos.partidas':'Partidas','menu.nueveabismos.partida':'Partida %s','menu.nueveabismos.partida.lugar':'Nivel %s  ·  %s  ·  %s','menu.nueveabismos.partida.detalle':'%s  ·  %s',
'menu.nueveabismos.sin_partidas':'No quedan partidas guardadas.','menu.nueveabismos.pagina':'%s de %s','menu.nueveabismos.siguiente':'Más antiguas','menu.nueveabismos.anterior':'Más recientes',
'menu.nueveabismos.borrar':'Borrar','menu.nueveabismos.borrar.titulo':'¿Borrar la partida %s?','menu.nueveabismos.borrar.texto':'Se perderán el progreso, las almas y las mejoras de los dos hermanos. No se puede deshacer.',
'menu.nueveabismos.borrar.si':'Borrar para siempre','menu.nueveabismos.borrar.no':'Conservarla','menu.nueveabismos.borrar.error':'No se pudo borrar la partida %s. ¿Está abierta?',
'menu.nueveabismos.desconexion':'Se cortó el descenso','menu.nueveabismos.desconexion.texto':'La partida está guardada en el equipo de tu hermano. Si la ha cerrado, espera a que la abra otra vez.',
'menu.nueveabismos.volver_entrar':'Volver a entrar','menu.nueveabismos.buscar':'Buscar partidas','menu.nueveabismos.inicio':'Menú de inicio',
'hud.nueveabismos.esperando':'Esperando a tu hermano','hud.nueveabismos.esperando.texto':'El descenso sigue cuando vuelva','hud.nueveabismos.reunidos':'Juntos de nuevo: %s','hud.nueveabismos.guardado':'Punto de control guardado',
'zona.nueveabismos.0.0':'La arena','zona.nueveabismos.0.1':'El abismo','zona.nueveabismos.0.2':'La puerta de los dos','zona.nueveabismos.0.3':'La pelea final','zona.nueveabismos.0.4':'La luz de salida',
'zona.nueveabismos.1.0':'Las segundas armas','zona.nueveabismos.1.1':'El sendero oculto','zona.nueveabismos.1.2':'Los braseros','zona.nueveabismos.1.3':'La pelea final','zona.nueveabismos.1.4':'La luz de salida'})
en=dict(es,**en)
en.update({'dificultad.nueveabismos.penitente':'Penitent','dificultad.nueveabismos.descenso':'Descent','dificultad.nueveabismos.condena':'Condemned','dificultad.nueveabismos.abismo':'Abyss',
'dificultad.nueveabismos.penitente.texto':'Easy. Enemies are weaker and attack each brother one at a time.\n\n30 seconds to lift your fallen brother.',
'dificultad.nueveabismos.descenso.texto':'Normal. Combat as intended: read the rings and help each other.\n\n20 seconds to lift your fallen brother.',
'dificultad.nueveabismos.condena.texto':'Hard. Enemies have 30% more health, deal 40% more damage and attack in threes.\n\n15 seconds to lift your fallen brother.',
'dificultad.nueveabismos.abismo.texto':'Very hard. More health, almost double damage and barely a pause between attacks.\n\n10 seconds to lift your fallen brother.',
'menu.nueveabismos.dificultad':'Choose the difficulty','menu.nueveabismos.dificultad.nota':'It applies to both brothers and cannot be changed later.','menu.nueveabismos.dificultad.actual':'Difficulty: %s',
'menu.nueveabismos.partidas':'Saved games','menu.nueveabismos.partida':'Game %s','menu.nueveabismos.partida.lugar':'Level %s  ·  %s  ·  %s',
'menu.nueveabismos.sin_partidas':'No saved games left.','menu.nueveabismos.pagina':'%s of %s','menu.nueveabismos.siguiente':'Older','menu.nueveabismos.anterior':'Newer',
'menu.nueveabismos.borrar':'Delete','menu.nueveabismos.borrar.titulo':'Delete game %s?','menu.nueveabismos.borrar.texto':'Both brothers will lose their progress, souls and upgrades. This cannot be undone.',
'menu.nueveabismos.borrar.si':'Delete forever','menu.nueveabismos.borrar.no':'Keep it','menu.nueveabismos.borrar.error':'Game %s could not be deleted. Is it open?',
'menu.nueveabismos.desconexion':'The descent was cut short','menu.nueveabismos.desconexion.texto':"The game is saved on your brother's computer. If he closed it, wait for him to open it again.",
'menu.nueveabismos.volver_entrar':'Rejoin','menu.nueveabismos.buscar':'Search for games','menu.nueveabismos.inicio':'Main menu',
'hud.nueveabismos.esperando':'Waiting for your brother','hud.nueveabismos.esperando.texto':'The descent continues when he returns','hud.nueveabismos.reunidos':'Together again: %s','hud.nueveabismos.guardado':'Checkpoint saved',
'zona.nueveabismos.0.0':'The arena','zona.nueveabismos.0.1':'The abyss','zona.nueveabismos.0.2':'The door for two','zona.nueveabismos.0.3':'The final fight','zona.nueveabismos.0.4':'The light',
'zona.nueveabismos.1.0':'The second weapons','zona.nueveabismos.1.1':'The hidden path','zona.nueveabismos.1.2':'The braziers','zona.nueveabismos.1.3':'The final fight','zona.nueveabismos.1.4':'The light'})
# --- 0.9.0: árbol, magia y bendiciones ----------------------------------------------------------
for d in(es,en):
    for k in('hud.nueveabismos.furia','hud.nueveabismos.almas'): d.pop(k,None)
def dones(d,t):
    for k,(n,*l) in t.items():
        d['don.nueveabismos.'+k]=n
        for i,x in enumerate(l): d[f'don.nueveabismos.{k}.{i+1}']=x
def favores(d,t):
    for k,(n,x) in t.items(): d['bendicion.nueveabismos.'+k]=n; d[f'bendicion.nueveabismos.{k}.texto']=x
dones(es,{'plegaria':('Plegaria','Cura 3 corazones a los dos hermanos si están cerca.','Cura 4 corazones y reduce un 20 % el daño durante 5 segundos.','Además, levanta al hermano caído si está cerca.'),
'halo':('Halo','Absorbe entero el próximo golpe. Dura 10 segundos.','Protege también a tu hermano si está cerca.','Al romperse, derriba a los enemigos ligeros de alrededor.'),
'vida':('Vida','Suma 1,5 corazones a tu vida máxima.','Suma otros 1,5 corazones a tu vida máxima.','Suma 2 corazones más a tu vida máxima.'),
'magia':('Magia','La barra de magia crece un 15 %.','La barra de magia crece otro 15 %.','La barra de magia crece otro 15 %.'),
'lamento':('Lamento','Un grito que hiere y empuja a los enemigos de delante.','Hace más daño y llega más lejos.','Además, abre la guardia de los enemigos pesados.'),
'fosa':('Fosa','Un charco de sombra que hiere y frena a quien lo pisa.','Es más grande y dura más.','Además, te cura cuando hiere.'),
'fuerza':('Fuerza','Tus golpes y hechizos hacen un 5 % más de daño.','Otro 5 % más de daño.','Otro 5 % más de daño.'),
'furia':('Furia','La Furia se carga un 10 % más deprisa.','Se carga otro 10 % más deprisa.','Se carga otro 10 % más deprisa.')})
dones(en,{'plegaria':('Prayer','Heals 3 hearts to both brothers when close.','Heals 4 hearts and reduces damage by 20% for 5 seconds.','It also lifts a fallen brother nearby.'),
'halo':('Halo','Absorbs the next hit entirely. Lasts 10 seconds.','Also protects your brother when close.','When it breaks, it knocks down light enemies around you.'),
'vida':('Life','Adds 1.5 hearts to your maximum life.','Adds another 1.5 hearts to your maximum life.','Adds 2 more hearts to your maximum life.'),
'magia':('Magic','The magic bar grows by 15%.','The magic bar grows by another 15%.','The magic bar grows by another 15%.'),
'lamento':('Lament','A scream that wounds and pushes the enemies ahead.','Deals more damage and reaches further.','It also breaks the guard of heavy enemies.'),
'fosa':('Pit','A pool of shadow that wounds and slows those who step on it.','It is bigger and lasts longer.','It also heals you when it wounds.'),
'fuerza':('Strength','Your hits and spells deal 5% more damage.','Another 5% more damage.','Another 5% more damage.'),
'furia':('Fury','Fury charges 10% faster.','It charges another 10% faster.','It charges another 10% faster.')})
favores(es,{'aliento':('Segundo aliento','La próxima vez que caigas, te levantas solo con la mitad de la vida.'),'mano':('Mano tendida','La próxima vez que tu hermano caiga, lo levantas con solo tocarlo.'),
'manto':('Manto','Recibes un 25 % menos de daño en la próxima pelea.'),'caliz':('Cáliz','Tu magia se recupera el doble de rápido en la próxima pelea.'),'ira':('Ira guardada','Empiezas la próxima pelea con la Furia llena.')})
favores(en,{'aliento':('Second Breath','The next time you fall, you get up on your own with half your life.'),'mano':('Outstretched Hand','The next time your brother falls, you lift him with a touch.'),
'manto':('Mantle','You take 25% less damage in the next fight.'),'caliz':('Chalice','Your magic recovers twice as fast in the next fight.'),'ira':('Stored Wrath','You start the next fight with full Fury.')})
M='menu.nueveabismos.'
es.update({'rama.nueveabismos.sacra':'Sacra','rama.nueveabismos.impia':'Impía',M+'arbol':'Árbol de habilidades',M+'nivel':'Nivel %s',M+'abrir':'abrir',M+'abrir.boton':'Abrir',M+'abierto':'Abierto',M+'nivel.texto':'Permite comprar las habilidades de nivel %s de esta rama.',
M+'comprar':'Comprar',M+'volver':'Volver',M+'ajustes':'Ajustes',M+'hechizos':'Hechizos equipados',M+'hueco':'Vacío',M+'requiere':'Requiere %s y el nivel %s abierto.',M+'requiere.nivel':'Requiere el nivel %s abierto.',M+'mejora.pie':'Se compra en cualquier orden; cada una sube el precio de las demás.',
M+'arbol.ayuda':'Elige una habilidad para ver qué hace. Las compras no se pueden deshacer.',M+'arbol.pelea':'En plena pelea o caído solo puedes consultar el árbol.',M+'arbol.equipar':'Adquirida. Pulsa uno de los dos huecos del centro para llevarla.',
M+'altar.pie':'Ofrece almas a cambio de una bendición. Solo puedes llevar una.',M+'altar.una':'Se gasta una sola vez.',M+'altar.lleva':'Ya llevas %s. Podrás ofrecer de nuevo cuando la gastes.',M+'ofrecer':'Ofrecer',M+'cerrar':'Cerrar',
'pista.nueveabismos.altar':'Tienes almas para una bendición: acércate al altar','juego.nueveabismos.regalo':'Regalo de prueba: %s almas. Pulsa Esc para abrir el árbol.','hud.nueveabismos.hermano.caido':'Caído  ·  %s s',
'key.nueveabismos.magia1':'Primer hechizo','key.nueveabismos.magia2':'Segundo hechizo'})
en.update({'rama.nueveabismos.sacra':'Sacred','rama.nueveabismos.impia':'Profane',M+'arbol':'Skill tree',M+'nivel':'Level %s',M+'abrir':'open',M+'abrir.boton':'Open',M+'abierto':'Open',M+'nivel.texto':'Lets you buy the level %s skills of this branch.',
M+'comprar':'Buy',M+'volver':'Back',M+'ajustes':'Settings',M+'hechizos':'Equipped spells',M+'hueco':'Empty',M+'requiere':'Requires %s and level %s open.',M+'requiere.nivel':'Requires level %s open.',M+'mejora.pie':'Buy them in any order; each one raises the price of the rest.',
M+'arbol.ayuda':'Choose a skill to see what it does. Purchases cannot be undone.',M+'arbol.pelea':'During a fight or while down you can only look at the tree.',M+'arbol.equipar':'Owned. Click one of the two slots in the middle to carry it.',
M+'altar.pie':'Offer souls in exchange for a blessing. You can only carry one.',M+'altar.una':'It is spent after a single use.',M+'altar.lleva':'You already carry %s. You can offer again once it is spent.',M+'ofrecer':'Offer',M+'cerrar':'Close',
'pista.nueveabismos.altar':'You have souls for a blessing: go to the altar','juego.nueveabismos.regalo':'Test gift: %s souls. Press Esc to open the tree.','hud.nueveabismos.hermano.caido':'Down  ·  %s s',
'key.nueveabismos.magia1':'First spell','key.nueveabismos.magia2':'Second spell'})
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

# --- 0.6.0: disparos, brasero y zarza ----------------------------------------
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

# --- 0.7.0: altar de ánimas y filo de la Segadora -------------------------------------------
def altar(im):
    noise(im,0,0,16,16,(58,56,64),8)
    for x in range(16):
        for y in(0,8,15): im.putpixel((x,y),(38,36,42,255) if y else (112,108,112,255))
    for x,y in((4,2),(4,3),(5,4),(5,5),(4,6),(11,9),(11,10),(10,11),(10,12),(11,13),(12,14)): im.putpixel((x,y),(120,206,190,255))
textura('altar',altar)
def altar_bronce(im): noise(im,0,0,16,16,(150,106,52),14)
textura('altar_bronce',altar_bronce)
def altar_animas(im):
    noise(im,0,0,16,16,(143,227,208),20)
    for _ in range(26): im.putpixel((random.randint(0,15),random.randint(0,15)),(232,255,250,255))
textura('altar_animas',altar_animas)
def luz(e): e['shade']=False; e['neoforge_data']={'block_light':15,'sky_light':15}; return e
def giro(e,a): e['rotation']={'origin':[8,8,8],'axis':'y','angle':a}; return e
bloque('altar',{'ambientocclusion':False,'textures':{'t':'nueveabismos:block/altar','b':'nueveabismos:block/altar_bronce','a':'nueveabismos:block/altar_animas','particle':'nueveabismos:block/altar'},
 'elements':[cubo([1,0,1],[15,2,15],'t'),cubo([3,2,3],[13,4,13],'t'),cubo([5,4,5],[11,10,11],'t'),giro(cubo([5.4,4,5.4],[10.6,10,10.6],'t'),45),
  cubo([4.5,6.4,4.5],[11.5,7.4,11.5],'b'),cubo([3,10,3],[13,12,13],'t'),cubo([1,12,1],[15,14,15],'t'),
  cubo([1,14,1],[15,16,3],'t'),cubo([1,14,13],[15,16,15],'t'),cubo([1,14,3],[3,16,13],'t'),cubo([13,14,3],[15,16,13],'t'),
  luz(cubo([3,14,3],[13,15,13],'a'))]
  +[cubo([x,12,z],[x+2.4,18.5,z+2.4],'b') for x in(.4,13.2) for z in(.4,13.2)]
  +[luz(cubo([x+.6,18.5,z+.6],[x+1.8,20,z+1.8],'a')) for x in(.4,13.2) for z in(.4,13.2)]})
im=Image.new('RGBA',(32,20))                                                              # filo: media luna, el corte arriba
for x in range(32):
    for y in range(20):
        a=((x-15.5)/15.8)**2+((y-19.5)/19)**2; b=((x-15.5)/14.2)**2+((y-23.5)/16.5)**2
        if a<1 and b>1:
            k=min(1,(1-a)*5); im.putpixel((x,y),(int(232-90*k),int(255-28*k),int(250-42*k),int(255-120*k)))
im.save(A+'textures/entity/filo.png')
