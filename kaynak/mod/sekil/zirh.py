from parca import *
import renk
def yeni(ad): m=Model(ad); iskelet(m); return m
def savasci1():
    m=yeni('savasci1'); S=dict(ana='celik',ana2='celik2',trim='bronz',kumas='kirmizi2',kumas2='derik',deri='deri',mucevher='yakut',pelerin='kirmizi')
    amb=["                ","     aaaaaa     ","    aKKKKKKa    ","    aKaKKaKa    ","    aKaaaaKa    ","    aKKaaKKa    ","     aKaaKa     ","      aKKa      ","       aa       "]
    vizor(m,S); tug(m,S,'tuyk',3)
    gogus(m,S,on=amb); m.k('govde',-4.5,-1,-3,9,2,6,'celik2',sis=.2,trim='bronz',slot='G')
    with m.ayna(): omuzluk(m,S,kat=3,gen=4.5); kolluk(m,S,disk=True); pant(m,S); bot(m,S)
    m.parca('kayis','govde',(0,3.4,-3.35),(0,0,-38)); m.k('kayis',-5.5,-.75,-.25,11,1.5,.5,'deri',slot='G')
    kemer(m,S,kese=True); etek(m,S,7,mt='kirmizi',sivri_=True); pelerin(m,S,boy=(6,5,4),gen=8)
    return m
def savasci2():
    m=yeni('savasci2'); S=dict(ana='kara',ana2='kara2',trim='altin',kumas='siyahk',kumas2='derik',deri='deri2',mucevher='yakut',pelerin='kirmizi2',boynuz='boynuz',zirhli=1)
    amb=["                ","   aa      aa   ","  a  aa  aa  a  ","  aa aaaaaa aa  ","   aaa aa aaa   ","     arrrra     ","    aarrrraa    ","      arra      ","     a aa a     ","       aa       "]
    vizor(m,S,sis=.8); 
    m.k('bas',-1,-9.8,-4.5,2,1.5,9.5,'altin',slot='B'); m.k('bas',-1.5,-8.6,-5.7,3,3,1,'altin',slot='B'); m.k('bas',-.75,-8,-6.2,1.5,1.5,1,'yakut',slot='B')
    gogus(m,S,on=amb,sis=.7); m.k('govde',-4.5,-1.5,-3,9,2.5,6,'kara2',sis=.3,trim='altin',slot='G')
    with m.ayna():
        boynuz(m,S,boy=4,ac=20,kalin=2.5); omuzluk(m,S,kat=4,gen=6,gem=True,ac=16,yuk=.4); kolluk(m,S,disk=True); pant(m,S); bot(m,S,yuk=6)
        m.parca('sag_zincir','govde',(-3,6.8,-3),(0,0,0)); m.k('sag_zincir',-.5,0,-.3,1,5,.5,'zincirm',slot='G')
        m.k('sag_kol',-3.8,4.5,-1,1,3,2,'yakut',slot='G')
    kemer(m,S,kese=True); etek(m,S,8,mt='kirmizi2',sivri_=True); pelerin(m,S,boy=(6,6,6),gen=10,kurk='kurk')
    return m
