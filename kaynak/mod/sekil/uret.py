"""Bütün rol varlıklarını oyun klasörüne yazar."""
import sys; from yaratik import *; import re
K='/home/claude/mod/yeni/kaynak/assets/modsoforosbular'; ns='modsoforosbular:'
def yz(p,j): os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(j,open(p,'w'),separators=(',',':'),ensure_ascii=False)
def euler(R): # Rz@Ry@Rx
    y=math.asin(max(-1,min(1,-R[2,0]))); return [math.degrees(math.atan2(R[2,1],R[2,2])),math.degrees(y),math.degrees(math.atan2(R[1,0],R[0,0]))]
def eulerXYZ(R): # Rx@Ry@Rz (gosterim donusu)
    y=math.asin(max(-1,min(1,R[0,2]))); return [math.degrees(math.atan2(-R[1,2],R[2,2])),math.degrees(y),math.degrees(math.atan2(-R[0,1],R[0,0]))]
def gos(rot,hiz,tr,sc): # vanilla donus * hizalama
    d=[math.radians(a) for a in rot]; R=Rx(d[0])@Ry(d[1])@Rz(d[2])@Rz(math.radians(hiz)); return dict(rotation=[round(a,2) for a in eulerXYZ(R)],translation=tr,scale=[sc]*3)
def esya(m,display,Y0=1):
    m.doku(); kay(m.T,f'{K}/textures/item/rol/{m.ad}.png'); G={}; S=np.diag([-1,-1,1]); el=[]
    for p in m.p: M=np.eye(4); M[:3,3]=p['p']; r=p['r']; M[:3,:3]=Rz(r[2])@Ry(r[1])@Rx(r[0]); G[p['ad']]=(G[p['ust']] if p['ust'] else np.eye(4))@M
    for b in m.b:
        q=m._kaynak(b); w,h,d=q['px']; u,v=q['uv']; e=b['sis']; M=G[b['par']]; o=M[:3,3]; 
        x0,x1=-(b['x']+b['w']+e),-(b['x']-e); y0,y1=-(b['y']+b['h']+e),-(b['y']-e); z0,z1=b['z']-e,b['z']+b['d']+e; R=S@M[:3,:3]@S; c=np.array([(x0+x1)/2,(y0+y1)/2,(z0+z1)/2]); O=np.array([8-o[0],Y0-o[1],8+o[2]])+R@c; x0,x1,y0,y1,z0,z1=x0-c[0],x1-c[0],y0-c[1],y1-c[1],z0-c[2],z1-c[2]
        F=dict(up=(u+d,v,w,d),down=(u+d+w,v,w,d),north=(u+d,v+d,w,h),south=(u+2*d+w,v+d,w,h),east=(u,v+d,d,h),west=(u+d+w,v+d,d,h))
        if b['ayna']: F['east'],F['west']=F['west'],F['east']
        fc={}
        for n,(a,c,ww,hh) in F.items():
            U=[a*16/m.W,c*16/m.H,(a+ww)*16/m.W,(c+hh)*16/m.H]
            if n=='up': U=[U[2],U[3],U[0],U[1]]
            if n=='down': U=[U[2],U[1],U[0],U[3]]
            if b['ayna']: U=[U[2],U[1],U[0],U[3]]
            fc[n]=dict(uv=[round(t,4) for t in U],texture='#t')
        E=dict([('from',[round(O[0]+x0,3),round(O[1]+y0,3),round(O[2]+z0,3)]),('to',[round(O[0]+x1,3),round(O[1]+y1,3),round(O[2]+z1,3)]),('faces',fc)])
        r=euler(R)
        if max(map(abs,r))>.01: E['rotation']=dict(origin=[round(t,3) for t in O],x=round(r[0],3),y=round(r[1],3),z=round(r[2],3))
        if MAT[b['mat']].isik: E['light_emission']=15
        assert all(-16<=t<=32 for t in E['from']+E['to']),(m.ad,b['par'],E['from'],E['to'])
        el.append(E)
    yz(f'{K}/models/item/rol/{m.ad}.json',dict(textures=dict(t=ns+'item/rol/'+m.ad,particle=ns+'item/rol/'+m.ad),elements=el,display=display,gui_light='front'))
def simge(ad,yuz,yaw=28,pit=14,b=32,olcek=None):
    C=ciz(yuz,b,b,yaw=yaw,pit=pit,olcek=olcek,kontur=True); kay(C,f'{K}/textures/item/rol/{ad}_simge.png'); yz(f'{K}/models/item/rol/{ad}_simge.json',dict(parent='minecraft:item/generated',textures=dict(layer0=ns+f'item/rol/{ad}_simge')))
