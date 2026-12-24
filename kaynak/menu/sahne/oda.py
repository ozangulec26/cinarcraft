import sys
from kur import *
D=Dunya(4);r=D.r
# zemin, duvar, tavan
for x in range(-7,7):
    for z in range(-5,8):D.koy(x,-1,z,'dark_oak_planks' if (x+z)%7 else 'spruce_planks')
for y in range(0,6):
    for x in range(-7,8):
        ad='spruce_planks' if y not in(0,) else 'stripped_spruce_log'
        D.koy(x,y,-5,ad,'axis=x' if 'log' in ad else '')
    for z in range(-4,8):
        for x in(-8,7):D.koy(x,y,z,'spruce_planks')
for x in(-8,-4,3,7):
    for y in range(0,6):D.koy(x,y,-5,'dark_oak_log','axis=y')
for z in(-5,-1,3,7):
    for y in range(0,5):
        D.koy(-8,y,z,'dark_oak_log','axis=y');D.koy(7,y,z,'dark_oak_log','axis=y')
# egimli tavan: arkadan one yukselir
for x in range(-8,8):
    for i,z in enumerate(range(-4,8)):
        y=min(4+i//1,7) if i<3 else 7
        k='dark_oak_planks' if x in(-4,3) else 'spruce_planks'
        if i<3:D.koy(x,y,z,'dark_oak_stairs' if x in(-4,3) else 'spruce_stairs','facing=north,half=top,shape=straight');D.koy(x,y+1,z,k)
        else:D.koy(x,y,z,k)
for x in(-4,3):
    for z in range(-1,8):D.koy(x,6,z,'dark_oak_log','axis=z')
for y in(6,7):
    for z in range(-3,8):
        for x in(-8,7):D.koy(x,y,z,'spruce_planks')
# pencere (arka duvar, sagda) + dis
for x in(4,5):
    for y in(1,2,3):D.b.pop((x,y,-5));pass
# pencere kasasi + disarisi
for x0,x1 in((3.96,4.06),(4.95,5.05),(5.94,6.04)):D.kutu((x0,1,-4.62),(x1,4,-4.5),'block/stripped_dark_oak_log')
for y0 in(.98,2.45,3.92):D.kutu((4,y0,-4.62),(6,y0+.09,-4.5),'block/stripped_dark_oak_log')
for x in range(0,13):
    for z in range(-16,-5):D.koy(x,-1+(1 if (x*7+z*3)%5==0 and z<-9 else 0),z,'snow_block')
for cx,cz,h in((3,-9,6),(6,-11,8),(8,-9,5),(1,-13,8),(10,-13,9)):
    for y in range(0,h):D.koy(cx,y,cz,'spruce_log','axis=y')
    for y in range(1,h+2):
        rr=max(0,((h+2-y)%3)+ (1 if y<h-1 else 0)) if y<h+1 else 0
        for dx in range(-rr,rr+1):
            for dz in range(-rr,rr+1):
                if abs(dx)+abs(dz)<=rr+ (1 if rr>1 else 0) and (cx+dx,y,cz+dz) not in D.b:
                    D.koy(cx+dx,y,cz+dz,'spruce_leaves')
                    if (dx+dz+y)%2 and (cx+dx,y+1,cz+dz) not in D.b:D.koy(cx+dx,y+1,cz+dz,'snow','layers=2')
D.kutu((3.9,.94,-4.12),(6.1,1.0,-3.8),'block/dark_oak_planks')
for y0 in(.7,):
    for x0 in(3.55,6.0):D.kutu((x0,.8,-3.98),(x0+.5,4.1,-3.8),'block/blue_wool')
D.kutu((3.4,4.05,-4.0),(6.6,4.2,-3.7),'block/stripped_dark_oak_log')
# kitaplik (sol)
for y in range(0,4):
    for x in(-7,-6,-5):
        D.koy(x,y,-4,'bookshelf' if not(y==2 and x==-6) else 'chiseled_bookshelf','facing=south,slot_0_occupied=true,slot_1_occupied=true,slot_2_occupied=false,slot_3_occupied=true,slot_4_occupied=true,slot_5_occupied=true' if (y==2 and x==-6) else '')
for z in(-3,-2):
    for y in range(0,3):D.koy(-7,y,z,'bookshelf')
D.koy(-7,3,-3,'potted_fern');D.koy(-7,3,-2,'lantern','hanging=false,waterlogged=false');D.isik((-6.5,3.28,-1.5),(7,3.6,1.3),.12)
D.koy(-5,4,-4,'potted_azalea_bush');D.b.pop((-5,4,-4));
# masa: fici ayaklar + sarikiz ustu
for x in(-3,2):D.koy(x,0,-4,'barrel','facing=south,open=false')
D.kutu((-3.1,1.0,-4),(3.1,1.14,-2.72),'block/stripped_oak_log')
D.kutu((-1.95,.72,-3.98),(1.95,1.0,-3.6),'block/spruce_planks')
# kasa (bilgisayar)
D.kutu((1.05,.0,-3.92),(1.62,.95,-2.95),{'*':'block/black_concrete','south':'block/gray_concrete'})
D.kutu((1.12,.83,-2.95),(1.55,.87,-2.93),'block/white_concrete',emis=(.2,2.2,3.2),yuzler='south');D.kutu((1.12,.12,-2.95),(1.55,.16,-2.93),'block/white_concrete',emis=(2.6,.4,3.0),yuzler='south')
D.isik((1.33,.85,-2.8),(.05,.5,.75),.1,0);D.isik((1.33,.14,-2.8),(.6,.08,.7),.1,0)
# ekran
D.kutu((-1.05,1.14,-3.55),(-.15,1.2,-3.15),'block/black_concrete');D.kutu((-.68,1.2,-3.5),(-.52,1.5,-3.4),'block/black_concrete')
D.kutu((-1.45,1.42,-3.4),(.25,2.44,-3.3),'block/black_concrete')
for sx in(-1.1,-.6,-.1):
    for sy in(1.7,2.15):D.isik((sx,sy,-3.2),(.16,.13,.42),.12,0)
D.kutu((-1.2,1.14,-3.05),(-.15,1.18,-2.78),'block/gray_concrete')
D.kutu((.02,1.14,-3.0),(.15,1.19,-2.82),'block/light_gray_concrete')
# masa ustu
D.model((1.55,1.14,-3.85),'lantern','hanging=false,waterlogged=false',olcek=1.0);D.isik((2.05,1.42,-3.35),(9,4.8,1.8),.13)
D.model((-3.0,1.14,-3.95),'potted_red_tulip',olcek=.95);D.model((-2.35,1.14,-3.75),'candle','candles=3,lit=true,waterlogged=false',olcek=.85);D.isik((-1.92,1.75,-3.32),(1.5,.75,.25),.05)
D.model((.45,1.14,-3.75),'cake','bites=2',olcek=.55)
# raf
for x0,x1 in((-3.4,2.6),):D.kutu((x0,2.92,-4.0),(x1,3.04,-3.45),'block/dark_oak_planks')
D.model((-3.3,3.04,-4.05),'potted_fern',olcek=.8);D.model((-2.2,3.04,-4.05),'candle','candles=2,lit=true,waterlogged=false',olcek=.8);D.isik((-1.8,3.55,-3.65),(1.1,.55,.18),.05)
D.model((-1.5,3.04,-4.0),'potted_cactus',olcek=.75);D.model((1.65,3.04,-4.05),'potted_azalea_bush',olcek=.8)
D.model((-.5,3.04,-3.95),'jukebox',olcek=.5);D.kutu((.55,3.04,-3.8),(.62,3.5,-3.45),'block/red_wool');D.kutu((.64,3.04,-3.8),(.75,3.42,-3.45),'block/green_wool');D.kutu((.77,3.04,-3.8),(.84,3.54,-3.45),'block/blue_wool');D.kutu((.86,3.04,-3.8),(.98,3.46,-3.45),'block/orange_wool')
# asili fenerler
def fener(x,y,z,g=(11,5.6,2.0)):
    D.koy(x,y,z,'lantern','hanging=true,waterlogged=false');D.isik((x+.5,y+.32,z+.5),g,.14);yy=y+1
    while (x,yy,z) not in D.b and yy<8:D.koy(x,yy,z,'iron_chain','axis=y,waterlogged=false');yy+=1
fener(1,4,-1,(13,7,2.8));fener(-4,4,0,(8,4.4,1.8))
# yilbasi agaci (sag arka kose)
tx,tz=5,-2
D.koy(tx,0,tz,'barrel','facing=up,open=false')
for y,rr in((1,1.15),(2,.95),(3,.7),(4,.42)):
    w=rr*.72;D.kutu((tx+.5-w,y,tz+.5-w),(tx+.5+w,y+.68,tz+.5+w),'block/dark_oak_leaves',tint=(34,70,40),uv=(0,0,16,11));D.kutu((tx+.5-rr*.86,y-.05,tz+.5-rr*.86),(tx+.5+rr*.86,y+.75,tz+.5+rr*.86),'block/spruce_leaves',tint=(80,140,86),uv=(0,0,16,min(16,.8*16)))
RENK=[(3.4,.35,.25),(.3,2.6,.5),(.35,.8,3.6),(3.4,2.1,.4),(2.8,.5,2.4)]
n=0
for y,rr in((1,1.15),(2,.95),(3,.7),(4,.42)):
    w=rr*.86
    for k in range(7 if y<3 else 4):
        a=k/(7 if y<3 else 4)*2*math.pi+y;dx,dz=math.cos(a),math.sin(a);m=w/max(abs(dx),abs(dz));px,pz=tx+.5+dx*m*1.02,tz+.5+dz*m*1.02;py=y+.12+.5*((k*7+y)%3)/3
        c=RENK[n%5];n+=1;D.kutu((px-.055,py-.055,pz-.055),(px+.055,py+.055,pz+.055),'block/white_concrete',emis=tuple(v*1.6 for v in c));
        if n%2:D.isik((px+dx*.12,py,pz+dz*.12),tuple(v*.13 for v in c),.06)
D.kutu((tx+.36,4.7,tz+.36),(tx+.64,4.98,tz+.64),'block/gold_block',emis=(3.5,2.3,.5),don=45);D.isik((tx+.5,5.15,tz+.5),(1.2,.8,.2),.1)
for i,(a,b,c,h) in enumerate((((3.6,-1.4),'red_wool','white_wool',.5),((4.35,-.75),'green_wool','red_wool',.4),((5.9,-.9),'light_blue_wool','yellow_wool',.55))):
    x,z=a;D.kutu((x,0,z),(x+h,h*.85,z+h),'block/'+b);D.kutu((x+h*.42,0,z-.01),(x+h*.58,h*.85+.01,z+h+.01),'block/'+c)
# isik zinciri: arka duvar
def zincir(p,q,sark,n,parlak=1.):
    p,q=np.array(p,float),np.array(q,float);on=None
    for i in range(n+1):
        t=i/n;c=p*(1-t)+q*t;c[1]-=sark*4*t*(1-t)
        if on is not None:
            a,b=np.minimum(on,c)-.012,np.maximum(on,c)+.012;D.kutu(a,b,'block/black_wool',tint=(60,60,60))
        on=c
        if i%2==1:
            k=RENK[(i//2)%5];D.kutu(c-(.05,.14,.05),c+(.05,-.03,.05),'block/white_concrete',emis=tuple(v*1.5*parlak for v in k))
            if i%4==1:D.isik((c[0],c[1]-.1,c[2]+.14),tuple(v*.22*parlak for v in k),.06)
for a,b in((-7,-3.7),(-3.7,0),(0,3.6)):zincir((a,3.95,-3.92),(b,3.95,-3.92),.35,12)
# hali
for x in range(-3,5):
    for z in range(-2,3):
        ken=x in(-3,4) or z in(-2,2);D.koy(x,0,z,'red_carpet' if ken else 'gray_carpet')
# tablo ve ufak seyler
D.kutu((-7.98+.98,2.9,-1.2),(-6.95,3.9,-.2),'painting/kebab',uv=(0,0,16,16)) if os.path.exists(A+'textures/painting/kebab.png') else None
D.koy(-7,0,0,'barrel','facing=up,open=false');D.koy(-7,1,0,'potted_azalea_bush');D.koy(6,0,1,'crafting_table');D.koy(6,0,2,'chiseled_bookshelf','facing=west,slot_0_occupied=true,slot_1_occupied=false,slot_2_occupied=true,slot_3_occupied=true,slot_4_occupied=true,slot_5_occupied=false')
D.koy(6,1,1,'lantern','hanging=false,waterlogged=false');D.isik((6.5,1.28,1.5),(6,3.0,1.1),.12)
# dolgu: kameranin arkasi kapali olsun, karakter/hayvan golgeleri
D.vkutu((-8,-1,8),(8,8,8.3),(140,100,60),'block/spruce_planks')
D.isik((-1.6,3.7,6.8),(3.6,2.9,2.2),.5);D.isik((3.4,3.6,6.6),(2.6,1.9,1.3),.5)
PL=(2.75,.06,.35);D.vkutu((PL[0]-.25,.75,PL[2]-.13),(PL[0]+.25,1.5,PL[2]+.13));D.vkutu((PL[0]-.25,1.5,PL[2]-.25),(PL[0]+.25,1.95,PL[2]+.25));D.vkutu((PL[0]-.24,.06,PL[2]-.12),(PL[0]+.24,.75,PL[2]+.12))
TI=(.35,.06,.75);KU=(-1.35,.06,-.35)
D.vkutu((TI[0]-.45,.06,TI[2]-.2),(TI[0]+.45,.42,TI[2]+.2));D.vkutu((KU[0]-.17,.06,KU[2]-.3),(KU[0]+.17,.8,KU[2]+.3))
# pencereden ay isigi
for sx in(4.5,5.5):
    for sy in(1.6,2.6,3.4):D.isik((sx,sy,-4.2),(.22,.42,1.0),.4,0)
bilgi=dict(ad='Sıcak Oda',gok=0,sis=[.02,.015,.02,.0],kam=[[.35,2.15,6.6],[.45,1.72,-3.0],46],yakin=[[2.1,1.72,3.0],[2.45,1.45,0],40],ekran=[[-.6,1.93,-1.9],[-.6,1.93,-3.3],38],monitor=[-1.38,1.49,.18,2.37,-3.29],oyuncu=[*PL,-8],tilki=[*TI,62],kurt=[*KU,-28],atesler=[],fenerler=[[1.5,4.32,-.5],[-3.5,4.32,.5],[2.05,1.42,-3.35],[6.5,1.28,1.5],[-6.5,3.28,-1.5]],mumlar=[[-1.92,1.8,-3.32],[-1.8,3.6,-3.65]],kar=0,poz=.74,toz=1,pencere=[4,1,6,4,-4.5])
N=int(sys.argv[1]) if len(sys.argv)>1 else 48
kur(D,'oda',[(.35,2.15,6.6),(2.1,1.72,3.0),(-.6,1.93,-1.9)],N=N,gok=((.05,.08,.2),(.07,.11,.24),(0,0,0)),gunes=((.3,.75,-.45),.05,(.35,.5,1.0)),prob=((-7,0,-4),(7,4,7),.5),bilgi=bilgi)
