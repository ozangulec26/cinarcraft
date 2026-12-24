from silah import *
import copy
mat('ruhm','isik','8fd8ff',isik=1);mat('ruhk','kumas','4a7fae');mat('ruhm2','metal','7fb4dc');mat('ruhkurk','kurk','6fa8d8');mat('ruhkurk2','kurk','3f6fa8');mat('kemiky','kemik','c9d6b4');mat('pasli','metal','8a6a52',percin=0);mat('perik','isik','fff2b0',isik=1);mat('periten','ten','f4d8b8');mat('saryk','kumas','f0c848')
def govdeli(ad,on=(0,0,0)):
    m=Model(ad); m.parca('govde',p=(0,12,0)); m.parca('bas','govde',(0,-12,0)); return m
def kol_bacak(m,omz=5,oy=-10,kalca=2,ust=5,alt=5,bu=6):
    m.parca('sag_kol','govde',(-omz,oy,0)); m.parca('sag_onkol','sag_kol',(0,ust,0)); m.parca('sag_bacak',None,(-kalca,24-2*bu,0)); m.parca('sag_baldir','sag_bacak',(0,bu,0))
KF=["                "]*6+["  nnnn    nnnn  "," nnnnnn  nnnnnn "," nnGGnn  nnGGnn "," nnGGnn  nnGGnn ","  nnnn nn nnnn  ","       nn       ","                ","  - - - - - -   ","                ","                "]
def kemikten(m,g='g',kc='kemik',kc2='kemik2',k=1.0):
    soz=dict(G=SOZ[g] if g in SOZ else g)
    m.k('bas',-4,-8,-4,8,7,8,kc,on=KF[:14],sozluk=soz); m.parca('cene','bas',(0,-1.5,2)); m.k('cene',-3.5,0,-6,7,2,6,kc2,on=[" - - - - - -  "]*2)
    m.k('govde',-.75,-12,.25,1.5,12,1.5,kc2)
    for i,(w,d) in enumerate([(7.5,4.5),(8,5),(7.5,5),(6.5,4.5)]):
        y=-11.5+i*2; m.k('govde',-w/2,y,-d/2,1,1,d,kc); m.k('govde',w/2-1,y,-d/2,1,1,d,kc); m.k('govde',-w/2,y,-d/2,w/2-.75,1,1,kc); m.k('govde',.75,y,-d/2,w/2-.75,1,1,kc); m.k('govde',-w/2,y,d/2-1,w,1,1,kc)
    m.k('govde',-.75,-11.5,-2.8,1.5,6.5,1,kc2); m.k('govde',-3,-2.5,-1.5,6,2.5,3,kc); m.k('govde',-3.5,-1.5,-2,2,2,4,kc2); m.k('govde',1.5,-1.5,-2,2,2,4,kc2)
    with m.ayna():
        kol_bacak(m); m.k('sag_kol',-1.25,-1.25,-1.25,2.5,2.5,2.5,kc); m.k('sag_kol',-.75,0,-.75,1.5,5,1.5,kc); m.k('sag_onkol',-1,-.75,-1,2,1.5,2,kc2); m.k('sag_onkol',-.9,.5,-.75,.75,4.5,1.5,kc); m.k('sag_onkol',.25,.5,-.75,.75,4.5,1.5,kc2); m.k('sag_onkol',-1,4.75,-1,2,2,2,kc)
        m.k('sag_bacak',-1,-1,-1,2,2,2,kc2); m.k('sag_bacak',-.75,0,-.75,1.5,6,1.5,kc); m.k('sag_baldir',-1,-1,-1.25,2,2,2.5,kc2); m.k('sag_baldir',-.75,0,-.75,1.5,5,1.5,kc); m.k('sag_baldir',-1,4.75,-3,2,1.25,4,kc2)
def ekle(m,par,s,p=(0,0,0),r=(0,0,0),onek='w_'):
    """baska modeli (silah) parcaya tak"""
    kok=onek+s.p[0]['ad']; m.parca(kok,par,p,r)
    for q in s.p[1:]: m.parca(onek+q['ad'],onek+q['ust'],q['p'],[math.degrees(a) for a in q['r']])
    bas=len(m.b)
    for b in s.b:
        c=dict(b); c['par']=onek+b['par']; c['no']=len(m.b); c['slot']=None
        if b['kopya'] is not None: c['kopya']=bas+b['kopya']
        m.b.append(c)
