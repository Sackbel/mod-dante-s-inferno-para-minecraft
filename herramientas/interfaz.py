# Piezas del árbol, del altar y de la interfaz de combate, reunidas en una sola imagen. Las blancas se tiñen en el juego.
# Uso: python3 herramientas/interfaz.py src/main/resources     (Pillow y NumPy). Imprime dónde queda cada pieza, para client/Pieza.java.
import sys,json,math,random,re
import numpy as np
from PIL import Image,ImageDraw,ImageFilter,ImageChops
A=sys.argv[1]+'/assets/nueveabismos/'; G=A+'textures/gui/'; S=6; random.seed(4)

# --- Símbolos, en un cuadro de -24 a 24: trazos y, tras «!», partes rellenas ---------------------
ICONOS=[
('PLEGARIA','M-5 6H5V22H-5Z M-15 22H15 M-13 4C-17 10-15 17-8 19 M13 4C17 10 15 17 8 19 !M0-22C8-10 9-4 0 4C-9-4-8-10 0-22Z'),
('HALO','E0-10 19 7 M-12 4C-12 16-6 20 0 23C6 20 12 16 12 4L0 0Z M0 5V17 M-5 10H5'),
('VIDA','M0 21C-24 4-20-17-8-17C-3-17 0-12 0-9C0-12 3-17 8-17C20-17 24 4 0 21Z M0-3V9 M-6 3H6'),
('MAGIA','M0-23L5-5L22 0L5 5L0 23L-5 5L-22 0L-5-5Z !E0 0 3 3'),
('LAMENTO','M-14-14C-14-24 14-24 14-14V4C14 14 6 22 0 22C-6 22-14 14-14 4Z M-9-9L-3-6 M9-9L3-6 !E0 8 4.5 8'),
('FOSA','E0 14 22 7 M-9 13V-4 M-9-4L-14-12 M-9-4V-15 M-9-4L-4-12 M8 13V2 M8 2L3-6 M8 2V-9 M8 2L13-6'),
('FUERZA','M0-23L6-12V8H-6V-12Z M-14 8H14 M0 8V19 !E0 21 2.5 2.5'),
('FURIA','M2-23C5-12 17-8 15 6C14 16 7 22 0 22C-8 22-15 16-15 6C-15-1-10-4-9-11C-5-8-3-6-3-3C2-8 4-14 2-23Z !M0 18C-6 14-5 8 0 3C5 8 6 14 0 18Z'),
('ALIENTO','M0 22V-6 M-9 3L0-6L9 3 M-16-6C-20-20-6-24 0-16C6-24 20-20 16-6'),
('MANO','M-11 22V10L-17-3C-18-7-14-8-12-5L-8 1V-15C-8-19-3-19-3-15V-4V-19C-3-23 2-23 2-19V-4V-16C2-20 7-20 7-16V-3V-10C7-14 12-14 12-10V8L8 15V22Z'),
('MANTO','M0-22C-10-20-10-8-10-6L-18 20C-8 16 8 24 18 20L10-6C10-8 10-20 0-22Z M-3-4L-5 16 M4-4L7 17'),
('CALIZ','M-14-18H14C14-2 8 4 0 4C-8 4-14-2-14-18Z M0 4V18 M-10 20H10 M-12-10H12')]

def trazo(d):
    """Puntos de una figura y si se cierra."""
    n=lambda s:[float(v) for v in re.findall(r'-?\d+\.?\d*',s)]
    if d[0]=='E':
        cx,cy,rx,ry=n(d[1:]); return [(cx+rx*math.cos(i*math.pi/24),cy+ry*math.sin(i*math.pi/24)) for i in range(49)],True
    p=[]; x=y=0; cierra=False
    for c,v in re.findall(r'([MLHVCZ])([^MLHVCZ]*)',d):
        v=n(v)
        if c in'ML': x,y=v; p.append((x,y))
        elif c=='H': x=v[0]; p.append((x,y))
        elif c=='V': y=v[0]; p.append((x,y))
        elif c=='C':
            for k in range(0,len(v),6):
                a,b,c1,d1,e,f=v[k:k+6]; x0,y0=x,y
                for i in range(1,17):
                    t=i/16; u=1-t; p.append((u**3*x0+3*u*u*t*a+3*u*t*t*c1+t**3*e,u**3*y0+3*u*u*t*b+3*u*t*t*d1+t**3*f))
                x,y=e,f
        else: cierra=True
    return p,cierra
