# Blok modeli okuyucu: blockstate + model -> dortgenler
import json,math,os,functools,numpy as np,cv2
A='/home/claude/mod/mc/assets/minecraft/'
@functools.lru_cache(None)
def model(n):
    n=n.replace('minecraft:','');d=json.load(open(A+'models/'+n+'.json'));t={};e=d.get('elements')
    if 'parent' in d and not d['parent'].startswith('builtin'):
        pt,pe=model(d['parent']);t.update(pt);e=e or pe
    for k,v in d.get('textures',{}).items():t[k]=v if isinstance(v,str) else v.get('sprite',v)
    return t,e
def tex(t,k):
    k=k.lstrip('#')
    for _ in range(9):
        v=t.get(k)
        if v is None:return 'block/stone'
        if not v.startswith('#'):return v.replace('minecraft:','')
        k=v[1:]
FC={'down':((0,0,1),(1,0,1),(1,0,0),(0,0,0)),'up':((0,1,0),(1,1,0),(1,1,1),(0,1,1)),'north':((1,1,0),(0,1,0),(0,0,0),(1,0,0)),'south':((0,1,1),(1,1,1),(1,0,1),(0,0,1)),'west':((0,1,0),(0,1,1),(0,0,1),(0,0,0)),'east':((1,1,1),(1,1,0),(1,0,0),(1,0,1))}
NR={'down':(0,-1,0),'up':(0,1,0),'north':(0,0,-1),'south':(0,0,1),'west':(-1,0,0),'east':(1,0,0)}
# kose sirasi: sol-ust, sag-ust, sag-alt, sol-alt (uv: u0v0 u1v0 u1v1 u0v1); 'down' icin dondurulmus
def oto(f,a,b):
    x0,y0,z0=a;x1,y1,z1=b
    return {'down':(x0,16-z1,x1,16-z0),'up':(x0,z0,x1,z1),'north':(16-x1,16-y1,16-x0,16-y0),'south':(x0,16-y1,x1,16-y0),'west':(z0,16-y1,z1,16-y0),'east':(16-z1,16-y1,16-z0,16-y0)}[f]
def rot(ax,deg):
    a=math.radians(deg);c,s=math.cos(a),math.sin(a)
    return np.array({'x':((1,0,0),(0,c,-s),(0,s,c)),'y':((c,0,s),(0,1,0),(-s,0,c)),'z':((c,-s,0),(s,c,0),(0,0,1))}[ax],float)
@functools.lru_cache(None)
def dortgen(m,rx=0,ry=0):
    """[(koseler 4x3, uv 4x2, doku, cull, tint, normal)] 0..1 biriminde"""
    t,els=model(m);o=[];R=rot('y',-ry)@rot('x',-rx)
    for e in els or []:
        a,b=e['from'],e['to']
        for f,d in e['faces'].items():
            u=d.get('uv') or oto(f,a,b);P=np.array([[ (b if c[i] else a)[i] for i in range(3)] for c in FC[f]],float)
            U=[(u[0],u[1]),(u[2],u[1]),(u[2],u[3]),(u[0],u[3])];r=d.get('rotation',0)//90;U=U[r:]+U[:r] if r else U
            n=np.array(NR[f],float);q=e.get('rotation')
            if q and 'axis' in q:
                M=rot(q['axis'],q['angle']);og=np.array(q['origin'],float);P=P-og
                if q.get('rescale'):
                    s=1/math.cos(math.radians(abs(q['angle'])));sc=np.full(3,s);sc['xyz'.index(q['axis'])]=1;P=P*sc
                P=P@M.T+og;n=M@n
            P=(P/16-.5)@R.T+.5;n=R@n;cu=d.get('cullface')
            if cu:cu=tuple(int(round(v)) for v in R@np.array(NR[{'bottom':'down','top':'up'}.get(cu,cu)],float))
            o.append((P,np.array(U,float),tex(t,d['texture']),cu,d.get('tintindex',-1),n,e.get('light_emission',0)))
    return o
@functools.lru_cache(None)
def durum(ad,oz):
    d=json.load(open(A+f'blockstates/{ad}.json'));p=dict(x.split('=') for x in oz.split(',') if x)
    uy=lambda k:all(p.get(x.split('=')[0])==x.split('=')[1] for x in k.split(',') if x and x.split('=')[0] in p)
    r=[]
    if 'variants' in d:
        for k,v in d['variants'].items():
            if uy(k):r=[v[0] if isinstance(v,list) else v];break
    else:
        for q in d['multipart']:
            w=q.get('when')
            def ok(w):
                if 'OR' in w:return any(ok(x) for x in w['OR'])
                if 'AND' in w:return all(ok(x) for x in w['AND'])
                return all(p.get(k,'false') in str(v).lower().split('|') for k,v in w.items())
            if w is None or ok(w):r.append(q['apply'][0] if isinstance(q['apply'],list) else q['apply'])
    return [(v['model'],v.get('x',0),v.get('y',0)) for v in r]
@functools.lru_cache(None)
def resim(s):
    a=cv2.imread(A+'textures/'+s+'.png',-1)
    if a is None:return np.full((16,16,4),200,np.uint8)
    if a.dtype!=np.uint8:a=(a//257).astype(np.uint8)
    if a.ndim==2:a=cv2.cvtColor(a,cv2.COLOR_GRAY2BGRA)
    if a.shape[2]==3:a=np.dstack([a,np.full(a.shape[:2],255,np.uint8)])
    return a[:a.shape[1]]
@functools.lru_cache(None)
def ort(s):
    a=resim(s).reshape(-1,4).astype(float)/255;w=a[:,3:];c=(a[:,2::-1]**2.2*w).sum(0)/max(w.sum(),1e-6);return tuple(c),float((w>.1).mean())
