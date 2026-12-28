"""Modelos finales de las cuatro armas, con sus tres formas.
Uso: python3 herramientas/armas.py <carpeta de recursos>
Cada cara tiene su propio trozo de textura (2 píxeles por unidad), con bordes y desgaste pintados a su medida."""
import sys, os, json, math
import numpy as np
from PIL import Image

DENSIDAD = 2
PALETAS = {
 'raiz':   [(30,21,19),(46,32,26),(66,46,35),(90,65,47),(118,89,64)],
 'viva':   [(27,34,27),(42,54,38),(62,78,50),(88,106,66),(124,140,88)],
 'hueso':  [(98,80,62),(140,121,94),(178,161,128),(208,194,161),(233,224,197)],
 'filo':   [(170,154,124),(202,189,158),(225,215,188),(241,235,214),(252,249,236)],
 'anima':  [(52,150,138),(92,196,178),(143,227,208),(194,247,234),(240,255,251)],
 'hierro': [(32,32,38),(51,51,58),(74,73,80),(102,100,106),(140,137,140)],
 'oxido':  [(30,27,30),(48,42,43),(70,62,61),(96,84,79),(126,113,106)],
 'bronce': [(62,38,22),(101,65,32),(147,101,50),(192,144,76),(235,198,124)],
 'cuero':  [(30,18,16),(47,28,22),(70,43,31),(95,62,43),(122,84,58)],
 'brasa':  [(156,38,14),(218,82,24),(248,142,46),(255,202,100),(255,243,192)],
 'carbon': [(28,24,26),(44,38,38),(64,56,54),(92,82,77),(134,122,113)],
 'tendon': [(110,90,70),(146,124,96),(178,156,124),(204,186,154),(226,212,184)],
 'hueco':  [(6,10,12),(9,14,16),(12,18,20),(15,22,24),(18,26,28)],
}
BRILLAN = {'anima','brasa'}

