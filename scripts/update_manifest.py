"""Refresh versioned launcher profiles after JAR uploads. Opaque archives are never opened."""
from pathlib import Path
import hashlib,io,json,re,zipfile
OPAQUE={'karımoh.jar','karimoh.jar','karimoh-original.jar'}
def sha(path):
 digest=hashlib.sha256()
 with path.open('rb') as f:
  for chunk in iter(lambda:f.read(65536),b''):digest.update(chunk)
 return digest.hexdigest()
def nested_ids(jar):
 meta=json.loads(jar.read('fabric.mod.json'));found=set()
 for child in meta.get('jars',[]):
  name=child['file']
  if Path(name).name.casefold() in OPAQUE:continue
  with zipfile.ZipFile(io.BytesIO(jar.read(name))) as nested:
   if 'fabric.mod.json' in nested.namelist():
    found.add(json.loads(nested.read('fabric.mod.json'))['id']);found.update(nested_ids(nested))
 return found

def refresh(root):
 catalog=json.loads((root/'paketler.json').read_text());legacy=json.loads((root/'guncelleme.json').read_text())
 for profile_id,profile in catalog['paketler'].items():
  folder=root/'paketler'/profile_id
  if not folder.is_dir():continue
  candidates={}
  for path in folder.glob('*.jar'):
   if path.name.casefold() in OPAQUE:continue
   with zipfile.ZipFile(path) as jar:
    if 'fabric.mod.json' not in jar.namelist():continue
    meta=json.loads(jar.read('fabric.mod.json'));included=nested_ids(jar)
   # Semantic numeric version, not file timestamps or lexical ordering.
   rank=tuple(int(x) for x in re.findall(r'\d+',str(meta['version']).split('+')[0]))
   item=(rank,path,meta,included)
   old=candidates.get(meta['id'])
   if old is None or item[0]>old[0]:candidates[meta['id']]=item
  if 'modsoforosbular' not in candidates:raise ValueError('Merged CinarCraft pack missing: '+profile_id)
  _,pack,meta,included=candidates['modsoforosbular'];target=str(meta.get('depends',{}).get('minecraft',''))
  match=re.search(r'26\.\d+(?:\.\d+)?',target)
  if not match:raise ValueError('Unsupported Minecraft target: '+target)
  base=match.group();current=profile.get('minecraft','');mc=current if current==base or current.startswith(base+'.') else base
  profile.update(surum=meta['version'],minecraft=mc,fabric=profile.get('fabric','0.20.1'))
  entries=[]
  for mid,(_,path,metadata,_) in sorted(candidates.items()):
   if mid not in included:entries.append({'ad':path.name,'dosya':path.relative_to(root).as_posix(),'sha256':sha(path)})
  # Existing opaque entries may be retained as byte streams without opening them.
  for old in profile.get('modlar',[]):
   if old['ad'].casefold() in OPAQUE:
    p=root/old['dosya']
    if not p.is_file():raise FileNotFoundError(p)
    entries.append(dict(old,sha256=sha(p)))
  profile['modlar']=entries
 launcher=legacy.get('launcher',{});jar=root/launcher.get('jar','CinarCraft.jar')
 if jar.is_file():
  with zipfile.ZipFile(jar) as z:
   manifest=z.read('META-INF/MANIFEST.MF').decode()
  match=re.search(r'^Implementation-Version: (.+)$',manifest,re.M)
  if match:launcher['surum']=match.group(1).strip()
  launcher['jarSha']=sha(jar)
 for name,data in [('paketler.json',catalog),('guncelleme.json',legacy)]:
  (root/name).write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n')
 return catalog
if __name__=='__main__':refresh(Path('guncelleme'))
