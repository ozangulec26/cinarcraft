# Yeni dunyalar: nether, end, gezegen, evren, okyanus, kiraz, col, magara
import sys
_a=sys.argv;sys.argv=[_a[0],'gurultu',*_a[2:]]
SAH=_a[1]
import builtins
src=open('mekan.py').read().rsplit("globals()[sys.argv[1]]()",1)[0]
exec(compile(src,'mekan.py','exec'))
AG='campfire'
def zemin(D,tohum,ust,alt,duz=6.5,yuk=5,delik=None,kaba=4.2,zmin=-46,parca=None):
    """delik(x,z)->True ise orada zemin yok; ust(x,y,z,h) blok adi"""
    f=gurultu(tohum);H={}
    for x in range(-34,35):
        for z in range(zmin,11):
            if delik and delik(x,z,f):continue
            d=math.hypot(x*.85,(z+.5)) if z<0 else math.hypot(x*.85,z*.35);k=max(0,min(1,(d-duz)/16));dag=max(0,min(1,(d-20)/22))
            h=(f(x,z,7)-.35)*kaba*k+(f(x+9,z,3)-.5)*1.1*k+dag*yuk*(.35+f(x,z+40,11));H[x,z]=math.floor(max(-1,h)) if k>0 else 0
    for (x,z),i in H.items():
        for y in range(i-4,i):
            a=ust(x,y,z,i,f) if y==i-1 else alt(x,y,z,i,f);a,o=a if isinstance(a,tuple) else (a,'');D.koy(x,y,z,a,o)
    return lambda x,z:H.get((x,z),-99)
def yay(D,g,r,liste,x0=-14,x1=15,z0=-20,z1=6,bos=lambda x,z:abs(x)<5 and -3<z<4):
    for x in range(x0,x1):
        for z in range(z0,z1):
            y=g(x,z)
            if y<-50 or (x,y,z) in D.b or (x,y-1,z) not in D.b or bos(x,z):continue
            q=r.random();t=0
            for p,ad,oz in liste:
                t+=p
                if q<t:D.koy(x,y,z,ad,oz);break
def kristal(D,x,y,z,h,tex,emis,r=.35,eg=0):
    n=int(h*2);
    for i in range(n):
        w=r*(1-(i/n)**1.6*.85);D.kutu((x-w+i*eg*.12,y+i*.5,z-w),(x+w+i*eg*.12,y+i*.5+.52,z+w),tex,emis=emis,don=20+eg*30)
def ortak(ad,gok,sis,m,poz,**k):
    PL=k.pop('PL',(2.85,0,.6));T=k.pop('T',(.35,0,1.0));K=k.pop('K',(-1.4,0,-.4))
    b=dict(ad=ad,gok=gok,sis=sis,kam=[[*CAM],[.45,2.35,-3.0],50],yakin=[[PL[0]-.7,PL[1]+1.65,PL[2]+2.7],[PL[0]-.35,PL[1]+1.38,PL[2]-.4],40],ekran=[[.05,1.9,-.75],[.05,1.9,-2.4],36],monitor=m,oyuncu=[*PL,-8],tilki=[*T,58],kurt=[*K,-28],kar=0,yer=0,poz=poz,atesler=[],adim='stone',golge=[.1,.2]);b.update(k);return b
CAMS=[CAM,(2.15,1.65,3.3),(.05,1.9,-.75)]
def lav(D,x,y,z,g=(9,3.6,.7),i=True,s=.5):
    D.koy(x,y,z,'lava_x' if False else 'magma_block')
