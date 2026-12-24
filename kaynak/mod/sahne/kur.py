# Sahne kurucu cekirdek: blok dunyasi -> yuzler -> isik pisirme -> .csh dosyasi
import numpy as np,struct,json,gzip,subprocess,sys,os,math
from blok import *
S=os.path.dirname(os.path.abspath(__file__))
OPAK={k:False for k in('fire','soul_fire','cobweb','iron_bars','ladder','wheat','iron_chain','bone_f')}
SEFFAF=('leaves','glass','ice','slab','stairs','snow','carpet','fence','lantern','fern','pot','candle','campfire','chain','grass','mushroom','sapling','door','torch','roots','trapdoor','cactus_f','flower','litter','bush','berries','rail','cake','sign','frogspawn','pane','wall','kelp','vine','head','pressure','button','path','farmland','tulip','bluet','daisy','amethyst_c','lichen')
def opak(ad):
    if ad not in OPAK:
        OPAK[ad]=ad in('snow_block','grass_block') or not any(s in ad for s in SEFFAF)
    return OPAK[ad]
TINT={'cherry_leaves':(255,255,255),'pink_petals':(150,190,90),'spruce_leaves':(97,153,97),'birch_leaves':(128,167,85),'oak_leaves':(89,140,48),'dark_oak_leaves':(66,104,42),'jungle_leaves':(66,150,40)}
OT=(112,156,72)
class Dunya:
    def __init__(s,tohum=1):
        s.b={};s.q=[];s.l=[];s.vekil=[];s.r=np.random.default_rng(tohum);s.k={};s.ot=OT;s.ek=[];s.kk=[]
    def koy(s,x,y,z,ad,oz='',**k):s.b[(x,y,z)]=(ad,oz,k)
    def dol(s,x0,y0,z0,x1,y1,z1,ad,oz=''):
        for x in range(x0,x1+1):
            for y in range(y0,y1+1):
                for z in range(z0,z1+1):s.koy(x,y,z,ad,oz)
    def isik(s,p,c,r=.1,g=1):
        m=sum(c)/3;c=tuple(v*.72+m*.28 for v in c)
        s.l.append((*p,*c,r,g))
    def model(s,p,ad,oz='',olcek=1,don=0,emis=None):
        """serbest konumda (kose p), olcekli/dondurulmus blok modeli"""
        for m in durum(ad,oz):s.ek.append((np.array(p,float),m,olcek,don,ad,emis))
    def kutu(s,a,b,tex,emis=(0,0,0),tint=(255,255,255),uv=None,don=0,mer=None,yuzler='down up north south west east'):
        """a,b blok biriminde kutu; tex tek ad ya da yuz sozlugu"""
        a=np.array(a,float);b=np.array(b,float);c=(a+b)/2 if mer is None else np.array(mer,float);R=rot('y',don)
        if (b-a).max()>.13 and (b-a).prod()>.002:s.kk.append((tuple(a),tuple(b)))
        for f in yuzler.split():
            P=np.array([[(b if q[i] else a)[i] for i in range(3)] for q in FC[f]]);t=tex if isinstance(tex,str) else tex.get(f,tex['*'])
            w=np.linalg.norm(P[1]-P[0]);h=np.linalg.norm(P[3]-P[0]);u=uv or (0,0,min(16,w*16),min(16,h*16))
            s.q.append(dict(P=(P-c)@R.T+c,U=np.array([(u[0],u[1]),(u[2],u[1]),(u[2],u[3]),(u[0],u[3])],float),t=t,n=R@np.array(NR[f],float),tint=tint,e=emis,c=(a+b)/2 if mer is None else c,gz=0))
    def vkutu(s,a,b,tint=(150,130,110),tex='block/white_wool'):
        n=len(s.q);nk=len(s.kk);s.kutu(a,b,tex,tint=tint);del s.kk[nk:];s.vekil+=s.q[n:];del s.q[n:]
    def topla(s,cams):
        o=list(s.q);cams=[np.array(c,float) for c in cams];yakin=np.array(cams[0])
        # modeller
        def ekle(p,m,ol,don,ad,emis,cull,k):
            R=rot('y',don)
            for (P,U,t,cu,ti,n,le) in dortgen(*m):
                gz=0
                if cull and cu:
                    q=(p[0]+cu[0],p[1]+cu[1],p[2]+cu[2]);nb=s.b.get(q)
                    if nb and (opak(nb[0]) or (nb[0]==ad and ad!='x')):gz=1
                T=(255,255,255)
                if ti>=0:T=next((v for kk,v in TINT.items() if kk==ad),s.ot)
                if k.get('tint'):T=k['tint']
                e=emis if emis else (0,0,0)
                if k.get('emis') is None and (t.endswith(('_lit','campfire_fire','campfire_log_lit')) or le):e=emis or (1.5,.8,.3)
                PP=((P-.5)*ol)@R.T+(.5*ol if ol!=1 else .5);PP=PP+np.array(p,float)
                o.append(dict(P=PP,U=U,t=t,n=R@n,tint=T,e=e,c=np.array(p,float)+.5*ol,gz=gz,ad=ad))
        for p,(ad,oz,k) in s.b.items():
            for m in durum(ad,oz):ekle(p,m,1,0,ad,k.get('emis'),True,k)
        for p,m,ol,don,ad,emis in s.ek:ekle(p,m,ol,don,ad,emis,False,{})
        r=[]
        for f in o:
            if f['P'].std(0).max()<1e-5:continue
            c=f['P'].mean(0);ince=not np.isclose(abs(f['n']).max(),1) or f.get('ad','') in('campfire','lantern','fire','soul_fire','cobweb')
            f['iki']=ince
            if not ince and not any(np.dot(f['n'],cc-c)>-.35 for cc in cams):f['gz']=1
            d=np.linalg.norm(c-yakin)
            if f['gz'] and d>s.k.get('kopar',13):continue
            f['d']=d;r.append(f)
        return r
