# RPG sahneleri: yanan koy, kale koprusu, istila, ejderha, kusatma, mezarlik, buyucu kulesi, taht odasi, zindan, krallik
import sys
_b=sys.argv;SEC=_b[1];sys.argv=[_b[0],'gurultu','24']
src2=open('evren.py').read().rsplit("globals()[SAH]()",1)[0]
exec(compile(src2,'evren.py','exec'))
N=int(_b[2]) if len(_b)>2 else 24
CIT='east=false,west=false,north=false,south=false,waterlogged=false'
def alev(D,x,y,z,s=1.,isik=1.,ruh=False):
    e=(3.1,1.25,.27) if not ruh else (.5,2.6,3.0)
    D.model((x+.5-s/2,y,z+.5-s/2),'soul_fire' if ruh else 'fire','' if ruh else 'age=0,east=false,north=false,south=false,up=false,west=false',olcek=s,don=float(D.r.random()*20),emis=e)
    if isik:c=(24,9.5,2.2) if not ruh else (3,15,18);D.isik((x+.5,y+.75*s,z+.5),tuple(v*isik for v in c),.35)
def ayna(D,x=-4.75,y=0,z=-3):
    """bilgisayar yerine buyulu ayna: ekran burada acilir"""
    a,b,c,d=x-.78,y+1.47,x+.78,y+2.35
    D.kutu((a-.16,b-.16,z-.12),(c+.16,d+.16,z),'block/dark_oak_planks')
    for p,q in(((a-.16,b-.16),(c+.16,b)),((a-.16,d),(c+.16,d+.16)),((a-.16,b),(a,d)),((c,b),(c+.16,d))):D.kutu((p[0],p[1],z),(q[0],q[1],z+.09),'block/gold_block')
    for s in(a-.02,c+.02):D.kutu((s-.09,y,z-.14),(s+.09,b-.1,z+.02),'block/dark_oak_log')
    D.kutu((x-.12,d+.12,z-.05),(x+.12,d+.4,z+.1),'block/emerald_block',emis=(.3,2.4,1.0),don=45)
    for s in(-.5,0,.5):D.isik((x+s,y+1.9,z+.25),(.25,.2,.6),.15,0)
    return [a,b,c,d,z+.03]
def bayrak(D,x,y,z,h=3,w=1.1,renk='red',arma=True):
    D.kutu((x-w/2-.1,y-.02,z-.03),(x+w/2+.1,y+.08,z+.07),'block/dark_oak_log')
    D.kutu((x-w/2,y-h,z),(x+w/2,y,z+.05),f'block/{renk}_wool');D.kutu((x-w/2,y-h-.35,z),(x-w/6,y-h,z+.05),f'block/{renk}_wool');D.kutu((x+w/6,y-h-.35,z),(x+w/2,y-h,z+.05),f'block/{renk}_wool')
    if arma:
        t=y-h*.62;D.kutu((x-.3*w,t,z+.05),(x+.3*w,t+.16*w,z+.08),'block/gold_block')
        for q,u in((-.3,.42),(-.06,.52),(.18,.42)):D.kutu((x+q*w,t+.16*w,z+.05),(x+(q+.12)*w,t+u*w,z+.08),'block/gold_block')
def tas(r,k=0):
    q=r.random();return 'cracked_stone_bricks' if q<.12 else 'mossy_stone_bricks' if q<.12+k else 'andesite' if q<.2+k else 'stone_bricks'
