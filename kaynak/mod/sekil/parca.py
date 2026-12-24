"""Zırh ve karakter parçaları: kask, kukuleta, şapka, omuzluk, cüppe, pelerin..."""
from sekil import *
def iskelet(m):
    """oyuncu iskeleti parcalari (zirh icin)"""
    m.parca('bas'); m.parca('govde'); m.parca('sag_kol',p=(-5,2,0)); m.parca('sol_kol',p=(5,2,0)); m.parca('sag_bacak',p=(-1.9,12,0)); m.parca('sol_bacak',p=(1.9,12,0))
def manken(ten='ten1'):
    m=Model('manken'); iskelet(m)
    yuz=["                ","                ","                ","                ","                ","                ","                ","  bbbb    bbbb  ","  wwkk    kkww  ","  wwkk    kkww  ","      dddd      ","                ","     rrrrrr     ","                ","                ","                "]
    m.k('bas',-4,-8,-4,8,8,8,ten,on=yuz,sozluk=dict(b='sac1',w='beyaz',k='goz',d='ten2',r='dudak')); m.k('bas',-4,-8,-4,8,3,8,'sac1',sis=.3); m.k('bas',-4,-5,0,8,5,4,'sac1',sis=.2)
    m.k('govde',-4,0,-2,8,12,4,'gomlek'); m.k('sag_kol',-3,-2,-2,4,12,4,'gomlek'); m.k('sag_kol',-3,6,-2,4,4,4,ten,sis=.02)
    m.k('sol_kol',-1,-2,-2,4,12,4,'gomlek'); m.k('sol_kol',-1,6,-2,4,4,4,ten,sis=.02); m.k('sag_bacak',-2,0,-2,4,12,4,'pantolon'); m.k('sol_bacak',-2,0,-2,4,12,4,'pantolon')
    return m
# ---------- baslik
def vizor(m,S,yarik=True,burun=True,sis=.75):
    """cepheden gozleri acik kask"""
    on=["                "]*6+["  ............  "]*4+(["  .....--.....  "] if burun else ["  ............  "])+["   ....--....   "]*2+["    ........    "]*3
    m.k('bas',-4,-8,-4,8,8,8,S['ana'],sis=sis,on=on,slot='B')
    m.k('bas',-4.5,-6,-5.25,9,1.5,1,S['trim'],sis=.1,slot='B') # alin bandi
    if burun: m.k('bas',-.5,-6,-5.5,1,4.5,1,S['trim'],sis=.12,slot='B')
    m.parca('sag_yanak','bas',(-4.4,-4,-4.4),(0,-8,4))
    m.k('sag_yanak',-.5,0,-.5,1,4.5,4,S['ana2'],trim=S['trim'],sis=.05,slot='B'); m.k('sag_yanak',0,2.5,-1,2,2.5,1,S['ana2'],sis=.05,slot='B')
    m.k('bas',-4.5,-1.5,1,9,2.5,4,S['ana2'],sis=.35,trim=S['trim'],ara='alt',slot='B')
def boynuz(m,S,boy=3,ac=28,mt=None,p=(-4.6,-6.5,-.5),kalin=2):
    mt=mt or S['boynuz']; m.parca('sag_boynuz','bas',p,(0,0,-ac)); k=kalin
    m.k('sag_boynuz',-2.5,-k/2,-k/2,3,k,k,S['trim'],sis=.25,slot='B'); m.k('sag_boynuz',-5.5,-k/2,-k/2,4,k,k,mt,sis=.05,slot='B')
    m.parca('sag_boynuz2','sag_boynuz',(-5,0,0),(0,-14,62)); m.k('sag_boynuz2',-boy,-k/2+.25,-k/2+.25,boy+.5,k-.5,k-.5,mt,slot='B')
    m.parca('sag_boynuz3','sag_boynuz2',(-boy,0,0),(0,-10,24)); m.k('sag_boynuz3',-boy+.5,-.5,-.5,boy,1,1,mt,sis=.05,slot='B')
def tug(m,S,mt,boy=5):
    """kask tepesinde fircali tug"""
    m.k('bas',-.5,-10,-4.5,1,1.5,9.5,S['trim'],sis=.1,slot='B'); m.k('bas',-.5,-12.5,-4,1,3,9,mt,sis=.2,slot='B')
    m.parca('tug','bas',(0,-11.5,5),(-22,0,0)); m.k('tug',-.5,-.5,-1,1,boy+3,2,mt,sis=.15,slot='B')