def yari(a):
    b=np.asarray(np.clip(a,0,60000),np.float16).view(np.uint16).astype(np.int32);b=np.where(b>31,((b+16)>>5)<<5,0);return np.minimum(b,0x7bff).astype(np.uint16) # 5 bit mantis: daha iyi sikisma
GECIRGEN=('grass','fern','poppy','tulip','dandelion','mushroom','roots','sapling','torch','vine','chain','fire','petals','kelp','seagrass','coral_fan','lichen','berries','fungus','sprouts','bush','portal','water','lava','rose','orchid','bluet','daisy','allium','lily','cornflower','web','propagule','hanging','tube_coral','fire_coral','horn_coral','brain_coral','bubble_coral','eyeblossom','leaf_litter')
def carpisma(D,lo=(-14,-2,-18),hi=(14,12,8)):
    """0.25 blokluk sutunlarda dolu araliklar (1/16 blok)"""
    nx,nz=int((hi[0]-lo[0])*4),int((hi[2]-lo[2])*4);S=[[] for _ in range(nx*nz)]
    def ek(x0,y0,z0,x1,y1,z1):
        a,b=int(math.floor((x0-lo[0])*4+.35)),int(math.ceil((x1-lo[0])*4-.35));c,d=int(math.floor((z0-lo[2])*4+.35)),int(math.ceil((z1-lo[2])*4-.35));y0=max(y0,lo[1]);y1=min(y1,hi[1])
        if y1<=y0:return
        for z in range(max(0,c),min(nz,d)):
            for x in range(max(0,a),min(nx,b)):S[z*nx+x].append((int(round(y0*16)),int(round(y1*16))))
    for (x,y,z),(ad,oz,k) in D.b.items():
        if x<lo[0]-1 or x>hi[0] or z<lo[2]-1 or z>hi[2] or k.get('gecir'):continue
        blok=ad in('grass_block','coal_block') or ad.endswith(('mushroom_block','coral_block'))
        if not blok and any(g in ad for g in GECIRGEN):continue
        p=dict(q.split('=') for q in oz.split(',') if q)
        if ad.endswith('_slab') and p.get('type')!='double':h=(0,.5) if p.get('type')=='bottom' else (.5,1);ek(x,y+h[0],z,x+1,y+h[1],z+1)
        elif ad=='snow':ek(x,y,z,x+1,y+int(p.get('layers',1))/8,z+1)
        elif ad.endswith('carpet'):ek(x,y,z,x+1,y+1/16,z+1)
        elif ad.endswith('_stairs'):
            t=p.get('half')=='top';ek(x,y+(.5 if t else 0),z,x+1,y+(1 if t else .5),z+1);f=p.get('facing','north');e={'north':(0,0,1,.5),'south':(0,.5,1,1),'west':(0,0,.5,1),'east':(.5,0,1,1)}[f];ek(x+e[0],y,z+e[1],x+e[2],y+1,z+e[3])
        elif ad.endswith('fence') or ad.endswith('wall'):ek(x+.25,y,z+.25,x+.75,y+1,z+.75)
        elif 'lantern' in ad and ad!='sea_lantern' or ad.startswith('potted') or 'candle' in ad:ek(x+.25,y,z+.25,x+.75,y+.55,z+.75)
        elif 'campfire' in ad:ek(x,y,z,x+1,y+.44,z+1)
        elif ad.endswith('_pane'):ek(x,y,z+.25,x+1,y+1,z+.75)
        else:ek(x,y,z,x+1,y+1,z+1)
    for a,b in D.kk:ek(*a,*b)
    for p,m,ol,don,ad,e in D.ek:ek(p[0]+ol*.25,p[1],p[2]+ol*.25,p[0]+ol*.75,p[1]+ol*.55,p[2]+ol*.75)
    o=bytearray(struct.pack('<3f2i',*lo,nx,nz))
    for c in S:
        c.sort();m=[]
        for a,b in c:
            if m and a<=m[-1][1]:m[-1][1]=max(m[-1][1],b)
            else:m.append([a,b])
        o.append(len(m))
        for a,b in m:o+=struct.pack('<2h',a,b)
    return bytes(o)
