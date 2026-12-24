import sys,os,json,shutil,re,glob
K=sys.argv[1]
def sil(p):
    q=os.path.join(K,p)
    if os.path.isdir(q): shutil.rmtree(q)
    elif os.path.exists(q): os.remove(q)
j=json.load(open('/home/claude/mod/yeni/kaynak/fabric.mod.json'))
# paketli modlar: sadece Terralith(+lithostitched)+fabric-api+sodium+iris+e4mc kalır
cik=['petlings','kirriscasino','MeteorMeteors','isocraft','better_combat','Ultimate-Vanilla-Furniture','MoogsVoyager','MoogsStructure','applemod','mca-fabric','polymer','cloth-config','krylix','falling-apart']
j['jars']=[x for x in j['jars'] if not any(c in x['file'] for c in cik)]
kal={x['file'] for x in j['jars']}
for f in os.listdir(K+'/META-INF/jars'):
    if 'META-INF/jars/'+f not in kal: sil('META-INF/jars/'+f)
for x in kal: assert os.path.exists(K+'/'+x),x
# entrypoint'ler: içerik/uzay/araç/rol/MCA/müzik diski çıkar, M menü + takım + emote kalır
yok=('com.dortlu.content.','com.dortlu.icerik.','com.dortlu.space.','com.dortlu.vehicle.','com.dortlu.motor.','com.dortlu.rol.','com.dortlu.GokOlayi','cinar.Records','cinar.EkDiskler')
for k in('main','client'): j['entrypoints'][k]=[e for e in j['entrypoints'][k] if not e.startswith(yok)]
if 'preLaunch' in j['entrypoints']:
    j['entrypoints']['preLaunch']=[e for e in j['entrypoints']['preLaunch'] if 'McaAyar' not in e]
    if not j['entrypoints']['preLaunch']: del j['entrypoints']['preLaunch']
j['entrypoints']['main'].insert(0,'com.dortlu.icerik.ManhuntIcerik'); j['entrypoints']['client']+=['com.dortlu.icerik.IcerikIstemci','com.dortlu.takim.TarafIstemci','com.dortlu.motor.EmoteIstemci']; j['entrypoints']['main']+=['com.dortlu.takim.TakimSecim','com.dortlu.emote.EmoteMod']
j['name']='ÇınarCraft - Manhunt'; j['description']='Terralith dünya oluşumu, M menüsü (market, şans kasaları, zar, jackpot, görevler, takımlar, klon), sade skin/kostüm ve emote.'
json.dump(j,open(K+'/fabric.mod.json','w'),ensure_ascii=False,indent=1)
m=json.load(open('/home/claude/mod/yeni/kaynak/dortlu.mixins.json'))
for k in('client','mixins'): m[k]=[x for x in m[k] if not re.match(r'Fiesta|Pet|Rider(Extract|Pose|State)|CouchIso|Rol|Falling',x)]
json.dump(m,open(K+'/dortlu.mixins.json','w'),indent=1)
# veri/sınıf/varlık temizliği
for p in('data/minecraft','data/modsoforosbular/dimension','data/modsoforosbular/dimension_type','data/modsoforosbular/worldgen','data/modsoforosbular/loot_table','data/modsoforosbular/tags','data/modsoforosbular/jukebox_song','com/dortlu/rol','com/dortlu/vehicle','com/dortlu/space','com/dortlu/mca','com/petlings','cinar/Records.class','cinar/EkDiskler.class','assets/cinar_music','data/cinar_music','assets/modsoforosbular/sekil','assets/modsoforosbular/textures/entity/zirh','assets/modsoforosbular/textures/entity/yaratik','assets/modsoforosbular/textures/entity/fiesta','assets/modsoforosbular/textures/entity/honda_pcx','assets/modsoforosbular/textures/entity/cennet','assets/modsoforosbular/textures/item/rol','assets/modsoforosbular/models/item/rol','src_ek'): sil(p)
# cinar/ içindeki müzik diski inner sınıfları
for f in glob.glob(K+'/cinar/Records*.class')+glob.glob(K+'/cinar/EkDiskler*.class'): os.remove(f)
# ölü araç/portal varlıkları (kod yok)
for pat in('items/ford_fiesta*','items/honda_pcx*','items/cennet_portali*','items/portalpusula*','models/item/honda_pcx*','models/item/portalpusula*','models/block/cennet_portali*','blockstates/cennet_portali*','models/entity/fiesta*','models/entity/honda*','models/entity/ola*'):
    for f in glob.glob(K+'/assets/modsoforosbular/'+pat): os.remove(f)
# motor paketi: sadece emote çarkı + istemcisi kalsın
for f in glob.glob(K+'/com/dortlu/motor/*.class'):
    b=os.path.basename(f)
    if not (b.startswith('EmoteWheelScreen') or b.startswith('EmoteIstemci')): os.remove(f)
# sade skin (MCA'sız): rpg/cik sürümlerini koy
for old in glob.glob(K+'/com/dortlu/SkinScreen*.class')+glob.glob(K+'/com/dortlu/hazir/*.class')+[K+'/com/dortlu/gorunum/GorunumIstemci.class']:
    if os.path.exists(old): os.remove(old)
for src in glob.glob('/home/claude/mod/rpg/cik/com/dortlu/SkinScreen*.class')+glob.glob('/home/claude/mod/rpg/cik/com/dortlu/hazir/*.class')+['/home/claude/mod/rpg/cik/com/dortlu/gorunum/GorunumIstemci.class']:
    rel=src.split('/rpg/cik/')[1]; dst=K+'/com/dortlu/'+rel.split('com/dortlu/')[-1] if False else K+'/'+src.split('/rpg/cik/')[1]
    os.makedirs(os.path.dirname(dst),exist_ok=True); shutil.copy(src,dst)
for r in('savasci','okcu','buyucu','destekci'):
    for f in glob.glob(K+f'/assets/modsoforosbular/items/{r}_*'): os.remove(f)
# spawn binası tamamen kaldırıldı
for f in('com/dortlu/SpawnBinasi.class','com/dortlu/SpawnKafes.class'): sil(f)
if os.path.isdir(K+'/data/modsoforosbular/structure'): sil('data/modsoforosbular/structure')
R=K+'/data/modsoforosbular/recipe'
for f in os.listdir(R):
    if not f.startswith('tuzak_'): os.remove(R+'/'+f)
print('entrypoints:',j['entrypoints']); print('kalan jarlar:',sorted(kal))
