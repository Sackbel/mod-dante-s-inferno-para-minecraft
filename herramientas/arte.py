# Texturas, modelos y textos: python3 herramientas/arte.py src/main/resources  (las cuatro armas salen de armas.py; los hermanos y los enemigos, de hermanos.html)
import sys,json,random,gzip,struct
from PIL import Image
R=sys.argv[1]; A=R+'/assets/nueveabismos/'; random.seed(9)
def noise(im,x,y,w,h,c,v=9,alpha=255):
    for i in range(x,x+w):
        for j in range(y,y+h):
            d=random.randint(-v,v); im.putpixel((i,j),tuple(max(0,min(255,k+d)) for k in c)+(alpha,))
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
'menu.nueveabismos.pausa':'Pausa','menu.nueveabismos.seguir':'Seguir','menu.nueveabismos.saltar':'Saltar al siguiente punto de control','menu.nueveabismos.saltar.titulo':'Saltar','menu.nueveabismos.saltar.no':'Seguir aquí','menu.nueveabismos.saltar.si':'Saltar',
'menu.nueveabismos.saltar.texto':'Por si se quedan atascados. Van los dos al siguiente punto de control. Si antes hay una escena o un jefe con historia, el salto los deja ahí, y las conversaciones pendientes se oyen al llegar.',
'menu.nueveabismos.guardar':'Guardar y salir','menu.nueveabismos.desconectar':'Salir de la partida',
'juego.nueveabismos.completa':'Esta partida ya tiene a sus dos hermanos.','juego.nueveabismos.volver':'Vuelven al último punto de control',
'juego.nueveabismos.salto.hecho':'Han saltado adelante','juego.nueveabismos.salto.jefe':'El jefe está a punto de rendirse','juego.nueveabismos.salto.oir':'Antes, que acaben de hablar',
'juego.nueveabismos.salto.nada':'Aquí no hay nada que saltar: sigan adelante','juego.nueveabismos.salto.escena':'Durante una escena no se puede saltar','juego.nueveabismos.salto.solo':'Para saltar hacen falta los dos hermanos',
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
'menu.nueveabismos.pausa':'Paused','menu.nueveabismos.seguir':'Resume','menu.nueveabismos.saltar':'Skip to the next checkpoint','menu.nueveabismos.saltar.titulo':'Skip','menu.nueveabismos.saltar.no':'Stay here','menu.nueveabismos.saltar.si':'Skip',
'menu.nueveabismos.saltar.texto':'In case you get stuck. Both of you go to the next checkpoint. If a scene or a story boss comes first, you stop there, and any pending conversation is heard on arrival.',
'menu.nueveabismos.guardar':'Save and quit','menu.nueveabismos.desconectar':'Leave game',
'juego.nueveabismos.completa':'This game already has both brothers.','juego.nueveabismos.volver':'Back to the last checkpoint',
'juego.nueveabismos.salto.hecho':'You have skipped ahead','juego.nueveabismos.salto.jefe':'The boss is about to yield','juego.nueveabismos.salto.oir':'Let them finish talking first',
'juego.nueveabismos.salto.nada':'Nothing to skip here: keep going','juego.nueveabismos.salto.escena':'You cannot skip during a scene','juego.nueveabismos.salto.solo':'Both brothers are needed to skip',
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
'dificultad.nueveabismos.penitente.texto':'Fácil. Los enemigos aguantan y hieren menos, y atacan de uno en uno a cada hermano. Las escenas de botones dan más tiempo.\n\n30 segundos para levantar al hermano caído.',
'dificultad.nueveabismos.descenso.texto':'Normal. El combate tal como se pensó: hay que leer los anillos y ayudarse.\n\n20 segundos para levantar al hermano caído.',
'dificultad.nueveabismos.condena.texto':'Difícil. Los enemigos aguantan un 30 % más, hieren un 40 % más y atacan de tres en tres. En las escenas de botones hay menos tiempo y se machaca más.\n\n15 segundos para levantar al hermano caído.',
'dificultad.nueveabismos.abismo.texto':'Muy difícil. Más vida, casi el doble de daño y apenas un respiro entre ataques. Las escenas de botones apenas perdonan.\n\n10 segundos para levantar al hermano caído.',
'menu.nueveabismos.dificultad':'Elige la dificultad','menu.nueveabismos.dificultad.nota':'Vale para los dos hermanos y no se puede cambiar después.','menu.nueveabismos.dificultad.actual':'Dificultad: %s',
'menu.nueveabismos.partidas':'Partidas','menu.nueveabismos.partida':'Partida %s','menu.nueveabismos.partida.circulo':'Círculo %s  ·  %s  ·  %s','menu.nueveabismos.partida.lugar':'Nivel %s  ·  %s  ·  %s','menu.nueveabismos.partida.detalle':'%s  ·  %s',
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
'dificultad.nueveabismos.penitente.texto':'Easy. Enemies are weaker and attack each brother one at a time. Button scenes give you more time.\n\n30 seconds to lift your fallen brother.',
'dificultad.nueveabismos.descenso.texto':'Normal. Combat as intended: read the rings and help each other.\n\n20 seconds to lift your fallen brother.',
'dificultad.nueveabismos.condena.texto':'Hard. Enemies have 30% more health, deal 40% more damage and attack in threes. Button scenes are quicker and need more mashing.\n\n15 seconds to lift your fallen brother.',
'dificultad.nueveabismos.abismo.texto':'Very hard. More health, almost double damage and barely a pause between attacks. Button scenes barely forgive.\n\n10 seconds to lift your fallen brother.',
'menu.nueveabismos.dificultad':'Choose the difficulty','menu.nueveabismos.dificultad.nota':'It applies to both brothers and cannot be changed later.','menu.nueveabismos.dificultad.actual':'Difficulty: %s',
'menu.nueveabismos.partidas':'Saved games','menu.nueveabismos.partida':'Game %s','menu.nueveabismos.partida.circulo':'Circle %s  ·  %s  ·  %s','menu.nueveabismos.partida.lugar':'Level %s  ·  %s  ·  %s',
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
'pista.nueveabismos.altar':'Tienes almas para una bendición: acércate al altar','hud.nueveabismos.hermano.caido':'Caído  ·  %s s',
'key.nueveabismos.magia1':'Primer hechizo','key.nueveabismos.magia2':'Segundo hechizo'})
en.update({'rama.nueveabismos.sacra':'Sacred','rama.nueveabismos.impia':'Profane',M+'arbol':'Skill tree',M+'nivel':'Level %s',M+'abrir':'open',M+'abrir.boton':'Open',M+'abierto':'Open',M+'nivel.texto':'Lets you buy the level %s skills of this branch.',
M+'comprar':'Buy',M+'volver':'Back',M+'ajustes':'Settings',M+'hechizos':'Equipped spells',M+'hueco':'Empty',M+'requiere':'Requires %s and level %s open.',M+'requiere.nivel':'Requires level %s open.',M+'mejora.pie':'Buy them in any order; each one raises the price of the rest.',
M+'arbol.ayuda':'Choose a skill to see what it does. Purchases cannot be undone.',M+'arbol.pelea':'During a fight or while down you can only look at the tree.',M+'arbol.equipar':'Owned. Click one of the two slots in the middle to carry it.',
M+'altar.pie':'Offer souls in exchange for a blessing. You can only carry one.',M+'altar.una':'It is spent after a single use.',M+'altar.lleva':'You already carry %s. You can offer again once it is spent.',M+'ofrecer':'Offer',M+'cerrar':'Close',
'pista.nueveabismos.altar':'You have souls for a blessing: go to the altar','hud.nueveabismos.hermano.caido':'Down  ·  %s s',
'key.nueveabismos.magia1':'First spell','key.nueveabismos.magia2':'Second spell'})
# --- 0.15.0: escenas, botones y decisiones ----------------------------------------------------
E='escena.nueveabismos.'
es.update({E+'pulsar':'Pulsa',E+'mantener':'Mantén',E+'machacar':'¡Machaca!',E+'juntos.pulsar':'¡A la vez!',E+'juntos.mantener':'Mantengan los dos',E+'juntos.machacar':'¡Machaquen los dos!',E+'tu':'Tú',E+'hermano':'Tu hermano',E+'ambos':'Los dos',E+'oculto':'Pregúntaselo a tu hermano',E+'decide_otro':'Decide tu hermano',E+'acuerdo':'Tienen que elegir lo mismo',E+'acuerdo.distinto':'No están de acuerdo',E+'secreto':'Tu hermano no ve lo que eliges',E+'secreto.ya':'Tu hermano ya ha elegido',E+'turno':'Decides tú',E+'contar':'Tu hermano no lo sabrá por el juego',E+'contar.ya':'Hecho',E+'saltar':'Mantengan [%s] los dos para saltar',E+'aviso':'Pulsen los dos',E+'aviso.acercate':'Acérquense los dos',E+'aviso.falta':'Falta tu hermano',E+'aviso.te_esperan':'Tu hermano te espera',E+'aviso.caido':'Levanta antes a tu hermano'})
en.update({E+'pulsar':'Press',E+'mantener':'Hold',E+'machacar':'Mash!',E+'juntos.pulsar':'Together!',E+'juntos.mantener':'Both hold',E+'juntos.machacar':'Both mash!',E+'tu':'You',E+'hermano':'Your brother',E+'ambos':'Both',E+'oculto':'Ask your brother',E+'decide_otro':'Your brother decides',E+'acuerdo':'You must choose the same',E+'acuerdo.distinto':'You disagree',E+'secreto':'Your brother cannot see your choice',E+'secreto.ya':'Your brother has chosen',E+'turno':'You decide',E+'contar':'The game will not tell your brother',E+'contar.ya':'Done',E+'saltar':'Both hold [%s] to skip',E+'aviso':'Both press',E+'aviso.acercate':'Both come closer',E+'aviso.falta':'Waiting for your brother',E+'aviso.te_esperan':'Your brother is waiting',E+'aviso.caido':'Lift your brother first'})
# --- prólogo: no leer si se va a jugar -------------------------------------------
es.update({
 'nivel.nueveabismos.prologo':'15 de julio de 1212',
 'escena.nueveabismos.titulo':'NUEVE ABISMOS',
 'escena.nueveabismos.badajo':'Nadie',
 'faena.nueveabismos.cavar':'Cavar',
 'faena.nueveabismos.tocar':'Tocar',
 'faena.nueveabismos.vela':'Coger la vela',
 'entity.nueveabismos.vecino':'Vecino',
 'menu.nueveabismos.partida.prologo':'Prólogo  ·  %s  ·  %s',
 'zona.nueveabismos.prologo.0':'El cementerio',
 'zona.nueveabismos.prologo.1':'Camino a casa',
 'zona.nueveabismos.prologo.2':'La cena',
 'zona.nueveabismos.prologo.3':'La noche',
 'zona.nueveabismos.prologo.4':'El alba',
 'zona.nueveabismos.prologo.5':'La fosa',
 'voz.nueveabismos.david':'DAVID',
 'voz.nueveabismos.daniel':'DANIEL',
 'voz.nueveabismos.beltran':'FRAY BELTRÁN',
 'voz.nueveabismos.ines':'INÉS',
 'voz.nueveabismos.sancha':'SANCHA',
 'voz.nueveabismos.nino':'HIJO DE SANCHA',
 'voz.nueveabismos.gil':'GIL EL TUERTO',
 'voz.nueveabismos.mencia':'MENCÍA',
 'voz.nueveabismos.viejo1':'NUÑO',
 'voz.nueveabismos.viejo2':'BERMUDO',
 'dialogo.nueveabismos.cava.1.daniel':'¡Dos toques, que es mujer!',
 'dialogo.nueveabismos.cava.2.david':'¡Llevo dos!',
 'dialogo.nueveabismos.cava.3.daniel':'¡Llevas cinco!',
 'dialogo.nueveabismos.cava.4.david':'¡Pues que resucite y se queje!',
 'dialogo.nueveabismos.mofa.1.daniel':'¡La campana va por un lado y el entierro por otro!',
 'dialogo.nueveabismos.mofa.2.david':'¡Cava más recio, que no te oigo!',
 'dialogo.nueveabismos.mofa.3.daniel':'¿Eso es tocar a muerto o espantar cuervos?',
 'dialogo.nueveabismos.mofa.4.david':'¡Cavas como quien remueve gachas!',
 'dialogo.nueveabismos.entierro.1.beltran':'Requiem aeternam dona ei, Domine… Y lo demás, que ya lo sabéis.',
 'dialogo.nueveabismos.entierro.2.daniel':'La que lloraba en los entierros. Y no hay quien le llore.',
 'dialogo.nueveabismos.entierro.3.david':'Era la única que cobraba por hacerlo. Ha dejado el oficio sin manos.',
 'dialogo.nueveabismos.entierro.4.beltran':'Un respeto.',
 'dialogo.nueveabismos.entierro.5.david':'¿A cuánto está hoy el respeto, padre?',
 'dialogo.nueveabismos.entierro.6.beltran':'…Amén. Id con Dios, que se enfría la cena.',
 'dialogo.nueveabismos.entierro.7.daniel':'Por si acaso.',
 'dialogo.nueveabismos.entierro.8.david':'Eso era la cena de mañana.',
 'dialogo.nueveabismos.entierro.9.daniel':'Mañana tampoco íbamos a cenar.',
 'dialogo.nueveabismos.beltran.1.daniel':'¿Qué guardáis con tanta llave, fray Beltrán?',
 'dialogo.nueveabismos.beltran.2.beltran':'El padrón. Los nombres de todo el pueblo.',
 'dialogo.nueveabismos.beltran.3.david':'¿Y quién iba a robar eso?',
 'dialogo.nueveabismos.beltran.4.beltran':'…Id a cenar, hijos. Id a cenar.',
 'dialogo.nueveabismos.viejos.1.viejo1':'Te digo que me muero yo primero.',
 'dialogo.nueveabismos.viejos.2.viejo2':'Tú no has llegado el primero a nada en tu vida.',
 'dialogo.nueveabismos.viejos.3.viejo1':'Hay dos gallinas apostadas. No me hagas trampas.',
 'dialogo.nueveabismos.viejos.4.daniel':'¿Y cómo pensáis cobrar?',
 'dialogo.nueveabismos.viejos.5.viejo2':'Tú ve cavando dos, y luego ya veremos el orden.',
 'dialogo.nueveabismos.gil.1.gil':'¡David! Qué alegría verte. Ocho monedas de alegría, contando desde la Pascua.',
 'dialogo.nueveabismos.gil.2.david':'Dijimos que por San Miguel.',
 'dialogo.nueveabismos.gil.3.gil':'Lo dijiste tú. Yo solo tengo un ojo, pero conservo las dos orejas.',
 'dialogo.nueveabismos.gil.4.daniel':'Cuando os muráis, os haré la fosa a cuenta.',
 'dialogo.nueveabismos.gil.5.gil':'Pues descuéntame el ojo, que ese ya me lo enterraste.',
 'dialogo.nueveabismos.sancha.1.sancha':'¡Daniel! Estás más flaco que el perro.',
 'dialogo.nueveabismos.sancha.2.daniel':'El perro cena en vuestra casa.',
 'dialogo.nueveabismos.sancha.3.sancha':'Tomad. Es de ayer: o lo mojáis, o atrancáis con él la puerta.',
 'dialogo.nueveabismos.sancha.4.nino':'¡El perro no lo ha querido!',
 'dialogo.nueveabismos.sancha.5.david':'Dios os lo pague, Sancha.',
 'dialogo.nueveabismos.sancha.6.sancha':'Dios paga tarde. Vosotros me traéis mañana la harina.',
 'dialogo.nueveabismos.ines.1.ines':'No he cogido nada.',
 'dialogo.nueveabismos.ines.2.daniel':'Se te cae la cera por la manga, ladrona.',
 'dialogo.nueveabismos.ines.3.ines':'Son para mis muñecas. Hoy enterramos a una, don Hoyo.',
 'dialogo.nueveabismos.ines.4.daniel':'¿Y de qué ha muerto?',
 'dialogo.nueveabismos.ines.5.ines':'De aburrida.',
 'dialogo.nueveabismos.ines.6.ines':'Don Ruido, ¿cuándo vuelve mi padre?',
 'dialogo.nueveabismos.ines.7.david':'Pronto.',
 'dialogo.nueveabismos.ines.8.ines':'Eso dijiste ayer, don Ruido.',
 'dialogo.nueveabismos.mencia.1.daniel':'Sigue poniendo dos platos.',
 'dialogo.nueveabismos.mencia.2.david':'No mires.',
 'dialogo.nueveabismos.mencia.3.mencia':'Buenas noches, muchachos. No me entretengáis, que se le enfría la cena.',
 'dialogo.nueveabismos.mencia.4.david':'Buenas noches, Mencía.',
 'dialogo.nueveabismos.cena.1.daniel':'Cinco sillas para dos. Un invierno de estos quemo las que sobran.',
 'dialogo.nueveabismos.cena.2.david':'Las sillas no se tocan.',
 'dialogo.nueveabismos.cena.3.daniel':'El pan de Sancha me ha roto un diente.',
 'dialogo.nueveabismos.cena.4.david':'Te quedan muchos. Come.',
 'dialogo.nueveabismos.cena.5.daniel':'¿Quién friega?',
 'dialogo.nueveabismos.cena.6.david':'El último que dé un golpe en la mesa.',
 'dialogo.nueveabismos.cena.7.daniel':'¡Ja! El agua está en el pozo. Y el pozo está lejos.',
 'dialogo.nueveabismos.cena.8.david':'Estoy sordo de este oído. No sé de qué me hablas.',
 'dialogo.nueveabismos.cena.9.david':'Vivo de dar golpes a tiempo. ¿Qué esperabas?',
 'dialogo.nueveabismos.cena.10.daniel':'Friego mañana. Hoy ya he metido las manos en bastante.',
 'dialogo.nueveabismos.arropar.1.david':'¿Tienes frío? En julio.',
 'dialogo.nueveabismos.arropar.2.daniel':'Será la edad.',
 'dialogo.nueveabismos.arropar.3.david':'No te mueras.',
 'dialogo.nueveabismos.arropar.4.daniel':'Tú primero.',
 'dialogo.nueveabismos.campana.1.daniel':'David. La campana.',
 'dialogo.nueveabismos.campana.2.david':'Ya la oigo.',
 'dialogo.nueveabismos.campana.3.daniel':'¿Y quién la toca?',
 'dialogo.nueveabismos.vision.1.nadie':'El suelo se abre un dedo, como si alguien tomara medidas.',
 'dialogo.nueveabismos.alba.1.daniel':'¿Has dormido?',
 'dialogo.nueveabismos.alba.2.david':'No.',
 'dialogo.nueveabismos.alba.3.daniel':'La puerta está abierta.',
 'dialogo.nueveabismos.alba.4.david':'La cerré yo.',
 'dialogo.nueveabismos.calle.1.daniel':'Mira. Respira.',
 'dialogo.nueveabismos.calle.2.david':'Entonces está viva.',
 'dialogo.nueveabismos.calle.3.daniel':'Entonces que parpadee.',
 'dialogo.nueveabismos.inesalba.1.david':'Inés. Soy yo. Don Ruido.',
 'dialogo.nueveabismos.vela.1.daniel':'Se estaba quemando los dedos.',
 'dialogo.nueveabismos.vela.2.david':'¿Ha dicho algo?',
 'dialogo.nueveabismos.vela.3.daniel':'Nada.',
 'dialogo.nueveabismos.plaza.1.daniel':'Sancha. ¡Sancha!',
 'dialogo.nueveabismos.plaza.2.daniel':'David, no hay nadie.',
 'dialogo.nueveabismos.plaza.3.david':'No digas esa palabra.',
 'dialogo.nueveabismos.plaza.4.daniel':'¿Cuál?',
 'dialogo.nueveabismos.plaza.5.david':'…Ninguna.',
 'dialogo.nueveabismos.banco.1.daniel':'Han empatado.',
 'dialogo.nueveabismos.banco.2.david':'Calla.',
 'dialogo.nueveabismos.fosa.1.david':'¿Es tuya?',
 'dialogo.nueveabismos.fosa.2.daniel':'Yo no cavo tan recto.',
 'dialogo.nueveabismos.fosa.3.daniel':'Es el pueblo entero. Están ahí abajo.',
 'dialogo.nueveabismos.fosa.4.david':'Espérame aquí.',
 'dialogo.nueveabismos.fosa.5.daniel':'Has roto la campana.',
 'dialogo.nueveabismos.fosa.6.david':'Ya había tocado bastante.',
 'dialogo.nueveabismos.fosa.7.david':'Tú te quedas.',
 'dialogo.nueveabismos.fosa.8.daniel':'Llevo toda la vida metiendo gente ahí. Algún día tenía que ver adónde va.',
 'dialogo.nueveabismos.solo.1.david':'¿Adónde vas tú solo?',
 'dialogo.nueveabismos.solo.2.daniel':'Los dos o ninguno.',
})
en.update({
 'nivel.nueveabismos.prologo':'15 July 1212',
 'escena.nueveabismos.titulo':'NINE ABYSSES',
 'escena.nueveabismos.badajo':'Nobody',
 'faena.nueveabismos.cavar':'Dig',
 'faena.nueveabismos.tocar':'Ring',
 'faena.nueveabismos.vela':'Take the candle',
 'entity.nueveabismos.vecino':'Villager',
 'menu.nueveabismos.partida.prologo':'Prologue  ·  %s  ·  %s',
 'zona.nueveabismos.prologo.0':'The Graveyard',
 'zona.nueveabismos.prologo.1':'The Way Home',
 'zona.nueveabismos.prologo.2':'Supper',
 'zona.nueveabismos.prologo.3':'Night',
 'zona.nueveabismos.prologo.4':'Dawn',
 'zona.nueveabismos.prologo.5':'The Grave',
 'voz.nueveabismos.david':'DAVID',
 'voz.nueveabismos.daniel':'DANIEL',
 'voz.nueveabismos.beltran':'FRIAR BELTRÁN',
 'voz.nueveabismos.ines':'INÉS',
 'voz.nueveabismos.sancha':'SANCHA',
 'voz.nueveabismos.nino':"SANCHA'S SON",
 'voz.nueveabismos.gil':'ONE-EYED GIL',
 'voz.nueveabismos.mencia':'MENCÍA',
 'voz.nueveabismos.viejo1':'NUÑO',
 'voz.nueveabismos.viejo2':'BERMUDO',
 'dialogo.nueveabismos.cava.1.daniel':"Two tolls, it's a woman!",
 'dialogo.nueveabismos.cava.2.david':'That was two!',
 'dialogo.nueveabismos.cava.3.daniel':'That was five!',
 'dialogo.nueveabismos.cava.4.david':'Then let her rise and complain!',
 'dialogo.nueveabismos.mofa.1.daniel':"The bell's going one way and the funeral another!",
 'dialogo.nueveabismos.mofa.2.david':"Dig louder, I can't hear you!",
 'dialogo.nueveabismos.mofa.3.daniel':'Is that a death knell or are you scaring crows?',
 'dialogo.nueveabismos.mofa.4.david':"You dig like you're stirring porridge!",
 'dialogo.nueveabismos.entierro.1.beltran':'Requiem aeternam dona ei, Domine… And the rest, you know it by now.',
 'dialogo.nueveabismos.entierro.2.daniel':"She wept at every funeral. And there's no one to weep at hers.",
 'dialogo.nueveabismos.entierro.3.david':'She was the only one paid to do it. The trade has lost its only pair of hands.',
 'dialogo.nueveabismos.entierro.4.beltran':'Show some respect.',
 'dialogo.nueveabismos.entierro.5.david':"What's respect going for today, Father?",
 'dialogo.nueveabismos.entierro.6.beltran':"…Amen. Go with God, supper's getting cold.",
 'dialogo.nueveabismos.entierro.7.daniel':'Just in case.',
 'dialogo.nueveabismos.entierro.8.david':"That was tomorrow's supper.",
 'dialogo.nueveabismos.entierro.9.daniel':"We weren't having supper tomorrow either.",
 'dialogo.nueveabismos.beltran.1.daniel':'What are you locking up so tight, Friar Beltrán?',
 'dialogo.nueveabismos.beltran.2.beltran':'The register. The names of the whole village.',
 'dialogo.nueveabismos.beltran.3.david':'And who would steal that?',
 'dialogo.nueveabismos.beltran.4.beltran':'…Go and have supper, my sons. Go and have supper.',
 'dialogo.nueveabismos.viejos.1.viejo1':"I'm telling you, I'll die first.",
 'dialogo.nueveabismos.viejos.2.viejo2':"You've never come first at anything in your life.",
 'dialogo.nueveabismos.viejos.3.viejo1':'There are two hens riding on it. No cheating.',
 'dialogo.nueveabismos.viejos.4.daniel':'And how do you plan to collect?',
 'dialogo.nueveabismos.viejos.5.viejo2':"You start digging two, and we'll sort out the order later.",
 'dialogo.nueveabismos.gil.1.gil':"David! What a joy to see you. Eight coins' worth of joy, counting from Easter.",
 'dialogo.nueveabismos.gil.2.david':'We said by Michaelmas.',
 'dialogo.nueveabismos.gil.3.gil':"You said. I've only one eye, but I still have both ears.",
 'dialogo.nueveabismos.gil.4.daniel':"When you die, I'll dig your grave to settle it.",
 'dialogo.nueveabismos.gil.5.gil':"Then take off the eye. You've already buried that one.",
 'dialogo.nueveabismos.sancha.1.sancha':"Daniel! You're skinnier than the dog.",
 'dialogo.nueveabismos.sancha.2.daniel':'The dog has supper at your house.',
 'dialogo.nueveabismos.sancha.3.sancha':"Here. It's yesterday's: either soak it or bar the door with it.",
 'dialogo.nueveabismos.sancha.4.nino':"The dog didn't want it!",
 'dialogo.nueveabismos.sancha.5.david':'God repay you, Sancha.',
 'dialogo.nueveabismos.sancha.6.sancha':'God pays late. You two can bring me the flour tomorrow.',
 'dialogo.nueveabismos.ines.1.ines':"I didn't take anything.",
 'dialogo.nueveabismos.ines.2.daniel':"There's wax dripping out of your sleeve, thief.",
 'dialogo.nueveabismos.ines.3.ines':"They're for my dolls. We're burying one today, Sir Hole.",
 'dialogo.nueveabismos.ines.4.daniel':'And what did she die of?',
 'dialogo.nueveabismos.ines.5.ines':'Boredom.',
 'dialogo.nueveabismos.ines.6.ines':'Sir Noise, when is my father coming back?',
 'dialogo.nueveabismos.ines.7.david':'Soon.',
 'dialogo.nueveabismos.ines.8.ines':'You said that yesterday, Sir Noise.',
 'dialogo.nueveabismos.mencia.1.daniel':'She still sets two plates.',
 'dialogo.nueveabismos.mencia.2.david':"Don't look.",
 'dialogo.nueveabismos.mencia.3.mencia':"Good evening, boys. Don't keep me, his supper's getting cold.",
 'dialogo.nueveabismos.mencia.4.david':'Good night, Mencía.',
 'dialogo.nueveabismos.cena.1.daniel':"Five chairs for two. One of these winters I'll burn the spare ones.",
 'dialogo.nueveabismos.cena.2.david':'Nobody touches the chairs.',
 'dialogo.nueveabismos.cena.3.daniel':"Sancha's bread broke my tooth.",
 'dialogo.nueveabismos.cena.4.david':"You've plenty left. Eat.",
 'dialogo.nueveabismos.cena.5.daniel':"Who's washing up?",
 'dialogo.nueveabismos.cena.6.david':'The last one to bang on the table.',
 'dialogo.nueveabismos.cena.7.daniel':"Ha! The water's in the well. And the well is far away.",
 'dialogo.nueveabismos.cena.8.david':"I'm deaf in this ear. I don't know what you're talking about.",
 'dialogo.nueveabismos.cena.9.david':'I make a living hitting things on time. What did you expect?',
 'dialogo.nueveabismos.cena.10.daniel':"I'll wash up tomorrow. I've had my hands in enough today.",
 'dialogo.nueveabismos.arropar.1.david':'Are you cold? In July.',
 'dialogo.nueveabismos.arropar.2.daniel':'Must be my age.',
 'dialogo.nueveabismos.arropar.3.david':"Don't die.",
 'dialogo.nueveabismos.arropar.4.daniel':'You first.',
 'dialogo.nueveabismos.campana.1.daniel':'David. The bell.',
 'dialogo.nueveabismos.campana.2.david':'I hear it.',
 'dialogo.nueveabismos.campana.3.daniel':"And who's ringing it?",
 'dialogo.nueveabismos.vision.1.nadie':"The floor parts by a finger's width, as if someone were taking measurements.",
 'dialogo.nueveabismos.alba.1.daniel':'Did you sleep?',
 'dialogo.nueveabismos.alba.2.david':'No.',
 'dialogo.nueveabismos.alba.3.daniel':'The door is open.',
 'dialogo.nueveabismos.alba.4.david':'I closed it myself.',
 'dialogo.nueveabismos.calle.1.daniel':"Look. She's breathing.",
 'dialogo.nueveabismos.calle.2.david':"Then she's alive.",
 'dialogo.nueveabismos.calle.3.daniel':'Then let her blink.',
 'dialogo.nueveabismos.inesalba.1.david':"Inés. It's me. Sir Noise.",
 'dialogo.nueveabismos.vela.1.daniel':'It was burning her fingers.',
 'dialogo.nueveabismos.vela.2.david':'Did she say anything?',
 'dialogo.nueveabismos.vela.3.daniel':'Nothing.',
 'dialogo.nueveabismos.plaza.1.daniel':'Sancha. Sancha!',
 'dialogo.nueveabismos.plaza.2.daniel':"David, there's nobody here.",
 'dialogo.nueveabismos.plaza.3.david':"Don't say that word.",
 'dialogo.nueveabismos.plaza.4.daniel':'Which one?',
 'dialogo.nueveabismos.plaza.5.david':'…Never mind.',
 'dialogo.nueveabismos.banco.1.daniel':'They tied.',
 'dialogo.nueveabismos.banco.2.david':'Hush.',
 'dialogo.nueveabismos.fosa.1.david':'Is it yours?',
 'dialogo.nueveabismos.fosa.2.daniel':"I don't dig that straight.",
 'dialogo.nueveabismos.fosa.3.daniel':"It's the whole village. They're down there.",
 'dialogo.nueveabismos.fosa.4.david':'Wait for me here.',
 'dialogo.nueveabismos.fosa.5.daniel':'You broke the bell.',
 'dialogo.nueveabismos.fosa.6.david':'It had rung enough.',
 'dialogo.nueveabismos.fosa.7.david':"You're staying.",
 'dialogo.nueveabismos.fosa.8.daniel':"I've spent my whole life putting people in there. I had to see where they go someday.",
 'dialogo.nueveabismos.solo.1.david':"Where do you think you're going alone?",
 'dialogo.nueveabismos.solo.2.daniel':'Both of us or neither.',
})
# --- 0.20.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.partera':'La Partera de Lápidas','entity.nueveabismos.alguacil':'El Alguacil Sin Rostro','entity.nueveabismos.juez':'El Juez de las Mil Balanzas','entity.nueveabismos.pretendiente':'El Pretendiente','entity.nueveabismos.novia':'Las Tres Novias','entity.nueveabismos.maestresala':'El Maestresala','entity.nueveabismos.tenia':'La Tenia Coronada','entity.nueveabismos.reina':'La Reina del Huracán','entity.nueveabismos.consorte':'Su Consorte'})
en.update({'entity.nueveabismos.partera':'The Midwife of Headstones','entity.nueveabismos.alguacil':'The Faceless Bailiff','entity.nueveabismos.juez':'The Judge of a Thousand Scales','entity.nueveabismos.pretendiente':'The Suitor','entity.nueveabismos.novia':'The Three Brides','entity.nueveabismos.maestresala':'The Steward','entity.nueveabismos.tenia':'The Crowned Tapeworm','entity.nueveabismos.reina':'The Hurricane Queen','entity.nueveabismos.consorte':'Her Consort'})
# --- 0.19.0: consejos y reglas de las peleas --------------------------------------------------
es.update({'pista.nueveabismos.leccion.golpe':'[%s] golpea y encadena. Mantenlo y suéltalo para un golpe pesado',
'pista.nueveabismos.leccion.parry':'Pulsa [%s] cuando se cierre el anillo dorado: paras el golpe. Mantenlo para cubrirte',
'pista.nueveabismos.leccion.esquivar':'[%s] con una dirección te aparta; dos veces seguidas, ruedas',
'pista.nueveabismos.leccion.fijar':'[%s] fija a un enemigo; al girar la rueda pasas a otro',
'pista.nueveabismos.leccion.rastrero':'Si uno se agarra a las piernas de tu hermano, pégale: lo suelta',
'pista.nueveabismos.leccion.especial':'[%s] usa el especial de tu arma; [%s], la Furia cuando está llena',
'pista.nueveabismos.leccion.cantero':'Las pedradas vuelven a quien las lanza si las paras a tiempo',
'pista.nueveabismos.leccion.escribano':'Si uno se pone a escribir, córtalo con un golpe pesado: está reforzando a otro',
'pista.nueveabismos.leccion.rojo':'El anillo rojo no se para: apártate con [%s]',
'pista.nueveabismos.leccion.lapidario':'Se cubre por delante: empújalo ([%s] y [%s]) o rodéenlo entre los dos',
'pista.nueveabismos.leccion.remate':'¡Aturdido! Acércate y pulsa [%s] para rematarlo',
'pista.nueveabismos.leccion.vacio':'Aquí no hay muros: un buen empujón también acaba con ellos',
'pista.nueveabismos.leccion.sello':'Nombre con doble firma: hiéranlo los dos, uno detrás de otro, para romperlo',
'pista.nueveabismos.regla.desprendimiento':'Caen piedras: sal de las sombras, y que se queden ellos debajo',
'pista.nueveabismos.regla.llamado':'¡Es tu turno! Van todos a por ti: aguanta',
'pista.nueveabismos.regla.llamado.otro':'Llaman a tu hermano: pégales por la espalda, que no miran',
'pista.nueveabismos.regla.tapar':'Siguen saliendo de los ataúdes: que uno los tape y el otro lo cubra',
'faena.nueveabismos.regla.tapar':'Tapar'})
en.update({'pista.nueveabismos.leccion.golpe':'[%s] strikes and chains. Hold and release it for a heavy blow',
'pista.nueveabismos.leccion.parry':'Press [%s] as the golden ring closes to parry. Hold it to guard',
'pista.nueveabismos.leccion.esquivar':'[%s] with a direction sidesteps; twice in a row, you roll',
'pista.nueveabismos.leccion.fijar':'[%s] locks onto an enemy; scroll the wheel to switch',
'pista.nueveabismos.leccion.rastrero':'If one grabs your brother by the legs, hit it to free him',
'pista.nueveabismos.leccion.especial':'[%s] uses your weapon special; [%s] unleashes Fury when it is full',
'pista.nueveabismos.leccion.cantero':'Parry a thrown stone in time and it flies back',
'pista.nueveabismos.leccion.escribano':'If one starts writing, stop it with a heavy blow: it is strengthening another',
'pista.nueveabismos.leccion.rojo':'A red ring cannot be parried: get away with [%s]',
'pista.nueveabismos.leccion.lapidario':'It guards its front: shove it ([%s] and [%s]) or flank it together',
'pista.nueveabismos.leccion.remate':'Stunned! Get close and press [%s] to finish it',
'pista.nueveabismos.leccion.vacio':'No walls here: a good shove will finish them too',
'pista.nueveabismos.leccion.sello':'A name signed twice: both of you must wound it, one after the other, to break it',
'pista.nueveabismos.regla.desprendimiento':'Rocks are falling: leave the shadows, and let them stand there instead',
'pista.nueveabismos.regla.llamado':'Your number is up! They are all after you: hold on',
'pista.nueveabismos.regla.llamado.otro':'Your brother has been called: strike their backs while they look away',
'pista.nueveabismos.regla.tapar':'More keep climbing out of the coffins: one shuts them, the other covers',
'faena.nueveabismos.regla.tapar':'Shut'})
# --- 0.24.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.amante':'Amante','entity.nueveabismos.celosa':'Celosa','entity.nueveabismos.lecho':'Lecho',
'item.nueveabismos.huevo_amante':'Generar Amante','item.nueveabismos.huevo_celosa':'Generar Celosa','item.nueveabismos.huevo_lecho':'Generar Lecho'})
en.update({'entity.nueveabismos.amante':'Lover','entity.nueveabismos.celosa':'Jealous One','entity.nueveabismos.lecho':'Deathbed',
'item.nueveabismos.huevo_amante':'Spawn Lover','item.nueveabismos.huevo_celosa':'Spawn Jealous One','item.nueveabismos.huevo_lecho':'Spawn Deathbed'})
# --- 0.30.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.boca':'Boca Reptante','entity.nueveabismos.trinchante':'Trinchante','entity.nueveabismos.cebado':'Cebado',
'item.nueveabismos.huevo_boca':'Generar Boca Reptante','item.nueveabismos.huevo_trinchante':'Generar Trinchante','item.nueveabismos.huevo_cebado':'Generar Cebado'})
en.update({'entity.nueveabismos.boca':'Crawling Maw','entity.nueveabismos.trinchante':'Carver','entity.nueveabismos.cebado':'Glutted One',
'item.nueveabismos.huevo_boca':'Spawn Crawling Maw','item.nueveabismos.huevo_trinchante':'Spawn Carver','item.nueveabismos.huevo_cebado':'Spawn Glutted One'})
# --- 0.33.0 ----------------------------------------------------------------------------------
es['entity.nueveabismos.garganta']='La Bestia de Tres Gargantas'; en['entity.nueveabismos.garganta']='The Three-Throated Beast'
# --- 0.34.0 ----------------------------------------------------------------------------------
es['hud.nueveabismos.tirar']='[%s] Tirar de la palanca'; en['hud.nueveabismos.tirar']='[%s] Pull the lever'
# los de cada círculo van en su carpeta: «clave = español | inglés», sin «nueveabismos»
# --- 0.36.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.acunado':'Acuñado','entity.nueveabismos.tasador':'Tasador','entity.nueveabismos.arca':'Arca','entity.nueveabismos.calderilla':'Monedas',
'item.nueveabismos.huevo_acunado':'Generar Acuñado','item.nueveabismos.huevo_tasador':'Generar Tasador','item.nueveabismos.huevo_arca':'Generar Arca'})
en.update({'entity.nueveabismos.acunado':'Coined One','entity.nueveabismos.tasador':'Appraiser','entity.nueveabismos.arca':'Walking Chest','entity.nueveabismos.calderilla':'Coins',
'item.nueveabismos.huevo_acunado':'Spawn Coined One','item.nueveabismos.huevo_tasador':'Spawn Appraiser','item.nueveabismos.huevo_arca':'Spawn Walking Chest'})
# --- 0.42.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.furioso':'Ahogado Furioso','entity.nueveabismos.atizador':'Atizador','entity.nueveabismos.ancla':'Ancla',
'item.nueveabismos.huevo_furioso':'Generar Ahogado Furioso','item.nueveabismos.huevo_atizador':'Generar Atizador','item.nueveabismos.huevo_ancla':'Generar Ancla'})
en.update({'entity.nueveabismos.furioso':'Furious Drowned','entity.nueveabismos.atizador':'Stoker','entity.nueveabismos.ancla':'Anchor',
'item.nueveabismos.huevo_furioso':'Spawn Furious Drowned','item.nueveabismos.huevo_atizador':'Spawn Stoker','item.nueveabismos.huevo_ancla':'Spawn Anchor'})
# --- 0.49.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.predicador':'Predicador Sin Rostro','entity.nueveabismos.penitente':'Penitente','entity.nueveabismos.relicario':'Relicario',
'item.nueveabismos.huevo_predicador':'Generar Predicador Sin Rostro','item.nueveabismos.huevo_penitente':'Generar Penitente','item.nueveabismos.huevo_relicario':'Generar Relicario'})
en.update({'entity.nueveabismos.predicador':'Faceless Preacher','entity.nueveabismos.penitente':'Penitent','entity.nueveabismos.relicario':'Reliquary',
'item.nueveabismos.huevo_predicador':'Spawn Faceless Preacher','item.nueveabismos.huevo_penitente':'Spawn Penitent','item.nueveabismos.huevo_relicario':'Spawn Reliquary'})
# --- 0.57.0: enemigos del séptimo círculo
for k,a,b in(('mesnadero','Caído de Ambos Bandos','Fallen of Both Sides'),('centauro','Centauro de Lanza','Lance Centaur'),('arbol','Árbol Vivo','Living Tree')):
    es.update({'entity.nueveabismos.'+k:a,'item.nueveabismos.huevo_'+k:'Generar '+a}); en.update({'entity.nueveabismos.'+k:b,'item.nueveabismos.huevo_'+k:'Spawn '+b})