PROB=((-12,-1.5,-15),(12,6,7.5),.75)
def kur(D,ad,cams,N=192,sicrama=3,gunes=((0,1,0),.02,(0,0,0)),gok=((0,0,0),(0,0,0),(0,0,0)),prob=PROB,bilgi=None,altb=(9,18)):
    F=D.topla(cams);tx=sorted({f['t'] for f in F}|{f['t'] for f in D.vekil});ti={t:i for i,t in enumerate(tx)}
    lin=lambda c:tuple((v/255)**2.2 for v in c)
    # isin izleyici girdisi (gizli yuzler haric)
    G=[f for f in F if not f['gz']];qs=[]
    for f,fl in [(f,2 if f['iki'] else 0) for f in G if sum(f['e'])==0 and not any(k in f.get('ad','') for k in('lantern','candle','campfire','chain'))]+[(f,1) for f in D.vekil]:
        qs.append([*f['P'].ravel(),*f['U'].ravel(),ti[f['t']],*lin(f['tint']),fl])
    # ornek noktalari
    pts=[];say=[]
    for f in G:
        a,b=np.linalg.norm(f['P'][1]-f['P'][0]),np.linalg.norm(f['P'][3]-f['P'][0]);bu=max(a,b);n=1
        n=4 if f['d']<altb[0] else 2 if f['d']<altb[1] else 1
        nu=max(1,round(n*min(a,1)));nv=max(1,round(n*min(b,1)))
        if f['iki']:nu=nv=1
        f['nu'],f['nv']=nu,nv;P=f['P'];nn=f['n']
        cu=np.dot(np.cross(P[3]-P[0],P[1]-P[0]),nn);N_=nn
        for j in range(nv+1):
            for i in range(nu+1):
                s=min(max(i/nu,.07),.93);t=min(max(j/nv,.07),.93)
                p=(P[0]*(1-s)+P[1]*s)*(1-t)+(P[3]*(1-s)+P[2]*s)*t
                nm=np.array((0,1,0.)) if f['iki'] and f.get('ad','') not in('campfire','lantern') else N_
                pts.append([*(p+nm*.012),*nm,1])
        say.append((nu+1)*(nv+1))
    ns=len(pts);lo,hi,ad_=[np.array(v,float) for v in prob[:2]]+[prob[2]];gn=np.round((hi-lo)/ad_).astype(int)+1
    ek=np.array([(1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)],float)
    for y in range(gn[1]):
        for z in range(gn[2]):
            for x in range(gn[0]):
                p=lo+np.array((x,y+.16,z))*ad_
                for e in ek:pts.append([*p,*e,0])
    pts=np.array(pts,np.float32)
    with open(f'/tmp/{ad}.in','wb') as fo:
        fo.write(struct.pack('8i',len(qs),len(D.l),len(tx),len(pts),N,sicrama,0,0));sd,sr,sc=gunes
        fo.write(struct.pack('16f',*sd,sr,*sc,*gok[0],*gok[1],*gok[2]))
        for t in tx:
            a=resim(t).astype(np.float32)/255;fo.write(struct.pack('2i',a.shape[1],a.shape[0]));b=np.dstack([a[...,2]**2.2,a[...,1]**2.2,a[...,0]**2.2,a[...,3]]);fo.write(b.astype(np.float32).tobytes())
        fo.write(np.array(D.l,np.float32).reshape(-1,8).tobytes());fo.write(np.array(qs,np.float32).tobytes());fo.write(pts.tobytes())
    print(ad,'yuz',len(F),'gorunur',len(G),'nokta',len(pts),'isik',len(D.l),flush=True)
    subprocess.run([S+'/pisir',f'/tmp/{ad}.in',f'/tmp/{ad}.out'],check=True)
    O=np.fromfile(f'/tmp/{ad}.out',np.float32).reshape(-1,7);L=O[:ns].copy()
    # ayni duzlemdeki ortak koseleri yumusat, gomulu olanlari at
    K={};i=0;pos=[]
    for f,n in zip(G,say):
        nu,nv=f['nu'],f['nv'];P=f['P'];kn=tuple(np.round(f['n'],2)+0.)
        for j in range(nv+1):
            for k in range(nu+1):
                s,t=k/nu,j/nv;p=(P[0]*(1-s)+P[1]*s)*(1-t)+(P[3]*(1-s)+P[2]*s)*t
                K.setdefault((*np.round(p,2),*kn),[]).append(i);i+=1
    for v in K.values():
        w=np.maximum(1-L[v,6]*1.6,.0)**2+1e-3;L[v,:6]=(L[v,:6]*w[:,None]).sum(0)/w.sum()
    H=O[ns:].reshape(gn[1],gn[2],gn[0],6,7);w=np.maximum(1-H[...,6:7].mean(3,keepdims=True)*2.2,0)+1e-4;pb=H[...,:6]*w
    ww=np.broadcast_to(w,pb.shape).copy()
    for _ in range(3): # duvar icindeki sondalari komsudan doldur
        a=pb.copy();b=ww.copy()
        for ax in range(3):
            for d in(1,-1):a+=.05*np.roll(pb,d,ax);b+=.05*np.roll(ww,d,ax)
        pb,ww=a,b
    pb=pb/ww
    with open(f'cikti/{ad}.csh','wb') as g:
        fo=gzip.GzipFile(fileobj=g,mode='wb',mtime=0);W=fo.write;W(b'CSH1');js=json.dumps({k:v for k,v in (bilgi or {}).items() if v is not None}).encode();W(struct.pack('<i',len(js)));W(js)
        W(struct.pack('<i',len(tx)))
        for t in tx:W(struct.pack('<h',len(t)));W(t.encode())
        W(struct.pack('<i',len(F)));i=0
        for f in F:
            nu,nv=(f['nu'],f['nv']) if not f['gz'] else (1,1)
            W(struct.pack('<12f8f',*f['P'].ravel(),*f['U'].ravel()));W(struct.pack('<h3B',ti[f['t']],*[int(v) for v in f['tint']]));W(struct.pack('<3f3f3f',*f['e'],*f['c'],*f['n']));W(struct.pack('<BBBB',f['gz'],nu,nv,1 if f['iki'] else 0))
            if not f['gz']:n=(nu+1)*(nv+1);W(yari(L[i:i+n,:6]).tobytes());i+=n
        W(struct.pack('<3f3if',*lo,*[int(v) for v in gn],ad_));W(yari(pb).tobytes());W(carpisma(D));fo.close()
    print(ad,'bitti',os.path.getsize(f'cikti/{ad}.csh')//1024,'KB',flush=True)
