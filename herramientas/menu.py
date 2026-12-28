# Arte del menú de inicio: el pozo de los nueve círculos (3D calculado), los dos hermanos, el título y la letra.
# Uso: python3 herramientas/menu.py src/main/resources [carpeta de @fontsource/cinzel]     (Pillow, NumPy; fontTools y brotli para la letra)
import sys,json,math,random,os
import numpy as np
from PIL import Image,ImageDraw,ImageFilter,ImageFont,ImageChops
A=sys.argv[1]+'/assets/nueveabismos/'; G=A+'textures/gui/'; os.makedirs(G,exist_ok=True); os.makedirs(A+'font',exist_ok=True)
random.seed(9); rng=np.random.default_rng(9)
W,H=1600,900; S=2; w,h=W*S,H*S

# --- Pozo ------------------------------------------------------------------------------------
N=9
RAD=np.array([10,8.75,7.6,6.5,5.45,4.45,3.5,2.6,1.75,0],float)      # el piso i va de RAD[i+1] a RAD[i]
PROF=np.array([0,.95,1.95,3.0,4.1,5.25,6.45,7.7,9.0],float)         # profundidad de cada piso
# piedra de cada círculo y luz propia: Limbo, Lujuria, Gula, Avaricia, Ira, Herejía, Violencia, Fraude, Traición
PIEDRA=np.array([(.52,.53,.56),(.50,.36,.48),(.42,.38,.22),(.58,.46,.24),(.26,.31,.27),(.46,.30,.24),(.46,.19,.17),(.32,.42,.30),(.55,.78,.88)])
LUZ=np.array([(.30,.34,.42),(.60,.22,.48),(.34,.34,.12),(.95,.62,.16),(.20,.36,.26),(1.0,.38,.08),(.85,.10,.07),(.34,.62,.20),(.40,.92,1.0)])
CAM=np.array([0,9.2,-13.2]); MIRA=np.array([0,-3.4,-.4]); F=1.04*h; CX,CY=.655*w,.585*h
fw=(MIRA-CAM)/np.linalg.norm(MIRA-CAM); rt=np.cross([0,1,0],fw); rt/=np.linalg.norm(rt); up=np.cross(fw,rt)
def proyectar(p):
    d=np.asarray(p,float)-CAM; z=d@fw
    return CX+F*(d@rt)/z,CY-F*(d@up)/z,F/z

def ruido(x,y,semilla):
    r=np.random.default_rng(semilla).random((256,256)).astype(np.float32)
    xi=np.floor(x).astype(np.int32); yi=np.floor(y).astype(np.int32); fx=x-xi; fy=y-yi
    fx=fx*fx*(3-2*fx); fy=fy*fy*(3-2*fy); a=lambda i,j:r[(yi+j)&255,(xi+i)&255]
    return (a(0,0)*(1-fx)+a(1,0)*fx)*(1-fy)+(a(0,1)*(1-fx)+a(1,1)*fx)*fy
def fbm(x,y,s,o=4): return sum(ruido(x*2**i,y*2**i,s+i)*.5**(i+1) for i in range(o))

px,py=np.meshgrid(np.arange(w,dtype=np.float32),np.arange(h,dtype=np.float32))
D=(((px-CX)/F)[...,None]*rt+((CY-py)/F)[...,None]*up+fw).astype(np.float32); D/=np.linalg.norm(D,axis=2,keepdims=True)
dx,dy,dz=D[...,0],D[...,1],D[...,2]
T=np.full((h,w),1e9,np.float32); ID=np.full((h,w),-1,np.int8); MURO=np.zeros((h,w),bool)
for i in range(N):
    t=(-PROF[i]-CAM[1])/dy; r=np.hypot(CAM[0]+t*dx,CAM[2]+t*dz)
    ok=(t>0)&(t<T)&(r>=RAD[i+1])&(r<=(RAD[i] if i else 60)); T[ok]=t[ok]; ID[ok]=i; MURO[ok]=False
    if i==N-1: continue
    a=dx*dx+dz*dz; b=CAM[0]*dx+CAM[2]*dz; c=CAM[0]**2+CAM[2]**2-RAD[i+1]**2; q=b*b-a*c
    t=(-b+np.sqrt(np.maximum(q,0)))/a; y=CAM[1]+t*dy
    ok=(q>0)&(t>0)&(t<T)&(y<=-PROF[i])&(y>=-PROF[i+1]); T[ok]=t[ok]; ID[ok]=i+1; MURO[ok]=True