# --- 0.64.0: enemigos del octavo círculo
for k,a,b in(('impostor','Impostor','Impostor'),('tramoyista','Tramoyista','Stagehand'),('titiritero','Titiritero','Puppeteer')):
    es.update({'entity.nueveabismos.'+k:a,'item.nueveabismos.huevo_'+k:'Generar '+a}); en.update({'entity.nueveabismos.'+k:b,'item.nueveabismos.huevo_'+k:'Spawn '+b})
# --- 0.73.0: enemigos del noveno círculo
for k,a,b in(('gelido','Caballero de Hielo','Ice Knight'),('judas','Judas Menor','Lesser Judas'),('tempano','Témpano','Ice Floe')):
    es.update({'entity.nueveabismos.'+k:a,'item.nueveabismos.huevo_'+k:'Generar '+a}); en.update({'entity.nueveabismos.'+k:b,'item.nueveabismos.huevo_'+k:'Spawn '+b})
# --- 0.37.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.tuerto':'Gil el Tuerto','entity.nueveabismos.yelmo':'El Caballero del Yelmo Cerrado'})
en.update({'entity.nueveabismos.tuerto':'One-Eyed Gil','entity.nueveabismos.yelmo':'The Knight of the Closed Helm'})
# --- 0.39.0 ----------------------------------------------------------------------------------
es['entity.nueveabismos.coloso']='El Coloso de Monedas'; en['entity.nueveabismos.coloso']='The Colossus of Coins'
# --- 0.44.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.viejos':'Los Viejos del Banco','entity.nueveabismos.manojo':'La Marea de Manos'})
en.update({'entity.nueveabismos.viejos':'The Old Men of the Bench','entity.nueveabismos.manojo':'The Tide of Hands'})
# --- 0.46.0 ----------------------------------------------------------------------------------
es['entity.nueveabismos.barquero']='El Barquero Hundido'; en['entity.nueveabismos.barquero']='The Sunken Ferryman'
es['entity.nueveabismos.tome']='Tomé del Molino'; en['entity.nueveabismos.tome']='Tomé of the Mill'
es['entity.nueveabismos.sierpe']='La Serpiente de Máscaras'; en['entity.nueveabismos.sierpe']='The Serpent of Masks'
es['entity.nueveabismos.papa']='El Papa de Ceniza'; en['entity.nueveabismos.papa']='The Pope of Ash'
# --- 0.50.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.inquisidor':'El Inquisidor de Cera','entity.nueveabismos.voz':'El Coro'})
en.update({'entity.nueveabismos.inquisidor':'The Wax Inquisitor','entity.nueveabismos.voz':'The Choir'})
# --- 0.58.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.minotauro':'El Minotauro de Hierro','entity.nueveabismos.verdugo':'El Verdugo del Bosque'})
en.update({'entity.nueveabismos.minotauro':'The Iron Minotaur','entity.nueveabismos.verdugo':'The Headsman of the Wood'})
# --- 0.65.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.comico':'La Compañía','entity.nueveabismos.madre':'La Madre'})
en.update({'entity.nueveabismos.comico':'The Company','entity.nueveabismos.madre':'The Mother'})
# --- 0.75.0 ----------------------------------------------------------------------------------
es.update({'entity.nueveabismos.encadenado':'Los Dos Hermanos','entity.nueveabismos.ala':'El Ala'})
en.update({'entity.nueveabismos.encadenado':'The Two Brothers','entity.nueveabismos.ala':'The Wing'})
# --- 0.78.0 ----------------------------------------------------------------------------------
es['entity.nueveabismos.caido']='El Primer Caído'; en['entity.nueveabismos.caido']='The First Fallen'
from pathlib import Path
for t in sorted(Path(R+'/data/nueveabismos/circulos').glob('*/textos.txt')):
    for i,l in enumerate(t.read_text(encoding='utf-8').splitlines(),1):
        if not l.strip() or l.startswith('#'): continue
        clave,_,texto=l.partition(' = '); a,_,b=texto.partition(' | ')
        clase,_,resto=clave.strip().partition('.')
        if not (resto and a.strip() and b.strip()): sys.exit(f'{t}:{i}: debe ser «clave = español | inglés»')
        k=f'{clase}.nueveabismos.{resto}'
        if k in es: sys.exit(f'{t}:{i}: ya existe {k}')
        es[k],en[k]=a.strip(),b.strip()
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
dump({'ambient_light':.42,'bed_works':False,'coordinate_scale':1.0,'effects':'nueveabismos:abismo','has_ceiling':False,'has_raids':False,'has_skylight':True,
 'height':256,'infiniburn':'#minecraft:infiniburn_overworld','logical_height':256,'min_y':0,'fixed_time':18000,'monster_spawn_block_light_limit':0,'monster_spawn_light_level':0,
 'natural':False,'piglin_safe':False,'respawn_anchor_works':False,'ultrawarm':False},DT+'dimension_type/abismo.json')
dump({'carvers':{},'downfall':0,'effects':{'ambient_sound':'minecraft:ambient.soul_sand_valley.loop','additions_sound':{'sound':'minecraft:ambient.soul_sand_valley.additions','tick_chance':.006},
 'fog_color':0x141C22,'sky_color':0x0C1216,'water_color':0x2F5A5A,'water_fog_color':0x0A1414,'particle':{'options':{'type':'minecraft:ash'},'probability':.004}},
 'features':[],'has_precipitation':False,'spawn_costs':{},'spawners':{},'temperature':1},DT+'worldgen/biome/abismo.json')
dump({'carvers':{},'downfall':.4,'effects':{'fog_color':12638463,'sky_color':7972607,'water_color':4159204,'water_fog_color':329011,'grass_color':9079370,'foliage_color':7240252},
 'features':[],'has_precipitation':False,'spawn_costs':{},'spawners':{},'temperature':.7},DT+'worldgen/biome/hondovalle.json')
dump({'dimensions':{'minecraft:overworld':{'type':'nueveabismos:abismo','generator':{'type':'minecraft:flat','settings':{'biome':'nueveabismos:abismo','features':False,'lakes':False,'layers':[],'structure_overrides':[]}}}}},DT+'worldgen/world_preset/descenso.json')

# --- 0.6.0: disparos, brasero y zarza ----------------------------------------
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

# --- 0.7.0: altar de ánimas ------------------------------------------------------------------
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

# --- 0.18.0: atrezo del primer círculo. Mira al norte; las variantes van en «tipo» -------------------
import math
def caras(a,b,tex,frente=None):
    """Caja con cada cara recortada a su tamaño, sin estirar el dibujo."""
    f={}
    for k in('north','south','east','west','up','down'):
        w=abs(b[0]-a[0]) if k in('north','south','up','down') else abs(b[2]-a[2])
        h=abs(b[2]-a[2]) if k in('up','down') else abs(b[1]-a[1])
        w,h=min(16,w),min(16,h); u=(16-w)/2; v=(16-h) if k in('up','down') else max(0,min(16-h,(-b[1])%16))
        f[k]={'uv':[u,v,u+w,v+h],'texture':'#'+(frente if frente and k=='north' else tex)}
    return {'from':a,'to':b,'faces':f}
def girado(e,eje,a,o=(8,8,8)): e['rotation']={'origin':list(o),'axis':eje,'angle':a}; return e
def brilla(e,l): e['neoforge_data']={'block_light':l,'sky_light':0}; return e
GIROS={'north':0,'east':90,'south':180,'west':270}
def estampa(nombre,tex,tipos):
    """Cuatro modelos, uno por variante, girados hacia los cuatro lados."""
    for i,el in enumerate(tipos):
        dump({'ambientocclusion':False,'textures':dict({k:'nueveabismos:block/'+v for k,v in tex.items()},particle='nueveabismos:block/'+next(iter(tex.values()))),'elements':el},A+f'models/block/{nombre}_{i}.json')
    dump({'variants':{f'facing={f},tipo={i}':dict({'model':f'nueveabismos:block/{nombre}_{i}'},**({'y':g} if g else {})) for f,g in GIROS.items() for i in range(4)}},A+f'blockstates/{nombre}.json')
