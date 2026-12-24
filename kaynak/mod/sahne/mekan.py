# Dis sahneler: kuzey (kuzey isiklari), kamp (gece ormani), sabah (karli gun dogumu)
import sys
from kur import *
N=int(sys.argv[2]) if len(sys.argv)>2 else 64
RENK=[(3.4,.35,.25),(.3,2.6,.5),(.35,.8,3.6),(3.4,2.1,.4),(2.8,.5,2.4)]
def gurultu(tohum):
    r=np.random.default_rng(tohum);g=r.random((64,64))
    def f(x,z,o):
        x,z=x/o+20,z/o+20;i,j=int(math.floor(x)),int(math.floor(z));a,b=x-i,z-j;a=a*a*(3-2*a);b=b*b*(3-2*b);G=lambda i,j:g[i%64,j%64]
        return (G(i,j)*(1-a)+G(i+1,j)*a)*(1-b)+(G(i,j+1)*(1-a)+G(i+1,j+1)*a)*b
    return f
def arazi(D,tohum,kar,duz=6.5,yuk=9,gol=None):
    f=gurultu(tohum);H={}
    for x in range(-34,35):
        for z in range(-46,11):
            d=math.hypot(x*.85,(z+.5)*1.0) if z<0 else math.hypot(x*.85,z*.35)
            k=max(0,min(1,(d-duz)/16));dag=max(0,min(1,(d-20)/22))
            h=(f(x,z,7)-.35)*4.2*k+(f(x+9,z,3)-.5)*1.1*k+dag*yuk*(.35+f(x,z+40,11))
            H[x,z]=max(-1.0,h) if k>0 else 0
    if gol:
        for (x,z) in list(H):
            if ((x-gol[0])/gol[2])**2+((z-gol[1])/gol[3])**2<1:H[x,z]=None
    for (x,z),h in H.items():
        if h is None:D.koy(x,-1,z,'blue_ice' if (x*3+z*5)%7 else 'packed_ice');continue
        i=math.floor(h);fr=h-i
        ust='snow_block' if kar else 'grass_block'
        for y in range(i-3,i):D.koy(x,y,z,ust if y==i-1 else ('snow_block' if kar and (x*7+z*13+y)%5 else 'stone' if y<i-2 else 'dirt'),'snowy=false' if (y==i-1 and not kar) else '')
        if kar and fr>.12:D.koy(x,i,z,'snow','layers=%d'%max(1,min(7,int(fr*8))))
    return lambda x,z:(math.floor(H[x,z]) if H.get((x,z)) is not None else -1)