def savasci3():
    m=yeni('savasci3'); S=dict(ana='kor',ana2='kara2',trim='korm2',kumas='siyahk2',kumas2='siyahk2',deri='derik',mucevher='kehribar',pelerin='yanik',boynuz='kemikk',zirhli=1)
    on=["                "]*2+["       ff       ","  ff   ff   ff  ","  -ff  ff  ff-  ","   nffnffnffn   ","   nnffnnffnn   ","  fnffnnnnffnf  ","  -nnnnffnnnn-  ","   nnn ff nnn   ","    n-n--n-n    ","    f-f--f-f    ","    n-n--n-n    ","     -n--n-     ","                "]
    m.k('bas',-4,-8,-4,8,8,8,'kara2',sis=.8,on=on,slot='B'); m.k('bas',-4.5,-7,-5.3,9,1.5,1,'korm2',sis=.1,slot='B'); m.k('bas',-1,-10.5,-5.2,2,4,1.5,'korm2',slot='B'); m.k('bas',-.5,-9,-5.8,1,2,1,'kehribar',slot='B')
    for i,(y,z) in enumerate([(-10.5,-3),(-11,-.5),(-10.5,2)]): m.k('bas',-1,y,z,2,2.5,2,'kor',sis=.05,slot='B')
    with m.ayna():
        m.parca('sag_yanak','bas',(-4.6,-4,-4.6),(0,-12,6)); m.k('sag_yanak',-.5,-1,-.5,1.5,6.5,4,'kara2',trim='korm2',slot='B'); m.k('sag_yanak',-.25,5,-.5,1,2,1.5,'korm2',slot='B')
        boynuz(m,S,boy=5,ac=8,kalin=3,p=(-4.4,-6.8,0)); m.parca('sag_b2','bas',(-3.6,-8.4,1.5),(-30,0,-18)); m.k('sag_b2',-.75,-5,-.75,1.5,5,1.5,'kemikk',slot='B'); m.k('sag_b2',-.5,-7,-.5,1,2.5,1,'korisik',slot='B')
        omuzluk(m,S,kat=4,gen=7,diken='korisik',ac=12,yuk=.8,gem=True); kolluk(m,S,mt='kor',disk=True); pant(m,S); bot(m,S,yuk=6.5)
        for i in range(3): n=f'sag_kd{i}'; m.parca(n,'sag_kol',(-3.6,4.6+i*1.4,0),(0,0,52)); m.k(n,-.5,-2,-.5,1,2.5,1,'korisik' if i==1 else 'kemikk',slot='G')
    on=["                ","  f          f  ","  ff   ff   ff  ","   ff ffff ff   ","    fffoofff    ","     fooof f    "[:16],"     foooof     ","    fffoofff    ","   ff  ff  ff   ","  f    ff    f  ","       ff       ","       ff       "]
    gogus(m,S,on=on,sis=.8); m.k('govde',-1.5,2,-3.9,3,3,1,'korm2',slot='G'); m.k('govde',-1,2.5,-4.3,2,2,1,'kehribar',slot='G'); m.k('govde',-4.5,-2,-3,9,3,6,'kara2',sis=.4,trim='korm2',slot='G')
    kemer(m,S); etek(m,S,9,mt='yanik',sivri_=True); pelerin(m,S,boy=(6,6,6),gen=11,yirtik=True)
    for i in range(3): m.parca(f'sirt{i}','govde',(0,1.5+i*3,3.2),(-38,0,0)); m.k(f'sirt{i}',-.75,-3+i*.5,-.5,1.5,3-i*.5,1.5,'korisik' if i==0 else 'kemikk',slot='G')
    return m
def sadak(m,S,ok='tuyk'):
    m.parca('sadak','govde',(1.5,1,3.4),(0,0,-24)); m.k('sadak',-1.5,-1,-.5,3,9,2.5,S['deri'],sis=.1,trim=S['trim'],ara='yatay',slot='G'); m.k('sadak',-1.5,2,-.5,3,1,2.5,S['trim'],sis=.25,slot='G')
    for x,h in((-1,3),(0,4),(1,3.5)): m.k('sadak',x-.25,-1-h,.3+(x==0)*.4,.5,h,.5,'meseag',slot='G'); m.k('sadak',x-.5,-1.5-h,.3+(x==0)*.4,1,2,.5,ok,sis=.1,slot='G')