def nether():
    D=Dunya(41);r=D.r
    gol=lambda x,z:((x-9)/5.5)**2+((z+9)/4.5)**2<1 or ((x+10)/4.5)**2+((z+8)/4)**2<1 or (z<-15 and abs(x-2)<16 and z>-24)
    g=zemin(D,5,lambda x,y,z,h,f:'crimson_nylium' if f(x,z,6)>.42 and h<4 else 'netherrack' if (x*5+z*3)%9 else 'nether_quartz_ore',lambda x,y,z,h,f:'netherrack',yuk=9,delik=lambda x,z,f:gol(x,z))
    for x in range(-34,35):
        for z in range(-46,11):
            if gol(x,z):
                D.kutu((x,-1.4,z),(x+1,-.35,z+1),'block/lava_still',emis=(5.5,2.2,.5),yuzler='up');D.koy(x,-3,z,'netherrack')
                if (x+z*2)%5==0 and math.hypot(x,z)<22:D.isik((x+.5,.1,z+.5),(20,6.5,1.0),.6)
    # tavan
    f=gurultu(9)
    for x in range(-34,35):
        for z in range(-46,4):
            h=13+int(5*f(x,z,6)-3*max(0,1-math.hypot(x,z)/12)*0);u=int(6*max(0,f(x+30,z,4)-.62)*4)
            for y in range(h-u,h+1):D.koy(x,y,z,'netherrack' if u<2 else 'blackstone')
            if u==0 and f(x+7,z+3,2.3)>.80 and math.hypot(x,z)<24:
                for d in range(1,2+int(r.integers(0,2))):D.koy(x,h-d,z,'glowstone',emis=(3.2,2.2,.9))
                D.isik((x+.5,h-2.6,z+.5),(17,10.5,4),.5)
    # lav selaleleri
    for x,z,w in((-13,-15,2),(12,-17,3)):
        D.kutu((x,-1,z),(x+w,13,z+1),'block/lava_flow',emis=(5,2,.45),uv=(0,0,16,16))
        for y in range(1,12,3):D.isik((x+w/2,y,z+1.6),(16,5.4,.9),.5)
    # mantar agaclari
    for x,z,h in((-7,-4,6),(6,-5,7),(-5,-11,8),(12,-4,6),(-13,-3,7),(3,-12,8)):
        y=g(x,z)
        if y<-50:continue
        for i in range(h):D.koy(x,y+i,z,'crimson_stem','axis=y')
        for dy,R in((-2,2),(-1,2),(0,2),(1,1)):
            for a in range(-R,R+1):
                for b in range(-R,R+1):
                    if abs(a)==2 and abs(b)==2 or (dy<0 and max(abs(a),abs(b))<2) or (dy==-2 and r.random()<.6):continue
                    if (x+a,y+h+dy,z+b) not in D.b:
                        s=r.random()<.10;D.koy(x+a,y+h+dy,z+b,'shroomlight' if s else 'nether_wart_block',emis=(3,1.7,.6) if s else None)
                        if s:D.isik((x+a+.5,y+h+dy-.2,z+b+1.2),(8,4,1.4),.3)
    yay(D,g,r,[(.12,'crimson_roots',''),(.05,'crimson_fungus',''),(.02,'warped_fungus','')])
    for x,z,h in((-9,-2,5),(9,-3,3),(-3,-8,2),(8,-15,9),(-9,-13,7)):
        for i in range(-3,h):D.koy(x,max(g(x,z),-2)+i,z,'basalt','axis=y')
    # portal
    for x in range(-2,2):
        for y in range(0,5):
            if x in(-2,1) or y in(0,4):D.koy(x+1,y,-9,'obsidian' if (x+y)%4 else 'crying_obsidian')
    D.kutu((0,1,-8.62),(2,4,-8.38),'block/nether_portal',emis=(2.2,.7,3.6),yuzler='south north')
    for y in(1.5,2.5,3.4):
        for x in(.5,1.5):D.isik((x,y,-8.0),(5,1.6,9),.3,0)
    D.isik((.5,4.2,7),(10,7,5),.5,0)
    m=masa(D,-1,0,-3)
    kur(D,'nether',CAMS,N=N,gok=((.10,.02,.015),(.16,.035,.02),(.05,.01,.01)),bilgi=ortak('Nether',5,[.26,.05,.03,.022],m,1.0,kor=1,golge=[-.3,.4]))