P=CAM.astype(np.float32)+D*np.where(T<1e8,T,0)[...,None]; X,Y,Z=P[...,0],P[...,1],P[...,2]; R=np.hypot(X,Z); TH=np.arctan2(Z,X)
idc=np.clip(ID,0,8); alb=PIEDRA[idc].astype(np.float32); luz=LUZ[idc].astype(np.float32); hay=ID>=0
arriba=-PROF[np.maximum(idc-1,0)].astype(np.float32); abajo=-PROF[idc].astype(np.float32)
# muros: sillares, arcos con luz dentro y cornisa
alto=np.maximum(arriba-abajo,.01); v=(Y-abajo)/alto; celdas=np.array([1,60,52,46,40,34,28,22,16])[idc]
u=(TH/(2*math.pi)+.5)*celdas; uf=u-np.floor(u); ancho=2*math.pi*np.maximum(R,.1)/celdas
ax=(uf-.5)*ancho/alto; dentro=(np.abs(ax)<.2)&(v<.5)|(ax**2+(v-.5)**2<.2**2); marco=((np.abs(ax)<.26)&(v<.5)|(ax**2+(v-.5)**2<.26**2))&~dentro
fila=np.floor(v*7); ub=u*4+(fila%2)*.5; junta=(np.abs(v*7-np.round(v*7))<.09)|(np.abs(ub-np.round(ub))<.045)
tono=.72+.5*fbm(TH*R*2.2+idc*9,Y*4,3)+.18*(ruido(np.floor(ub),fila+idc*13,8)-.5)
tono=np.where(MURO,np.where(junta,tono*.55,tono),0)
# pisos: losas radiales y manchas
rf=(R-RAD[idc+1])/np.maximum(RAD[idc]-RAD[idc+1],.1); lr=np.floor(rf*3); lt=TH/(2*math.pi)*celdas*3+(lr%2)*.5
jp=(np.abs(rf*3-np.round(rf*3))<.05)|(np.abs(lt-np.round(lt))<.03)
piso=.62+.75*fbm(X*1.6,Z*1.6,21,5)+.16*(ruido(np.floor(lt)+.0,lr+idc*7,30)-.5); piso=np.where(jp&(idc<8),piso*.66,piso)
tono=np.where(MURO,tono,piso); tono=np.where(MURO&(v>.9),tono*1.45,tono); tono=np.where(MURO&marco,tono*1.3,tono)
# materia propia de cada piso
ond=fbm(X*3+fbm(X,Z,40)*3,Z*7,41); liso=~MURO
def pinta(i,mascara,color,k):
    m=(liso&(idc==i)&hay)*np.clip(mascara,0,1)*k; alb[...]=alb*(1-m[...,None])+np.array(color,np.float32)*m[...,None]
pinta(2,(ond-.42)*6,(.24,.21,.07),.85); pinta(4,(ond-.30)*8,(.05,.14,.12),.95); pinta(6,(ond-.34)*7,(.42,.02,.02),.95); pinta(3,(fbm(X*9,Z*9,50)-.5)*9,(1.0,.72,.2),.8)
# luz: fondo helado, luz propia de cada círculo, sombra bajo cada cornisa
nx=np.where(MURO,-X/np.maximum(R,.1),0); nz=np.where(MURO,-Z/np.maximum(R,.1),0); ny=np.where(MURO,0,1)
lx,ly,lz=-X,-6.6-Y,-Z; ld=np.sqrt(lx*lx+ly*ly+lz*lz)+.01
frio=np.where(MURO,np.maximum((nx*lx+nz*lz)/ld,0),np.where(Y<-6.6,1,.10))*np.minimum(26/ld**2,3)
cielo=np.where(MURO,.10+.12*v,.30)*np.exp(Y*.13)*(.75+.25*np.clip(Z/8,-1,1))
borde=np.where(liso,np.clip((RAD[np.minimum(idc,9)]-R)*2.2,.25,1),np.clip(.35+v*1.1,0,1)*np.where(v>.9,1.15,1))
tea=.55+.75*np.clip(np.cos(TH*celdas/2)**8,0,1)
propia=np.where(MURO,.34*np.exp(-v*2.2)+.05,.26)*tea*np.where(idc==0,.35,1)
C=alb*tono[...,None]*((cielo*borde)[...,None]*np.array([.95,.9,1.0])+frio[...,None]*np.array([.30,.80,.78])*.42+(propia*borde)[...,None]*luz*1.5)
brillo_arco=np.clip(1-v*1.6,0,1)*(.25+.9*(ruido(np.floor(u),idc*5.,60)>.45))
C=np.where((MURO&dentro)[...,None],luz*(brillo_arco*.55)[...,None]+.012,C)
filo=liso&(R-RAD[idc+1]<.07)&(idc<8); C[filo]=C[filo]*1.5+luz[filo]*.10
C=np.where((idc==8)[...,None]&liso[...,None],alb*(.42+.7*piso[...,None])+np.clip(1-R/1.75,0,1)[...,None]**2*.5,C)
fuera=liso&(idc==0)&(R>10); C[fuera]*=np.exp(-(R[fuera]-10)*.55)[...,None]*.7
C[~hay]=0
gris=C.mean(axis=2,keepdims=True); C=gris+(C-gris)*.74                                  # menos color y más sombra hacia arriba
C*=np.where(hay,.62+.38*np.clip(-Y/6,0,1),1)[...,None]
# niebla entre terrazas: cuanto más hondo, más azul y luminosa
nie=np.clip((-Y-1)/9,0,1)[...,None]**1.6*.38; C=C*(1-nie)+np.array([.07,.24,.25])*nie
C=np.clip(C,0,3).astype(np.float32)
img=Image.fromarray((np.clip(C/(1+C*.35)*1.12,0,1)**(1/1.75)*255).astype(np.uint8))

