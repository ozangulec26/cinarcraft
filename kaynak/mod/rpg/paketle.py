"""ÇınarCraft - RPG: yalnızca rol sistemi + ortak arayüz. Bağımlılıklar kapanışla bulunur, gerisi pakete girmez."""
import os,re,json,shutil,zipfile,glob,sys
os.chdir('/home/claude/mod'); K='rpg/kok'
C={}
for r in ('jar','yeni/cik','rpg/cik'):
    for d,_,fs in os.walk(r):
        if 'src_ek' in d or 'resourcepacks' in d: continue
        for f in fs:
            if f.endswith('.class'): C[os.path.relpath(os.path.join(d,f),r)[:-6]]=os.path.join(d,f)
MIX='CinarTitleMixin CinarSplash SettingsButtons SettingsSliders PlayerSkinMixin PublishMixin HideNameMixin SkinWidgetCapeMixin DarkLabelMixin PencereBaslikMixin OnizlemeSkinMixin SohbetFiltreMixin MenuArkaMixin GirisKameraMixin GirisArayuzMixin GirisGizleMixin BukModelMixin HareketDurumMixin HareketToplaMixin HareketModelMixin RolHasarMixin EmoteExtractMixin EmoteSubmitMixin'.split()
MAIN=['com.dortlu.rol.RolMod','com.dortlu.rpg.RpgMod','com.dortlu.emote.EmoteMod']; CL=['com.dortlu.DortluMod','com.dortlu.gorunum.GorunumIstemci','cinarmenu.Layout','com.dortlu.wifi.WifiLan','com.dortlu.rol.RolIstemci','com.dortlu.motor.EmoteIstemci']
def ref(n):
    b=open(C[n],'rb').read(); s=[x.decode() for x in re.findall(rb'[A-Za-z_][\w/$]+',b)]; return {x for y in s for x in (y,y[1:]) if x in C}
g=set(); q=[x.replace('.','/') for x in MAIN+CL]+['com/dortlu/mixin/'+m for m in MIX]
kim={}
while q:
    n=q.pop()
    if n in g: continue
    assert n in C,n; g.add(n)
    for m in ref(n)|{k for k in C if k.startswith(n+'$')}:
        if m not in g: kim.setdefault(m,n); q.append(m)
yasak=[n for n in g if not re.search(r'motor/(EmoteWheelScreen|EmoteIstemci)',n) and re.search(r'Market|Manh|Jackpot|ChestLoot|CinarRoll|Gorev|Para(Hud|Kayit|Payload)|Closet|Tuzak|Bounty|icerik/|/space/|vehicle|motor/|couchcraft|Spectator|FunServer|FunClient',n)]
for n in yasak: print('YASAK',n,'<-',kim.get(n))
if yasak: sys.exit(1)
if os.path.exists(K): os.rename(K,K+'_'+str(int(os.path.getmtime(K)*1000)))
for n in g: p=f'{K}/{n}.class'; os.makedirs(os.path.dirname(p),exist_ok=True); shutil.copy(C[n],p)
def kop(a,b):
    if os.path.isdir(a): shutil.copytree(a,b,dirs_exist_ok=True)
    else: os.makedirs(os.path.dirname(b),exist_ok=True); shutil.copy(a,b)
A='assets/modsoforosbular/'
kop('jar/assets/cinarmenu',f'{K}/assets/cinarmenu'); kop('yeni/kaynak/assets/cinarmenu',f'{K}/assets/cinarmenu'); kop('jar/assets/minecraft',f'{K}/assets/minecraft'); kop('yeni/kaynak/assets/minecraft',f'{K}/assets/minecraft')
for t in('gorunum','kanat','pelerin','gui'): kop('jar/'+A+'textures/'+t,f'{K}/{A}textures/{t}')
kop('jar/resourcepacks',f'{K}/resourcepacks') if 0 else None
S='yeni/kaynak/'+A
for t in('sekil','textures/entity/zirh','textures/entity/yaratik','textures/item/rol','models/item/rol'): kop(S+t,f'{K}/{A}{t}')
for t in('emotes','sounds/emote'): kop('jar/'+A+t,f'{K}/{A}{t}')
_s=json.load(open('jar/'+A+'sounds.json')); _s={k:v for k,v in _s.items() if k.startswith('emote.')}; json.dump(_s,open(f'{K}/{A}sounds.json','w'))
for f in glob.glob(S+'items/*.json'):
    if re.match(r'(savasci|okcu|buyucu|destekci)_',os.path.basename(f)): kop(f,f'{K}/{A}items/{os.path.basename(f)}')