def okcu1():
    m=yeni('okcu1'); S=dict(ana='deri',ana2='deri2',trim='derib',kumas='yesil',kumas2='yesil2',deri='deri2',mucevher='zumrut',pelerin='yesil2')
    kukuleta(m,S); m.parca('tuy','bas',(-4.8,-7,1),(-38,0,-14)); m.k('tuy',-.5,-6,-.75,.5,6.5,1.5,'tuyk',slot='B')
    on=["  -          -  ","   -        -   ","    ss----ss    ","     -    -     ","     s----s     ","      -  -      ","      s--s      ","       --       "]
    m.k('govde',-4,0,-2,8,12,4,'yesil',sis=.4,slot='G'); m.k('govde',-4,1,-2.25,8,9,4.5,'deri',sis=.55,trim='derib',on=on,slot='G')
    m.parca('kayis','govde',(0,5,-3),(0,0,40)); m.k('kayis',-6,-.75,-.25,12,1.5,.5,'deri2',slot='G'); m.k('kayis',-1,-1,-.6,2,2,.5,'bronz',slot='G'); m.k('kayis',2,-1.25,-.9,1.5,2.5,1,'deri',slot='G')
    with m.ayna(): omuzluk(m,S,kat=2,gen=3.5,ac=10); kolluk(m,S); pant(m,S,mt='deri2',diz=False); bot(m,S,mt='deri',yuk=6)
    kemer(m,S,kese=True); etek(m,S,5.5,mt='yesil'); pelerin(m,S,boy=(6,5,4),gen=9); sadak(m,S)
    return m
def okcu2():
    m=yeni('okcu2'); S=dict(ana='teal',ana2='kara2',trim='gumus',kumas='tealk',kumas2='tealk2',deri='derik',mucevher='elmasg',pelerin='tealk2')
    kukuleta(m,S); maske(m,S,'siyahk2')
    m.parca('gaga','bas',(0,-9.6,-5.4),(26,0,0)); m.k('gaga',-1,-.5,-2.5,2,1.5,3,'gumus',slot='B'); m.k('gaga',-.5,.25,-3.5,1,1.5,1.5,'gumus',slot='B')
    with m.ayna():
        m.k('bas',-3,-8.6,-5.95,1.5,1,1,'elmasg',slot='B')
        for i in range(3): n=f'sag_t{i}'; m.parca(n,'bas',(-5,-7.5+i*1.6,1),(-52-i*20,0,-16-i*4)); m.k(n,-.5,-5+i,-.75,.5,5.5-i,2,'tuyt',slot='B')
        omuzluk(m,S,kat=2,gen=4.5,ac=14)
        for i in range(3): n=f'sag_o{i}'; m.parca(n,'sag_omuz',(-3.4,.4,-2+i*2),(0,0,28+i*3)); m.k(n,-.5,0,-1,.5,6-i*.5,2.5,'tuyt',slot='G')
        kolluk(m,S); m.parca('sag_bicak','sag_kol',(-3.8,4.5,0),(0,0,16)); m.k('sag_bicak',-.5,-1,-.75,.5,6,1.5,'gumus',slot='G'); pant(m,S); bot(m,S,yuk=6.5,kanat=True)
    on=["                ","  w          w  ","  www      www  ","   wwww  wwww   ","    -wwwwww-    ","      weew      ","       ee       ","       ww       "]
    gogus(m,S,on=on,sis=.5); m.parca('kayis','govde',(0,5,-3.1),(0,0,40)); m.k('kayis',-6,-.5,-.25,12,1,.5,'derik',slot='G')
    kemer(m,S,kese=True); etek(m,S,7,mt='tealk',sivri_=True); pelerin(m,S,boy=(6,6,6),gen=10,yirtik=True); sadak(m,S,'tuyt')
    return m