EL=dict(p=(0,5.6,-.3),r=(88,0,0))
def pelerin_(m,mt,trim,boy=(6,6,6),gen=8,yirtik=True,y=-11.8,z=2.6):
    S=dict(pelerin=mt,trim=trim); q=m.pi.get('govde'); b1,b2,b3=boy
    m.parca('pelerin','govde',(0,y,z),(5,0,0)); m.k('pelerin',-gen/2,0,0,gen,b1,.5,mt,sis=.1); m.parca('pelerin2','pelerin',(0,b1,0),(3,0,0)); m.k('pelerin2',-gen/2-.5,0,0,gen+1,b2,.5,mt,sis=.1); m.parca('pelerin3','pelerin2',(0,b2,0),(3,0,0))
    if yirtik:
        for i in range(5): m.k('pelerin3',-gen/2-1+i*(gen+2)/5,0,0,2,[4,6,3.5,5.5,4.5][i]*b3/6//.5*.5,.5,mt,sis=.1)
    else: m.k('pelerin3',-gen/2-1,0,0,gen+2,b3,.5,mt,sis=.1,trim=trim,ara='alt',tk=2)
def iskelet_():
    m=govdeli('yoldas_iskelet'); kemikten(m)
    m.k('bas',-4,-8,-4,8,8,8,'siyahk',sis=.6,acik=dict(on=None)); m.k('bas',-4.75,-9,-5,9.5,1.5,2,'zumrutk',trim='kemik2',ara='alt'); 
    with m.ayna(): m.k('bas',-5,-8,-5,1,8,1.5,'zumrutk'); m.k('sag_kol',-2,-2,-2,3.5,2,4,'pasli',sis=.2,trim='kemik2'); m.k('sag_onkol',-1.25,1.5,-1.25,2.5,2.5,2.5,'pasli'); m.k('sag_baldir',-1.25,1,-1.25,2.5,2.5,2.5,'pasli')
    m.k('govde',-4,-2,-2.25,8,1.5,4.5,'deri2',sis=.1); m.k('govde',-1,-2.5,-2.8,2,2,1,'zumrut'); m.parca('etek_on','govde',(0,-1,-2.3)); m.k('etek_on',-2,0,-.25,4,6,.5,'zumrutk',trim='kemik2',ara='alt'); m.parca('etek_arka','govde',(0,-1,2.3)); m.k('etek_arka',-3,0,-.25,6,7,.5,'siyahk')
    m.k('govde',-.75,-9.5,-.8,1.5,1.5,1.5,'ruh'); pelerin_(m,'siyahk','kemik2',boy=(5,5,4),gen=7); k=kilic1()
    for b in k.b: b['mat']={'celik':'pasli','bronz':'kemik2','derib':'kemik2'}.get(b['mat'],b['mat'])
    ekle(m,'sag_onkol',k,**EL); m.parca('kalkan','sol_onkol',(1.6,2.5,0),(0,0,0)); m.k('kalkan',0,-4,-4,1,8,8,'tahta_',trim='pasli'); m.k('kalkan',.75,-1.5,-1.5,1,3,3,'kemik'); return m
def kemikdev():
    m=govdeli('yoldas_kemikdev'); kemikten(m); tac(m,dict(trim='kemik2',mucevher='zumrut'),yuk=3)
    S=dict(ana='kara2',ana2='kara',trim='kemik2',mucevher='zumrut',boynuz='kemikk')
    for b in m.b: b['slot']=None
    with m.ayna(): 
        boynuz(m,S,boy=5,ac=14,kalin=2.5,p=(-4,-6,0)); m.parca('sag_omuz','sag_kol',(-1,-1.5,0),(0,0,14)); m.k('sag_omuz',-4,-1.5,-3.25,6,3,6.5,'kara2',trim='kemik2'); kafatasi(m,'sag_omuz',-1.6,-3,0,4.5)
        for z in(-2,0,2): n=f'sag_kb{z}'; m.parca(n,'sag_omuz',(-3.6,-.6,z),(0,0,-52)); m.k(n,-.75,-5,-.75,1.5,5,1.5,'kemik')
        m.k('sag_onkol',-1.5,.5,-1.5,3,4,3,'kara2',trim='kemik2'); m.k('sag_baldir',-1.5,0,-1.75,3,4.5,3,'kara2',trim='kemik2'); m.k('sag_bacak',-1.5,1,-1.75,3,3.5,3,'kara',trim='kemik2')
    m.k('govde',-4,-12,-2.75,8,6,5.5,'kara2',sis=.3,trim='kemik2',on=["                ","    gg    gg    ","    gg    gg    ","                ","     gggggg     ","      g  g      "]); m.k('govde',-4,-2.5,-2.5,8,2,5,'kara',sis=.1); kafatasi(m,'govde',0,-1.5,-3,3.5)
    m.parca('etek_on','govde',(0,-.5,-2.6)); m.k('etek_on',-2.5,0,-.25,5,8,.5,'zumrutk',trim='kemik2',ara='alt'); m.parca('etek_arka','govde',(0,-.5,2.6)); m.k('etek_arka',-4,0,-.25,8,8,.5,'siyahk')
    pelerin_(m,'siyahk2','kemik2',gen=10,z=3.2); m.k('govde',-1,-9,-3.6,2,2,1,'ruh')
    b=S_('b'); sap(b,-9,17,'koyuag',1.5,'kemik2'); b.k('k',-1,-19,-1,2,8,2,'kemik2'); 
    for s in(1,-1):
        X=lambda x,w: x if s>0 else -x-w
        b.k('k',X(1,3),-18,-.75,3,6,1.5,'kemik'); b.k('k',X(4,2.5),-20,-.5,2.5,10,1,'kemik'); b.k('k',X(6.5,1),-19,-.25,1,8,.5,'ruh')
    ekle(m,'sag_onkol',b,**EL); 
    for b in m.b: b['slot']=None
    return m
def muhafiz():
    m=govdeli('yoldas_muhafiz'); Z=savasci2(); R=dict(kara='ruhm2',kara2='ruhk',altin='gumus',siyahk='ruhk',derik='ruhk',deri2='ruhk',yakut='elmasg',kirmizi2='ruhk',boynuz='gumus',kurk='ruhkurk',zincirm='gumus',celik='ruhm2',celik2='ruhk',koyuag='ruhk',deri='gumus')
    return giydir(m,Z,R,yuz='ruhm',govde='ruhk',silah=kilic2())
def giydir(m,Z,R={},yuz='ten1',govde='gomlek',silah=None,onyuz=None,ybz=None):
    """oyuncu zirhini eklemli karaktere tasi: kol ve bacak kutulari dirsek/dizden ikiye ayrilir"""
    c=lambda n: R.get(n,n)
    m.k('bas',-4,-8,-4,8,8,8,yuz,on=onyuz,sozluk=ybz); m.k('govde',-4,-12,-2,8,12,4,govde)
    with m.ayna():
        m.parca('sag_kol','govde',(-5,-10,0)); m.parca('sag_onkol','sag_kol',(0,4,0)); m.parca('sag_bacak',None,(-1.9,12,0)); m.parca('sag_baldir','sag_bacak',(0,6,0))
        m.k('sag_kol',-3,-2,-2,4,6,4,govde); m.k('sag_onkol',-3,0,-2,4,6,4,yuz); m.k('sag_bacak',-2,0,-2,4,6,4,govde); m.k('sag_baldir',-2,0,-2,4,6,4,govde)
    harita={}; HAR=dict(bas='bas',govde='govde',sag_kol='sag_kol',sol_kol='sol_kol',sag_bacak='sag_bacak',sol_bacak='sol_bacak')
    for p in Z.p:
        if p['ad'] in HAR: continue
        u=p['ust']; q=list(p['p'])
        if u=='govde': q[1]-=12
        if u in('sag_kol','sol_kol') and q[1]>3.2: u=u.replace('kol','onkol'); q[1]-=4
        if u in('sag_bacak','sol_bacak') and q[1]>5: u=u.replace('bacak','baldir'); q[1]-=6
        m.p.append(dict(ad=p['ad'],ust=u,p=q,r=p['r'])); m.pi[p['ad']]=len(m.p)-1
    yn={}
    for b in Z.b:
        par=b['par']; e=dict(b); e['mat']=c(b['mat']); e['trim']=c(b['trim']) if b['trim'] else None; e['slot']=None; e['soz']={k:c(v) for k,v in {**SOZ,**b['soz']}.items()}
        dil=[(par,b['y'],b['h'],0)]
        if par=='govde': dil=[(par,b['y']-12,b['h'],0)]
        for a,bb,kes in(('kol','onkol',4),('bacak','baldir',6)):
            if par in('sag_'+a,'sol_'+a):
                y0,y1=b['y'],b['y']+b['h']; ab=par.replace(a,bb)
                if y0>=kes-1: dil=[(ab,y0-kes,b['h'],0)]
                elif y1>kes+1: dil=[(par,y0,kes-y0,0),(ab,0,y1-kes,1)]
        yl=[]
        for j,(pp,yy,hh,al) in enumerate(dil):
            q=dict(e); q.update(par=pp,y=yy,h=hh,no=len(m.b)); 
            if b['kopya'] is not None: q['kopya']=yn[b['kopya']][j]
            if len(dil)>1 and q['trim'] and q['ara'] in(None,'yatay','alt'): 
                if j==0: q['trim']=None
                else: q['ara']='alt' if q['ara']!=None else q['ara']
            m.b.append(q); yl.append(q['no'])
        yn[b['no']]=yl
    if silah: 
        for b in silah.b: b['mat']=c(b['mat']); b['trim']=c(b['trim']) if b['trim'] else None
        ekle(m,'sag_onkol',silah,p=(-1,5,-.3),r=(88,0,0))
    return m
def kurt():
    m=Model('yoldas_kurt'); K,K2='ruhkurk','ruhkurk2'
    m.parca('govde',p=(0,13.5,-1)); m.k('govde',-3.5,-3.5,-6,7,7,8,K2); m.k('govde',-4,-4.5,-6.5,8,8,5,K,sis=.2); m.k('govde',-2.5,-3,2,5,5.5,6,K2); m.k('govde',-3,-3.8,1,6,3,6,K)
    for i in range(5): m.parca(f'yele{i}','govde',(0,-4.2+i*.25,-5+i*2.4),(-48,0,0)); m.k(f'yele{i}',-1.25,-3+i*.3,-.5,2.5,3.5,1.5,'ruhm' if i%2 else K)
    m.parca('bas','govde',(0,-3,-6.5)); m.k('bas',-3.25,-3.5,-4.5,6.5,6,5,K,on=["             ","             ","             "," cc       cc "," -cc     cc- ","             "]); m.k('bas',-3.75,-1.5,-3,7.5,4,3.5,K2,sis=.15); m.k('bas',-1.75,-.5,-8.5,3.5,2.5,4.5,K2); m.k('bas',-1,-1,-8.9,2,1.25,1.5,'kara2'); m.parca('cene','bas',(0,2,-4)); m.k('cene',-1.5,0,-4,3,1,4.5,K2); m.k('cene',-1.25,-.5,-3.8,2.5,.5,1,'kemik')
    with m.ayna():
        m.parca('sag_kulak','bas',(-2,-3.2,-1.5),(-12,0,-12)); m.k('sag_kulak',-1.25,-3,-.5,2.5,3,1.5,K); m.k('sag_kulak',-.75,-4,-.25,1.5,1.5,1,K2)
        m.parca('sag_on',None,(-2.4,14,-5.5)); m.k('sag_on',-1.5,-1.5,-1.5,3,6,3.5,K); m.parca('sag_on2','sag_on',(0,4,0)); m.k('sag_on2',-1,0,-1,2,5.5,2,K2); m.k('sag_on2',-1.25,4.5,-2,2.5,1.5,3,K); m.k('sag_on2',-1,5.25,-2.5,2,.75,1,'ruhm')
        m.parca('sag_arka',None,(-2,14,5)); m.k('sag_arka',-1.5,-2,-2,3,6.5,4.5,K); m.parca('sag_arka2','sag_arka',(0,4,1)); m.k('sag_arka2',-1,0,-1,2,5.5,2,K2); m.k('sag_arka2',-1.25,4.5,-2,2.5,1.5,3,K); m.k('sag_arka2',-1,5.25,-2.5,2,.75,1,'ruhm')
        m.k('govde',-3.8,-1.5,-3.5,.5,3,1,'ruhm'); m.k('govde',-3.8,-.5,-1.5,.5,2.5,1,'ruhm')
    m.k('govde',-3.6,-3.6,-2,7.2 if 0 else 7,7,1,'gumus',sis=.35); m.k('govde',-1,2.6,-2.3,2,2,1.5,'elmasg')
    m.parca('kuyruk','govde',(0,-2.5,7.5),(-38,0,0)); m.k('kuyruk',-1,-1,0,2,2,4,K2); m.parca('kuyruk2','kuyruk',(0,0,3.5),(18,0,0)); m.k('kuyruk2',-1.75,-1.75,0,3.5,3.5,5,K); m.parca('kuyruk3','kuyruk2',(0,0,4.5),(16,0,0)); m.k('kuyruk3',-1,-1,0,2,2,3,'ruhm'); return m
def peri():
    m=Model('yoldas_peri'); m.parca('govde',p=(0,18,0)); m.parca('bas','govde',(0,-4,0))
    m.k('bas',-2.5,-5,-2.5,5,5,5,'periten',on=["          "]*5+[" nn    nn "," nn    nn ","   -  -   ","    --    ","          "]); m.k('bas',-2.5,-5,-2.5,5,2,5,'saryk',sis=.3); m.k('bas',-2.5,-3.5,0,5,4.5,2.5,'saryk',sis=.25); m.k('bas',-1,-7,-1,2,1.5,2,'saryk',sis=.2)
    for i in range(5): a=i*72; m.parca(f'c{i}','bas',(2.6*math.sin(math.radians(a)),-5.2,-2.6*math.cos(math.radians(a))),(0,-a,0)); m.k(f'c{i}',-.75,-.75,-.5,1.5,1.5,1,'pembek' if i%2 else 'beyazk')
    m.k('govde',-1.5,-4,-1,3,4,2,'yesil'); m.k('govde',-2,-1,-1.5,4,1.5,3,'yaprakm'); m.k('govde',-2.5,0,-2,5,2,4,'yaprakm',trim='yesil',ara='alt'); m.k('govde',-.5,-3,-1.4,1,1,1,'kehribar')
    with m.ayna():
        m.parca('sag_kol','govde',(-2,-3.5,0)); m.k('sag_kol',-1,-.5,-.5,1,4,1,'periten'); m.k('sag_kol',-1,-.5,-.5,1,1.5,1,'yaprakm',sis=.2); m.parca('sag_bacak','govde',(-.8,1.5,0)); m.k('sag_bacak',-.5,0,-.5,1,4,1,'periten'); m.k('sag_bacak',-.5,2.8,-.7,1,1.25,1.5,'yesil',sis=.15)
        m.parca('sag_kanat','govde',(-.5,-3,1.2),(0,-25,0)); m.k('sag_kanat',-6.5,-5,0,6,5.5,.5,'periw',trim='perik'); m.k('sag_kanat',-7,-6,0,2.5,2.5,.5,'periw',trim='perik'); m.parca('sag_kanat2','sag_kanat',(0,1,0),(0,0,-20)); m.k('sag_kanat2',-4.5,0,0,4,4,.5,'periw',trim='perik')
    m.parca('degnek','sag_kol',(-.5,3.5,0),(80,0,0)); m.k('degnek',-.25,-5,-.25,.5,6,.5,'meseag'); m.k('degnek',-.75,-6.5,-.75,1.5,1.5,1.5,'perik'); return m
mat('tahta_','tahta','5f4632');mat('periw','isik','bff4ff',isik=1)
YOLDAS=[iskelet_,kemikdev,muhafiz,kurt,peri]

def sancak():
    m=Model('yoldas_sancak'); m.parca('kok_'); m.k('kok_',-3,22.5,-3,6,1.5,6,'tasg'); m.k('kok_',-2,21,-2,4,1.5,4,'tasg',trim='altin'); m.k('kok_',-.75,-22,-.75,1.5,43,1.5,'koyuag')
    for y in(-20,-4,12): m.k('kok_',-1,y,-1,2,1.5,2,'altin')
    m.k('kok_',-1.25,-24,-1.25,2.5,2.5,2.5,'altin'); m.k('kok_',-.75,-27,-.75,1.5,3,1.5,'altin'); m.k('kok_',-.5,-29,-.5,1,2,1,'yakut'); m.k('kok_',-8,-20.5,-.5,16,1.5,1,'koyuag'); 
    with m.ayna(): m.k('kok_',-9,-21,-1,1.5,2.5,2,'altin')
    amb=["                          "]*4+["      aa          aa      ","     aaaa        aaaa     ","     aaaaaa    aaaaaa     ","      aaaaaaaaaaaaaa      ","        aaaaaaaaaa        ","         aarrrraa         ","         aarrrraa         ","        aaaarraaaa        ","       aaa aaaa aaa       ","      aa    aa    aa      ","            aa            ","            aa            "]
    m.parca('pelerin','kok_',(0,-19,-1)); m.k('pelerin',-7,0,-.25,14,10,.5,'kirmizi',trim='altin',ara='dikey',on=amb,arka=amb); m.parca('pelerin2','pelerin',(0,10,0)); m.k('pelerin2',-7,0,-.25,14,8,.5,'kirmizi',trim='altin',ara='dikey'); m.parca('pelerin3','pelerin2',(0,8,0))
    for i,h in enumerate((7,5,3,3,5,7)): m.k('pelerin3',-7+i*14/6//.5*.5,0,-.25,2.5,h,.5,'kirmizi',trim='altin',ara='alt')
    return m
def totem():
    m=Model('yoldas_totem'); m.parca('kok_'); m.k('kok_',-6,22,-6,12,2,12,'tasg'); m.k('kok_',-5,20,-5,10,2,10,'yosun')
    yuz=["                ","   aa      aa   ","  aaaa    aaaa  ","  ahha    ahha  ","  ahha    ahha  ","   aa      aa   ","                ","   nnnnnnnnnn   ","   n h h h hn   ","   nnnnnnnnnn   ","                "]
    m.k('kok_',-4,10,-4,8,10,8,'meseag',on=yuz,arka=yuz,yan=yuz); m.k('kok_',-5,8.5,-5,10,1.5,10,'yesil2',trim='altin'); m.k('kok_',-3.5,-1,-3.5,7,9.5,7,'meseag2',on=yuz,arka=yuz,yan=yuz); m.k('kok_',-4.5,-2.5,-4.5,9,1.5,9,'altin')
    with m.ayna(): m.parca('sag_kanat','kok_',(-3.5,2,0),(0,0,18)); m.k('sag_kanat',-7,-1,-1,7,3,2,'tahta_',trim='altin'); m.k('sag_kanat',-6,2,-.5,2,3,1,'yaprakm'); m.k('sag_kanat',-3.5,2,-.5,2,2,1,'yaprakm')
    m.parca('yuz_g','kok_',(0,-8,0)); m.parca('don_g','yuz_g'); m.k('don_g',-2,-2.5,-2,4,5,4,'zumrut'); m.k('don_g',-1,-4,-1,2,8,2,'ruh')
    for i in range(4): a=i*90; m.parca(f'd{i}','don_g',(5*math.sin(math.radians(a)),0,-5*math.cos(math.radians(a))),(0,-a,25)); m.k(f'd{i}',-.75,-1.5,-.5,1.5,3,1,'altinisik')
    for x,z,c in((-5,-5,'pembek'),(4,-5.5,'sarik'),(4.5,4,'pembek'),(-5.5,3,'beyazk')): m.k('kok_',x-.5,18.5,z,1.5,1.5,1.5,c); m.k('kok_',x,20,z+.5,.5,2,.5,'yaprakm')
    return m
mat('yosun','yaprak','5a8a3a');mat('sarik','kumas','f0c848')
YOLDAS=[iskelet_,kemikdev,muhafiz,kurt,peri,sancak,totem]
def sayfa(L,cikti,w=330,h=460,olcek=11,mer=(0,8,0),yaw=(28,205),poz=None):
    o=[]
    for f in L:
        m=f() if callable(f) else f; m.doku(); print(m.ad,len(m.b),m.W,m.H); y=m.yuzler(poz or dict(sag_kol=(-18,0,6),sag_onkol=(-30,0,0),sol_kol=(8,0,-6),sol_onkol=(-20,0,0),sag_bacak=(-14,0,0),sag_baldir=(16,0,0),sol_bacak=(12,0,0),sol_baldir=(10,0,0)))
        o.append(np.concatenate([ciz(y,w,h,yaw=a,pit=12,olcek=olcek,mer=np.array(mer)) for a in yaw],0))
    O=np.concatenate(o,1); O=O[...,:3]*O[...,3:]+np.array([.36,.42,.40])*(1-O[...,3:]); Image.fromarray((O*255).astype(np.uint8)).save(cikti)
if __name__=='__main__': sayfa(YOLDAS,'/tmp/yoldas.png')