def son():
    D=Dunya(43);r=D.r
    ada=lambda x,z,f:math.hypot(x*.9,(z+3)*1.0)>12.5+5*f(x,z,5)
    g=zemin(D,7,lambda *a:'end_stone',lambda *a:'end_stone',yuk=0,kaba=2,delik=ada)
    f=gurultu(3)
    for x in range(-16,17): # adanin alti
        for z in range(-18,11):
            if g(x,z)>-50:
                for y in range(-4-int(6*f(x,z,4)*max(0,1-math.hypot(x,z+3)/16)),-3):D.koy(x,y,z,'end_stone')
    for cx,cy,cz,R in((-22,-2,-26,7),(20,4,-28,8),(4,-4,-36,9),(-9,9,-38,5),(27,11,-20,4),(-28,8,-16,4)):
        for x in range(-R,R+1):
            for z in range(-R,R+1):
                d=math.hypot(x,z)/R
                if d<.95+.2*f(x+cx,z+cz,3):
                    for y in range(-int((1-d)*R*.9+1),1):D.koy(cx+x,cy+y,cz+z,'end_stone')
    # obsidyen kuleler + kristal
    for x,z,h in((-7,-8,9),(7,-9,12),(-1,-13,15),(-11,-3,7),(12,-4,8)):
        y=max(g(x,z),0)
        for i in range(-1,h):
            for a in(0,1):
                for b in(0,1):D.koy(x+a,y+i,z+b,'obsidian')
        D.koy(x,y+h,z,'bedrock');c=(x+.5,y+h+1.75,z+.5);D.kutu((c[0]-.38,c[1]-.38,c[2]-.38),(c[0]+.38,c[1]+.38,c[2]+.38),'block/pearlescent_froglight_side',emis=(5,1.6,6),don=45);D.isik((c[0],c[1],c[2]+.8),(26,9,34),.4,0)
    # end sehri kulesi (uzak ada)
    def kule(x,y,z,h,w):
        for i in range(h):
            for a in range(w):
                for b in range(w):
                    if a in(0,w-1) or b in(0,w-1) or i%6==5:D.koy(x+a,y+i,z+b,'purpur_pillar' if a in(0,w-1) and b in(0,w-1) else 'purpur_block' if i%6!=5 else 'end_stone_bricks','axis=y' if a in(0,w-1) and b in(0,w-1) else '')
            if i%6==3:
                for a in range(1,w-1):D.koy(x+a,y+i,z+w-1,'magenta_stained_glass',emis=(1.6,.5,2))
        for a in range(-1,w+1):
            for b in range(-1,w+1):D.koy(x+a,y+h,z+b,'end_stone_bricks')
        D.koy(x+w//2,y+h+1,z+w//2,'end_rod','facing=up')
    kule(16,5,-30,14,5);kule(23,5,-27,8,5);kule(-24,-1,-28,10,5);kule(3,-3,-38,18,6)
    for x,z in((-5,-5),(9,-6),(-9,-6),(5,-4),(-3,-9),(3,-10),(10,-1)):
        y=g(x,z)
        if y<-50 or (x,y,z) in D.b:continue
        px,py,pz=x,y,z
        for i in range(4+int(r.integers(0,4))):
            D.koy(px,py,pz,'chorus_plant','down=true,up=true,north=false,south=false,east=false,west=false');py+=1
            if r.random()<.35 and i>1:
                d=int(r.choice([-1,1]));D.koy(px+d,py-1,pz,'chorus_plant','down=false,up=true,north=false,south=false,east=%s,west=%s'%(('false','true') if d>0 else ('true','false')));D.koy(px+d,py,pz,'chorus_flower','age=0')
        D.koy(px,py,pz,'chorus_flower','age=0')
    for x,z in((-2,-6),(3,-6)):
        D.koy(x,0,z,'end_rod','facing=up');D.isik((x+.5,.6,z+.9),(5,4.4,6),.1,0)
    m=masa(D,-1,0,-3)
    kur(D,'son',CAMS,N=N,gok=((.10,.06,.16),(.16,.09,.24),(.05,.03,.08)),gunes=((-.4,.75,.6),.1,(.55,.40,.75)),bilgi=ortak('End',6,[.07,.03,.11,.010],m,1.25,endtoz=1,golge=[.25,-.35]))
def gezegen():
    D=Dunya(47);r=D.r
    kr=[(-9,-8,4),(9,-10,5),(1,-17,5),(-15,-16,6),(17,-3,3)]
    def ust(x,y,z,h,f):
        for a,b,c in kr:
            if abs(math.hypot(x-a,z-b)-c)<1.1:return 'orange_terracotta'
        return 'red_sand' if f(x,z,4)>.35 else 'red_sandstone'
    def alt(x,y,z,h,f):return ('terracotta','orange_terracotta','red_terracotta','brown_terracotta')[y%4]
    g=zemin(D,12,ust,alt,yuk=10)
    for x,z,h,c,e in((-6,-5,5,'amethyst_block',(1.2,.35,2.6)),(-7,-6,3,'amethyst_block',(1.2,.35,2.6)),(6.5,-6,6,'sea_lantern',(.25,1.9,1.8)),(7.6,-5.4,3.4,'sea_lantern',(.25,1.9,1.8)),(-10,-3,4,'sea_lantern',(.25,1.9,1.8)),(3,-12,7,'amethyst_block',(1.2,.35,2.6)),(-4,-14,8,'amethyst_block',(1.2,.35,2.6)),(11,-7,5,'amethyst_block',(1.2,.35,2.6)),(-14,-9,7,'sea_lantern',(.25,1.9,1.8))):
        y=max(0,g(int(x),int(z)));kristal(D,x,y-.3,z,h,'block/'+c,e,.42,float(r.random()-.5)*1.2);D.isik((x,y+h*.45,z+.9),tuple(v*5 for v in e),.3,0)
    # roket
    X,Z=1,-24;y=g(X,Z)
    for i in range(12):
        R=2 if i<9 else 1
        for a in range(-R,R+1):
            for b in range(-R,R+1):
                if a*a+b*b<=R*R+(1 if R==2 else 0) and (abs(a)==R or abs(b)==R or a*a+b*b>=R*R-1 or i==11):D.koy(X+a,y+2+i,Z+b,'red_concrete' if i>8 or i in(2,) else 'white_concrete' if (i!=6 or b!=2 or a) else 'sea_lantern',emis=(1,2.6,3.2) if i==6 and b==2 and a==0 else None)
    D.koy(X,y+14,Z,'red_concrete');D.koy(X,y+15,Z,'red_concrete')
    for a,b in((-3,0),(3,0),(0,3),(0,-3)):
        for i in range(4):D.koy(X+a,y+i,Z+b,'gray_concrete')
    # kubbe / anten
    for i in range(5):D.koy(-4,g(-4,-9)+i,-9,'iron_bars','east=false,west=false,north=false,south=false,waterlogged=false')
    D.koy(-4,g(-4,-9)+5,-9,'redstone_lamp','lit=true',emis=(5,.7,.4));D.isik((-3.5,g(-4,-9)+5.5,-7.6),(12,2,1),.2)
    yay(D,g,r,[(.02,'dead_bush','')])
    m=masa(D,-1,0,-3)
    kur(D,'gezegen',CAMS,N=N,gok=((.10,.10,.26),(.34,.17,.24),(.12,.06,.05)),gunes=((-.55,.42,-.35),.04,(2.6,1.7,1.35)),bilgi=ortak('Yabancı Gezegen',7,[.30,.13,.16,.008],m,1.05,toz=1,adim='sand',golge=[.55,.4]))
def evren():
    D=Dunya(53);r=D.r;D.ot=(104,160,72)
    ada=lambda x,z,f:math.hypot(x*.9,(z+2))>10.5+5*f(x,z,4)
    g=zemin(D,17,lambda x,y,z,h,f:('grass_block','snowy=false'),lambda x,y,z,h,f:'dirt' if y>h-3 else 'stone',yuk=0,kaba=2.4,delik=ada);f=gurultu(5)
    for x in range(-15,16):
        for z in range(-16,11):
            if g(x,z)>-50:
                for y in range(-5-int(7*f(x,z,4)*max(0,1-math.hypot(x,z+2)/14)),-3):D.koy(x,y,z,'stone' if r.random()<.93 else 'diamond_ore')
    for x,z,h in((-10,-4,4),(11,-5,4)):
        y=g(x,z)
        if y<-50:continue
        for i in range(h):D.koy(x,y+i,z,'oak_log','axis=y')
        for dy,R in((-2,2),(-1,2),(0,1),(1,1)):
            for a in range(-R,R+1):
                for b in range(-R,R+1):
                    if not(abs(a)==R and abs(b)==R and (R==2 or dy==1)) and (x+a,y+h+dy,z+b) not in D.b:D.koy(x+a,y+h+dy,z+b,'oak_leaves')
    yay(D,g,r,[(.2,'short_grass',''),(.03,'poppy',''),(.03,'dandelion',''),(.02,'azure_bluet','')])
    # ters evren: yukarida bas asagi nether + end karisimi
    f2=gurultu(23)
    for x in range(-26,27):
        for z in range(-40,-7):
            d=math.hypot(x*.8,(z+23)*1.05)
            if d<17+5*f2(x,z,4):
                h=int(4*f2(x+5,z,5)+2*f2(x,z,2));c=x<-1+3*f2(z,3,3)
                for y in range(0,4):D.koy(x,17-h+y,z,('crimson_nylium' if False else 'netherrack') if c else 'end_stone')
                if c and f2(x+3,z+8,2)>.78:D.koy(x,16-h,z,'glowstone',emis=(3.2,2.2,.9));D.isik((x+.5,15.2-h,z+.5),(12,7,2.6),.4)
    for x,z,h in((8,-19,9),(15,-22,7),(4,-27,8)):
        for i in range(h):
            for a in(0,1):
                for b in(0,1):D.koy(x+a,14-i,z+b,'obsidian')
        D.kutu((x+.6,14-h-1,z+.6),(x+1.4,14-h-.2,z+1.4),'block/pearlescent_froglight_side',emis=(5,1.6,6),don=45);D.isik((x+1,14-h-.6,z+2.2),(30,10,40),.4,0)
    for x,z,h in((-9,-18,6),(-15,-21,8),(-6,-26,6)):
        for i in range(h):D.koy(x,14-i,z,'crimson_stem','axis=y')
        for a in range(-2,3):
            for b in range(-2,3):
                if abs(a)+abs(b)<4:D.koy(x+a,14-h+ (1 if abs(a)==2 or abs(b)==2 else 0),z+b,'nether_wart_block' if (a+b*2)%5 else 'shroomlight',emis=None if (a+b*2)%5 else (3,1.7,.6))
    # iki evren arasinda savrulan bloklar
    for i in range(130):
        a=r.random()*6.28;t=r.random();R=2.5+9*abs(t-.5)*1.6+r.random()*3;x,y,z=R*math.cos(a)+1,2.5+11*t,-17+R*.7*math.sin(a);s=.25+.5*r.random()
        D.model((x,y,z),str(r.choice(['stone','dirt','netherrack','end_stone','oak_planks','obsidian','purpur_block','glowstone'])),olcek=s,don=float(r.random()*90))
    # carpisma cekirdegi
    D.isik((1,9,-16),(150,120,190),1.2,0)
    D.isik((.5,4.4,7),(17,15,20),.5,0)
    m=masa(D,-1,0,-3)
    kur(D,'evren',CAMS,N=N,gok=((.10,.10,.26),(.20,.12,.30),(.08,.05,.12)),gunes=((.05,.55,-.8),.12,(1.5,1.15,1.9)),bilgi=ortak('Çarpışan Evrenler',8,[.10,.06,.18,.006],m,1.05,endtoz=1,carpis=[1,9,-17],adim='grass',golge=[-.05,.8]))
def okyanus():
    D=Dunya(59);r=D.r
    g=zemin(D,21,lambda x,y,z,h,f:'sand' if f(x,z,5)>.3 else 'gravel',lambda *a:'sandstone',yuk=8)
    KR=['tube','brain','bubble','fire','horn']
    for i in range(70):
        x,z=int(r.integers(-16,17)),int(r.integers(-26,3))
        if abs(x)<5 and z>-5:continue
        y=g(x,z);k=str(r.choice(KR));t=r.random()
        if t<.45:
            h=int(r.integers(1,5));p=[x,y,z]
            for j in range(h):
                D.koy(*p,k+'_coral_block')
                for a,b in((1,0),(-1,0),(0,1),(0,-1)):
                    if r.random()<.3 and (p[0]+a,p[1],p[2]+b) not in D.b:D.koy(p[0]+a,p[1],p[2]+b,k+'_coral_block')
                p[1]+=1
                if r.random()<.35:p[0]+=int(r.choice([-1,1]))
            D.koy(*p,k+'_coral','waterlogged=false')
        elif t<.75:D.koy(x,y,z,k+'_coral','waterlogged=false')
        else:D.koy(x,y,z,'sea_pickle','pickles=3,waterlogged=true',emis=(1.2,1.5,.6))
    for i in range(46):
        x,z=int(r.integers(-20,21)),int(r.integers(-28,-3));y=g(x,z)
        if abs(x)<4 and z>-7 or (x,y,z) in D.b:continue
        h=int(r.integers(3,12))
        for j in range(h):D.koy(x,y+j,z,'kelp_plant' if j<h-1 else 'kelp','age=0' if j==h-1 else '')
    yay(D,g,r,[(.14,'seagrass','')])
    # batik tapinak
    X,Z=-3,-19;y=g(1,-16)
    for x in range(X,X+10):
        for z in range(Z,Z+6):
            for k in range(-2,8):
                ken=x in(X,X+9) or z in(Z,Z+5)
                if k in(-2,-1,7):D.koy(x,y+k,z,'dark_prismarine' if k==7 else 'prismarine_bricks')
                elif ken and (x-X)%3==0:D.koy(x,y+k,z,'prismarine')
    for x in(X+2,X+7):
        for k in(1,5):D.koy(x,y+k,Z+3,'sea_lantern',emis=(1.6,2.8,2.8));D.isik((x+.5,y+k+.5,Z+4.6),(10,18,18),.4,0)
    for i in range(3):
        for x in range(X+i+1,X+9-i):
            for z in range(Z+i,Z+6-i):D.koy(x,y+8+i,z,'prismarine_bricks')
    for x,z in((-6,-3),(6,-4),(9,-9),(-9,-9)):
        y=g(x,z);D.koy(x,y,z,'prismarine_wall','up=true,east=none,west=none,north=none,south=none,waterlogged=false');D.koy(x,y+1,z,'sea_lantern',emis=(1.6,2.8,2.8));D.isik((x+.5,y+1.5,z+1.4),(4,7.5,7.5),.3,0)
    m=masa(D,-1,0,-3)
    kur(D,'okyanus',CAMS,N=N,gok=((.10,.42,.62),(.03,.14,.24),(.01,.05,.09)),gunes=((.12,1,.15),.10,(.35,1.05,1.25)),bilgi=ortak('Okyanus Dibi',9,[.012,.115,.19,.035],m,1.25,baloncuk=1,adim='sand',golge=[0,.05]))
def kiraz():
    D=Dunya(61);r=D.r;D.ot=(140,190,96)
    g=arazi(D,14,False,yuk=9,gol=(9,-9,5,3.4))
    for (x,y,z),v in list(D.b.items()):
        if v[0] in('blue_ice','packed_ice'):
            D.b.pop((x,y,z));D.koy(x,-2,z,'sand');D.kutu((x,-1,z),(x+1,-.12,z+1),'block/water_still',tint=(63,118,228),yuzler='up')
    def agac(x,z,h):
        y=g(x,z)
        for i in range(h):D.koy(x,y+i,z,'cherry_log','axis=y')
        for d in(-1,1):
            D.koy(x+d,y+h-2,z,'cherry_log','axis=x');D.koy(x+2*d,y+h-2,z,'cherry_log','axis=x');D.koy(x+2*d,y+h-1,z,'cherry_log','axis=y')
        for cx,cy,R in((x-3,y+h,3),(x+3,y+h,3),(x,y+h+1,3)):
            for a in range(-R,R+1):
                for b in range(-R,R+1):
                    for c in range(-1,3):
                        if a*a+b*b+c*c*2.4<=R*R+1 and (cx+a,cy+c,z+b) not in D.b and not(c==-1 and r.random()<.45):D.koy(cx+a,cy+c,z+b,'cherry_leaves')
    for x,z,h in((-12,-5,6),(12,-5,6),(-6,-14,7),(6,-17,6),(-14,-11,7),(15,-11,7),(-9,-19,7),(12,-20,7),(1,-26,7),(-19,-21,7)):agac(x,z,h)
    for x in range(-14,15):
        for z in range(-20,6):
            y=g(x,z);q=r.random()
            if (x,y,z) in D.b or (x,y-1,z) not in D.b:continue
            if abs(x)<5 and -3<z<4:
                if q<.10 and not(-2<x<4):D.koy(x,y,z,'pink_petals','facing=north,flower_amount=4')
                continue
            if q<.24:D.koy(x,y,z,'pink_petals','facing=%s,flower_amount=4'%r.choice(['north','south','east','west']))
            elif q<.42:D.koy(x,y,z,'short_grass')
            elif q<.45:D.koy(x,y,z,'pink_tulip')
    # kucuk kopru + fener
    zincir(D,(-6,4.2,-4),(1,3.8,-7),.6,14,.7);zincir(D,(1,3.8,-7),(7,4.2,-3.6),.6,14,.7)
    m=masa(D,-1,0,-3)
    kur(D,'kiraz',CAMS,N=N,gok=((.45,.70,1.25),(.95,1.05,1.25),(.35,.4,.3)),gunes=((-.55,.75,.45),.03,(3.4,3.0,2.5)),bilgi=ortak('Kiraz Vadisi',10,[.62,.78,1.0,.006],m,.62,yaprak=1,adim='grass',golge=[.55,-.45]))
def col():
    D=Dunya(67);r=D.r
    g=zemin(D,26,lambda x,y,z,h,f:'sand',lambda *a:'sandstone',yuk=4,kaba=3)
    for i in range(10): # piramit
        for x in range(-1+i,20-i):
            for z in range(-34+i,-14-i+1):
                if x in(-1+i,19-i) or z in(-34+i,-14-i):D.koy(x+4,i,z,'sandstone' if (x+i)%6 else 'cut_sandstone')
    D.koy(13,10,-24,'gold_block',emis=(2.6,1.7,.4))
    for x in(11,12,13,14,15):
        for y in(0,1,2,3):
            if x in(11,15) or y==3:D.koy(x,y,-13,'chiseled_sandstone')
    D.isik((13.5,1.5,-12),(12,6.5,2.2),.3)
    for x,z,h in((-6,-4,3),(7,-3,4),(-9,-9,4),(-4,-13,3),(10,-7,2),(-14,-5,4),(4,-9,3),(-11,-17,4)):
        y=g(x,z)
        for i in range(h):D.koy(x,y+i,z,'cactus','age=0')
    yay(D,g,r,[(.05,'dead_bush','')])
    for x,z in((-8,-7),(5,-6)):fener_diregi(D,x,g(x,z),z,2)
    # kemik iskelet
    for i in range(6):
        z=-9-i*1;D.koy(-6,g(-6,z),z,'bone_block','axis=z')
        if i%2:
            for d in(-1,1):
                D.koy(-6+d,g(-6,z)+1,z,'bone_block','axis=x');D.koy(-6+2*d,g(-6,z)+1,z,'bone_block','axis=y');D.koy(-6+2*d,g(-6,z)+2,z,'bone_block','axis=y')
    m=masa(D,-1,0,-3)
    kur(D,'col',CAMS,N=N,gok=((.32,.34,.62),(1.0,.52,.28),(.35,.2,.12)),gunes=((-.75,.22,-1),.03,(6.0,3.0,1.35)),bilgi=ortak('Çöl Gün Batımı',11,[.95,.46,.24,.007],m,.86,toz=1,adim='sand',golge=[.7,.85]))
def magara():
    D=Dunya(71);r=D.r;D.ot=(96,150,60);f=gurultu(31)
    su=lambda x,z:((x-8)/5)**2+((z+8)/4)**2<1
    g=zemin(D,29,lambda x,y,z,h,f:'moss_block' if f(x,z,5)>.36 else 'stone',lambda x,y,z,h,f:'stone' if (x*7+z*3+y)%11 else 'andesite',yuk=12,delik=lambda x,z,f:su(x,z))
    for x in range(3,14):
        for z in range(-13,-3):
            if su(x,z):D.koy(x,-3,z,'clay');D.kutu((x,-1,z),(x+1,-.15,z+1),'block/water_still',tint=(63,140,228),yuzler='up',emis=(.02,.10,.16))
    D.isik((8.5,.4,-7.5),(1,5,8),.6,0)
    for x in range(-34,35):
        for z in range(-46,5):
            h=10+int(4*f(x+50,z,6));yk=math.hypot(x*.9,z+4)
            for y in range(h,h+3):D.koy(x,y,z,'moss_block' if y==h and f(x+20,z,4)>.5 else 'stone')
            if (x,h-1,z) in D.b or yk>20:continue
            q=r.random()
            if q<.055:
                n=int(r.integers(2,6))
                for i in range(1,n+1):
                    b=r.random()<.5;D.koy(x,h-i,z,'cave_vines' if i==n else 'cave_vines_plant',('age=0,' if i==n else '')+'berries=%s'%('true' if b else 'false'),emis=(2.4,1.2,.3) if b else None)
                    if b and i==n and yk<15:D.isik((x+.5,h-i+.2,z+1.1),(3.4,1.9,.6),.2)
            elif q<.075:
                n=int(r.integers(2,5))
                for i in range(1,n+1):D.koy(x,h-i,z,'pointed_dripstone','thickness=%s,vertical_direction=down,waterlogged=false'%('base' if i==1 and n>2 else 'tip' if i==n else 'frustum' if i==n-1 else 'middle'))
    # ametist jeodu
    for cx,cy,cz,R in((-8,2,-11,5),(9,3,-17,6)):
        for x in range(-R,R+1):
            for y in range(-R,R+1):
                for z in range(-R,R+1):
                    d=math.sqrt(x*x+y*y+z*z);p=(cx+x,cy+y,cz+z)
                    if z>R*.35:
                        if d<R:D.b.pop(p,None)
                        continue
                    if d<R-1.2:D.b.pop(p,None)
                    elif d<R-.2:D.koy(*p,'amethyst_block',emis=(.22,.10,.42))
                    elif d<R+.7:D.koy(*p,'calcite')
        for i in range(26):
            a,b=r.random()*6.28,r.random()*1.4-.3;d=R-1.8;x,y,z=d*math.cos(a)*math.cos(b),d*math.sin(b),-abs(d*math.sin(a)*math.cos(b))
            kristal(D,cx+.5+x,cy+y,cz+z+.6,1+r.random()*1.2,'block/amethyst_block',(1.6,.7,3.2),.16,float(r.random()-.5))
        D.isik((cx+.5,cy+.5,cz+R*.5),(26,12,52),.7,0)
    for x,z in((-5,-4),(5,-5),(-3,-8),(-11,-4),(11,-3)):
        y=g(x,z);k=str(r.choice(['ochre_froglight','verdant_froglight','pearlescent_froglight']))
        if y>-50:D.koy(x,y,z,k,'axis=y',emis=(2.6,2.1,1.2) if k[0]=='o' else (1.5,2.6,1.6) if k[0]=='v' else (2.4,1.7,2.5));D.isik((x+.5,y+.6,z+1.4),(8,7,5.5),.3)
    yay(D,g,r,[(.16,'short_grass',''),(.06,'azalea',''),(.04,'flowering_azalea',''),(.12,'moss_carpet','')])
    D.isik((.5,4.0,7),(13,11,9),.5,0)
    m=masa(D,-1,0,-3)
    kur(D,'magara',CAMS,N=N,gok=((.01,.015,.02),(.01,.02,.02),(0,0,0)),bilgi=ortak('Kristal Mağara',12,[.015,.03,.04,.02],m,1.25,toz=1,atesbocek=1,golge=[.2,.3]))
N=int(_a[2]) if len(_a)>2 else 24
globals()[SAH]()