def lienzo(w,h): return Image.new('L',(round(w*S),round(h*S)))
def reducir(im,w,h): return im.resize((w,h),Image.LANCZOS)
def pluma(d,p,g):
    d.line(p,fill=255,width=round(g),joint='curve')
    for x,y in(p[0],p[-1]): d.ellipse((x-g/2,y-g/2,x+g/2,y+g/2),fill=255)
def blanca(m): return Image.merge('RGBA',(Image.new('L',m.size,255),)*3+(m,))
def icono(d,t):
    m=lienzo(t,t); dr=ImageDraw.Draw(m); k=t*S/56
    for f in re.findall(r'!?[ME][^ME!]*',d):
        p,c=trazo(f.strip().lstrip('!')); p=[((x+28)*k,(y+28)*k) for x,y in p]
        if f[0]=='!': dr.polygon(p,fill=255)
        else: pluma(dr,p+p[:2] if c else p,2.6*k)
    return blanca(reducir(m,t,t))

# --- Hierro ----------------------------------------------------------------------------------
def rampa(w,h,paradas,dx=.6,dy=1):
    y,x=np.mgrid[0:h,0:w].astype(float); t=(x/max(1,w-1)*dx+y/max(1,h-1)*dy)/(dx+dy); P=[p for p,_ in paradas]
    c=np.dstack([np.interp(t,P,[int(q[i:i+2],16) for _,q in paradas]) for i in(1,3,5)])
    return Image.fromarray(c.astype(np.uint8))
HIERRO=[(0,'#77726d'),(.35,'#3b3937'),(.7,'#1f1e20'),(1,'#55504a')]
def pintada(im,m): im=im.convert('RGBA'); im.putalpha(m); return im
def hierro(m): return pintada(rampa(m.width,m.height,HIERRO),m)
def capa(*ims):
    r=Image.new('RGBA',ims[0].size)
    for i in ims: r.alpha_composite(i)
    return r
def disco(t,r,hueco=0):
    m=lienzo(t,t); d=ImageDraw.Draw(m); c=t*S/2; d.ellipse((c-r*S,c-r*S,c+r*S,c+r*S),fill=255)
    if hueco: d.ellipse((c-hueco*S,c-hueco*S,c+hueco*S,c+hueco*S),fill=0)
    return reducir(m,t,t)
def medalla(t):
    r=t*.43; ims=[pintada(Image.new('RGB',(t,t),'#050506'),disco(t,r+t*.05)),hierro(disco(t,r+t*.038))]
    y,x=np.mgrid[0:t,0:t].astype(float); q=np.clip(np.hypot(x-t/2,y-t*.4)/(t*.5),0,1)[...,None]
    f=np.array([0x26,0x23,0x29])*(1-q)+np.array([8,8,11])*q
    ims.append(pintada(Image.fromarray(f.astype(np.uint8)),disco(t,r-t*.03)))
    m=lienzo(t,t); d=ImageDraw.Draw(m)
    for i in range(8):
        a=math.pi/4*i+math.pi/8; cx=(t/2+(r+t*.008)*math.cos(a))*S; cy=(t/2+(r+t*.008)*math.sin(a))*S; g=t*.013*S; d.ellipse((cx-g,cy-g,cx+g,cy+g),fill=255)
    ims.append(pintada(Image.new('RGB',(t,t),'#96908a'),reducir(m,t,t))); return capa(*ims)
def aro(t): r=t*.43; return blanca(disco(t,r-t*.018,r-t*.018-max(2,t*.028)))
def resplandor(t):
    y,x=np.mgrid[0:t,0:t].astype(float); q=np.hypot(x-t/2+.5,y-t/2+.5)/(t/2)
    return blanca(Image.fromarray((np.clip((1-q)/.55,0,1)**1.3*190).astype(np.uint8)))
def eleccion(t):
    m=lienzo(t,t); d=ImageDraw.Draw(m); g=3*S; 
    for i in range(4): d.arc((g,g,t*S-g,t*S-g),i*90+14,i*90+76,fill=255,width=round(2.6*S))
    return blanca(reducir(m,t,t))
def huesos(t):
    ims=[]
    for a0 in(178,-2):
        m=lienzo(t,t); d=ImageDraw.Draw(m); r=t*.43; p=[]
        for i in range(31): a=math.radians(a0+i*3); p.append(((t/2+r*math.cos(a))*S,(t/2+r*math.sin(a))*S))
        pluma(d,p,t*.058*S); m=reducir(m,t,t); ims.append(pintada(rampa(t,t,[(0,'#F2E9D2'),(.6,'#B8A988'),(1,'#6d6149')],0,1),m))
    return capa(*ims)