def kukuleta(m,S,uc=True,sis=.95,golge=True,trim=None):
    c=S['kumas']; t=trim or S['trim']
    on=["t"*16,"tttttttttttttttt","tt............tt"]+["t..............t"]*10+["tt............tt","ttt..........ttt","tttttt....tttttt"]
    m.k('bas',-4,-8,-4,8,8,8,c,sis=sis,on=on,sozluk=dict(t=t),slot='B')
    m.k('bas',-4.5,-9.5,-5.5,9,1.5,3,S['kumas2'],sis=.1,trim=t,ara='alt',slot='B')
    m.parca('sag_kenar','bas',(-4.9,-9,-5),(0,-6,3)); m.k('sag_kenar',-.5,0,0,1,8.5,2,S['kumas2'],sis=.1,trim=t,ara='dikey',slot='B')
    if uc:
        m.parca('uc','bas',(0,-9.3,3),(-32,0,0)); m.k('uc',-2.5,-.5,0,5,4,4,c,sis=.2,slot='B'); m.parca('uc2','uc',(0,1,3.6),(-24,0,0)); m.k('uc2',-1.5,-.5,0,3,2.5,3.5,c,sis=.1,slot='B'); m.k('uc2',-.5,0,3.2,1,1.5,2,t,sis=.1,slot='B')
    m.k('govde',-4.5,-1,-2.5,9,2,5,S['kumas2'],sis=.55,trim=t,ara='alt',slot='G')
def maske(m,S,mt):
    m.k('bas',-4,-3.5,-4,8,3.5,8,mt,sis=.55,on=["                ","-              -"," --  ------  -- ","                "],slot='B')
def sivri(m,S,boy=1.0,gen=14,egik=-14,yildiz=False):
    """genis kenarli sivri sapka"""
    c,t=S['kumas'],S['trim']; g=gen
    m.parca('sapka','bas',(0,-6.8,0),(-5,0,0))
    m.k('sapka',-g/2,-.5,-g/2,g,1,g,c,trim=t,slot='B'); m.k('sapka',-g/2+1,-1.25,-g/2+1,g-2,1,g-2,S['kumas2'],slot='B')
    m.parca('sag_kanat_s','sapka',(-g/2+.2,0,0),(0,0,22)); m.k('sag_kanat_s',-2,-.5,-g/2+1.5,2.5,1,g-3,c,trim=t,slot='B')
    m.k('sapka',-4.5,-4,-4.5,9,3.5,9,c,sis=.1,slot='B'); m.k('sapka',-4.5,-2.5,-4.5,9,1.5,9,S['bant'],sis=.4,trim=t,ara='yatay',slot='B')
    m.k('sapka',-1.5,-3.5,-5.6,3,3,1,t,sis=.05,slot='B'); m.k('sapka',-1,-3,-6.1,2,2,1,S['mucevher'],slot='B')
    m.parca('s2','sapka',(0,-3.8,.3),(egik*.6,0,4)); m.k('s2',-3.5,-3.5*boy,-3.5,7,3.5*boy+.5,7,c,slot='B')
    m.parca('s3','s2',(0,-3.3*boy,.3),(egik,0,8)); m.k('s3',-2.5,-3*boy,-2.5,5,3*boy+.5,5,c,slot='B')
    if yildiz: m.k('s3',-2.5,-1,-2.5,5,1,5,t,sis=.2,slot='B')
    m.parca('s4','s3',(0,-2.8*boy,.4),(egik*2.2,0,14)); m.k('s4',-1.5,-3*boy,-1.5,3,3*boy+.5,3,c,slot='B')
    m.parca('s5','s4',(0,-2.7*boy,.3),(egik*2.8,0,20)); m.k('s5',-.75,-2.5,-.75,1.5,3,1.5,S['kumas2'],slot='B'); m.k('s5',-.75,-3.2,-.75,1.5,1.5,1.5,S['mucevher'] if yildiz else t,sis=.15,slot='B')
def tac(m,S,uc=5,yuk=3,gem=True):
    m.k('bas',-4,-8,-4,8,2,8,S['trim'],sis=.7,slot='B')
    for i,(x,h) in enumerate([(-4,yuk*.7),(-2.25,yuk),(-.75,yuk*1.5),(.75,yuk),(2.5,yuk*.7)]): m.k('bas',x,-8.2-round(h*2)/2,-5.1,1.5,round(h*2)/2+1,1,S['trim'],slot='B')
    for x in(-5,4): 
        for z in(-2.5,.5,3): m.k('bas',x,-9.7,z,1,2,1.5,S['trim'],slot='B')
    if gem: m.k('bas',-1,-8.5,-5.6,2,2,1,S['mucevher'],slot='B')