def ruido(rng, h, w, paso):
    """Ruido suave: una rejilla gruesa interpolada."""
    g = rng.random((h//paso+2, w//paso+2)); y = np.arange(h)/paso; x = np.arange(w)/paso
    j, i = y.astype(int), x.astype(int); fy, fx = (y-j)[:,None], (x-i)[None,:]
    return (g[j][:,i]*(1-fy)*(1-fx)+g[j+1][:,i]*fy*(1-fx)+g[j][:,i+1]*(1-fy)*fx+g[j+1][:,i+1]*fy*fx)

def pintar(mat, w, h, veta, rng):
    """veta: 'u' o 'v' si el lado largo de la pieza corre por la cara; None en los extremos."""
    if veta == 'u': return pintar(mat, h, w, 'v', rng).transpose(1,0,2)
    v = .34+.3*ruido(rng,h,w,5)+.12*(rng.random((h,w))-.5)
    color = None
    if mat in ('raiz','viva','carbon','tendon','hueso') and veta:
        fibra = rng.random(w)[None,:]
        v += (.34 if mat != 'hueso' else .16)*(fibra-.5)
    if mat == 'cuero':
        for y in range(h):
            for x in range(w):
                k = (y+x//2)%4; v[y,x] += (-.3 if k == 3 else .12 if k == 0 else 0)
    if mat in ('hueso','filo'): v += .16
    if mat == 'brasa' or mat == 'anima':
        v = .45+.5*(ruido(rng,h,w,3)-.35)
        if min(w,h) > 3:
            c = np.minimum.outer(np.minimum(np.arange(h),np.arange(h)[::-1]), np.full(w,99)); d = np.minimum(np.arange(w),np.arange(w)[::-1])
            v += .09*np.minimum(np.minimum(c,d[None,:]),4)
    elif min(w,h) >= 3:                      # canto iluminado arriba y a la izquierda, sombra abajo y a la derecha
        v[0,:] += .2; v[:,0] += .14; v[-1,:] -= .2; v[:,-1] -= .14
    # grietas y muescas
    if mat in ('hueso','carbon','raiz','oxido','hierro') and w*h > 40:
        for _ in range(max(1,w*h//170)):
            x, y = rng.integers(w), rng.integers(h)
            for _ in range(rng.integers(3,8)):
                if 0 <= x < w and 0 <= y < h: v[y,x] -= .3
                y += 1; x += rng.integers(-1,2)
    pal = np.array(PALETAS[mat]); out = pal[np.clip((v*5).astype(int),0,4)]
    if mat == 'oxido':
        m = ruido(rng,h,w,4)+.25*rng.random((h,w)); ox = np.array([(78,42,30),(112,60,36),(146,84,46)])
        s = m > .72; out[s] = ox[np.clip(((v+.1)*3.2).astype(int),0,2)][s]
    if mat == 'bronce':
        m = ruido(rng,h,w,4)+.2*rng.random((h,w)); out[m > .92] = (84,122,98)       # verdín
        if veta and w >= 5 and h >= 8 or not veta and min(w,h) >= 7:                 # grabado en zigzag
            for y in range(2,h-2):
                x = w//2+(abs(y%6-3)-1); out[y,min(w-2,max(1,x))] = pal[0]
    return out

class Modelo:
    def __init__(self, semilla): self.e = []; self.semilla = semilla; self.n = 0
    def caja(self, a, b, mat, rot=None):
        self.n += 1; j = (self.n%7)*.006          # evita caras exactamente superpuestas
        self.e.append(([min(p,q)-j for p,q in zip(a,b)],[max(p,q)+j for p,q in zip(a,b)],mat,rot))
    def centro(self, c, t, mat, eje=None, ang=0, org=None):
        self.caja([c[i]-t[i]/2 for i in range(3)],[c[i]+t[i]/2 for i in range(3)],mat,(eje,ang,org or c) if eje and ang else None)
    def tramo(self, p, ang, largo, w, d, mat, z=8, lado=0, extra=None):
        """Pieza desde p en la dirección ang (múltiplo de 22,5) del plano XY. Devuelve el final."""
        r = math.radians(ang); fin = (p[0]+math.cos(r)*largo, p[1]+math.sin(r)*largo)
        x = (p[0]+fin[0])/2-math.sin(r)*lado; y = (p[1]+fin[1])/2+math.cos(r)*lado
        l = largo+(w*.36 if extra is None else extra); a = (ang+90)%180-90
        if abs(a) <= 45: self.centro((x,y,z),(l,w,d),mat,'z',a)
        else: self.centro((x,y,z),(w,l,d),mat,'z',a-90 if a > 0 else a+90)
        return fin
    def curva(self, p, tramos, mat, z=8):
        for t in tramos: p = self.tramo(p,*t,mat,z=z)
        return p
    def octo(self, y0, y1, r, mat, c=(8,8)):
        k = r*.414
        for g in (0,45):
            for a,b in ((r,k),(k,r)):
                self.centro((c[0],(y0+y1)/2,c[1]),(2*a,y1-y0,2*b),mat,'y',g)
    def espiral(self, y0, y1, r, g, mat, cara=0, c=(8,8), ancho=None):
        """Tira que sube enroscada en una columna de medio lado r."""
        y = y0; k = cara; w = ancho or g; l = 2*r*1.414+g*.6
        while y+2*r <= y1+.01:
            m = y+r; q = r+g/2-.12
            if k%4 == 0: self.centro((c[0],m,c[1]+q),(l,w,g),mat,'z',45)
            if k%4 == 1: self.centro((c[0]+q,m,c[1]),(g,l,w),mat,'x',-45)
            if k%4 == 2: self.centro((c[0],m,c[1]-q),(l,w,g),mat,'z',-45)
            if k%4 == 3: self.centro((c[0]-q,m,c[1]),(g,l,w),mat,'x',45)
            y += 2*r; k += 1
    def alma(self, c, t, mirada=('z',1)):
        """Ánima: llama con dos cuencas vacías y una cola."""
        x,y,z = c
        self.centro(c,(t,t*1.1,t),'anima'); self.centro((x,y+t*.72,z),(t*.6,t*.5,t*.6),'anima'); self.centro((x+t*.15,y+t*1.1,z),(t*.28,t*.45,t*.28),'anima')
        for s in (-1,1):
            for f in (-1,1):
                self.centro((x+s*t*.24,y+t*.08,z+f*t*.5),(t*.2,t*.34,.12),'hueco'); self.centro((x+f*t*.5,y+t*.08,z+s*t*.24),(.12,t*.34,t*.2),'hueco')
    def guardar(self, A, nombre, vistas):
        rng = np.random.default_rng(self.semilla); caras = []; els = []
        for a,b,mat,rot in self.e:
            t = [b[i]-a[i] for i in range(3)]; largo = max(range(3),key=lambda i:t[i])
            assert all(-16 <= v <= 32 for v in a+b), (nombre,a,b)
            e = {'from':[round(v,3) for v in a],'to':[round(v,3) for v in b],'faces':{}}
            if rot: e['rotation'] = {'angle':rot[1],'axis':rot[0],'origin':[round(v,3) for v in rot[2]]}
            if mat in BRILLAN: e['shade'] = False; e['neoforge_data'] = {'block_light':15,'sky_light':15}
            for lados,u,v in ((('north','south'),0,1),(('east','west'),2,1),(('up','down'),0,2)):
                w,h = (max(1,round(t[k]*DENSIDAD)) for k in (u,v)); veta = 'u' if largo == u else 'v' if largo == v else None
                caras.append((pintar(mat,w,h,veta,rng),e,lados))
            els.append(e)
        for tam in (64,128,256):
            pos = self.repartir(caras,tam)
            if pos: break
        im = np.zeros((tam,tam,4),np.uint8); f = 16/tam
        for (px,e,lados),(x,y) in zip(caras,pos):
            h,w = px.shape[:2]; im[y:y+h,x:x+w,:3] = px; im[y:y+h,x:x+w,3] = 255
            for l in lados: e['faces'][l] = {'uv':[round(q,4) for q in ((x+.02)*f,(y+.02)*f,(x+w-.02)*f,(y+h-.02)*f)],'texture':'#t'}
        for d in ('models/item','textures/item'): os.makedirs(A+d,exist_ok=True)
        # el relleno repite un tono del arma para que los mipmaps no saquen bordes negros
        vacio = im[...,3] == 0; im[vacio] = (*(int(c) for c in im[~vacio][:,:3].mean(0)),255)
        Image.fromarray(im).save(A+f'textures/item/{nombre}.png'); r = f'nueveabismos:item/{nombre}'
        modelo = {'texture_size':[tam,tam],'textures':{'t':r,'particle':r},'elements':els,'display':vistas}
        if nombre in ARMAS: modelo['overrides'] = [{'predicate':{'custom_model_data':n},'model':f'nueveabismos:item/{nombre}_{n}'} for n in (2,3)]  # la forma viaja en el objeto
        json.dump(modelo,open(A+f'models/item/{nombre}.json','w'))
        print(f'{nombre}: {len(els)} piezas, textura {tam}')
    @staticmethod
    def repartir(caras, tam):
        orden = sorted(range(len(caras)),key=lambda i:-caras[i][0].shape[0]); pos = [None]*len(caras); x = y = fila = 0
        for i in orden:
            h,w = caras[i][0].shape[:2]
            if x+w > tam: x = 0; y += fila; fila = 0
            if w > tam or y+h > tam: return None
            pos[i] = (x,y); x += w; fila = max(fila,h)
        return pos

# --- Segadora -----------------------------------------------------------------------------
def segadora(n):
    m = Modelo(11+n); mango = 'raiz' if n < 2 else 'viva' if n == 2 else 'raiz'
    # mango torcido: la zona de las manos queda recta en el centro
    q = m.curva((8,-11),[(112.5,3,1.5,1.5),(90,3,1.6,1.6),(67.5,3,1.7,1.7),(90,12,1.7,1.7),(67.5,2.6,1.7,1.7),(90,5,1.8,1.8),(112.5,2.6,1.9,1.9),(90,4.5,2.2,2.2)],'raiz')
    m.tramo((7.6,-7),225,2.6,.7,.7,'raiz'); m.tramo((8.9,13.5),45,2.4,.7,.7,'raiz')                # raicillas partidas
    m.tramo((8.9,19),22.5,2,.6,.6,'raiz',z=8.3); m.tramo((7,-9.5),292.5,3.4,.6,.6,'raiz',z=7.4)
    m.espiral(-2,10.5,.95,.55,mango if n < 3 else 'viva',ancho=.7)
    m.octo(-12.4,-10.8,1.3,'hueso'); m.octo(-13.6,-12.2,.8,'hueso')
    # cabeza: articulación de hueso atada con raíces
    m.centro((7.9,24.6,8),(3.6,3,3),'hueso'); m.centro((9.5,25.6,8),(2.2,2.4,3.6),'hueso'); m.centro((9.6,23.6,8),(1.8,1.6,2.8),'hueso')
    for y,a in ((21.4,22.5),(22.3,-22.5),(23.3,22.5)): m.centro((7.9,y,8),(3.5,.6,3.4),mango,'z',a)
    ext = 1 if n == 1 else 1.05 if n == 2 else 1.08
    # se afila poco a poco hasta acabar en punta, algo vuelta hacia dentro
    forma = [(157.5,3.6*ext,3.1),(180,4.4*ext,3.8),(202.5,4.6*ext,3.4),(225,4*ext,2.7),(247.5,3.3*ext,2),(270,2.6,1.3),(292.5,2,.7),(292.5,1.3,.3)]
    def hoja(p, forma, esc, z=8, brillo=n >= 2, puas=False):
        for i,(ang,l,w) in enumerate(forma):
            w *= esc; l *= esc; d = (1.5-.13*i)*esc
            m.tramo(p,ang,l,w,d,'hueso',z=z)
            m.tramo(p,ang,l,min(.8,w*.5)*esc,d+.5,'hueso',z=z,lado=-w*.42) if w > .6 else None                                  # nervio exterior
            m.tramo(p,ang,l,min(.9,w*.7)*esc,min(.5,d*.8),'filo',z=z,lado=w*.5+min(.25,w*.2))                                    # filo
            if brillo: m.tramo(p,ang,l,.45,.3,'anima',z=z,lado=w*.5+min(.85,w*.55)*esc)
            r = math.radians(ang); c = (p[0]+math.cos(r)*l/2+math.sin(r)*w*.55, p[1]+math.sin(r)*l/2-math.cos(r)*w*.55)
            if puas and i < 5:                                                                     # vértebras del lomo
                m.tramo(c,ang-90,1.7-.15*i,1.5,1.7,'hueso',z=z); m.tramo(c,ang-67.5,3-.3*i,.7,.7,'hueso',z=z)
                for s in (-1,1): m.centro((c[0],c[1],z+s*1.2),(.8,.8,1),'hueso')
            p = (p[0]+math.cos(r)*l,p[1]+math.sin(r)*l)
        return p
    hoja((7,24.8),forma,1,puas=n == 3)
    m.tramo((10,25.2),22.5,3,1.3,1.2,'hueso'); m.tramo((12.6,26.2),-22.5 if n == 1 else 45,1.8,.7,.8,'filo')  # espolón trasero
    if n >= 2:                                                                                     # raíces que abrazan la hoja
        for s in (-1,1):
            z = 8+s*1.05
            for x,y,a,l in ((4.9,25.6,67.5,5),(1.6,26.1,112.5,5.4),(-2.3,25.6,90,5.2),(-6.2,23.2,135,4.8)):
                r = math.radians(a); m.tramo((x-math.cos(r)*l/2,y-math.sin(r)*l/2),a,l,.65,.6,'viva',z=z)
                if s > 0:
                    for e in (-1,1): m.centro((x+e*math.cos(r)*l*.5,y+e*math.sin(r)*l*.5,8),(.8,.7,2.6),'viva')
            m.tramo((5.6,27.6),180,3.6,.5,.5,'viva',z=z); m.tramo((.8,23.6),202.5,3.2,.5,.5,'viva',z=z)
        m.espiral(11.6,19.5,1.05,.55,'viva',cara=1,ancho=.7); m.espiral(-9,-3,1,.55,'viva',cara=2,ancho=.7)
        for x,y,z in ((9.4,14,8.9),(6.6,17.4,8.6),(9.3,-1,7.4),(3,26.2,9.3),(-2.6,25.6,6.8),(6.8,-6.4,8.9)): m.centro((x,y,z),(.8,.8,.8),'anima','y',45)
    if n == 3:
        hoja((7.2,20.2),[(180,3.2,2.3),(202.5,3.6,2.5),(225,3.2,2),(247.5,2.6,1.4),(270,2,.8),(292.5,1.2,.35)],1)              # segunda costilla
        for y in (12.2,14.4,16.6): m.octo(y,y+.9,1.5,'hueso'); m.centro((9.9,y+.5,8),(1.6,.6,.7),'hueso','z',22.5)
        # jaula de raíces sobre la cabeza, con un ánima dentro
        for s in (-1,1):
            for x,a in ((6.7,112.5),(9.6,67.5)): r = m.tramo((x,25.6),a,2.6,.6,.6,'viva',z=8+s*1.5); m.tramo(r,180-a,2.4,.6,.6,'viva',z=8+s*1.2)
        m.alma((8.1,28,8),1.9)
        m.alma((.6,21.4,8),1.2)
    return m

# --- Badajo -------------------------------------------------------------------------------
def badajo(n):
    m = Modelo(31+n); h = 'oxido' if n == 1 else 'hierro'
    m.octo(-10,18,.85 if n < 3 else .95,h)
    for y in np.arange(-7,3.6,1.5): m.octo(y,y+1.3,1.25+(.12 if int(y*2)%2 else 0),'cuero')
    m.tramo((9,-6.6),292.5,3,.6,.3,'cuero',z=8.6); m.tramo((9.2,-6.4),270,3.8,.5,.3,'cuero',z=7.5)  # tiras sueltas
    m.octo(4,5,1.5,'bronce' if n > 1 else h); m.octo(-8,-7.1,1.5,'bronce' if n > 1 else h)
    # argolla: a la base le falta un trozo
    p = (7.1,-10)
    for i,a in enumerate((225,270,315,0,45,90,135)):
        q = m.tramo(p,a,1.75,.8,.9,h) if not (n == 1 and i in (4,5)) else (p[0]+math.cos(math.radians(a))*1.75,p[1]+math.sin(math.radians(a))*1.75)
        p = q
    if n < 3:
        m.octo(14,15.2,1.5,h); m.octo(17,18.2,1.9,h)
        for y0,y1,r in ((18,19.6,2.5),(19.6,21.6,3.5),(21.6,24,4.5),(24,27.6,5.2),(27.6,29.4,4.4),(29.4,30.6,3),(30.6,31.6,1.6)): m.octo(y0,y1,r,h)
        if n == 1:
            m.octo(20.9,21.7,3.95,h)
            for c,t,a in (((3.2,25.6,9.4),(1,2.4,2.2),22.5),((9,27,3.2),(2.6,1.6,.9),-22.5),((12.9,23.9,7),(.8,2,2),22.5)): m.centro(c,t,'oxido','x' if t[0] < t[2] else 'z',a)  # abolladuras
        else:
            m.octo(24.9,26.8,5.6,'bronce'); m.octo(20.4,21.5,3.95,'bronce'); m.octo(29.2,30.1,3.7,'bronce'); m.octo(9,10.4,1.4,'bronce'); m.octo(12,12.7,1.3,'bronce')
            for i in range(8):                                                                     # remaches
                a = math.radians(45*i); m.centro((8+math.cos(a)*5.6,25.85,8+math.sin(a)*5.6),(.8,.8,.8),'bronce','y',45 if i%2 else 0)
            for f in (-1,1):                                                                       # grietas encendidas
                z = 8+f*4.62; p = (8.4,19.8)
                m.curva((7.4+f,21.9),[(67.5,1.6,.5,.7),(112.5,1.5,.45,.7)],'brasa',z=z); m.curva((8.6-f,27),[(112.5,1.2,.45,1.4),(67.5,1.4,.4,1.2)],'brasa',z=8+f*4.4)
                m.curva((7.4+f,27.2),[(90,.9,.4,.9)],'brasa',z=8+f*4.9)
                x = 8+f*4.62
                m.centro((x,22.6,8.6),(.7,1.9,.5),'brasa','x',22.5); m.centro((x,23.8,8.3),(.7,1.4,.45),'brasa','x',-45); m.centro((8+f*4.4,28.3,7.4),(1,1.8,.45),'brasa','x',22.5)
            m.octo(18.1,18.5,2.65,'brasa')
    else:
        m.octo(8.4,9.6,1.6,'bronce'); m.octo(11.6,12.6,1.5,'bronce'); m.octo(13.6,14.4,1.6,'bronce')
        for k in range(4): m.centro((8,16.2,8),(3.2,2.6,.7),'hierro','y',(0,45,-45,0)[k]) if k < 3 else m.centro((8,16.2,8),(.7,2.6,3.2),'hierro')
        m.octo(17.4,18.8,2.6,'hierro'); m.octo(18.6,19.5,3.4,'bronce')
        # núcleo ardiendo
        m.octo(19.4,21.4,2.8,'brasa'); m.octo(21.4,26.2,3.7,'brasa'); m.octo(26.2,28.4,2.7,'brasa'); m.octo(28.4,30.2,1.5,'brasa'); m.centro((8.6,30.8,8),(.9,1.6,.9),'brasa','z',22.5)
        # ocho gajos de campana, separados por ranuras de fuego y rotos a distinta altura
        alto = (30.4,27.6,24.6,29.6,30,28.6,31,26.4)
        for i in range(8):
            a = math.radians(45*i); g = {0:0,1:-45,2:0,3:45}[i%4]; largo_z = i%4 == 0 or i%4 == 1
            def gajo(y0,y1,r,w,g_,mat):
                y1 = min(y1,alto[i])
                if y1-y0 < .3: return
                c = (8+math.cos(a)*r,(y0+y1)/2,8+math.sin(a)*r); recto = i%2 == 0
                if recto: m.centro(c,(g_,y1-y0,w) if i%4 == 0 else (w,y1-y0,g_),mat)
                else: m.centro(c,(g_,y1-y0,w),mat,'y',-45 if i%4 == 1 else 45)
            gajo(19.2,21,3.5,2.6,1,'hierro'); gajo(21,23.4,4.5,2.7,1.1,'hierro'); gajo(23.4,24.8,5,3,1.3,'bronce'); gajo(24.8,28.2,5.3,2.8,1.1,'hierro'); gajo(28.2,31.4,6.1,3.1,1.2,'bronce' if i%3 else 'hierro')
        # esquirlas suspendidas
        for c,t,e,g in (((1.4,29.6,4.4),(1,1.6,.8),'z',22.5),((14.2,30.6,11.8),(1.2,1,.8),'z',45),((12.8,31,3),(.8,1.2,.8),'x',22.5)): m.centro(c,t,'hierro',e,g)
        for c in ((2.2,31,10),(11.4,31.3,13)): m.centro(c,(.6,.6,.6),'brasa','y',45)
    return m

# --- Farol --------------------------------------------------------------------------------
def farol(n):
    m = Modelo(51+n); h = 'oxido' if n == 1 else 'hierro'
    # asa y cadena; la mano sujeta en y=8
    m.curva((5.6,5.4),[(90,2,.8,.9),(45,1.4,.8,.9),(0,2.8,.9,1.1),(315,1.4,.8,.9),(270,2,.8,.9)],h)
    m.centro((8,5.3,8),(5.6,.8,.9),h)
    m.centro((8,3.9,8),(.6,2.6,1.7),h); m.centro((8,2.5,8),(1.7,2,.6),h)
    if n == 1:
        m.centro((8,1.3,8),(2.6,1,2.6),h); m.centro((8,.4,8),(5,1.2,5),h,'z',0); m.centro((8.1,-.6,8),(7.4,1,7.4),h,'z',0); m.centro((8.2,-1.5,8),(9,.9,9),h)
        m.centro((11.9,-1.9,11.6),(1.8,.8,2),h,'z',-22.5)                                          # alero doblado
        for x,z,e,a in ((4.7,4.7,None,0),(11.3,4.7,'z',0),(4.7,11.3,None,0),(11.3,11.3,'z',0)): m.centro((x,-4.4,z),(1,5.2,1),h,e,a)
        m.centro((8,-4.4,4.6),(.6,5.2,.6),h); m.centro((7.6,-4.4,11.4),(.6,5.4,.6),h,'z',22.5); m.centro((4.6,-4.4,8),(.6,5.2,.6),h)  # barrotes: uno torcido y otro perdido
        m.centro((8,-3.9,4.6),(6,.5,.5),h); m.centro((4.6,-3.9,8),(.5,.5,6),h)
        m.octo(-7.1,-6.5,2,'cuero'); m.alma((8,-5,8),2.4)
        m.centro((8,-7.4,8),(9,1,9),h); m.centro((8,-7.7,8),(7.6,.62,7.6),h)
        m.centro((12.3,-5.4,8.4),(.5,2.2,2.4),h,'x',22.5)                                          # chapa remachada
    if n >= 2:
        r = 4 if n == 2 else 4.4
        # tejado de capilla: dos aguas cruzadas, con aguja
        for s in (-1,1):
            m.centro((8+s*2.5,-.5,8),(6.6,.8,2*r+1.2),h,'z',-45*s); m.centro((8,-.5,8+s*2.5),(2*r+1.1,.8,6.6),h,'x',45*s)
        m.centro((8,1.7,8),(2.2,1.6,2.2),h); m.centro((8,2.4,8),(3,.6,3),'bronce')
        for f in (-1,1):                                                                           # hastiales y rosetón
            z = 8+f*r
            for i in range(4): m.centro((8,-2.2+i*.8,z),(6.4-i*1.7,.82,.6),h); m.centro((z,-2.2+i*.8,8),(.6,.82,6.4-i*1.7),h)
            m.centro((8,-1.5,8+f*(r+.3)),(1.3,1.3,.3),'anima','z',45); m.centro((8+f*(r+.3),-1.5,8),(.3,1.3,1.3),'anima','x',45)
        for x in (-1,1):
            for z in (-1,1):                                                                       # contrafuertes con pináculo
                X,Z = 8+x*r,8+z*r; m.centro((X,-4.6,Z),(1.3,5.4,1.3),h); m.centro((X+x*.3,-6.3,Z+z*.3),(1.6,1.8,1.6),h)
                m.centro((X,-1.5,Z),(1.6,.6,1.6),'bronce'); m.centro((X,-.4,Z),(1,1.8,1),h); m.centro((X,.9,Z),(.5,1.2,.5),h)
        m.centro((8,-7.5,8),(2*r+2.2,1,2*r+2.2),h); m.centro((8,-6.8,8),(2*r+1.2,.6,2*r+1.2),'bronce')
        def arco(z, eje):                                                                          # ventana ojival
            for s in (-1,1):
                if eje == 'z': m.centro((8+s*.95,-2.95,z),(2.3,.5,.5),h,'z',-45*s)
                else: m.centro((z,-2.95,8+s*.95),(.5,.5,2.3),h,'x',45*s)
            m.centro((8,-4.6,z) if eje == 'z' else (z,-4.6,8),(.5,4,.5),h)
        for f in (-1,1):
            if n == 2 or f == -1: arco(8+f*r,'z')
            arco(8+f*r,'x')
        if n == 2:
            m.alma((7,-5.1,8.6),2.3); m.alma((9.7,-4.6,6.6),1.7); m.alma((6.2,-4.2,6.2),1.3); m.centro((9.6,-5.9,9.8),(1,1,1),'anima','y',45)
        else:
            m.alma((8,-4.9,7.6),3); m.alma((6,-4.2,5.6),1.4)
            # puertas abiertas al frente, con almas que se asoman
            for s in (-1,1):
                g = (8+s*3.7,-4.5,8+r+.2); c = (8+s*2.1,-4.5,8+r+.2)
                m.centro(c,(.5,4.4,.5),'bronce','y',45*s,g)
                for q in (-6.4,-2.6): m.centro((8+s*2.2,q,8+r+.2),(3.2,.6,.6),h,'y',45*s,g)
                for q in (.7,2.2,3.5): m.centro((8+s*q,-4.5,8+r+.2),(.5,4.2,.5),h,'y',45*s,g)
            m.alma((8.1,-5,13.3),2); m.centro((8.1,-5.7,11.4),(1,.9,2.4),'anima'); m.centro((7.6,-5.8,10),(.7,.7,1.6),'anima','y',22.5)
            m.alma((13.8,-3.2,8),1.4); m.centro((12.6,-3.7,8),(1.8,.6,.6),'anima')
            # corona de hierro
            for s in (-1,1):
                m.centro((8+s*3.4,1.2,8),(.8,1.1,7.4),'bronce'); m.centro((8,1.2,8+s*3.4),(7.4,1.1,.8),'bronce')
                for k,(q,al) in enumerate(((-3.4,2.8),(-1.15,1.6),(1.15,1.6),(3.4,2.8))):
                    m.centro((8+q,1.6+al/2,8+s*3.4),(.8,al,.8),h,'y',45); m.centro((8+q,1.9+al,8+s*3.4),(.4,.9,.4),'bronce','y',45)
                    if abs(q) < 3: m.centro((8+s*3.4,1.6+al/2,8+q),(.8,al,.8),h,'y',45)
                m.centro((8,1.2,8+s*3.85),(.9,.9,.3),'anima','z',45); m.centro((8+s*3.85,1.2,8),(.3,.9,.9),'anima','x',45)
    return m

# --- Arco ---------------------------------------------------------------------------------
def arco(n):
    m = Modelo(71+n); palas = [(90,2.8,2.2,2.4),(67.5,3.7,2.1,2.2),(67.5,3.2,1.8,2),(45,3.4,1.6,1.8),(67.5,2.6,1.3,1.5),(90,2,1.1,1.2)]
    m.octo(5.4,10.6,1.25,'cuero',c=(7.4,8)); m.octo(4.7,5.5,1.6,'hueso',c=(7.4,8)); m.octo(10.5,11.3,1.6,'hueso',c=(7.4,8))
    if n >= 2: m.centro((5.9,8,8),(.9,2,1),'brasa'); m.centro((6,8,8),(.8,3,1.6),'hueso')
    for s in (1,-1):
        A = lambda a: a if s > 0 else -a
        p = (7.4,8+s*2.4); nodos = [p]
        for i,(a,l,w,d) in enumerate(palas):
            p = m.tramo(p,A(a),l,w,d,'carbon'); nodos.append(p)
        punta = p
        # vetas claras y nudos de la madera quemada
        m.tramo(nodos[1],A(67.5),3,.6,2.6,'carbon',lado=s*.8); m.tramo(nodos[3],A(45),2.6,.5,2.1,'carbon',lado=s*.6)
        m.tramo((nodos[2][0]-.4,nodos[2][1]),A(112.5),1.8,.7,.8,'carbon')                          # rama cortada
        m.tramo(nodos[4],A(67.5),1.1,1.7,1.9,'tendon')                                             # atadura
        if n == 1:
            m.tramo(punta,A(112.5),1.3,.9,1,'carbon')
        if n >= 2:
            for i,(l,q) in enumerate(((2.2,.2),(2.6,-.35),(2,.3),(2.2,-.2))):                      # brasas en las grietas
                a,_,w,d = palas[i+1]; b = nodos[i+1]; r = math.radians(A(a)); b = (b[0]+math.cos(r)*.7,b[1]+math.sin(r)*.7)
                m.tramo(b,A(a),l,.45,d+.25,'brasa',lado=q,extra=0)
                m.tramo(b,A(a),l*.7,.35,.5,'brasa',lado=s*(w/2),extra=0)
            m.tramo(punta,A(90),1.8,1.5,1.6,'hueso'); u = m.tramo(punta,A(112.5),3,.9,.9,'hueso'); m.tramo(u,A(135),1.5,.5,.5,'filo')
            m.tramo(nodos[2],A(157.5),2.2,.8,.9,'hueso'); 
        if n == 3:                                                                                 # la pala se abre en ramas que arden
            for z,l in ((6.9,1),(9.1,1.15)):
                f = m.curva((nodos[2][0]-.5,nodos[2][1]),[(A(112.5),2.6*l,1.1,.9),(A(90),2.8*l,.9,.8),(A(67.5),2.6*l,.7,.7)],'carbon',z=z)
                m.tramo(f,A(90),1.5,.8,.8,'brasa',z=z); m.tramo((f[0]+.1,f[1]+s*1.2),A(112.5),1.2,.45,.45,'brasa',z=z)
            f = m.curva((nodos[3][0]-.6,nodos[3][1]),[(A(90),2.4,1,1),(A(112.5),2.2,.7,.8)],'carbon'); m.tramo(f,A(90),1.6,.7,.7,'brasa')
            f = m.tramo((nodos[1][0]-.8,nodos[1][1]+s*1),A(135),2.6,.9,.9,'carbon'); m.tramo(f,A(112.5),1.4,.6,.6,'brasa')
            for i in (1,3): m.tramo(nodos[i],A(palas[i][0]),1,palas[i][2]+.2,palas[i][3]+.2,'brasa',extra=0)
    x = punta[0]+.1; y0,y1 = 16-punta[1]-0.4,punta[1]+.4
    if n < 3:
        m.centro((x,8,8),(.35,y1-y0,.35),'tendon'); m.centro((x,8,8),(.6,2.6,.6),'cuero')
        for y in (y0+.5,y1-.5): m.centro((x,y,8),(1.4,.8,1.7),'tendon')
    else:                                                                                          # cuerda de fuego
        m.centro((x,8,8),(.5,y1-y0,.5),'brasa')
        rng = np.random.default_rng(5)
        for i,y in enumerate(np.arange(y0+2,y1-1,2.1)): m.centro((x+(.4 if i%2 else -.3),y,8+(.3 if i%3 else -.3)),(.6,1+rng.random(),.6),'brasa','z',22.5 if i%2 else -22.5)
    return m

# --- Posición en la mano, en la interfaz y en el suelo --------------------------------------
def vista(r=(0,0,0),t=(0,0,0),e=1): return {'rotation':list(r),'translation':list(t),'scale':[e]*3}
def vistas(tercera, primera, icono, suelo):
    return {'thirdperson_righthand':tercera,'thirdperson_lefthand':tercera,'firstperson_righthand':primera,'firstperson_lefthand':primera,
            'gui':icono,'ground':suelo,'fixed':vista((0,180,-35),(0,0,0),.5)}
PRIMERA = vista((0,-50,12),(1,1,-3),.5); SUELO = vista((0,0,0),(0,3,0),.5)
ARMAS = {
 'segadora': (segadora, vistas(vista((0,-90,0),(0,6,1)),PRIMERA,vista((0,0,-35),(1.5,-1.5,0),.44),SUELO)),
 'badajo':   (badajo,   vistas(vista((0,-90,0),(0,6,1)),PRIMERA,vista((25,20,-42),(-1.4,-1.8,0),.42),SUELO)),
 'farol':    (farol,    vistas(vista(),vista((0,20,0),(0,3,-2),.6),vista((20,30,0),(0,6.5,0),.9),vista((0,0,0),(0,6,0),.8))),
 'arco':     (arco,     vistas(vista((0,-90,0),(0,0,1),.9),PRIMERA,vista((0,0,-40),(-1,-1,0),.44),SUELO)),
}
if __name__ == '__main__':
    A = sys.argv[1]+'/assets/nueveabismos/'
    for nombre,(f,v) in ARMAS.items():
        for n in (1,2,3): f(n).guardar(A,nombre+('' if n == 1 else f'_{n}'),v)