def cam(D,x,z,y0,h,kar,cap=3,ad='spruce',r=None):
    r=r or D.r
    for y in range(h):D.koy(x,y0+y,z,ad+'_log','axis=y')
    t=h+1;k=0;y=t
    while y>=max(2,int(h*.22)):
        kat=t-y;R=0 if kat==0 else 1 if kat in(1,2) else min(cap,1+(kat//3)+(1 if kat%2 else 0))
        for dx in range(-R,R+1):
            for dz in range(-R,R+1):
                if dx*dx+dz*dz<=R*R+.6*(R>1) and (x+dx,y0+y,z+dz) not in D.b and not(R>1 and abs(dx)==R and r.random()<.18):
                    D.koy(x+dx,y0+y,z+dz,ad+'_leaves')
        y-=1
    if kar:
        for (a,b,c),v in list(D.b.items()):
            if v[0]==ad+'_leaves' and abs(a-x)<=cap and abs(c-z)<=cap and (a,b+1,c) not in D.b and r.random()<.86:D.koy(a,b+1,c,'snow','layers=%d'%(1+r.integers(0,3)))
def masa(D,x,y,z,ag='spruce',fener=True):
    """onu +z'ye bakan masa: x..x+3"""
    return None  # masa + bilgisayar arayüzden kaldırıldı
    for a in(x,x+2):D.koy(a,y,z,'barrel','facing=south,open=false')
    D.kutu((x-.08,y+1,z-.05),(x+3.08,y+1.13,z+1.12),'block/stripped_%s_log'%('oak' if ag=='oak' else 'spruce'))
    X=x+1.05;D.kutu((X-.4,y+1.13,z+.3),(X+.5,y+1.18,z+.7),'block/black_concrete');D.kutu((X-.03,y+1.18,z+.38),(X+.13,y+1.5,z+.48),'block/black_concrete')
    D.kutu((X-.8,y+1.4,z+.5),(X+.9,y+2.42,z+.6),'block/black_concrete');D.kutu((X-.5,y+1.13,z+.78),(X+.5,y+1.17,z+1.03),'block/gray_concrete')
    for sx in(-.45,.05,.55):D.isik((X+sx,y+1.9,z+.72),(.2,.16,.5),.15,0)
    D.kutu((x+1.15,y,z+.1),(x+1.7,y+.95,z+1.0),{'*':'block/black_concrete','south':'block/gray_concrete'})
    D.kutu((x+1.2,y+.83,z+1.0),(x+1.65,y+.87,z+1.02),'block/white_concrete',emis=(.2,2.2,3.2),yuzler='south');D.kutu((x+1.2,y+.12,z+1.0),(x+1.65,y+.16,z+1.02),'block/white_concrete',emis=(2.6,.4,3.0),yuzler='south')
    D.model((x+2.15,y+1.13,z+.05),'lantern','hanging=false,waterlogged=false');D.isik((x+2.65,y+1.42,z+.55),(9,5,2),.13)
    return [X-.73,y+1.47,X+.83,y+2.35,z+.61]
def zincir(D,p,q,sark,n,parlak=1.):
    p,q=np.array(p,float),np.array(q,float);on=None
    for i in range(n+1):
        t=i/n;c=p*(1-t)+q*t;c[1]-=sark*4*t*(1-t)
        if on is not None:D.kutu(np.minimum(on,c)-.014,np.maximum(on,c)+.014,'block/black_wool',tint=(50,50,50))
        on=c
        if i%2==1:
            k=RENK[(i//2)%5];D.kutu(c-(.065,.18,.065),c+(.065,-.03,.065),'block/white_concrete',emis=tuple(v*1.5*parlak for v in k));D.isik((c[0],c[1]-.1,c[2]+.16),tuple(v*.34*parlak for v in k),.07)
def agac_isik(D,mx=60,parlak=1.):
    """stage'e bakan yaprak yuzlerine renkli ampuller"""
    aday=[p for p,v in D.b.items() if v[0].endswith('_leaves') and (p[0],p[1],p[2]+1) not in D.b and math.hypot(p[0],p[2])<9 and p[1]<8];D.r.shuffle(aday)
    for i,(x,y,z) in enumerate(aday[:mx]):
        a,b=x+.2+.6*D.r.random(),y+.15+.6*D.r.random();k=RENK[i%5];D.kutu((a-.07,b-.07,z+1.0),(a+.07,b+.07,z+1.13),'block/white_concrete',emis=tuple(v*1.7*parlak for v in k))
        if i%2==0:D.isik((a,b,z+1.3),tuple(v*.5*parlak for v in k),.07)
def ates(D,x,y,z,guc=(26,12,3.6)):
    D.koy(x,y,z,'campfire','facing=north,lit=true,signal_fire=false,waterlogged=false');D.isik((x+.5,y+.75,z+.5),guc,.22)
def golge(D,PL,TI,KU):
    x,y,z=PL[:3];D.vkutu((x-.25,y+.7,z-.13),(x+.25,y+1.45,z+.13));D.vkutu((x-.25,y+1.45,z-.25),(x+.25,y+1.9,z+.25));D.vkutu((x-.24,y,z-.12),(x+.24,y+.7,z+.12))
    x,y,z=TI[:3];D.vkutu((x-.42,y,z-.2),(x+.42,y+.4,z+.2));x,y,z=KU[:3];D.vkutu((x-.17,y,z-.3),(x+.17,y+.8,z+.3))
def fener_diregi(D,x,y,z,h=3):
    for i in range(h):D.koy(x,y+i,z,'spruce_fence','east=false,west=false,north=false,south=false,waterlogged=false')
    D.koy(x,y+h,z,'lantern','hanging=false,waterlogged=false');D.isik((x+.5,y+h+.3,z+.5),(5,2.8,1.1),.14)
CAM=(.35,1.95,7.2)
def kuzey():
    D=Dunya(11);g=arazi(D,3,True,yuk=6,gol=(8.5,-8,4.2,3))
    r=D.r
    for x,z,h in((-8,-4,8),(-11,-7,10),(8,-4,7),(11,-7,10),(-14,-3,11),(14,-3,11),(-7,-12,6),(-12,-14,9),(13,-13,9),(7,-16,6),(-17,-9,11),(17,-9,11),(-4,-22,6),(3,-25,7),(-11,-24,8),(10,-24,7),(18,-20,10),(-19,-19,10),(-1,-31,7),(-8,-32,8),(15,-31,9),(6,-33,7),(-16,-31,9),(23,-14,11),(-24,-13,11)):cam(D,x,z,g(x,z),h,True)
    # kapi (tas + mese) ve fenerler
    for x in(-2,2):
        for y in range(3):D.koy(x,y,-9,'dark_oak_log','axis=y')
    for x in range(-3,4):D.koy(x,3,-9,'dark_oak_slab','type=bottom,waterlogged=false')
    for x in(-1,1):D.koy(x,2,-9,'lantern','hanging=true,waterlogged=false');D.isik((x+.5,2.3,-8.5),(12,6.2,2.4),.14)
    for z in range(-11,-3):
        for x in(-1,0,1):D.koy(x,-1,z,'spruce_planks' if x==0 else 'spruce_planks')
    m=masa(D,-1,0,-3);fener_diregi(D,4,0,-3)
    zincir(D,(-7.4,4.2,-3.4),(-1.5,3.2,-8.5),.6,14);zincir(D,(2.5,3.2,-8.5),(7.6,4.2,-3.4),.6,14)
    PL=(2.85,0,.6);TI=(.35,0,1.0);KU=(-1.4,0,-.4);None
    b=dict(ad='Kuzey Işıkları',gok=1,sis=[.012,.05,.06,.014],kam=[[*CAM],[.45,2.55,-3.0],50],yakin=[[2.15,1.65,3.3],[2.5,1.38,.2],40],ekran=[[.05,1.9,-.75],[.05,1.9,-2.4],36],monitor=m,oyuncu=[*PL,-8],tilki=[*TI,58],kurt=[*KU,-28],kar=420,adim='snow',golge=[.2,-.3],kartopu=1,yer=0,poz=1.15,atesler=[])
    kur(D,'kuzey',[CAM,(2.15,1.65,3.3),(.05,1.9,-.75)],N=N,gok=((.05,.17,.17),(.03,.10,.11),(.01,.02,.02)),gunes=((-.45,.7,.75),.12,(.22,.55,.50)),bilgi=b)
def kamp():
    D=Dunya(23);D.ot=(92,132,58);g=arazi(D,8,False,yuk=6);r=D.r
    for x,z,h in((-5,-6,10),(-9,-4,11),(4,-8,11),(10,-5,10),(-1,-13,8),(-12,-9,12),(-7,-13,12),(11,-10,12),(14,-3,12),(-15,-2,12),(4,-16,12),(-3,-19,13),(-14,-19,12),(10,-20,13),(18,-13,12),(-20,-11,12),(0,-27,13),(-10,-29,12),(20,-26,12),(-22,-24,12),(11,-31,12)):cam(D,x,z,g(x,z),h,False,cap=4 if abs(x)<9 and z>-12 else 3)
    agac_isik(D,64,1.0)
    # yer ortusu
    for x in range(-14,15):
        for z in range(-20,6):
            y=g(x,z);q=r.random()
            if (x,y,z) in D.b or (x,y-1,z) not in D.b or (abs(x)<5 and z>-3 and z<4):continue
            if q<.20:D.koy(x,y,z,'short_grass')
            elif q<.27:D.koy(x,y,z,'fern')
            elif q<.29:D.koy(x,y,z,'red_mushroom')
            elif q<.31:D.koy(x,y,z,'brown_mushroom')
            elif q<.33:D.koy(x,y,z,'poppy')
    for x,z in((1,2),(0,1),(1,1),(2,1),(2,2),(3,1),(3,0),(0,0),(1,0),(2,0),(-1,0),(-2,-1),(-1,1),(0,-1),(1,-1),(3,2),(4,1),(-1,-1)):D.koy(x,-1,z,'coarse_dirt' if (x+z)%3 else 'podzol')
    ates(D,-1,0,1);
    for x,z,a in((-3,1,'z'),(-3,0,'z')):D.koy(x,0,z,'spruce_log' if a=='z' else 'stripped_spruce_log','axis='+a)
    # cadir
    for i in range(3):
        for z in range(-5,-1):
            for s in(-1,1):D.koy(6+s*(2-i),i,z,'orange_terracotta' if z in(-5,-2) else 'white_terracotta')
    D.koy(6,3,-3,'orange_terracotta');D.koy(6,3,-4,'orange_terracotta');D.koy(6,3,-5,'orange_terracotta');D.koy(6,3,-2,'orange_terracotta')
    for x in(5,6,7):D.koy(x,0,-4,'red_carpet')
    D.koy(6,0,-5,'barrel','facing=south,open=false');D.koy(6,1,-5,'lantern','hanging=false,waterlogged=false');D.isik((6.5,1.35,-4.3),(5,2.7,1.0),.13)
    m=masa(D,-1,0,-3);fener_diregi(D,3,0,-3,2)
    PL=(2.7,0,.8);TI=(1.15,0,1.3);KU=(.35,0,-.55);None
    b=dict(ad='Kamp Ateşi',gok=2,sis=[.012,.018,.035,.035],kam=[[*CAM],[.45,2.55,-3.0],50],yakin=[[2.0,1.65,3.5],[2.35,1.38,.4],40],ekran=[[.05,1.9,-.75],[.05,1.9,-2.4],36],monitor=m,oyuncu=[*PL,-10],tilki=[*TI,70],kurt=[*KU,-20],kar=0,toz=1,adim='gravel',golge=[.45,0],yer=0,poz=1.0,atesler=[[-.5,.45,1.5]],tilkiUyur=1)
    kur(D,'kamp',[CAM,(2.0,1.65,3.5),(.05,1.9,-.75)],N=N,gok=((.045,.07,.17),(.04,.055,.11),(.01,.01,.01)),gunes=((-.62,.6,-.6),.06,(.14,.19,.34)),bilgi=b)
def sabah():
    D=Dunya(31);g=arazi(D,17,True,yuk=7);r=D.r
    for x,z,h in((-8,-4,8),(-11,-8,10),(11,-3,8),(-14,-3,11),(-6,-13,6),(-12,-15,9),(14,-8,8),(16,-2,11),(-17,-9,11),(-3,-22,6),(-10,-24,8),(1,-28,7),(17,-18,8),(-19,-19,10),(9,-27,7),(-6,-33,8),(22,-12,10),(-25,-12,11)):cam(D,x,z,g(x,z),h,True)
    # kulube
    y=g(5,-10);
    for a in range(3,9):
        for c in range(-13,-8):
            for k in range(-2,3):
                ken=a in(3,8) or c in(-13,-9)
                if ken and not(c==-9 and a in(5,) and k in(0,1)) and not(c==-9 and a==7 and k==1) and not(a==3 and c==-11 and k==1):D.koy(a,y+k,c,'spruce_log' if a in(3,8) and c in(-13,-9) else 'spruce_planks',''if not(a in(3,8) and c in(-13,-9)) else 'axis=y')
                elif not ken:D.b.pop((a,y+k,c),None)
    for i in range(4):
        for a in range(2,10):
            for c in(-14+i,-8-i):
                D.koy(a,y+3+i-(1 if i==0 else 0) if False else y+2+i,c,'dark_oak_planks');D.koy(a,y+3+i,c,'snow','layers=3') if (a,y+3+i,c) not in D.b else None
        for c in range(-13+i,-8-i):
            for a in(3,8):D.koy(a,y+2+i,c,'spruce_planks')
    D.isik((5.5,y+1.2,-10.6),(16,8.5,3.2),.25);D.isik((7.5,y+1.4,-8.7),(3,1.6,.6),.2);D.kutu((7.05,y+1.05,-9.2),(7.95,y+1.95,-9.1),'block/yellow_stained_glass',emis=(5,2.7,.9))
    for k in range(-2,6):D.koy(8,y+k,-13,'cobblestone')
    fener_diregi(D,3,g(3,-7),-7,2)
    m=masa(D,-1,0,-3)
    zincir(D,(-5,4.4,-4.2),(1.5,4.0,-5.6),.7,16,.8);zincir(D,(1.5,4.0,-5.6),(8.4,4.8,-2.4),.8,16,.8)
    PL=(2.85,0,.6);TI=(.35,0,1.0);KU=(-1.4,0,-.4);None
    b=dict(ad='Karlı Sabah',gok=3,sis=[.95,.58,.46,.0065],kam=[[*CAM],[.45,2.55,-3.0],50],yakin=[[2.15,1.65,3.3],[2.5,1.38,.2],40],ekran=[[.05,1.9,-.75],[.05,1.9,-2.4],36],monitor=m,oyuncu=[*PL,-8],tilki=[*TI,58],kurt=[*KU,-28],kar=160,adim='snow',golge=[-.7,.8],kartopu=1,yer=0,poz=.9,atesler=[[8.5,y+6.2,-12.5]])
    kur(D,'sabah',[CAM,(2.15,1.65,3.3),(.05,1.9,-.75)],N=N,gok=((.30,.42,.85),(1.0,.58,.48),(.3,.25,.3)),gunes=((.62,.30,-1),.03,(6.5,3.7,2.0)),bilgi=b)
globals()[sys.argv[1]]()