# --- Señales de cada círculo -------------------------------------------------------------------
halo=Image.new('RGB',(w,h)); 
def pt(x,y,s,q): return [(x+a*s,y-b*s) for a,b in q]
class Dib:
    def __init__(o,im,x,y,s,luz): o.d=ImageDraw.Draw(im); o.b=ImageDraw.Draw(halo); o.x,o.y,o.s,o.l=x,y,s,luz
    def c(o,c,k=1): return tuple(int(max(0,min(255,v*o.l*k))) for v in c)
    def pol(o,q,c,k=1): o.d.polygon(pt(o.x,o.y,o.s,q),fill=o.c(c,k))
    def lin(o,q,c,g,k=1): o.d.line(pt(o.x,o.y,o.s,q),fill=o.c(c,k),width=max(1,int(g*o.s)),joint='curve')
    def ov(o,a,b,rx,ry,c,k=1): o.d.ellipse([o.x+(a-rx)*o.s,o.y-(b+ry)*o.s,o.x+(a+rx)*o.s,o.y-(b-ry)*o.s],fill=o.c(c,k))
    def luzc(o,a,b,r,c):
        o.d.ellipse([o.x+(a-r)*o.s,o.y-(b+r)*o.s,o.x+(a+r)*o.s,o.y-(b-r)*o.s],fill=c)
        o.b.ellipse([o.x+(a-r*2)*o.s,o.y-(b+r*2)*o.s,o.x+(a+r*2)*o.s,o.y-(b-r*2)*o.s],fill=tuple(v*3//5 for v in c))
    def sombra(o,rx):
        rx*=.8; f=img.getpixel((int(o.x),int(o.y))); o.d.ellipse([o.x-rx*o.s,o.y-rx*.3*o.s,o.x+rx*o.s,o.y+rx*.3*o.s],fill=tuple(int(v*.45) for v in f))
def curva(f,n=26): return [f(i/(n-1)) for i in range(n)]

def balanza(o):                                             # Limbo: la balanza del Juez
    o.sombra(.5); hierro=(150,146,140)
    o.pol([(-.34,0),(.34,0),(.22,.14),(-.22,.14)],hierro,.6); o.pol([(-.05,.1),(.05,.1),(.035,1.5),(-.035,1.5)],hierro)
    o.lin([(-.72,1.22),(0,1.45),(.72,1.62)],hierro,.06); o.ov(0,1.5,.08,.08,(200,170,100))
    for a,b in((-.72,1.22),(.72,1.62)):
        o.lin([(a,b),(a-.24,b-.6)],hierro,.018); o.lin([(a,b),(a+.24,b-.6)],hierro,.018)
        o.pol([(a-.28,b-.6),(a+.28,b-.6),(a+.16,b-.73),(a-.16,b-.73)],(200,170,100))
    o.luzc(-.72,.72,.07,(170,215,235))
def lapida(o):
    a=random.uniform(-.08,.08); o.sombra(.3); o.pol([(-.2+a*0,0),(.2,0),(.2+a,.42),(.1+a,.56),(-.1+a,.56),(-.2+a,.42)],(130,130,138)); o.pol([(-.2,0),(-.13,0),(-.13+a,.44),(-.2+a,.42)],(130,130,138),.6)
    o.lin([(a,.44),(a,.2)],(60,60,66),.04); o.lin([(a-.08,.36),(a+.08,.36)],(60,60,66),.04)
def huracan(o):                                             # Lujuria: amantes en el viento
    o.sombra(.4)
    for j in range(34):
        t=j/33; r=.08+.62*t**1.3; b=.05+t*1.75; f=j*.9
        o.lin(curva(lambda q:(r*math.cos(f+q*4.4)+.12*math.sin(t*5),b+.09*r*math.sin(f+q*4.4)+q*.03)),(205,110,170) if j%3 else (245,190,220),.03+.012*t,.55+.45*t)
    for l in(-1,1):                                         # dos figuras que giran enlazadas, con la cola de tela al viento
        o.pol([(l*.05,1.36),(l*.17,1.28),(l*.2,1.02),(l*.36,.74),(l*.62,.6),(l*.3,.62),(l*.06,.86),(l*.01,1.1)],(250,205,222),1 if l>0 else .78); o.ov(l*.09,1.44,.07,.085,(255,226,232),1 if l>0 else .8)
        o.lin([(l*.15,1.24),(-l*.12,1.12)],(255,226,232),.045)
def boca(o):                                                # Gula: fauces en el barro
    o.sombra(.62); o.ov(0,.24,.62,.36,(112,84,52)); o.ov(0,.27,.5,.27,(120,34,34)); o.ov(0,.27,.4,.2,(26,6,8))
    for i in range(11):
        a=-.42+i*.084; y=.27+.2*math.sqrt(max(0,1-(a/.47)**2)); o.pol([(a-.035,y+.03),(a+.035,y+.03),(a,y-.12)],(232,220,180))
        y=.27-.2*math.sqrt(max(0,1-(a/.47)**2)); o.pol([(a-.035,y-.03),(a+.035,y-.03),(a,y+.11)],(232,220,180),.85)
    o.pol(curva(lambda q:(.02+.16*math.cos(q*math.pi*2),.14+.1*math.sin(q*math.pi*2))),(170,60,64)); o.pol([(-.12,.12),(.17,.12),(.24,-.12),(-.02,-.14)],(170,60,64),.85)
def oro(o):                                                 # Avaricia: montones de monedas
    o.sombra(.7); o.pol([(-.7,0),(-.45,.26),(-.15,.5),(.08,.58),(.35,.36),(.7,0)],(170,112,34))
    for _ in range(80):
        b=random.random()**1.4*.52; a=random.uniform(-.64,.64)*(1-b/.62); o.ov(a,b,.06,.032,random.choice([(255,206,92),(225,160,52),(255,232,150)]))
    o.ov(-.06,.86,.33,.33,(150,96,28)); o.ov(0,.86,.33,.33,(248,190,76)); o.ov(0,.86,.26,.26,(196,134,44)); o.pol([(-.1,.75),(.1,.75),(.14,.95),(.06,.9),(0,1.0),(-.06,.9),(-.14,.95)],(255,226,140)); o.luzc(.2,1.05,.03,(255,240,190))
def barca(o):                                               # Ira: la barca hundida y manos que la agarran
    o.pol([(-.85,.42),(-.62,.02),(.55,-.02),(.86,.5),(.6,.24),(-.6,.2)],(96,70,46)); o.pol([(-.6,.2),(.6,.24),(.5,.12),(-.5,.1)],(34,24,18)); o.lin([(-.85,.42),(-.6,.2),(.6,.24),(.86,.5)],(150,112,70),.04)
    o.lin([(.1,.15),(.3,1.35)],(110,84,54),.05); o.pol([(-.02,.6),(.1,.95),(.0,1.0),(-.12,.62)],(52,56,54)); o.ov(-.06,1.02,.09,.1,(60,64,60)); o.pol([(-.2,.2),(.1,.2),(.05,.95),(-.13,.95)],(46,50,48)); o.lin([(-.02,.8),(.2,.75)],(60,64,60),.06); o.luzc(.86,.62,.06,(150,240,170))
def mano(o):
    c=(120,150,128); o.lin([(0,-.05),(.03,.34)],c,.09); o.ov(.04,.38,.07,.07,c)
    for a in(-.09,-.03,.04,.1): o.lin([(.04+a*.4,.4),(.04+a,.56)],c,.03)
def tumba(o):                                               # Herejía: sepulcros abiertos en llamas
    o.sombra(.6); o.pol([(-.55,0),(.55,0),(.5,.34),(-.5,.34)],(150,96,76)); o.pol([(-.5,.34),(.5,.34),(.42,.46),(-.42,.46)],(60,24,14)); o.pol([(.42,.02),(.72,.0),(.98,.66),(.86,.7)],(128,84,68))
    for _ in range(26):
        a=random.uniform(-.38,.38); b=random.uniform(.3,.55)*(1.7-abs(a)*2.4); g=random.uniform(.05,.1)
        o.d.polygon(pt(o.x,o.y,o.s,[(a-g,.38),(a+g,.38),(a+random.uniform(-.08,.08),.38+b)]),fill=random.choice([(255,120,30),(255,176,60),(236,72,18)]))
    for a in(-.16,.02,.18): o.d.polygon(pt(o.x,o.y,o.s,[(a-.05,.38),(a+.05,.38),(a,.72)]),fill=(255,238,170))
    o.b.ellipse([o.x-.6*o.s,o.y-1.1*o.s,o.x+.6*o.s,o.y-.1*o.s],fill=(200,80,20))
def arbol(o):                                               # Violencia: árboles que fueron personas
    c=(96,52,44); o.sombra(.4); o.pol([(-.2,0),(.2,0),(.09,.4),(.12,.85),(-.1,.85),(-.07,.4)],c); o.ov(0,.72,.1,.13,c,1.5); o.ov(-.035,.75,.02,.03,(20,6,6)); o.ov(.04,.75,.02,.03,(20,6,6)); o.ov(0,.65,.03,.045,(20,6,6))
    def rama(a,b,g,l,n):
        a2,b2=a+math.cos(g)*l,b+math.sin(g)*l; o.lin([(a,b),(a2,b2)],c,.02+.022*n)
        if n:
            for q in(-.5,.45): rama(a2,b2,g+q+random.uniform(-.2,.2),l*.68,n-1)
        else: o.ov(a2,b2,.022,.022,(210,30,26))
    for g in(2.6,1.95,1.2,.5): rama(0,.8,g,.42,3)
def mascara(o):                                             # Fraude: máscaras de dos caras y serpiente
    c=(196,214,168); o.sombra(.4); o.lin([(0,0),(0,.6)],(70,84,58),.06)
    o.pol([(-.36,1.32),(0,1.4),(.36,1.32),(.33,.85),(.16,.55),(0,.46),(-.16,.55),(-.33,.85)],c); o.pol([(0,1.4),(.36,1.32),(.33,.85),(.16,.55),(0,.46)],(66,84,58))
    o.pol([(-.27,1.1),(-.08,1.04),(-.1,.98),(-.24,1.0)],(16,22,14)); o.pol([(.08,1.0),(.27,1.1),(.24,.98),(.1,.94)],(190,255,120)); o.lin([(-.2,.78),(-.1,.7),(0,.7)],(16,22,14),.035); o.lin([(0,.7),(.1,.66),(.22,.62)],(190,255,120),.035)
    o.lin(curva(lambda q:(.24*math.cos(q*11)*(1-q*.4),.02+q*.62)),(120,170,72),.075); o.ov(.13,.66,.07,.045,(150,200,90))
def hielo(o):                                               # Traición: condenados dentro del hielo
    o.sombra(.4)
    for a,b,g in((-.36,.7,.15),(.36,.6,.14),(.0,1.35,.27)):
        o.pol([(a-g,0),(a+g,0),(a+g*.8,b*.75),(a,b),(a-g*.85,b*.7)],(120,190,215)); o.pol([(a,0),(a+g,0),(a+g*.8,b*.75),(a,b)],(196,240,250))
    o.ov(0,.88,.075,.09,(26,54,72)); o.pol([(-.12,.1),(.12,.1),(.14,.74),(-.14,.74)],(26,54,72)); o.lin([(-.13,.7),(-.05,.45)],(60,100,120),.03)

SENALES=[(0,[(balanza,1.75,(66,115)),(lapida,1.35,(40,50,58,76,84,98,106,127,137))]),(1,[(huracan,1.15,(48,74,104,133))]),(2,[(boca,1.05,(40,64,92,119,142))]),
 (3,[(oro,.92,(52,81,107,134))]),(4,[(barca,.95,(64,113)),(mano,1.0,(42,50,82,90,98,132,140))]),(5,[(tumba,.80,(44,70,98,125,148))]),
 (6,[(arbol,.88,(42,72,106,138))]),(7,[(mascara,.68,(48,90,132))]),(8,[(hielo,.95,(90,)),(hielo,.6,(25,155,60,120))])]
cola=[]
for i,grupos in SENALES:
    for f,tam,angs in grupos:
        for a in angs:
            r=RAD[i+1]+(RAD[i]-RAD[i+1])*(.52 if i<8 else 0)+(.95 if i==8 else 0)+(.0 if i else .35)
            for esp in(1,):
                p=(r*math.cos(math.radians(a)),-PROF[i],esp*r*math.sin(math.radians(a))); x,y,s=proyectar(p)
                if not(0<=x<w and 0<=y<h): continue
                if abs(T[int(y),int(x)]-np.linalg.norm(np.array(p)-CAM))>.4: continue
                cola.append((-p[2],f,x,y,s*tam,i))
for _,f,x,y,s,i in sorted(cola,key=lambda c:c[0]): f(Dib(img,x,y,s,[.62,.62,.7,.82,.8,.92,.9,.9,1][i]))
img=ImageChops.screen(img,halo.filter(ImageFilter.GaussianBlur(26)).point(lambda v:int(v*.8)))
# resplandor del fondo y viñeta
g=np.zeros((h//8,w//8),np.float32); gx,gy=np.meshgrid(np.arange(w//8)*8,np.arange(h//8)*8); fx,fy,_=proyectar((0,-8.6,0))
q=np.exp(-(((gx-fx)/(.115*w))**2+((gy-fy+.03*h)/(.17*h))**2)); q=q*.42
resp=Image.fromarray((q[...,None]*np.array([90,225,215])).clip(0,255).astype(np.uint8)).resize((w,h),Image.BICUBIC); img=ImageChops.screen(img,resp)
im=np.asarray(img.resize((W,H),Image.LANCZOS)).astype(np.float32); xx=np.linspace(0,1,W)[None,:]; yy=np.linspace(0,1,H)[:,None]
vi=np.clip(.10+1.15*np.clip((xx-.10)/.42,0,1)**1.25,0,1)*np.clip(1.06-.75*np.clip(yy-.72,0,1)-.55*np.clip(.16-yy,0,1),0,1); im=im*vi[...,None]+np.array([9,10,14])*(1-vi[...,None])
im+=rng.normal(0,1.2,im.shape[:2])[...,None]; Image.fromarray(im.clip(0,255).astype(np.uint8)).save(G+'menu_pozo.png',optimize=True)

# --- Los dos hermanos ---------------------------------------------------------------------------
def arma(nombre,escala):                                    # dibuja el modelo real del arma, visto de lado
    m=json.load(open(A+f'models/item/{nombre}.json')); tex=Image.open(A+f'textures/item/{nombre}.png').convert('RGBA'); K=escala; pts=[]; caras=[]
    for e in m['elements']:
        (x0,y0,z0),(x1,y1,z1)=e['from'],e['to']; r=e.get('rotation'); uv=e['faces'].get('north',e['faces'].get('south'))['uv']; tw,th=tex.size
        q=[(x0,y0),(x1,y0),(x1,y1),(x0,y1)]
        if r and r['axis']=='z':
            a=math.radians(r['angle']); ox,oy=r['origin'][:2]; q=[(ox+(x-ox)*math.cos(a)-(y-oy)*math.sin(a),oy+(x-ox)*math.sin(a)+(y-oy)*math.cos(a)) for x,y in q]
        rec=tex.crop((int(min(uv[0],uv[2])/16*tw),int(min(uv[1],uv[3])/16*th),max(int(min(uv[0],uv[2])/16*tw)+1,math.ceil(max(uv[0],uv[2])/16*tw)),max(int(min(uv[1],uv[3])/16*th)+1,math.ceil(max(uv[1],uv[3])/16*th))))
        caras.append((max(z0,z1),q,rec,r and r['axis']=='z' and r['angle'] or 0)); pts+=q
    x0=min(p[0] for p in pts)-1; x1=max(p[0] for p in pts)+1; y0=min(p[1] for p in pts)-1; y1=max(p[1] for p in pts)+1
    im=Image.new('RGBA',(int((x1-x0)*K),int((y1-y0)*K)))
    for _,q,rec,a in sorted(caras,key=lambda c:c[0]):
        lw=math.dist(q[0],q[1])*K; lh=math.dist(q[1],q[2])*K; s=rec.resize((max(1,round(lw)),max(1,round(lh))),Image.NEAREST).rotate(a,Image.BICUBIC,expand=True)
        cx=sum(p[0] for p in q)/4; cy=sum(p[1] for p in q)/4; im.alpha_composite(s,(max(0,round((cx-x0)*K-s.width/2)),max(0,round((y1-cy)*K-s.height/2))))
    return im
FW,FH=1600,900; fr=Image.new('RGBA',(FW*2,FH*2)); 
def forma(q,color,luzc,desde,sem,pliegues=9,fuerza=1.0):    # tela o piedra con pliegues, relieve y luz de contorno del pozo
    m=Image.new('L',fr.size); ImageDraw.Draw(m).polygon([(x*2,y*2) for x,y in q],fill=255)
    xs=[p[0]*2 for p in q]; ys=[p[1]*2 for p in q]; b=(max(0,int(min(xs))-4),max(0,int(min(ys))-4),min(fr.width,int(max(xs))+4),min(fr.height,int(max(ys))+4))
    ma=np.asarray(m.crop(b)).astype(np.float32)/255; hh,ww=ma.shape; yy,xx=np.mgrid[0:hh,0:ww].astype(np.float32)
    cx=ww/2; k=(xx-cx)/(.35+.65*yy/hh)/ww; pl=np.sin(k*pliegues*3.6+9*fbm(xx/120,yy/520,sem,3))*.5+.5 if pliegues else fbm(xx/60,yy/44,sem,4)
    base=np.array(color,np.float32)*(.45+.65*pl[...,None]**1.6*np.clip(yy/hh*1.5,.25,1)[...,None])*(.75+.5*fbm(xx/22,yy/22,sem+5,3))[...,None]
    d=np.asarray(m.crop(b).filter(ImageFilter.GaussianBlur(9))).astype(np.float32)/255
    gy,gx=np.gradient(d); hacia=np.array(desde,np.float32)-np.array([b[0],b[1]]); vx,vy=hacia[0]-xx,hacia[1]-yy; n=np.hypot(vx,vy)+1
    canto=np.clip(-(gx*vx+gy*vy)/n*26,0,1)*fuerza
    c=np.clip(base+canto[...,None]*np.array(luzc,np.float32),0,255); fr.alpha_composite(Image.fromarray(np.dstack([c,ma*255]).astype(np.uint8),'RGBA'),(b[0],b[1]))
POZO=(1064*2,640*2); TEAL=(120,225,215); OC=(225,150,80)
def suave(q,n=8):                                           # curva cerrada de Catmull-Rom
    r=[]
    for i in range(len(q)):
        a,b,c,d=(np.array(q[(i+j)%len(q)],float) for j in(-1,0,1,2))
        for t in np.linspace(0,1,n,endpoint=False): r.append(tuple(.5*(2*b+(c-a)*t+(2*a-5*b+4*c-d)*t*t+(3*b-a-3*c+d)*t**3)))
    return r
roca=[(700,900)]+[(700+i*20,900-min(1,i/12)*(92+26*math.sin(i*.55)*.5+random.uniform(-7,7))) for i in range(47)]+[(1640,900)]
def poner(im,x,y,ang): 
    im=im.rotate(ang,Image.BICUBIC,expand=True); fr.alpha_composite(im,(int(x*2-im.width/2),int(y*2-im.height/2)))
def oscurecer(im,k):
    a=np.asarray(im).astype(np.float32).copy(); a[...,:3]*=k; return Image.fromarray(a.clip(0,255).astype(np.uint8),'RGBA')
seg=oscurecer(arma('segadora_2',19),.95); bad=oscurecer(arma('badajo_2',19),.95)
# Sepulturero: delgado, capucha en punta y capa rota
SX=1222; poner(seg.transpose(Image.FLIP_LEFT_RIGHT),SX+34,478,-7)
forma(suave([(SX-20,455),(SX+22,455),(SX+52,482),(SX+62,560),(SX+72,690),(SX+92,828),(SX+60,812),(SX+40,834),(SX+14,814),(SX-12,836),(SX-38,814),(SX-66,832),(SX-82,818),(SX-62,690),(SX-54,560),(SX-46,482)]),(44,47,54),TEAL,POZO,70,8)
forma(suave([(SX-2,372),(SX+22,392),(SX+34,430),(SX+40,474),(SX+10,492),(SX-24,488),(SX-38,470),(SX-32,424),(SX-20,390)]),(54,57,64),TEAL,POZO,71,3)
forma(suave([(SX+38,505),(SX+66,540),(SX+74,600),(SX+58,612),(SX+40,570)]),(50,53,60),TEAL,POZO,75,3)
# Campanero: ancho, hombreras y capa corta
KX=1408; poner(bad,KX+122,560,-7)
for l in(-1,1): forma(suave([(KX+l*12,720),(KX+l*50,720),(KX+l*52,780),(KX+l*60,834),(KX+l*14,836)]),(40,32,28),OC,POZO,80+l,3)
forma(suave([(KX-34,452),(KX+34,452),(KX+82,488),(KX+88,570),(KX+80,660),(KX+90,768),(KX+50,756),(KX+24,776),(KX-10,758),(KX-46,778),(KX-86,762),(KX-78,660),(KX-88,570),(KX-82,488)]),(70,50,40),OC,POZO,82,7)
for l in(-1,1): forma(suave([(KX+l*30,458),(KX+l*72,464),(KX+l*102,500),(KX+l*98,534),(KX+l*62,522),(KX+l*36,494)]),(98,82,64),OC,POZO,84+l,2,1.2)
forma(suave([(KX,378),(KX+30,390),(KX+40,426),(KX+36,462),(KX,478),(KX-36,462),(KX-40,426),(KX-30,390)]),(72,54,44),OC,POZO,88,3)
forma(suave([(KX+74,520),(KX+104,540),(KX+112,612),(KX+92,630),(KX+70,590)]),(66,48,40),OC,POZO,86,3)
forma(roca,(34,33,38),TEAL,POZO,90,0,.8)
f=fr.resize((FW,FH),Image.LANCZOS); f=f.crop((680,180,1600,900)); f.save(G+'menu_hermanos.png',optimize=True)

for n in('pozo','hermanos','titulo'): json.dump({'texture':{'blur':True,'clamp':True}},open(G+f'menu_{n}.png.mcmeta','w'))

# --- Letra y título -------------------------------------------------------------------------------
if len(sys.argv)>2 and os.path.isdir(sys.argv[2]):
    from fontTools.ttLib import TTFont
    for peso,nom in((600,'cinzel'),(900,'cinzel_negra')):
        t=TTFont(sys.argv[2]+f'/files/cinzel-latin-{peso}-normal.woff2'); t.flavor=None; t.save(A+f'font/{nom}.ttf')
    open(A+'font/licencia_cinzel.txt','w').write(open(sys.argv[2]+'/LICENSE').read())
    for nom in('cinzel',): json.dump({'providers':[{'type':'ttf','file':f'nueveabismos:{nom}.ttf','size':11,'oversample':6,'shift':[0,1]},{'type':'reference','id':'minecraft:default'}]},open(A+'font/titulo.json','w'),indent=1)
tw,th=1000,470; m=Image.new('L',(tw*2,th*2)); d=ImageDraw.Draw(m)
def linea(txt,tam,y,ancho):
    f=ImageFont.truetype(A+'font/cinzel_negra.ttf',tam); tot=sum(f.getlength(c) for c in txt); e=(ancho-tot)/(len(txt)-1); x=60
    for c in txt: d.text((x,y),c,font=f,fill=255); x+=f.getlength(c)+e
linea('NUEVE',330,10,1500); linea('ABISMOS',400,360,1860)
a=np.asarray(m).astype(np.float32)/255; yy,xx=np.mgrid[0:th*2,0:tw*2].astype(np.float32)
gr=np.abs(fbm(xx/170,yy/170,100,5)-.48); a*=np.clip((gr-.006)/.006,0,1)*np.where(fbm(xx/16,yy/16,110,3)<.17,0,1)     # grietas y desgaste
mm=Image.fromarray((a*255).astype(np.uint8)); bl=np.asarray(mm.filter(ImageFilter.GaussianBlur(7))).astype(np.float32)/255; gy,gx=np.gradient(bl); rel=np.clip(-(gx+gy*1.4)*22,-1,1)
arr=yy<395; t=np.where(arr,(yy-60)/300,(yy-440)/330).clip(0,1)[...,None]
c=np.where(arr[...,None],np.array([240,234,216])*(1-t)+np.array([142,136,128])*t,np.array([255,214,128])*(1-t)+np.array([168,84,30])*t)*(.82+.32*fbm(xx/30,yy/30,120,4))[...,None]+rel[...,None]*70
s=Image.new('RGBA',mm.size); som=Image.new('L',mm.size); som.paste(mm,(6,9)); som=som.filter(ImageFilter.GaussianBlur(9)); s.putalpha(som.point(lambda v:int(v*.85)))
s.alpha_composite(Image.fromarray(np.dstack([c.clip(0,255),a*255]).astype(np.uint8),'RGBA')); s.resize((tw,th),Image.LANCZOS).save(G+'menu_titulo.png',optimize=True)