def okcu3():
    m=yeni('okcu3'); S=dict(ana='beyazm',ana2='gokm',trim='altin',kumas='gece',kumas2='gece2',deri='derik',mucevher='elmasg',pelerin='gokk2')
    kukuleta(m,S); m.k('bas',-4.5,-7,-5.6,9,1.5,1,'altin',slot='B'); m.k('bas',-1,-8.5,-6,2,3.5,1,'altin',slot='B'); m.k('bas',-.5,-7.7,-6.5,1,2,1,'elmasg',slot='B')
    with m.ayna():
        for i,(b,a) in enumerate([(9,-46),(7,-64),(5,-84)]): n=f'sag_kn{i}'; m.parca(n,'bas',(-5.1,-6.5+i*1.5,-1),(a,0,-14)); m.k(n,-.5,-b,-1,1,b+1,2,'beyazm',trim='altin',slot='B'); m.k(n,-.25,-b-1.5,-.5,.5,2,1,'camg',slot='B')
        omuzluk(m,S,kat=2,gen=5,ac=18,gem=True)
        for i,(b,a) in enumerate([(8,-58),(6.5,-36),(5,-16)]): n=f'sag_ob{i}'; m.parca(n,'sag_omuz',(-2.6,-1,2-i*1.8),(-10,0,a)); m.k(n,-1,-b,-.5,2,b,1,'gokm',trim='altin',slot='G'); m.k(n,-.5,-b-1.5,-.25,1,2,.5,'camg',slot='G')
        kolluk(m,S,disk=True); m.k('sag_kol',-3.8,5,-.75,.75,2,1.5,'elmasg',slot='G'); pant(m,S); bot(m,S,yuk=6.5,kanat=True)
    on=["                ","  a   c  c   a  ","  aa  cccc  aa  ","   aa  cc  aa   ","    aaccccaa    ","     acccca     ","      acca      ","   c  a  a  c   ","    cc    cc    "]
    gogus(m,S,on=on,sis=.6); m.k('govde',-1,2.5,-3.8,2,2.5,1,'elmasg',slot='G')
    kemer(m,S); etek(m,S,8,mt='gokk2',sivri_=True); pelerin(m,S,boy=(6,6,6),gen=10,desen=None); sadak(m,S,'camg')
    return m
def buyucu1():
    m=yeni('buyucu1'); S=dict(ana='deri',ana2='deri2',trim='altin',kumas='mor',kumas2='mor2',deri='deri',mucevher='ametist',pelerin='mor2',bant='deri2')
    sivri(m,S,boy=1,gen=14)
    on=["a      aa      a","aa    a  a    aa"," aa  a    a  aa ","  aa      a aa  "[:16],"   aa    aa a   "[:16],"    aa  aa      ","     aaaa       ","      aa        "]
    m.k('govde',-4,0,-2,8,12,4,'mor',sis=.45,on=on+["       aa       "]*10,slot='G'); m.k('govde',-4.5,-1,-2.5,9,2,5,'mor2',sis=.45,trim='altin',slot='G'); m.k('govde',-1,1.5,-3.3,2,2,1,'ametist',slot='G')
    m.parca('kayis','govde',(0,5.5,-2.7),(0,0,40)); m.k('kayis',-6,-.5,-.25,12,1,.5,'deri',slot='G'); m.k('kayis',-3.5,-1,-.9,1,2.5,1,'safir',slot='G'); m.k('kayis',2,-1,-.9,1,2.5,1,'zumrut',slot='G')
    with m.ayna(): yen(m,S); m.parca('sag_omuz','sag_kol',(-1,-1.6,0),(0,0,12)); m.k('sag_omuz',-3,-1.25,-2.75,5,2.5,5.5,'mor2',trim='altin',slot='G'); bot(m,S,mt='deri',yuk=4); m.k('sag_bacak',-2,0,-2,4,10,4,'mor2',sis=.2,slot='P')
    kemer(m,S,kese=True); cuppe(m,S); m.k('govde',-5.6,11,-2,1.5,4,3,'deri2',trim='altin',slot='P') # kitap
    return m