m_=lambda a: dict(type='minecraft:model',model=ns+'item/rol/'+a)
def dondur(yz_,a): R=Rz(math.radians(a)); return [(P@R.T,T,I) for P,T,I in yz_]
UZUN=lambda sc=.85,ty=4: dict(thirdperson_righthand=gos([0,-90,55],-45,[0,ty,.5],sc),thirdperson_lefthand=gos([0,90,-55],-45+0,[0,ty,.5],sc),firstperson_righthand=gos([0,-90,25],-45,[1.13,3.2,1.13],.68),firstperson_lefthand=gos([0,90,-25],-45,[1.13,3.2,1.13],.68),ground=dict(rotation=[0,0,45],translation=[0,2,0],scale=[.45]*3),fixed=dict(rotation=[0,180,-45],translation=[-2,-2,0],scale=[.6]*3),head=dict(rotation=[0,0,0],translation=[0,14,0],scale=[1]*3))
for k in('thirdperson_lefthand',): pass
YAYG=dict(thirdperson_righthand=gos([-80,260,-40],135,[-1,-2,2.5],.9),thirdperson_lefthand=gos([-80,-280,40],135,[-1,-2,2.5],.9),firstperson_righthand=gos([0,-90,25],135,[1.13,3.2,1.13],.68),firstperson_lefthand=gos([0,90,-25],135,[1.13,3.2,1.13],.68),ground=dict(rotation=[0,0,45],translation=[0,2,0],scale=[.45]*3),fixed=dict(rotation=[0,180,-45],translation=[0,0,0],scale=[.6]*3))
def sol(D): # sol el: sag elin aynasi oyunda uygulaniyor
    for a in('thirdperson','firstperson'): D[a+'_lefthand']=D[a+'_righthand']
    return D
def roller():
    PAR=[('kask','B',dict(yaw=28,pit=10)),('gogusluk','G',{}),('pantolon','P',{}),('botlar','A',{})]
    for f in HEPSI:
        m=f(); m.yaz(f'{K}/sekil',f'{K}/textures/entity/zirh'); rol,t=m.ad[:-1],m.ad[-1]
        for ad,s,o in PAR: i=f'{rol}_{ad}{t}'; simge(i,m.yuzler(dict(sag_kol=(0,0,4),sol_kol=(0,0,-4)),slotlar=[s]),**o); yz(f'{K}/items/{i}.json',dict(model=m_(i+'_simge')))
    for f in SILAH:
        m=f(); esya(m,sol(YAYG if 'okcu' in m.ad else UZUN()),Y0=8 if 'okcu' in m.ad else 1)
        if '_c' in m.ad: continue
        simge(m.ad,dondur(m.yuzler(),45 if 'okcu' not in m.ad else -45),yaw=0 if 'okcu' in m.ad else 12,pit=0,b=48)
        el=m_(m.ad)
        if 'okcu' in m.ad: el=dict(type='minecraft:condition',property='minecraft:using_item',on_false=el,on_true=dict(type='minecraft:range_dispatch',property='minecraft:use_duration',scale=.05,entries=[dict(model=m_(m.ad+'_c2'),threshold=.65),dict(model=m_(m.ad+'_c3'),threshold=.9)],fallback=m_(m.ad+'_c1')))
        yz(f'{K}/items/{m.ad}.json',dict(model=dict(type='minecraft:select',property='minecraft:display_context',cases=[dict(when=['gui','fixed','ground'],model=m_(m.ad+'_simge'))],fallback=el)))
    for f in YOLDAS: f().yaz(f'{K}/sekil',f'{K}/textures/entity/yaratik')
def dil(ek):
    for l in('en_us','tr_tr'):
        j=json.load(open(f'/home/claude/mod/jar/assets/modsoforosbular/lang/{l}.json')); p=f'{K}/lang/{l}.json'
        if os.path.exists(p): j.update(json.load(open(p)))
        j.update(ek); yz(p,j)
if __name__=='__main__':
    s=open('/home/claude/mod/yeni/src/com/dortlu/rol/Rol.java').read(); g=lambda n: re.findall(r'"([^"]+)"',re.search(n+r' = \{(.*?)\};',s).group(1)); st,si=g('SET_AD'),g('SILAH_AD'); D={}
    for r,rol in enumerate(['savasci','okcu','buyucu','destekci']):
        for t in range(3):
            for a,b in zip(['kask','gogusluk','pantolon','botlar'],[['Miğferi','Kukuletası','Şapkası','Başlığı'][r],['Zırhı','Yeleği','Cüppesi','Cüppesi'][r],['Pantolonu','Pantolonu','Eteği','Eteği'][r],'Botları']): D[f'item.modsoforosbular.{rol}_{a}{t+1}']=f'{st[r*3+t]} {b}'
            D[f'item.modsoforosbular.{rol}_silah{t+1}']=si[r*3+t]
    for a,b in zip('iskelet kemikdev muhafiz kurt peri sancak totem'.split(),['İskelet','Kemik Dev','Ruh Muhafız','Ruh Kurdu','Işık Perisi','Savaş Sancağı','Şifa Totemi']): D['entity.modsoforosbular.yoldas_'+a]=b
    for i,a in enumerate(['Yetenek 1','Yetenek 2','Yetenek 3','Yetenek 4','Nihai yetenek']): D[f'key.modsoforosbular.guc{i+1}']=a
    D['key.modsoforosbular.agac']='Rol ve yetenek ağacı'; D['key.category.modsoforosbular.rol']='Rol yetenekleri'; roller(); dil(D)
