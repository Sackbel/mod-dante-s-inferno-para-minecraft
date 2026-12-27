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
es={'itemGroup.nueveabismos':'Nueve Abismos','item.nueveabismos.segadora':'Segadora','item.nueveabismos.huevo_olvidado':'Generar Olvidado','entity.nueveabismos.olvidado':'Olvidado','hud.nueveabismos.almas':'Almas: %s','hud.nueveabismos.rematar':'[%s] Rematar','key.categories.nueveabismos':'Nueve Abismos','key.nueveabismos.fijar':'Fijar enemigo','key.nueveabismos.esquiva':'Esquivar (en pelea)','key.nueveabismos.rematar':'Rematar','key.nueveabismos.correr':'Correr (con arma)','key.nueveabismos.agachar':'Agacharse (con arma)','key.nueveabismos.camara':'Cambiar cámara'}
en=dict(es,**{'item.nueveabismos.segadora':'Reaper of Roots','item.nueveabismos.huevo_olvidado':'Forgotten Spawn Egg','entity.nueveabismos.olvidado':'Forgotten','hud.nueveabismos.almas':'Souls: %s','hud.nueveabismos.rematar':'[%s] Finish','key.nueveabismos.fijar':'Lock on','key.nueveabismos.esquiva':'Dodge (in combat)','key.nueveabismos.rematar':'Finisher','key.nueveabismos.correr':'Sprint (armed)','key.nueveabismos.agachar':'Sneak (armed)','key.nueveabismos.camara':'Toggle camera'})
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