def kafatasi(m,par,x,y,z,b,mt='kemik',goz='g',slot='G'):
    n=int(b*2); g=["               "[:n]]*(n//3)+[" "+goz*2+" "*(n-6)+goz*2+" "]*max(1,n//5)+[" "*(n//2-1)+"--"+" "*(n//2-1)]
    m.k(par,x-b/2,y-b/2,z-b/2,b,b*.8 if 0 else b-.5,b,mt,on=g,slot=slot); m.k(par,x-b/2+.5,y+b/2-.6,z-b/2+.1,b-1,1,b-1,'kemik2',on=["-"*0+"".join("- "[i%2] for i in range(int(b*2-2)))],slot=slot)
def buyucu2():
    m=yeni('buyucu2'); S=dict(ana='kemik',ana2='kara2',trim='kemik2',kumas='siyahk',kumas2='zumrutk',deri='derik',mucevher='zumrut',pelerin='siyahk2',bant='zumrutk')
    kukuleta(m,S,uc=False); 
    kf=["                ","                ","                ","                ","                ","  nnnn    nnnn  "," nnnnnn  nnnnnn "," nnggnn  nnggnn "," nnggnn  nnggnn ","  nnnn nn nnnn  ","       nn       ","                ","  - - - - - - - ","  - - - - - - - ","                ","                "]
    m.k('bas',-4,-8,-4,8,8,8,'kemik',sis=.5,on=kf,slot='B'); tac(m,dict(S,trim='kemik2'),yuk=2.5)
    with m.ayna():
        S['boynuz']='kemikk'; boynuz(m,S,boy=3,ac=-8,p=(-4.6,-7.5,1.5))
        yen(m,S); m.parca('sag_omuz','sag_kol',(-1.2,-1.8,0),(0,0,14)); m.k('sag_omuz',-4,-1,-3,6,2.5,6,'zumrutk',trim='kemik2',slot='G'); kafatasi(m,'sag_omuz',-1.6,-2.6,-.4,4.5)
        for z in(-1.6,0,1.6): n=f'sag_kb{z}'; m.parca(n,'sag_omuz',(-3.6,-.6,z),(0,0,-52)); m.k(n,-.5,-4,-.5,1,4,1,'kemik',slot='G')
        bot(m,S,mt='derik',yuk=5); m.k('sag_bacak',-2,0,-2,4,10,4,'siyahk2',sis=.2,slot='P')
        for i in range(3): m.k('govde',-4.3,3.2+i*2.2,-2.9,3.5,1,1,'kemik',sis=.05,slot='G')
    on=["                ","       gg       ","      g  g      ","     g gg g     ","      g  g      ","       gg       "]
    m.k('govde',-4,0,-2,8,12,4,'siyahk',sis=.45,on=on,slot='G'); m.k('govde',-.75,1.5,-3.3,1.5,8.5,1,'kemik2',slot='G'); m.k('govde',-4.5,-1.2,-2.5,9,2,5,'zumrutk',sis=.55,trim='kemik2',slot='G')
    kemer(m,S,toka=False); kafatasi(m,'govde',0,11,-3.6,3,slot='P'); cuppe(m,dict(S,kumas2='zumrutk'),on=None); pelerin(m,S,boy=(6,6,6),gen=10,yirtik=True)
    for x,h in((-3,4),(2.4,5)): m.parca(f'zin{x}','govde',(x,12,-3.4)); m.k(f'zin{x}',-.25,0,-.25,.5,h,.5,'zincirm',slot='P'); m.k(f'zin{x}',-.5,h,-.5,1,1.5,1,'ruh',slot='P')
    return m
def buyucu3():
    m=yeni('buyucu3'); S=dict(ana='morm',ana2='uzayk2',trim='altin',kumas='uzayk',kumas2='mor2',deri='derik',mucevher='ametist',pelerin='uzayk2',bant='mor2')
    sivri(m,S,boy=1.25,gen=16,egik=-12,yildiz=True)
    yl=["  h      v    h ","      v         "," v        h     ","    h        v  "]
    with m.ayna():
        m.parca('sag_k1','sapka',(-7,-3,0),(0,0,-24)); m.k('sag_k1',-.75,-2.5,-.75,1.5,4,1.5,'ametist',slot='B'); m.k('sag_k1',-1,-.5,-1,2,1,2,'altin',slot='B')
        yen(m,S); m.parca('sag_omuz','sag_kol',(-1.2,-2,0),(0,0,16)); m.k('sag_omuz',-4.5,-1.25,-3.5,6.5,2.5,7,'morm',trim='altin',slot='G'); m.k('sag_omuz',-3.5,-2.5,-2.5,4.5,1.5,5,'uzayk2',trim='altin',slot='G')
        for i,(a,b,z) in enumerate([(-38,6,-1.6),(-22,8,.2),(-44,5,2)]): n=f'sag_kr{i}'; m.parca(n,'sag_omuz',(-2.4,-1.8,z),(0,0,a)); m.k(n,-.75,-b+1,-.75,1.5,b-1,1.5,'ametist',slot='G'); m.k(n,-.5,-b,-.5,1,1.5,1,'morisik',slot='G')
        m.k('sag_omuz',-5,-.75,-1,1,2,2,'ametist',slot='G'); bot(m,S,mt='morm',yuk=6); m.k('sag_bacak',-2,0,-2,4,10,4,'uzayk2',sis=.2,slot='P')
        m.parca('sag_yaka','govde',(-3.6,-.5,2),(14,0,-16)); m.k('sag_yaka',-1.5,-5.5,-.5,4.5,6,1,'uzayk',trim='altin',slot='G')
    on=["a      aa      a"," a    avva    a ","  a  avvvva  a  ","   a  avva  a   ","    a  aa  a    ","     a aa a     ","      aaaa      ","       aa       ","    v  aa   h   "[:16],"  h    aa  v    "[:16],"       aa       "]
    m.k('govde',-4,0,-2,8,12,4,'uzayk',sis=.45,on=on,slot='G'); m.k('govde',-4.5,-1,-2.5,9,2,5,'morm',sis=.55,trim='altin',slot='G'); m.k('govde',-1.5,1.2,-3.6,3,3,1,'altin',slot='G'); m.k('govde',-1,1.7,-4.1,2,2,1,'morisik',slot='G')
    kemer(m,S); cuppe(m,S,on=yl); pelerin(m,S,boy=(7,6,6),gen=11,desen=yl)
    return m
def destekci1():
    m=yeni('destekci1'); S=dict(ana='deri',ana2='derib',trim='yesil',kumas='krem',kumas2='yesil2',deri='deri',mucevher='zumrut',pelerin='yesil',bant='yesil2')
    # genis hasir sapka
    m.parca('sapka','bas',(0,-6.6,0),(-4,0,0)); m.k('sapka',-7.5,-.5,-7.5,15,1,15,'hasir',trim='hasir2',slot='B'); m.k('sapka',-5.5,-1.5,-5.5,11,1,11,'hasir',trim='hasir2',slot='B'); m.k('sapka',-4,-4.5,-4,8,3.5,8,'hasir',sis=.3,slot='B'); m.k('sapka',-4,-2.7,-4,8,1.5,8,'yesil',sis=.6,slot='B')
    m.parca('cicek','sapka',(-4.4,-2.6,-3.6),(0,40,0)); m.k('cicek',-1.5,-1.5,-.5,3,3,1,'pembek',slot='B'); m.k('cicek',-.5,-.5,-1,1,1,1,'altinisik',slot='B'); m.k('cicek',1,.2,-.2,2,1,.5,'yaprakm',slot='B'); m.k('cicek',-2.5,.8,-.2,2,1,.5,'yaprakm',slot='B')
    on=["       zz       "[:16].replace('z','Y'),"       YY       ","    YYYYYYYY    ","    YYYYYYYY    ","       YY       ","       YY       "]
    m.k('govde',-4,0,-2,8,12,4,'krem',sis=.45,slot='G'); m.k('govde',-3,1.5,-2.5,6,9.5,1,'yesil',sis=.15,trim='derib',on=on,sozluk=dict(Y='beyazk'),slot='G'); m.k('govde',-4.5,-1,-2.5,9,2,5,'yesil2',sis=.5,trim='derib',slot='G')
    with m.ayna(): yen(m,S); m.k('sag_bacak',-2,0,-2,4,10,4,'krem2',sis=.2,slot='P'); bot(m,S,mt='deri',yuk=4.5); m.k('govde',-3.5,-.5,-3.4,1.5,2,1,'zumrut',slot='G')
    kemer(m,S,kese=True); cuppe(m,dict(S,kumas2='yesil')); m.parca('canta','govde',(4.8,9.5,0),(0,0,-6)); m.k('canta',-.5,0,-2.5,2.5,5,5,'deri',trim='derib',slot='G'); m.k('canta',2,1.5,-1,.5,2,2,'kirmizi',slot='G')
    m.parca('kayis','govde',(0,5,-3.1),(0,0,-42)); m.k('kayis',-6.5,-.5,-.25,13,1,.5,'deri2',slot='G')
    for i,c in enumerate(['yakut','safir','kehribar']): m.k('govde',-3.8+i*1.6,8,-4,1,2,1,c,slot='G'); m.k('govde',-3.8+i*1.6+.25,7.3,-3.75,.5,1,.5,'derib',slot='G')
    return m
def destekci2():
    m=yeni('destekci2'); S=dict(ana='beyazm',ana2='altin2',trim='altin',kumas='beyazk',kumas2='gokk2',deri='derib',mucevher='kehribar',pelerin='gokk')
    kukuleta(m,S,uc=False); m.parca('gunes','bas',(0,-9,-5.2),(-10,0,0)); m.k('gunes',-1.5,-2,-.5,3,3,1,'altin',slot='B'); m.k('gunes',-1,-1.5,-1,2,2,1,'altinisik',slot='B')
    for i,a in enumerate((-70,-35,0,35,70)): m.parca(f'isin{i}','gunes',(0,-.5,0),(0,0,a)); m.k(f'isin{i}',-.5,-5.5 if a==0 else -4.5,-.25,1,3,.5,'altin',slot='B')
    m.k('bas',-1.5,-2,-5.6,3,4.5,1,'altin',slot='B') if 0 else None
    with m.ayna():
        omuzluk(m,S,kat=3,gen=5,ac=16,gem=True); yen(m,S); m.k('sag_kol',-3,4,-2,4,2,4,'altin',sis=.95,slot='G'); bot(m,S,yuk=5.5); m.k('sag_bacak',-2,0,-2,4,10,4,'beyazk2',sis=.2,slot='P')
        m.parca('sag_serit','govde',(-2.5,1,-3.2),(-2,0,2)); m.k('sag_serit',-1,0,-.25,2,15,.5,'gokk',trim='altin',slot='G')
    on=["                ","    a  aa  a    ","     a aa a     ","   aa hhhh aa   ","     hhhhhh     ","   aahhhhhhaa   ","     hhhhhh     ","   aa hhhh aa   ","     a aa a     ","    a  aa  a    "]
    m.k('govde',-4,0,-2,8,12,4,'beyazk',sis=.45,on=None,slot='G'); m.k('govde',-4,0,-2.5,8,6.5,5,'beyazm',sis=.55,trim='altin',on=on,slot='G'); m.k('govde',-4.5,-1.5,-3,9,2.5,6,'altin2',sis=.25,trim='altin',slot='G')
    kemer(m,S); cuppe(m,S); pelerin(m,S,boy=(6,6,6),gen=10)
    return m
def destekci3():
    m=yeni('destekci3'); S=dict(ana='beyazm',ana2='pembealt',trim='pembealt',kumas='beyazk',kumas2='pembek',deri='beyazk2',mucevher='elmasg',pelerin='beyazk2',isik='altinisik')
    m.k('bas',-4,-8,-4,8,8,8,'beyazk',sis=.8,on=["pppppppppppppppp","p..............p"]+["................"]*14,slot='B'); m.k('bas',-4.5,-7.5,-5.4,9,1.5,1,'pembealt',slot='B'); m.k('bas',-1,-9.5,-5.8,2,3.5,1,'pembealt',slot='B'); m.k('bas',-.5,-8.7,-6.2,1,1.5,1,'elmasg',slot='B'); hale(m,S,r=9,y=-9)
    with m.ayna():
        for i,(b,a) in enumerate([(7,-34),(5.5,-58),(4,-84)]): n=f'sag_kn{i}'; m.parca(n,'bas',(-5.2,-6+i*1.6,0),(a,0,-10)); m.k(n,-.5,-b,-1,1,b+.5,2,'tuyb',slot='B')
        omuzluk(m,S,kat=3,gen=5.5,ac=14,gem=True); yen(m,S); m.k('sag_kol',-3,4,-2,4,2,4,'pembealt',sis=.95,slot='G'); bot(m,S,yuk=6.5,kanat=True); m.k('sag_bacak',-2,0,-2,4,10,4,'beyazk2',sis=.2,slot='P')
        # isik kanatlari
        for i,(b,a,mt) in enumerate([(17,-52,'beyazm'),(15,-74,'beyazm'),(12,-96,'beyazm'),(9,-118,'beyazm')]): n=f'sag_kanat{i}'; m.parca(n,'govde',(-1.8,2+i*1,3.4+i*.25),(-6,-16,a)); m.k(n,-1.25,-b,-.25,2.5,b,.5,'beyazm',trim='pembealt',slot='G'); m.k(n,-.75,-b-2.5,-.1,1.5,3,.25,'altinisik',slot='G')
    on=["                ","   p        p   ","  pp   cc   pp  ","   pp cccc pp   ","    ppccccpp    ","     pccccp     ","      pccp      ","       pp       ","       pp       "]
    m.k('govde',-4,0,-2,8,12,4,'beyazk',sis=.45,slot='G'); m.k('govde',-4,0,-2.5,8,7,5,'beyazm',sis=.6,trim='pembealt',on=on,slot='G'); m.k('govde',-1,2,-3.9,2,2.5,1,'elmasg',slot='G'); m.k('govde',-4.5,-1.5,-3,9,2.5,6,'pembealt',sis=.2,slot='G')
    kemer(m,S); cuppe(m,S)
    return m
mat('zincirm','zincir','7d8494');mat('korm2','metal','c05a24',percin=0);mat('yanik','kumas','4a1f1c');mat('hasir','tahta_y','d8b45e');mat('hasir2','tahta_y','a37f36');mat('yaprakm','yaprak','4a9a3a')
HEPSI=[savasci1,savasci2,savasci3,okcu1,okcu2,okcu3,buyucu1,buyucu2,buyucu3,destekci1,destekci2,destekci3]
if __name__=='__main__':
    import sys
    w,h=300,430; ad=sys.argv[1:] ; L=[f for f in HEPSI if not ad or f.__name__ in ad]
    mk=manken(); mk.doku(); poz=dict(sag_kol=(0,0,6),sol_kol=(0,0,-6)); n=min(4 if len(L)==12 else 3,len(L)) if 0 else (3 if len(L)==12 else len(L))
    satir=[]
    for f in L:
        m=f(); m.doku(); y=m.yuzler(poz)+mk.yuzler(poz); print(m.ad,len(m.b),m.W,m.H)
        a=ciz(y,w,h,yaw=28,pit=12,olcek=9.6,mer=np.array([0,7,0])); b=ciz(y,w,h,yaw=205,pit=12,olcek=9.6,mer=np.array([0,7,0])); satir.append(np.concatenate([a,b],1))
    r=math.ceil(len(satir)/ (3 if len(satir)>2 else len(satir))); c=3 if len(satir)>2 else len(satir); O=np.zeros((r*h,c*2*w,4))
    for i,s in enumerate(satir): O[i//c*h:(i//c+1)*h,i%c*2*w:(i%c+1)*2*w]=s
    bg=np.array([.36,.42,.40]); O=O[...,:3]*O[...,3:]+bg*(1-O[...,3:]); Image.fromarray((O*255).astype(np.uint8)).save('/tmp/zirh.png')
