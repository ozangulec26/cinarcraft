"""Kutu model atölyesi: malzeme boyama, doku yerleşimi, oyun çıktısı ve önizleme."""
import numpy as np, json, colorsys, zlib, math, os
from PIL import Image
Y=2 # birim basina doku noktasi
def hx(s): return np.array([int(s[i:i+2],16) for i in (0,2,4)],float)/255
def rampa(renk,n=8,kon=1.0,sic=.05):
    r,g,b=hx(renk); h,s,v=colorsys.rgb_to_hsv(r,g,b); o=[]
    for i in range(n):
        t=i/(n-1)-.5
        hh=h; 
        hedef=.72 if t<0 else .13; d=((hedef-h+.5)%1)-.5; hh=(h+d*abs(t)*sic*2.2)%1 if s>.04 else h
        o.append(colorsys.hsv_to_rgb(hh,min(1,max(0,s*(1-.45*t))),min(1,max(0,v*(1+1.15*t*kon)))))
    return np.array(o)
class Mat:
    def __init__(s,tur,renk,kon=1.0,isik=0,**o): s.tur,s.renk,s.kon,s.isik,s.o=tur,renk,kon,isik,o; s.r=rampa(renk,8,kon)
MAT={}
def mat(ad,tur,renk,**o): MAT[ad]=Mat(tur,renk,**o)
def boya(m,w,h,yuz,rg):
    """w,h doku noktasi; donus (h,w,3) ve deger alani"""
    y,x=np.mgrid[0:h,0:w]; X=(x+.5)/w; V=(y+.5)/h; n=rg.random((h,w)); v=np.full((h,w),.52)
    ust=y==0; alt=y==h-1; sol=x==0; sag=x==w-1; t=m.tur
    if t=='metal':
        v+= .10*(1-V)-.10*V + (n-.5)*.07
        sheen=np.exp(-(((X-.30-.25*V)*3.2)**2)); v+=.17*sheen*(w>3)
        if min(w,h)>2: v[ust]+=.24; v[sol]+=.12; v[alt]-=.24; v[sag]-=.14
        for _ in range(w*h//90): 
            a,b=rg.integers(0,h),rg.integers(0,max(1,w-3)); v[a,b:b+3]+=rg.choice([-.12,.10])
        if w>=12 and h>=10 and m.o.get('percin',1):
            for a,b in ((2,2),(2,w-3),(h-3,2),(h-3,w-3)): v[a,b]+=.3; v[a+1 if a+1<h else a,b]-=.25
    elif t=='kumas':
        f=np.sin(x*2*np.pi/m.o.get('kat',6)+rg.random()*6)+.5*np.sin(x*2*np.pi/3.1+1); v+=.075*f*(.45+.8*V)
        v+=.06-.16*V*(h>8)+(n-.5)*.09; v+=((x+y)%2)*.02
        if min(w,h)>3: v[ust]+=.08; v[alt]-=.16
    elif t=='deri':
        k=rg.random((h//3+2,w//3+2)); v+=(k[y//3,x//3]-.5)*.16+(n-.5)*.10-.08*V
        if min(w,h)>3: v[ust]+=.14; v[alt]-=.2; v[sag]-=.08
        if w>=8 and h>=6: 
            for a in range(2,w-2,3): v[h-3,a]+=.22; v[2,a]+=.12
    elif t=='kurk':
        ph=rg.random(w)*6; v+=.20*np.sin(y*1.15+ph[x])+(n-.5)*.22-.14*V; v[alt]-=.12
    elif t=='tuy':
        v+=.16*np.where((y+np.abs(x-w/2).astype(int))%4==0,-1,.35)+(n-.5)*.08+.12*(1-V); v[:,w//2]+=.16
    elif t=='tas':
        k=rg.random((h//4+2,w//4+2)); v+=(k[(y+((x//5)%2)*2)//4,x//4]-.5)*.26+(n-.5)*.14
        if min(w,h)>3: v[ust]+=.18; v[sol]+=.08; v[alt]-=.22; v[sag]-=.1
    elif t=='tahta':
        g=rg.random((w,)); v+=(g[x]-.5)*.22+.06*np.sin(y*.8+g[x]*9)+(n-.5)*.07; v[alt]-=.12
    elif t=='tahta_y':
        g=rg.random((h,)); v+=(g[y]-.5)*.24+.06*np.sin(x*.8+g[y]*9)+(n-.5)*.07
    elif t=='kemik':
        v+=.10*(1-V)-.10*V+(n-.5)*.10; 
        if min(w,h)>2: v[sag]-=.2; v[alt]-=.2; v[sol]+=.1
        for _ in range(w*h//60):
            a,b=rg.integers(0,h),rg.integers(0,w); v[a:a+3,b]-=.2
    elif t=='mucevher':
        d=(X-.5)+(V-.5); v+=np.where(d<-.35,.42,np.where(d<0,.18,np.where(d<.35,-.05,-.22))); 
        if min(w,h)>3: v[ust]+=.1; v[alt]-=.12
        v[min(1,h-1),min(1,w-1)]=1
    elif t=='isik':
        r=np.maximum(abs(X-.5),abs(V-.5))*2; v+=.40-.42*r+(n-.5)*.10
    elif t=='lav':
        a=np.abs(np.sin(x*.55+np.sin(y*.42)*2.0+rg.random()*6)); v+=np.where(a<.30,.45,-.30)+(n-.5)*.10
    elif t=='pul':
        r=y//3; k=(x+(r%2)*2)%4; v+=np.where(y%3==2,-.20,np.where(k==0,-.12,.10))+(n-.5)*.08+.08*(1-V)
    elif t=='zincir':
        v+=np.where((x+y)%2==0,.14,-.20)+(n-.5)*.08-.06*V
    elif t=='ten':
        v+=.10*(1-V)-.06*V+(n-.5)*.05; v[alt]-=.05
    elif t=='buz':
        d=np.sin((x+y*.6)*.9)+np.sin((x*.7-y)*.6); v+=.11*d+(n-.5)*.06+.14*(1-V)
        if min(w,h)>2: v[ust]+=.25; v[sol]+=.15
    elif t=='yaprak':
        k=rg.random((h//2+1,w//2+1)); v+=(k[y//2,x//2]-.5)*.42+(n-.5)*.14-.1*V
    if yuz=='alt': v-=.10
    if yuz=='ust': v+=.05
    v=np.clip(v,0,.999); return v
def renkle(m,v,rg): 
    if m.tur=='lav':
        s=rampa(m.o['ic'],8,1.0); ix=(v*8).astype(int); a=m.r[ix]; return np.where((v>.62)[...,None],s[np.clip(ix,4,7)],a),(v>.62)
    return m.r[(v*8).astype(int)],np.full(v.shape,bool(m.isik))
YUZ=('ust','alt','sagy','on','soly','arka')
class Model:
    def __init__(s,ad): s.ad=ad; s.p=[]; s.pi={}; s.b=[]; s._ay=None
    def parca(s,ad,ust=None,p=(0,0,0),r=(0,0,0)):
        s.pi[ad]=len(s.p); s.p.append(dict(ad=ad,ust=ust,p=list(map(float,p)),r=[math.radians(a) for a in r])); 
        if s._ay is not None: s._ay.append(('p',ad,ust,p,r))
        return ad
    def k(s,par,x,y,z,w,h,d,mt,sis=0,trim=None,tk=1,on=None,arka=None,yan=None,ust=None,sozluk=None,acik=None,slot=None,ayna=False,kopya=None,ara=None):
        assert par in s.pi,par
        b=dict(par=par,x=x,y=y,z=z,w=w,h=h,d=d,mat=mt,sis=sis,trim=trim,tk=tk,on=on,arka=arka,yan=yan,ust=ust,soz=sozluk or {},acik=acik,slot=slot,ayna=ayna,kopya=kopya,ara=ara,no=len(s.b)); s.b.append(b)
        if s._ay is not None: s._ay.append(('k',b))
        return b
    def ayna(s): return _Ayna(s)
    # ---- doku
    def doku(s):
        lay=[]
        for b in s.b:
            if b['kopya'] is not None: continue
            w,h,d=(max(1,int(round(b[k]*Y))) for k in 'whd'); b['px']=(w,h,d); lay.append((h+d,2*(w+d),b))
        lay.sort(key=lambda a:(-a[0],-a[1]))
        for W,H in ((64,64),(128,64),(128,128),(256,128),(256,256),(512,256),(512,512),(1024,512)):
            x=y=sat=0; ok=True
            for hh,ww,b in lay:
                ww2=ww+(ww%2); hh2=hh+(hh%2)
                if x+ww2>W: x=0; y+=sat; sat=0
                if y+hh2>H or ww2>W: ok=False; break
                b['uv']=(x,y); x+=ww2; sat=max(sat,hh2)
            if ok: break
        else: raise Exception('sigmadi')
        s.W,s.H=W,H; T=np.zeros((H,W,4)); I=np.zeros((H,W,4))
        for _,_,b in lay:
            w,h,d=b['px']; u,v=b['uv']; m=MAT[b['mat']]; rg=np.random.default_rng(zlib.crc32(f"{s.ad}{b['no']}{b['par']}".encode()))
            for yz,(X,YY,ww,hh) in dict(ust=(u+d,v,w,d),alt=(u+d+w,v,w,d),sagy=(u,v+d,d,h),on=(u+d,v+d,w,h),soly=(u+d+w,v+d,d,h),arka=(u+2*d+w,v+d,w,h)).items():
                a=np.ones((hh,ww)); c,i=renkle(m,boya(m,ww,hh,yz,rg),rg); i=i.astype(float)
                if b['trim'] and min(ww,hh)>=2:
                    tm=MAT[b['trim']]; tc,ti=renkle(tm,boya(tm,ww,hh,yz,rg),rg); k=b['tk']; ms=np.zeros((hh,ww),bool)
                    ta=b['ara'] or 'hepsi'
                    if ta in('hepsi','yatay'): ms[:k]=1; ms[-k:]=1
                    if ta=='alt' and yz not in('ust','alt'): ms[-k:]=1
                    if ta in('hepsi','dikey'): ms[:,:k]=1; ms[:,-k:]=1
                    c=np.where(ms[...,None],tc,c); i=np.where(ms,ti,i)
                    # iz golgesi
                    if ta=='hepsi' and min(ww,hh)>=2*k+4: c[k,k:-k]*=.8
                des={'on':b['on'],'arka':b['arka'],'sagy':b['yan'],'soly':b['yan'],'ust':b['ust']}.get(yz)
                if des:
                    des=[r for r in des]; dh,dw=len(des),max(map(len,des)); oy=(hh-dh)//2; ox=(ww-dw)//2
                    if yz=='soly' : des=[r.ljust(dw)[::-1] for r in des]
                    cache={}
                    for r,row in enumerate(des):
                        for q,ch in enumerate(row):
                            if ch in ' ':continue
                            yy,xx=oy+r,ox+q
                            if not(0<=yy<hh and 0<=xx<ww): continue
                            if ch=='.': a[yy,xx]=0; continue
                            if ch=='-': c[yy,xx]*=.62; continue
                            if ch=='+': c[yy,xx]=np.clip(c[yy,xx]*1.35+.04,0,1); continue
                            mn=b['soz'].get(ch,SOZ.get(ch)); mm=MAT[mn]
                            if mn not in cache: cache[mn]=renkle(mm,boya(mm,max(ww,3),max(hh,3),yz,rg),rg)
                            c[yy,xx]=cache[mn][0][yy,xx]; i[yy,xx]=cache[mn][1][yy,xx]
                if b['acik'] and yz in b['acik']:
                    x0,y0,x1,y1=b['acik'][yz] if b['acik'][yz] else (0,0,ww,hh); a[y0:y1,x0:x1]=0
                T[YY:YY+hh,X:X+ww,:3]=c; T[YY:YY+hh,X:X+ww,3]=a
                I[YY:YY+hh,X:X+ww,:3]=c; I[YY:YY+hh,X:X+ww,3]=a*(i>0)
        s.T,s.I=T,I; return T
    def _kaynak(s,b): return b if b['kopya'] is None else s._kaynak(s.b[b['kopya']])
    def yaz(s,dizin,dokudizin,ek=None):
        s.doku(); os.makedirs(dizin,exist_ok=True); os.makedirs(dokudizin,exist_ok=True)
        kay(s.T,f'{dokudizin}/{s.ad}.png'); isik=s.I[...,3].any()
        if isik: kay(s.I,f'{dokudizin}/{s.ad}_isik.png')
        o=dict(w=s.W//Y,h=s.H//Y,isik=bool(isik),parca=[])
        for p in s.p:
            kb=[]
            for b in s.b:
                if b['par']!=p['ad']: continue
                q=s._kaynak(b); kb.append([b['x'],b['y'],b['z'],b['w'],b['h'],b['d'],q['uv'][0]//Y,q['uv'][1]//Y,round(b['sis'],3),1 if b['ayna'] else 0,b['slot'] or ''])
            o['parca'].append([p['ad'],p['ust'] or '',*[round(a,4) for a in p['p']+p['r']],kb])
        if ek: o.update(ek)
        json.dump(o,open(f'{dizin}/{s.ad}.json','w'),separators=(',',':'),ensure_ascii=False)
    # ---- onizleme
    def yuzler(s,poz=None,slotlar=None):
        poz=poz or {}; G={}
        for p in s.p:
            r=list(p['r']); q=list(p['p'])
            if p['ad'] in poz: r=[r[i]+math.radians(poz[p['ad']][i]) for i in range(3)]
            M=np.eye(4); M[:3,3]=q; M[:3,:3]=Rz(r[2])@Ry(r[1])@Rx(r[0]); G[p['ad']]=(G[p['ust']] if p['ust'] else np.eye(4))@M
        o=[]
        for b in s.b:
            if slotlar and b['slot'] not in slotlar: continue
            q=s._kaynak(b); w,h,d=q['px']; u,v=q['uv']; e=b['sis']; x0,y0,z0=b['x']-e,b['y']-e,b['z']-e; x1,y1,z1=b['x']+b['w']+e,b['y']+b['h']+e,b['z']+b['d']+e
            ay=b['ayna']; M=G[b['par']]
            F=dict(ust=((x0,y0,z1),(x1,y0,z1),(x0,y0,z0),(u+d,v,w,d)),alt=((x0,y1,z1),(x1,y1,z1),(x0,y1,z0),(u+d+w,v,w,d)),on=((x0,y0,z0),(x1,y0,z0),(x0,y1,z0),(u+d,v+d,w,h)),arka=((x1,y0,z1),(x0,y0,z1),(x1,y1,z1),(u+2*d+w,v+d,w,h)),
              sagy=((x0,y0,z1),(x0,y0,z0),(x0,y1,z1),(u,v+d,d,h)),soly=((x1,y0,z0),(x1,y0,z1),(x1,y1,z0),(u+d+w,v+d,d,h)))
            if ay:
                a,c=F['sagy'],F['soly']; F['sagy']=(a[0],a[1],a[2],c[3]); F['soly']=(c[0],c[1],c[2],a[3])
            for n,(A,B,C,uv) in F.items():
                P=np.array([[*A,1],[*B,1],[*C,1]])@M.T; T=s.T[uv[1]:uv[1]+uv[3],uv[0]:uv[0]+uv[2]]; I=s.I[uv[1]:uv[1]+uv[3],uv[0]:uv[0]+uv[2]]
                if ay: T=T[:,::-1]; I=I[:,::-1]
                o.append((P[:,:3],T,I))
        return o
class _Ayna:
    def __init__(s,m): s.m=m
    def __enter__(s): s.m._ay=[]
    def __exit__(s,*a):
        l=s.m._ay; s.m._ay=None; f=lambda n: n.replace('sag','sol') if n else n
        for o in l:
            if o[0]=='p': _,ad,u,p,r=o; s.m.parca(f(ad),f(u),(-p[0],p[1],p[2]),(r[0],-r[1],-r[2]))
            else:
                b=o[1]; s.m.k(f(b['par']),-b['x']-b['w'],b['y'],b['z'],b['w'],b['h'],b['d'],b['mat'],sis=b['sis'],slot=b['slot'],ayna=True,kopya=b['no'])
SOZ={}
def Rx(a): c,s=math.cos(a),math.sin(a); return np.array([[1,0,0],[0,c,-s],[0,s,c]])
def Ry(a): c,s=math.cos(a),math.sin(a); return np.array([[c,0,s],[0,1,0],[-s,0,c]])
def Rz(a): c,s=math.cos(a),math.sin(a); return np.array([[c,-s,0],[s,c,0],[0,0,1]])
def kay(T,f):
    os.makedirs(os.path.dirname(f),exist_ok=True); im=Image.fromarray((np.clip(T,0,1)*255+.5).astype(np.uint8),'RGBA'); im.save(f)
def ciz(yuzler,w,h,yaw=30,pit=12,olcek=None,mer=None,kontur=False):
    """dik izdusum, noktasal ornekleme"""
    R=Rx(math.radians(pit))@Ry(math.radians(yaw)); L=np.array([-.45,-.8,-.55]); L/=np.linalg.norm(L)
    Q=[(P@R.T,T,I) for P,T,I in yuzler]
    P4=np.concatenate([np.vstack([P,P[1]+P[2]-P[0]]) for P,_,_ in Q]); mn,mx=P4.min(0),P4.max(0)
    if olcek is None: olcek=min((w-4)/(mx[0]-mn[0]),(h-4)/(mx[1]-mn[1]))
    if mer is None: mer=(mn+mx)/2
    C=np.zeros((h,w,4)); Z=np.full((h,w),1e9)
    for (P,T,I),(P0,_,_) in zip(Q,yuzler):
        A=P[0]; U=P[1]-A; V=P[2]-A; N=np.cross(U,V); ln=np.linalg.norm(N)
        if ln<1e-9: continue
        D=U[0]*V[1]-U[1]*V[0]
        if abs(D)<1e-6: continue
        s0=np.array([(A[0]-mer[0])*olcek+w/2,(A[1]-mer[1])*olcek+h/2]); u=U[:2]*olcek; v=V[:2]*olcek; k=np.array([s0,s0+u,s0+v,s0+u+v])
        x0,y0=np.floor(k.min(0)).astype(int); x1,y1=np.ceil(k.max(0)).astype(int); x0=max(x0,0);y0=max(y0,0);x1=min(x1,w);y1=min(y1,h)
        if x1<=x0 or y1<=y0: continue
        yy,xx=np.mgrid[y0:y1,x0:x1]; dx=xx+.5-s0[0]; dy=yy+.5-s0[1]; D2=u[0]*v[1]-u[1]*v[0]
        a=(dx*v[1]-dy*v[0])/D2; b=(dy*u[0]-dx*u[1])/D2; ok=(a>=0)&(a<1)&(b>=0)&(b<1)
        z=A[2]+a*U[2]+b*V[2]; ti=np.clip((b*T.shape[0]).astype(int),0,T.shape[0]-1); tj=np.clip((a*T.shape[1]).astype(int),0,T.shape[1]-1); c=T[ti,tj]; e=I[ti,tj,3]
        ok&=(c[...,3]>.5)&(z<Z[y0:y1,x0:x1])
        N0=np.cross(P0[1]-P0[0],P0[2]-P0[0]); N0/=np.linalg.norm(N0); f=.62+.42*max(0,abs(N0@L)) if True else 1
        sh=np.where(e>.5,1.12,f)[...,None]; Z[y0:y1,x0:x1][ok]=z[ok]; C[y0:y1,x0:x1][ok]=np.concatenate([np.clip(c[...,:3]*sh,0,1),np.ones(c.shape[:2]+(1,))],2)[ok]
    if kontur:
        a=C[...,3]>0; g=np.zeros_like(a); g[1:]|=a[:-1]; g[:-1]|=a[1:]; g[:,1:]|=a[:,:-1]; g[:,:-1]|=a[:,1:]; g&=~a
        C[g]=[.09,.07,.12,1]
    return C