for l in('en_us','tr_tr'):
    j=json.load(open(f'{S}lang/{l}.json')); j={k:v for k,v in j.items() if re.search(r'(savasci|okcu|buyucu|destekci)_|yoldas_|\.guc\d|\.agac$|orosbular\.rol$|emote|kisayollar',k)}; p=f'{K}/{A}lang/{l}.json'; os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(j,open(p,'w'),ensure_ascii=False)
json.dump({'layers':{'wings':[{'texture':'minecraft:elytra'}]}},open((os.makedirs(f'{K}/{A}equipment',exist_ok=True) or f'{K}/{A}equipment/gokcelik.json'),'w'))
# eşya etiketleri: büyülenebilsin
D=f'{K}/data/minecraft/tags/item/'; os.makedirs(D+'enchantable',exist_ok=True); R=('savasci','okcu','buyucu','destekci'); W=lambda n,l: json.dump({'replace':False,'values':['modsoforosbular:'+x for x in l]},open(D+n+'.json','w'))
for t,a in(('head_armor','kask'),('chest_armor','gogusluk'),('leg_armor','pantolon'),('foot_armor','botlar')): W(t,[f'{r}_{a}{i}' for r in R for i in(1,2,3)])
W('swords',[f'savasci_silah{i}' for i in(1,2,3)]); W('enchantable/bow',[f'okcu_silah{i}' for i in(1,2,3)]); W('enchantable/durability',[f'{r}_silah{i}' for r in('okcu','buyucu','destekci') for i in(1,2,3)])
J=['e4mc','fabric-api','sodium','iris','isocraft']; os.makedirs(K+'/META-INF/jars'); jl=[]
for f in sorted(os.listdir('jar/META-INF/jars'))+['isocraft-0.1.1+26.3-cinar.jar']:
    if any(f.startswith(x) for x in J) and not any(x['file'].endswith(f) for x in jl):
        s='yeni/kaynak/META-INF/jars/'+f if os.path.exists('yeni/kaynak/META-INF/jars/'+f) else 'jar/META-INF/jars/'+f; shutil.copy(s,K+'/META-INF/jars/'+f); jl.append({'file':'META-INF/jars/'+f})
m=json.load(open('yeni/kaynak/dortlu.mixins.json')); m['client']=[x for x in m['client'] if x in MIX]; m['mixins']=[x for x in m['mixins'] if x in MIX]; assert len(m['client'])+len(m['mixins'])==len(MIX),set(MIX)-set(m['client'])-set(m['mixins']); json.dump(m,open(K+'/dortlu.mixins.json','w'),indent=1)
j=json.load(open('yeni/kaynak/fabric.mod.json')); j['jars']=jl; j.pop('icon',None); j['authors']=['modsoforosbular']; j['mixins']=['dortlu.mixins.json']; j['entrypoints']={'main':MAIN,'client':CL}; j['name']='ÇınarCraft - RPG'; j['description']='Dört rol, yetenek ağaçları, zırhlar ve yoldaşlar.'; j.pop('accessWidener',None) if not os.path.exists('jar/'+str(j.get('accessWidener'))) else None
json.dump(j,open(K+'/fabric.mod.json','w'),ensure_ascii=False,indent=1); open(K+'/NOTICE.txt','w').write(''.join(l for l in open('jar/NOTICE.txt') if 'Falling Apart' not in l))
os.system(f'python3 rpg/etiket.py {K}/com/dortlu/mixin/CinarTitleMixin.class "ÇınarCraft - RPG"')
for d,s in(('yeni/src','src_ek'),('rpg/src','src_ek')): shutil.copytree(d,f'{K}/{s}',dirs_exist_ok=True)
for f in glob.glob(K+'/src_ek/com/dortlu/Para*')+glob.glob(f'{K}/{A}textures/gui/*manh*'): os.remove(f)
os.system('python3 koruma_dat.py '+K)
print(len(g),'sınıf;',[x['file'] for x in jl]); print({k:v for k,v in j.items() if k not in('jars','entrypoints')})