def hale(m,S,r=7,y=-12,mt=None,par='bas'):
    mt=mt or S['isik']; m.parca('hale',par,(0,y,3.5),(-68,0,0))
    a=r/2
    m.k('hale',-a,-.5,-r/2-.5,r,1,1,mt,slot='B'); m.k('hale',-a,-.5,r/2-.5,r,1,1,mt,slot='B'); m.k('hale',-r/2-1,-.5,-a+.5,1,1,r-1,mt,slot='B'); m.k('hale',r/2,-.5,-a+.5,1,1,r-1,mt,slot='B')
    for x,z in((0,-r/2-2),(0,r/2+1),(-r/2-2,0),(r/2+1,0)): m.k('hale',x-.5,-.5,z-.5,1,1,2 if x==0 else 1,mt,sis=.15,slot='B')
# ---------- govde
def gogus(m,S,on=None,sis=.6,karin=True):
    m.k('govde',-4,0,-2,8,12,4,S['kumas'] if karin else S['ana'],sis=.42,slot='G')
    m.k('govde',-4,0,-2.5,8,6.5,5,S['ana'],sis=sis,trim=S['trim'],on=on,slot='G')
    if karin:
        for i in range(3): m.k('govde',-3.5+i*.25,6.4+i*1.6,-2.5,7-i*.5,2,5,S['ana2'],sis=.4-i*.06,slot='G')
def omuzluk(m,S,kat=3,gen=5,mt=None,trim=None,diken=None,gem=False,ac=14,yuk=0):
    """ust uste binen omuz plakalari"""
    a=mt or S['ana']; t=trim or S['trim']; m.parca('sag_omuz','sag_kol',(-1,-1.6-yuk,0),(0,0,ac))
    m.k('sag_omuz',-gen+1,-1.5,-3.25,gen+1.5,3,6.5,a,trim=t,sis=.15,slot='G')
    m.k('sag_omuz',-gen+1.5,-2.5,-2.5,gen,1.5,5,S['ana2'],sis=.1,slot='G')
    for i in range(1,kat): 
        m.parca(f'sag_omuz_k{i}','sag_omuz',(-gen+2.2+i*.35,.4+i*1.35,0),(0,0,10*i)); m.k(f'sag_omuz_k{i}',-1.2,0,-3+i*.25,2.5+.5*(kat-i),2,6-i*.5,a if i%2==0 else S['ana2'],trim=t,ara='alt',sis=.12,slot='G')
    if gem: m.k('sag_omuz',-gen+.3,-1,-1,1,2,2,S['mucevher'],sis=.05,slot='G')
    if diken:
        for z,h in((-2,2.5),(0,4),(2,2.5)):
            n=f'sag_diken{z}'; m.parca(n,'sag_omuz',(-gen+2.5,-2.2,z),(0,0,-26)); m.k(n,-.75,-h,-.75,1.5,h,1.5,diken,slot='G'); m.k(n,-.5,-h-1.2,-.5,1,1.5,1,diken,slot='G')
def kolluk(m,S,mt=None,eldiven=True,disk=False):
    a=mt or S['ana']
    m.k('sag_kol',-3,-2,-2,4,12,4,S['kumas'],sis=.32,slot='G'); m.k('sag_kol',-3,4,-2,4,4,4,a,sis=.6,trim=S['trim'],slot='G')
    if eldiven: m.k('sag_kol',-3,8.5,-2,4,1.5,4,S['deri'],sis=.45,slot='G')
    if disk: m.parca('sag_dir','sag_kol',(-3.6,3.8,0),(0,0,-16)); m.k('sag_dir',-1,-1,-1.5,1.5,2.5,3,S['trim'],slot='G')
def yen(m,S):
    """genis cuppe yeni"""
    m.k('sag_kol',-3,-2,-2,4,7,4,S['kumas'],sis=.35,slot='G'); m.k('sag_kol',-3,4.5,-2,4,3.5,4,S['kumas'],sis=.75,slot='G'); m.k('sag_kol',-3,7,-2,4,2,4.5,S['kumas2'],sis=1.05,trim=S['trim'],ara='alt',slot='G')
    m.k('sag_kol',-3,-.5,-2,4,1,4,S['trim'],sis=.5,slot='G')
def kemer(m,S,toka=True,kese=False):
    m.k('govde',-4,10,-2,8,2,4,S['deri'],sis=.72,slot='P')
    if toka: m.k('govde',-1.5,9.5,-3.25,3,3,1,S['trim'],sis=.05,slot='P'); m.k('govde',-.75,10.25,-3.7,1.5,1.5,1,S['mucevher'],slot='P')
    if kese: m.k('govde',2,10.5,-3.6,2.5,3,1.5,S['deri'],sis=.05,trim=S['trim'],ara='yatay',slot='P'); m.k('govde',-4.6,10.5,-1,1,3.5,2.5,S['deri'],sis=.1,slot='P')
