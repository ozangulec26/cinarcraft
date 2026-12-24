from zirh import *
def S_(ad): m=Model(ad); m.parca('k'); return m
def sap(m,y0,y1,mt,kal=1,sar=None):
    m.k('k',-kal/2,-y1,-kal/2,kal,y1-y0,kal,mt)
    if sar: 
        for i in range(int((min(y1,4)-max(y0,-3))//1.5)): m.k('k',-kal/2,-max(y0,-3)-1-i*1.5,-kal/2,kal,.5,kal,sar,sis=.15)
def kilic1(): # nobetci kilici
    m=S_('savasci_silah1'); sap(m,-2,3,'deri2',1,'derib'); m.k('k',-1,2,-1,2,1.5,2,'bronz'); m.k('k',-.5,2.5,-.5,1,1.5,1,'yakut',sis=.1)
    m.k('k',-3.5,-4.5,-1,7,1.5,2,'bronz',sis=.05); m.k('k',-4,-5.5,-.5,1,2,1,'bronz',sis=.1); m.k('k',3,-5.5,-.5,1,2,1,'bronz',sis=.1)
    m.k('k',-1.5,-19,-.5,3,14.5,1,'celik',on=["- ++ -"]*29); m.k('k',-1,-21,-.5,2,2,1,'celik'); m.k('k',-.5,-22,-.5,1,1,1,'celik'); m.k('k',-1,-7,-.75,2,2.5,1.5,'bronz')
    return m
def kilic2(): # fatih baltasi
    m=S_('savasci_silah2'); sap(m,-5,19,'koyuag',1.5,'deri'); m.k('k',-1,4.5,-1,2,1.5,2,'altin'); m.k('k',-.5,6,-.5,1,1.5,1,'altin'); m.k('k',-1,-19.5,-1,2,8.5,2,'kara',trim='altin'); m.k('k',-.75,-21.5,-.75,1.5,2,1.5,'altin'); m.k('k',-.5,-23,-.5,1,1.5,1,'altin')
    for s in(1,-1):
        X=lambda x,w: x if s>0 else -x-w
        m.k('k',X(1,2.5),-17.5,-.75,2.5,5,1.5,'kara2',trim='altin'); m.k('k',X(3.5,2),-18.5,-.5,2,7,1,'celik2'); m.k('k',X(5,1.5),-20,-.5,1.5,10,1,'celik'); m.k('k',X(6.5,1),-19,-.25,1,8,.5,'gumus'); m.k('k',X(5,1),-21,-.5,1,1,1,'celik'); m.k('k',X(5,1),-10,-.5,1,1,1,'celik')
    m.k('k',-.75,-16.2,-1.5,1.5,2,3,'yakut'); m.k('k',-1.25,-10.5,-1.25,2.5,1,2.5,'altin'); return m
def kilic3(): # titan kilici
    m=S_('savasci_silah3'); sap(m,-4,4,'derik',1.5,'korm2'); m.k('k',-1.5,3.5,-1.5,3,2,3,'korm2'); m.k('k',-1,4,-1,2,2.5,2,'kehribar')
    m.k('k',-5,-6,-1.5,10,2,3,'kara2',trim='korm2'); m.k('k',-1.5,-7,-2,3,3.5,4,'korm2'); m.k('k',-1,-6.5,-2.5,2,2.5,5,'kehribar')
    with m.ayna(): m.parca('sag_k','k',(-5,-5,0),(0,0,32)); m.k('sag_k',-3,-1,-1,3.5,2,2,'kemikk'); m.k('sag_k',-4.5,-.5,-.5,1.5,1,1,'korisik')
    m.k('k',-2.5,-24,-.75,5,17.5,1.5,'kor',on=["kkkkkkkkkk","kkkkkkkkkk"]+["kk      kk"]*31+["kkkkkkkkkk"]*2,arka=["kk      kk"]*35)
    m.k('k',-3,-22,-.5,.5,15,1,'celik2'); m.k('k',2.5,-22,-.5,.5,15,1,'celik2'); m.k('k',-2,-26,-.75,4,2,1.5,'kara2'); m.k('k',-1,-27.5,-.5,2,1.5,1,'korisik')
    for i in range(3): 
        for s in(-4,3): m.k('k',s,-20+i*4,-.5,1,1.5,1,'kemikk')
    return m
def asa(ad,sapm,sar,top): # top fonk
    m=S_(ad); sap(m,-9,13,sapm,1,sar); m.k('k',-.75,8,-.75,1.5,1.5,1.5,sar); top(m); return m
def asa1():
    def t(m):
        m.k('k',-1,-14,-1,2,1.5,2,'altin')
        for i,(x,r) in enumerate(((-1,-24),(1,24))): m.parca(f'd{i}','k',(x,-13.5,0),(0,0,r)); m.k(f'd{i}',-.75,-4,-.75,1.5,4,1.5,'koyuag'); m.parca(f'e{i}',f'd{i}',(0,-3.8,0),(0,0,-2.1*r)); m.k(f'e{i}',-.5,-3.5,-.5,1,3.5,1,'koyuag')
        m.k('k',-1.5,-18.5,-1.5,3,3,3,'ametist'); m.k('k',-1,-19.5,-1,2,5,2,'morisik',sis=-.1); m.k('k',.6,-3,-1,1,3,.5,'mor')
    return asa('buyucu_silah1','koyuag','altin',t)
def asa2():
    def t(m):
        m.k('k',-1,-14,-1,2,2,2,'kemik2'); m.k('k',-2.5,-19,-2.5,5,4.5,5,'kemik',on=["          ","          "," nnn  nnn "," ngg  ggn "," nnn  nnn ","    nn    ","          ","- - -- - -"]); m.k('k',-2,-14.8,-2.2,4,1.5,4,'kemik2',on=["- - -- -"])
        with m.ayna(): m.parca('sag_b','k',(-2.4,-18,0),(0,0,-30)); m.k('sag_b',-3,-.75,-.75,3.5,1.5,1.5,'kemikk'); m.parca('sag_b2','sag_b',(-2.8,0,0),(0,0,70)); m.k('sag_b2',-3.5,-.5,-.5,4,1,1,'kemikk')
        m.k('k',-1,-21.5,-1,2,2.5,2,'ruh'); m.k('k',-.5,-23,-.5,1,1.5,1,'ruh'); m.k('k',-1.6,-11,.6,.5,4,.5,'zincirm'); m.k('k',-1.9,-7,.3,1,1.5,1,'zumrut')
        for i in range(3): m.k('k',-.9,-10+i*5,-.9,1.8 if 0 else 2,1,2,'kemik',sis=-.1)
    return asa('buyucu_silah2','koyuag','kemik2',t)
def asa3():
    def t(m):
        m.k('k',-1.5,-14,-1.5,3,1.5,3,'altin')
        for i in range(8):
            a=i*45; m.parca(f'h{i}','k',(4.5*math.sin(math.radians(a)),-19-4.5*math.cos(math.radians(a)),0),(0,0,a)); m.k(f'h{i}',-2,-.5,-.75,4,1,1.5,'altin')
            if i%2==0 and i!=4: m.k(f'h{i}',-.5,-2.5,-.5,1,2,1,'ametist')
        m.k('k',-1.5,-20.5,-1.5,3,3,3,'morisik'); m.parca('kr','k',(0,-19,0),(0,45,45)); m.k('kr',-1.5,-1.5,-1.5,3,3,3,'ametist',sis=.1)
        with m.ayna(): m.parca('sag_u','k',(-1.5,-13.5,0),(0,0,-34)); m.k('sag_u',-.5,-3,-.5,1,3,1,'altin'); m.parca('sag_y','k',(-3.2,-10,0),(0,0,-18)); m.k('sag_y',-.5,-1.5,-.5,1,3,1,'ametist')
    return asa('buyucu_silah3','uzaysap','altin',t)
def asa4():
    def t(m):
        m.k('k',-1,-14,-1,2,1.5,2,'derib'); m.parca('y1','k',(0,-14,0),(0,0,-20)); m.k('y1',-.5,-5,-.5,1,5,1,'meseag'); m.parca('y2','y1',(0,-5,0),(0,0,55)); m.k('y2',-.5,-4,-.5,1,4,1,'meseag'); m.parca('y3','y2',(0,-4,0),(0,0,70)); m.k('y3',-.5,-3.5,-.5,1,3.5,1,'meseag'); m.parca('y4','y3',(0,-3.5,0),(0,0,60)); m.k('y4',-.5,-2,-.5,1,2,1,'meseag')
        m.k('k',0,-19.5,-1,2,2,2,'zumrut'); m.parca('c','y1',(-.6,-4,-.8)); m.k('c',-1,-1,-.5,2,2,1,'pembek'); m.k('c',-.5,-.5,-1,1,1,1,'altinisik'); m.k('y2',-1.5,-2,-.25,1.5,1,.5,'yaprakm'); m.k('y1',.5,-2,-.25,1.5,1,.5,'yaprakm'); m.k('k',.5,-9,-.25,1.5,1,.5,'yaprakm')
    return asa('destekci_silah1','meseag','derib',t)
def asa5():
    def t(m):
        m.k('k',-1,-15,-1,2,3,2,'altin'); m.k('k',-2.5,-21,-.75,5,5,1.5,'altin',trim='altin2'); m.k('k',-1.5,-20,-1.25,3,3,2.5,'altinisik')
        for i in range(8):
            a=i*45
            if i==4: continue
            m.parca(f'i{i}','k',(0,-18.5,0),(0,0,a)); m.k(f'i{i}',-.75,-6 if i%2==0 else -5,-.5,1.5,2.5 if i%2==0 else 1.5,1,'altin'); 
            if i%2==0: m.k(f'i{i}',-.5,-7.5,-.25,1,1.5,.5,'altinisik')
        for s in(-1.6,.6): m.k('k',s,-14,.3,1,7,.5,'gokk',trim='altin',ara='alt')
    return asa('destekci_silah2','beyazag','altin',t)
def asa6():
    def t(m):
        m.k('k',-1.5,-14.5,-1.5,3,2,3,'pembealt'); m.k('k',-1,-21.5,-1,2,5,2,'elmasg'); m.k('k',-.5,-23,-.5,1,8,1,'camg')
        with m.ayna():
            for i,(b,a) in enumerate([(8.5,-22),(7,-48),(5,-76)]): m.parca(f'sag_k{i}','k',(-1.2,-14,0),(0,0,a)); m.k(f'sag_k{i}',-.75,-b,-.25,1.5,b,.5,'beyazm',trim='pembealt'); m.k(f'sag_k{i}',-.5,-b-1,-.25,1,1.5,.5,'altinisik')
        m.parca('hl','k',(0,-24.5,0)); 
        for i in range(6): a=i*60; m.parca(f'hl{i}','hl',(2*math.sin(math.radians(a)),0,-2*math.cos(math.radians(a))),(0,-a,0)); m.k(f'hl{i}',-1.25,-.25,-.25,2.5,.5,.5,'altinisik')
    return asa('destekci_silah3','beyazm','pembealt',t)
def yay(tier,cek):
    """yay x-y duzleminde: ok -x yonune, kiris +x tarafinda"""
    m=S_(f'okcu_silah{tier}'+(f'_c{cek}' if cek else '')); g={0:0,1:2,2:3.5,3:5}[cek]
    P={1:('meseag','derib','deri2','yesil','bronz'),2:('teal','gumus','derik','tuyt','gumus'),3:('beyazm','altin','gece','gokm','altin')}[tier]
    m.k('k',-1,-2,-1,2,4,2,P[2],sis=.1); m.k('k',-1,-2.75,-1,2,.75,2,P[4],sis=.25); m.k('k',-1,2,-1,2,.75,2,P[4],sis=.25)
    b=g*2.0; uc=[]
    for s,n in((-1,'u'),(1,'a')):
        r=lambda a: a*(1 if s<0 else -1)
        L=[5,5,3.5] if tier<3 else [5.5,5.5,4]
        m.parca(n+'1','k',(0,s*2.2,0),(0,0,r(9+b*.5) )); k=lambda p,w,L_,mt,t=None,si=0: m.k(p,-w/2,-L_ if s<0 else 0,-.75,w,L_,1.5,mt,trim=t,sis=si)
        k(n+'1',2,L[0],P[0],P[1] if tier>1 else None); m.parca(n+'2',n+'1',(0,s*L[0],0),(0,0,r(16+b*.8))); k(n+'2',1.5,L[1],P[0],P[1] if tier>1 else None,-.05); m.parca(n+'3',n+'2',(0,s*L[1],0),(0,0,r(-34))); k(n+'3',1,L[2],P[4])
        if tier==1: m.k(n+'1',-1,(-3 if s<0 else 2),-.75,2,1,1.5,'derib',sis=.15); m.k(n+'2',-.75,(-4 if s<0 else 3),-.75,1.5,1,1.5,'derib',sis=.15)
        if tier==2: 
            m.parca(n+'t',n+'2',(-.6,s*2,0),(0,0,r(-60))); m.k(n+'t',-.5,-4 if s<0 else 0,-.25,1.5,4,.5,'tuyt'); m.parca(n+'t2',n+'1',(-.8,s*3,0),(0,0,r(-50))); m.k(n+'t2',-.5,-3 if s<0 else 0,-.25,1,3,.5,'tuyt'); m.k(n+'1',-.5,(-3 if s<0 else 2),-1.25,1,1,2.5,'elmasg')
        if tier==3:
            m.parca(n+'t',n+'2',(-.6,s*1.5,0),(0,0,r(-42))); m.k(n+'t',-1,-6 if s<0 else 0,-.25,2,6,.5,'gokm',trim='altin'); m.k(n+'t',-.5,-8 if s<0 else 6,-.25,1,2,.5,'camg'); m.k(n+'1',-.75,(-4 if s<0 else 2.5),-1.25,1.5,1.5,2.5,'elmasg'); m.k(n+'3',-.5,(-L[2]-1 if s<0 else L[2]),-.5,1,1,1,'camg')
        # uc noktasi
        M=np.eye(4)
        for q in(n+'1',n+'2',n+'3'):
            p=m.p[m.pi[q]]; A=np.eye(4); A[:3,3]=p['p']; A[:3,:3]=Rz(p['r'][2]); M=M@A
        uc.append((M@np.array([.5,s*(L[2]-.6),0,1]))[:3])
    xs=max(uc[0][0],uc[1][0])+g*1.5
    for i,u in enumerate(uc):
        dx,dy=xs-u[0],0-u[1]; L_=math.hypot(dx,dy); m.parca(f'kr{i}','k',(u[0],u[1],0),(0,0,math.degrees(math.atan2(-dx,dy)))); m.k(f'kr{i}',-.25,0,-.25,.5,max(.5,round(L_*2)/2),.5,'camg' if tier==3 else 'ip',sis=-.08)
    if cek:
        mt='camg' if tier==3 else 'meseag'; L0=15; m.k('k',xs-L0,-.25,-.25,L0,.5,.5,mt); m.k('k',xs-L0-2,-.75,-.5,2,1.5,1,'camg' if tier==3 else 'celik'); m.k('k',xs-L0-3,-.25,-.25,1,.5,.5,'camg' if tier==3 else 'gumus'); m.k('k',xs-3,-1,-.25,2.5,2,.5,{1:'tuyk',2:'tuyt',3:'elmasg'}[tier]); m.k('k',xs-3,-.25,-1,2.5,.5,2,{1:'tuyk',2:'tuyt',3:'elmasg'}[tier])
    return m
mat('uzaysap','metal','4a3a86')
SILAH=[kilic1,kilic2,kilic3,asa1,asa2,asa3,asa4,asa5,asa6]+[(lambda t=t,c=c: yay(t,c)) for t in(1,2,3) for c in(0,1,2,3)]
if __name__=='__main__':
    ms=[f() for f in SILAH]; w,h=150,430; o=[]
    for m in ms: m.doku(); o.append(ciz(m.yuzler(),w,h,yaw=25,pit=8,olcek=11,mer=np.array([0,-8 if 'okcu' not in m.ad else 0,0])))
    O=np.concatenate([np.concatenate(o[:9]+[np.zeros((h,w*3,4))],1),np.concatenate(o[9:],1)],0); O=O[...,:3]*O[...,3:]+.42*(1-O[...,3:]); Image.fromarray((O*255).astype(np.uint8)).save('/tmp/silah.png')