def alma(w,h):
    m=lienzo(w,h); q,_=trazo('M0-13C8-5 8 2 3 7C2 12-3 13-7 15C-4 11-9 7-7 0C-6-5-2-7 0-13Z'); n,_=trazo('M0-4C3 0 2 3 0 5C-3 3-3 0 0-4Z'); k=h/38*S
    t=lambda p:[(x*k+w*S/2,(y+18)*k) for x,y in p]
    ImageDraw.Draw(m).polygon(t(q),fill=255); c=reducir(m,w,h); m2=lienzo(w,h); ImageDraw.Draw(m2).polygon(t(n),fill=255)
    halo=c.filter(ImageFilter.GaussianBlur(4)).point(lambda v:int(v*.7)); v=lambda s,col:pintada(Image.new('RGB',(w,h),col),s)
    return capa(v(halo,'#8FE3D0'),v(c,'#8FE3D0'),v(reducir(m2,w,h),'#F4FFFC'))
def hexa(w,h,margen,punta):
    m=lienzo(w,h); a=margen*S; ImageDraw.Draw(m).polygon([(a,h*S/2),(a+punta*S,a),(w*S-a-punta*S,a),(w*S-a,h*S/2),(w*S-a-punta*S,h*S-a),(a+punta*S,h*S-a)],fill=255); return reducir(m,w,h)
def plana(m,c,a=1): return pintada(Image.new('RGB',m.size,c),m.point(lambda v:int(v*a)))
def tecla(w,h):
    def f(g,r): m=lienzo(w,h); ImageDraw.Draw(m).rounded_rectangle((g*S,g*S,(w-g)*S-1,(h-g)*S-1),r*S,fill=255); return reducir(m,w,h)
    return capa(plana(f(0,5),'#050506'),plana(f(1,5),'#8c8375'),plana(f(3,3),'#0d0d10'))
def barra(w,h):
    """Marco con punta de lanza; el hueco empieza en (8,6)."""
    W,H=w+26,h+12; e=lienzo(W,H); d=ImageDraw.Draw(e); q=lambda p:[(x*S,y*S) for x,y in p]
    d.polygon(q([(1,0),(w+12,0),(W-1,H/2),(w+12,H),(1,H)]),fill=255); a=lienzo(W,H); ImageDraw.Draw(a).polygon(q([(2,1),(w+11.5,1),(W-3,H/2),(w+11.5,H-1),(2,H-1)]),fill=255)
    b=lienzo(W,H); ImageDraw.Draw(b).polygon(q([(8,6),(w+8,6),(w+16,H/2),(w+8,H-6),(8,H-6)]),fill=255)
    return capa(plana(reducir(e,W,H),'#050506'),hierro(reducir(a,W,H)),plana(reducir(b,W,H),'#0b0a0d'))
def relleno(*c): return rampa(8,24,[(0,c[0]),(.45,c[1]),(1,c[2])],0,1).convert('RGBA')
def copa(w,h):
    m=lienzo(w,h); p,_=trazo('M-20 140C-16 98-60 103-64 0H64C60 103 16 98 20 140L42 156H-42Z'); k=h/158*S; p=[(x*k+w*S/2,(y+1)*k) for x,y in p]; ImageDraw.Draw(m).polygon(p,fill=255)
    e=m.filter(ImageFilter.MinFilter(9)); im=capa(plana(reducir(m,w,h),'#0a0a0c'),hierro(reducir(e,w,h))); d=ImageDraw.Draw(im); y=round(14*h/158)
    d.line((w*.1,y,w*.9,y),fill=(150,143,134,110)); d.line((w*.11,y+4,w*.89,y+4),fill=(5,5,6,150)); return im
def llama(w,h):
    m=lienzo(w,h); p,_=trazo('M-46 186C-52 142-20 132 0 6C20 132 52 142 46 186Z'); ImageDraw.Draw(m).polygon([(x*w/130*S+w*S/2,y*h/200*S) for x,y in p],fill=255)
    m=reducir(m,w,h); return blanca(ImageChops.lighter(m.filter(ImageFilter.GaussianBlur(7)),m.filter(ImageFilter.GaussianBlur(2)).point(lambda v:int(v*.8))))

