import sys,os,json,shutil,re
K=sys.argv[1]
def sil(p):
    q=os.path.join(K,p)
    if os.path.isdir(q): shutil.rmtree(q)
    elif os.path.exists(q): os.remove(q)
j=json.load(open('/home/claude/mod/yeni/kaynak/fabric.mod.json'))
cik=['petlings','kirriscasino','MeteorMeteors','isocraft','better_combat','Ultimate-Vanilla-Furniture','MoogsVoyager','MoogsStructure','applemod']
j['jars']=[x for x in j['jars'] if not any(c in x['file'] for c in cik)]
kal={x['file'] for x in j['jars']}
for f in os.listdir(K+'/META-INF/jars'):
    if 'META-INF/jars/'+f not in kal: sil('META-INF/jars/'+f)
for x in kal: assert os.path.exists(K+'/'+x),x
yok=('com.dortlu.content.','com.dortlu.icerik.','com.dortlu.space.','com.dortlu.vehicle.','com.dortlu.motor.','com.dortlu.rol.','com.dortlu.GokOlayi')
for k in('main','client'): j['entrypoints'][k]=[e for e in j['entrypoints'][k] if not e.startswith(yok)]
j['entrypoints']['main'].insert(0,'com.dortlu.icerik.ManhuntIcerik'); j['entrypoints']['client']+=['com.dortlu.icerik.IcerikIstemci','com.dortlu.takim.TarafIstemci']; j['entrypoints']['main'].append('com.dortlu.takim.TakimSecim')
j['name']='ÇınarCraft - Manhunt'; j['description']='Manhunt, market, şans kasaları, zar, klon ve kostümler. Skinler: Minecraft Comes Alive (MCA, GPL-3.0) oyuncu editörü.'
json.dump(j,open(K+'/fabric.mod.json','w'),ensure_ascii=False,indent=1)
m=json.load(open('/home/claude/mod/yeni/kaynak/dortlu.mixins.json'))
for k in('client','mixins'): m[k]=[x for x in m[k] if not re.match(r'Fiesta|Pet|Rider(Extract|Pose|State)|CouchIso|Rol',x)]
json.dump(m,open(K+'/dortlu.mixins.json','w'),indent=1)
for p in('data/minecraft','data/modsoforosbular/dimension','data/modsoforosbular/dimension_type','data/modsoforosbular/worldgen','data/modsoforosbular/loot_table','data/modsoforosbular/tags','data/modsoforosbular/jukebox_song','com/dortlu/rol','com/dortlu/vehicle','com/dortlu/space','com/petlings','assets/modsoforosbular/sekil','assets/modsoforosbular/textures/entity/zirh','assets/modsoforosbular/textures/entity/yaratik','assets/modsoforosbular/textures/item/rol','assets/modsoforosbular/models/item/rol','src_ek'): sil(p)
import glob
for r in('savasci','okcu','buyucu','destekci'):
    for f in glob.glob(K+f'/assets/modsoforosbular/items/{r}_*'): os.remove(f)
# spawn binası tamamen kaldırıldı
for f in('com/dortlu/SpawnBinasi.class','com/dortlu/SpawnKafes.class'): sil(f)
if os.path.isdir(K+'/data/modsoforosbular/structure'): sil('data/modsoforosbular/structure')
R=K+'/data/modsoforosbular/recipe'
for f in os.listdir(R):
    if not f.startswith('tuzak_'): os.remove(R+'/'+f)
print(j['entrypoints'],sorted(kal),m)