def px(im,x,y,c): im.putpixel((x,y),tuple(max(0,min(255,int(k))) for k in c)+(255,))
def pano(c,v):
    def f(im):
        tono=[random.randint(-v,v) for _ in range(16)]
        for x in range(16):
            for y in range(16): d=tono[x]+random.randint(-5,5)-(10 if (x+y//5)%5==0 else 0); px(im,x,y,[k+d for k in c])
    return f
textura('anima',pano((138,142,150),13))
textura('anima_capucha',pano((84,88,98),9))
def cara(im):
    noise(im,0,0,16,16,(198,202,206),5)
    for x in range(16): px(im,x,8,(150,154,162)); px(im,x,11,(166,170,176))
textura('anima_cara',cara)
def papel(im):
    noise(im,0,0,16,16,(214,204,176),6)
    for y in range(2,15,3):
        for x in range(2,14):
            if random.random()<.75: px(im,x,y,(98,88,80))
textura('papel',papel)
def alma(k,baja=0,adelante=0,mano=False):
    s=lambda x,y,z:[8+(x-8)*k,y*k,8+(z-8)*k]
    c=lambda a,b,t,f=None,l=3: brilla(caras(s(*a),s(*b),t,f),l)
    e=[c((3.5,0,5),(12.5,9,11.5),'t'),c((4,9,5.4),(12,20,11),'t'),c((3.2,13,5.8),(12.8,20.5,10.6),'c'),
       c((4,14,3.4),(12,17,5.8),'t'),
       c((5,20-baja,5-adelante),(11,27-baja,11-adelante),'c'),c((5.9,20.6-baja,4.6-adelante),(10.1,25.6-baja,5.4-adelante),'a',l=9)]
    if mano: e.append(c((6,16.5,2.4),(10,22,2.8),'p',l=8))
    return e
estampa('anima',{'t':'anima','c':'anima_capucha','a':'anima_cara','p':'papel'},[alma(1),alma(.86,1,1),alma(1.04,3,3),alma(.95,1,1.4,True)])
# lápidas a las que les han arrancado el nombre
def lapida(im):
    noise(im,0,0,16,16,(168,170,168),9)
    for _ in range(9): px(im,random.randint(0,15),random.randint(0,15),(118,128,112))
    for i in range(16): px(im,i,0,(204,206,202)); px(im,i,15,(112,116,112))
textura('lapida',lapida)
def lapida_frente(im):
    lapida(im); noise(im,4,3,8,8,(140,140,138),16)
    for _ in range(5):
        x,y=random.randint(4,8),random.randint(3,9)
        for i in range(3): px(im,x+i,y+(i%2),(92,92,94))
textura('lapida_frente',lapida_frente)
base=lambda:caras([1,0,3.5],[15,2,12.5],'t')
estampa('lapida',{'t':'lapida','f':'lapida_frente'},[
 [base(),caras([2,2,6],[14,15,10],'t','f'),caras([3.4,15,6],[12.6,17.4,10],'t'),caras([5.4,17.4,6],[10.6,19,10],'t')],
 [base(),caras([2,2,6],[14,9,10],'t','f'),caras([2,9,6],[9,12.4,10],'t'),caras([2,12.4,6],[5.4,14.6,10],'t'),girado(caras([8,0,.4],[14,2.2,5],'t'),'y',22.5)],
 [base(),caras([6,2,6.4],[10,24,9.6],'t'),caras([1.6,13,6.4],[14.4,17.4,9.6],'t')],
 [base(),girado(caras([2.4,.6,6],[13.6,17,9.6],'t','f'),'x',-22.5,(8,1,8)),girado(caras([4.6,17,6],[11.4,19,9.6],'t'),'x',-22.5,(8,1,8))]])
def madera(im):
    pano((74,54,42),9)(im)
    for y in(4,11):
        for x in range(16): px(im,x,y,(46,33,27))
def tapa(im):
    madera(im)
    for y in range(3,14): px(im,7,y,(146,112,62)); px(im,8,y,(112,84,46))
    for x in range(5,11): px(im,x,6,(146,112,62))
textura('ataud',madera); textura('ataud_tapa',tapa)
textura('ataud_dentro',lambda im:noise(im,0,0,16,16,(38,28,34),5))
PERFIL=((0,8,4),(8,20,5.6),(20,25,6.8),(25,30,4.8))
def de_pie(abierto):
    e=[]
    for y0,y1,r in PERFIL:
        if not abierto: e.append(caras([8-r,y0,5],[8+r,y1,12],'t','f' if y0==8 else None)); continue
        e+=[caras([8-r,y0,11],[8+r,y1,12],'d'),caras([8-r,y0,5],[8-r+1,y1,11],'t'),caras([8+r-1,y0,5],[8+r,y1,11],'t')]
    if abierto: e+=[caras([4,0,5],[12,1,11],'t'),caras([3.2,29,5],[12.8,30,11],'t')]
    return e
def tumbado(abierto):
    e=[]
    for y0,y1,r in PERFIL:
        z0,z1=y0-7,y1-7
        if not abierto: e+=[caras([8-r,0,z0],[8+r,6.4,z1],'t'),caras([8-r+.6,6.4,z0],[8+r-.6,8,z1],'t','t')]; continue
        e+=[caras([8-r,0,z0],[8+r,1,z1],'d'),caras([8-r,1,z0],[8-r+1,7,z1],'t'),caras([8+r-1,1,z0],[8+r,7,z1],'t')]
    if abierto: e+=[caras([4,1,-7],[12,7,-6],'t'),caras([3.2,1,22],[12.8,7,23],'t')]
    else: e+=[caras([7.4,8,-4],[8.6,8.6,20],'b'),caras([4.6,8,11],[11.4,8.6,12.4],'b')]
    return e
estampa('ataud',{'t':'ataud','f':'ataud_tapa','d':'ataud_dentro','b':'altar_bronce'},[de_pie(False),de_pie(True),tumbado(False),tumbado(True)])
# muros enteros: pies de ataúd, cajones con etiqueta y calaveras
def pies(im):
    noise(im,0,0,16,16,(30,24,26),4)
    for y in range(1,15):
        r=5-abs(y-5)*(.75 if y<5 else .28); r=min(6,r+1.2)
        for x in range(16):
            if abs(x-7.5)<=r: px(im,x,y,[k+random.randint(-6,6)-(26 if abs(x-7.5)>r-1 else 0) for k in(92,66,50)])
    for y in range(4,12): px(im,7,y,(150,116,66)); px(im,8,y,(116,88,50))
    for x in range(5,11): px(im,x,6,(150,116,66))
textura('ataudes',pies)
def cajones(abierto):
    def f(im):
        noise(im,0,0,16,16,(48,34,26),4)
        for i,(x0,y0) in enumerate(((0,0),(8,0),(0,5),(8,5),(0,10),(8,10))):
            h=5 if y0<10 else 6
            if i==abierto:
                noise(im,x0+1,y0+1,6,h-2,(18,13,12),3)
                for x in range(x0+2,x0+6): px(im,x,y0+1,(214,204,176)); px(im,x,y0+2,(188,176,146))
                continue
            noise(im,x0+1,y0,6,h-1,(108,78,52),7)
            for x in range(x0+1,x0+7): px(im,x,y0,(140,104,70))
            for x in range(x0+2,x0+6): px(im,x,y0+2,(210,200,170))
            px(im,x0+3,y0+3,(60,48,40))
    return f
for i,a in enumerate((9,3,4)): textura(f'cajones_{i}',cajones(a))
textura('cajones_tapa',madera)
for i in range(3): dump({'parent':'minecraft:block/cube_column','textures':{'side':f'nueveabismos:block/cajones_{i}','end':'nueveabismos:block/cajones_tapa'}},A+f'models/block/cajones_{i}.json')
dump({'variants':{'':[{'model':'nueveabismos:block/cajones_0','weight':6},{'model':'nueveabismos:block/cajones_1'},{'model':'nueveabismos:block/cajones_2'}]}},A+'blockstates/cajones.json')
bloque('ataudes',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/ataudes'}})
def calaveras(im):
    noise(im,0,0,16,16,(56,48,42),6)
    for x0,y0 in((0,0),(8,0),(4,8),(12,8)):
        d=random.randint(-10,8)
        for y in range(7):
            for x in range(1,7):
                if (y in(0,6) and x in(1,6)) or (y>4 and x in(1,6)): continue
                px(im,(x0+x)%16,y0+y,[k+d+random.randint(-7,7)-y*5 for k in(206,196,170)])
        for x in(2,5): px(im,(x0+x)%16,y0+3,(34,28,26)); px(im,(x0+x)%16,y0+2,(52,44,40))
        px(im,(x0+3)%16,y0+4,(80,68,58)); px(im,(x0+3)%16,y0+6,(60,50,44)); px(im,(x0+5)%16,y0+6,(60,50,44))
textura('osario',calaveras)
bloque('osario',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/osario'}})
# plato de balanza: cuelga de una cadena
bloque('balanza',{'ambientocclusion':False,'textures':{'t':'nueveabismos:block/altar_bronce','particle':'nueveabismos:block/altar_bronce'},
 'elements':[caras([1,0,1],[15,1.4,15],'t'),caras([1,1.4,1],[15,3,2],'t'),caras([1,1.4,14],[15,3,15],'t'),caras([1,1.4,2],[2,3,14],'t'),caras([14,1.4,2],[15,3,14],'t')]
  +[girado(caras([7.7,1.4,a],[8.3,17,a+.6],'t'),'x',g,(8,16,8)) for a,g in((7.7,22.5),(7.7,-22.5))]+[girado(caras([7.7,1.4,7.7],[8.3,17,8.3],'t'),'z',g,(8,16,8)) for g in(22.5,-22.5)]})
def hojas(im):
    for x0,y0 in((1,2),(8,1),(4,8),(10,10)):
        for y in range(5):
            for x in range(4): px(im,x0+x,y0+y,(98,88,80) if y%2 and x%3 else [k+random.randint(-8,8) for k in(214,204,176)])
textura('papeles',hojas)
bloque('papeles',{'ambientocclusion':False,'textures':{'t':'nueveabismos:block/papeles','particle':'nueveabismos:block/papeles'},
 'elements':[{'from':[0,.3,0],'to':[16,.3,16],'faces':{k:{'uv':[0,0,16,16],'texture':'#t'} for k in('up','down')}}]},
 {'':[{'model':'nueveabismos:block/papeles','y':a} if a else {'model':'nueveabismos:block/papeles'} for a in(0,90,180,270)]})

# --- 0.23.0: atrezo del segundo círculo ----------------------------------------------------------
def carne(im):
    noise(im,0,0,16,16,(92,30,36),9)
    for _ in range(7):
        x,y=random.randint(0,15),random.randint(0,15)
        for _ in range(9):
            px(im,x%16,y%16,(146,52,56)); px(im,(x+1)%16,y%16,(58,16,26))
            x+=random.choice((-1,0,1)); y+=1
    for _ in range(5): px(im,random.randint(0,15),random.randint(0,15),(196,112,110))
textura('carne',carne)
bloque('carne',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/carne'}})
def marmol(im):
    noise(im,0,0,16,16,(188,176,170),8)
    for x0 in(3,11):
        x=x0
        for y in range(16):
            px(im,x%16,y,(132,80,82)); x+=random.choice((-1,0,0,1))
textura('amantes',marmol)
def rostro(im):
    marmol(im)
    for x in(4,5,10,11): px(im,x,6,(92,72,74))
    for x in range(6,10): px(im,x,11,(120,86,86))
textura('amantes_cara',rostro)
def tela(c,roto=0):
    def f(im):
        tono=[random.choice((-22,-8,4,14)) for _ in range(16)]
        for x in range(16):
            for y in range(16): px(im,x,y,[k+tono[x]+random.randint(-5,5) for k in c])
        if roto:
            for x in range(16):
                for y in range(16-random.randint(0,roto),16): im.putpixel((x,y),(0,0,0,0))
            for _ in range(roto*2):
                x,y=random.randint(1,14),random.randint(2,14); im.putpixel((x,y),(0,0,0,0)); im.putpixel((x,y-1),(0,0,0,0))
    return f
textura('velo',tela((216,208,194),4))
textura('vestido',tela((206,198,182)))
textura('cortina_roja',tela((124,24,34)))
textura('cortina_marfil',tela((196,182,160)))
textura('cortina_roja_rota',tela((104,18,30),7))
textura('cortina_marfil_rota',tela((180,166,146),7))
def recortado(tex,els):
    return {'ambientocclusion':False,'render_type':'minecraft:cutout','textures':dict({k:'nueveabismos:block/'+v for k,v in tex.items()},particle='nueveabismos:block/'+next(iter(tex.values()))),'elements':els}
def variantes(nombre,tex,tipos):
    for i,el in enumerate(tipos): dump(recortado(tex,el),A+f'models/block/{nombre}_{i}.json')
    dump({'variants':{f'facing={f},tipo={i}':dict({'model':f'nueveabismos:block/{nombre}_{i}'},**({'y':g} if g else {})) for f,g in GIROS.items() for i in range(4)}},A+f'blockstates/{nombre}.json')
def plano(t):
    return [{'from':[0,0,7.6],'to':[16,16,8.4],'faces':{k:{'uv':[0,0,16,16],'texture':'#'+t} for k in('north','south')}}]
variantes('cortina',{'a':'cortina_roja','b':'cortina_marfil','c':'cortina_roja_rota','d':'cortina_marfil_rota'},[plano(t) for t in 'abcd'])
def c(a,b,t='t',f=None): return caras(a,b,t,f)
peana=lambda:c([1,0,3],[15,3,13])
def pareja(alto):
    k=alto
    e=[peana(),
       c([2.5,3,5],[7.5,3+11*k,11]), c([8.5,3,5],[13.5,3+10*k,11]),
       c([3.5,3+11*k,5.5],[8.2,3+19*k,10.5]), c([7.8,3+10*k,5.5],[12.5,3+17*k,10.5]),
       c([4.6,3+19*k,5],[9,3+24*k,10],'t','f'), c([7.6,3+17.5*k,4.6],[11.8,3+22.5*k,9.4],'t','f'),
       girado(c([2,3+14*k,3.4],[13,3+16*k,5.6]),'z',-22.5,(8,3+15*k,4)), girado(c([3,3+12*k,10.4],[14,3+14*k,12.6]),'z',22.5,(8,3+13*k,11))]
    return e
tumbados=[c([0,0,2],[16,2,14]),c([2,2,4],[13,6,9]),c([3,2,8],[15,5.5,12.5]),c([13,2,3.5],[16,7,7.5],'t','f'),c([0,2,8],[3.6,7,12],'t','f'),girado(c([5,5.5,3],[11,7,12]),'y',22.5,(8,6,8))]
unidos=pareja(1)+[c([1,3,6],[3,12,8],'k'),c([13,3,9],[15,16,11],'k'),c([4,3,3],[12,6,5],'k'),c([6,8,4],[10,14,12],'k')]
variantes('amantes',{'t':'amantes','f':'amantes_cara','k':'carne'},[pareja(1),pareja(.7),tumbados,unidos])
def maniqui(cabeza,k=1,brazos=False):
    e=[c([1.5,0,2],[14.5,4*k,14],'v'),c([3,4*k,3.5],[13,9*k,12.5],'v'),c([4.5,9*k,5],[11.5,14*k,11],'v'),
       c([5.4,14*k,6],[10.6,17*k,10],'v'),c([4.4,17*k,5.6],[11.6,23*k,10.4],'v'),c([7,23*k,7],[9,25*k,9],'t')]
    if cabeza: e+=[c([5.2,25*k,5.2],[10.8,30*k,10.8],'t'),c([4.6,19*k,11],[11.4,31*k,11.6],'o'),c([5,30*k,5],[11,31*k,11],'o'),c([4.6,21*k,4.6],[11.4,30.4*k,5.1],'o')]
    if brazos: e+=[c([2.6,21*k,-2],[4.4,22.6*k,7],'t'),c([11.6,21*k,-2],[13.4,22.6*k,7],'t')]
    else: e+=[girado(c([2.6,14*k,7],[4.4,22*k,9],'t'),'z',-22.5,(3.5,22*k,8)),girado(c([11.6,14*k,7],[13.4,22*k,9],'t'),'z',22.5,(12.5,22*k,8))]
    return e
variantes('novia',{'v':'vestido','t':'amantes','o':'velo'},[maniqui(True),maniqui(False),maniqui(True,.72),maniqui(True,1,True)])
def lienzo_viejo(cual):
    def f(im):
        noise(im,0,0,16,16,((52,34,30),(30,38,44),(44,40,26),(46,24,34))[cual],6)
        for y in range(3,14):
            for x in range(4,12):
                if (x-7.5)**2/13+(y-6.5)**2/12<1 or (y>9 and abs(x-7.5)<2+(y-9)): px(im,x,y,(176,150,132) if y<10 else ((90,30,38),(38,44,70),(60,66,40),(30,24,28))[cual])
        for _ in range(4):
            x,y=random.randint(4,9),random.randint(3,6)
            for d in range(5): px(im,x+d//1,y+d,(214,204,190) if cual%2 else (20,12,14))
    return f
for i in range(4): textura(f'retrato_{i}',lienzo_viejo(i))
textura('marco',lambda im:noise(im,0,0,16,16,(164,126,52),22))
variantes('retrato',{'m':'marco','a':'retrato_0','b':'retrato_1','c':'retrato_2','d':'retrato_3'},
 [[{'from':[2,1,15],'to':[14,15,16],'faces':{'north':{'uv':[0,0,16,16],'texture':'#'+t}}},c([1,0,14.5],[15,1.4,16],'m'),c([1,14.6,14.5],[15,16,16],'m'),c([1,1.4,14.5],[2.4,14.6,16],'m'),c([13.6,1.4,14.5],[15,14.6,16],'m')] for t in 'abcd'])
textura('loza',lambda im:noise(im,0,0,16,16,(206,202,194),9))
textura('tarta',tela((214,190,182)))
textura('vino',lambda im:noise(im,0,0,16,16,(82,12,30),7))
textura('cera',lambda im:noise(im,0,0,16,16,(212,196,150),8))
textura('llama',lambda im:noise(im,0,0,16,16,(255,188,86),22))
def vela(x,z,h): return [c([x,0,z],[x+1.4,h,z+1.4],'w'),brilla(c([x+.3,h,z+.3],[x+1.1,h+2,z+1.1],'f'),14)]
def plato(x,z): return [c([x,0,z],[x+6,.6,z+6],'l'),c([x+1.6,.6,z+1.6],[x+4.4,1.6,z+4.4],'k')]
def copa(x,z): return [c([x,0,z],[x+2.4,.5,z+2.4],'m'),c([x+.9,.5,z+.9],[x+1.5,3,z+1.5],'m'),c([x+.2,3,z+.2],[x+2.2,5,z+2.2],'m'),c([x+.5,5,z+.5],[x+1.9,5.2,z+1.9],'v')]
variantes('banquete',{'l':'loza','k':'carne','m':'marco','v':'vino','w':'cera','f':'llama','p':'tarta'},
 [plato(1,2)+plato(9,9)+copa(10,2)+copa(3,11),
  [c([2,0,2],[14,1,14],'m'),c([3,1,3],[13,5,13],'p'),c([4.5,5,4.5],[11.5,9,11.5],'p'),c([6,9,6],[10,12,10],'p'),c([7.4,12,7.4],[8.6,14,8.6],'k')],
  [c([5,0,5],[11,1,11],'m'),c([7.3,1,7.3],[8.7,9,8.7],'m'),c([2,8,7.4],[14,9,8.6],'m')]+[e for x in(2,7.3,12.6) for e in [c([x,9,7.4],[x+1.4,13,8.8],'w'),brilla(c([x+.3,13,7.7],[x+1.1,15,8.5],'f'),14)]],
  copa(3,4)+[girado(c([7,0,8],[12,2,10],'m'),'y',45,(9,1,9))]+plato(8,1)+vela(12,12,4)])

# --- 0.28.0: atrezo del tercer círculo -----------------------------------------------------------
def barro(im):
    noise(im,0,0,16,16,(82,60,38),8)
    for _ in range(9):
        x,y=random.randint(0,12),random.randint(0,15)
        for d in range(random.randint(2,4)): px(im,x+d,y,(126,100,58))
    for _ in range(5): px(im,random.randint(0,15),random.randint(0,15),(188,156,86))
textura('lodo',barro)
bloque('lodo',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/lodo'}})
def grasa(im):
    noise(im,0,0,16,16,(62,46,30),5)
    for cx,cy,r in((4,4,2.6),(11,9,3.4),(5,13,1.8)):
        for x in range(16):
            for y in range(16):
                d=((x-cx)**2+(y-cy)**2)**.5
                if abs(d-r)<.6: px(im,x,y,(150,120,58))
                elif d<r: px(im,x,y,(92,70,38))
textura('cienaga',grasa)
bloque('cienaga',{'textures':{'all':'nueveabismos:block/cienaga','particle':'nueveabismos:block/cienaga'},'elements':[{'from':[0,0,0],'to':[16,14,16],'faces':{k:dict({'uv':[0,0,16,16],'texture':'#all'},**({} if k=='up' else {'cullface':k})) for k in('north','south','east','west','up','down')}}]})
def sebo(im):
    noise(im,0,0,16,16,(218,200,150),6)
    for x in(2,6,9,13):
        h=random.randint(4,12)
        for y in range(h): px(im,x,y,(240,228,186)); px(im,x+1,y,(190,168,116))
        px(im,x,h,(250,242,208))
textura('sebo',sebo)
bloque('sebo',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/sebo'}})
def lengua(im):
    noise(im,0,0,16,16,(170,84,88),7)
    for i,(x,y) in enumerate((x+(y//4%2)*2,y) for y in range(1,16,4) for x in range(1,15,4)):
        px(im,x%16,y,(214,128,126)); px(im,(x+1)%16,y,(196,108,108)); px(im,x%16,(y+1)%16,(128,54,62)); px(im,(x+1)%16,(y+1)%16,(116,46,56))
textura('lengua',lengua)
bloque('lengua',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/lengua'}})
def pellejo(im):
    noise(im,0,0,16,16,(188,142,112),9)
    for _ in range(7): px(im,random.randint(0,15),random.randint(0,15),(150,92,80))
textura('pellejo',pellejo)
def jeta(im):
    pellejo(im)
    for x in(4,5,10,11): px(im,x,5,(40,22,20))
    for x in range(4,12): px(im,x,10,(92,24,26)); px(im,x,11,(60,12,16))
    for x in(5,8,10): px(im,x,10,(222,212,180))
    for x,y in((3,11),(4,12),(11,12),(12,13)): px(im,x,y,(210,176,84))
textura('jeta',jeta)
def manchada(im):
    noise(im,0,0,16,16,(214,206,188),6)
    for _ in range(4):
        x,y=random.randint(1,13),random.randint(1,13)
        for a,b in((0,0),(1,0),(0,1),(1,1)): px(im,x+a,y+b,random.choice(((140,30,30),(150,104,48))))
textura('servilleta',manchada)
textura('hueso',lambda im:noise(im,0,0,16,16,(212,202,172),11))
textura('silla',lambda im:noise(im,0,0,16,16,(66,42,30),9))
silla=lambda:[c([1,0,1],[3,9,3],'s'),c([13,0,1],[15,9,3],'s'),c([1,0,13],[3,9,15],'s'),c([13,0,13],[15,9,15],'s'),c([1,9,1],[15,10.5,15],'s'),
    c([1,10.5,13],[3,30,15],'s'),c([13,10.5,13],[15,30,15],'s'),c([3,24,13.4],[13,29,14.6],'s'),c([3,16,13.4],[13,19,14.6],'s')]
harto=[c([0,10.5,1],[16,20,13],'p'),c([1.5,20,3],[14.5,25,12.5],'p'),c([4,25,4],[12,32,11.6],'p','j'),c([3.4,24,3.2],[12.6,26.6,12],'p'),c([4,16,.4],[12,25,1.4],'n'),
    c([-2,14,1],[1,23,6],'p'),c([15,14,1],[18,23,6],'p'),c([2,3,-1],[6.5,11,4],'p'),c([9.5,3,-1],[14,11,4],'p')]
flaco=[c([5,10.5,6],[11,12.5,11],'h'),c([7.2,12.5,8.6],[8.8,24,10.2],'h')]+[c([4.6,y,5.6],[11.4,y+1.1,10.4],'h') for y in(15,17.4,19.8,22)]+[
    c([4.8,24.4,5],[11.2,30.6,11],'h'),c([5.4,23.4,5],[10.6,24.4,9],'h'),brilla(c([5.8,27,4.8],[7.2,28.4,5.1],'k'),6),brilla(c([8.8,27,4.8],[10.2,28.4,5.1],'k'),6),
    c([4,12.6,-3],[5.4,14,7],'h'),c([10.6,12.6,-3],[12,14,7],'h'),c([5,3,3],[6.6,11,4.6],'h'),c([9.4,3,3],[11,11,4.6],'h'),c([5,17,4.6],[11,23,5.4],'n')]
dormido=[c([2,10.5,4],[14,19,13],'p'),girado(c([3,17,-1],[13,24,9],'p'),'x',-22.5,(8,18,8)),c([4.2,17,-7],[11.8,23,.6],'p'),c([-1,15.4,-6],[2.4,18,6],'p'),c([13.6,15.4,-6],[17,18,6],'p'),c([3,3,1],[6.5,11,5],'p'),c([9.5,3,1],[13,11,5],'p')]
variantes('comensal',{'s':'silla','p':'pellejo','j':'jeta','n':'servilleta','h':'hueso','k':'llama'},[silla()+harto,silla()+flaco,silla()+dormido,silla()])
textura('gancho',lambda im:noise(im,0,0,16,16,(70,68,72),12))
def tocino(im):
    noise(im,0,0,16,16,(150,54,50),8)
    for y in(2,3,7,11,12):
        for x in range(16): px(im,x,y,(224,196,176))
textura('tocino',tocino)
textura('cuero',lambda im:noise(im,0,0,16,16,(52,36,26),7))
gancho=lambda:[c([7.4,10,7.4],[8.6,16,8.6],'g'),c([7.4,9,7.4],[8.6,10,11],'g'),c([7.4,10,10],[8.6,12,11],'g')]
variantes('vianda',{'t':'tocino','g':'gancho','p':'pellejo','k':'carne','h':'hueso','c':'cuero'},[
 gancho()+[c([7,5,7],[9,10,9],'h'),c([4.6,-4,4.6],[11.4,5,11.4],'p'),c([3.6,-10,3.6],[12.4,-3,12.4],'p'),c([4.4,-11,4.4],[11.6,-10,11.6],'k')],
 gancho()+[c([1,-14,6.6],[15,10,8],'t')]+[c([1.6,y,8],[14.4,y+1.4,9.2],'h') for y in range(-12,9,4)],
 gancho()+[e for i,x in enumerate((3,6.6,10.2)) for e in [c([x,4-6*k-(i%2)*3,6.6],[x+2.8,9-6*k-(i%2)*3,9.4],'k') for k in range(3)]],
 gancho()+[c([6.2,2,6.2],[9.8,10,9.8],'k'),c([5.6,-6,5.6],[10.4,3,10.4],'p'),c([5.2,-13,5.2],[10.8,-5.6,10.8],'c'),c([5.2,-15,1.6],[10.8,-12,10.8],'c')]])
def tizne(im):
    noise(im,0,0,16,16,(34,30,30),7)
    for _ in range(3):
        x=random.randint(1,14)
        for y in range(random.randint(0,6),random.randint(8,16)):
            px(im,x,y,(214,92,30)); x=max(0,min(15,x+random.choice((-1,0,1))))
textura('tizne',tizne)
def tirador(arco):
    e=[c([4,0,2],[7,11,6]),c([9,0,10],[12,11,14]),c([4.4,11,5],[11.6,22,11]),c([5,22,5],[11,28.6,11]),brilla(c([6.2,25,4.8],[7.4,26.2,5.2],'b'),13),brilla(c([8.8,25,4.8],[10,26.2,5.2],'b'),13),
       c([4.4,18.6,-6],[7,21.2,6]),c([10.4,18.6,2],[13,21.2,14]),girado(c([9,18.6,1],[11.6,21.2,9]),'y',22.5,(10,20,9))]
    if arco: e+=[c([5,8,-8],[6.4,31,-6.8],'a'),girado(c([5,28,-8],[6.4,32,-6.8],'a'),'x',22.5,(5.7,29,-7)),c([5.5,9,-6.4],[5.9,30,-6],'h'),c([5.4,19.4,-13],[6.2,20.2,2],'a'),brilla(c([4.9,18.9,-15],[6.7,20.7,-12.6],'b'),15)]
    return e
rodillas=[c([4,0,3],[7,3,13]),c([9,0,3],[12,3,13]),c([4.4,3,7],[11.6,13,12]),girado(c([5,12.6,4],[11,18.6,10]),'x',-22.5,(8,13,8)),c([2.6,3,3],[4.8,12,9]),c([11.2,3,3],[13.4,12,9])]
monton=[c([1,0,2],[15,2,14]),c([4,2,4],[12,4,11]),c([5,3,5],[10,6,10])]
variantes('arquero',{'t':'tizne','a':'cuero','h':'hueso','b':'llama'},[tirador(1),tirador(0),rodillas,monton])

# --- 0.29.0: atrezo de la segunda mitad del tercer círculo -----------------------------------------
def mucosa(im):
    for x in range(16):
        for y in range(16):
            k=[0,6,11,6,0,-8,-15,-8][(y+(x//3%2)+(x//7))%8]+random.randint(-4,4); px(im,x,y,(134+k,58+k*.7,62+k*.7))
    for _ in range(5):
        x,y=random.randint(0,15),random.randint(0,15)
        for d in range(random.randint(3,6)): px(im,(x+d)%16,(y+d//2)%16,(92,28,46))
    for _ in range(6): px(im,random.randint(0,15),random.randint(0,15),(226,158,146))
textura('mucosa',mucosa)
bloque('mucosa',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/mucosa'}})
def tripa(im):
    for y in range(16):
        k=(20,30,24,8,-10,-30,-44,-20)[y%8]
        for x in range(16): px(im,x,y,(178+k+random.randint(-5,5),112+k+random.randint(-5,5),98+k+random.randint(-5,5)))
    for _ in range(4):
        x,y=random.randint(0,15),random.randint(0,15)
        for d in range(5): px(im,(x+d)%16,(y+(d%3==1))%16,(118,52,74))
textura('tripa',tripa)
bloque('tripa',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/tripa'}})
def muela(im):
    noise(im,0,0,16,16,(222,212,176),6)
    for x in(3,8,12):
        for y in range(random.randint(5,10),16): px(im,x,y,(200,182,134))
    for x in range(16):
        for y in range(14,16): px(im,x,y,(196,172,112))
textura('muela',muela)
bloque('muela',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/muela'}})
def bruñido(im):
    for y in range(16):
        for x in range(16):
            k=[0,-18,-6,14,46,62,30,6,-4,-12,-20,-8,10,24,2,-16][x]-y*2+(x*7+y*5)%5
            px(im,x,y,[max(0,min(255,v+k)) for v in(178,184,194)])
textura('campana_plata',bruñido)
# con la que se tapa una fuente
bloque('campana_plata',{'ambientocclusion':False,'textures':{'t':'nueveabismos:block/campana_plata','o':'minecraft:block/gold_block','particle':'nueveabismos:block/campana_plata'},
 'elements':[caras([.5,0,2],[15.5,1,14],'o'),caras([2,0,.5],[14,1,15.5],'o'),caras([1,1,3],[15,6,13],'t'),caras([3,1,1],[13,6,15],'t'),caras([2,6,3.6],[14,9,12.4],'t'),caras([3.6,6,2],[12.4,9,14],'t'),
  caras([3.6,9,5],[12.4,11,11],'t'),caras([5,9,3.6],[11,11,12.4],'t'),caras([5.4,11,5.4],[10.6,12,10.6],'t'),caras([7.2,12,7.2],[8.8,13,8.8],'o'),caras([6.4,13,6.4],[9.6,15,9.6],'o')]})
def liquido(c,burbuja,alfa):
    def f(im):
        for x in range(16):
            for y in range(16):
                k=int(12*math.sin((x+y*.6)*.8)+8*math.sin(y*.9))+random.randint(-4,4)
                im.putpixel((x,y),tuple(max(0,min(255,v+k)) for v in c)+(alfa,))
        for _ in range(4):
            x,y=random.randint(1,14),random.randint(1,14)
            for a,b in((-1,0),(1,0),(0,-1),(0,1)): im.putpixel((x+a,y+b),burbuja+(min(255,alfa+40),))
    return f
import math
def charca(nombre,alto,luz):
    todas={k:{'uv':[0,0,16,16],'texture':'#all','cullface':k} for k in('north','south','east','west','down')}; todas['up']={'uv':[0,0,16,16],'texture':'#all'}
    e={'from':[0,0,0],'to':[16,alto,16],'faces':todas}
    if luz: brilla(e,luz)
    bloque(nombre,{'render_type':'minecraft:translucent','textures':{'all':f'nueveabismos:block/{nombre}','particle':f'nueveabismos:block/{nombre}'},'elements':[e]})
textura('saliva',liquido((206,206,176),(244,246,226),150)); charca('saliva',16,0)
textura('acido',liquido((158,170,44),(226,232,120),205)); charca('acido',13,9)
def deshecho(im):
    noise(im,0,0,16,16,(170,128,104),8)
    for x in(1,4,5,9,12,13):
        for y in range(random.randint(3,9),16): px(im,x,y,(146,150,72))
    for _ in range(6): px(im,random.randint(0,15),random.randint(0,15),(120,44,44))
textura('deshecho',deshecho)
def carados(im):
    deshecho(im)
    for x in(4,5,10,11): px(im,x,5,(34,20,18)); px(im,x,6,(34,20,18))
    for y in range(9,14):
        for x in range(6,10): px(im,x,y,(52,16,20))
textura('deshecho_cara',carados)
textura('sayal',tela((92,82,60),6))
de_pie=[c([4.6,0,6],[7.6,11,10],'s'),c([8.4,0,6],[11.4,11,10],'s'),c([4.2,11,5.4],[11.8,22,10.6],'s'),c([4.8,22,5],[11.2,28.4,11],'t','f'),
    girado(c([1.6,12,6.6],[4.2,22,9.4]),'x',-45,(3,21,8)),girado(c([11.8,12,6.6],[14.4,22,9.4]),'x',-22.5,(13,21,8)),c([4,28,4.6],[8,29,8])]
al_muro=[c([2,0,9],[14,14,16]),c([4.4,8,6],[11.6,20,13],'s'),c([4.8,20,4],[11.2,26.4,10],'t','f'),girado(c([1,15,-3],[3.6,17.6,9]),'y',22.5,(2,16,8)),c([12.4,14,-4],[15,16.6,9]),c([1,20,11],[15,30,16])]
hundido=[c([3,-2,4],[13,3,12]),c([4.2,2,5.4],[11.8,10,10.6],'s'),girado(c([4.8,10,5],[11.2,16.4,11],'t','f'),'x',22.5,(8,10,8)),girado(c([1.4,4,6],[4,18,8.6]),'x',-22.5,(3,5,8)),girado(c([12,4,6],[14.6,17,8.6]),'x',22.5,(13,5,8))]
abrazados=[c([1,0,3],[8,9,12],'s'),c([8,0,5],[15,8,13],'s'),c([1.6,9,3],[7.6,15,9],'t','f'),c([8.6,8,5.6],[14.4,13.8,11.4],'t','f'),girado(c([2,5,1],[14,7.6,3.4]),'z',-22.5,(8,6,2)),c([4,0,-1],[12,2.4,4])]
variantes('digerido',{'t':'deshecho','f':'deshecho_cara','s':'sayal'},[de_pie,al_muro,hundido,abrazados])

# --- 0.34.0: atrezo del cuarto círculo -----------------------------------------------------------
ORO,OROC,OROS=(206,156,58),(250,216,120),(128,88,30)
def oronegro(im):
    noise(im,0,0,16,16,(34,30,32),5)
    for x in range(16): px(im,x,0,(58,50,46)); px(im,x,15,(18,16,18)); px(im,x,8,(20,18,20)); px(im,x,7,(50,44,42))
    # cuentas grabadas, con el oro metido en la talla
    for y0 in(2,10):
        x=1
        while x<14:
            t=random.randint(0,4)
            for y in range(4):
                if t==4: continue
                if t==0 or (t==1 and y in(0,3)) or (t==2 and y==1): px(im,x,y0+y,random.choice((ORO,OROS)))
                if t==1 and y in(1,2): px(im,x+1,y0+y,OROS)
                if t==3 and y==2: px(im,x,y0+y,ORO); px(im,x+1,y0+y,OROS)
            x+=random.choice((2,2,3))
textura('oronegro',oronegro)
bloque('oronegro',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/oronegro'}})
def calderilla(im):
    noise(im,0,0,16,16,(120,82,28),14)
    for _ in range(26):
        x,y=random.randint(0,14),random.randint(0,14); c=random.choice((ORO,OROC,(226,180,84),(176,124,44)))
        px(im,x,y,c); px(im,x+1,y,c); px(im,x,y+1,[k-46 for k in c]); px(im,x+1,y+1,[k-60 for k in c])
textura('calderilla',calderilla)
textura('oro_viejo',lambda im:noise(im,0,0,16,16,(188,140,52),14))
textura('hierro_viejo',lambda im:noise(im,0,0,16,16,(62,56,56),10))
textura('brocado',tela((70,24,58)))
textura('saco',tela((132,104,66)))
textura('frasco',lambda im:noise(im,0,0,16,16,(150,176,140),10))
def careta(im):
    noise(im,0,0,16,16,(214,166,70),10)
    for x in(4,5,10,11): px(im,x,6,(24,16,12)); px(im,x,7,(24,16,12))
    for x in range(5,11): px(im,x,11,(60,34,14))
    for i in range(16): px(im,i,3,(150,104,38)); px(im,i,14,(150,104,38))
textura('careta',careta)
def precio(im):
    noise(im,0,0,16,16,(222,208,168),5)
    for i in range(16): px(im,i,0,OROS); px(im,i,15,OROS); px(im,0,i,OROS); px(im,15,i,OROS)
    for y,w in((4,8),(7,10),(10,6)):
        for x in range(3,3+w):
            if random.random()<.8: px(im,x,y,(70,40,34))
    for x in range(2,14): px(im,x,8,(168,30,30))
textura('precio',precio)
def mena(im):
    noise(im,0,0,16,16,(46,40,42),9)
    for _ in range(9):
        x,y=random.randint(0,14),random.randint(0,14)
        px(im,x,y,OROC); px(im,x+1,y,ORO); px(im,x,y+1,OROS)
textura('mena',mena)
bloque('mena',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/mena'}})
def disco(x,y,z,r,t='o'): return c([x-r,y,z-r],[x+r,y+.8,z+r],t)
# montones, de un puñado a uno que llega a la cintura
monedas=[[c([3,0,4],[12,1.2,12],'m'),disco(3,.9,11,1.4),disco(12,.6,4,1.4),disco(8,1.2,8,1.6),disco(13,0,12,1.3)],
 [c([1,0,1],[15,2.4,15],'m'),c([3,2.4,3],[13,4.4,12],'m'),c([5,4.4,5],[10,6,10],'m'),disco(12,4.4,6,1.5),disco(4,2.4,13,1.5)],
 [c([0,0,0],[16,4,16],'m'),c([1.5,4,1],[14.5,8,14],'m'),c([4,8,3],[12,11,12],'m'),disco(8,11,7,1.8),girado(disco(13,8,12,1.8),'z',22.5,(13,8,12)),c([4,8,12],[5.6,13,13.6],'o'),c([3.2,13,11.2],[6.4,14.4,14.4],'o')],
 [c([0,0,0],[16,9,16],'m'),c([1,9,1],[15,14,15],'m'),c([3,14,3],[13,18,13],'m'),c([5,18,5],[11,21,10],'m'),disco(8,21,7,1.8),girado(c([11,16,5],[12,24,6.4],'o'),'z',-22.5,(11,16,5))]]
estampa('monedas',{'m':'calderilla','o':'oro_viejo'},monedas)
barras=lambda y0,y1:[c([x,y0,z],[x+1,y1,z+1],'h') for x in(1,5,9.5,14) for z in(1,14)]+[c([x,y0,z],[x+1,y1,z+1],'h') for x in(1,14) for z in(5,9.5)]
preso=[brilla(c([4.6,1.6,5],[11.4,9,12],'a'),4),brilla(c([5,8,3.6],[11,14.4,9.6],'k'),4),brilla(c([5.7,8.4,3.1],[10.3,13.4,3.7],'a','q'),9),c([2.6,3,3],[4.6,9,5],'a'),c([11.4,3,3],[13.4,9,5],'a')]
genero=[[c([0,0,3],[16,1.6,13],'s')]+[e for x,h in((1,8),(6,10.6),(11.2,7)) for e in [c([x,1.6,6],[x+4,1.6+h,10],'v'),c([x+.5,1.6+h,6.5],[x+3.5,2.8+h,9.5],'s'),brilla(c([x+.8,3+h*.35,5.6],[x+2,4.2+h*.35,6],'b'),8),brilla(c([x+2.4,3+h*.35,5.6],[x+3.4,4.2+h*.35,6],'b'),8)]],
 [c([.5,0,.5],[15.5,1.4,15.5],'h'),c([.5,16.6,.5],[15.5,18,15.5],'h'),c([6.6,18,6.6],[9.4,20,9.4],'h'),c([5,2,.2],[11,6,.7],'e')]+barras(1.4,16.6)+preso,
 [c([1,0,3],[9,8,12],'s'),c([2,8,4.4],[8,10.4,10.6],'s'),c([2.6,10.4,5],[7.4,11.2,10],'m'),c([8.4,0,6],[15,6,14],'s'),c([9.6,6,7.4],[14,7.2,12.6],'m'),disco(11,0,3.4,1.4,'o'),disco(5,0,1.6,1.4,'o')],
 [c([7.2,0,7.2],[8.8,20,8.8],'s'),c([5,0,5],[11,1.4,11],'s'),{'from':[2,12,6.6],'to':[14,22,7.2],'faces':{k:{'uv':[0,0,16,16],'texture':'#e'} for k in('north','south')}},disco(8,22,7.6,1.4,'o')]]
estampa('genero',{'s':'silla','v':'frasco','b':'llama','h':'hierro_viejo','a':'anima','k':'anima_capucha','q':'anima_cara','e':'precio','m':'calderilla','o':'oro_viejo'},genero)
# los que pujan: bien vestidos, con careta de oro
# un modelo no puede pasar de 32 de alto: con sombrero y paleta, hay que encogerlos
def bajar(e): return dict(e,**{k:[e[k][0],round(e[k][1]*.78,2),e[k][2]] for k in('from','to')})
asiento=[c([1.6,0,2],[14.4,9,14],'s'),c([1.6,9,12.4],[14.4,26,14.6],'s'),c([2.6,16,11.9],[13.4,24,12.4],'b')]
def postor(mano,gordo):
    g=2 if gordo else 0
    e=[c([3.6-g,9,4-g*.6],[12.4+g,20,12],'b'),c([3,9,-1],[7,12,5],'b'),c([9,9,-1],[13,12,5],'b'),c([3.4,0,-1.4],[6.6,9,1.8],'n'),c([9.4,0,-1.4],[12.6,9,1.8],'n'),
       c([2.8-g,18,4.4],[13.2+g,21,11.6],'n'),c([5,21,4.8],[11,27.6,10.8],'n','q'),c([3.6,27.6,3.4],[12.4,28.8,12],'n'),c([5,28.8,5],[11,34,10.6],'n'),c([4.8,28.8,4.8],[11.2,30,10.8],'o'),c([6.6,13,3-g*.6],[9.4,15.6,4-g*.6],'o')]
    if mano: e+=[c([12.4+g,18,5],[14.6+g,30,7.4],'b'),c([13+g,30,5.6],[14+g,35,6.6],'s'),c([10.6+g,35,5.8],[16.4+g,41,6.4],'e')]
    else: e+=[c([11.6+g,11,1],[14+g,18,8],'b'),c([7,12,0],[12,15,3],'m')]
    e.append(c([2-g,11,2],[4.2-g,18,8],'b')); return e
estampa('postor',{'b':'brocado','n':'cuero','q':'careta','s':'silla','o':'oro_viejo','m':'calderilla','e':'precio'},[[bajar(e) for e in v] for v in(asiento+postor(1,0),asiento+postor(0,1),asiento+postor(0,0),asiento)])
# vagoneta: cubeta de hierro sobre cuatro ruedas. Vacía, con mena, con monedas y con quien no pagó
cubeta=[c([2,3,0],[14,4.4,16],'h'),c([1,4.4,-1],[2.4,12,17],'h'),c([13.6,4.4,-1],[15,12,17],'h'),c([2.4,4.4,-1],[13.6,12,.4],'h'),c([2.4,4.4,15.6],[13.6,12,17],'h'),
  c([.4,11.4,-1.6],[2.6,12.8,17.6],'o'),c([13.4,11.4,-1.6],[15.6,12.8,17.6],'o'),c([2.6,11.4,-1.6],[13.4,12.8,.6],'o'),c([2.6,11.4,15.4],[13.4,12.8,17.6],'o'),c([7,5,-2.4],[9,8,-1],'o')]+[c([x,0,z],[x+1.4,4,z+4],'r') for x in(1.4,13.2) for z in(1.4,10.6)]
farolillo=[brilla(c([6.6,13,-1.4],[9.4,16.4,.8],'l'),14),c([6.2,16.4,-1.8],[9.8,17.2,1.2],'h')]
carga=lambda t:[c([2.4,9,.4],[13.6,12,15.6],t),c([4,12,2],[12,15,13],t),c([5.4,15,4],[10,17,10],t)]
estampa('vagoneta',{'h':'hierro_viejo','o':'oro_viejo','r':'silla','l':'llama','g':'mena','m':'calderilla','a':'anima','k':'anima_capucha','q':'anima_cara'},[cubeta+farolillo,cubeta+carga('g'),cubeta+carga('m'),
  cubeta+farolillo+[e for x,z,h in((3,2,0),(8.4,5,1.6),(4,10,.8)) for e in [c([x,6,z],[x+4.6,13+h,z+4.6],'a'),brilla(c([x+.4,13+h,z+.2],[x+4.2,17.4+h,z+4.2],'k'),4),brilla(c([x+.9,13.6+h,z-.3],[x+3.7,16.6+h,z+.3],'a','q'),8)]]])
# palanca: se ve de lejos por la argolla, que brilla mientras nadie ha tirado de ella
def palanca(tirada):
    a=-45 if tirada else 22.5; o=(8,5,8); l=2 if tirada else 15
    e=[c([3,0,3],[13,3,13],'h'),c([4.6,3,4],[6.2,8,12],'o'),c([9.8,3,4],[11.4,8,12],'o'),girado(c([7.2,3,7.2],[8.8,21,8.8],'h'),'x',a,o)]
    for q in([5,21,7.2],[11,22.6,8.8]),([5,26.4,7.2],[11,28,8.8]),([5,22.6,7.2],[6.6,26.4,8.8]),([9.4,22.6,7.2],[11,26.4,8.8]): e.append(brilla(girado(c(*q,'b' if not tirada else 'o'),'x',a,o),l))
    return e
for n,t in(('palanca',False),('palanca_tirada',True)):
    bloque(n,{'ambientocclusion':False,'textures':{'h':'nueveabismos:block/hierro_viejo','o':'nueveabismos:block/oro_viejo','b':'nueveabismos:block/llama','particle':'nueveabismos:block/hierro_viejo'},'elements':palanca(t)},False)
dump({'variants':{'tirada=false':{'model':'nueveabismos:block/palanca'},'tirada=true':{'model':'nueveabismos:block/palanca_tirada'}}},A+'blockstates/palanca.json')
# los que pican: encadenados por el tobillo
def minero(pico):
    e=[c([4.4,0,5],[7.2,10,9],'a'),c([8.8,0,7],[11.6,10,11],'a'),c([4,10,5],[12,20,10.6],'a'),brilla(c([5,20,3.6],[11,26.4,9.6],'k'),4),brilla(c([5.8,20.6,3.1],[10.2,25.4,3.7],'a','q'),9),c([3.8,0,4.4],[7.8,2,9.6],'h'),c([5,0,10],[6.4,1.2,16],'h')]
    if pico==0: e+=[c([2,18,3],[4.4,28,6],'a'),c([11.6,18,3],[14,28,6],'a'),girado(c([7.2,25,-2],[8.8,27,14],'s'),'x',22.5,(8,26,6)),c([7,22,-4],[9,31.6,-2],'h')]
    if pico==1: e+=[c([2,13,-2],[4.4,16,8],'a'),c([11.6,13,-2],[14,16,8],'a'),girado(c([7.2,11,-9],[8.8,13,5],'s'),'x',22.5,(8,12,0)),c([7,2,-10],[9,14,-8],'h')]
    if pico==2: e+=[c([3,14,-5],[5.4,16.6,8],'a'),c([10.6,14,-5],[13,16.6,8],'a')]
    return e
rendido=[c([3,0,5],[13,4,14],'a'),c([4,4,6],[12,10,13],'a'),brilla(c([5,8,2.6],[11,14,8.6],'k'),4),brilla(c([5.8,8.4,2.1],[10.2,13,2.7],'a','q'),6),c([1,0,0],[3,1.6,14],'s'),c([-1.6,0,-1],[5.6,1.8,1],'h')]
estampa('minero',{'a':'anima','k':'anima_capucha','q':'anima_cara','h':'hierro_viejo','s':'silla'},[minero(0),minero(1),minero(2),rendido])
# oro fundido: se ve de lejos y se atraviesa
textura('colada',liquido((236,158,44),(255,232,140),255)); charca('colada',14,15)

# --- 0.35.0: segunda mitad del cuarto círculo ----------------------------------------------------
def cajetines(im):
    noise(im,0,0,16,16,(40,34,34),4)
    for x0 in(0,8):
        for y0 in(0,4,8,12):
            d=random.randint(-6,10)
            for x in range(1,7):
                for y in range(1,4): px(im,x0+x,y0+y,[k+d for k in((86,68,44) if y<3 else (56,44,30))])
            px(im,x0+3,y0+2,OROC); px(im,x0+4,y0+2,ORO)
textura('cajetines',cajetines)
bloque('cajetines',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/cajetines'}})
def cara_real(n):
    """De perfil, con corona: la misma en todas las monedas."""
    im=Image.new('RGBA',(n,n)); noise(im,0,0,n,n,(150,110,44),8); k=n/16
    def zona(x0,y0,x1,y1,c):
        for x in range(int(x0*k),int(x1*k)):
            for y in range(int(y0*k),int(y1*k)): d=random.randint(-6,6); px(im,x,y,[v+d for v in c])
    for x in range(n):
        for y in range(n):
            r=math.hypot(x+.5-n/2,y+.5-n/2)/(n/2)
            if r>.96: px(im,x,y,(58,46,40))
            elif r>.86: px(im,x,y,OROC if (x//max(1,int(k*.6))+y//max(1,int(k*.6)))%2 else OROS)
    zona(5,5.6,10.6,11,OROC); zona(10.6,7.4,11.6,9,OROC); zona(6,11,9,13,OROC)
    zona(5,4,10.6,5.6,ORO)
    for x in(5,7.4,9.8): zona(x,2.8,x+.9,4,ORO)
    zona(8.6,6.8,9.8,7.6,(70,44,18)); zona(8.8,9.6,10.6,10.2,(70,44,18)); zona(5,6,6,10.4,OROS)
    return im
cara_real(16).save(A+'textures/block/cuno.png'); cara_real(64).save(A+'textures/block/cuno_grande.png')
lisa={k:{'uv':[0,0,16,16],'texture':'#h'} for k in('north','south','east','west','down')}
bloque('cuno',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/cuno'}})
# la prensa se dibuja siete veces mayor: la placa, con la cara por debajo, y el vástago
def plancha(im):
    noise(im,0,0,64,64,(70,64,66),7)
    for x in range(64):
        for y in(0,1,62,63,30): px(im,x,y,(38,34,36))
    for x in range(4,64,8):
        for y in(6,24,38,56): px(im,x,y,(156,120,56)); px(im,x+1,y,(110,82,38)); px(im,x,y+1,(110,82,38))
im=Image.new('RGBA',(64,64)); plancha(im); im.save(A+'textures/block/prensa.png')
def pieza_prensa(a,b,t):
    f={}
    for k in('north','south','east','west','up','down'):
        w=(b[0]-a[0]) if k in('north','south','up','down') else (b[2]-a[2]); h=(b[2]-a[2]) if k in('up','down') else (b[1]-a[1])
        f[k]={'uv':[0,0,min(16,w),min(16,h)],'texture':'#'+t}
    return {'from':a,'to':b,'faces':f}
placa=pieza_prensa([0,1,0],[16,6,16],'p'); sello=pieza_prensa([1,0,1],[15,1,15],'o'); sello['faces']['down']={'uv':[0,0,16,16],'texture':'#c'}
bloque('prensa',{'ambientocclusion':False,'textures':{'p':'nueveabismos:block/prensa','o':'nueveabismos:block/oro_viejo','c':'nueveabismos:block/cuno_grande','particle':'nueveabismos:block/prensa'},
 'elements':[placa,sello,pieza_prensa([4,6,4],[12,8,12],'o'),pieza_prensa([5.5,8,5.5],[10.5,24,10.5],'p'),pieza_prensa([5.5,24,5.5],[10.5,32,10.5],'p')]})
# recuerdos en su urna: cuatro postes de oro y, dentro, algo pequeño y con luz propia
textura('prado',lambda im:noise(im,0,0,16,16,(82,122,54),12)); textura('agua_quieta',lambda im:noise(im,0,0,16,16,(74,128,168),10)); textura('cal',lambda im:noise(im,0,0,16,16,(206,196,176),8))
urna=[c([1,0,1],[15,1.6,15],'o'),c([1,14.6,1],[15,16,15],'o'),c([6,16,6],[10,17.6,10],'o')]+[c([x,1.6,z],[x+1,14.6,z+1],'o') for x in(1,14) for z in(1,14)]
mini=lambda a,b,t,l=8:brilla(c(a,b,t),l)
figurita=lambda x,z,h:[mini([x,2.6,z],[x+1.6,2.6+h*.66,z+1.6],'s'),mini([x+.1,2.6+h*.66,z+.1],[x+1.5,2.6+h,z+1.5],'k')]
recuerdo=[urna+[mini([2,1.6,2],[14,2.6,14],'g'),mini([5,2.6,5.6],[11,7.4,11],'c'),girado(mini([3.6,7,5.2],[8.8,8.2,11.4],'s'),'z',22.5,(8,8.6,8)),girado(mini([7.2,7,5.2],[12.4,8.2,11.4],'s'),'z',-22.5,(8,8.6,8)),mini([6,4,5.3],[7.4,5.6,5.6],'l',15),mini([8.8,2.6,5.3],[10.2,5.6,5.6],'s'),mini([9.6,8,8.6],[10.8,11,9.8],'c')],
 urna+[mini([2,1.6,2],[14,2.6,14],'s'),mini([4.6,4,5.4],[11.4,5,10.6],'s'),mini([4.6,5,5.4],[5.2,8.4,10.6],'s'),mini([10.8,5,5.4],[11.4,7.4,10.6],'s'),mini([5.2,5,5.4],[10.8,6.6,6],'s'),mini([5.2,5,10],[10.8,6.6,10.6],'s'),mini([5.2,5,6],[10.8,6.2,10],'c'),mini([5.4,6.2,7],[7.2,7.4,9],'k'),mini([5,2.6,4.6],[5.8,4,11.4],'s'),mini([10.2,2.6,4.6],[11,4,11.4],'s'),mini([12,2.6,11.6],[13,6,12.6],'c'),mini([12.2,6,11.8],[12.8,7.2,12.4],'l',15)],
 urna+[mini([2,1.6,2],[8,2.6,14],'g'),mini([8,1.6,2],[14,2.2,14],'w',10)]+figurita(5.6,5,5.6)+figurita(8.6,7.6,3.4)+[mini([3,2.6,10.4],[4,7,11.4],'s'),mini([2,6.6,9.4],[5.4,9.8,12.4],'g')],
 urna+[mini([2,1.6,2],[14,2.6,14],'c'),mini([3.6,2.6,7.2],[4.8,11.6,8.8],'s'),mini([11.2,2.6,7.2],[12.4,11.6,8.8],'s'),mini([3,11.6,7],[13,12.8,9],'s'),mini([6.4,8.6,6.4],[9.6,11.4,9.6],'b'),mini([5.6,7,5.6],[10.4,8.6,10.4],'b'),mini([7.5,6,7.5],[8.5,7,8.5],'b')]+figurita(4.6,4,3.4)]
estampa('recuerdo',{'o':'oro_viejo','g':'prado','s':'silla','c':'cal','l':'llama','k':'saco','w':'agua_quieta','b':'campana'},recuerdo)

# --- 0.40.0: primera mitad del quinto círculo ---------------------------------------------------
def agua_negra(desvio=0):
    """Lisa, con vetas largas que casan por los cuatro lados."""
    im=Image.new('RGBA',(16,16))
    for x in range(16):
        for y in range(16):
            v=(y+desvio)%16; w=2*math.pi/16
            k=6*math.sin(w*(x*2+v))+5*math.sin(w*(v*3-x))+4*math.sin(w*(x*3+v*2)); b=1 if (x*7+v*11)%37==0 else 0
            px(im,x,y,(12+k*.5+b*20,24+k+b*34,28+k+b*34))
    return im
def lamina(nombre): bloque(nombre,{'textures':{'all':f'nueveabismos:block/{nombre}','particle':f'nueveabismos:block/{nombre}'},'elements':[{'from':[0,0,0],'to':[16,14,16],'faces':{k:dict({'uv':[0,0,16,16],'texture':'#all'},**({} if k=='up' else {'cullface':k})) for k in('up','north','south','east','west')}}]})
agua_negra().save(A+'textures/block/aguanegra.png'); lamina('aguanegra')
# la misma, corriendo tres puntos por tick hacia -Z: lo que avanza la barca
tira=Image.new('RGBA',(16,256))
for i in range(16): tira.paste(agua_negra(i*3),(0,i*16))
tira.save(A+'textures/block/corriente.png'); dump({'animation':{'frametime':1}},A+'textures/block/corriente.png.mcmeta'); lamina('corriente')
def matojo(c,punta,alto):
    def f(im):
        for x0 in range(1,15,2):
            x=x0; h=alto-random.randint(0,6) if alto<16 else 16
            for y in range(15,15-h,-1):
                if y<0: break
                px(im,x%16,y,[k+random.randint(-9,9) for k in c])
                if random.random()<.16: x+=random.choice((-1,1))
            if punta and h>9:
                for y in range(max(0,15-h),max(0,15-h)+4): px(im,x%16,y,punta)
    return f
textura('junco',matojo((66,70,44),(58,38,26),16)); textura('alga',matojo((44,66,52),None,16))
for k in('junco','alga'): bloque(k,{'parent':'minecraft:block/cross','render_type':'minecraft:cutout','textures':{'cross':f'nueveabismos:block/{k}'}})
textura('ahogado',pano((62,80,76),13)); textura('ahogado_piel',lambda im:noise(im,0,0,16,16,(92,112,100),10))
def ira(im):
    noise(im,0,0,16,16,(100,120,108),7)
    for x in(4,5,10,11): px(im,x,8,(214,52,34)); px(im,x,7,(40,30,30))
    noise(im,5,11,6,3,(34,16,18),4)
    for x in(6,8): px(im,x,11,(206,200,176))
textura('ahogado_cara',ira)
def cuerpo(x,z,agacha=0): return [c([x-3.4,0,z-2],[x-.4,10-agacha,z+2],'t'),c([x+.4,0,z-2],[x+3.4,10-agacha,z+2],'t'),c([x-4,10-agacha,z-2.6],[x+4,22-agacha,z+2.6],'t'),c([x-3,22-agacha,z-3],[x+3,28.4-agacha,z+3],'p','c')]
def garra(x,z,h,a=0,eje='z'): return [girado(c([x-1.2,-2,z-1.2],[x+1.2,h,z+1.2],'p'),eje,a,(x,0,z)),girado(c([x-1.8,h,z-1.4],[x+1.8,h+2.6,z+1.4],'p'),eje,a,(x,0,z))]+[girado(c([x+d,h+2.6,z-.5],[x+d+.8,h+5,z+.5],'p'),eje,a,(x,0,z)) for d in(-1.8,-.4,1)]
pelea=cuerpo(8,2)+[girado(e,'y',0) if False else e for e in [c([4.6,0,11],[7.6,9,15],'t'),c([8.4,0,11],[11.4,9,15],'t'),c([4,9,10.4],[12,21,15.6],'t'),c([5,21,10],[11,27.4,16],'p')]]+[c([2.4,17,3],[4.8,19.6,13],'p'),c([11.2,17,3],[13.6,19.6,13],'p'),c([4.8,18.6,4],[6.8,21,12],'p'),c([9.2,18.6,4],[11.2,21,12],'p'),brilla(c([5.8,24.4,16],[7,25.4,16.3],'r'),12),brilla(c([9,24.4,16],[10.2,25.4,16.3],'r'),12)]
punos=cuerpo(8,8)+[girado(c([1.6,19,6.6],[4,31,9.4],'p'),'z',22.5,(3,19,8)),girado(c([12,19,6.6],[14.4,31,9.4],'p'),'z',-22.5,(13,19,8)),brilla(c([5.8,25.2,4.6],[7,26.4,5],'r'),12),brilla(c([9,25.2,4.6],[10.2,26.4,5],'r'),12)]
manos=garra(4,4,8,-22.5)+garra(11,6,11)+garra(7,12,7,22.5,'x')+garra(13,13,5,22.5)
gritan=[c([3.6,-2,5],[12.4,6,11],'t'),girado(c([5,6,4.6],[11,12.6,10.6],'p','c'),'x',22.5,(8,6,8)),girado(c([.6,1,5],[3.2,13,7.6],'p'),'z',22.5,(2,2,6)),girado(c([12.8,1,5],[15.4,13,7.6],'p'),'x',-22.5,(14,2,6))]
textura('ascua',lambda im:noise(im,0,0,16,16,(224,60,36),12))
estampa('furioso',{'t':'ahogado','p':'ahogado_piel','c':'ahogado_cara','r':'ascua'},[pelea,punos,manos,gritan])

# --- 0.41.0: segunda mitad del quinto círculo ---------------------------------------------------
def agrietado(cual):
    """Sillares partidos, con una grieta que se ve de lejos: es lo que el Badajo echa abajo. No llega a los bordes, para que no haga rayas."""
    def f(im):
        noise(im,0,0,16,16,(74,74,82),6)
        for y in(0,8):
            for x in range(16): px(im,x,y,(44,44,50))
        for x,y0 in((5,1),(13,9)):
            for y in range(y0,y0+7): px(im,x,y,(44,44,50))
        ramas=(((2,2),(5,5),(7,9),(12,12)),((7,9),(4,13))),(((13,3),(9,6),(8,8),(3,10)),((8,8),(11,13))),(((4,4),(7,6),(9,5)),)
        for r in ramas[cual]:
            for (x0,y0),(x1,y1) in zip(r,r[1:]):
                n=max(abs(x1-x0),abs(y1-y0))
                for k in range(n+1):
                    x,y=round(x0+(x1-x0)*k/n),round(y0+(y1-y0)*k/n)
                    px(im,x,y+1,(30,26,30)); px(im,x,y,(238,164,74) if (x+y)%5 else (150,84,36))
    return f
for i in range(3): textura(f'agrietado_{i}',agrietado(i)); bloque(f'agrietado_{i}',{'parent':'minecraft:block/cube_all','textures':{'all':f'nueveabismos:block/agrietado_{i}'}},False)
bloque('agrietado',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/agrietado_0'}})
dump({'variants':{'':[{'model':f'nueveabismos:block/agrietado_{i}','x':a,'y':g} for i in range(3) for a in(0,180) for g in(0,90)]}},A+'blockstates/agrietado.json')
def manos_barro(cual):
    def f(im):
        noise(im,0,0,16,16,(54,46,44),6)
        for x0,y0,s in(((1,3,1),(9,7,-1)),((3,8,-1),(10,1,1)),((6,4,1),))[cual]:
            d=random.randint(-8,8); piel=[k+d for k in(112,126,116)]; som=[k-34 for k in piel]
            for x in range(5):
                for y in range(4): px(im,(x0+x)%16,(y0+3+y)%16,piel if y<3 else som)
            for i,h in enumerate((2,3,3,2)):
                for y in range(h): px(im,(x0+i+(1 if s<0 else 0))%16,(y0+2-y)%16,[k-i*5 for k in piel])
                px(im,(x0+i+(1 if s<0 else 0))%16,(y0+3)%16,som)
            for k in range(2): px(im,(x0+(5+k if s>0 else -1-k))%16,(y0+4-k)%16,piel)
            for y in range(7,10): px(im,(x0+2)%16,(y0+y)%16,som); px(im,(x0+3)%16,(y0+y)%16,som)
    return f
for i in range(3): textura(f'manos_{i}',manos_barro(i)); bloque(f'manos_{i}',{'parent':'minecraft:block/cube_all','textures':{'all':f'nueveabismos:block/manos_{i}'}},False)
dump({'variants':{'':[{'model':f'nueveabismos:block/manos_{i}'} for i in range(3)]}},A+'blockstates/manos.json')

# --- 0.47.0: primera mitad del sexto círculo ----------------------------------------------------
def rescoldo(im):
    """Rejilla de hierro sobre brasas."""
    noise(im,0,0,16,16,(150,50,20),26)
    for _ in range(16): px(im,random.randint(0,15),random.randint(0,15),(255,random.randint(150,205),70))
    for k in(0,5,10,15):
        for i in range(16):
            for x,y in((k,i),(i,k)): px(im,x,y,(40+random.randint(-5,5),35,37))
textura('rescoldo',rescoldo); bloque('rescoldo',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/rescoldo'}})
# la llama es la de siempre, sin nada debajo que se queme y sin dar luz de verdad: van y vienen muchas a la vez
def hoja_llama(a,z): return girado(brilla({'from':[0.8,0,8] if z else [8,0,.8],'to':[15.2,20,8] if z else [8,20,15.2],'shade':False,'faces':{k:{'uv':[0,0,16,16],'texture':'#t'} for k in(('north','south') if z else ('east','west'))}},15),'y',a)
bloque('llama',{'ambientocclusion':False,'render_type':'minecraft:cutout','textures':{'t':'minecraft:block/fire_0','u':'minecraft:block/fire_1','particle':'minecraft:block/fire_0'},'elements':[hoja_llama(45,True),hoja_llama(45,False)]})
def sello(im):
    noise(im,0,0,16,16,(40,44,54),5)
    for x in range(16):
        for y in range(16):
            r=math.hypot(x-7.5,y-7.5)
            if 6<=r<7.1 or (abs(x-7.5)<1 and 2<y<13) or (abs(y-5.5)<1 and 4<x<11): px(im,x,y,(116+random.randint(-14,14),222,218))
            elif 5<=r<8: px(im,x,y,(44,88,98))
textura('sello',sello); bloque('sello',{'textures':{'t':'nueveabismos:block/sello','particle':'nueveabismos:block/sello'},'elements':[brilla({'from':[0,0,0],'to':[16,16,16],'faces':{k:{'uv':[0,0,16,16],'texture':'#t','cullface':k} for k in('north','south','east','west','up','down')}},8)]})
def cera(chorros):
    def f(im):
        for x in range(16):
            for y in range(16): k=5*math.sin(x*math.pi/4)*math.cos(y*math.pi/8)+random.randint(-3,3); px(im,x,y,(214+k,194+k,150+k))
        for x,h in chorros:
            for y in range(h): px(im,x,y,(236,220,182)); px(im,(x+1)%16,y,(184,160,114))
            px(im,x,h,(246,234,204))
    return f
textura('ceron',cera(((2,9),(6,5),(10,12),(13,6)))); bloque('cera',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/ceron'}})
def blanda(im):
    for x in range(16):
        for y in range(16): k=10*math.sin((x+3*math.sin(y*math.pi/8))*math.pi/4)+random.randint(-3,3); px(im,x,y,(208+k,164+k,88+k))
textura('cerablanda',blanda); bloque('cerablanda',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/cerablanda'}})
textura('pabilo',lambda im:noise(im,0,0,16,16,(255,206,104),16)); textura('hollin',lambda im:noise(im,0,0,16,16,(48,42,40),8))
def cirio(x,z,g,h,arde=True): return [brilla(c([x-g,0,z-g],[x+g,h,z+g],'t'),5 if arde else 0),c([x-g-.7,0,z-g-.7],[x+g+.7,1.6,z+g+.7],'t'),c([x-g-.4,h-5,z-g-.4],[x-g+1.4,h-.6,z-g+1.4],'t'),c([x-.4,h,z-.4],[x+.4,h+1.4,z+.4],'h')]+([brilla(c([x-.9,h+1.4,z-.9],[x+.9,h+5,z+.9],'f'),15)] if arde else [])
derretido=[brilla(c([1,0,2],[15,1.6,14],'t'),4),brilla(c([3,1.6,4],[13,3.6,12],'t'),4)]+cirio(8,8,2.6,8)[:1]+cirio(8,8,2.6,8)[3:]+[c([4,3.6,5],[6,6,7],'t')]
estampa('cirio',{'t':'ceron','h':'hollin','f':'pabilo'},[cirio(8,8,3,24),cirio(4.6,5,2.2,20)+cirio(11.4,6.4,2,13)+cirio(7,11.8,1.8,8),derretido,cirio(8,8,2.8,17,False)])
textura('santo',lambda im:marmol(im)); textura('santo_manto',pano((104,98,104),10))
textura('sotana',pano((44,36,42),7)); textura('roble_negro',madera)
def santo(extra,cabeza=0):
    return [c([2,0,2],[14,3,14],'m'),c([3.6,3,4.6],[12.4,14,11.6],'n'),c([4.2,14,5],[11.8,23,11],'n'),c([3.4,20,5.4],[12.6,23.6,10.6],'n'),
      girado(c([5.4,23.4,5],[10.6,29.6,10.4],'s'),'x',cabeza,(8,23.4,8)),girado(c([4.8,25,6.4],[11.2,30.4,11],'n'),'x',cabeza,(8,23.4,8))]+extra
manga=lambda x,y0,y1,z0,z1:c([x,y0,z0],[x+2.4,y1,z1],'n')
tapada=santo([manga(2.6,18,21,3.4,8),manga(11,18,21,3.4,8),c([4.6,20,3],[7.8,28.4,5],'s'),c([8.2,20,3],[11.4,28.4,5],'s')],-22.5)
reza=santo([manga(3,15,18,3,8),manga(10.6,15,18,3,8),c([7,14,2],[9,20.4,4.6],'s')])
libro=santo([manga(2.8,14,17,3,8),manga(10.8,14,17,3,8),girado(c([4.6,15.4,1],[11.4,16.4,5.4],'m'),'x',22.5,(8,16,3)),girado(c([5,16.4,1.4],[11,16.8,5],'p'),'x',22.5,(8,16,3))])
senala=santo([manga(2.8,11,19.6,6,9.6),c([11,18,-3],[13.4,20.6,8],'n'),c([11.6,18.6,-6],[12.8,20,-3],'s')])
estampa('estatua',{'m':'santo','n':'santo_manto','s':'santo','p':'papel'},[tapada,reza,libro,senala])
cuerpo_p=[c([6,0,6],[10,6,10],'m'),c([2,6,2],[14,8,14],'m'),c([1,8,1],[15,16,2.6],'m'),c([1,8,2.6],[2.6,16,15],'m'),c([13.4,8,2.6],[15,16,15],'m'),c([3,15.6,-1.4],[13,17,2.6],'m'),c([4,17,-.8],[12,17.6,2.2],'p')]
predica=cuerpo_p+[c([4,8,5],[12,20,11],'t'),c([3.4,18,5.4],[12.6,22,10.6],'t'),c([5,22,5],[11,28.6,11],'t'),c([5.8,22.6,4.7],[10.2,27.4,5.1],'h'),girado(c([1,19,4],[3.6,29,7],'t'),'z',22.5,(3,19,6)),girado(c([12.4,19,4],[15,29,7],'t'),'z',-22.5,(13,19,6))]
atril=[c([4,0,4],[12,2,12],'m'),c([7,2,7],[9,13,9],'m'),girado(c([2.6,13,4],[13.4,14.4,12],'m'),'x',-22.5,(8,13,8)),girado(c([3.4,14.4,4.6],[12.6,15.2,11.4],'p'),'x',-22.5,(8,13,8))]
reclina=[c([2,0,2],[14,3,13],'m'),c([2,3,2],[14,12,4],'m'),c([1.4,12,.6],[14.6,13.2,5],'m'),c([3,3,7],[13,4.8,13],'t')]
estampa('pulpito',{'m':'roble_negro','t':'sotana','p':'papel','h':'hollin'},[cuerpo_p,predica,atril,reclina])

# --- 0.48.0: segunda mitad del sexto círculo ----------------------------------------------------
textura('nicho',lambda im:(noise(im,0,0,16,16,(92,88,86),8),[px(im,x,y,(62,59,58)) for y in(0,8) for x in range(16)]))
textura('hondon',lambda im:noise(im,0,0,16,16,(22,19,20),4)); textura('mortaja',pano((158,146,122),10))
# hay miles a la vez: solo las caras que se ven
def solo(e,*k): e['faces']={i:v for i,v in e['faces'].items() if i in k}; return e
def craneo(x,z,y=2,k=1): return [c([x-2*k,y,z-2*k],[x+2*k,y+3.4*k,z+2.4*k],'b'),c([x-1.4*k,y+.8*k,z-2.2*k],[x-.4*k,y+1.9*k,z-1.9*k],'h'),c([x+.4*k,y+.8*k,z-2.2*k],[x+1.4*k,y+1.9*k,z-1.9*k],'h')]
def hueco_n(dentro): return [solo(c([0,0,0],[16,2,13],'t'),'north','up'),solo(c([0,14,0],[16,16,13],'t'),'north','down'),solo(c([0,2,0],[2,14,13],'t'),'north','east'),solo(c([14,2,0],[16,14,13],'t'),'north','west'),solo(c([0,0,13],[16,16,16],'h'),'north'),solo(c([0,0,13],[16,16,16],'t'),'south')]+[solo(e,'north') if e['to'][2]-e['from'][2]<.5 else solo(e,'north','up','east','west') for e in dentro]
estampa('nicho',{'t':'nicho','h':'hondon','b':'hueso','m':'mortaja','f':'pabilo','w':'ceron'},[
 hueco_n(craneo(5,6)+craneo(10.6,5)+craneo(7.8,10)+craneo(7.6,7,5.4,.9)),
 hueco_n([c([4,2,2],[12,6,13],'m'),c([5,6,3],[11,8,12],'m'),c([5,2,.6],[7.6,7.4,2.4],'m'),c([8.4,2,.6],[11,7.4,2.4],'m'),c([3.7,4,5],[12.3,5,6],'b')]),
 hueco_n(craneo(5.4,7)+[c([10,2,5],[12.4,7,7.4],'w'),brilla(c([10.7,7,5.7],[11.7,9.6,6.7],'f'),15)]),
 hueco_n([girado(c([3,2,1.4],[12,12.6,2.6],'t'),'z',-22.5,(8,2,2)),c([4,2,6],[13,3,9],'b'),c([3,2,4],[5,3.4,5.4],'b')])])
def celosia(luz):
    def f(im):
        for x in range(16):
            for y in range(16):
                if (x+y)%4==0 or (x-y)%4==0: px(im,x,y,(58+random.randint(-6,6),41,30))
                elif luz and not (abs(x-7.5)<3 and y>3 or abs(x-7.5)<5 and y>9): px(im,x,y,(238,158+random.randint(-14,14),70))
                else: px(im,x,y,(13,9,10))
    return f
textura('celosia',celosia(False)); textura('celosia_luz',celosia(True)); textura('cortina_vino',pano((74,20,26),9))
def confeso(medio,lado,luz=False):
    v=c([5,9,1],[11,17,2.2],'t'); e=[c([-8,0,1],[24,2,16],'m'),c([-8,2,14],[24,27,16],'m')]
    e+=[c([x,2,1.4],[x+2,27,14],'m') for x in(-8,2.6,11.4,22)]+[c([-9,26,0],[25,29,16],'m'),c([-4,29,2],[20,30.6,15],'m'),c([6.8,30.6,7],[9.2,32,9],'m')]
    for x in(-6,13.4):
        e+=[c([x,2,2.4],[x+8.6,11,4],'m'),brilla(c([x,11,3],[x+8.6,21,3.8],lado),12 if luz else 0),c([x,21,2.4],[x+8.6,26,4],'m'),c([x+.4,4,-2.4],[x+8.2,5.4,2.4],'m'),c([x+.4,5.4,-2],[x+8.2,6.2,2],'v')]
    return e+medio
cortinas=[c([4.6,2,3],[7.8,26,4.4],'v'),c([8.2,2,3],[11.4,26,4.4],'v')]
estampa('confesionario',{'m':'roble_negro','t':'roble_negro','v':'cortina_vino','k':'celosia','l':'celosia_luz','h':'hondon'},[
 confeso(cortinas,'k'),confeso(cortinas,'l',True),
 confeso([c([4.6,2,3],[5.8,26,4.4],'v'),c([10.2,2,3],[11.4,26,4.4],'v'),c([4.6,2,12],[11.4,26,13.6],'h'),c([4.6,2,8],[11.4,9,12],'m')],'k'),
 [c([-8,0,1],[24,2,16],'m'),c([-8,2,14],[24,19,16],'m'),c([-8,2,1.4],[-6,22,14],'m'),c([2.6,2,1.4],[4.6,13,14],'m'),c([22,2,1.4],[24,16,14],'m'),girado(c([4,2,0],[6,24,2],'m'),'z',-45,(5,2,1)),girado(c([8,2,3],[17,3.4,10],'k'),'y',22.5),c([5,2,8],[11,6,13],'v')]])
def estano(im):
    for x in range(16):
        for y in range(16): k=(0,26,44,30,12,-8,-22,-34)[x%8]+random.randint(-5,5); px(im,x,y,(124+k,120+k,112+k))
textura('estano',estano)
def cano(x,z,r,y0,y1): return [c([x-r,y0,z-r*.6],[x+r,y1,z+r*.6],'t'),c([x-r*.6,y0,z-r],[x+r*.6,y1,z+r],'t')]
def boca_t(x): return [c([x-1.7,5,1.6],[x+1.7,8,3],'h'),c([x-2.2,8,1],[x+2.2,9.2,3.4],'t'),c([x-2.2,3.6,1.4],[x+2.2,5,3.4],'t')]
estampa('tubo',{'t':'estano','h':'hondon','b':'hueso','m':'roble_negro'},[
 cano(4,6,3.4,0,16)+cano(12,6,3.4,0,16)+[c([0,0,12],[16,16,16],'m')],
 cano(4,6,3.4,0,16)+cano(12,6,3.4,0,16)+boca_t(4)+boca_t(12)+[c([0,0,12],[16,16,16],'m')],
 cano(4,6,3.4,0,13)+cano(12,6,3.4,0,7)+[c([1.6,13,4],[6.4,13.4,8],'h'),c([9.6,7,4],[14.4,7.4,8],'h'),c([0,0,12],[16,3,16],'m')],
 [c([0,0,1],[16,3,16],'m'),c([0,3,12],[16,16,16],'m')]+craneo(4,6,3,1.3)+craneo(12,6,3,1.3)+[c([1,12,2],[15,14,12],'m')]])
def cenizo(im):
    noise(im,0,0,16,16,(112,106,104),12)
    for x0 in(4,11):
        x=x0
        for y in range(16):
            px(im,x%16,y,(66,58,58) if random.random()<.75 else (214,98,40)); x+=random.choice((-1,0,0,1))
textura('cenizo',cenizo); textura('cenizo_paño'.replace('ñ','n'),pano((86,80,80),9)); textura('jiron',pano((112,34,30),10))
rodillas=[c([3.6,0,2],[7.4,4,13],'n'),c([8.6,0,2],[12.4,4,13],'n'),c([3.4,4,5],[12.6,9,12],'n'),c([3.8,9,5.4],[12.2,17,11],'t'),c([2.6,15,5.8],[13.4,18.4,10.8],'t')]
yelmo_c=lambda y,z=5:[c([5.2,y,z],[10.8,y+6,z+5.6],'t'),c([5.6,y+2.8,z-.3],[10.4,y+3.7,z+.2],'h'),c([7.6,y+.6,z-.3],[8.4,y+5,z+.2],'h')]
espada=[c([7.4,0,-.4],[8.6,14,.4],'f'),c([4.6,14,-.8],[11.4,15.2,.8],'f'),c([7.4,15.2,-.5],[8.6,18.6,.5],'f')]
erguido=[c([4,0,5.4],[7.6,11,10.6],'n'),c([8.4,0,5.4],[12,11,10.6],'n'),c([3.4,10,5],[12.6,23,11],'n'),c([2.6,20,5.4],[13.4,24,10.6],'t')]
estampa('cruzado',{'t':'cenizo','n':'cenizo_pano','h':'hondon','f':'hierro_viejo','r':'jiron','p':'papel'},[
 rodillas+[x for x in(girado(e,'x',-22.5,(8,18,8)) for e in yelmo_c(17.6,4.4))]+espada+[c([3,13,.6],[5.8,16,7],'t'),c([10.2,13,.6],[13,16,7],'t'),c([5.6,14.6,-1],[10.4,17.4,1.4],'t')],
 rodillas+[girado(c([4.6,17.6,4],[11.4,24,10.6],'n'),'x',-22.5,(8,18,8)),c([6.8,12,.8],[9.2,18,3],'t'),c([3.2,12,2],[5.6,15,7],'n'),c([10.4,12,2],[12.8,15,7],'n')],
 erguido+yelmo_c(24)+[c([13.4,0,3.4],[14.8,32,4.8],'f'),c([13.8,17,4.8],[14.4,31,16],'r'),c([13.8,12,8],[14.4,17,12],'r'),c([11.4,15,3],[14,18,8],'t'),c([2.4,12,6],[4.8,22,10],'t')],
 erguido+[c([4.6,23.6,4.8],[11.4,31,11],'n'),c([5.6,24.4,4.4],[10.4,30,4.9],'t'),c([6.6,25,4.1],[9.4,28,4.5],'h'),c([2.6,15,1],[5,18,8],'n'),c([11,15,1],[13.4,18,8],'n'),girado(c([3.8,17,-.6],[12.2,18,5],'p'),'x',22.5,(8,17,3))]])

# --- 0.54.0: primera parte del séptimo círculo --------------------------------------------------
def hervida(fase):
    """Sangre espesa con ampollas que crecen y revientan; casa por los cuatro lados."""
    im=Image.new('RGBA',(16,16)); w=2*math.pi/16
    for x in range(16):
        for y in range(16):
            k=9*math.sin(w*(x+2*y)+fase*w*2)+7*math.sin(w*(2*x-y)-fase*w)+5*math.sin(w*3*y+fase*w*3); px(im,x,y,(124+k*1.7,16+k*.7,14+k*.5))
    for i,(cx,cy) in enumerate(((3,4),(11,2),(7,10),(14,12),(2,13))):
        r=((fase+i*3)%16)/5
        for x in range(16):
            for y in range(16):
                d=math.hypot(min(abs(x-cx),16-abs(x-cx)),min(abs(y-cy),16-abs(y-cy)))
                if r>.6 and abs(d-r)<.55: px(im,x,y,(188,54,32))
                elif d<r-.5: px(im,x,y,(150,28,20))
    return im
tira=Image.new('RGBA',(16,256))
for i in range(16): tira.paste(hervida(i),(0,i*16))
tira.save(A+'textures/block/hirviente.png'); dump({'animation':{'frametime':4,'interpolate':True}},A+'textures/block/hirviente.png.mcmeta'); lamina('hirviente')
def costra(grieta):
    def f(im):
        noise(im,0,0,16,16,(96,88,86),12)
        for _ in range(26): px(im,random.randint(0,15),random.randint(0,15),(146,138,134))
        for x0,y0,dx in((2,0,1),(12,0,-1),(0,9,1)):
            x,y=x0,y0
            for _ in range(20):
                px(im,x%16,y%16,grieta)
                if random.random()<.6: y+=1
                else: x+=dx
    return f
textura('costra',costra((52,42,42))); textura('costraviva',costra((255,132,40)))
for k in('costra','costraviva'): bloque(k,{'parent':'minecraft:block/cube_all','textures':{'all':f'nueveabismos:block/{k}'}})
def paves(campo,senal,cual):
    """Un escudo por cara, con su canto de hierro, su blasón y sus golpes, sobre tablas oscuras."""
    def f(im):
        noise(im,0,0,16,16,(44,33,27),6)
        for x in range(16):
            for y in range(16):
                m=7 if y<8 else 7-(y-8)*.8
                d=abs(x-7.5)
                if y<1 or d>m: continue
                if d>m-1.2 or y<2 or y>14: px(im,x,y,(112+random.randint(-14,14),108,104)); continue
                marca={0:d<1.2 or abs(y-6)<1.2,1:(x+y)%8<3,2:abs(d+y*.6-6)<1.5,3:x<8}[cual]
                k=random.randint(-9,9); px(im,x,y,tuple(v+k for v in (senal if marca else campo)))
        for _ in range(3):
            x,y=random.randint(4,11),random.randint(3,9)
            for i in range(3): px(im,x+i,y+i,(34,26,24))
    return f
for i,(a,b_) in enumerate((((122,34,30),(186,170,136)),((58,66,84),(160,140,92)),((150,136,104),(110,30,28)),((66,60,52),(134,48,34)))):
    textura(f'paves_{i}',paves(a,b_,i)); bloque(f'paves_{i}',{'parent':'minecraft:block/cube_all','textures':{'all':f'nueveabismos:block/paves_{i}'}},False)
bloque('paves',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/paves_0'}}); dump({'variants':{'':[{'model':f'nueveabismos:block/paves_{i}'} for i in range(4)]}},A+'blockstates/paves.json')
def corteza(cara_):
    def f(im):
        for x in range(16):
            v=random.randint(-10,10)
            for y in range(16): k=v+7*math.sin((x+1.6*math.sin(y*math.pi/8))*math.pi/2)+random.randint(-5,5); px(im,x,y,(88+k,70+k,60+k))
        if cara_:
            for x,y in((4,5),(5,5),(5,6),(10,5),(11,5),(10,6),(7,11),(8,11),(7,12),(8,12),(6,11),(9,11)): px(im,x,y,(24,15,14))
            for x,y0,y1 in((4,6,12),(11,6,14)):
                for y in range(y0,y1): px(im,x,y,(124,22,20))
            for x in range(4,12): px(im,x,3,(118,98,84))
    return f
for i in range(3): textura(f'corteza_{i}',corteza(i==2)); bloque(f'corteza_{i}',{'parent':'minecraft:block/cube_all','textures':{'all':f'nueveabismos:block/corteza_{i}'}},False)
bloque('corteza',{'parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/corteza_0'}}); dump({'variants':{'':[{'model':f'nueveabismos:block/corteza_{i}','weight':w} for i,w in((0,6),(1,6),(2,1))]}},A+'blockstates/corteza.json')
def rama(im):
    for x0,y0,dx,dy in((0,2,1,.5),(15,4,-1,.6),(0,12,1,-.4),(15,14,-1,-.3),(4,0,.35,1),(12,0,-.4,1),(8,15,.2,-1)):
        x,y=x0,y0
        for _ in range(16):
            i,j=int(x)%16,int(y)%16; px(im,i,j,(92+random.randint(-10,10),72,60)); px(im,(i+(1 if abs(dy)>abs(dx) else 0))%16,(j+(0 if abs(dy)>abs(dx) else 1))%16,(54,40,36))
            x+=dx; y+=dy
    for _ in range(9): px(im,random.randint(0,15),random.randint(0,15),(140,26,24))
textura('rama',rama); bloque('rama',{'render_type':'minecraft:cutout','parent':'minecraft:block/cube_all','textures':{'all':'nueveabismos:block/rama'}})
textura('corteza_lisa',lambda im:noise(im,0,0,16,16,(98,79,68),9)); textura('savia',lambda im:noise(im,0,0,16,16,(130,20,20),10))
def pavesa(x,y,z,g=0): return [girado(e,'z',g,(x,y,z)) for e in(c([x-5,y+7,z-.7],[x+5,y+20,z+.7],'e'),c([x-3.6,y+3,z-.6],[x+3.6,y+7,z+.6],'e'),c([x-1.6,y,z-.5],[x+1.6,y+3,z+.5],'e'),c([x-.7,y+4,z-1.2],[x+.7,y+19,z-.6],'f'),c([x-4,y+13,z-1.2],[x+4,y+14.4,z-.6],'f'),c([x-1.5,y+12.2,z-1.9],[x+1.5,y+15.2,z-1.1],'f'))]
def lanza(x,z,h,g,eje='z'): return [girado(c([x-.5,0,z-.5],[x+.5,h,z+.5],'m'),eje,g,(x,0,z)),girado(c([x-1,h,z-.4],[x+1,h+3.4,z+.4],'f'),eje,g,(x,0,z))]
estampa('panoplia',{'m':'roble_negro','e':'paves_0','f':'hierro_viejo','h':'hondon','b':'hueso','r':'jiron'},[
 pavesa(8,0,8)+[c([3,0,9],[13,2,12],'m')],
 lanza(8,8,27,0)+lanza(5,9,25,22.5)+lanza(11,7,24,-22.5)+lanza(8,5,25,22.5,'x')+[c([6,12,6],[10,14,10],'r'),c([9,16,7.6],[15,24,8.2],'r')],
 [c([7.3,0,7.3],[8.7,18,8.7],'m'),c([5,17,5],[11,23.4,11],'f'),c([5.4,20,4.6],[10.6,21,5.1],'h'),c([7.5,18,4.6],[8.5,22.6,5.1],'h'),c([5.4,15.6,5.4],[10.6,17,10.6],'b'),c([3,11,7.4],[13,12.2,8.6],'m'),c([4,3,7.6],[6.6,11,8.2],'r')],
 [girado(c([1,1,3],[11,2.4,14],'e'),'z',22.5,(6,0,8)),girado(c([9,0,2],[10.4,1.2,15],'f'),'y',22.5),girado(c([2,1.6,8],[15,2.8,9.2],'m'),'y',-22.5),c([10,0,10],[14,4,14],'f'),c([10.4,1.8,9.7],[13.6,2.6,10.1],'h')]])
raices_a=[girado(c([x,0,z],[x+2.4,3,z+4],'t'),'y',a) for x,z,a in((2,2,45),(11,3,-45),(3,10,-22.5),(10,10,22.5))]
rostro_a=lambda y,z:[c([5.6,y+3.4,z],[7.2,y+4.8,z+.3],'h'),c([8.8,y+3.4,z],[10.4,y+4.8,z+.3],'h'),c([6.9,y+.6,z],[9.1,y+2.4,z+.3],'h'),c([6,y-3,z],[6.6,y+3.4,z+.2],'s')]
dedos=lambda x,y,z:[girado(c([x+d,y,z],[x+d+.7,y+5,z+.7],'t'),'z',a,(x+d,y,z)) for d,a in((-1.2,22.5),(0,0),(1.2,-22.5))]
estampa('arbolado',{'t':'corteza_lisa','h':'hondon','s':'savia'},[
 raices_a+[c([5,0,5],[11,14,11],'t'),c([4.4,13,5],[11.6,17,11],'t'),c([5,17,5],[11,24,11],'t')]+rostro_a(18,4.8)+[girado(c([10.6,14,7],[13,26,9.4],'t'),'z',-22.5,(11,14,8)),girado(c([3,14,7],[5.4,26,9.4],'t'),'z',22.5,(5,14,8))]+dedos(16,25,8)+dedos(0,25,8),
 raices_a+[c([4.6,0,5],[11.4,8,12],'t'),girado(c([4.4,7,4],[11.6,15,10],'t'),'x',22.5,(8,8,8)),c([5,11,1.6],[11,17,7.4],'t'),c([3,6,1],[5.4,15,3.6],'t'),c([10.6,6,1],[13,15,3.6],'t'),c([6,12,1.2],[6.6,16,1.6],'s')]+dedos(8,17,5),
 raices_a+[c([5,0,5],[11,15,11],'t'),c([4.4,14,5],[11.6,17,11],'t'),c([5.2,17,5.4],[10.8,23,11],'t')]+rostro_a(17.6,11.1)+[c([2.4,6,6],[4.8,17,9],'t'),c([11.2,6,6],[13.6,17,9],'t')]+dedos(6,23,8)+dedos(10,23,8),
 raices_a+[c([4.6,0,4.6],[11.4,9,11.4],'t'),c([5.6,9,5.6],[8,13,8],'t'),c([8.6,9,8],[10.6,11,10.6],'t'),c([5.4,9,7.8],[10.6,9.4,10.8],'s'),girado(c([10,0,2],[13,3,15],'t'),'y',22.5)]+rostro_a(3.4,4.4)])

# --- 0.55.0: segunda parte del séptimo círculo --------------------------------------------------
def veta(im):
    """Madera recién cortada: anillos, una raja y lo que rezuma."""
    for x in range(16):
        for y in range(16):
            d=math.hypot(x-7.5,y-7.5)+.7*math.sin(math.atan2(y-7.5,x-7.5)*3); k=random.randint(-6,6)
            px(im,x,y,(134+k,104+k,80+k) if d%2.6<1.4 else (106+k,78+k,60+k))
    for i in range(9): px(im,8+i-(i//3),7-i//2,(74,20,20))
    for _ in range(12): x,y=random.randint(5,10),random.randint(5,10); px(im,x,y,(150,30,26))
textura('veta',veta); bloque('veta',{'parent':'minecraft:block/cube_column','textures':{'end':'nueveabismos:block/veta','side':'nueveabismos:block/corteza_0'}},{'axis=y':{'model':'nueveabismos:block/veta'},'axis=z':{'model':'nueveabismos:block/veta','x':90},'axis=x':{'model':'nueveabismos:block/veta','x':90,'y':90}})
textura('acero',lambda im:[noise(im,0,0,16,16,(138,140,144),8),noise(im,0,13,16,3,(196,198,200),8),noise(im,0,5,16,1,(94,90,92),6)])
textura('tosca',lambda im:[noise(im,0,0,16,16,(126,102,72),9)]+[noise(im,0,y,16,1,(98,76,54),6) for y in(3,8,12)])
# tajo con hacha, tronco encadenado, brazos cortados y muela de afilar
eslabones=lambda y,z0,z1:[c([4,y,z0],[12,y+1.4,z0+.8],'f'),c([4,y,z1-.8],[12,y+1.4,z1],'f'),c([3.4,y,z0],[4.2,y+1.4,z1],'f'),c([11.8,y,z0],[12.6,y+1.4,z1],'f')]
estampa('tajadera',{'t':'corteza_lisa','v':'veta','m':'roble_negro','f':'hierro_viejo','a':'acero','s':'savia','h':'hondon'},[
 [c([2,0,2],[14,9,14],'t'),c([2.4,9,2.4],[13.6,9.4,13.6],'v'),girado(c([7.2,8,7.2],[8.8,27,8.8],'m'),'z',22.5,(8,9,8)),girado(c([4,7.6,7.4],[11,13,8.6],'a'),'z',22.5,(8,9,8)),c([5,9.3,4],[9,9.6,8],'s'),c([13.9,2,6],[14.2,9,8],'s')],
 [c([5,0,5],[11,20,11],'t'),girado(c([10,13,7],[12,24,9],'t'),'z',-22.5,(11,13,8)),girado(c([4,13,7],[6,24,9],'t'),'z',22.5,(5,13,8))]+rostro_a(14,4.8)+[e for y in(3,7,11) for e in eslabones(y,4,12)]+[c([0,0,7],[2,3,9],'f'),c([14,0,7],[16,3,9],'f'),girado(c([1,2,7.5],[5,3.4,8.5],'f'),'z',45,(1,2,8)),girado(c([11,3,7.5],[15,4.4,8.5],'f'),'z',-45,(15,3,8))],
 [girado(c([1,0,3],[14,3,6],'t'),'y',22.5),girado(c([2,0,9],[15,3,12],'t'),'y',-22.5),girado(c([3,3,5],[13,5.6,8],'t'),'y',45),c([13,0,1],[15,4,3],'t'),c([1,.4,8],[1.6,2.6,11],'v'),c([4,0,1],[12,.3,14],'s')]+dedos(14,2,6)+dedos(3,3,10),
 [c([2,0,5],[4,11,7],'m'),c([12,0,5],[14,11,7],'m'),c([2,0,9],[4,11,11],'m'),c([12,0,9],[14,11,11],'m'),c([1,9,7.2],[15,10.4,8.8],'f'),c([6,3,2],[10,16,14],'a'),c([6.2,1.4,4.4],[9.8,17.6,11.6],'a'),c([15,7,7.4],[16,12,8.6],'m'),c([4,2,4],[12,3,12],'h')]])
# lo que queda después: cruz sin nombre, bulto amortajado, tabla en blanco y pala en la tierra
textura('terruno',lambda im:noise(im,0,0,16,16,(82,64,52),10))
estampa('fosal',{'m':'roble_negro','t':'terruno','p':'mortaja','f':'hierro_viejo','h':'hondon','r':'jiron','w':'tosca'},[
 [c([2,0,3],[14,2.4,13],'t'),c([7.2,0,7.2],[8.8,22,8.8],'m'),c([3,14,7.3],[13,15.8,8.7],'m'),c([5.4,20,5.4],[10.6,26,10.6],'f'),c([5.8,22.4,5],[10.2,23.4,5.5],'h')],
 [c([1,0,4],[13,4.4,12],'p'),c([13,0,5],[16,4,11],'p'),c([4,4.3,3.8],[5,4.8,12.2],'m'),c([9,4.3,3.8],[10,4.8,12.2],'m'),c([4,0,3.6],[5,4.8,4],'m'),c([9,0,3.6],[10,4.8,4],'m')],
 [c([3,0,4],[13,2,12],'t'),c([4,0,7.4],[5.4,14,8.6],'m'),c([10.6,0,7.4],[12,14,8.6],'m'),girado(c([1.6,8,6.6],[14.4,16,7.6],'w'),'z',0),c([2.4,11.6,6.4],[13.6,12,6.7],'m')],
 [c([1,0,2],[15,3,14],'t'),c([3,3,4],[13,6,12],'t'),c([5,6,6],[11,8,10],'t'),girado(c([7.3,5,7.3],[8.7,24,8.7],'m'),'x',22.5,(8,5,8)),girado(c([5.4,23.6,7.3],[10.6,25,8.7],'m'),'x',22.5,(8,5,8))]])
# sierra de dos: tres bloques de hoja, con los dientes hacia donde corta (+z) y un puño en cada punta
estampa('sierra',{'a':'acero','m':'roble_negro'},[
 [c([-14,7.4,5],[30,8.4,9.6],'a')]+[girado(c([-14+i*3.1,7.45,8.6],[-12+i*3.1,8.35,10.6],'a'),'y',45,(-13+i*3.1,8,9.6)) for i in range(15)]+[c([-16,3,5.6],[-14,14,7.6],'m'),c([30,3,5.6],[32,14,7.6],'m')]]*4)

# --- 0.56.0: tercera parte del séptimo círculo --------------------------------------------------
# gente de los dos bandos, con la misma ropa: ya no se distingue de quién era cada uno
textura('sobreveste',pano((150,134,112),11)); textura('malla',lambda im:[px(im,x,y,(96+k,98+k,104+k)) for x in range(16) for y in range(16) for k in ((14 if (x+y)%2 else -12)+random.randint(-5,5),)])
textura('barro_seco',lambda im:noise(im,0,0,16,16,(98,78,60),11)); textura('pelaje',lambda im:[noise(im,0,0,16,16,(74,62,58),8)]+[noise(im,x,3,1,10,(150,138,118),8) for x in(3,7,11)])
def soldado(ladea=0,brazos=(),yelmo=True,zancada=0):
    """Mira hacia -z. {ladea}: cuánto se vence hacia delante; {zancada}: lo que abre las piernas."""
    e=[girado(c([4.2,0,6.4],[7.4,11,9.8],'b'),'x',zancada,(6,10,8)),girado(c([8.6,0,6.4],[11.8,11,9.8],'b'),'x',-zancada,(10,10,8))]
    e+=[girado(k,'x',ladea,(8,10,8)) for k in(c([3.8,9,5.4],[12.2,22,10.6],'t'),c([3.4,8,5],[12.6,12,11],'t'),c([3.2,19.4,5.2],[12.8,22.6,10.8],'n'))]
    cab=[c([5.4,22.6,5.2],[10.6,28.4,10.6],'f' if yelmo else 'n'),c([5.8,25,4.9],[10.2,26,5.3],'h')]+([c([7.6,23,4.8],[8.4,27.8,5.2],'h')] if yelmo else [c([6.6,23.2,4.9],[9.4,24.4,5.3],'h')])
    return e+[girado(k,'x',ladea,(8,10,8)) for k in cab]+list(brazos)
huye=soldado(-22.5,[girado(c([1,13,1.5],[3.6,16,10],'n'),'x',22.5,(2,15,8)),girado(c([12.4,14,6],[15,17,15],'n'),'x',22.5,(14,15,8))],False,22.5)
carga_c=soldado(-22.5,[c([1.4,13,2],[4,16,9],'n'),girado(c([12.4,13,2],[15,16,10],'n'),'x',22.5,(14,15,8)),girado(c([-.6,13.4,-4],[.6,14.6,22],'m'),'x',-22.5,(0,14,8)),girado(c([2,8,11],[14,22,12.4],'r'),'x',-22.5,(8,10,8))],True,-22.5)
arquero=soldado(0,[girado(c([1.6,18,-3],[4.2,20.6,7],'n'),'x',22.5,(3,19,7)),c([11.8,18.4,3],[14.4,21,9],'n')]+[girado(k,'x',22.5,(3,19,7)) for k in(c([2.4,13,-4.4],[3.4,26,-3.4],'m'),c([2.4,25.4,-3.8],[3.4,30,-2.2],'m'),c([2.4,9,-3.8],[3.4,13.6,-2.2],'m'),c([2.6,19,-9],[3.2,19.6,8],'m'))]+[c([10.4,10,10.6],[13.4,21,12.6],'r')])
piquero=soldado(0,[c([12.6,12,3.4],[15,20,9],'n'),c([13.4,0,3],[14.6,32,4.2],'m'),c([1,12,3],[3.8,20,9],'n')]+pavesa(4.6,1,2.4))
estampa('batallador',{'t':'sobreveste','n':'malla','b':'barro_seco','f':'hierro_viejo','h':'hondon','m':'roble_negro','r':'jiron','e':'paves_0'},[huye,carga_c,arquero,piquero])
# lo que se lleva por delante a la gente: caballo suelto, caballo caído, carro volcado y barril de flechas
patas=lambda x,z,g:[girado(c([x,0,z],[x+2.4,13,z+2.6],'t'),'x',g,(x+1,12,z+1))]
caballo=patas(3.6,-3,-45)+patas(10,-1,-22.5)+patas(3.6,17,45)+patas(10,15,22.5)+[c([3,11,-4],[13,20,20],'t'),c([2.6,12,3],[13.4,20.6,14],'r'),girado(c([5,16,-11],[11,28,-3],'t'),'x',22.5,(8,18,-4)),girado(c([5.6,22,-15.6],[10.4,27,-5],'t'),'x',-22.5,(8,24,-6)),c([5.4,24.6,-10],[5.8,26,-8.4],'l'),c([10.2,24.6,-10],[10.6,26,-8.4],'l'),girado(c([7.2,17,-3],[8.8,29,1],'h'),'x',22.5,(8,18,-4)),girado(c([7,8,19],[9,19,21.4],'h'),'x',-22.5,(8,18,20))]
caido=[c([-3,0,3],[19,8,14],'t'),c([4,1,2.6],[13,8.6,14.4],'r'),girado(c([-12,0,5],[-2,5.6,11],'t'),'y',22.5,(-2,2,8)),c([-15,0,8.6],[-9,4.4,13],'t')]+[girado(c([x,1.4,-7],[x+2.2,3.8,4],'t'),'y',g,(x,2,4)) for x,g in((0,22.5),(4,-22.5),(13,22.5),(16.4,-22.5))]+[c([19,1,7],[28,2.4,9],'h')]
def rueda_c(x,y,z,r): return [k for g in(-45,0,45) for k in(girado(c([x-.8,y-r,z-1],[x+.8,y+r,z+1],'m'),'x',g,(x,y,z)),)]+[c([x-1.4,y-1.2,z-1.2],[x+1.4,y+1.2,z+1.2],'f'),c([x-.9,y-r,z-r*.7],[x+.9,y-r+1.4,z+r*.7],'m'),c([x-.9,y+r-1.4,z-r*.7],[x+.9,y+r,z+r*.7],'m'),c([x-.9,y-r*.7,z-r],[x+.9,y+r*.7,z-r+1.4],'m'),c([x-.9,y-r*.7,z+r-1.4],[x+.9,y+r*.7,z+r],'m')]
carro=[girado(k,'z',22.5,(0,2,8)) for k in(c([-6,2,-6],[22,3.6,22],'w'),c([-6,3.6,-6],[22,9,-4.6],'w'),c([-6,3.6,20.6],[22,9,22],'w'),c([20.6,3.6,-4.6],[22,9,20.6],'w'))]+rueda_c(24,8,1,7)+rueda_c(24,8,16,7)+[c([-10,0,2],[-4,4,8],'r'),c([-12,0,12],[-7,2,19],'w')]
barril=[c([3,0,3],[13,13,13],'w'),c([2.6,2,2.6],[13.4,3.4,13.4],'f'),c([2.6,9.6,2.6],[13.4,11,13.4],'f')]+[girado(c([x,8,z],[x+.8,22,z+.8],'m'),e,g,(x,10,z)) for x,z,e,g in((5,5,'x',0),(8,6,'z',22.5),(10,9,'x',22.5),(6,10,'z',-22.5),(8,9,'x',-22.5))]+[c([4.4,20,4.4],[6.4,24,6.4],'p'),c([7,21.4,7],[9,25,9],'p')]
estampa('montura',{'t':'pelaje','r':'jiron','h':'hondon','l':'pabilo','m':'roble_negro','f':'hierro_viejo','w':'tosca','p':'sobreveste'},[caballo,caido,carro,barril])

# --- 0.61.0: primera parte del octavo círculo ---------------------------------------------------
# telón de terciopelo, lona vista por detrás con su bastidor, y tablas pisadas
textura('telon',lambda im:[px(im,x,y,(118+k+random.randint(-4,4),18+k*.3,26+k*.3)) for x in range(16) for y in range(16) for k in (34*math.sin((x+.4)*math.pi/4)+(6 if (y+x//4)%16==3 else 0),)])
textura('lona',lambda im:[px(im,x,y,(172+k,156+k,126+k)) for x in range(16) for y in range(16) for k in ((-9 if (x+y)%2 else 4)+random.randint(-5,5)-(12 if y%8==7 else 0),)]+[noise(im,0,0,2,16,(104,76,50),8),noise(im,0,0,16,1,(92,66,44),8)])
for k in('telon','lona'): bloque(k,{'parent':'minecraft:block/cube_all','textures':{'all':f'nueveabismos:block/{k}'}})
textura('comico',lambda im:noise(im,0,0,16,16,(188,162,122),7)); textura('mascara',lambda im:noise(im,0,0,16,16,(226,218,202),5)); textura('casaca',pano((74,60,52),9)); textura('mandil',pano((112,72,44),8)); textura('luto',pano((34,32,38),6)); textura('grana',pano((132,26,32),12)); textura('soga_t',lambda im:[px(im,x,y,(176+k,146+k,96+k)) for x in range(16) for y in range(16) for k in ((14 if (x+y)%4<2 else -14)+random.randint(-4,4),)])
textura('candil_v',lambda im:noise(im,0,0,16,16,(255,214,130),12))
def careta(y,z,risa,k='w'):
    """Cara postiza hacia -z: dos ojos caídos y la boca, que ríe o llora."""
    e=[c([4.6,y,z],[11.4,y+7.6,z+.8],k),c([5.4,y-.8,z+.1],[10.6,y,z+.8],k),c([5.6,y+4.2,z-.12],[7.2,y+5.4,z+.2],'h'),c([8.8,y+4.2,z-.12],[10.4,y+5.4,z+.2],'h'),c([7.6,y+2.4,z-.5],[8.4,y+4.4,z+.2],k)]
    s=1 if risa else -1; m=y+1.3
    return e+[c([6.4,m-.35,z-.12],[9.6,m+.35,z+.2],'h'),c([5.5,m-.35+s*.6,z-.12],[6.4,m+.35+s*.6,z+.2],'h'),c([9.6,m-.35+s*.6,z-.12],[10.5,m+.35+s*.6,z+.2],'h')]
def comico(ropa,ancho=1,mandil=False,risa=True,brazo=0,velo=False,cara_=True):
    a=4*ancho; e=[c([6,0,6.6],[7.6,11,9],'p'),c([8.4,0,6.6],[10,11,9],'p'),c([4,0,4.4],[12,1,11.6],'m'),c([8-a,10,5.6],[8+a,22,10.4],ropa),c([7,22,7],[9,23.6,9],'p'),c([5.2,23.4,5.4],[10.8,30,10.8],'p')]
    for l in(-1,1): e.append(girado(c([8+l*(a+1.2)-1.1,12,6.8],[8+l*(a+1.2)+1.1,22,9],ropa),'x',brazo if l>0 else 0,(8,21,8)))
    if mandil: e+=[c([8-a+.8,6,5.1],[8+a-.8,18,5.6],'d'),girado(c([7.2,10,5],[8.8,23,5.5],'s'),'z',45,(8,16,5))]
    if velo: e+=[c([4.4,20,5.2],[11.6,31,11.8],'l'),c([3.6,4,5],[12.4,12,11],'l')]
    return e+(careta(22.8,4.3,risa) if cara_ else [])
TEX_C={'p':'comico','w':'mascara','h':'hondon','o':'casaca','d':'mandil','s':'soga_t','l':'luto','m':'roble_negro','g':'grana'}
estampa('comediante',TEX_C,[
 comico('o',.85,brazo=-22.5)+[c([4.2,28.6,5.2],[11.8,31.4,11.6],'o'),c([3.6,17,5],[12.4,23,11],'o')],
 comico('o',1.25,True,risa=False,brazo=-45),
 comico('l',1,risa=False,velo=True,brazo=22.5),
 comico('p',.9,cara_=False,brazo=-22.5)])
estampa('tramoya',{'t':'lona','s':'soga_t','m':'roble_negro','f':'hierro_viejo','v':'candil_v','w':'mascara','h':'hondon','w2':'grana'},[
 [c([3,0,3],[13,11,13],'t'),c([4,11,4],[12,13.4,12],'t'),c([6.6,13.4,6.6],[9.4,15,9.4],'s'),c([7.4,15,7.4],[8.6,32,8.6],'s'),c([2.7,4,2.7],[13.3,5.2,13.3],'s')],
 [c([1,0,5],[3,15,11],'m'),c([13,0,5],[15,15,11],'m'),c([3,8,5.6],[13,12.8,10.4],'s'),c([-1,9.6,7.2],[17,11.2,8.8],'f'),girado(c([-1.6,4,7.2],[-.4,16.8,8.8],'m'),'x',22.5,(-1,10.4,8)),girado(c([16.4,4,7.2],[17.6,16.8,8.8],'m'),'x',-22.5,(17,10.4,8)),c([1,0,3],[15,2,13],'m')],
 [c([2,0,6],[14,2,14],'m'),c([2.6,2,11],[13.4,9,12.4],'f'),c([2,2,7],[3.2,6,11],'f'),c([12.8,2,7],[14,6,11],'f')]+[brilla(c([x,2,7.6],[x+2,5.4,9.6],'v'),15) for x in(4,7,10)],
 [girado(k,'x',45,(8,3,8)) for k in careta(-1,5,True)]+[girado(k,'z',45,(4,3,8)) for k in careta(1,9,False)]+[c([1,0,3],[15,1.6,14],'w2'),girado(c([9,1.4,9],[15,2.6,15],'w'),'y',22.5)]])
butaca_=[c([1,0,3],[3,8,14],'m'),c([13,0,3],[15,8,14],'m'),c([3,4,3],[13,8,13],'g'),c([2,7,12],[14,21,14.6],'g'),c([1.6,20.6,11.8],[14.4,22.6,14.8],'m')]
def sentado(ropa,palmas,risa): return [c([4.4,8,5],[11.6,18,11],ropa),c([4.8,7.6,1],[7.2,10,8],'p'),c([8.8,7.6,1],[11.2,10,8],'p'),c([4.8,1,1],[7.2,8,3],'p'),c([8.8,1,1],[11.2,8,3],'p'),c([5.2,18.6,5.4],[10.8,25,10.8],'p')]+[girado(c([x,10,4],[x+2,18,6.4],ropa),'x',-45 if palmas else 0,(8,17,6)) for x in(2.6,11.4)]+careta(18,4.4,risa)
estampa('butaca',{'g':'grana','m':'roble_negro','p':'comico','w':'mascara','h':'hondon','o':'casaca','l':'luto'},[
 butaca_,butaca_+sentado('o',False,True),butaca_+sentado('l',True,False),
 [c([1,0,3],[3,8,14],'m'),c([13,0,3],[15,5,14],'m'),girado(c([3,4,3],[13,8,13],'g'),'z',22.5),girado(c([2,2,12],[14,16,14.6],'g'),'x',22.5,(8,3,13))]])
# caras para colgar: la que ríe, la que llora, la de los dos lados y una sin nada
pared=lambda k:[dict(e,**{'from':[e['from'][0]*1.7-5.6,e['from'][1]*1.7,14.6+(e['from'][2]-4)*.9],'to':[e['to'][0]*1.7-5.6,e['to'][1]*1.7,14.6+(e['to'][2]-4)*.9]}) for e in k]
estampa('careta',{'w':'mascara','g':'grana','h':'hondon','s':'soga_t'},[
 pared(careta(1.2,4.4,True)),pared(careta(1.2,4.4,False)),pared(careta(1.2,4.4,True,'g')),pared([c([4.6,1.2,4.4],[11.4,8.8,5.2],'w'),c([5.4,.4,4.5],[10.6,1.2,5.2],'w')])])

# --- 0.62.0: segunda parte del octavo círculo ---------------------------------------------------
# ropa colgada de una barra, lo que hay en una cocina y las sillas de una casa
textura('lino',pano((196,184,160),8)); textura('anil',pano((58,72,104),10)); textura('barro_c',lambda im:noise(im,0,0,16,16,(150,88,58),9))
barra=[c([0,28.4,7.2],[16,30,8.8],'m'),girado(c([5.4,26.4,7.6],[10.6,27.2,8.4],'m'),'z',0),c([7.6,27.2,7.6],[8.4,28.4,8.4],'f')]
def manga_c(x,t,g,largo=11): return girado(c([x-1.3,25-largo,6],[x+1.3,25,10],t),'z',g,(x,25,8))
estampa('percha',{'o':'casaca','n':'lino','a':'anil','g':'grana','l':'luto','m':'roble_negro','f':'hierro_viejo','s':'soga_t','d':'mandil'},[
 # el vestido de una mujer, con su delantal
 barra+[c([4.4,16,5.8],[11.6,26,10.2],'a'),c([3.2,9,5],[12.8,16,11],'a'),c([2.2,2,4.2],[13.8,9,11.8],'a'),c([4.6,4,3.8],[11.4,17,4.4],'n'),c([4.2,15.4,5.4],[11.8,16.8,10.6],'s'),manga_c(3.4,'a',-22.5),manga_c(12.6,'a',22.5)],
 # jubón con capa corta
 barra+[c([4,13,5.6],[12,26,10.4],'g'),c([3.4,11,5.2],[12.6,13,10.8],'l'),c([3,8,9.6],[13,26.4,11.4],'o'),c([7.6,14,5.2],[8.4,25,5.7],'s'),manga_c(2.8,'g',-22.5),manga_c(13.2,'g',22.5)],
 # capote de invierno, con el cuello de piel
 barra+[c([3.4,4,5],[12.6,25,11],'o'),c([3,23,4.4],[13,26.6,11.6],'d'),c([7.4,5,4.6],[8.6,23,5.1],'d'),manga_c(2.4,'o',-22.5,14),manga_c(13.6,'o',22.5,14)],
 # un hábito con la capucha echada: parece que hay alguien
 barra+[c([4,1,5],[12,24,11],'l'),c([3.2,1,4.4],[12.8,5,11.6],'l'),c([4.4,22,4.6],[11.6,28,11],'l'),c([5.6,22.6,4.4],[10.4,26.4,4.7],'l'),c([4,13,4.7],[12,14.2,11.3],'s'),manga_c(3,'l',0,13),manga_c(13,'l',0,13)]])
estampa('ajuar',{'b':'barro_c','f':'hierro_viejo','m':'roble_negro','n':'lino','a':'anil','s':'soga_t','p':'comico','h':'hondon'},[
 # puchero en sus trébedes, con el cazo dentro
 [c([3,3,3],[13,11,13],'f'),c([2.2,11,2.2],[13.8,12.6,13.8],'f'),c([4,12.2,4],[12,12.8,12],'h'),c([3,0,3],[4.4,3,4.4],'f'),c([11.6,0,3],[13,3,4.4],'f'),c([3,0,11.6],[4.4,3,13],'f'),c([11.6,0,11.6],[13,3,13],'f'),girado(c([9,11,7],[10.2,20,8.2],'m'),'z',-22.5,(9.6,12,7.6))],
 # un plato con su cuchara y un pan
 [c([4,0,5],[12,.8,13],'b'),c([3.4,.8,4.4],[12.6,1.6,13.6],'b'),c([5,1.3,6],[11,1.8,12],'h'),girado(c([13.4,0,5],[14.4,.6,13],'m'),'y',22.5,(14,0,9)),c([2,0,.6],[8,3,4],'p'),c([3,3,1],[7,3.8,3.6],'p')],
 # jarra y dos vasos
 [c([5,0,5],[11,8,11],'b'),c([6,8,6],[10,11,10],'b'),c([5.4,11,5.4],[10.6,12,10.6],'b'),c([11,3,7.2],[13.4,4.2,8.8],'b'),c([12.6,4.2,7.2],[13.6,8,8.8],'b'),c([10,8,7.2],[13.6,9.2,8.8],'b'),c([1,0,2],[4,4,5],'m'),c([1.4,0,11],[4.4,4,14],'m')],
 # la cesta de la labor
 [c([2,0,3],[14,6,13],'s'),c([1.4,6,2.4],[14.6,7.4,13.6],'s'),c([3,6.6,4],[13,9,12],'a'),girado(c([5,8,3],[14,10,9],'n'),'y',22.5),c([2,2,1],[10,7,2.6],'n'),girado(c([10,8,8],[10.5,16,8.5],'f'),'z',22.5,(10,9,8))]])
silla_=[c([2.6,0,3],[4.4,8,4.8],'m'),c([11.6,0,3],[13.4,8,4.8],'m'),c([2.6,0,12],[4.4,23,13.8],'m'),c([11.6,0,12],[13.4,23,13.8],'m'),c([2.2,8,2.6],[13.8,9.6,14],'e'),c([4.4,13,12.4],[11.6,15.4,13.4],'m'),c([4.4,18,12.4],[11.6,21.4,13.4],'m')]
estampa('silla',{'e':'silla','m':'roble_negro','a':'anil','n':'lino','g':'grana'},[
 silla_,
 # con una toquilla en el respaldo
 silla_+[c([3.4,12,11.4],[12.6,22.6,12.2],'a'),c([3.4,21.6,11.4],[12.6,23.6,14.8],'a'),c([3.4,10,14],[12.6,22.6,14.8],'a')],
 # de niño
 [dict(k,**{'from':[4+k['from'][0]*.5,k['from'][1]*.62,4+k['from'][2]*.5],'to':[4+k['to'][0]*.5,k['to'][1]*.62,4+k['to'][2]*.5]}) for k in silla_],
 # caída de espaldas
 [c([2.6,3,3],[4.4,4.8,11],'m'),c([11.6,3,3],[13.4,4.8,11],'m'),c([2.6,0,3],[4.4,1.8,23],'m'),c([11.6,0,3],[13.4,1.8,23],'m'),c([2.2,0,10],[13.8,11.4,11.6],'e'),c([4.4,.4,15],[11.6,1.4,17.4],'m'),c([4.4,.4,19],[11.6,1.4,22],'m')]])

# --- 0.63.0: tercera parte del octavo círculo ---------------------------------------------------
# lo de los músicos: atril con su partitura, contrabajo en su pica, timbal y serpentón apoyado en una silla
textura('barniz',lambda im:[px(im,x,y,(136+k,72+k,34+k*.6)) for x in range(16) for y in range(16) for k in (12*math.sin(y*.9+x*.35)+random.randint(-7,7),)])
textura('pauta',lambda im:[noise(im,0,0,16,16,(220,208,178),6)]+[px(im,x,y,(60,50,44)) for y in range(2,15,4) for x in range(1,15) if random.random()<.85]+[px(im,x,y+random.randint(-1,1),(30,24,24)) for y in range(2,15,4) for x in range(2,14,3)])
hoja_=lambda x0,x1:girado(c([x0,16,5],[x1,24,5.6],'p'),'x',-22.5,(8,16,6))
bajo_=[c([7.4,0,7.4],[8.6,3,8.6],'f'),c([2.6,3,5.6],[13.4,10,10.4],'b'),c([3.6,2,6],[12.4,3,10],'b'),c([4.4,10,5.8],[11.6,13,10.2],'b'),c([3.4,13,5.6],[12.6,18.4,10.4],'b'),c([5,18.4,6],[11,19.6,10],'b'),
 c([7,18,4.8],[9,30,6.4],'m'),c([6.6,30,4.6],[9.4,32,6.8],'b'),c([5.4,28.6,5.2],[10.6,29.4,6],'m'),c([6,10,4.6],[10,11,5.6],'m'),c([5,8,5.4],[5.8,12.6,5.7],'h'),c([10.2,8,5.4],[11,12.6,5.7],'h'),c([7.3,4,4.7],[7.6,30,5],'s'),c([8.4,4,4.7],[8.7,30,5],'s')]
timbal_=[c([2,6,2],[14,12,14],'o'),c([3.4,3.6,3.4],[12.6,6,12.6],'o'),c([1.4,12,1.4],[14.6,13.4,14.6],'f'),c([2,13.4,2],[14,13.9,14],'l')]+[girado(c([x-.6,0,z-.6],[x+.6,7,z+.6],'f'),'z',g,(x,5,z)) for x,z,g in((3.4,3.4,-22.5),(12.6,3.4,22.5),(3.4,12.6,-22.5),(12.6,12.6,22.5))]+[girado(c([3,14,7],[13,14.8,7.8],'m'),'y',22.5),c([11.6,13.9,8.4],[13.6,15.6,10.4],'l')]
serpe=[c([3,9.6,6],[5,20,8],'o'),c([5,18,6],[11,20,8],'o'),c([9.4,13,6],[11.4,18,8],'o'),c([5.4,12.4,6],[11.4,14.4,8],'o'),c([10.6,20,5.6],[12.6,26,7.6],'o'),c([9.4,26,4.4],[14,28.6,9],'o'),c([10.2,28,5.2],[13.2,28.8,8.2],'h')]
estampa('instrumento',{'b':'barniz','p':'pauta','m':'roble_negro','f':'hierro_viejo','h':'hondon','s':'soga_t','o':'oro_viejo','l':'lino','e':'silla'},[
 [c([7.4,1,7.4],[8.6,17,8.6],'f'),c([3,0,7.2],[13,1,8.8],'f'),c([7.2,0,3],[8.8,1,13],'f'),girado(c([1.6,15,5.6],[14.4,24.6,6.2],'m'),'x',-22.5,(8,16,6)),hoja_(2.2,7.8),hoja_(8.2,13.8)],
 bajo_,timbal_,silla_+serpe])

# --- 0.69.0: primera parte del noveno círculo ---------------------------------------------------
def vetas(im,c,cuantas,largo=14):
    """Rayas finas que se bifurcan, sin tocar los bordes para que no se repitan a la vista."""
    for _ in range(cuantas):
        x,y=random.randint(3,12),random.randint(2,7); dx=random.choice((-1,1))
        for _ in range(largo):
            if not(1<=x<=14 and 1<=y<=14): break
            px(im,x,y,c); y+=random.random()<.7; x+=dx if random.random()<.55 else 0
def helada(c,v,raya=None,cuantas=0):
    def f(im):
        for x in range(16):
            for y in range(16): k=5*math.sin((x*.4+y*.8)*math.pi/8*2)+random.randint(-v,v); px(im,x,y,[q+k for q in c])
        if raya: vetas(im,raya,cuantas)
    return f
def claro_(alfa,c,raya,cuantas):
    def f(im):
        noise(im,0,0,16,16,c,4,alfa)
        for _ in range(cuantas):
            x,y=random.randint(2,12),random.randint(2,12)
            for k in range(random.randint(2,5)):
                if x+k<15 and 0<y-k//2: im.putpixel((x+k,y-k//2),raya+(min(255,alfa+70),))
    return f
textura('hielo_negro',helada((30,42,58),4,(56,76,96),1)); textura('escarcha',helada((190,206,216),6)); textura('hielo_firme',helada((104,146,170),6,(172,208,222),2))
# cada bloque sale vuelto de una manera, para que las vetas no hagan dibujo
def vueltas(k): return {'':[{'model':f'nueveabismos:block/{k}','x':x_,'y':y_} for x_ in(0,180) for y_ in(0,90,180,270)]}
for k in('hielo_negro','escarcha','hielo_firme'): bloque(k,{'parent':'minecraft:block/cube_all','textures':{'all':f'nueveabismos:block/{k}'}},vueltas(k))
textura('hielo_claro',claro_(84,(150,200,220),(226,244,250),3)); textura('hielo_fino',claro_(120,(70,104,128),(150,186,204),2))
def quebrado(im):
    claro_(150,(86,120,144),(170,204,218),1)(im)
    for p in(((8,8),(2,1)),((8,8),(14,3)),((8,8),(13,14)),((8,8),(3,13)),((5,5),(1,7)),((11,11),(9,15))):
        (x0,y0),(x1,y1)=p; n_=max(abs(x1-x0),abs(y1-y0))
        for k in range(n_+1): im.putpixel((round(x0+(x1-x0)*k/n_),round(y0+(y1-y0)*k/n_)),(236,248,255,255))
textura('hielo_quebrado',quebrado)
for k in('hielo_claro','hielo_fino','hielo_quebrado'): charca(k,16,0)
# gente del hielo: piel azulada, pelo con escarcha, ropa tiesa
textura('aterido',lambda im:noise(im,0,0,16,16,(146,172,188),6)); textura('ropa_helada',pano((82,100,122),9)); textura('pelo_helado',lambda im:[px(im,x,y,(176+k,192+k,202+k)) for x in range(16) for y in range(16) for k in ((14 if x%3 else -26)+random.randint(-6,6),)])
textura('mella',lambda im:noise(im,0,0,16,16,(24,34,48),4))
TEX_H={'p':'aterido','t':'ropa_helada','l':'pelo_helado','h':'mella','i':'hielo_firme','e':'escarcha','m':'roble_negro','f':'hierro_viejo','r':'jiron'}
# tumbados bajo el hielo, de cara a quien pasa por encima (la cabeza hacia -z)
def tendido(boca,ropa='t',pelo=False,manos=True,gira=0):
    e=[c([5,8,-1],[11,13.4,5],'p'),c([6,13.2,1.4],[7.4,13.7,2.4],'h'),c([8.6,13.2,1.4],[10,13.7,2.4],'h'),c([7.6,13.2,2.2],[8.4,14.1,3.6],'p'),c([7-boca*.3,13.2,3.9],[9+boca*.3,13.6,4.3+boca],'h'),c([6.6,8,5],[9.4,11,6.4],'p'),c([3.6,6,6.4],[12.4,11.4,17],ropa),c([4,6,17],[7.4,9.6,29],ropa),c([8.6,6,17],[12,9.6,29],ropa),c([4.6,7.4,-2.2],[11.4,12.6,-.8],'l')]
    if pelo: e+=[c([2,8,-5],[14,9.4,3],'l'),c([.6,8.4,-3],[3,9,5],'l'),c([13,8.4,-2],[15.4,9,6],'l')]
    for l in(-1,1):
        x=8+l*6
        if manos: e+=[girado(c([x-1.2,9,5],[x+1.2,11,12],ropa),'x',-22.5 if l<0 else -45,(x,10,12)),c([x-1.5,14.6,2.6 if l<0 else 5],[x+1.5,15.6,6 if l<0 else 8.4],'p')]+[c([x-1.5+q*1.1,14.8,1 if l<0 else 3.4],[x-.7+q*1.1,15.5,2.6 if l<0 else 5],'p') for q in range(3)]
        else: e+=[c([x-1.2,7,7],[x+1.2,9.6,17],ropa),c([x-1.2,7,17],[x+1.2,9,19.6],'p')]
    return [girado(k,'y',gira) if gira and 'rotation' not in k else k for k in e]
estampa('yacente',TEX_H,[tendido(1.6),tendido(0,manos=False),tendido(.6,'r',True),
 # uno vuelto de espaldas, que no quiere que lo vean
 [c([5,7,-1],[11,12.6,5],'l'),c([3.6,6,5],[12.4,11.8,17],'t'),c([4,6,17],[7.4,9.6,29],'t'),c([8.6,6,17],[12,9.6,29],'t'),girado(c([1,8,-2],[3.4,10,9],'t'),'y',22.5,(3,9,8)),girado(c([12.6,8,-2],[15,10,9],'t'),'y',-22.5,(13,9,8))]])
cabeza_h=lambda y,boca=0:[c([5,y,5],[11,y+6.4,11],'p'),c([4.6,y+4.2,4.8],[11.4,y+7,11.6],'l'),c([4.7,y+1,7.4],[5.2,y+5,11.4],'l'),c([10.8,y+1,7.4],[11.3,y+5,11.4],'l'),c([6,y+2.8,4.7],[7.4,y+3.6,5.1],'h'),c([8.6,y+2.8,4.7],[10,y+3.6,5.1],'h'),c([7.6,y+1.8,4.4],[8.4,y+3.4,5.1],'p'),c([6.8,y+.7,4.7],[9.2,y+1.2+boca,5.1],'h')]
collar=[c([2,0,2],[14,1.4,14],'i'),girado(c([1,0,5],[4,2.6,11],'e'),'y',22.5),girado(c([12,0,4],[15,2.2,10],'e'),'y',-22.5),c([5.6,0,5.6],[10.4,2,10.4],'p')]
def mano(x,z,h,g=0): return [girado(k,'z',g,(x,0,z)) for k in [c([x-1.3,0,z-1.3],[x+1.3,h,z+1.3],'t'),c([x-1.8,h,z-1],[x+1.8,h+3.4,z+1],'p'),c([x-2.8,h+1,z-.7],[x-1.8,h+3.6,z+.7],'p')]+[c([x-1.7+q*1.25,h+3.4,z-.5],[x-.8+q*1.25,h+6-abs(q-1)*.6,z+.5],'p') for q in range(3)]]
estampa('helado',TEX_H,[
 # hasta el cuello; de cabeza, con las piernas al aire; dos manos que asoman; y uno de rodillas, entero, con la cara tapada
 collar+cabeza_h(1.8,.4)+[c([6,1,4.4],[10,2.6,5.4],'l')],
 collar[:3]+[girado(k,'x',g,(8,0,8)) for x,g in((4.8,-22.5),(8.4,22.5)) for k in(c([x,0,6.4],[x+2.8,15,9.6],'t'),c([x,15,5],[x+2.8,17.4,10],'m'))],
 collar[:3]+mano(4.6,6,5,22.5)+mano(11,10,8,-22.5),
 [c([4.4,0,6],[7.4,4,15],'t'),c([8.6,0,6],[11.6,4,15],'t'),girado(c([3.8,3,6],[12.2,15,11.4],'t'),'x',-22.5,(8,4,9)),c([5.2,13,1.6],[10.8,18.6,7.2],'l'),girado(c([2.4,9,1],[5,17,3.4],'t'),'z',-22.5,(4,10,2)),girado(c([11,9,1],[13.6,17,3.4],'t'),'z',22.5,(12,10,2)),c([5,14,.6],[11,18,2],'p'),c([3.4,14.4,6.4],[12.6,16,12],'e'),c([1,0,3],[15,1,16],'e')]])
# los que echaron a correr: mirando atrás, tirando el pendón, tapándose y ya en el suelo; con su costra de nieve
nieve_h=lambda *k:[c(*q,'e') for q in k]
estampa('desertor',{'t':'ropa_helada','n':'malla','b':'aterido','f':'hierro_viejo','h':'mella','m':'roble_negro','r':'jiron','e':'escarcha','i':'hielo_firme'},[
 soldado(-22.5,[girado(c([1,13,1.5],[3.6,16,10],'n'),'x',22.5,(2,15,8)),girado(c([12.4,14,6],[15,17,15],'n'),'x',22.5,(14,15,8))],False,22.5)+nieve_h(([1,0,1],[15,1.6,15])),
 soldado(-22.5,[c([1.4,13,2],[4,16,9],'n'),girado(c([12.4,14,8],[15,17,17],'n'),'x',22.5,(14,15,8)),girado(c([13.2,5,16],[14.4,32,17.2],'m'),'x',45,(14,15,16)),girado(c([13.6,20,17],[14,32,27],'r'),'x',45,(14,15,16))],True,22.5)+nieve_h(([2,0,1],[14,1.4,15])),
 soldado(0,[girado(c([2,16,2],[4.6,26,4.6],'n'),'z',-22.5,(3,18,3)),girado(c([11.4,16,2],[14,26,4.6],'n'),'z',22.5,(13,18,3)),c([5,23.4,3.4],[11,27.4,4.8],'b')],False,0)+nieve_h(([2.6,0,2],[13.4,3,14]),([3.4,22.4,6],[12.6,23.4,11])),
 [c([3.4,0,2],[12.6,5,14],'t'),c([5.2,0,-4.4],[10.8,5.4,1.6],'f'),c([4,0,14],[7.4,3.8,26],'b'),c([8.6,0,14],[12,3.8,26],'b'),girado(c([0,.4,-7],[2.6,3,5],'n'),'y',22.5,(2,2,4)),c([3,4.6,3],[13,6.2,16],'e'),c([-2,0,-2],[4,1.4,20],'e')]])
# carámbanos: colgando, tres juntos, clavado de abajo arriba y un trozo volcado
punta=lambda x,z,y0,y1,g,arriba:[c([x-g*k,y0+(y1-y0)*a,z-g*k],[x+g*k,y0+(y1-y0)*b_,z+g*k],'i') for k,a,b_ in(((1,0,.35),(.66,.35,.7),(.34,.7,1)) if arriba else ((.34,0,.3),(.66,.3,.65),(1,.65,1)))]
estampa('carambano',{'i':'hielo_firme','e':'escarcha'},[
 punta(8,8,-10,16,3,False)+punta(3.4,11,4,16,1.6,False)+punta(12.4,5,1,16,1.8,False),
 punta(4,4,3,16,2,False)+punta(11,6,-3,16,2.4,False)+punta(7,12,6,16,1.8,False),
 [girado(k,'z',22.5,(8,0,8)) for k in punta(8,8,0,26,4,True)]+[girado(k,'x',-22.5,(4,0,11)) for k in punta(4,11,0,14,2.4,True)]+[c([1,0,1],[15,1.6,15],'e')],
 [girado(c([1,-1,3],[15,9,13],'i'),'z',22.5),girado(c([3,0,9],[11,6,16],'i'),'y',22.5),c([0,0,1],[16,1.2,15],'e')]])
# lo de quien se quedó a tres días: una pala clavada, un hito con su raya, una cruz torcida y un farolillo
estampa('jornada',{'m':'roble_negro','f':'hierro_viejo','i':'hielo_firme','e':'escarcha','v':'candil_v','r':'jiron','h':'mella'},[
 [girado(k,'z',22.5,(8,0,8)) for k in(c([7.3,6,7.3],[8.7,26,8.7],'m'),c([5.4,25.4,7.2],[10.6,26.8,8.8],'m'),c([5,-2,7.4],[11,7,8.6],'f'))]+[c([2,0,3],[14,2,13],'e'),c([4,2,5],[12,3.4,11],'e')],
 [c([4,0,5],[12,20,11],'i'),c([5,20,5.6],[11,22,10.4],'e'),c([5,13,4.7],[11,14,5.1],'h'),c([2,0,3],[14,2,13],'e'),c([7.5,6,4.7],[8.5,11,5.1],'h')],
 [girado(k,'z',-22.5,(8,0,8)) for k in(c([7,0,7],[9,24,9],'m'),c([1.6,15,7.2],[14.4,17.4,8.8],'m'),c([2,17.4,7.4],[14,18.2,8.8],'e'))]+[c([2,0,3],[14,2.4,13],'e'),girado(c([5,9,6.4],[11,16,7],'r'),'z',-22.5,(8,0,8))],
 [c([7.2,0,7.2],[8.8,18,8.8],'m'),c([7.2,17,2],[8.8,18.6,8.8],'m'),c([5.6,9.4,1],[10.4,10.4,5.8],'f'),c([5.6,15.6,1],[10.4,16.6,5.8],'f'),brilla(c([6.4,10.4,1.8],[9.6,15.6,5],'v'),15),c([3,0,3],[13,1.6,13],'e')]])

# --- 0.71.0: segunda parte del noveno círculo ---------------------------------------------------
textura('paja_helada',lambda im:[px(im,x,y,(168+k,164+k,132+k)) for x in range(16) for y in range(16) for k in ((16 if x%3==1 else -22 if x%3==0 else 0)+random.randint(-9,9)+(14 if y<4 else 0),)])
textura('vellon',lambda im:[px(im,x,y,(186+k,190+k,192+k)) for x in range(16) for y in range(16) for k in ((12 if (x//2+y//2)%2 else -12)+random.randint(-7,7),)])
textura('hueso_h',lambda im:noise(im,0,0,16,16,(192,190,172),9))
def barbas(im):
    for x in range(16):
        for y in range(16): k=(10 if (x+y)%4<2 else -14)+random.randint(-5,5); px(im,x,y,(186+k,206+k,220+k))
textura('barbas',barbas)
TEX_O={'g':'paja_helada','v':'vellon','q':'hueso_h','m':'roble_negro','f':'hierro_viejo','i':'hielo_firme','e':'escarcha','s':'soga_t','h':'mella'}
espiga=lambda x,z,g,eje:[girado(c([x,9,z],[x+1.6,20,z+1.6],'g'),eje,g,(8,9,8)),girado(c([x-.4,19,z-.4],[x+2,23,z+2],'e'),eje,g,(8,9,8))]
muela_=lambda x,z,a:c([x,3,z],[x+2,3+a,z+2],'e')
estampa('ofrenda',TEX_O,[
 [c([5,0,5],[11,9,11],'g'),c([4.6,7.6,4.6],[11.4,9.6,11.4],'s'),c([4,0,4],[12,2,12],'g')]+espiga(6,6,22.5,'x')+espiga(8.4,8.4,-22.5,'x')+espiga(8.4,6,-22.5,'z')+espiga(6,8.4,22.5,'z')+[c([7,9,7],[9,21,9],'g'),c([2,0,2],[14,1,14],'e')],
 [c([3,1,1],[13,7.6,14],'v'),c([4,7,3],[12,9,12],'e'),c([5.4,2,-4],[10.6,6.4,2],'v'),c([6,1.4,-6],[10,4.8,-3.4],'h'),girado(c([3,4,-3],[5.6,5,-.6],'v'),'z',22.5,(5,4,-2)),girado(c([10.4,4,-3],[13,5,-.6],'v'),'z',-22.5,(11,4,-2)),c([1.4,0,2],[3.4,1.8,8],'h'),c([12.6,0,8],[14.6,1.8,14],'h'),c([5,6.4,-2.4],[11,7,-1.4],'s')],
 [girado(c([7,2,-8],[9,4.4,20],'m'),'x',-22.5,(8,3,8)),girado(c([4,6,18],[5.6,17,20],'m'),'x',22.5,(5,6,18)),girado(c([10.4,6,18],[12,17,20],'m'),'x',22.5,(11,6,18)),c([4,8,17],[12,9.6,19],'m'),girado(c([6.4,-2,1],[9.6,6,8],'f'),'x',22.5,(8,2,4)),c([2,0,2],[14,1.4,14],'e')],
 [c([1.6,0,-3],[4.4,3,13],'q'),c([11.6,0,-3],[14.4,3,13],'q'),c([3,0,-5],[13,2.8,-2],'q'),girado(c([1.8,1,10],[4.2,11,14],'q'),'x',22.5,(3,2,12)),girado(c([11.8,1,10],[14.2,11,14],'q'),'x',22.5,(13,2,12))]+[muela_(x,z,1.4+(z>4)) for x in(2,12) for z in(-1,2,5,8)]+[muela_(x,-4.6,2) for x in(5,7,9)]])
def cano(y0,y1): return [c([7.5,y0,7.5],[8.5,y1,8.5],'i')]
def barba(y0,n,w): return [k for q in range(n) for a in(w*math.sin(math.pi*(q+1.2)/(n+1.6)),) for k in(girado(c([8.4,y0+q*3,7.7],[8.4+a,y0+q*3+2.7,8.3],'b'),'z',22.5,(8.4,y0+q*3,8)),girado(c([7.6-a,y0+q*3,7.7],[7.6,y0+q*3+2.7,8.3],'b'),'z',-22.5,(7.6,y0+q*3,8)))]
def tend(y0,n,w): return [c([7.5,.4,-8],[8.5,1.4,26],'i')]+[k for q in range(n) for a in(w*math.sin(math.pi*(q+1.2)/(n+1.6)),) for k in(girado(c([8.4,.6,y0+q*3],[8.4+a,1.2,y0+q*3+2.7],'b'),'y',-22.5,(8.4,1,y0+q*3)),girado(c([7.6-a,.6,y0+q*3],[7.6,1.2,y0+q*3+2.7],'b'),'y',22.5,(7.6,1,y0+q*3)))]
estampa('pluma',{'b':'barbas','i':'hielo_firme','e':'escarcha'},[
 cano(-2,30)+barba(7,7,7)+[c([3,0,3],[13,1.6,13],'e')],
 tend(-4,9,6.4),
 [girado(c([1,y,2+y],[15,y+.8,7+y],'b'),'y',g) for y,g in((.2,22.5),(1.6,-22.5),(3,0),(4.4,45))]+[girado(c([7.4,y+.8,-3],[8.6,y+1.6,18],'i'),'y',g) for y,g in((.2,22.5),(1.6,-22.5),(3,0),(4.4,45))],
 [girado(k,'z',22.5,(8,0,8)) for k in(c([7,-1,7],[9,12,9],'i'),c([6.6,11,6.6],[8,15,8],'i'),c([9,6,7.7],[13,9,8.3],'b'),c([3.4,8,7.7],[7,11,8.3],'b'))]+[c([3,0,3],[13,1.6,13],'e')]])

# --- 0.72.0: tercera parte del noveno círculo ----------------------------------------------------
textura('manta_lana',lambda im:[px(im,x,y,(118+k,62+k,52+k) if y%8 not in(2,3) else (172+k,150+k,118+k)) for x in range(16) for y in range(16) for k in (random.randint(-9,9)+(6 if x%2 else -6),)])
textura('corte_lena',lambda im:[px(im,x,y,(158+k,118+k,72+k)) for x in range(16) for y in range(16) for k in ((14 if int(math.hypot(x-7.5,y-7.5))%3 else -22)+random.randint(-6,6),)])
def leno(x,y,z0,z1,r=1.5): return [c([x-r,y-r,z0],[x+r,y+r,z1],'m'),c([x-r+.3,y-r+.3,z0-.2],[x+r-.3,y+r-.3,z0+.1],'w'),c([x-r+.3,y-r+.3,z1-.1],[x+r-.3,y+r-.3,z1+.2],'w')]
estampa('velada',{'m':'roble_negro','w':'corte_lena','s':'soga_t','l':'manta_lana','e':'escarcha','r':'jiron','h':'mella','g':'paja_helada'},[
 leno(3.4,1.6,0,15)+leno(7,1.6,1,16)+leno(10.8,1.6,-.6,15)+leno(5.2,4.6,.6,15.4)+leno(8.8,4.6,0,16)+leno(7,7.4,1.4,14.6,1.3)+[c([1.6,0,4],[12.6,6.4,5],'s'),c([1.6,0,11],[12.6,6.4,12],'s'),c([4.6,8.6,3],[9.4,9.2,12],'e')],
 [c([1,0,-7],[15,1.2,20],'l'),c([.6,1,12],[15.4,2,20.4],'l'),c([3,1,-6.4],[13,3.6,-1.6],'g'),c([0,0,18],[16,.6,22],'e')],
 [c([2.6,0,2.6],[13.4,7.4,13.4],'m'),c([3,7.4,3],[13,8,13],'w'),c([1,0,1],[15,1.2,15],'e'),c([4,8,5],[12,8.8,12],'l')],
 [c([3,0,4],[12,7,11],'r'),c([2.6,6.4,3.4],[12.4,8.6,11.6],'r'),c([6.6,4,3],[8.6,7,3.6],'s'),girado(c([4,8,7],[5,13,8],'s'),'z',22.5,(4.5,8,7.5)),c([11.4,0,1],[15.6,2.6,5.2],'g'),c([1,0,2],[14,.8,13],'e')]])