def ev(D,x,y,z,w=6,d=5,h=3,yan=0,duvar='white_terracotta',cati='dark_oak',hasar=0.):
    r=D.r
    for a in range(w):
        for c in range(d):
            D.koy(x+a,y-1,z+c,'cobblestone')
            for k in range(-3,0):D.koy(x+a,y+k,z+c,'cobblestone')
            ken=a in(0,w-1) or c in(0,d-1);kose=a in(0,w-1) and c in(0,d-1)
            if not ken:continue
            for k in range(h):
                if c==d-1 and a==w//2 and k<2:continue
                if r.random()<hasar and not kose:continue
                pen=k==1 and not kose and ((c==d-1 and abs(a-w//2)==2) or (a in(0,w-1) and c==d//2))
                if pen:
                    if yan:D.koy(x+a,y+k,z+c,'orange_stained_glass',emis=(2.4,.95,.2))
                    else:D.koy(x+a,y+k,z+c,'yellow_stained_glass',emis=(2.6,1.6,.55))
                else:D.koy(x+a,y+k,z+c,*(('oak_log','axis=y') if kose else ('cobblestone','') if k==0 else ('stripped_oak_log','axis=x' if c in(0,d-1) else 'axis=z') if k==h-1 else (duvar,'')))
    if not hasar:D.koy(x+w//2,y,z+d-1,'oak_door','facing=south,half=lower,hinge=left,open=false,powered=false');D.koy(x+w//2,y+1,z+d-1,'oak_door','facing=south,half=upper,hinge=left,open=false,powered=false')
    n=(w+2)//2;tepe=[]
    for i in range(n+((w+2)%2)):
        L,R=x-1+i,x+w-i
        for c in range(-1,d+1):
            for X,f in((L,'east'),(R,'west')):
                if L>R or r.random()<hasar*1.6:continue
                if L==R:D.koy(X,y+h+i-1,z+c,cati+'_slab','type=bottom,waterlogged=false')
                elif yan and r.random()<.3:D.koy(X,y+h+i-1,z+c,'coal_block' if r.random()<.6 else 'magma_block')
                else:D.koy(X,y+h+i-1,z+c,cati+'_stairs',f'facing={f},half=bottom,shape=straight,waterlogged=false')
                tepe.append((X,y+h+i,z+c))
        for c in(0,d-1):
            for a in range(L+1,R):
                if (a,y+h+i-1,z+c) not in D.b and 0<=a-x<w and r.random()>hasar:D.koy(a,y+h+i-1,z+c,cati+'_planks')
    if yan:
        r.shuffle(tepe);bos=[p for p in tepe if tuple(p) not in D.b]
        for i,p in enumerate(bos[:int(yan*len(bos)*.2)+3]):alev(D,p[0],p[1]-.15,p[2],1.1+r.random()*1.1,.8 if i%3==0 else 0)
        alev(D,x+w//2,y,z+d//2,1.6,1);D.isik((x+w/2,y+1.4,z+d+.8),(26,10,2.4),.4)
    else:D.isik((x+w/2,y+1.6,z+d+.7),(7,4,1.4),.2)
def burc(D,x,y,z,R=3,h=10,cati='blue_terracotta',mazgal=True,k=.1,pen=True):
    r=D.r
    for a in range(-R,R+1):
        for c in range(-R,R+1):
            u=math.hypot(a,c)
            if u>R+.35:continue
            if u>R-.85:
                for i in range(-5,h):D.koy(x+a,y+i,z+c,tas(r,k))
            D.koy(x+a,y+h-1,z+c,'stone_bricks')
    for a in range(-R-1,R+2):
        for c in range(-R-1,R+2):
            u=math.hypot(a,c)
            if u<=R+1.35:
                D.koy(x+a,y+h,z+c,'stone_bricks')
                if u>R+.25:
                    D.koy(x+a,y+h+1,z+c,'stone_bricks')
                    if (a+c)%2==0:D.koy(x+a,y+h+2,z+c,'stone_bricks')
    if cati:
        n=int(R*2.2)+2
        for i in range(n):
            q=(R+.4)*(1-i/n)
            for a in range(-R,R+1):
                for c in range(-R,R+1):
                    if math.hypot(a,c)<=q+.2:D.koy(x+a,y+h+2+i,z+c,cati)
        D.kutu((x+.44,y+h+2+n,z+.44),(x+.56,y+h+4.6+n,z+.56),'block/iron_block');D.kutu((x+.56,y+h+3.6+n,z+.47),(x+1.9,y+h+4.5+n,z+.53),'block/red_wool')
    if pen:
        for i in range(3,h-2,4):D.koy(x,y+i,z+R,'yellow_stained_glass',emis=(1.7,.95,.3));D.koy(x,y+i+1,z+R,'yellow_stained_glass',emis=(1.7,.95,.3));D.isik((x+.5,y+i+1,z+R+1.8),(7,3.8,1.2),.25)
def sur(D,x0,x1,y,z,h=6,kal=2,k=.1):
    r=D.r
    for x in range(x0,x1+1):
        for c in range(kal):
            for i in range(-4,h):D.koy(x,y+i,z-c,tas(r,k))
        D.koy(x,y+h,z,'stone_bricks')
        if x%2==0:D.koy(x,y+h+1,z,'stone_bricks')
def surz(D,x,z0,z1,y,h=6,kal=2,k=.1):
    r=D.r
    for z in range(z0,z1+1):
        for c in range(kal):
            for i in range(-4,h):D.koy(x+c,y+i,z,tas(r,k))
        for X in(x,x+kal-1):
            D.koy(X,y+h,z,'stone_bricks')
            if z%2==0:D.koy(X,y+h+1,z,'stone_bricks')
def mesale(D,x,y,z,ruh=False,g=1.):
    D.kutu((x+.42,y,z+.42),(x+.58,y+1.5,z+.58),'block/dark_oak_log');D.kutu((x+.3,y+1.5,z+.3),(x+.7,y+1.66,z+.7),'block/iron_block');alev(D,x,y+1.62,z,.75,.42*g,ruh)
def olu_agac(D,x,y,z,h=6,yan=False):
    r=D.r;t='dark_oak_log'
    for i in range(h):D.koy(x,y+i,z,t,'axis=y')
    for i in range(int(h*.45),h):
        if r.random()<.75:
            dx,dz=[(1,0),(-1,0),(0,1),(0,-1)][int(r.integers(0,4))];n=int(r.integers(1,4))
            for j in range(1,n+1):D.koy(x+dx*j,y+i,z+dz*j,t,'axis='+('x' if dx else 'z'))
            D.koy(x+dx*n,y+i+1,z+dz*n,'dark_oak_fence',CIT)
            if yan:alev(D,x+dx*n,y+i+1,z+dz*n,1.1,.35)
def iso(ad,gok,sis,m,poz,hedef,uzak=(17,19,21),fov=24,**k):
    b=ortak(ad,gok,sis,m,poz,**k);h=hedef;b['kam']=[[h[0]+uzak[0],h[1]+uzak[1],h[2]+uzak[2]],list(h),fov]
    o=b['oyuncu'];b['yakin']=[[o[0]-.7,o[1]+1.65,o[2]+2.7],[o[0]-.35,o[1]+1.38,o[2]-.4],40];b['oyuncu'][3]=-math.degrees(math.atan2(uzak[0],uzak[2]))*.8;return b,[tuple(b['kam'][0]),tuple(b['yakin'][0]),tuple(b['ekran'][0])]
def yol(D,g,x0,x1,z0,z1,ad=('dirt_path','gravel','coarse_dirt')):
    for x in range(x0,x1+1):
        for z in range(z0,z1+1):
            y=g(x,z)
            if (x,y-1,z) in D.b and D.r.random()<.93:D.koy(x,y-1,z,ad[int(D.r.integers(0,len(ad)))])
Z,V='zombie','villager'
_ort=ortak
def ortak(ad,gok,sis,m,poz,**k):
    b=_ort(ad,gok,sis,m,poz,**k);x=(m[0]+m[2])/2;y=(m[1]+m[3])/2;b['ekran']=[[x,y,m[4]+1.67],[x,y,m[4]],36];return b
# ---------------------------------------------------------------- 1
def yankoy():
    D=Dunya(101);r=D.r;D.ot=(84,96,48);g=arazi(D,33,False,yuk=5,duz=9)
    for a in ((-12,-9,6,5),(-5,-15,7,5),(5,-12,6,5),(11,-7,6,6),(12,-19,6,5),(-14,-20,7,5),(1,-25,7,5)):ev(D,a[0],max(0,g(a[0]+2,a[1]+4)),a[1],a[2],a[3],yan=.55 if a[1]>-18 else .8,hasar=.10,duvar=str(r.choice(['white_terracotta','oak_planks','cobblestone'])))
    # kilise kulesi, yaniyor
    y=g(-1,-31)
    for a in range(5):
        for c in range(5):
            for i in range(15):
                if (a in(0,4) or c in(0,4)) and r.random()>.05:D.koy(-3+a,y+i,-34+c,tas(r) if not(a==2 and c==4 and i%5==3) else 'orange_stained_glass',emis=(4,1.6,.4) if (a==2 and c==4 and i%5==3) else None)
    for a in range(5):
        for c in range(5):
            if r.random()<.6:alev(D,-3+a,y+15,-34+c,2.2,.9 if (a+c)%3==0 else 0)
    yol(D,g,-1,2,-22,5);yol(D,g,-9,10,-6,-4)
    for x,z,h in((-9,-3,6),(9,-1,5),(-15,-5,8),(16,-3,8),(8,-16,7),(-8,-22,7),(18,-14,8)):olu_agac(D,x,g(x,z),z,h,yan=r.random()<.6)
    for x,z in((-4,-5),(6,-4),(-6,-9),(4,-7),(-10,-2),(9,-5)):alev(D,x,g(x,z),z,1.2+r.random()*.5,.7)
    for x,z in((-5,-3),(5,-2),(-4,-9)):D.koy(x,g(x,z),z,'hay_block','axis=x');alev(D,x,g(x,z)+1,z,1.3,.6)
    for x in range(-13,-5):
        if r.random()<.8:D.koy(x,g(x,-1),-1,'oak_fence','east=true,west=true,north=false,south=false,waterlogged=false')
    yay(D,g,r,[(.10,'short_grass',''),(.05,'dead_bush','')],bos=lambda x,z:abs(x)<5 and -24<z<5)
    D.isik((.5,4,7),(13,6.5,3),.5,1)
    m=ayna(D)
    kd=[[V,-12,0,-5.2,12,-4.6,3.6,0,1],[V,-12,0,-5.2,12,-4.6,3.6,.07,1],[Z,-12,0,-5.2,12,-4.6,3.6,-.14,1],[Z,-12,0,-5.7,12,-5.1,3.6,-.20,1],[Z,-12,0,-4.8,12,-4.2,3.6,-.27,1],
        [V,.2,0,-17,-.6,-6.2,3.0,.3,1],[Z,.2,0,-17,-.6,-6.2,3.0,.12,1],[Z,.9,0,-17,.3,-6.2,3.0,0,1],[V,12,0,-8.0,-12,-7.6,3.2,.5,1],[Z,12,0,-8.0,-12,-7.6,3.2,.38,1],[Z,-2.4,0,-9.2,0,0,0,0,0,25],['iron_golem',3.9,0,-7.6,0,0,0,0,0,-60]]
    kur(D,'yankoy',CAMS,N=N,gok=((.10,.09,.13),(.42,.16,.07),(.10,.05,.03)),gunes=((-.4,.7,.5),.2,(.16,.18,.30)),bilgi=ortak('Yanan Köy',13,[.20,.085,.055,.016],m,1.05,kor=1,yagmur=340,simsek=1,kadro=kd,adim='gravel',golge=[.2,.5],atesler=[[-4+.5,.6,-4.5],[6.5,.6,-3.5],[4.5,.6,-6.5]]))
# ---------------------------------------------------------------- 2
def kale():
    D=Dunya(103);r=D.r;D.ot=(86,120,60);f=gurultu(7)
    su=lambda x,z:-9<=z<=2
    for x in range(-34,35):
        for z in range(-40,22):
            if su(x,z):
                D.koy(x,-6,z,'gravel');D.kutu((x,-5,z),(x+1,-3.2,z+1),'block/water_still',tint=(44,84,150),yuzler='up')
                for y in range(-5,0):
                    if z in(-9,2):D.koy(x,y,z,tas(r,.35))
            else:
                h=0
                if z>2:h=int(max(0,abs(x)-7)*.25*f(x,z,6)*2.2)
                for y in range(-3,h):D.koy(x,y,z,'grass_block' if y==h-1 else 'dirt','snowy=false' if y==h-1 else '')
    # kopru
    for z in range(-10,4):
        for x in range(-2,3):D.koy(x,-1,z,'spruce_planks' if -5<=z<=-2 else tas(r))
        for x in(-3,3):
            D.koy(x,-1,z,'stone_bricks');
            if not -5<=z<=-2:D.koy(x,0,z,'stone_brick_wall','up=true,east=none,west=none,north=low,south=low,waterlogged=false')
            else:D.koy(x,0,z,'dark_oak_fence','east=false,west=false,north=true,south=true,waterlogged=false')
    for z in(-9,-6,-1,2):
        for x in range(-3,4):
            for y in range(-6,-1):
                if abs(x)>1 or y>-3:D.koy(x,y,z,tas(r,.3))
    for z in(-7,2):
        for x in(-3,3):mesale(D,x,1,z,g=1.6)
    # kapi binasi
    sur(D,-26,-7,0,-10,7);sur(D,7,26,0,-10,7)
    for x in range(-3,4):
        for y in range(0,9):
            if abs(x)<=1 and y<4:continue
            for z in(-10,-11,-12):D.koy(x,y,z,tas(r))
    for x in(-1,0,1):
        D.koy(x,3,-11,'iron_bars','east=true,west=true,north=false,south=false,waterlogged=false')
    for x in range(-3,4):
        if x%2:D.koy(x,9,-10,'stone_bricks')
    D.isik((.5,1.6,-9.0),(16,8,2.6),.3)
    burc(D,-5,0,-11,3,10,'blue_terracotta');burc(D,6,0,-11,3,10,'blue_terracotta');burc(D,-22,0,-12,3,9,'blue_terracotta');burc(D,20,0,-12,3,9,'blue_terracotta')
    bayrak(D,-4.5,7.5,-6.55,3.6,1.6,'red');bayrak(D,6.5,7.5,-6.55,3.6,1.6,'red');bayrak(D,.5,8.6,-8.95,2.6,1.5,'blue')
    # ic kale
    for x in range(-24,25):
        for z in range(-36,-12):D.koy(x,-1,z,'cobblestone' if r.random()<.4 else 'gravel' if r.random()<.4 else 'stone_bricks')
    for x in range(-8,10):
        for z in range(-34,-22):
            if x in(-8,9) or z in(-34,-23):
                for y in range(0,14):D.koy(x,y,z,tas(r) if not(z==-23 and x%4==0 and y%5 in(2,3)) else 'yellow_stained_glass',emis=(1.7,.95,.3) if (z==-23 and x%4==0 and y%5 in(2,3)) else None)
            D.koy(x,14,z,'stone_bricks')
    burc(D,-9,0,-24,3,17);burc(D,10,0,-24,3,17);ev(D,-20,0,-22,6,5);ev(D,14,0,-22,6,5)
    # karsi yaka: cadirlar, yol
    for x in range(-1,2):
        for z in range(3,18):D.koy(x,-1,z,'dirt_path' if r.random()<.8 else 'gravel')
    for x,z,h in((-9,7,6),(-13,10,7),(-7,14,6),(-16,5,7),(12,14,6),(17,8,7)):cam(D,x,z,max(0,0),h,False)
    m=ayna(D,9.5,0,4)
    PL=(1.6,0,-1.6)
    b,c=iso('Kale Köprüsü',14,[.035,.055,.09,.004],m,1.25,(-2.6,.6,-4.2),uzak=(17,18,20),fov=26,PL=PL,T=(.4,0,-3.6),K=(-1.2,0,-1.2),yagmur=420,simsek=1,adim='stone',golge=[.3,.3],isokam=1,
        kadro=[['iron_golem',-1.2,0,-8.4,0,0,0,0,0,10],[V,1.9,0,-8.2,0,0,0,0,0,-10],['pillager',.4,0,13,.4,3.4,1.5,0,1],['pillager',-.5,0,13,-.5,3.4,1.5,.12,1],['pillager',1.3,0,13,1.3,3.4,1.5,.2,1],['ravager',.4,0,13,.4,3.4,1.5,.55,1],['vindicator',-.6,0,13,-.6,3.4,1.5,.75,1],[V,-11,8,-10.5,-18,-10.5,1.4,0,2],[V,11,8,-10.5,18,-10.5,1.4,.4,2]])
    kur(D,'kale',c,N=N,gok=((.10,.14,.24),(.12,.16,.24),(.04,.05,.07)),gunes=((.5,.8,.35),.12,(.45,.55,.85)),bilgi=b,altb=(27,36),prob=((-14,-1.5,-18),(14,9,14),1.))
# ---------------------------------------------------------------- 3
def istila():
    D=Dunya(107);r=D.r;D.ot=(74,84,52);g=arazi(D,37,False,yuk=6,duz=10)
    # kazikli sur ve kirik kapi
    for x in range(-22,23):
        if abs(x)<3:continue
        y=g(x,-9);h=4+(x*7)%2
        for i in range(-1,h):D.koy(x,y+i,-9,'spruce_log','axis=y')
        D.kutu((x+.25,y+h,-8.75),(x+.75,y+h+.6,-8.25),'block/spruce_log')
    for x in(-3,3):
        for i in range(7):D.koy(x,i,-9,'dark_oak_log','axis=y')
        mesale(D,x,7,-9,g=1.8)
    for x in range(-4,5):D.koy(x,6,-9,'dark_oak_log','axis=x')
    bayrak(D,.5,5.9,-7.95,1.7,1.5,'black')
    for x,z in((-5,-7),(6,-7),(-8,-6),(9,-6)): # barikat
        D.kutu((x-1,g(x,z)+.2,z),(x+1.4,g(x,z)+.4,z+.2),'block/stripped_spruce_log',don=35);D.kutu((x-1,g(x,z)+.2,z+.3),(x+1.4,g(x,z)+.4,z+.5),'block/stripped_spruce_log',don=-35);mesale(D,x+1,g(x,z),z+1,g=.9)
    for a in((-13,-21,6,5),(7,-21,7,5),(-3,-28,7,5)):ev(D,a[0],max(0,g(a[0]+2,a[1]+4)),a[1],a[2],a[3],yan=.5,hasar=.08)
    for x,z,h in((-12,-4,8),(13,-4,8),(-17,-7,9),(18,-6,9),(-9,-14,7),(11,-13,8)):olu_agac(D,x,g(x,z),z,h)
    yol(D,g,-2,2,-24,5)
    for x,z in((-3.6,-2.8),(4.8,-2.4)):mesale(D,int(x),0,int(z),g=1.1)
    yay(D,g,r,[(.12,'short_grass',''),(.05,'dead_bush','')],bos=lambda x,z:abs(x)<5 and -24<z<5)
    m=ayna(D);D.isik((.5,4,7),(9,6,5),.5,0)
    kd=[[Z if i%4 else 'husk',-2.4+(i*1.37)%5.0,0,-20,-2.4+(i*1.37)%5.0,-5.4,1.05,i/13,1] for i in range(13)]+[['skeleton',-6.5,0,-4.5,0,0,0,0,0,150],['iron_golem',4.2,0,-4.4,0,0,0,0,0,150],['iron_golem',-3.3,0,-4.9,0,0,0,0,0,190],[V,5.7,0,-1.4,0,0,0,0,0,130]]
    kur(D,'istila',CAMS,N=N,gok=((.16,.05,.06),(.24,.07,.07),(.05,.03,.03)),gunes=((.35,.5,-.9),.08,(.95,.26,.20)),bilgi=ortak('Zombi İstilası',17,[.12,.035,.04,.028],m,1.2,kor=1,kadro=kd,adim='gravel',golge=[-.3,.6]))
# ---------------------------------------------------------------- 4
def ejderha():
    D=Dunya(109);r=D.r;D.ot=(70,66,44)
    lavk=lambda x,z,f:abs(x-7-3*math.sin(z*.2))<1.6 and z<-3
    g=zemin(D,43,lambda x,y,z,h,f:'blackstone' if f(x,z,4)>.55 else 'gravel' if f(x,z,3)>.5 else ('grass_block','snowy=false') if f(x,z,8)>.6 else 'basalt',lambda *a:'blackstone',yuk=12,delik=lavk)
    f=gurultu(2)
    for x in range(-4,16):
        for z in range(-46,-2):
            if lavk(x,z,f):
                D.koy(x,-3,z,'blackstone');D.kutu((x,-1.4,z),(x+1,-.3,z+1),'block/lava_still',emis=(5.5,2.2,.5),yuzler='up')
                if z%4==0 and z>-26:D.isik((x+.5,.2,z+.5),(17,5.6,.9),.6)
    burc(D,-9,0,-13,3,12,None,k=0);burc(D,1,1,-22,4,17,None,k=0);burc(D,14,1,-20,3,9,None,k=0);sur(D,-6,-3,0,-15,6);sur(D,-26,-13,0,-15,7);sur(D,6,11,0,-22,7)
    # yikik kisimlar
    for (x,y,z) in [p for p in D.b if (p[1]>9 and p[0]>-9 and p[0]<-3 and p[2]<-9) or (p[1]>13+3*f(p[0],p[2],2) and p[0]>0 and p[2]<-16 and p[2]>-28)]:D.b.pop((x,y,z))
    for i in range(60):
        x,z=int(r.integers(-14,13)),int(r.integers(-20,-5));y=g(x,z)
        if y>-50 and (x,y,z) not in D.b and not(abs(x)<4 and z>-6):D.koy(x,y,z,tas(r))
    for x,y,z in((-8,10,-12),(-10,12,-13),(2,15,-20),(0,14,-23),(3,16,-22),(14,11,-18),(-20,8,-15),(-15,8,-15),(-5,7,-15),(8,8,-22)):alev(D,x,y,z,2.0+r.random(),1.2)
    for x,z in((-5,-5),(-7,-8),(4,-7),(-3,-11),(11,-7),(-11,-6)):
        if g(x,z)>-50:alev(D,x,g(x,z),z,1.5,.8)
    for x,z,h in((-13,-5,7),(12,-3,6),(-6,-7,5),(-18,-9,8)):olu_agac(D,x,max(0,g(x,z)),z,h,True)
    bayrak(D,-8.5,9.4,-8.55,4,1.7,'red')
    m=ayna(D);D.isik((.5,4,7),(14,7,3.4),.5,1)
    kd=[['ender_dragon',3,8.2,-17,9,5,.42,0,3],['phantom',-6,9,-14,6,3,.6,.3,3],['phantom',6,10,-15,5,4,.55,.8,3],[V,-10,0,-7,-3.6,-3.4,2.8,0,1],['zombie',-3.6,0,-8.2,0,0,0,0,0,20],['skeleton',4.4,0,-5.4,0,0,0,0,0,-15],['iron_golem',-4.6,0,-3.4,0,0,0,0,0,165]]
    kur(D,'ejderha',CAMS,N=N,gok=((.16,.06,.04),(.50,.17,.06),(.12,.04,.02)),gunes=((-.3,.6,-.7),.2,(.6,.22,.10)),bilgi=ortak('Ejderha Saldırısı',15,[.25,.08,.04,.013],m,1.0,kor=1,kadro=kd,golge=[-.3,.5],atesler=[[-4.5,.6,-4.5],[4.5,.6,-6.5]]))
# ---------------------------------------------------------------- 5
def kusatma():
    D=Dunya(113);r=D.r;D.ot=(82,98,54);f=gurultu(9)
    for x in range(-30,31):
        for z in range(-34,20):
            h=int(max(0,math.hypot(x,z+3)-15)*.22*f(x,z,6)) if z>-14 else 0
            for y in range(-3,h):D.koy(x,y,z,('grass_block' if f(x,z,4)>.5 else 'coarse_dirt') if y==h-1 else 'dirt','snowy=false' if (y==h-1 and f(x,z,4)>.5) else '')
    sur(D,-30,-4,0,-11,8,3);sur(D,5,30,0,-11,8,3)
    for x in range(-4,6): # delinmis duvar
        k=abs(x-.5);
        for y in range(0,8):
            if y>7.5-k*1.0+f(x,y,1.5)*2 or k>3.8:
                for z in(-11,-12,-13):D.koy(x,y,z,tas(r))
    for i in range(46):
        x,z=int(r.normal(.5,3)),int(r.normal(-9,2.2));
        if z<-5 and (x,0,z) not in D.b:D.koy(x,0,z,tas(r));
        if r.random()<.2 and (x,0,z) in D.b and z<-7:D.koy(x,1,z,tas(r))
    burc(D,-13,0,-12,3,11,'red_terracotta');burc(D,14,0,-12,3,11,'red_terracotta');burc(D,0,0,-28,5,16,'red_terracotta')
    ev(D,-10,0,-23,6,5,yan=.7,hasar=.08);ev(D,6,0,-23,6,5,yan=.6,hasar=.08)
    bayrak(D,-12.5,9.5,-8.5,4,1.7,'red');bayrak(D,14.5,9.5,-8.5,4,1.7,'red')
    # mancinik
    def mancinik(x,z):
        for a in(-1,1):
            D.kutu((x+a-.15,.3,z-1.6),(x+a+.15,.6,z+1.6),'block/spruce_log');D.kutu((x+a-.12,.6,z-.15),(x+a+.12,2.8,z+.15),'block/spruce_log')
            for b in(-1.2,1.2):D.kutu((x+a-.32,0,z+b-.42),(x+a+.32,.84,z+b+.42),'block/dark_oak_planks')
        D.kutu((x-1.2,2.6,z-.12),(x+1.2,2.84,z+.12),'block/spruce_log')
        for i in range(9):D.kutu((x-.12,1.2+i*.36,z+1.9-i*.42),(x+.12,1.5+i*.36,z+2.4-i*.42),'block/stripped_spruce_log')
        D.kutu((x-.45,4.2,z-1.9),(x+.45,4.5,z-1.0),'block/dark_oak_planks');D.kutu((x-.3,4.5,z-1.75),(x+.3,5.1,z-1.15),'block/magma_block',emis=(4,1.5,.3));D.isik((x,5.6,z-1.4),(9,3.5,.8),.3)
    mancinik(-8,4);mancinik(9.5,6)
    for x,y,z in((-6,9,-11),(8,9,-11),(-18,9,-11),(20,9,-12),(-2,0,-15),(4,0,-16)):alev(D,x,y,z,1.8,1.2)
    for x,z in((-5,-3),(6,-4),(-10,-6),(11,-2),(-3,5),(3,8)):alev(D,x,0,z,1.2,.6)
    for x,z in((-6,1),(9,3)):mesale(D,x,0,z,g=1.2)
    m=ayna(D,12,0,7)
    PL=(5.4,0,.2)
    kd=[['pillager',-9+(i*2.3)%9,0,12,-2.4+(i*1.1)%4,-9.4,1.9,i/9,1] for i in range(9)]+[['ravager',-3,0,12,-.5,-9.2,1.9,.45,1],['vindicator',1.0,0,12,1.6,-9.2,2.1,.2,1],['witch',-9.4,0,1.6,0,0,0,0,0,160],['iron_golem',-2.6,0,-13.2,0,0,0,0,0,0],['iron_golem',3.4,0,-13.4,0,0,0,0,0,10],['skeleton',-7.5,9,-11.4,0,0,0,0,0,10],['skeleton',10.5,9,-11.4,0,0,0,0,0,-10]]
    b,c=iso('Kale Kuşatması',13,[.16,.075,.05,.004],m,1.1,(-2.8,1.6,-4.4),uzak=(-15,17,22),fov=29,PL=PL,T=(3.8,0,1.2),K=(7.0,0,-.8),kor=1,yagmur=300,simsek=1,adim='grass',golge=[.3,.4],kadro=kd,atesler=[[-4.5,.6,-2.5],[6.5,.6,-3.5]])
    kur(D,'kusatma',c,N=N,gok=((.10,.09,.13),(.32,.14,.07),(.08,.05,.03)),gunes=((-.4,.8,.4),.15,(.40,.38,.5)),bilgi=b,altb=(27,36),prob=((-14,-1.5,-18),(14,10,13),1.))
# ---------------------------------------------------------------- 6
def mezarlik():
    D=Dunya(127);r=D.r;D.ot=(70,92,66);g=arazi(D,51,False,yuk=6,duz=8)
    for i in range(30):
        x,z=-13+(i%7)*4+int(r.integers(0,2)),-5-(i//7)*4
        if abs(x-1)<2 or (x>4 and z<-14 and x<13):continue
        y=g(x,z);t=i%3
        D.kutu((x+.1,y,z),(x+.9,y+.16,z+1.9),'block/podzol_top');
        if t==0:D.kutu((x+.12,y,z-.25),(x+.88,y+1.1,z),'block/mossy_cobblestone');D.kutu((x+.25,y+1.1,z-.25),(x+.75,y+1.3,z),'block/mossy_cobblestone')
        elif t==1:D.kutu((x+.4,y,z-.22),(x+.6,y+1.5,z-.02),'block/stone_bricks');D.kutu((x+.08,y+.92,z-.22),(x+.92,y+1.12,z-.02),'block/stone_bricks')
        else:D.kutu((x+.15,y,z-.3),(x+.85,y+.25,z+.1),'block/stone_bricks');D.kutu((x+.32,y+.25,z-.2),(x+.68,y+1.7,z),'block/cracked_stone_bricks')
        if r.random()<.3:D.koy(x,y,z+1,'wither_rose')
    # anit mezar
    X,Z0=5,-20;y=max(0,g(9,-13))
    for a in range(9):
        for c in range(7):
            for k in range(-3,1):D.koy(X+a,y+k-1,Z0+c,'deepslate_bricks')
            if a in(0,8) or c in(0,6):
                for k in range(6):
                    if c==6 and 3<=a<=5 and k<4:continue
                    D.koy(X+a,y+k,Z0+c,'deepslate_bricks' if r.random()<.8 else 'cracked_deepslate_bricks')
    for i in range(5):
        for a in range(-1+i,10-i):
            for c in range(-1,8):D.koy(X+a,y+6+i,Z0+c,'deepslate_tiles')
    D.isik((X+4.5,y+1.6,Z0+4.5),(2,20,16),.4);D.isik((X+4.5,y+2,Z0+8.4),(1,9,7),.4)
    for a in(2,6):mesale(D,X+a,y,Z0+8,True,1.2)
    for x,z,h in((-7,-7,8),(-12,-3,9),(11,-4,8),(-4,-17,9),(17,-10,9),(-17,-12,9),(3,-24,8)):olu_agac(D,x,g(x,z),z,h)
    for x in range(-22,23):
        if abs(x)>2:D.koy(x,g(x,-3) if abs(x)>5 else 0,-3 if abs(x)>5 else -4,'iron_bars','east=true,west=true,north=false,south=false,waterlogged=false') if x%4 else [D.koy(x,(g(x,-3) if abs(x)>5 else 0)+i,-3 if abs(x)>5 else -4,'polished_blackstone_bricks') for i in range(2)]
    for x in(-3,4):
        for i in range(3):D.koy(x,i,-4,'polished_blackstone_bricks')
        D.koy(x,3,-4,'soul_lantern','hanging=false,waterlogged=false',emis=(.6,2.6,3.0));D.isik((x+.5,3.4,-3.1),(2,10,12),.2)
    yol(D,g,-1,2,-30,5,('gravel','coarse_dirt','cobblestone'))
    yay(D,g,r,[(.16,'short_grass',''),(.06,'fern',''),(.03,'brown_mushroom','')],bos=lambda x,z:-2<x<4 and z<5)
    m=ayna(D);D.isik((.5,4,7),(5,8,10),.5,0)
    kd=[['skeleton',-9,0,-7.2,7,-7.0,.9,0,2],['skeleton',2.5,0,-19,0,-6.4,.8,.2,1],['zombie',-1,0,-19,1.6,-6.2,.7,.6,1],['skeleton',-5.2,0,-5.6,0,0,0,0,0,30],['vex',3,2.2,-8,3,1,.7,0,3],['vex',-4,2.6,-9,3,1.2,.6,.5,3],['bat',0,5,-6,5,1.5,1.1,.2,3],['bat',2,6,-9,6,1.5,.9,.7,3],['wither_skeleton',8.4,y,-12.2,0,0,0,0,0,-15]]
    kur(D,'mezarlik',CAMS,N=N,gok=((.05,.10,.12),(.05,.11,.12),(.02,.03,.03)),gunes=((-.55,.6,-.7),.06,(.26,.40,.50)),bilgi=ortak('Lanetli Mezarlık',2,[.035,.085,.09,.035],m,1.35,atesbocek=1,kadro=kd,adim='gravel',golge=[.45,.45]))
# ---------------------------------------------------------------- 7
def buyucu():
    D=Dunya(131);r=D.r;D.ot=(74,120,96);ada=lambda x,z,f:math.hypot(x*.9,(z+3))>12.5+5*f(x,z,5)
    g=zemin(D,57,lambda x,y,z,h,f:('grass_block','snowy=false') if f(x,z,4)>.35 else 'moss_block',lambda x,y,z,h,f:'dirt' if y>h-3 else 'stone',yuk=0,kaba=3,delik=ada);f=gurultu(3)
    for x in range(-17,18):
        for z in range(-19,11):
            if g(x,z)>-50:
                for y in range(-5-int(9*f(x,z,4)*max(0,1-math.hypot(x,z+3)/16)),-3):D.koy(x,y,z,'stone')
    X,Zt=7,-10 # egri kule
    for i in range(24):
        o=int(1.2*math.sin(i*.28));R=3 if i<15 else 4 if i<20 else 3
        for a in range(-R,R+1):
            for c in range(-R,R+1):
                u=math.hypot(a,c)
                if u<=R+.3 and (u>R-.9 or i in(0,14,19)):
                    pn=c==R and a==0 and i%5 in(2,3);D.koy(X+o+a,i,Zt+c,'magenta_stained_glass' if pn else 'deepslate_bricks' if r.random()<.8 else 'amethyst_block',emis=(3.0,.8,4.0) if pn else None)
        if i%5==3:D.isik((X+o+.5,i,Zt+R+1.8),(11,3,15),.3)
    for i in range(10):
        q=4.6*(1-i/10);o=int(1.2*math.sin(24*.28))
        for a in range(-5,6):
            for c in range(-5,6):
                if math.hypot(a,c)<=q+.2:D.koy(X+o+a+(i//5),24+i,Zt+c,'purple_terracotta' if i%3 else 'purple_concrete')
    D.kutu((X-1.1,34.2,Zt+.1),(X+.1,35.6,Zt+1.3),'block/amethyst_block',emis=(3,1.2,6),don=45);D.isik((X-.5,35,Zt+2.4),(30,12,60),.6,0)
    for a in range(-1,2):
        for k in range(3):D.koy(X+a,k,Zt+3,'dark_oak_planks')
    D.isik((X+.5,1.5,Zt+5),(12,5,14),.3)
    # yuzen adalar + zincirler
    for cx,cy,cz,R in((-9,8,-18,4),(-17,3,-24,6),(18,6,-26,6),(0,14,-30,5),(-24,12,-30,5),(25,14,-20,4)):
        for x in range(-R,R+1):
            for z in range(-R,R+1):
                d=math.hypot(x,z)/R
                if d<.95+.2*f(x+cx,z+cz,3):
                    for y in range(-int((1-d)*R*1.3+1),1):D.koy(cx+x,cy+y,cz+z,'grass_block' if y==0 else 'stone','snowy=false' if y==0 else '')
        kristal(D,cx+.5,cy+1,cz+.5,2.5+r.random()*2,'block/amethyst_block',(1.6,.6,3.2),.4,.6);D.isik((cx+.5,cy+3,cz+2),(14,6,30),.5,0)
    # ucan kitaplar, run halkasi
    for i in range(16):
        a=i/16*6.283;D.kutu((-1.5+3.2*math.cos(a)-.12,3.5+.25*math.sin(a*3),-8+3.2*math.sin(a)-.2),(-1.5+3.2*math.cos(a)+.12,4.0+.25*math.sin(a*3),-8+3.2*math.sin(a)+.2),'block/amethyst_block',emis=(1.8,.9,3.8),don=-math.degrees(a))
    for i in range(12):
        a=i/12*6.283+.2;D.kutu((-1.5+1.9*math.cos(a)-.25,1.6+i%3*.9,-8+1.9*math.sin(a)-.18),(-1.5+1.9*math.cos(a)+.25,1.72+i%3*.9,-8+1.9*math.sin(a)+.18),{'*':'block/'+['red','blue','green','brown'][i%4]+'_wool','south':'block/white_wool'},don=float(r.random()*90))
    D.koy(-2,0,-8,'enchanting_table');D.isik((-1.5,2.4,-7.6),(11,6,24),.4,0)
    for x in(-5,2):
        for k in range(3):D.koy(x,g(x,-10)+k,-10,'bookshelf');D.koy(x-1,g(x-1,-10)+k,-10,'bookshelf')
    for x,z,h in((-7,-5,3.5),(4.6,-4,2.4),(-9,-9,4.5),(11,-5,3),(-4,-12,3)):kristal(D,x,max(0,g(int(x),int(z)))-.2,z,h,'block/amethyst_block',(1.5,.6,3.0),.36,float(r.random()-.5));D.isik((x,h*.5+.3,z+1),(8,3.4,16),.3,0)
    yay(D,g,r,[(.2,'short_grass',''),(.05,'allium',''),(.05,'blue_orchid','')])
    m=ayna(D);D.isik((.5,4,7),(10,8,14),.5,0)
    kd=[['allay',-1.5,2.2,-7.5,3,.5,.8,0,3],['allay',3,3,-6,3,.8,.7,.5,3],['vex',7,14,-10,7,2,.4,.3,3],['witch',4.0,0,-5.6,0,0,0,0,0,-20],['cat',-3.4,0,-5.6,0,0,0,0,0,30],['phantom',-6,13,-20,9,3,.4,.6,3]]
    kur(D,'buyucu',CAMS,N=N,gok=((.12,.07,.22),(.16,.09,.28),(.06,.04,.10)),gunes=((-.5,.7,.5),.08,(.50,.42,.85)),bilgi=ortak('Büyücü Kulesi',16,[.08,.04,.15,.010],m,1.15,endtoz=1,kadro=kd,adim='grass',golge=[.4,-.3]))
# ---------------------------------------------------------------- 8
def taht():
    D=Dunya(137);r=D.r
    for x in range(-12,14):
        for z in range(-26,10):
            D.koy(x,-1,z,'polished_andesite' if (x+z)%2 else 'polished_deepslate');D.koy(x,15,z,'dark_oak_planks')
            if z%5==0:D.koy(x,14,z,'dark_oak_log','axis=x')
        for y in range(0,15):D.koy(x,y,-26,tas(r));D.koy(x,y,10,'stone_bricks')
    for z in range(-26,11):
        for y in range(0,15):
            for x in(-13,14):
                pn=z%5 in(2,3) and 4<=y<=10;D.koy(x,y,z,['light_blue','blue','cyan'][y%3]+'_stained_glass' if pn else tas(r),emis=(1.0,1.8,3.0) if pn else None)
    for z in range(-22,8,5):D.isik((-11.4,7.5,z+.5),(12,18,30),1.2,0);D.isik((12.6,7.5,z+.5),(12,18,30),1.2,0)
    for z in range(-25,7,5): # sutunlar
        for x in(-7,7):
            for y in range(0,14):
                D.koy(x,y,z,'polished_blackstone_bricks' if y in(0,13) else 'quartz_pillar','axis=y' if y not in(0,13) else '')
            for a,c in((-1,0),(1,0),(0,1),(0,-1)):D.koy(x+a,0,z+c,'polished_blackstone_bricks');D.koy(x+a,13,z+c,'polished_blackstone_bricks')
            s=1 if x<0 else -1;mesale(D,x+s,2,z,g=1.0);D.kutu((x+.4,2,z+.3),(x+.4+s*1.2,2.2,z+.7),'block/dark_oak_log') if False else None
            if z<4:bayrak(D,x+.5,11.5,z+1.03,4,.9,'red' if (z//5)%2 else 'blue')
    for z in range(-21,10):
        for x in(-1,0,1,2):D.koy(x,0,z,'red_carpet') if not(z>-4 and z<-1 and x in(-1,0)) else None
    for i in range(4): # kursu
        for x in range(-6+i,8-i):
            for z in range(-25,-19-i):D.koy(x,i,z,'polished_blackstone_bricks' if i<3 else 'gold_block' if x in(-3,4) or z==-23+0 and False else 'polished_blackstone')
    for z in range(-22,-18):
        for x in(-1,0,1,2):D.b.pop((x,0,z),None)
    for i in range(4):
        for x in(-1,0,1,2):D.koy(x,i,-19-i,'polished_blackstone_brick_stairs','facing=north,half=bottom,shape=straight,waterlogged=false')
    # taht
    D.kutu((-.4,4,-24.2),(1.4,5,-22.8),'block/gold_block');D.kutu((-.6,4,-24.6),(1.6,8.2,-24.2),'block/gold_block');D.kutu((-.3,5,-24.2),(1.3,7.6,-24.12),'block/red_wool')
    for x in(-.6,1.3):D.kutu((x,5,-24.2),(x+.3,5.7,-22.8),'block/gold_block')
    for x in(-.6,.35,1.3):D.kutu((x,8.2,-24.55),(x+.3,9.0,-24.25),'block/gold_block')
    D.kutu((.3,7.7,-24.18),(.7,8.1,-24.05),'block/emerald_block',emis=(.4,3.2,1.4),don=45)
    bayrak(D,-3.4,12,-24.9,6,2,'red');bayrak(D,4.4,12,-24.9,6,2,'red')
    D.isik((.5,7,-20.5),(34,20,8),.5);
    for z in(-6,-16): # avize
        for i in range(12):
            a=i/12*6.283;D.kutu((.5+2.2*math.cos(a)-.1,9.6,z+2.2*math.sin(a)-.1),(.5+2.2*math.cos(a)+.1,10.0,z+2.2*math.sin(a)+.1),'block/white_concrete',emis=(6,3.4,1.2));D.kutu((.5+2.2*math.cos(a)-.62,9.42,z+2.2*math.sin(a)-.12),(.5+2.2*math.cos(a)+.62,9.6,z+2.2*math.sin(a)+.12),'block/iron_block',don=-math.degrees(a)+90)
        D.kutu((.44,9.5,z-.06),(.56,14,z+.06),'block/iron_block');D.isik((.5,9.2,z),(40,23,9),.8)
    m=ayna(D);D.isik((.5,4,8),(16,11,7),.6,0)
    kd=[['iron_golem',-3.6,0,-13,0,0,0,0,0,40],['iron_golem',4.6,0,-13,0,0,0,0,0,-40],[V,-3.4,0,-7.5,0,0,0,0,0,70],[V,4.4,0,-8,0,0,0,0,0,-70],[V,-3.8,0,-9.6,0,0,0,0,0,80],['evoker',.5,4,-22,0,0,0,0,0,0],['vindicator',-1.9,4,-21.6,0,0,0,0,0,10],['vindicator',2.9,4,-21.6,0,0,0,0,0,-10],['cat',4.4,0,-3.6,0,0,0,0,0,-30]]
    kur(D,'taht',CAMS,N=N,gok=((.2,.3,.5),(.2,.3,.5),(.1,.1,.1)),bilgi=ortak('Taht Odası',12,[.06,.05,.05,.008],m,.8,toz=1,kadro=kd,golge=[0,.4]))
# ---------------------------------------------------------------- 9
def zindan():
    D=Dunya(139);r=D.r;f=gurultu(13)
    def zem(x,z):return 'cobblestone' if f(x,z,2)>.6 else 'mossy_stone_bricks' if f(x,z,3)>.6 else 'cracked_stone_bricks' if r.random()<.15 else 'stone_bricks'
    cuk=lambda x,z:(-11<=x<=-6 and -13<=z<=-6) or (7<=x<=11 and -4<=z<=3)
    for x in range(-13,14):
        for z in range(-17,9):
            if cuk(x,z):
                D.koy(x,-4,z,'blackstone');D.kutu((x,-2.6,z),(x+1,-1.4,z+1),'block/lava_still',emis=(5.5,2.2,.5),yuzler='up')
                if (x+z)%4==0:D.isik((x+.5,-.8,z+.5),(17,5.8,1.0),.5)
            else:
                for y in(-3,-2,-1):D.koy(x,y,z,zem(x,z) if y==-1 else 'deepslate_bricks')
    for x in range(-14,15):
        for y in range(-3,6):D.koy(x,y,-18,'deepslate_bricks' if r.random()<.8 else 'mossy_cobblestone')
    for z in range(-18,9):
        for y in range(-3,6):D.koy(-14,y,z,'deepslate_bricks' if r.random()<.8 else 'mossy_cobblestone')
    for x in range(-14,14):D.koy(x,6,-18,'deepslate_tiles')
    for z in range(-18,9):D.koy(-14,6,z,'deepslate_tiles')
    # duvarda iskelet kapi + parmaklik + zincir
    for x in range(-1,3):
        for y in range(0,4):
            D.b.pop((x,y,-18),None);D.koy(x,y,-19,'black_concrete')
    for x in(-2,3):
        for y in range(0,5):D.koy(x,y,-17,'polished_blackstone_bricks')
    for x in range(-2,4):D.koy(x,4,-17,'chiseled_polished_blackstone')
    D.isik((.5,2,-16.4),(3,16,18),.4)
    for x in(-9,-5,6,10):mesale(D,x,0,-16,True,1.1)
    for z in(-15,-3,4):mesale(D,-13,0,z,True,1.1)
    for x,z in((-4,-12),(5,-12),(-4,-4),(5,-6),(-4,4)):
        for y in range(0,5):D.koy(x,y,z,'polished_blackstone_bricks' if y in(0,4) else 'chiseled_deepslate' if y==2 else 'deepslate_bricks')
        for a,c in((1,0),(-1,0),(0,1),(0,-1)):D.koy(x+a,0,z+c,'deepslate_brick_stairs','facing=%s,half=bottom,shape=straight,waterlogged=false'%{(1,0):'west',(-1,0):'east',(0,1):'north',(0,-1):'south'}[(a,c)])
    # hazine
    for i in range(34):
        a,d=r.random()*6.28,r.random()**.6*2.4;x,z=9+d*math.cos(a),-12+d*math.sin(a);h=.12+max(0,1.2-d*.5)*(.5+.6*r.random());D.kutu((x-.3,0,z-.3),(x+.3,h,z+.3),'block/gold_block' if i%7 else 'block/diamond_block',don=float(r.random()*90))
    D.isik((9,2.4,-10.6),(16,11,3),.4)
    for x,z in((7,-14),(11,-14),(11,-9)):D.kutu((x,0,z),(x+1,.62,z+.8),'block/dark_oak_planks');D.kutu((x-.03,.62,z-.03),(x+1.03,.92,z+.83),'block/dark_oak_log');D.kutu((x+.42,.5,z+.8),(x+.58,.75,z+.87),'block/gold_block')
    # kemikler, orumcek agi
    for i in range(16):
        x,z=r.random()*20-10,r.random()*20-14
        if not cuk(int(math.floor(x)),int(math.floor(z))) and math.hypot(x-1,z)>2.5:D.kutu((x,0,z),(x+.7,.12,z+.12),'block/bone_block_side',don=float(r.random()*180));D.kutu((x+.2,0,z+.3),(x+.55,.33,z+.65),'block/bone_block_top',don=float(r.random()*90))
    for x,y,z in((-13,5,-17),(-13,4,-9),(12,5,-17),(-6,5,-17)):D.koy(x,y,z,'cobweb')
    # sunak
    for a in(-1,0,1,2):
        for c in(-10,-9):D.koy(a,0,c,'polished_blackstone')
    D.kutu((.1,1,-9.4),(.9,2.1,-8.6),'block/amethyst_block',emis=(3,1.0,5),don=45);D.isik((.5,2.7,-8.2),(16,6,28),.4,0)
    m=ayna(D,-10,0,2)
    b,c=iso('Zindan',12,[.03,.03,.045,.003],m,1.3,(-2.4,.4,-3.8),uzak=(16,19,19),fov=26,PL=(2.0,0,.2),T=(.4,0,1.4),K=(-1.4,0,-.4),kor=1,golge=[.1,.2],
        kadro=[['skeleton',-3,0,-7.4,4,-7.2,1.0,0,2],['zombie',4,0,-2,0,0,0,0,0,0],['skeleton',-6,0,-4.4,0,0,0,0,0,60],['wither_skeleton',-3,0,-15.4,0,0,0,0,0,20],['skeleton',-2.6,0,-14.4,4,-14.4,1.0,.4,2],['wither_skeleton',.5,0,-15.6,0,0,0,0,0,0],['zombie',5.4,0,-9.4,0,0,0,0,0,40],['spider',-2,0,5,-2,-3,1.6,0,2],['cave_spider',6.4,0,-13,0,0,0,0,0,30],['blaze',-8.5,.6,-9.5,1.4,.4,.8,0,3],['magma_cube',4.6,0,3.4,0,0,0,0,0,30],['skeleton',-2,0,3.5,0,0,0,0,0,150]])
    D.isik((4,10,8),(40,36,44),1.5,0)
    kur(D,'zindan',c,N=N,gok=((.05,.05,.08),(.04,.04,.06),(0,0,0)),bilgi=b,altb=(27,36),prob=((-14,-1.5,-18),(14,9,9),1.))
# ---------------------------------------------------------------- 10
def krallik():
    D=Dunya(149);r=D.r;D.ot=(128,164,70);nehir=lambda x,z,f:abs(x+9+4*math.sin(z*.16))<2.2 and z<-1
    g=zemin(D,63,lambda x,y,z,h,f:('grass_block','snowy=false'),lambda *a:'dirt',yuk=9,delik=nehir,kaba=3)
    f=gurultu(3)
    for x in range(-22,2):
        for z in range(-46,0):
            if nehir(x,z,f):D.koy(x,-3,z,'sand');D.kutu((x,-1.4,z),(x+1,-.35,z+1),'block/water_still',tint=(70,120,210),yuzler='up')
    # uzak kale
    Y=max(3,g(5,-32))
    for x in range(-7,20):
        for z in range(-42,-25):
            for y in range(Y-6,Y):D.koy(x,y,z,'stone' if y<Y-1 else 'grass_block','' if y<Y-1 else 'snowy=false')
    sur(D,-6,18,Y,-26,5);
    for x,z,R,h in((-6,-27,2,9),(18,-27,2,9),(2,-34,3,14),(11,-34,3,14),(6,-38,4,20)):burc(D,x,Y,z,R,h,'orange_terracotta' if R==4 else 'red_terracotta')
    for x in range(1,13):
        for z in range(-37,-31):
            for y in range(9):
                if x in(1,12) or z in(-37,-32):D.koy(x,Y+y,z,'quartz_bricks')
            D.koy(x,Y+9,z,'stone_bricks')
    for x in(4,5,6,7,8):
        for y in range(4):
            if abs(x-6)<2 and y<3:D.koy(x,Y+y,-26,'dark_oak_planks')
    # koy
    for a in((7,-14,6,5),(-4,-19,6,5),(14,-9,6,5),(-19,-13,6,5)):ev(D,a[0],max(0,g(a[0]+2,a[1]+4)),a[1],a[2],a[3],cati='spruce')
    # tarla
    for x in range(4,11):
        for z in range(-7,-3):
            y=g(x,z)
            if (x,y,z) not in D.b and y>-50:
                if z==-5:continue
                D.koy(x,y-1,z,'farmland','moisture=7');D.koy(x,y,z,'wheat','age=7')
    # kemer kopru
    for x in range(-14,-3):
        yy=int(round(1.6*math.cos((x+8.5)/5.5*1.5)))
        for z in(-7,-6,-5):D.koy(x,max(-1,yy-1),z,tas(r,.2))
        for z in(-8,-4):
            D.koy(x,max(-1,yy-1),z,'stone_bricks')
            if x%2:D.koy(x,max(-1,yy-1)+1,z,'stone_brick_wall','up=true,east=none,west=none,north=none,south=none,waterlogged=false')
    def mese(x,z,h):
        y=g(x,z)
        if y<-50:return
        for i in range(h):D.koy(x,y+i,z,'oak_log','axis=y')
        for a in range(-3,4):
            for b in range(-3,4):
                for c in range(-2,3):
                    if a*a+b*b+c*c*2<=9.5 and (x+a,y+h+c,z+b) not in D.b and r.random()<.93:D.koy(x+a,y+h+c,z+b,'oak_leaves')
    for x,z,h in((-13,-11,6),(13,-4,5),(-17,-5,6),(2,-22,6),(19,-15,7),(-22,-20,7),(15,-20,6),(-14,-20,6)):mese(x,z,h)
    yol(D,g,-1,2,-24,5);yay(D,g,r,[(.26,'short_grass',''),(.04,'poppy',''),(.05,'dandelion',''),(.04,'oxeye_daisy',''),(.03,'cornflower','')],bos=lambda x,z:-2<x<4 and z<5)
    for x,z in((-3,-9),(4,-2)):fener_diregi(D,x,0,z,2)
    bayrak(D,-2.9,3.2,-3.9,1.7,.8,'red');D.kutu((-3.0,0,-4.05),(-2.8,3.4,-3.9),'block/dark_oak_log')
    m=ayna(D)
    kd=[[V,-1,0,-17,1.6,-5.4,1.2,0,2],[V,-12,1.6,-5.6,-4,-5.6,1.1,.3,2],[V,8.4,0,-4.5,0,0,0,0,0,40],['iron_golem',4,0,-11,-3,-11.5,.9,.2,2],['horse',-4.6,0,-3.4,0,0,0,0,0,70],['sheep',5.2,0,-2.4,0,0,0,0,0,-60],['cow',11.6,0,-3.4,0,0,0,0,0,50],['chicken',-3.6,0,-1.4,0,0,0,0,0,20],['parrot',-4,7,-16,7,1.5,.7,0,3],['parrot',4,9,-20,8,2,.6,.5,3]]
    kur(D,'krallik',CAMS,N=N,gok=((.34,.48,.95),(1.0,.66,.50),(.32,.30,.24)),gunes=((.62,.34,-.75),.03,(6.2,3.9,2.3)),bilgi=ortak('Şafakta Krallık',3,[.95,.66,.50,.0065],m,.82,yaprak=0,toz=1,kadro=kd,adim='grass',golge=[-.6,.75]))
# ---------------------------------------------------------------- 11
def endkapi():
    D=Dunya(151);r=D.r;f=gurultu(19)
    def ts():q=r.random();return 'mossy_stone_bricks' if q<.24 else 'cracked_stone_bricks' if q<.42 else 'stone_bricks'
    KX,KZ=0,-10 # kapinin ortasi
    lavk=lambda x,z:(x<=-10 and -14<=z<=-4) or (9<=x<=11 and -15<=z<=-7)
    alt=lambda x,z:abs(x-KX)<=1 and abs(z-KZ)<=1
    for x in range(-13,14):
        for z in range(-17,9):
            if lavk(x,z):D.koy(x,-3,z,'stone_bricks');D.kutu((x,-1.8,z),(x+1,-.45,z+1),'block/lava_still',emis=(5.2,2.1,.48),yuzler='up');(x+z)%4==0 and D.isik((x+.5,.1,z+.5),(17,5.8,1.0),.5)
            else:
                for y in(-3,-2,-1):D.koy(x,y,z,ts())
    for x in range(-14,14):
        for y in range(-3,8):D.koy(x,y,-18,ts())
    for z in range(-18,9):
        for y in range(-3,8):D.koy(-14,y,z,ts())
    for x in range(-14,14):D.koy(x,8,-18,'stone_brick_slab','type=bottom,waterlogged=false')
    for z in range(-18,9):D.koy(-14,8,z,'stone_brick_slab','type=bottom,waterlogged=false')
    for x in(-10,-6,-2,2,6,10): # parmaklikli pencereler
        for y in(3,4,5):
            D.koy(x,y,-18,'iron_bars','east=true,west=true,north=false,south=false,waterlogged=false');D.koy(x,y,-19,'black_concrete')
    for z in(-15,-11,-7,-3,1,5):
        for y in(3,4,5):D.koy(-14,y,z,'iron_bars','east=false,west=false,north=true,south=true,waterlogged=false');D.koy(-15,y,z,'black_concrete')
    # kaide: ustu 2 blok yukarida, ortasi lav
    for x in range(KX-3,KX+4):
        for z in range(KZ-3,KZ+4):
            for y in(0,1):
                if alt(x,z):D.b.pop((x,y,z),None)
                elif y==0 or max(abs(x-KX),abs(z-KZ))<3:D.koy(x,y,z,ts())
            if max(abs(x-KX),abs(z-KZ))==3:
                a=None
                if z==KZ+3 and abs(x-KX)<3:a='north'
                elif x==KX+3 and abs(z-KZ)<3:a='west'
                elif x==KX-3 and abs(z-KZ)<3:a='east'
                if a:D.koy(x,1,z,'stone_brick_stairs',f'facing={a},half=bottom,shape=straight,waterlogged=false')
    for x in range(KX-2,KX+3):D.koy(x,0,KZ+4,'stone_brick_stairs','facing=north,half=bottom,shape=straight,waterlogged=false')
    D.kutu((KX-1,.3,KZ-1),(KX+2,.5,KZ+2),'block/lava_still',emis=(4,1.6,.4),yuzler='up')
    for i in(-1,0,1):
        for x,z,a in((KX+i,KZ-2,'south'),(KX+i,KZ+2,'north'),(KX-2,KZ+i,'east'),(KX+2,KZ+i,'west')):D.koy(x,2,z,'end_portal_frame',f'eye=true,facing={a}');D.kutu((x+.36,2.92,z+.36),(x+.64,3.06,z+.64),'block/emerald_block',emis=(.35,2.3,1.5))
    D.kutu((KX-1,2.6,KZ-1),(KX+2,2.75,KZ+2),'block/black_concrete',emis=(.02,.05,.09),yuzler='up')
    for i in range(150): # kapinin icindeki yildizlar
        s=.02+.05*r.random()**2;x,z=KX-.95+2.9*r.random(),KZ-.95+2.9*r.random();c=[(.4,2.6,2.2),(.6,1.4,3.2),(1.8,.9,3.0),(2.4,2.6,3.0)][int(r.integers(0,4))];D.kutu((x-s,2.75,z-s),(x+s,2.765,z+s),'block/white_concrete',emis=c,yuzler='up')
    D.isik((KX+.5,3.6,KZ+.5),(6,26,24),.8,0);D.isik((KX+.5,3.4,KZ+4.5),(3,11,11),.5,0)
    # yaratik yumurtlama kafesi
    D.koy(KX,1,KZ+4,'spawner');alev(D,KX,1.2,KZ+4,.5,.5)
    # sutunlar
    for x,z in((-7,-14),(7,-14),(-7,-3),(7,-3),(-4,4)):
        k=0 if (x,z)!=(7,-3) else 3
        for y in range(0,6-k):D.koy(x,y,z,'chiseled_stone_bricks' if y in(0,2) else ts())
        for a,c in((1,0),(-1,0),(0,1),(0,-1)):D.koy(x+a,0,z+c,'stone_brick_stairs','facing=%s,half=bottom,shape=straight,waterlogged=false'%{(1,0):'west',(-1,0):'east',(0,1):'north',(0,-1):'south'}[(a,c)])
    for x,z in((-4,-16),(4,-16),(9,-4),(-9,-1),(6,5)):mesale(D,x,0,z,g=1.3)
    # kutuphane kosesi, orumcek aglari, sandiklar
    for x in range(5,9):
        for y in range(0,4):
            if y<3 or x%2:D.koy(x,y,-17,'bookshelf')
    for z in range(0,5):
        for y in range(0,3):D.koy(-13,y,z,'bookshelf')
    for x,y,z in((-13,7,-17),(-13,6,-9),(12,6,-17),(3,6,-17),(-13,3,2)):D.koy(x,y,z,'cobweb')
    for x,z in((8,-15),(-12,-1),(5,-15)):D.kutu((x,0,z),(x+.9,.62,z+.9),'block/oak_planks');D.kutu((x-.03,.62,z-.03),(x+.93,.9,z+.93),'block/dark_oak_planks');D.kutu((x+.38,.48,z+.9),(x+.54,.74,z+.97),'block/iron_block')
    for i in range(26):
        x,z=int(r.integers(-12,13)),int(r.integers(-16,8))
        if not lavk(x,z) and (x,0,z) not in D.b and abs(x)>3:
            if r.random()<.4:D.koy(x,0,z,'moss_carpet')
            elif abs(x)>8 or z<-14:D.kutu((x,0,z),(x+.8,.35+.3*r.random(),z+.7),'block/cracked_stone_bricks',don=float(r.random()*90))
    m=ayna(D,-10,0,3)
    b,c=iso('End Kapısı',12,[.025,.035,.04,.003],m,1.3,(-2.6,1.0,-5.4),uzak=(16,19,19),fov=27,PL=(2.4,0,-1.2),T=(.6,0,-.2),K=(-1.4,0,-1.6),kor=1,endtoz=1,golge=[.1,.2],
        kadro=[['enderman',5.4,0,-6.6,0,0,0,0,0,40],['enderman',-5.4,0,-6,0,0,0,0,0,-40],['enderman',-8,0,-16,3,-16,1.2,.2,2],['silverfish',.5,0,-4.6,5,-4.4,1.7,0,2],['silverfish',3.4,0,1.6,0,0,0,0,0,0],['silverfish',-2.6,0,-4.2,0,0,0,0,0,0],['silverfish',-4,0,.4,0,0,0,0,0,0],['silverfish',4.6,0,-11,4.9,-6,1.6,.4,2],['skeleton',-6,0,-11,0,0,0,0,0,20],['skeleton',7.6,0,-11,7.6,-5,1.1,.1,2],['zombie',5,0,2.6,0,0,0,0,0,0],['zombie',-8,0,-8,-8,-15,1.0,.3,2],['endermite',.4,0,3.2,0,0,0,0,0,0],['bat',0,6,-8,7,5,.7,0,3],['bat',2,5.4,-9,6,4,.9,.5,3]])
    D.isik((4,11,8),(38,38,42),1.5,0)
    kur(D,'endkapi',c,N=N,gok=((.05,.05,.07),(.04,.04,.05),(0,0,0)),bilgi=b,altb=(27,36),prob=((-14,-1.5,-18),(14,9,9),1.))
globals()[SEC]()