def etek(m,S,boy=8,mt=None,on=None,yan=True,sis=0,sivri_=False):
    """oyunda bacaklarla sallanan etek panelleri"""
    a=mt or S['kumas']; t=S['trim']
    m.parca('etek_on','govde',(0,11.5,-2.4),(-4,0,0)); m.k('etek_on',-2.5,0,-.5,5,boy,.5,a,sis=.12,trim=t,on=on,slot='P')
    if sivri_: m.k('etek_on',-1.5,boy,-.5,3,1.5,.5,t,sis=.1,slot='P')
    m.parca('etek_arka','govde',(0,11.5,2.4),(4,0,0)); m.k('etek_arka',-4,0,0,8,boy,.5,a,sis=.12,trim=t,ara='alt',slot='P')
    if yan:
      with m.ayna(): m.parca('sag_etek','govde',(-4.4,11.3,0),(0,0,7)); m.k('sag_etek',-.5,0,-2.5,1,boy-1.5,5,S['ana2'] if S.get('zirhli') else a,sis=.1,trim=t,slot='P')
def cuppe(m,S,boy=11.5,on=None):
    a=S['kumas']; t=S['trim']
    m.parca('etek_on','govde',(0,11,-2.4),(-3,0,0)); m.k('etek_on',-4,0,-.5,8,boy,1,a,sis=.15,trim=t,ara='alt',on=on,slot='P'); m.k('etek_on',-1.5,0,-1,3,boy-.5,1,S['kumas2'],sis=.05,trim=t,ara='dikey',slot='P')
    m.parca('etek_arka','govde',(0,11,2.4),(3,0,0)); m.k('etek_arka',-4,0,-.5,8,boy,1,a,sis=.15,trim=t,ara='alt',slot='P')
    with m.ayna(): m.parca('sag_etek','govde',(-4.2,11,0),(0,0,4)); m.k('sag_etek',-.5,0,-2.5,1,boy,5,a,sis=.12,trim=t,ara='alt',slot='P')
def pelerin(m,S,mt=None,boy=(6,6,6),gen=9,desen=None,kurk=None,trim=None,slot='G',yirtik=False):
    a=mt or S['pelerin']; t=trim or S['trim']; b1,b2,b3=boy
    m.parca('pelerin','govde',(0,.2,2.9),(5,0,0)); m.k('pelerin',-gen/2,0,0,gen,b1,.5,a,sis=.1,slot=slot,arka=desen)
    m.parca('pelerin2','pelerin',(0,b1,0),(3,0,0)); m.k('pelerin2',-gen/2-.5,0,0,gen+1,b2,.5,a,sis=.1,slot=slot)
    m.parca('pelerin3','pelerin2',(0,b2,0),(3,0,0))
    if yirtik:
        for i in range(5): h=[4,6,3.5,5.5,4.5][i]; m.k('pelerin3',-gen/2-1+i*(gen+2)/5,0,0,2,min(b3,h),.5,a,sis=.1,slot=slot)
    else: m.k('pelerin3',-gen/2-1,0,0,gen+2,b3,.5,a,sis=.1,trim=t,ara='alt',tk=2,slot=slot)
    if kurk: m.k('govde',-5,-1.5,-3,10,2.5,6.5,kurk,sis=.35,slot=slot); m.k('govde',-4,.5,2.4,8,2,1,kurk,sis=.35,slot=slot)
def pant(m,S,mt=None,diz=True):
    a=mt or S['ana']
    m.k('sag_bacak',-2,0,-2,4,8,4,S['kumas2'],sis=.28,slot='P')
    m.k('sag_bacak',-2,.5,-2.4,4,4,3,a,sis=.42,trim=S['trim'],ara='alt',slot='P')
    if diz: m.parca('sag_diz','sag_bacak',(0,5.4,-2.5),(-8,0,0)); m.k('sag_diz',-1.5,-1.5,-.75,3,3,1,S['trim'],slot='P'); m.k('sag_diz',-1,-1,-1.1,2,2,1,S['ana2'],slot='P')
def bot(m,S,mt=None,yuk=5.5,kanat=False):
    a=mt or S['ana']
    m.k('sag_bacak',-2,12-yuk,-2,4,yuk,4,a,sis=.55,trim=S['trim'],ara='yatay',slot='A'); m.k('sag_bacak',-2,10,-3.25,4,2,2,S['ana2'],sis=.5,slot='A'); m.k('sag_bacak',-2,11.2,-2.5,4,1,5,S['deri'],sis=.6,slot='A')
    if kanat: m.parca('sag_bk','sag_bacak',(-2.6,8.5,1),(20,-20,0)); m.k('sag_bk',-.5,-1,0,.5,2,3,S['trim'],slot='A'); m.k('sag_bk',-.5,-2,1.5,.5,1.5,3,S['trim'],slot='A')