P=[]
for t in(160,100,60): P+=[(f'MEDALLA_{t}',medalla(t)),(f'ARO_{t}',aro(t))]
P+=[('RESPLANDOR',resplandor(160)),('HUESOS',huesos(160)),('ELECCION',eleccion(120)),('COPA',copa(136,160)),('LLAMA',llama(130,200)),
('PUERTA',plana(hexa(64,46,2,14),'#0c0b0e')),('FILO_PUERTA',blanca(ImageChops.subtract(hexa(64,46,1,14),hexa(64,46,3.2,14)))),
('BOTON',capa(hierro(hexa(72,62,1,17)),plana(hexa(72,62,7,14),'#141216'))),('FILO_BOTON',blanca(ImageChops.subtract(hexa(72,62,7,14),hexa(72,62,9.2,14)))),
('TECLA',tecla(38,34)),('ALMA',alma(36,48)),('ROMBO',blanca(reducir((lambda m:(ImageDraw.Draw(m).polygon([(13*S,0),(26*S,13*S),(13*S,26*S),(0,13*S)],fill=255),m)[1])(lienzo(26,26)),26,26))),
('MARCO_VIDA',barra(390,24)),('MARCO_MAGIA',barra(300,14)),('MARCO_FURIA',barra(240,10)),('MARCO_HERMANO',barra(250,13)),
('VIDA',relleno('#EE6A52','#B4382E','#6d1512')),('MAGIA',relleno('#A9C8FF','#4E7FD0','#24427d')),('FURIA',relleno('#D8FFF4','#5FC4B0','#22695f'))]
P+=[(f'ICONO_{n}',icono(d,64)) for n,d in ICONOS]
# estanterías: de más alta a más baja, con dos píxeles de aire
W=1024; hoja=Image.new('RGBA',(W,1024)); x=y=alto=0; sitio={}
for n,im in sorted(P,key=lambda p:-p[1].height):
    if x+im.width+2>W: x=0; y+=alto+2; alto=0
    hoja.paste(im,(x,y)); sitio[n]=(x,y,im.width,im.height); x+=im.width+2; alto=max(alto,im.height)
H=512 if y+alto<=512 else 1024; hoja=hoja.crop((0,0,W,H)); hoja.save(G+'interfaz.png',optimize=True)
print('ALTO',H,'usado',y+alto)
for n,_ in P: print(f'    {n}({", ".join(map(str,sitio[n]))}),')

# --- Losa del altar --------------------------------------------------------------------------
W,H=1600,250; losa=Image.new('RGBA',(W*2,H*2)); 
def cara(p,im): m=Image.new('L',losa.size); ImageDraw.Draw(m).polygon([(a*2,b*2) for a,b in p],fill=255); losa.alpha_composite(pintada(im.resize(losa.size),m))
def grano(c,f):
    r=np.random.default_rng(3); n=np.asarray(Image.fromarray((r.random((60,400))*255).astype(np.uint8)).resize((W,H),Image.BICUBIC)).astype(float)/255
    return Image.fromarray(np.clip(np.array(c)*(1-f+2*f*n[...,None]),0,255).astype(np.uint8))
cara([(60,130),(1540,130),(1480,242),(120,242)],grano((20,19,22),.25)); cara([(10,80),(140,2),(1460,2),(1590,80)],grano((56,52,48),.22)); cara([(10,80),(1590,80),(1590,130),(10,130)],Image.blend(rampa(W,H,HIERRO,0,1),grano((70,66,62),.4),.45))
d=ImageDraw.Draw(losa)
for i in range(30):
    px=random.uniform(120,1480)*2; py=random.uniform(14,70)*2; p=[(px,py)]
    for _ in range(3): px+=random.uniform(-26,26); py+=random.uniform(3,12); p.append((px,min(py,156)))
    d.line(p,fill=(24,22,21,255),width=3)
d.line((20,162,3180,162),fill=(150,143,134,120),width=2); losa.resize((W,H),Image.LANCZOS).save(G+'losa.png',optimize=True)
for n in('interfaz','losa'): json.dump({'texture':{'blur':True,'clamp':True}},open(G+n+'.png.mcmeta','w'))
# letra de la interfaz: se dibuja con filtro suave, así que basta un tamaño para textos y otro para títulos
for n,t in(('interfaz',30),('interfaz_grande',56)): json.dump({'providers':[{'type':'ttf','file':'nueveabismos:cinzel.ttf','size':t,'oversample':1}]},open(A+f'font/{n}.json','w'),indent=1)
